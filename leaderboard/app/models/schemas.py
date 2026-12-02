"""Схемы ответов (camelCase — API Conventions)."""

from __future__ import annotations

from pydantic import BaseModel


class LeaderboardEntry(BaseModel):
    rank: int
    playerId: str
    nickname: str
    totalScore: int
    levelsPassed: int


class MeEntry(BaseModel):
    rank: int
    totalScore: int
    levelsPassed: int


class LeaderboardResponse(BaseModel):
    entries: list[LeaderboardEntry]
    me: MeEntry | None = None


class ApiErrorBody(BaseModel):
    title: str
    status: int
    code: str
    detail: str | None = None
    suggestions: list[str] | None = None
