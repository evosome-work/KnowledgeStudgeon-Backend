---
title: OutboxEvent
type: note
permalink: knowledge-studgeon-backend/shared/domain/entity-cards/outbox-event
parent: '[[Domain Model]]'
---
- Контекст: интеграция, сервер
- Суть: Исходящее событие, записанное в одной транзакции с бизнес-изменением. Гарантирует, что прогресс и событие для лидерборда не разойдутся, даже если Kafka недоступна.
- Идентичность сущности: id (UUID)
- Свойства сущности
    - aggregateId: UUID – id агрегата (например, sessionId).
    - type: строка – тип события.
    - payload: JSON – тело события.
    - createdAt: timestamp.
    - publishedAt: timestamp – nullable.
    - attempts: число – попытки публикации.
- Инварианты свойств сущности
    - type – not null.
    - publishedAt либо null, либо не раньше createdAt.
- Жизненный цикл сущности
    - Создаётся в транзакции с бизнес-изменением.
    - Публикуется publisher'ом и помечается `publishedAt`.
- Статусы/состояния сущности
    - `PENDING`, `PUBLISHED`, `FAILED`.