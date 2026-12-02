package com.evosome.knowledgestudgeon.sessions.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Факт прохождения уровня: не меняется после создания, источник статистики и лидерборда.
 * (sessionId, nodeId) уникальна — дубли completions невозможны (ADR-008).
 */
@Entity
@Table(name = "level_completions")
@Getter
@Setter
@NoArgsConstructor
public class LevelCompletion {

    @Id
    private UUID id;

    @Column(name = "session_id", nullable = false)
    private UUID sessionId;

    @Column(name = "node_id", nullable = false)
    private UUID nodeId;

    @Column(name = "player_id", nullable = false)
    private UUID playerId;

    @Column(nullable = false)
    private int tier;

    @Column(nullable = false)
    private long points;

    @Column(name = "scoring_version", nullable = false, length = 16)
    private String scoringVersion;

    @Column(name = "catalog_level_id", nullable = false, length = 128)
    private String catalogLevelId;

    @Column(name = "is_first_completion", nullable = false)
    private boolean firstCompletion;

    @Column(name = "completed_at", nullable = false)
    private Instant completedAt;

    public static LevelCompletion record(UUID sessionId, UUID nodeId, UUID playerId, LevelNode node,
                                         long points, String scoringVersion, boolean isFirstCompletion,
                                         Instant now) {
        LevelCompletion completion = new LevelCompletion();
        completion.id = UUID.randomUUID();
        completion.sessionId = sessionId;
        completion.nodeId = nodeId;
        completion.playerId = playerId;
        completion.tier = node.getTier();
        completion.points = points;
        completion.scoringVersion = scoringVersion;
        completion.catalogLevelId = node.getCatalogLevelId();
        completion.firstCompletion = isFirstCompletion;
        completion.completedAt = now;
        return completion;
    }
}
