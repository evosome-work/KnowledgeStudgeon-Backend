---
title: Test Plan & DoD
type: note
permalink: knowledge-studgeon-backend/epics/epic-001.-osnova-mikroservisnoi-ais-dlia-vedeniia-ucheta-igrovykh-sessii-i-tablits-liderov/test-plan-do-d
parent: '[[Epic 001]]'
---

# Test Plan & DoD

## Unit
- нормализация и уникальность ника;
- формула очков;
- генерация roadmap: tiers, DAG, AND-разблокировка;
- проверка `min_duration`.
## Integration
Testcontainers: Postgres, Redis, Kafka.
- регистрация → refresh → logout;
- создание сессии и замена старой;
- завершение уровня и разблокировка;
- Kafka → read model → Redis.
## Concurrency
- два одинаковых ника одновременно;
- два `POST /sessions` подряд — одна активная сессия;
- два завершения одного узла;
- повтор события в Kafka.
## Contract / E2E
- OpenAPI-валидация ответов;
- `compose up` + demo script.
## DoD
- [ ] код и миграции в репозитории;
- [ ] тесты зелёные;
- [ ] OpenAPI обновлён;
- [ ] compose поднимается с нуля;
- [ ] demo script проходит;
- [ ] логи и метрики есть;
- [ ] ограничения описаны в заметках.