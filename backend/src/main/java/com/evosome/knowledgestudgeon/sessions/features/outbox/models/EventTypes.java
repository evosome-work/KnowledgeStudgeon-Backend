package com.evosome.knowledgestudgeon.sessions.features.outbox.models;

/** Константы событий сессий (Events & Kafka). player.created намеренно нет — регистрация событий не emits. */
public final class EventTypes {

    public static final String SESSION_STARTED = "session.started";
    public static final String SESSION_ABANDONED = "session.abandoned";
    public static final String SESSION_COMPLETED = "session.completed";
    public static final String LEVEL_COMPLETED = "level.completed";

    public static final String PRODUCER = "player-session-service";
    public static final int ENVELOPE_VERSION = 1;

    private EventTypes() {
    }

    /** Топик для типа события: `<type>.v1`. */
    public static String topic(String type) {
        return type + ".v1";
    }
}
