---
title: API Conventions
type: note
permalink: knowledge-studgeon-backend/epics/epic-001.-osnova-mikroservisnoi-ais-dlia-vedeniia-ucheta-igrovykh-sessii-i-tablits-liderov/api-conventions
parent: '[[Epic 001]]'
---
# API Conventions
## База
- `/api/v1`, JSON, camelCase.
- Время — UTC ISO-8601 (`2026-11-30T12:00:00Z`).
- Авторизация: `Authorization: Bearer <access>`.
## Ошибки
```json
{
  "title": "Nickname is already taken",
  "status": 409,
  "code": "NICKNAME_TAKEN",
  "detail": "Nickname 'player' is already in use",
  "suggestions": ["player_17", "player_x"]
}
```
Коды: `NICKNAME_TAKEN`, `NICKNAME_INVALID`, `INVALID_TOKEN`, `INVALID_GRANT`, `NO_ACTIVE_SESSION`, `NODE_NOT_FOUND`, `NODE_LOCKED`, `LEVEL_ALREADY_COMPLETED`, `LEVEL_TOO_FAST`, `SESSION_NOT_ACTIVE`, `RATE_LIMITED`, `VALIDATION_ERROR`.
## Статусы

| Код | Когда |
|---|---|
| 200 | чтение |
| 201 | создан ресурс |
| 204 | logout |
| 400 | невалидный запрос |
| 401 | нет или плохой токен |
| 403 | нет прав |
| 404 | нет ресурса |
| 409 | конфликт состояния |
| 422 | семантическая ошибка |
| 429 | rate limit |
| 5xx | ошибка сервера |
## Лимиты
- nickname: 3–20 символов, `[a-zA-Z0-9_]`.
- `top`: default 10, max 100.
- Тело запроса: до 16 KB.