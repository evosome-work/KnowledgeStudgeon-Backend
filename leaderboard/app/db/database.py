"""Доступ к read-model (asyncpg, схема leaderboard). Postgres — источник истины (ADR-006)."""

from __future__ import annotations

import logging
from datetime import datetime
from pathlib import Path
from typing import Any
from uuid import UUID

import asyncpg

logger = logging.getLogger("ks.leaderboard.db")

SCHEMA_PATH = Path(__file__).with_name("schema.sql")

# Абсолютные значения из события + GREATEST: поздние/повторные события не откатывают стату.
UPSERT_PLAYER_STATS = """
INSERT INTO leaderboard.player_stats
        (player_id, nickname, total_score, levels_passed, achieved_at, updated_at)
VALUES ($1, $2, $3, $4, $5, now())
ON CONFLICT (player_id) DO UPDATE SET
    nickname      = EXCLUDED.nickname,
    total_score   = GREATEST(leaderboard.player_stats.total_score, EXCLUDED.total_score),
    levels_passed = GREATEST(leaderboard.player_stats.levels_passed, EXCLUDED.levels_passed),
    achieved_at   = CASE WHEN EXCLUDED.total_score > leaderboard.player_stats.total_score
                         THEN EXCLUDED.achieved_at
                         ELSE leaderboard.player_stats.achieved_at END,
    updated_at    = now()
RETURNING player_id, nickname, total_score, levels_passed, achieved_at
"""


class Database:
    def __init__(self, pool: asyncpg.Pool) -> None:
        self._pool = pool

    @classmethod
    async def create(cls, dsn: str) -> Database:
        pool = await asyncpg.create_pool(dsn, min_size=1, max_size=5)
        return cls(pool)

    async def close(self) -> None:
        await self._pool.close()

    async def init_schema(self) -> None:
        async with self._pool.acquire() as conn:
            await conn.execute(SCHEMA_PATH.read_text(encoding="utf-8"))
        logger.info("schema leaderboard initialized")

    async def ping(self) -> bool:
        try:
            async with self._pool.acquire(timeout=2):
                return True
        except Exception:
            return False

    async def apply_level_completed(
        self,
        *,
        event_id: UUID,
        player_id: UUID,
        nickname: str,
        total_score: int,
        levels_passed: int,
        achieved_at: datetime,
    ) -> dict[str, Any] | None:
        """Одна транзакция: дедуп по eventId + upsert. None -> событие уже обработано."""
        async with self._pool.acquire() as conn, conn.transaction():
            status = await conn.execute(
                "INSERT INTO leaderboard.consumed_events (event_id, topic) "
                "VALUES ($1, $2) ON CONFLICT (event_id) DO NOTHING",
                event_id,
                "level.completed",
            )
            if status.split()[-1] == "0":
                return None
            row = await conn.fetchrow(
                UPSERT_PLAYER_STATS,
                player_id,
                nickname,
                total_score,
                levels_passed,
                achieved_at,
            )
            return dict(row)

    async def all_stats(self) -> list[dict[str, Any]]:
        async with self._pool.acquire() as conn:
            rows = await conn.fetch(
                "SELECT player_id, nickname, total_score, levels_passed, achieved_at "
                "FROM leaderboard.player_stats "
                "ORDER BY total_score DESC, levels_passed DESC, achieved_at ASC"
            )
            return [dict(r) for r in rows]
