package com.evosome.knowledgestudgeon.sessions.features.current.services;

import com.evosome.knowledgestudgeon.sessions.features.create.mappers.SessionMapper;
import com.evosome.knowledgestudgeon.sessions.features.create.models.SessionResponse;
import com.evosome.knowledgestudgeon.sessions.features.current.repositories.CurrentNodeRepository;
import com.evosome.knowledgestudgeon.sessions.features.current.repositories.CurrentNodeStateRepository;
import com.evosome.knowledgestudgeon.sessions.features.current.repositories.CurrentSessionRepository;
import com.evosome.knowledgestudgeon.sessions.models.GameSession;
import com.evosome.knowledgestudgeon.sessions.models.SessionStatus;
import com.evosome.knowledgestudgeon.shared.error.ApiException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** GET /me/sessions/current — та же форма, что у POST /me/sessions; 404 NO_ACTIVE_SESSION. */
@Service
@RequiredArgsConstructor
public class CurrentSessionService {

    private final CurrentSessionRepository sessionRepository;
    private final CurrentNodeRepository nodeRepository;
    private final CurrentNodeStateRepository nodeStateRepository;
    private final SessionMapper sessionMapper;

    @Transactional(readOnly = true)
    public SessionResponse getCurrent(UUID playerId) {
        GameSession session = sessionRepository.findFirstByPlayerIdAndStatus(playerId, SessionStatus.ACTIVE)
                .orElseThrow(ApiException::noActiveSession);
        return sessionMapper.toResponse(
                session,
                nodeRepository.findBySessionIdOrderByTierAscIdAsc(session.getId()),
                nodeStateRepository.findBySessionId(session.getId()));
    }
}
