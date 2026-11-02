-- Task 13: make every app feature flag server-managed via /v1/content/config.
-- Revision 2 adds feature.* keys (matching Feature.key in the app) on top of
-- the original config; legacy sync.enable/backend.enable remain for old builds.

INSERT INTO content_payloads (kind, revision, locales, payload) VALUES
('config', 2, ARRAY['en'], $config$
{
  "flags": {
    "backend.enable": true,
    "sync.enable": true,
    "content.serverDriven": true,
    "feature.home": true,
    "feature.focus": true,
    "feature.settings": true,
    "feature.missions": true,
    "feature.progress": true,
    "feature.activities": true,
    "feature.notifications": true,
    "feature.deeplinks": true,
    "feature.telemetry": true,
    "feature.backend": true,
    "feature.sync": true,
    "feature.themes": true,
    "feature.content.remote": true
  },
  "killSwitches": {},
  "thresholds": {"syncBatchOps": 100, "syncBatchBytes": 524288},
  "latestAppVersion": "1.0.0",
  "updatePolicy": {
    "android": {
      "minSupportedVersion": "1.0.0",
      "softPromptVersion": "1.0.0",
      "latestVersion": "1.0.0",
      "storeUrl": "https://play.google.com/store/apps/details?id=com.littlebridge.nudgey",
      "releaseNotes": []
    },
    "ios": {
      "minSupportedVersion": "1.0.0",
      "softPromptVersion": "1.0.0",
      "latestVersion": "1.0.0",
      "storeUrl": "https://apps.apple.com/",
      "releaseNotes": []
    }
  }
}
$config$::jsonb)
ON CONFLICT (kind, revision) DO NOTHING;

UPDATE content_revisions SET revision = 2 WHERE kind = 'config';
