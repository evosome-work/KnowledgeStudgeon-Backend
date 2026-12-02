package com.evosome.knowledgestudgeon.sessions.features.outbox.services;

import com.evosome.knowledgestudgeon.sessions.features.outbox.repositories.SessionOutboxRepository;
import com.evosome.knowledgestudgeon.sessions.models.SessionOutboxEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Запись события в той же транзакции, что и бизнес-изменение (ADR-007).
 * Вызывается из сервисов create/complete; публикация — OutboxPublisher.
 */
@Service
@RequiredArgsConstructor
public class SessionOutboxService {

    private final SessionOutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public void enqueue(String type, UUID aggregateId, UUID playerId, Map<String, Object> payload, Instant now) {
        String json;
        try {
            json = objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Event payload is not serializable: " + type, e);
        }
        outboxRepository.save(SessionOutboxEvent.enqueue(type, aggregateId, playerId, json, now));
    }
}
