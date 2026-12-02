---
title: Domain Model
type: note
permalink: knowledge-studgeon-backend/epics/epic-001.-osnova-mikroservisnoi-ais-dlia-vedeniia-ucheta-igrovykh-sessii-i-tablits-liderov/domain-model
parent: '[[Epic 001]]'
---

# Domain Model

Два контекста: игровые сессии (источник истины) и лидерборд (read model).

## Сущности

| Сущность | Контекст | Карточка |
|---|---|---|
| Player | сессии | [[Player]] |
| RefreshToken | auth | [[RefreshToken]] |
| GameSession | сессии | [[GameSession]] |
| LevelNode | сессии | [[LevelNode]] |
| NodeState | сессии | [[NodeState]] |
| LevelCompletion | сессии | [[LevelCompletion]] |
| LevelCatalogEntry | каталог | [[LevelCatalogEntry]] |
| LeaderboardEntry | лидерборд | [[LeaderboardEntry]] |
| OutboxEvent | интеграция | [[OutboxEvent]] |

## Связи

- Player 1—N RefreshToken
- Player 1—N GameSession
- GameSession 1—N LevelNode
- LevelNode 1—1 NodeState
- GameSession 1—N LevelCompletion
- LevelCompletion N—1 LevelCatalogEntry
- Player 1—0..1 LeaderboardEntry
- GameSession 1—N OutboxEvent

## Инварианты

- `nickname` уникален без учёта регистра.
- У игрока максимум одна `ACTIVE` сессия.
- Roadmap — снапшот, после создания не меняется.
- Узел проходит только `LOCKED → AVAILABLE → PASSED`.
- `(session_id, node_id)` уникальна в `LevelCompletion`.
- Очки за завершение не меняются; формула версионируется.
- События несут абсолютные значения, а не дельты.

## Состояния

```text
GameSession: ACTIVE → COMPLETED | ABANDONED
NodeState:   LOCKED → AVAILABLE → PASSED
```