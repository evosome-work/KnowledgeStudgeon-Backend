package com.evosome.knowledgestudgeon.sessions.features.current.repositories;

import com.evosome.knowledgestudgeon.sessions.models.LevelNode;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Узкий репозиторий фичи current: узлы сессии. */
public interface CurrentNodeRepository extends JpaRepository<LevelNode, UUID> {

    List<LevelNode> findBySessionIdOrderByTierAscIdAsc(UUID sessionId);
}
