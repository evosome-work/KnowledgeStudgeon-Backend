package com.evosome.knowledgestudgeon.sessions.features.outbox.repositories;

import com.evosome.knowledgestudgeon.sessions.models.OutboxStatus;
import com.evosome.knowledgestudgeon.sessions.models.SessionOutboxEvent;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Узкий репозиторий outbox: батч неопубликованных событий. */
public interface SessionOutboxRepository extends JpaRepository<SessionOutboxEvent, UUID> {

    List<SessionOutboxEvent> findTop50ByStatusOrderByCreatedAtAsc(OutboxStatus status);
}
