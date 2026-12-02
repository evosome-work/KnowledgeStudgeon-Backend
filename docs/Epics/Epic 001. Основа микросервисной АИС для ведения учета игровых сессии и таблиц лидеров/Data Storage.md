---
title: Data Storage
type: note
permalink: knowledge-studgeon-backend/epics/epic-001.-osnova-mikroservisnoi-ais-dlia-vedeniia-ucheta-igrovykh-sessii-i-tablits-liderov/data-storage
parent: '[[Epic 001]]'
---
# Data Storage
## Postgres
Один инстанс, две БД/схемы: `session` и `leaderboard`.
### session

| Таблица | Ключевые поля |
|---|---|
| players | id, nickname, created_at, status |
| refresh_tokens | id, player_id, token_hash, family_id, expires_at, revoked_at |
| game_sessions | id, player_id, status, started_at, finished_at, abandoned_at, score, scoring_version, catalog_version, seed |
| level_nodes | id, session_id, catalog_level_id, tier, next_ids |
| node_states | session_id, node_id, state, available_at, completed_at |
| level_completions | id, session_id, node_id, player_id, tier, points, scoring_version, catalog_level_id, is_first_completion, completed_at |
| outbox_events | id, aggregate_id, type, payload, created_at, published_at, attempts |
### leaderboard

| Таблица | Ключевые поля |
|---|---|
| leaderboard_entries | player_id, nickname, total_score, levels_passed, updated_at |
| processed_events | event_id, processed_at |
## Ограничения
- `UNIQUE (lower(nickname))`.
- `UNIQUE (player_id) WHERE status = 'ACTIVE'` для сессий.
- `UNIQUE (session_id, node_id)` для completions.
- Индексы: `level_completions(player_id)`, `outbox_events(published_at)`.
## Redis
- `lb:global` — ZSET, member=playerId, score=totalScore.
- `lb:player:{id}` — hash: nickname, levelsPassed, updatedAt.
- TTL нет; перестраивается из Postgres.
## Миграции
Flyway. Каталог уровней — seed-миграция из YAML.
## Восстановление
1. Redis потерян → перестроить из `leaderboard_entries`.
2. Read-model потеряна → replay Kafka.
3. Всё потеряно → replay из outbox/снапшота session-сервиса.