package com.evosome.knowledgestudgeon.sessions.features.outbox.services;

import com.evosome.knowledgestudgeon.sessions.features.outbox.models.EventTypes;
import com.evosome.knowledgestudgeon.sessions.features.outbox.repositories.SessionOutboxRepository;
import com.evosome.knowledgestudgeon.sessions.models.OutboxStatus;
import com.evosome.knowledgestudgeon.sessions.models.SessionOutboxEvent;
import com.evosome.knowledgestudgeon.shared.config.KsProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * Publisher outbox → Kafka: читает PENDING, отправляет envelope (Events & Kafka),
 * помечает PUBLISHED. At-least-once; consumer идемпотентен по eventId.
 * Kafka down → события копятся в таблице, игра продолжает работать.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OutboxPublisher {

    private static final String CORRELATION_MDC_KEY = "correlationId";

    private final SessionOutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final KsProperties properties;

    @Scheduled(fixedDelayString = "${ks.outbox.poll-interval-ms:1000}")
    public void publishPending() {
        List<SessionOutboxEvent> pending =
                outboxRepository.findTop50ByStatusOrderByCreatedAtAsc(OutboxStatus.PENDING);
        for (SessionOutboxEvent event : pending) {
            publishOne(event);
        }
    }

    private void publishOne(SessionOutboxEvent event) {
        String previousCorrelation = MDC.get(CORRELATION_MDC_KEY);
        MDC.put(CORRELATION_MDC_KEY, event.getId().toString());
        try {
            kafkaTemplate.send(EventTypes.topic(event.getType()), event.getPlayerId().toString(), envelope(event))
                    .get(properties.getOutbox().getSendTimeoutMs(), java.util.concurrent.TimeUnit.MILLISECONDS);
            markPublished(event.getId());
            log.debug("Outbox event published: type={}, topic={}", event.getType(), EventTypes.topic(event.getType()));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            markFailed(event.getId());
            log.warn("Outbox publish interrupted: eventId={}", event.getId());
        } catch (Exception e) {
            markFailed(event.getId());
            log.warn("Outbox publish failed (will retry): eventId={}, type={}, cause={}",
                    event.getId(), event.getType(), e.getMessage());
        } finally {
            if (previousCorrelation == null) {
                MDC.remove(CORRELATION_MDC_KEY);
            } else {
                MDC.put(CORRELATION_MDC_KEY, previousCorrelation);
            }
        }
    }

    private String envelope(SessionOutboxEvent event) {
        ObjectNode node = objectMapper.createObjectNode();
        node.put("eventId", event.getId().toString());
        node.put("type", event.getType());
        node.put("version", EventTypes.ENVELOPE_VERSION);
        node.put("occurredAt", event.getCreatedAt().toString());
        node.put("producer", EventTypes.PRODUCER);
        node.put("playerId", event.getPlayerId().toString());
        try {
            node.set("payload", objectMapper.readTree(event.getPayload()));
        } catch (Exception e) {
            throw new IllegalStateException("Outbox payload is not valid JSON: " + event.getId(), e);
        }
        return node.toString();
    }

    // Транзакция на запись даёт сам Spring Data репозиторий — вне бизнес-транзакций домена.
    private void markPublished(UUID eventId) {
        outboxRepository.findById(eventId).ifPresent(event -> {
            event.markPublished(Instant.now());
            outboxRepository.save(event);
        });
    }

    private void markFailed(UUID eventId) {
        outboxRepository.findById(eventId).ifPresent(event -> {
            event.markFailed(properties.getOutbox().getMaxAttempts());
            outboxRepository.save(event);
        });
    }
}
