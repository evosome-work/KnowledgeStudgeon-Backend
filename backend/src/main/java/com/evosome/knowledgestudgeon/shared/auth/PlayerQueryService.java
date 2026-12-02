package com.evosome.knowledgestudgeon.shared.auth;

import java.util.Optional;
import java.util.UUID;

/**
 * Входящий порт домена auth: другие домены (me, sessions) получают данные игрока
 * только через этот интерфейс. Реализация — auth/adapters/PlayerQueryAdapter.
 */
public interface PlayerQueryService {

    Optional<PlayerDTO> findPlayer(UUID playerId);
}
