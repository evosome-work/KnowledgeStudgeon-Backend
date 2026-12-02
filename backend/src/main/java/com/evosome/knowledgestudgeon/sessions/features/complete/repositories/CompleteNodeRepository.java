package com.evosome.knowledgestudgeon.sessions.features.complete.repositories;

import com.evosome.knowledgestudgeon.sessions.models.LevelNode;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Узкий репозиторий фичи complete: узлы сессии (граф + поиск узла). */
public interface CompleteNodeRepository extends JpaRepository<LevelNode, UUID> {

    Optional<LevelNode> findBySessionIdAndId(UUID sessionId, UUID nodeId);

    List<LevelNode> findBySessionId(UUID sessionId);
}
