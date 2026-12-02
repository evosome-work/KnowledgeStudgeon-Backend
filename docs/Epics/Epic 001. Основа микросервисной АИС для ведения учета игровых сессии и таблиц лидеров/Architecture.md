---
title: Architecture
type: note
permalink: knowledge-studgeon-backend/epics/epic-001.-osnova-mikroservisnoi-ais-dlia-vedeniia-ucheta-igrovykh-sessii-i-tablits-liderov/architecture
parent: '[[Epic 001]]'
---
# Architecture
## Контекст
Клиент → player-session-service (аккаунт, auth, сессии) и leaderboard-service (таблица лидеров). У каждого сервиса своя БД; Redis — проекция лидерборда; Kafka — события сессий.
## Сервисы

| Сервис | Ответственность | Хранилище |
|---|---|---|
| player-session-service | аккаунты, JWT, refresh, сессии, roadmap, завершения уровней | Postgres |
| leaderboard-service | read model лидерборда, top / include-me | Postgres + Redis |
## Потоки
1. Регистрация: клиент → session-service → player + refresh → access.
2. Refresh: refresh → новый access + refresh (rotation).
3. Старт сессии: старая `ABANDONED`, новая `ACTIVE`, roadmap-снапшот.
4. Завершение уровня: проверки → completion + очки + outbox → Kafka.
5. Лидерборд: consumer → read model + Redis; клиент читает leaderboard-service.
## Консистентность
- Запись сессий — strong, Postgres.
- Лидерборд — eventual: Kafka → read model → Redis, задержка секунды.
- Ответ на завершение уровня содержит очки из session-service; лидерборд догоняет.
## Схема
```mermaid
flowchart LR
  C[Клиент] --> S[player-session-service]
  C --> L[leaderboard-service]
  S --> P[(Postgres)]
  S --> K[Kafka]
  K --> L
  L --> LP[(Postgres read model)]
  L --> R[(Redis)]
```
## Почему так
- Два сервиса: разные профили нагрузки и консистентности.
- Kafka: развязка, буферизация, replay.
- Redis: ZSET и O(log N) для рейтинга.
- Без Gateway/Eureka/Keycloak: для двух сервисов хватает статической конфигурации и своих JWT.
## Деградация
- Redis упал → лидерборд 503, игра работает.
- Kafka упал → outbox копится, игра работает, лидерборд отстаёт.
- Postgres сессий упал → auth/сессии 503, публичный лидерборд работает.