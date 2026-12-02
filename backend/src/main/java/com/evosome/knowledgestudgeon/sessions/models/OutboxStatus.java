package com.evosome.knowledgestudgeon.sessions.models;

/** PENDING → PUBLISHED; FAILED после исчерпания попыток (Events & Kafka). */
public enum OutboxStatus {
    PENDING,
    PUBLISHED,
    FAILED
}
