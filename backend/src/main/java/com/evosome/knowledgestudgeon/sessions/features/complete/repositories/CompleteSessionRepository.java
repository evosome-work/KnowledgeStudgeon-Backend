package com.evosome.knowledgestudgeon.sessions.features.complete.repositories;

import com.evosome.knowledgestudgeon.sessions.models.GameSession;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Узкий репозиторий фичи complete: загрузка/обновление сессии. */
public interface CompleteSessionRepository extends JpaRepository<GameSession, UUID> {
}
