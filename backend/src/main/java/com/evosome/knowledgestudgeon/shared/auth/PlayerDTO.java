package com.evosome.knowledgestudgeon.shared.auth;

import java.time.Instant;
import java.util.UUID;

/** Междоменный DTO игрока (порт auth): никнейм, дата создания, активность. */
public record PlayerDTO(
        UUID id,
        String nickname,
        Instant createdAt,
        boolean active
) {
}
