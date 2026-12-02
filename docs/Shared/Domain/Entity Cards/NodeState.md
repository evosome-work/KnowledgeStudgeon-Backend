---
title: NodeState
type: note
permalink: knowledge-studgeon-backend/shared/domain/entity-cards/node-state
parent: '[[Domain Model]]'
---

- Контекст: roadmap, сервер
- Суть: Изменяемый прогресс по узлу: открыт ли он, пройден ли и когда. Отделяет структуру roadmap от состояния прохождения.
- Идентичность сущности: (sessionId, nodeId)
- Свойства сущности
    - session: GameSession – сессия.
    - node: LevelNode – узел.
    - state: перечисление – `LOCKED` / `AVAILABLE` / `PASSED`.
    - availableAt: timestamp – когда узел стал доступен, nullable.
    - completedAt: timestamp – когда пройден, nullable.
- Инварианты свойств сущности
    - `AVAILABLE` и `PASSED` требуют availableAt.
    - `PASSED` требует completedAt.
    - completedAt ≥ availableAt.
- Жизненный цикл сущности
    - Создаётся вместе с сессией.
    - Меняется при разблокировке и прохождении.
- Статусы/состояния сущности
    - `LOCKED`, `AVAILABLE`, `PASSED`.