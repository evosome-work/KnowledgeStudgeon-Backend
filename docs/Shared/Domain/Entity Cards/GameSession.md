---
title: GameSession
type: note
permalink: knowledge-studgeon-backend/shared/domain/entity-cards/game-session
parent: '[[Domain Model]]'
---
- Контекст: игра, сервер
- Суть: Один заход игрока в игру со своей дорожной картой. Фиксирует прогресс конкретного прохождения; при старте новой сессии старая закрывается, но остаётся в истории.
- Идентичность сущности: id (UUID)
- Свойства сущности
    - player: Player – владелец сессии.
    - status: перечисление – `ACTIVE` / `COMPLETED` / `ABANDONED`.
    - startedAt: timestamp – начало.
    - finishedAt: timestamp – завершение, nullable.
    - abandonedAt: timestamp – отказ, nullable.
    - score: число – сумма очков за сессию.
    - scoringVersion: строка – версия формулы.
    - catalogVersion: строка – версия каталога уровней.
    - seed: число – seed генерации roadmap.
- Инварианты свойств сущности
    - player – not null.
    - У игрока максимум одна `ACTIVE` сессия.
    - score ≥ 0.
    - finishedAt только для `COMPLETED`, abandonedAt только для `ABANDONED`.
- Жизненный цикл сущности
    - Создаётся при старте новой сессии.
    - Завершается после прохождения последнего уровня.
    - Становится `ABANDONED`, если игрок начал новую сессию.
- Статусы/состояния сущности
    - `ACTIVE`, `COMPLETED`, `ABANDONED`.