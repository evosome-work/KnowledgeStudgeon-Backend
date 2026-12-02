---
parent: '[[Epic 001]]'
permalink: diploma/any-3
title: Scope
type: note
---
# Scope
## Входит
### player-session-service
- `POST /accounts` — аккаунт по никнейму, access + refresh.
- `POST /auth/token` — refresh → новый access + refresh (rotation).
- `POST /auth/logout` — отзыв refresh.
- `GET /me` — профиль и статистика.
- `POST /me/sessions` — новая сессия; старая `ABANDONED`.
- `GET /me/sessions/current` — текущая сессия и roadmap.
- `POST /me/sessions/{id}/levels/{nodeId}/completions` — завершение уровня.
- Одна `ACTIVE` сессия на игрока; история сессий сохраняется.
### leaderboard-service
- `GET /leaderboard?top=&include-me=` — пожизненная стата: сумма очков и число уровней.
- `include-me` требует аутентификацию.
### Инфраструктура
- Postgres — источник истины.
- Redis — проекция лидерборда.
- Kafka + outbox — события сессий.
- Docker Compose.
- Flyway, OpenAPI, healthchecks, метрики.
## Не входит
- Keycloak и SSO.
- Восстановление аккаунта.
- Удаление аккаунта (вне MVP).
- API Gateway, Eureka.
- `Idempotency-Key` — отложено; повторные POST на уровне API не защищены.
- Код игры, админка, модерация ников.
- Достижения, matchmaking, push, i18n.