---
parent: '[[Inbox]]'
permalink: diploma/any-2
title: Epic 001
type: note
---
Два легковесных микросервиса:
- **player-session-service** — аккаунт, аутентификация, игровые сессии, roadmap, завершение уровней.
- **leaderboard-service** — таблица лидеров (`top`, `include-me`).
## Интеграции
- PostgreSQL — источник истины.
- Redis — проекция лидерборда.
- Kafka — события сессий → лидерборд.
- Свои JWT; Keycloak не используем.
## Связанные заметки
- [[Architecture]]
- [[Domain Model]]
- [[Auth]]
- [[API Conventions]]
- [[Game Session]]
- [[Scoring & Leaderboard]]
- [[Events & Kafka]]
- [[Data Storage]]
- [[Non-functional]]
- [[Test Plan & DoD]]
- [[Docker Compose]]
- [[Demo Script]]
- [[ADR]]
## Этапы
1. Auth и аккаунты.
2. Сессии и roadmap.
3. Завершение уровней и очки.
4. Kafka и лидерборд.
5. Инфраструктура, тесты, демо.