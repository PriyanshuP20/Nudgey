-- Task 15 P2.4: one server-side draft per environment.
-- Drafts are validated before they are stored, carry the published revision
-- they were based on, and are discarded atomically by publish/rollback.

CREATE TABLE config_drafts (
    env          TEXT        PRIMARY KEY,
    payload      JSONB       NOT NULL,
    base_revision INTEGER    NOT NULL CHECK (base_revision >= 0),
    updated_by   TEXT        NOT NULL,
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);
