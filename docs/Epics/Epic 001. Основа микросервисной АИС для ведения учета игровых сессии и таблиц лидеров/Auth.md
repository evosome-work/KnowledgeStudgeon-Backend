---
title: Auth
type: note
permalink: knowledge-studgeon-backend/epics/epic-001.-osnova-mikroservisnoi-ais-dlia-vedeniia-ucheta-igrovykh-sessii-i-tablits-liderov/auth
parent: '[[Epic 001]]'
---
# Auth
## Решение
Свои JWT, без Keycloak. Оба сервиса доверяют одному access-токену.
## Токены

| Токен   | Формат           | TTL      | Где хранится               |
| ------- | ---------------- | -------- | -------------------------- |
| access  | JWT RS256        | 30 минут | только у клиента           |
| refresh | opaque, 32 байта | 60 дней  | у клиента и хэш в Postgres |
## Access JWT
Claims: `iss=ks-auth`, `sub=playerId`, `aud=ks-api`, `iat`, `exp`, `jti`, `nickname`, `typ=access`.
RS256, `kid` в заголовке. Приватный ключ только у session-service, публичный — у обоих сервисов.
## Refresh
- `rt_<base64url>`, в БД только SHA-256.
- Rotation при каждом refresh: старый revoked, новый с тем же `familyId`.
- Несколько активных refresh на игрока разрешено (устройства).
- Reuse detection в MVP не включаем, чтобы не блокировать детей.
## Потоки
1. `POST /accounts` → player + access + refresh.
2. `POST /auth/token` + refresh → новый access + refresh.
3. `POST /auth/logout` + refresh → revoke.
## Валидация
- session-service: Spring Security resource server.
- leaderboard-service: тот же публичный ключ, stateless.
- 401 + `WWW-Authenticate: Bearer`.
## Ограничения
- Нет recovery: потеря refresh = потеря аккаунта. Осознанно.
- Access не отзывается до `exp`; поэтому TTL короткий.
- Refresh-токены не логируем.