---
parent: '[[Epic 001]]'
permalink: diploma/any-1
title: Endpoints
type: note
---

# Endpoints
Общие правила — [[API Conventions]]. Авторизация: `Authorization: Bearer <access>`.
## POST /api/v1/accounts
Создать аккаунт.
Тело: `{ "nickname": "player" }`
`201`:
```json
{
  "player": { "id": "...", "nickname": "player" },
  "accessToken": "...",
  "refreshToken": "rt_...",
  "tokenType": "Bearer",
  "expiresIn": 1800
}
```
`409 NICKNAME_TAKEN` + `suggestions`.
## POST /api/v1/auth/token
Обменять refresh на новую пару.
Тело: `{ "refreshToken": "rt_..." }`
`200`:
```json
{
  "accessToken": "...",
  "refreshToken": "rt_...",
  "tokenType": "Bearer",
  "expiresIn": 1800
}
```
`401 INVALID_GRANT`.
## POST /api/v1/auth/logout
Тело: `{ "refreshToken": "rt_..." }`
`204`.
## GET /api/v1/me
`200`:
```json
{
  "id": "...",
  "nickname": "player",
  "totalScore": 3200,
  "levelsPassed": 11,
  "createdAt": "2026-11-30T12:00:00Z"
}
```
`401`.
## POST /api/v1/me/sessions
Создать новую сессию; старая `ACTIVE` → `ABANDONED`.
`201`:
```json
{
  "id": "...",
  "status": "ACTIVE",
  "startedAt": "2026-11-30T12:00:00Z",
  "score": 0,
  "roadmap": {
    "catalogVersion": "1",
    "nodes": [
      {
        "id": "...",
        "tier": 1,
        "catalogLevelId": "core.levelTypes.example",
        "next": ["..."]
      }
    ]
  },
  "nodeStates": {
    "<uuid>": { "state": "AVAILABLE" },
    "<uuid>": { "state": "LOCKED" }
  }
}
```
`401`.
## GET /api/v1/me/sessions/current
`200` — та же форма, что у `POST /me/sessions`.
`404 NO_ACTIVE_SESSION`.
## GET /api/v1/me/sessions
История сессий.
`200`:
```json
[
  {
    "id": "...",
    "status": "ABANDONED",
    "startedAt": "...",
    "finishedAt": null,
    "abandonedAt": "...",
    "score": 1200
  }
]
```
## POST /api/v1/me/sessions/{sessionId}/levels/{nodeId}/completions
Завершить уровень.
Тело: `{}` (время клиента не доверяем).
`200`:
```json
{
  "nodeId": "...",
  "state": "PASSED",
  "points": 200,
  "sessionScore": 3200,
  "totalScore": 12500,
  "levelsPassed": 42,
  "sessionStatus": "ACTIVE",
  "nextUnlocked": ["..."]
}
```
Ошибки:
- `404 NODE_NOT_FOUND`
- `409 SESSION_NOT_ACTIVE`
- `409 NODE_LOCKED`
- `422 LEVEL_TOO_FAST`
- повтор — `200` с тем же результатом
## GET /api/v1/leaderboard
Query: `top` (default 10, max 100), `include-me` (boolean).
`200`:
```json
{
  "entries": [
    {
      "rank": 1,
      "playerId": "...",
      "nickname": "player",
      "totalScore": 12500,
      "levelsPassed": 42
    }
  ],
  "me": {
    "rank": 17,
    "totalScore": 3200,
    "levelsPassed": 11
  }
}
```
`include-me=true` без токена → `401`.
## Служебные
- `GET /actuator/health/liveness`
- `GET /actuator/health/readiness`