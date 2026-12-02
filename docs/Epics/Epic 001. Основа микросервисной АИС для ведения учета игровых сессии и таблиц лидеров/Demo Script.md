---
title: Demo Script
type: note
permalink: knowledge-studgeon-backend/epics/epic-001.-osnova-mikroservisnoi-ais-dlia-vedeniia-ucheta-igrovykh-sessii-i-tablits-liderov/demo-script
parent: '[[Epic 001]]'
---
# Demo Script
1. `POST /api/v1/accounts` → access + refresh.
2. `POST /api/v1/auth/token` → новый access.
3. `POST /api/v1/me/sessions` → roadmap и nodeStates.
4. Взять `AVAILABLE`-узел.
5. `POST /api/v1/me/sessions/{id}/levels/{nodeId}/completions` → очки, новый `AVAILABLE`.
6. Повторить для нескольких уровней.
7. `GET /api/v1/leaderboard?top=10` → игрок в таблице.
8. `GET /api/v1/leaderboard?top=10&include-me=true` → `me`.
9. Негативные: занятый ник, locked node, too fast, повторное завершение уровня.
10. `POST /api/v1/auth/logout` → refresh отозван.