package com.evosome.knowledgestudgeon.sessions.services;

import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.OffsetDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * ADR-009: время игровых проверок берём из БД (часы Postgres), не из памяти процесса
 * и не от клиента.
 */
@Component
@RequiredArgsConstructor
public class DbClock {

    private final EntityManager entityManager;

    public Instant now() {
        OffsetDateTime value = (OffsetDateTime) entityManager
                .createNativeQuery("select now()", OffsetDateTime.class)
                .getSingleResult();
        return value.toInstant();
    }
}
