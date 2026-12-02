package com.evosome.knowledgestudgeon.sessions.features.create.repositories;

import com.evosome.knowledgestudgeon.sessions.models.NodeState;
import com.evosome.knowledgestudgeon.sessions.models.NodeStateId;
import org.springframework.data.jpa.repository.JpaRepository;

/** Узкий репозиторий фичи create: массовое сохранение состояний узлов. */
public interface CreateNodeStateRepository extends JpaRepository<NodeState, NodeStateId> {
}
