---
title: LeaderboardEntry
type: note
permalink: knowledge-studgeon-backend/shared/domain/entity-cards/leaderboard-entry
parent: '[[Domain Model]]'
---
- Контекст: лидерборд, сервер
- Суть: Готовая строка таблицы лидеров: никнейм, сумма очков и число пройденных уровней. Обновляется асинхронно из событий, чтобы чтение рейтинга было быстрым.
- Идентичность сущности: playerId
- Свойства сущности
    - player: Player – игрок (логическая связь).
    - nickname: строка – денормализованное имя.
    - totalScore: число – сумма всех очков.
    - levelsPassed: число – всего пройдено уровней.
    - updatedAt: timestamp – последнее обновление.
- Инварианты свойств сущности
    - totalScore ≥ 0.
    - levelsPassed ≥ 0.
    - totalScore и levelsPassed не уменьшаются.
- Жизненный цикл сущности
    - Создаётся при первом завершении уровня.
    - Обновляется событиями из Kafka.
- Статусы/состояния сущности
    - N/A.