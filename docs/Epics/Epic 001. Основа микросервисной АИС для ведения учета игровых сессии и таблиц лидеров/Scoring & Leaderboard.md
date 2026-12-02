---
title: Scoring & Leaderboard
type: note
permalink: knowledge-studgeon-backend/epics/epic-001.-osnova-mikroservisnoi-ais-dlia-vedeniia-ucheta-igrovykh-sessii-i-tablits-liderov/scoring-leaderboard
parent: '[[Epic 001]]'
---

# Scoring & Leaderboard
## Очки
`points = base(tier)`, версия формулы — `scoring_version`.

| tier | points |
|---|---|
| 1 | 100 |
| 2 | 200 |
| 3 | 400 |

Формула может меняться; старые completions не пересчитываются.
## Пожизненная стата
- `total_score = SUM(points)` по всем завершениям игрока.
- `levels_passed = COUNT(*)` по всем завершениям.
- Учитываются и `ABANDONED`-сессии.
- Повторные прохождения дают очки; храним `catalog_level_id` и `is_first_completion` для будущего перехода на уникальные уровни.
## Сортировка
1. `total_score` desc;
2. `levels_passed` desc;
3. `achieved_at` asc.
## API
`GET /api/v1/leaderboard?top=10&include-me=true`
```json
{
  "entries": [
    { "rank": 1, "playerId": "...", "nickname": "player", "totalScore": 12500, "levelsPassed": 42 }
  ],
  "me": { "rank": 17, "totalScore": 3200, "levelsPassed": 11 }
}
```

- `top`: 10 по умолчанию, max 100.
- `include-me=true` требует токен; без него 401.
- `me` всегда возвращается отдельно.
- Если у игрока нет завершений, `me: null`.
## Redis
- `ZSET lb:global`: member=playerId, score=totalScore.
- Hash `lb:player:{id}`: nickname, levelsPassed, updatedAt.
- `ZADD GT` + Lua для stats, чтобы не откатывать значения.
- Redis — кэш; источник истины — Postgres.
## Обновление
`LevelCompleted` несёт абсолютные `totalScore` и `levelsPassed`. Consumer обновляет read-model и Redis. Повтор события безопасен.