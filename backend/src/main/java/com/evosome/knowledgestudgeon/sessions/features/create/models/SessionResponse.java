package com.evosome.knowledgestudgeon.sessions.features.create.models;

import com.evosome.knowledgestudgeon.sessions.models.NodeStateType;
import com.evosome.knowledgestudgeon.sessions.models.SessionStatus;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Сессия + roadmap-снапшот. Одна и та же форма у POST /me/sessions (201)
 * и GET /me/sessions/current (200).
 */
public record SessionResponse(
        UUID id,
        SessionStatus status,
        Instant startedAt,
        Instant finishedAt,
        Instant abandonedAt,
        long score,
        Roadmap roadmap,
        Map<UUID, NodeStateView> nodeStates
) {

    public record Roadmap(
            String catalogVersion,
            List<RoadmapNode> nodes
    ) {
    }

    public record RoadmapNode(
            UUID id,
            int tier,
            String catalogLevelId,
            List<UUID> next
    ) {
    }

    public record NodeStateView(
            NodeStateType state,
            Instant availableAt,
            Instant completedAt
    ) {
    }
}
