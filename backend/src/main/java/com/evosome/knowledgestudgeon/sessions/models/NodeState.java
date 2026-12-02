package com.evosome.knowledgestudgeon.sessions.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Изменяемый прогресс по узлу. Инварианты: AVAILABLE/PASSED требуют availableAt,
 * PASSED требует completedAt, completedAt >= availableAt.
 */
@Entity
@Table(name = "node_states")
@IdClass(NodeStateId.class)
@Getter
@Setter
@NoArgsConstructor
public class NodeState {

    @Id
    @Column(name = "session_id", nullable = false)
    private UUID sessionId;

    @Id
    @Column(name = "node_id", nullable = false)
    private UUID nodeId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private NodeStateType state;

    @Column(name = "available_at")
    private Instant availableAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    public static NodeState locked(UUID sessionId, UUID nodeId) {
        NodeState state = new NodeState();
        state.sessionId = sessionId;
        state.nodeId = nodeId;
        state.state = NodeStateType.LOCKED;
        return state;
    }

    public static NodeState available(UUID sessionId, UUID nodeId, Instant now) {
        NodeState state = new NodeState();
        state.sessionId = sessionId;
        state.nodeId = nodeId;
        state.state = NodeStateType.AVAILABLE;
        state.availableAt = now;
        return state;
    }

    public void markAvailable(Instant now) {
        this.state = NodeStateType.AVAILABLE;
        this.availableAt = now;
    }

    public void markPassed(Instant now) {
        this.state = NodeStateType.PASSED;
        this.completedAt = now;
    }
}
