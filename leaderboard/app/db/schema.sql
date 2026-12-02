-- Read-model leaderboard-service (Q-3: отдельная схема в том же Postgres).
-- Идемпотентно, выполняется при старте сервиса. Источник истины — эта схема;
-- Redis — перестраиваемая проекция (ADR-006).

CREATE SCHEMA IF NOT EXISTS leaderboard;

CREATE TABLE IF NOT EXISTS leaderboard.player_stats (
    player_id     uuid        PRIMARY KEY,
    nickname      text        NOT NULL,
    total_score   bigint      NOT NULL DEFAULT 0 CHECK (total_score >= 0),
    levels_passed integer     NOT NULL DEFAULT 0 CHECK (levels_passed >= 0),
    achieved_at   timestamptz NOT NULL DEFAULT now(),
    updated_at    timestamptz NOT NULL DEFAULT now()
);

-- Сортировка лидерборда: total_score desc -> levels_passed desc -> achieved_at asc
CREATE INDEX IF NOT EXISTS ix_player_stats_rank
    ON leaderboard.player_stats (total_score DESC, levels_passed DESC, achieved_at ASC);

-- Дедупликация consumer'а по eventId: at-least-once из Kafka (Events & Kafka)
CREATE TABLE IF NOT EXISTS leaderboard.consumed_events (
    event_id    uuid        PRIMARY KEY,
    topic       text        NOT NULL,
    consumed_at timestamptz NOT NULL DEFAULT now()
);
