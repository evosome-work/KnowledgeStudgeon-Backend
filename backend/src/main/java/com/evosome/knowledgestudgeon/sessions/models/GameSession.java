package com.evosome.knowledgestudgeon.sessions.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Один заход игрока: статус, сумма очков, версии формулы/каталога, seed roadmap.
 * player_id — логическая связь с доменом auth (без JPA-ассоциации между доменами).
 */
@Entity
@Table(name = "game_sessions")
@Getter
@Setter
@NoArgsConstructor
public class GameSession {

    @Id
    private UUID id;

    @Column(name = "player_id", nullable = false)
    private UUID playerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private SessionStatus status;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "finished_at")
    private Instant finishedAt;

    @Column(name = "abandoned_at")
    private Instant abandonedAt;

    @Column(nullable = false)
    private long score;

    @Column(name = "scoring_version", nullable = false, length = 16)
    private String scoringVersion;

    @Column(name = "catalog_version", nullable = false, length = 16)
    private String catalogVersion;

    @Column(nullable = false)
    private long seed;

    public static GameSession start(UUID playerId, String scoringVersion, String catalogVersion, Instant now) {
        GameSession session = new GameSession();
        session.id = UUID.randomUUID();
        session.playerId = playerId;
        session.status = SessionStatus.ACTIVE;
        session.startedAt = now;
        session.score = 0L;
        session.scoringVersion = scoringVersion;
        session.catalogVersion = catalogVersion;
        // seed = sessionId (ADR-009/Game Session): воспроизводимость roadmap
        session.seed = session.id.getMostSignificantBits() ^ session.id.getLeastSignificantBits();
        return session;
    }

    public void abandon(Instant now) {
        this.status = SessionStatus.ABANDONED;
        this.abandonedAt = now;
    }

    public void complete(Instant now) {
        this.status = SessionStatus.COMPLETED;
        this.finishedAt = now;
    }

    public void addPoints(long points) {
        this.score += points;
    }
}
