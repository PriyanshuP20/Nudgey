-- Task 15 (v2): remote config platform.
-- Extends the existing content revision store; does not replace it.

CREATE TABLE admin_roles (
    uid        TEXT        PRIMARY KEY,
    role       TEXT        NOT NULL CHECK (role IN ('admin')),
    granted_by TEXT        NULL,
    granted_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    revoked_at TIMESTAMPTZ NULL
);

CREATE TABLE config_versions (
    id            UUID        PRIMARY KEY,
    revision      INTEGER     NOT NULL UNIQUE CHECK (revision >= 1),
    env           TEXT        NOT NULL DEFAULT 'prod',
    state         TEXT        NOT NULL CHECK (state IN ('draft','published','superseded')),
    author_uid    TEXT        NULL,
    notes         TEXT        NULL,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    published_at  TIMESTAMPTZ NULL,
    superseded_at TIMESTAMPTZ NULL
);

CREATE INDEX idx_config_versions_env_state
    ON config_versions (env, state, revision DESC);

CREATE TABLE audit_log (
    id         UUID        PRIMARY KEY,
    actor_uid  TEXT        NOT NULL,
    action     TEXT        NOT NULL,
    entity     TEXT        NOT NULL,
    entity_id  TEXT        NULL,
    before     JSONB       NULL,
    after      JSONB       NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_audit_log_created ON audit_log (created_at DESC);

CREATE TABLE flag_registry (
    key           TEXT        PRIMARY KEY,
    kind          TEXT        NOT NULL CHECK (kind IN ('flag','value')),
    type          TEXT        NOT NULL CHECK (type IN ('BOOL','INT','LONG','DOUBLE','STRING','ENUM','STRING_LIST','JSON')),
    constraints   JSONB       NOT NULL DEFAULT '{}'::jsonb,
    description   TEXT        NULL,
    platform      TEXT        NULL,
    introduced_in TEXT        NULL,
    removed_in    TEXT        NULL,
    owner         TEXT        NULL,
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Device metadata for server-side version/channel enforcement (nullable so
-- builds that do not report them keep working).
ALTER TABLE user_devices ADD COLUMN IF NOT EXISTS app_version_code INTEGER NULL;
ALTER TABLE user_devices ADD COLUMN IF NOT EXISTS install_channel TEXT NULL;

-- Seed the current config revision as the first published version.
INSERT INTO config_versions (id, revision, env, state, notes, published_at)
SELECT gen_random_uuid(), revision, 'prod', 'published',
       'Imported from existing content payload', now()
FROM content_revisions
WHERE kind = 'config'
ON CONFLICT (revision) DO NOTHING;

-- Seed the registry with the flags and typed parameters shipped in 1.0.0.
INSERT INTO flag_registry (key, kind, type, description, platform, introduced_in)
VALUES
    ('feature.home', 'flag', 'BOOL', 'Home screen', 'android', '1.0.0'),
    ('feature.focus', 'flag', 'BOOL', 'Focus mode', 'android', '1.0.0'),
    ('feature.settings', 'flag', 'BOOL', 'Settings screen', 'android', '1.0.0'),
    ('feature.missions', 'flag', 'BOOL', 'Missions screen', 'android', '1.0.0'),
    ('feature.progress', 'flag', 'BOOL', 'Progress screen', 'android', '1.0.0'),
    ('feature.activities', 'flag', 'BOOL', 'Activities library', 'android', '1.0.0'),
    ('feature.notifications', 'flag', 'BOOL', 'Local notifications', 'android', '1.0.0'),
    ('feature.deeplinks', 'flag', 'BOOL', 'Incoming deep links', 'android', '1.0.0'),
    ('feature.telemetry', 'flag', 'BOOL', 'Analytics and crash reporting', 'android', '1.0.0'),
    ('feature.backend', 'flag', 'BOOL', 'Remote backend and account sync', 'android', '1.0.0'),
    ('feature.sync', 'flag', 'BOOL', 'Background synchronization', 'android', '1.0.0'),
    ('feature.themes', 'flag', 'BOOL', 'Theme selection', 'android', '1.0.0'),
    ('feature.content.remote', 'flag', 'BOOL', 'Server-driven content', 'android', '1.0.0'),
    ('config.focus.defaultMinutes', 'value', 'INT', 'Default focus session length', 'android', '1.0.0'),
    ('config.focus.shortBreakMinutes', 'value', 'INT', 'Short break length', 'android', '1.0.0'),
    ('config.focus.longBreakInterval', 'value', 'INT', 'Sessions between long breaks', 'android', '1.0.0'),
    ('config.focus.autoStartBreak', 'value', 'BOOL', 'Start a break after a focus session', 'android', '1.0.0'),
    ('config.focus.sound', 'value', 'ENUM', 'Default focus sound', 'android', '1.0.0'),
    ('config.focus.volume', 'value', 'INT', 'Default focus sound volume', 'android', '1.0.0'),
    ('config.home.dailyGoal', 'value', 'INT', 'Daily focus goal (sessions)', 'android', '1.0.0'),
    ('config.missions.dailyCount', 'value', 'INT', 'Daily missions shown', 'android', '1.0.0'),
    ('config.notifications.reminderMinutes', 'value', 'INT', 'Reminder cadence (minutes)', 'android', '1.0.0'),
    ('config.update.remindAfterHours', 'value', 'INT', 'Delay between soft-update prompts', 'android', '1.0.0'),
    ('config.maintenance.retrySeconds', 'value', 'INT', 'Maintenance retry interval', 'android', '1.0.0'),
    ('config.sync.batchOps', 'value', 'INT', 'Maximum sync operations per batch', 'android', '1.0.0')
ON CONFLICT (key) DO NOTHING;

UPDATE flag_registry SET constraints = '{"min":1,"max":180}' WHERE key = 'config.focus.defaultMinutes';
UPDATE flag_registry SET constraints = '{"min":1,"max":60}' WHERE key = 'config.focus.shortBreakMinutes';
UPDATE flag_registry SET constraints = '{"min":1,"max":10}' WHERE key = 'config.focus.longBreakInterval';
UPDATE flag_registry SET constraints = '{"allowed":["forest","ocean","none"]}' WHERE key = 'config.focus.sound';
UPDATE flag_registry SET constraints = '{"min":0,"max":100}' WHERE key = 'config.focus.volume';
UPDATE flag_registry SET constraints = '{"min":1,"max":20}' WHERE key = 'config.home.dailyGoal';
UPDATE flag_registry SET constraints = '{"min":1,"max":10}' WHERE key = 'config.missions.dailyCount';
UPDATE flag_registry SET constraints = '{"min":5,"max":1440}' WHERE key = 'config.notifications.reminderMinutes';
UPDATE flag_registry SET constraints = '{"min":1,"max":720}' WHERE key = 'config.update.remindAfterHours';
UPDATE flag_registry SET constraints = '{"min":5,"max":3600}' WHERE key = 'config.maintenance.retrySeconds';
UPDATE flag_registry SET constraints = '{"min":1,"max":500}' WHERE key = 'config.sync.batchOps';
