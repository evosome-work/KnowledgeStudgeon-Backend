---
title: Non-functional
type: note
permalink: knowledge-studgeon-backend/epics/epic-001.-osnova-mikroservisnoi-ais-dlia-vedeniia-ucheta-igrovykh-sessii-i-tablits-liderov/non-functional
parent: '[[Epic 001]]'
---
# Non-functional
## Безопасность
- RS256, TTL access 30 минут, rotation refresh.
- CORS только для клиентских origin.
- Секреты — .env, не в git. Добавим .env.example
- Токены не логируем.
- `Cache-Control: no-store` на ответах с токенами.
## Лимиты
- nickname: 3–20, `[a-zA-Z0-9_]`.
- `top`: 10 / max 100.
- Тело запроса: 16 KB.
- Завершений уровня: не чаще 1 в 30 секунд на игрока.
## Наблюдаемость
- Actuator health/liveness/readiness.
- Micrometer → Prometheus.
- Структурные логи + correlation-id (проброс в Kafka headers).
- Метрики: completions, leaderboard updates, consumer lag.
## Деградация
- Redis down → лидерборд 503, игра работает.
- Kafka down → outbox растёт, игра работает.
- Session Postgres down → auth/сессии 503, публичный лидерборд работает.
## Цели
- p95 чтения < 200 ms, записи < 300 ms.
- Лаг лидерборда < 5 секунд в норме.
- Демо: 100 одновременных игроков.