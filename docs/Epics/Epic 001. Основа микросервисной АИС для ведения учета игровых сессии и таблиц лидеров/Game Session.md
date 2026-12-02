---
title: Game Session
type: note
permalink: knowledge-studgeon-backend/epics/epic-001.-osnova-mikroservisnoi-ais-dlia-vedeniia-ucheta-igrovykh-sessii-i-tablits-liderov/game-session
parent: '[[Epic 001]]'
---

# Game Session

## Агрегат

GameSession + LevelNode + NodeState + LevelCompletion. Roadmap — снапшот.

## Жизненный цикл
`ACTIVE → COMPLETED | ABANDONED`. У игрока максимум одна `ACTIVE`.
- `COMPLETED` — все узлы (уровни) пройдены.
- `ABANDONED` — игрок создал новую сессию; история сохраняется.

## Создание / замена
`POST /me/sessions` в одной транзакции:
1. старую `ACTIVE` → `ABANDONED`;
2. создать новую `ACTIVE`;
3. сгенерировать roadmap;
4. записать outbox `SessionStarted`.
Повторный `POST` создаёт новую сессию: защиты от дублей на уровне API нет.
## Roadmap
- Каталог: версионированный YAML → [[LevelCatalogEntry]].
- Генерация: tiers + DAG, seed = sessionId для воспроизводимости.
- Корневые узлы — `AVAILABLE`, остальные `LOCKED`.
- Узел открывается, когда пройдены все предшественники (AND).
## Завершение уровня
`POST /me/sessions/{sessionId}/levels/{nodeId}/completions`
Проверки:
1. сессия `ACTIVE` и принадлежит игроку;
2. узел есть в сессии;
3. state = `AVAILABLE`;
4. `now() - available_at >= min_duration(tier)`;
5. пара `(sessionId, nodeId)` ещё не завершена.
Затем: начислить очки, поставить `PASSED`, разблокировать successors, записать outbox `LevelCompleted`.
## Ошибки
- `404 NODE_NOT_FOUND`
- `409 SESSION_NOT_ACTIVE`
- `409 NODE_LOCKED`
- `422 LEVEL_TOO_FAST`
- `200` при повторе (`LEVEL_ALREADY_COMPLETED`)
## Время
- `available_at` в БД, часы БД.
- `min_duration`: tier1 — 5s, tier2 — 10s, tier3 — 20s.
- Это нижняя граница, не полноценный anti-cheat.