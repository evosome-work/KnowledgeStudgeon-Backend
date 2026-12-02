package com.evosome.knowledgestudgeon.sessions.models;

/** ACTIVE → COMPLETED | ABANDONED (ADR-010: максимум одна ACTIVE на игрока). */
public enum SessionStatus {
    ACTIVE,
    COMPLETED,
    ABANDONED
}
