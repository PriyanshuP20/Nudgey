-- G3 message-center and device-topic storage.

ALTER TABLE user_devices
    ADD COLUMN topics JSONB NOT NULL DEFAULT '[]'::jsonb;

CREATE TABLE announcements (
    id           UUID        PRIMARY KEY,
    category     TEXT        NOT NULL CHECK (category IN ('UPDATE','TIP')),
    copy         JSONB       NOT NULL,
    action       JSONB       NOT NULL DEFAULT '{"type":"none"}'::jsonb,
    published_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    expires_at   TIMESTAMPTZ NULL,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_announcements_published ON announcements (published_at DESC, id DESC);

CREATE TABLE announcement_reads (
    user_id         UUID        NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    announcement_id UUID        NOT NULL REFERENCES announcements(id) ON DELETE CASCADE,
    read_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, announcement_id)
);

INSERT INTO announcements (id, category, copy, action, published_at) VALUES
    ('00000000-0000-4000-8000-000000000001', 'TIP',
     '{"en":{"title":"A small pause is enough","body":"Even one minute away from the screen can reset your attention."}}'::jsonb,
     '{"type":"none"}'::jsonb,
     now() - interval '2 days'),
    ('00000000-0000-4000-8000-000000000002', 'UPDATE',
     '{"en":{"title":"Welcome to Nudgey","body":"Focus sessions, breaks, and mindful activities now sync across your devices."}}'::jsonb,
     '{"type":"activity_landing"}'::jsonb,
     now() - interval '1 day')
ON CONFLICT (id) DO NOTHING;
