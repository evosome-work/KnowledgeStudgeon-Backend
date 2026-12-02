---
title: LevelNode
type: note
permalink: knowledge-studgeon-backend/shared/domain/entity-cards/level-node
parent: '[[Domain Model]]'
---

- Контекст: roadmap, сервер
- Суть: Конкретный уровень в дорожной карте: сложность, тип и связи со следующими узлами. После генерации roadmap узел не меняется.
- Идентичность сущности: id (UUID)
- Свойства сущности
    - session: GameSession – к какой сессии относится.
    - catalogLevel: LevelCatalogEntry – тип уровня.
    - tier: число – сложность, 1..N.
    - next: список LevelNode – следующие узлы.
- Инварианты свойств сущности
    - session – not null.
    - tier ≥ 1.
    - next содержит только узлы этой же сессии.
    - Граф без циклов.
- Жизненный цикл сущности
    - Создаётся вместе с сессией.
    - После создания не меняется.
- Статусы/состояния сущности
    - N/A, состояние хранится в [[NodeState]].