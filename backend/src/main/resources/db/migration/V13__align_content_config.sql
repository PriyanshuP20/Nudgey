-- Align the remote config blob with the app's Feature enum and the current
-- release. Config changes are applied as a new content revision (manual SQL or
-- deployment migration); there is no draft/publish CMS.

INSERT INTO content_payloads (kind, revision, locales, payload)
SELECT
    'config',
    COALESCE(MAX(revision), 0) + 1,
    ARRAY['en'],
    $config$
{
  "flags": {
    "feature.app_gate": true,
    "feature.app_gate.hard": true,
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
  "latestAppVersion": "1.4.0",
  "updatePolicy": {
    "android": {
      "minSupportedVersion": "1.2.0",
      "minSupportedVersionCode": 1002000,
      "softPromptVersion": "1.4.0",
      "softPromptVersionCode": 1002002,
      "latestVersion": "1.4.0",
      "latestVersionName": "1.4.0",
      "latestVersionCode": 1002002,
      "forceUpdateEnabled": true,
      "softUpdateEnabled": true,
      "remindAfterHours": 1,
      "maxPromptsPerVersion": 10,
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
$config$::jsonb
FROM content_payloads
WHERE kind = 'config';

UPDATE content_revisions
SET revision = (
    SELECT MAX(revision)
    FROM content_payloads
    WHERE kind = 'config'
)
WHERE kind = 'config';
