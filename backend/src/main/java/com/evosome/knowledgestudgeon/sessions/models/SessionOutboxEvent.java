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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Исходящее событие, записанное в одной транзакции с бизнес-изменением (ADR-007).
 * Принадлежит домену sessions: события рождаются только игровым прогрессом,
 * регистрация аккаунта событий не emits.
 */
@Entity
@Table(name = "session_outbox_events")
@Getter
@Setter
@NoArgsConstructor
public class SessionOutboxEvent {

    @Id
    private UUID id;

    @Column(name = "aggregate_id", nullable = false)
    private UUID aggregateId;

    @Column(name = "player_id", nullable = false)
    private UUID playerId;

    @Column(nullable = false, length = 64)
    private String type;

    /** Внутренний payload события (без envelope) — сериализуется при публикации. */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private String payload;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(nullable = false)
    private int attempts;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private OutboxStatus status = OutboxStatus.PENDING;

    public static SessionOutboxEvent enqueue(String type, UUID aggregateId, UUID playerId,
                                             String payloadJson, Instant now) {
        SessionOutboxEvent event = new SessionOutboxEvent();
        event.id = UUID.randomUUID();
        event.type = type;
        event.aggregateId = aggregateId;
        event.playerId = playerId;
        event.payload = payloadJson;
        event.createdAt = now;
        event.attempts = 0;
        event.status = OutboxStatus.PENDING;
        return event;
    }

    public void markPublished(Instant now) {
        this.publishedAt = now;
        this.status = OutboxStatus.PUBLISHED;
    }

    public void markFailed(int maxAttempts) {
        this.attempts++;
        if (this.attempts >= maxAttempts) {
            this.status = OutboxStatus.FAILED;
        }
    }
}
