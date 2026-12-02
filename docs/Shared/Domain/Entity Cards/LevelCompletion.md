---
title: LevelCompletion
type: note
permalink: knowledge-studgeon-backend/shared/domain/entity-cards/level-completion
parent: '[[Domain Model]]'
---

- Контекст: игра, сервер
- Суть: Факт прохождения уровня: кто, какой узел, сколько очков и когда. Не меняется после создания и служит источником статистики и лидерборда.
- Идентичность сущности: id (UUID); уникальна пара (sessionId, nodeId)
- Свойства сущности
    - session: GameSession – сессия.
    - node: LevelNode – пройденный узел.
    - player: Player – игрок.
    - tier: число – сложность.
    - points: число – начисленные очки.
    - scoringVersion: строка – версия формулы.
    - catalogLevelId: строка – идентификатор уровня в каталоге.
    - isFirstCompletion: boolean – первое прохождение этого уровня игроком.
    - completedAt: timestamp.
- Инварианты свойств сущности
    - (sessionId, nodeId) – уникальна.
    - points ≥ 0.
    - tier ≥ 1.
    - points и completedAt не меняются.
- Жизненный цикл сущности
    - Создаётся при завершении уровня.
    - Не удаляется.
- Статусы/состояния сущности
    - N/A.