package com.evosome.knowledgestudgeon.sessions.features.history.repositories;

import com.evosome.knowledgestudgeon.sessions.models.GameSession;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Узкий репозиторий фичи history: список сессий игрока. */
public interface HistorySessionRepository extends JpaRepository<GameSession, UUID> {

    List<GameSession> findByPlayerIdOrderByStartedAtDesc(UUID playerId);
}
