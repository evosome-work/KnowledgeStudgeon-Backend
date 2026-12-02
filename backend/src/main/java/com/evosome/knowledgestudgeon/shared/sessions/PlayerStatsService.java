package com.evosome.knowledgestudgeon.shared.sessions;

import java.util.UUID;

/**
 * Входящий порт домена sessions: сумма очков и число пройденных уровней по всем завершениям
 * (включая ABANDONED-сессии, ADR-005). Реализация — sessions/adapters/PlayerStatsAdapter,
 * потребитель — домен me.
 */
public interface PlayerStatsService {

    PlayerStatsDTO getStats(UUID playerId);
}
