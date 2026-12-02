package com.evosome.knowledgestudgeon.sessions.features.history.services;

import com.evosome.knowledgestudgeon.sessions.features.history.mappers.HistoryMapper;
import com.evosome.knowledgestudgeon.sessions.features.history.models.SessionSummary;
import com.evosome.knowledgestudgeon.sessions.features.history.repositories.HistorySessionRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** История сессий сохраняется и после ABANDONED (ADR-004). */
@Service
@RequiredArgsConstructor
public class SessionHistoryService {

    private final HistorySessionRepository sessionRepository;
    private final HistoryMapper historyMapper;

    @Transactional(readOnly = true)
    public List<SessionSummary> list(UUID playerId) {
        return sessionRepository.findByPlayerIdOrderByStartedAtDesc(playerId).stream()
                .map(historyMapper::toSummary)
                .toList();
    }
}
