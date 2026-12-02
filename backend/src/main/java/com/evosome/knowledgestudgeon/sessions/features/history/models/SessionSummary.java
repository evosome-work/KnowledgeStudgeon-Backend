package com.evosome.knowledgestudgeon.sessions.features.history.models;

import com.evosome.knowledgestudgeon.sessions.models.SessionStatus;
import java.time.Instant;
import java.util.UUID;

/** Строка истории сессий (GET /api/v1/me/sessions). */
public record SessionSummary(
        UUID id,
        SessionStatus status,
        Instant startedAt,
        Instant finishedAt,
        Instant abandonedAt,
        long score
) {
}
