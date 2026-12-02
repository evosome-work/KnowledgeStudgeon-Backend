package com.evosome.knowledgestudgeon.sessions.adapters.repositories;

import com.evosome.knowledgestudgeon.sessions.models.LevelCompletion;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Узкий репозиторий адаптера статистики: сумма очков и число завершений игрока. */
public interface PlayerStatsRepository extends JpaRepository<LevelCompletion, UUID> {

    @Query("select coalesce(sum(c.points), 0) from LevelCompletion c where c.playerId = :playerId")
    long sumTotalScore(@Param("playerId") UUID playerId);

    @Query("select count(c) from LevelCompletion c where c.playerId = :playerId")
    long countLevelsPassed(@Param("playerId") UUID playerId);
}
