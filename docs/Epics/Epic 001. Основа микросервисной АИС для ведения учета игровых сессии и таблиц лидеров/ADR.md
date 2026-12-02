---
title: ADR
type: note
permalink: knowledge-studgeon-backend/epics/epic-001.-osnova-mikroservisnoi-ais-dlia-vedeniia-ucheta-igrovykh-sessii-i-tablits-liderov/adr
parent: '[[Epic 001]]'
---
# ADR
Короткий журнал решений. Статус: `accepted` — уже договорились, `proposed` — предлагается по умолчанию.
## Решения

| ID | Решение | Статус |
|---|---|---|
| ADR-001 | Свои JWT вместо Keycloak | accepted |
| ADR-002 | Восстановление аккаунта не делаем | accepted |
| ADR-003 | Access JWT + opaque refresh с rotation | accepted |
| ADR-004 | Новая сессия → старая `ABANDONED`, история сохраняется | accepted |
| ADR-005 | Лидерборд — пожизненная стата: сумма очков и число уровней | accepted |
| ADR-006 | Postgres — источник истины, Redis — проекция | accepted |
| ADR-007 | Kafka + outbox для обновления лидерборда | accepted |
| ADR-008 | Осознанно отказываемся от `Idempotency-Key` в MVP | accepted |
| ADR-009 | Проверка времени через `available_at`, без in-memory состояния | accepted |
| ADR-010 | У игрока максимум одна `ACTIVE` сессия | accepted |
| ADR-011 | Подпись access-токена — RS256 | proposed |
| ADR-012 | Java 21 + Spring Boot 3.x + Maven, монорепозиторий | proposed |
| ADR-013 | Каталог уровней — версионированный YAML в репозитории | proposed |
| ADR-014 | Узел открывается, когда пройдены все предшественники (AND) | proposed |
| ADR-015 | Удаление аккаунта — вне MVP | proposed |

## Следствия
- **ADR-001**: Keycloak убираем из `Scope` и compose. Оба сервиса валидируют один JWT.
- **ADR-002**: потеря refresh-токена = потеря аккаунта. Это известное ограничение, не баг.
- **ADR-004**: история сессий хранится, лидерборд от abandonment не зависит.
- **ADR-005**: повторное прохождение уровней тоже даёт очки. Храним `catalog_level_id` и `is_first_completion`, чтобы позже перейти на подсчёт уникальных уровней.
- **ADR-006**: session-сервис пишет в свою БД, leaderboard-сервис — в свою read-model; Redis можно перестроить.
- **ADR-008**: `Idempotency-Key` не делаем: своя реализация долгая, а риск ошибок выше пользы. Повторный `POST /accounts` или `POST /me/sessions` может создать дубль. Дубли уровней не возникают: `UNIQUE (session_id, node_id)` и дедуп событий по `eventId` остаются.
- **ADR-009**: время считаем от `node_states.available_at` до завершения, по часам БД.
## Открытые вопросы

| ID | Вопрос | Дефолт |
|---|---|---|
| Q-1 | Считать ли повторные прохождения? | Да, но храним флаги для будущего перехода |
| Q-2 | TTL access-токена? | 30 минут |
| Q-3 | Где read-model лидерборда? | Отдельная схема в том же Postgres |
| Q-4 | Нужен ли admin-reset для демо? | CLI-скрипт, не API |
