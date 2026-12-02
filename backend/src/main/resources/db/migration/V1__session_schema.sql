-- player-session-service schema (context: accounts, auth, game sessions)

create table players (
    id         uuid primary key,
    nickname   varchar(20) not null,
    created_at timestamptz not null default now(),
    status     varchar(16) not null default 'ACTIVE',
    constraint players_status_check check (status in ('ACTIVE', 'DELETED'))
);

-- nickname unique case-insensitively
create unique index players_nickname_lower_uidx on players (lower(nickname));

create table refresh_tokens (
    id          uuid primary key,
    player_id   uuid not null references players (id),
    token_hash  varchar(64) not null,
    family_id   uuid not null,
    created_at  timestamptz not null default now(),
    expires_at  timestamptz not null,
    revoked_at  timestamptz,
    replaced_by uuid,
    constraint refresh_tokens_token_hash_uidx unique (token_hash),
    constraint refresh_tokens_expiry_check check (expires_at > created_at),
    constraint refresh_tokens_revoked_check check (revoked_at is null or revoked_at >= created_at)
);

create index refresh_tokens_player_idx on refresh_tokens (player_id);

create table level_catalog_entries (
    id              varchar(128) primary key,
    type_id         varchar(64)  not null,
    tier            int          not null check (tier >= 1),
    title           varchar(128) not null,
    active          boolean      not null default true,
    catalog_version varchar(16)  not null
);

create table game_sessions (
    id              uuid primary key,
    player_id       uuid        not null references players (id),
    status          varchar(16) not null,
    started_at      timestamptz not null default now(),
    finished_at     timestamptz,
    abandoned_at    timestamptz,
    score           bigint      not null default 0,
    scoring_version varchar(16) not null,
    catalog_version varchar(16) not null,
    seed            bigint      not null,
    constraint game_sessions_status_check check (status in ('ACTIVE', 'COMPLETED', 'ABANDONED')),
    constraint game_sessions_finished_check check (finished_at is null or status = 'COMPLETED'),
    constraint game_sessions_abandoned_check check (abandoned_at is null or status = 'ABANDONED'),
    constraint game_sessions_score_check check (score >= 0)
);

-- at most one ACTIVE session per player
create unique index game_sessions_one_active_uidx
    on game_sessions (player_id) where status = 'ACTIVE';

create index game_sessions_player_idx on game_sessions (player_id);

create table level_nodes (
    id               uuid primary key,
    session_id       uuid        not null references game_sessions (id) on delete cascade,
    catalog_level_id varchar(128) not null references level_catalog_entries (id),
    tier             int         not null check (tier >= 1),
    next_ids         jsonb       not null default '[]'::jsonb
);

create index level_nodes_session_idx on level_nodes (session_id);

create table node_states (
    session_id   uuid        not null references game_sessions (id) on delete cascade,
    node_id      uuid        not null references level_nodes (id) on delete cascade,
    state        varchar(16) not null,
    available_at timestamptz,
    completed_at timestamptz,
    primary key (session_id, node_id),
    constraint node_states_state_check check (state in ('LOCKED', 'AVAILABLE', 'PASSED')),
    constraint node_states_available_check check (state = 'LOCKED' or available_at is not null),
    constraint node_states_completed_state_check check (state <> 'PASSED' or completed_at is not null),
    constraint node_states_completed_time_check check (completed_at is null or available_at is null
        or completed_at >= available_at)
);

create table level_completions (
    id                  uuid primary key,
    session_id          uuid        not null references game_sessions (id),
    node_id             uuid        not null,
    player_id           uuid        not null references players (id),
    tier                int         not null check (tier >= 1),
    points              bigint      not null check (points >= 0),
    scoring_version     varchar(16) not null,
    catalog_level_id    varchar(128) not null,
    is_first_completion boolean     not null,
    completed_at        timestamptz not null default now(),
    constraint level_completions_session_node_uidx unique (session_id, node_id)
);

create index level_completions_player_idx on level_completions (player_id);

-- outbox belongs to the game-session domain: only gameplay progress emits events
create table session_outbox_events (
    id           uuid primary key,
    aggregate_id uuid         not null,
    player_id    uuid         not null,
    type         varchar(64)  not null,
    payload      jsonb        not null,
    created_at   timestamptz  not null default now(),
    published_at timestamptz,
    attempts     int          not null default 0,
    status       varchar(16)  not null default 'PENDING',
    constraint session_outbox_events_status_check check (status in ('PENDING', 'PUBLISHED', 'FAILED')),
    constraint session_outbox_events_published_check check (published_at is null or published_at >= created_at)
);

create index session_outbox_events_pending_idx
    on session_outbox_events (created_at) where published_at is null;
