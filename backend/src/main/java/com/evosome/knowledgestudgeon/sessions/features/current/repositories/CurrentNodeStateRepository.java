package com.evosome.knowledgestudgeon.sessions.features.current.repositories;

import com.evosome.knowledgestudgeon.sessions.models.NodeState;
import com.evosome.knowledgestudgeon.sessions.models.NodeStateId;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Узкий репозиторий фичи current: состояния узлов сессии. */
public interface CurrentNodeStateRepository extends JpaRepository<NodeState, NodeStateId> {

    List<NodeState> findBySessionId(UUID sessionId);
}
