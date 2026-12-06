-- Align server mission policy with the plan-aware client:
--   * weekly session mission targets 3
--   * manual self-check missions award 0 XP
--   * daily focus claims accept the minimum plan (10 minutes); the client
--     enforces the exact 10/15/25-minute plan before claiming
ALTER TABLE mission_definitions
    DROP CONSTRAINT IF EXISTS mission_definitions_reward_xp_check;
ALTER TABLE mission_definitions
    ADD CONSTRAINT mission_definitions_reward_xp_check CHECK (reward_xp >= 0);

ALTER TABLE mission_claims
    DROP CONSTRAINT IF EXISTS mission_claims_xp_delta_check;
ALTER TABLE mission_claims
    ADD CONSTRAINT mission_claims_xp_delta_check CHECK (xp_delta >= 0);

UPDATE mission_definitions
SET target = 3, revision = revision + 1
WHERE id = 'weekly_sessions';

UPDATE mission_definitions
SET reward_xp = 0, revision = revision + 1
WHERE id IN ('short_break', 'social_free');

-- Publish a new missions content revision so clients refresh cached definitions.
INSERT INTO content_payloads (kind, revision, locales, payload)
SELECT
    'missions',
    2,
    locales,
    jsonb_set(
        jsonb_set(
            jsonb_set(payload, '{1,rewardXp}', '0'::jsonb),
            '{2,rewardXp}',
            '0'::jsonb
        ),
        '{3,target}',
        '3'::jsonb
    )
FROM content_payloads
WHERE kind = 'missions' AND revision = 1
ON CONFLICT (kind, revision) DO NOTHING;

UPDATE content_revisions
SET revision = 2
WHERE kind = 'missions' AND revision < 2;
