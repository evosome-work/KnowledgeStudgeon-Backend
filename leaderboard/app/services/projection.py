"""Consumer-проекция: envelope level.completed -> dedup -> Postgres -> Redis."""

from __future__ import annotations

import logging
from datetime import datetime, timezone
from typing import Any
from uuid import UUID

from ..cache.redis_store import LeaderboardCache
from ..db.database import Database

logger = logging.getLogger("ks.leaderboard.projection")

LEVEL_COMPLETED = "level.completed"
ENVELOPE_VERSION = 1


class EventFormatError(ValueError):
    """Невосстановимая ошибка формата: сразу в DLQ, без retry."""


def _as_uuid(value: Any, field: str) -> UUID:
    try:
        return UUID(str(value))
    except (TypeError, ValueError) as exc:
        raise EventFormatError(f"{field} is not a uuid") from exc


def _as_int(value: Any, field: str) -> int:
    if isinstance(value, bool) or not isinstance(value, (int, float)):
        raise EventFormatError(f"{field} is not a number")
    return int(value)


def _as_instant(value: Any, field: str) -> datetime:
    if not isinstance(value, str):
        raise EventFormatError(f"{field} is not an ISO-8601 string")
    try:
        parsed = datetime.fromisoformat(value.replace("Z", "+00:00"))
    except ValueError as exc:
        raise EventFormatError(f"{field} is not a valid timestamp") from exc
    if parsed.tzinfo is None:
        parsed = parsed.replace(tzinfo=timezone.utc)
    return parsed


def parse_level_completed(envelope: dict[str, Any]) -> dict[str, Any]:
    """Валидация envelope (Events & Kafka). payload несёт абсолютные значения."""
    if not isinstance(envelope, dict):
        raise EventFormatError("envelope is not an object")
    if envelope.get("type") != LEVEL_COMPLETED:
        raise EventFormatError(f"unexpected event type: {envelope.get('type')!r}")
    if _as_int(envelope.get("version", 0), "version") != ENVELOPE_VERSION:
        raise EventFormatError(f"unsupported envelope version: {envelope.get('version')!r}")

    event_id = _as_uuid(envelope.get("eventId"), "eventId")
    player_id = _as_uuid(envelope.get("playerId"), "playerId")
    occurred_at = _as_instant(envelope.get("occurredAt"), "occurredAt")

    payload = envelope.get("payload")
    if not isinstance(payload, dict):
        raise EventFormatError("payload is missing or not an object")
    nickname = payload.get("nickname")
    if not isinstance(nickname, str) or not nickname:
        raise EventFormatError(
            "payload.nickname is missing — player-session-service must publish nickname (see README)"
        )
    total_score = _as_int(payload.get("totalScore"), "payload.totalScore")
    levels_passed = _as_int(payload.get("levelsPassed"), "payload.levelsPassed")
    if total_score < 0 or levels_passed < 0:
        raise EventFormatError("negative score in payload")

    return {
        "event_id": event_id,
        "player_id": player_id,
        "nickname": nickname,
        "total_score": total_score,
        "levels_passed": levels_passed,
        "achieved_at": occurred_at,
    }


class ProjectionService:
    def __init__(self, db: Database, cache: LeaderboardCache) -> None:
        self._db = db
        self._cache = cache

    async def handle(self, envelope: dict[str, Any]) -> str:
        """-> 'applied' | 'duplicate'. EventFormatError/Exception — сигналы для retry/DLQ."""
        fields = parse_level_completed(envelope)
        row = await self._db.apply_level_completed(**fields)
        if row is None:
            logger.debug("duplicate event %s skipped", fields["event_id"])
            return "duplicate"
        try:
            await self._cache.apply(row)
        except Exception:
            # Postgres уже закоммичен — Redis догонит перестройкой проекции на чтении.
            logger.exception("redis projection failed for player %s", row["player_id"])
        logger.info(
            "player %s projected: totalScore=%s levelsPassed=%s",
            row["player_id"],
            row["total_score"],
            row["levels_passed"],
        )
        return "applied"
