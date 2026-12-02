package com.evosome.knowledgestudgeon.sessions.features.complete.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import java.util.UUID;

/**
 * Ответ POST .../completions (Endpoints.md). При повторном запросе — 200 с тем же результатом.
 */
@JsonInclude(JsonInclude.Include.ALWAYS)
public record CompletionResponse(
        UUID nodeId,
        String state,
        long points,
        long sessionScore,
        long totalScore,
        long levelsPassed,
        String sessionStatus,
        List<UUID> nextUnlocked
) {
}
