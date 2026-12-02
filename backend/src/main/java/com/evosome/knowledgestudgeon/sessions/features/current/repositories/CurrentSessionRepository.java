package com.evosome.knowledgestudgeon.sessions.features.current.repositories;

import com.evosome.knowledgestudgeon.sessions.models.GameSession;
import com.evosome.knowledgestudgeon.sessions.models.SessionStatus;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Узкий репозиторий фичи current: одна ACTIVE-сессия игрока. */
public interface CurrentSessionRepository extends JpaRepository<GameSession, UUID> {

    Optional<GameSession> findFirstByPlayerIdAndStatus(UUID playerId, SessionStatus status);
}
