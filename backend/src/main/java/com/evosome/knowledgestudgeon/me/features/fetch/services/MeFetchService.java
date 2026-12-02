package com.evosome.knowledgestudgeon.me.features.fetch.services;

import com.evosome.knowledgestudgeon.me.features.fetch.mappers.MeMapper;
import com.evosome.knowledgestudgeon.me.features.fetch.models.MeResponse;
import com.evosome.knowledgestudgeon.shared.auth.PlayerDTO;
import com.evosome.knowledgestudgeon.shared.auth.PlayerQueryService;
import com.evosome.knowledgestudgeon.shared.error.ApiException;
import com.evosome.knowledgestudgeon.shared.sessions.PlayerStatsDTO;
import com.evosome.knowledgestudgeon.shared.sessions.PlayerStatsService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** US4: профиль игрока. Данные — только через междоменные порты. */
@Service
@RequiredArgsConstructor
public class MeFetchService {

    private final PlayerQueryService playerQueryService;
    private final PlayerStatsService playerStatsService;
    private final MeMapper meMapper;

    @Transactional(readOnly = true)
    public MeResponse getMe(UUID playerId) {
        PlayerDTO player = playerQueryService.findPlayer(playerId)
                .orElseThrow(() -> ApiException.invalidToken("Player of this token no longer exists"));
        PlayerStatsDTO stats = playerStatsService.getStats(playerId);
        return meMapper.toResponse(player, stats);
    }
}
