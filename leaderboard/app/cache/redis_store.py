"""Redis-проекция лидерборда: ZSET lb:global + HASH lb:player:{id} (Scoring & Leaderboard).

ZADD GT-семантика через Lua: счёт не откатывается. Источник истины — Postgres,
пустой/потерянный Redis перестраивается из БД (ADR-006).
"""

from __future__ import annotations

import logging
from datetime import datetime, timezone
from typing import Any
from uuid import UUID

import redis.asyncio as aioredis
from redis.exceptions import RedisError

logger = logging.getLogger("ks.leaderboard.cache")

GLOBAL_KEY = "lb:global"


def player_key(player_id: UUID | str) -> str:
    return f"lb:player:{player_id}"


def _iso_z(dt: datetime) -> str:
    """Фиксированный ISO-8601 UTC с Z: строковая сортировка совпадает с хронологической."""
    return dt.astimezone(timezone.utc).strftime("%Y-%m-%dT%H:%M:%S.%fZ")


# KEYS[1]=lb:global, KEYS[2]=lb:player:{id}
# ARGV[1]=member, ARGV[2]=score, ARGV[3]=nickname, ARGV[4]=totalScore,
# ARGV[5]=levelsPassed, ARGV[6]=achievedAt, ARGV[7]=updatedAt
LUA_UPDATE = """
local cur = redis.call('ZSCORE', KEYS[1], ARGV[1])
if cur == false or tonumber(ARGV[2]) >= tonumber(cur) then
  redis.call('ZADD', KEYS[1], ARGV[2], ARGV[1])
end
redis.call('HSET', KEYS[2],
  'nickname', ARGV[3],
  'totalScore', ARGV[4],
  'levelsPassed', ARGV[5],
  'achievedAt', ARGV[6],
  'updatedAt', ARGV[7])
return 1
"""


class LeaderboardCache:
    def __init__(self, url: str) -> None:
        self._redis = aioredis.from_url(url, decode_responses=True)
        self._update = self._redis.register_script(LUA_UPDATE)

    async def ping(self) -> bool:
        try:
            return await self._redis.ping()
        except RedisError:
            return False

    async def apply(self, row: dict[str, Any]) -> None:
        """Обновить проекцию финальными (после GREATEST) значениями из Postgres."""
        pid = str(row["player_id"])
        score = str(row["total_score"])
        await self._update(
            keys=[GLOBAL_KEY, player_key(pid)],
            args=[
                pid,
                score,
                row["nickname"],
                score,
                str(row["levels_passed"]),
                _iso_z(row["achieved_at"]),
                _iso_z(datetime.now(timezone.utc)),
            ],
        )

    async def top(self, limit: int) -> list[tuple[str, int]]:
        """[(player_id, score)] по убыванию счёта."""
        pairs = await self._redis.zrevrange(GLOBAL_KEY, 0, limit - 1, withscores=True)
        return [(member, int(score)) for member, score in pairs]

    async def stats_many(self, player_ids: list[str]) -> list[dict[str, str] | None]:
        if not player_ids:
            return []
        pipe = self._redis.pipeline()
        for pid in player_ids:
            pipe.hgetall(player_key(pid))
        return [data or None for data in await pipe.execute()]

    async def stats(self, player_id: str) -> dict[str, str] | None:
        data = await self._redis.hgetall(player_key(player_id))
        return data or None

    async def rank(self, player_id: str) -> int | None:
        """1-_based ранг; None — игрока нет в лидерборде."""
        rank = await self._redis.zrevrank(GLOBAL_KEY, player_id)
        return None if rank is None else rank + 1

    async def size(self) -> int:
        return await self._redis.zcard(GLOBAL_KEY)

    async def rebuild(self, rows: list[dict[str, Any]]) -> None:
        """Полная перестройка проекции из read-model."""
        if not rows:
            return
        pipe = self._redis.pipeline()
        members = {}
        for row in rows:
            pid = str(row["player_id"])
            members[pid] = row["total_score"]
            pipe.hset(
                player_key(pid),
                mapping={
                    "nickname": row["nickname"],
                    "totalScore": str(row["total_score"]),
                    "levelsPassed": str(row["levels_passed"]),
                    "achievedAt": _iso_z(row["achieved_at"]),
                    "updatedAt": _iso_z(datetime.now(timezone.utc)),
                },
            )
        pipe.zadd(GLOBAL_KEY, members)
        await pipe.execute()
        logger.info("redis projection rebuilt: %d players", len(rows))

    async def aclose(self) -> None:
        await self._redis.aclose()
