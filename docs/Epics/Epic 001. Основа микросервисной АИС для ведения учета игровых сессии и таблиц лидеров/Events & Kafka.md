---
title: Events & Kafka
type: note
permalink: knowledge-studgeon-backend/epics/epic-001.-osnova-mikroservisnoi-ais-dlia-vedeniia-ucheta-igrovykh-sessii-i-tablits-liderov/events-kafka
parent: '[[Epic 001]]'
---

# Events & Kafka

## Envelope
```json
{
  "eventId": "uuid",
  "type": "level.completed",
  "version": 1,
  "occurredAt": "2026-11-30T12:00:00Z",
  "producer": "player-session-service",
  "playerId": "uuid",
  "payload": {}
}
```
## Топики

| Топик | Когда |
|---|---|
| player.created.v1 | регистрация |
| session.started.v1 | новая сессия |
| session.abandoned.v1 | старая сессия закрыта |
| session.completed.v1 | все уровни пройдены |
| level.completed.v1 | уровень завершён |
| dlq.v1 | необработанные события |

Ключ — `playerId`, чтобы сохранить порядок по игроку.
## Outbox
- Событие пишется в БД в одной транзакции с бизнес-изменением.
- Publisher читает `PENDING` и отправляет в Kafka.
- At-least-once; consumer идемпотентен по `eventId`.
## Consumer
- Leaderboard: dedup по `eventId` + абсолютные значения.
- `ZADD GT` не откатывает счёт.
- Ошибка → retry, затем DLQ.
- Лаг виден в метриках.
## Пример LevelCompleted
```json
{
  "eventId": "uuid",
  "type": "level.completed",
  "version": 1,
  "occurredAt": "2026-11-30T12:00:00Z",
  "producer": "player-session-service",
  "playerId": "uuid",
  "payload": {
    "sessionId": "uuid",
    "nodeId": "uuid",
    "tier": 2,
    "points": 200,
    "totalScore": 3200,
    "levelsPassed": 11
  }
}
```