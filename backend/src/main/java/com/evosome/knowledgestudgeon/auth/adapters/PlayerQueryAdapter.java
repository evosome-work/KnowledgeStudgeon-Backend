package com.evosome.knowledgestudgeon.auth.adapters;

import com.evosome.knowledgestudgeon.auth.adapters.repositories.PlayerLookupRepository;
import com.evosome.knowledgestudgeon.auth.models.Player;
import com.evosome.knowledgestudgeon.shared.auth.PlayerDTO;
import com.evosome.knowledgestudgeon.shared.auth.PlayerQueryService;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Реализация входящего порта auth для доменов me и sessions. */
@Service
@RequiredArgsConstructor
public class PlayerQueryAdapter implements PlayerQueryService {

    private final PlayerLookupRepository playerLookupRepository;

    @Override
    @Transactional(readOnly = true)
    public Optional<PlayerDTO> findPlayer(UUID playerId) {
        return playerLookupRepository.findById(playerId).map(PlayerQueryAdapter::toDto);
    }

    private static PlayerDTO toDto(Player player) {
        return new PlayerDTO(
                player.getId(),
                player.getNickname(),
                player.getCreatedAt(),
                player.getStatus() == com.evosome.knowledgestudgeon.auth.models.PlayerStatus.ACTIVE);
    }
}
