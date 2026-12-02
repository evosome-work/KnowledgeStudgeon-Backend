package com.evosome.knowledgestudgeon.sessions.features.complete.repositories;

import com.evosome.knowledgestudgeon.sessions.models.LevelCompletion;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Узкий репозиторий фичи complete: факты прохождений и пожизненная стата. */
public interface CompletionRepository extends JpaRepository<LevelCompletion, UUID> {

    Optional<LevelCompletion> findBySessionIdAndNodeId(UUID sessionId, UUID nodeId);

    Optional<LevelCompletion> findFirstByPlayerIdOrderByCompletedAtDesc(UUID playerId);

    boolean existsByPlayerIdAndCatalogLevelId(UUID playerId, String catalogLevelId);

    @Query("select coalesce(sum(c.points), 0) from LevelCompletion c where c.playerId = :playerId")
    long sumTotalScore(@Param("playerId") UUID playerId);

    @Query("select count(c) from LevelCompletion c where c.playerId = :playerId")
    long countLevelsPassed(@Param("playerId") UUID playerId);
}
