package com.evosome.knowledgestudgeon.me.features.fetch.models;

import java.time.Instant;
import java.util.UUID;

/** Ответ GET /api/v1/me: профиль и пожизненная статистика (US4). */
public record MeResponse(
        UUID id,
        String nickname,
        long totalScore,
        long levelsPassed,
        Instant createdAt
) {
}
