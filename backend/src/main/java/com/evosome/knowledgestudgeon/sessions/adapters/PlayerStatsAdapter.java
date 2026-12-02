package com.evosome.knowledgestudgeon.sessions.adapters;

import com.evosome.knowledgestudgeon.sessions.adapters.repositories.PlayerStatsRepository;
import com.evosome.knowledgestudgeon.shared.sessions.PlayerStatsDTO;
import com.evosome.knowledgestudgeon.shared.sessions.PlayerStatsService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Реализация исходящего порта me: пожизненная стата по всем завершениям,
 * включая ABANDONED-сессии (ADR-005).
 */
@Service
@RequiredArgsConstructor
public class PlayerStatsAdapter implements PlayerStatsService {

    private final PlayerStatsRepository playerStatsRepository;

    @Override
    @Transactional(readOnly = true)
    public PlayerStatsDTO getStats(UUID playerId) {
        return new PlayerStatsDTO(
                playerStatsRepository.sumTotalScore(playerId),
                playerStatsRepository.countLevelsPassed(playerId));
    }
}
