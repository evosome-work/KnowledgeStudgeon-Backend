package com.evosome.knowledgestudgeon.sessions.features.create.repositories;

import com.evosome.knowledgestudgeon.sessions.models.LevelNode;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Узкий репозиторий фичи create: массовое сохранение узлов roadmap. */
public interface CreateNodeRepository extends JpaRepository<LevelNode, UUID> {
}
