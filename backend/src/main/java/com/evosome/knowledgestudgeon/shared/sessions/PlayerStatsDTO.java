package com.evosome.knowledgestudgeon.shared.sessions;

/** Междоменный DTO пожизненной статистики игрока (порт sessions). */
public record PlayerStatsDTO(
        long totalScore,
        long levelsPassed
) {

    public static final PlayerStatsDTO EMPTY = new PlayerStatsDTO(0L, 0L);
}
