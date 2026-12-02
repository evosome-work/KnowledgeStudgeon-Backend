"""Чтение лидерборда: Redis-проекция с тайбрейком и рангом me."""

from __future__ import annotations

import logging
from typing import Any

from redis.exceptions import RedisError

from ..cache.redis_store import LeaderboardCache
from ..core.auth import PlayerPrincipal
from ..core.errors import ApiError
from ..db.database import Database

logger = logging.getLogger("ks.leaderboard.service")


class LeaderboardQueryService:
    def __init__(self, db: Database, cache: LeaderboardCache) -> None:
        self._db = db
        self._cache = cache

    async def get(
        self,
        top: int,
        include_me: bool,
        principal: PlayerPrincipal | None,
    ) -> dict[str, Any]:
        try:
            await self._ensure_projection()
            raw = await self._cache.top(top)
            entries = await self._entries(raw)
            me = await self._me(principal) if (include_me and principal) else None
            return {"entries": entries, "me": me}
        except RedisError as exc:
            # Деградация: Redis упал -> лидерборд 503, игра работает (Non-functional).
            logger.error("redis unavailable: %s", exc)
            raise ApiError.unavailable("Redis projection is not reachable") from exc

    async def _ensure_projection(self) -> None:
        """Redis пуст, а записи в Postgres есть (флеш/потеря тома) — перестроить проекцию."""
        if await self._cache.size() > 0:
            return
        rows = await self._db.all_stats()
        if rows:
            await self._cache.rebuild(rows)

    async def _entries(self, raw: list[tuple[str, int]]) -> list[dict[str, Any]]:
        ids = [pid for pid, _ in raw]
        stats = await self._cache.stats_many(ids)
        items: list[dict[str, Any]] = []
        for (pid, score), data in zip(raw, stats):
            data = data or {}
            items.append(
                {
                    "playerId": pid,
                    "nickname": data.get("nickname", ""),
                    "totalScore": int(data.get("totalScore", score)),
                    "levelsPassed": int(data.get("levelsPassed", 0)),
                    "achievedAt": data.get("achievedAt", ""),
                }
            )
        # Сортировка: totalScore desc -> levelsPassed desc -> achievedAt asc.
        # ZREVANGE даёт score desc; тайбрейки доупорядочиваем внутри равных счётов.
        items.sort(key=lambda e: (-e["totalScore"], -e["levelsPassed"], e["achievedAt"]))
        return [
            {
                "rank": index + 1,
                "playerId": item["playerId"],
                "nickname": item["nickname"],
                "totalScore": item["totalScore"],
                "levelsPassed": item["levelsPassed"],
            }
            for index, item in enumerate(items)
        ]

    async def _me(self, principal: PlayerPrincipal) -> dict[str, Any] | None:
        pid = str(principal.player_id)
        rank = await self._cache.rank(pid)
        if rank is None:
            return None  # нет завершений -> me: null
        data = await self._cache.stats(pid) or {}
        return {
            "rank": rank,
            "totalScore": int(data.get("totalScore", 0)),
            "levelsPassed": int(data.get("levelsPassed", 0)),
        }
