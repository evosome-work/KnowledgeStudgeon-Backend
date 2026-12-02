package com.evosome.knowledgestudgeon.sessions.features.complete.repositories;

import com.evosome.knowledgestudgeon.sessions.models.NodeState;
import com.evosome.knowledgestudgeon.sessions.models.NodeStateId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Узкий репозиторий фичи complete: состояния узлов. */
public interface CompleteNodeStateRepository extends JpaRepository<NodeState, NodeStateId> {

    Optional<NodeState> findBySessionIdAndNodeId(UUID sessionId, UUID nodeId);

    List<NodeState> findBySessionId(UUID sessionId);
}
