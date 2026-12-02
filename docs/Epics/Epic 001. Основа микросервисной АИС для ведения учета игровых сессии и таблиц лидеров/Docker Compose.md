---
title: Docker Compose
type: note
permalink: knowledge-studgeon-backend/epics/epic-001.-osnova-mikroservisnoi-ais-dlia-vedeniia-ucheta-igrovykh-sessii-i-tablits-liderov/docker-compose
parent: '[[Epic 001]]'
---

# Docker Compose

## Сервисы

| Сервис | Порт | Примечание |
|---|---|---|
| postgres | 5432 | одна БД, две схемы |
| redis | 6379 | AOF |
| kafka | 9092 | KRaft, один брокер |
| player-session-service | 8081 | Java 21 |
| leaderboard-service | 8082 | Java 21 |

## Env

- `POSTGRES_*`
- `JWT_PRIVATE_KEY_PATH`, `JWT_PUBLIC_KEY_PATH`
- `KAFKA_BOOTSTRAP_SERVERS`
- `REDIS_HOST`, `REDIS_PORT`

`.env.example` в репозитории, реальный `.env` — в `.gitignore`.

## Healthchecks

- postgres: `pg_isready`
- redis: `redis-cli ping`
- kafka: `kafka-topics --list`
- сервисы: `/actuator/health/readiness`

`depends_on: condition: service_healthy`.

## Ключи

```bash
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out jwt-private.pem
openssl rsa -pubout -in jwt-private.pem -out jwt-public.pem
```

## Seed / reset

- seed каталога уровней при старте;
- скрипт `demo-reset` для очистки игроков и лидерборда.