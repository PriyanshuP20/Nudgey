-- Nudgey backend baseline (Task 8 contract v4).
-- Epoch-millisecond instants live at the API boundary; physical storage uses
-- TIMESTAMPTZ. Attribution days are server-computed epoch days.

CREATE TABLE app_users (
    id                    UUID PRIMARY KEY,
    firebase_uid          TEXT        NOT NULL UNIQUE,
    is_guest              BOOLEAN     NOT NULL DEFAULT true,
    display_name          TEXT        NULL,
    deletion_requested_at TIMESTAMPTZ NULL,
    created_at            TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at            TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE user_preferences (
    user_id                      UUID PRIMARY KEY REFERENCES app_users(id) ON DELETE CASCADE,
    default_duration_minutes     INTEGER NOT NULL DEFAULT 25
        CHECK (default_duration_minutes BETWEEN 1 AND 180),
    keep_me_in_focus             BOOLEAN NOT NULL DEFAULT false,
    short_break_minutes          INTEGER NOT NULL DEFAULT 5
        CHECK (short_break_minutes BETWEEN 1 AND 30),
    long_break_interval_sessions INTEGER NOT NULL DEFAULT 2
        CHECK (long_break_interval_sessions BETWEEN 1 AND 10),
    auto_start_break             BOOLEAN NOT NULL DEFAULT true,
    focus_sound                  TEXT    NOT NULL DEFAULT 'FOREST'
        CHECK (focus_sound IN ('FOREST','RAIN','OCEAN','NONE')),
    show_motivational_quotes     BOOLEAN NOT NULL DEFAULT true,
    ambient_animation            BOOLEAN NOT NULL DEFAULT true,
    screen_stay_awake            BOOLEAN NOT NULL DEFAULT true,
    auto_start_scheduled_session BOOLEAN NOT NULL DEFAULT false,
    schedule                     TEXT    NOT NULL DEFAULT 'OFF'
        CHECK (schedule IN ('OFF','DAILY','WEEKDAYS')),
    end_session_on_app_exit      BOOLEAN NOT NULL DEFAULT false,
    daily_goal_sessions          INTEGER NOT NULL DEFAULT 4
        CHECK (daily_goal_sessions BETWEEN 1 AND 12),
    row_version                  BIGINT  NOT NULL DEFAULT 1,
    updated_at                   TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE user_devices (
    user_id        UUID NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    client_id      UUID NOT NULL,
    platform       TEXT NOT NULL CHECK (platform IN ('android','ios')),
    app_version    TEXT NOT NULL,
    locale         TEXT NOT NULL,
    timezone       TEXT NOT NULL,
    device_model   TEXT NULL,
    fcm_token      TEXT NULL,
    first_seen_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    last_seen_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, client_id)
);
CREATE INDEX idx_devices_user_seen ON user_devices (user_id, last_seen_at DESC);

CREATE TABLE focus_sessions (
    user_id          UUID   NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    id               UUID   NOT NULL,
    started_at       TIMESTAMPTZ NOT NULL,
    completed_at     TIMESTAMPTZ NOT NULL,
    timezone         TEXT    NOT NULL,
    duration_seconds INTEGER NOT NULL
        CHECK (duration_seconds BETWEEN 1 AND 86400),
    completed_day    INTEGER NOT NULL,
    break_seconds    INTEGER NULL
        CHECK (break_seconds >= 0 AND break_seconds <= duration_seconds),
    created_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, id)
);
CREATE INDEX idx_focus_user_completed ON focus_sessions (user_id, completed_at DESC);
CREATE INDEX idx_focus_user_day ON focus_sessions (user_id, completed_day);

CREATE TABLE activity_sessions (
    user_id          UUID   NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    id               UUID   NOT NULL,
    activity_id      TEXT   NOT NULL,
    started_at       TIMESTAMPTZ NOT NULL,
    completed_at     TIMESTAMPTZ NOT NULL,
    timezone         TEXT   NOT NULL,
    duration_seconds INTEGER NOT NULL
        CHECK (duration_seconds BETWEEN 1 AND 86400),
    completed_day    INTEGER NOT NULL,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, id)
);
CREATE INDEX idx_activity_user_completed ON activity_sessions (user_id, completed_at DESC);
CREATE INDEX idx_activity_user_day ON activity_sessions (user_id, completed_day);

CREATE TABLE daily_progress (
    user_id              UUID    NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    progress_day         INTEGER NOT NULL,
    focus_sessions_count INTEGER NOT NULL DEFAULT 0,
    focus_minutes        INTEGER NOT NULL DEFAULT 0,
    activity_count       INTEGER NOT NULL DEFAULT 0,
    updated_at           TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, progress_day)
);

CREATE TABLE mission_definitions (
    id          TEXT PRIMARY KEY,
    period      TEXT    NOT NULL CHECK (period IN ('DAILY','WEEKLY','SPECIAL')),
    target      INTEGER NOT NULL CHECK (target >= 1),
    reward_xp   INTEGER NOT NULL CHECK (reward_xp >= 1),
    manual      BOOLEAN NOT NULL DEFAULT false,
    sort_key    INTEGER NOT NULL DEFAULT 0,
    revision    INTEGER NOT NULL DEFAULT 1,
    active_from DATE NULL,
    active_to   DATE NULL
);

CREATE TABLE mission_claims (
    user_id        UUID        NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    mission_id     TEXT        NOT NULL REFERENCES mission_definitions(id),
    period_key     TEXT        NOT NULL,
    claim_timezone TEXT        NOT NULL,
    xp_delta       INTEGER     NOT NULL CHECK (xp_delta > 0),
    claimed_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, mission_id, period_key)
);
CREATE INDEX idx_claims_user_time ON mission_claims (user_id, claimed_at DESC);

CREATE TABLE xp_ledger (
    id             UUID        PRIMARY KEY,
    user_id        UUID        NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    delta          INTEGER     NOT NULL CHECK (delta <> 0),
    reason         TEXT        NOT NULL CHECK (reason IN ('mission_claim','adjustment')),
    claim_user     UUID        NULL,
    claim_mission  TEXT        NULL,
    claim_period   TEXT        NULL,
    balance_after  INTEGER     NOT NULL CHECK (balance_after >= 0),
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (claim_user, claim_mission, claim_period),
    FOREIGN KEY (claim_user, claim_mission, claim_period)
        REFERENCES mission_claims (user_id, mission_id, period_key) ON DELETE CASCADE,
    CHECK (claim_user IS NULL OR claim_user = user_id)
);
CREATE INDEX idx_ledger_user ON xp_ledger (user_id, created_at DESC);

CREATE TABLE xp_balance (
    user_id    UUID    PRIMARY KEY REFERENCES app_users(id) ON DELETE CASCADE,
    balance    INTEGER NOT NULL DEFAULT 0 CHECK (balance >= 0),
    version    BIGINT  NOT NULL DEFAULT 0,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE content_revisions (
    kind     TEXT PRIMARY KEY
        CHECK (kind IN ('activities','missions','quotes','reminder_templates','config')),
    revision INTEGER NOT NULL CHECK (revision >= 1)
);

CREATE TABLE content_payloads (
    kind         TEXT    NOT NULL
        CHECK (kind IN ('activities','missions','quotes','reminder_templates','config')),
    revision     INTEGER NOT NULL CHECK (revision >= 1),
    locales      TEXT[]  NOT NULL DEFAULT '{en}',
    payload      JSONB   NOT NULL,
    published_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (kind, revision)
);

CREATE TABLE sync_operations (
    user_id        UUID   NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    operation_id   UUID   NOT NULL,
    op_type        TEXT   NOT NULL,
    schema_version INTEGER NOT NULL CHECK (schema_version >= 1),
    status         TEXT   NOT NULL CHECK (status IN ('applied','rejected')),
    reject_reason  TEXT   NULL,
    result         JSONB  NULL,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, operation_id)
);
CREATE INDEX idx_sync_ops_created ON sync_operations (created_at);

CREATE TABLE idempotency_keys (
    user_id      UUID   NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    idem_key     UUID   NOT NULL,
    endpoint     TEXT   NOT NULL,
    status       TEXT   NOT NULL CHECK (status IN ('in_progress','completed')),
    response     JSONB  NULL,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    completed_at TIMESTAMPTZ NULL,
    PRIMARY KEY (user_id, idem_key)
);
CREATE INDEX idx_idem_created ON idempotency_keys (created_at);

CREATE TABLE user_feed_state (
    user_id  UUID   PRIMARY KEY REFERENCES app_users(id) ON DELETE CASCADE,
    last_seq BIGINT NOT NULL DEFAULT 0 CHECK (last_seq >= 0)
);

CREATE TABLE change_feed (
    user_id    UUID   NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    seq        BIGINT NOT NULL,
    kind       TEXT   NOT NULL
        CHECK (kind IN ('focus_session','activity_session','mission_claim_result','preferences','profile','tombstone')),
    payload    JSONB  NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, seq)
);
CREATE INDEX idx_feed_user ON change_feed (user_id, seq DESC);
CREATE INDEX idx_feed_created ON change_feed (created_at);

CREATE TABLE feedback (
    id                  UUID   PRIMARY KEY,
    user_id             UUID   NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    message             TEXT   NOT NULL CHECK (char_length(message) BETWEEN 1 AND 2000),
    category            TEXT   NOT NULL DEFAULT 'OTHER' CHECK (category IN ('BUG','IDEA','OTHER')),
    consent_diagnostics BOOLEAN NOT NULL DEFAULT false,
    app_version         TEXT   NOT NULL,
    platform            TEXT   NOT NULL,
    locale              TEXT   NOT NULL,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_feedback_user ON feedback (user_id, created_at DESC);

CREATE TABLE export_jobs (
    id              UUID        PRIMARY KEY,
    user_id         UUID        NULL REFERENCES app_users(id) ON DELETE SET NULL,
    status          TEXT        NOT NULL CHECK (status IN ('queued','done','failed','expired')),
    attempts        INTEGER     NOT NULL DEFAULT 0 CHECK (attempts >= 0),
    next_retry_at   TIMESTAMPTZ NULL,
    requested_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    completed_at    TIMESTAMPTZ NULL,
    expires_at      TIMESTAMPTZ NULL,
    artifact_path   TEXT        NULL,
    artifact_sha256 TEXT        NULL,
    artifact_json   TEXT        NULL,
    error           TEXT        NULL
);
CREATE INDEX idx_export_user_time ON export_jobs (user_id, requested_at DESC);

CREATE TABLE account_deletion_jobs (
    id            UUID        PRIMARY KEY,
    user_id       UUID        NULL UNIQUE REFERENCES app_users(id) ON DELETE SET NULL,
    firebase_uid  TEXT        NOT NULL UNIQUE,
    status        TEXT        NOT NULL
        CHECK (status IN ('pending','purging_db','deleting_firebase','done','failed')),
    attempts      INTEGER     NOT NULL DEFAULT 0 CHECK (attempts >= 0),
    next_retry_at TIMESTAMPTZ NULL,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    terminal_at   TIMESTAMPTZ NULL,
    error         TEXT        NULL
);
CREATE INDEX idx_deletion_created ON account_deletion_jobs (created_at);
