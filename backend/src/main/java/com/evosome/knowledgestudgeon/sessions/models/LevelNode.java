package com.evosome.knowledgestudgeon.sessions.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.List;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Узел roadmap — снапшот уровня из каталога. После создания не меняется
 * (состояние живёт отдельно в {@link NodeState}).
 */
@Entity
@Table(name = "level_nodes")
@Getter
@Setter
@NoArgsConstructor
public class LevelNode {

    @Id
    private UUID id;

    @Column(name = "session_id", nullable = false)
    private UUID sessionId;

    @Column(name = "catalog_level_id", nullable = false, length = 128)
    private String catalogLevelId;

    @Column(nullable = false)
    private int tier;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "next_ids", nullable = false, columnDefinition = "jsonb")
    private List<UUID> nextIds = List.of();

    public static LevelNode of(UUID id, UUID sessionId, String catalogLevelId, int tier, List<UUID> nextIds) {
        LevelNode node = new LevelNode();
        node.id = id;
        node.sessionId = sessionId;
        node.catalogLevelId = catalogLevelId;
        node.tier = tier;
        node.nextIds = List.copyOf(nextIds);
        return node;
    }
}
