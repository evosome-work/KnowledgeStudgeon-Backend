package com.evosome.knowledgestudgeon.sessions.features.create.repositories;

import com.evosome.knowledgestudgeon.sessions.models.GameSession;
import com.evosome.knowledgestudgeon.sessions.models.SessionStatus;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Узкий репозиторий фичи create: поиск ACTIVE-сессии игрока и сохранение новых. */
public interface CreateSessionRepository extends JpaRepository<GameSession, UUID> {

    Optional<GameSession> findFirstByPlayerIdAndStatus(UUID playerId, SessionStatus status);
}
