---
title: RefreshToken
type: note
permalink: knowledge-studgeon-backend/shared/domain/entity-cards/refresh-token
parent: '[[Domain Model]]'
---

- Контекст: auth, сервер
- Суть: Долгоживущий ключ устройства, по которому игрок получает новый access без повторного ввода ника. В БД лежит только хэш, поэтому утечка таблицы не даёт войти в аккаунт.
- Идентичность сущности: id (UUID)
- Свойства сущности
    - player: Player – владелец токена.
    - tokenHash: строка – SHA-256 от refresh-токена.
    - familyId: UUID – цепочка ротаций.
    - expiresAt: timestamp – срок действия.
    - revokedAt: timestamp – когда отозван, nullable.
    - replacedBy: UUID – следующий токен, nullable.
    - createdAt: timestamp.
- Инварианты свойств сущности
    - tokenHash – уникален, не хранится в открытом виде.
    - expiresAt > createdAt.
    - revokedAt либо null, либо не раньше createdAt.
- Жизненный цикл сущности
    - Создаётся при регистрации или refresh.
    - Отзывается при logout или rotation.
- Статусы/состояния сущности
    - `active`, `revoked`, `expired`.