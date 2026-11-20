# Task 15 — Operations Runbook

Last updated: 21 November 2026 · Backend `084df4e` · Dashboard `084df4e`

## Environments

| Piece | URL |
|---|---|
| API | https://nudgey.onrender.com |
| Dashboard | https://nudgey-littlebridge.web.app/admin/ |
| Firebase project | `nudgey-littlebridge` |
| Render service | `nudgey` (`srv-dbip0fks728c73ftsa60`, branch `main`) |
| Database | Production Postgres (schema owned by `nudgey_migrator`; API user `nudgey_api`) |

Never point development or E2E at production config. Use local Postgres + local Ktor.

## Deploy the backend

1. Merge the reviewed commit into `main` and push. Render auto-deploys `main`.
2. Required environment:
   - `DB_MIGRATE_ON_START=true` during a migration release (then optionally `false`)
   - `DASHBOARD_ORIGINS` includes the dashboard origins
   - `FIREBASE_PROJECT_ID`, `FIREBASE_SERVICE_ACCOUNT_JSON` (push/claims)
3. Migration privileges (learned the hard way):
   - API role `nudgey_api` needs `USAGE, CREATE` on schema `public`.
   - API role must be a member of the role that owns existing tables (`nudgey_migrator`) so `ALTER TABLE`/`CREATE INDEX` succeed.
   - If a migration fails, Flyway rolls it back but validation then blocks startup until the pending migration is applied.
4. Verify:
   ```bash
   curl -s https://nudgey.onrender.com/v1/readyz
   curl -s -o /dev/null -w '%{http_code}\n' https://nudgey.onrender.com/v1/admin/me   # 401 without token
   curl -s -o /dev/null -w '%{http_code}\n' https://nudgey.onrender.com/v1/content/config
   ```
   Render logs must show `Successfully applied N migration(s)` and `schema now at 6`.

## Deploy the dashboard

```bash
cd website
npm run build      # env vars are inlined at build time
npm run deploy
```

Requires `NEXT_PUBLIC_FIREBASE_*` and `NEXT_PUBLIC_API_BASE_URL` (production: `https://nudgey.onrender.com`). Verify `GET https://nudgey-littlebridge.web.app/admin/` returns 200 and sign in reaches the overview.

## Grant or revoke an admin

Preferred API (another admin):
- `POST /v1/admin/roles` `{"uid":"<firebase-uid>"}`
- `DELETE /v1/admin/roles/{uid}`

First admin / lockout recovery:
```bash
DATABASE_URL=postgresql://... scripts/grant_admin.sh <firebase-uid>
DATABASE_URL=... scripts/grant_admin.sh --list
```
The script writes the role and audit row directly. Use production credentials only for an intentional bootstrap.

## Publish a config

1. Dashboard → **Features/Release**, edit; **Review & publish** validates and shows the JSON diff.
2. Confirm. Publish is atomic and audited; revision increments by 1.
3. Verify `GET /v1/content/config` returns the new revision and ETag. A second request with `If-None-Match` must return `304`.

Conflict: `409 E-CONFLICT` means another publish happened. Refresh, reapply the edit, publish again.

## Rollback

Dashboard → **History & audit** → **Roll back** on a prior revision, or:
```bash
POST /v1/admin/config/rollback {"expectedRevision":<current>,"targetRevision":<old>}
```
Creates a **new** revision from the old payload; history is never deleted.

## Kill switch

Publish `killSwitches: ["feature.key"]` (or set `killSwitch: true` on a rule). The client cannot override it with a debug override.
Use `kill.global` only for a global network-backed safe mode. Clear the array and republish to restore.

## Maintenance mode

Publish:
```json
"maintenance": {
  "enabled": true,
  "message": { "en": "Back shortly" },
  "recoveryAtEpochMillis": 1795300000000,
  "retryAfterSeconds": 60
}
```
Protected routes return `503 E-MAINTENANCE`; health, ready, config, update-policy, auth, and admin routes stay exempt. The client blocks with a retry screen and honours a cached enabled state for 24 h offline, then fails open.

Recovery: set `enabled=false` and publish, or roll back to the prior revision. Verify a protected route is no longer 503.

## Force / soft update

Publish `updatePolicy.android` with `minSupportedVersionCode` (force), `softPromptVersionCode` (soft), `forceUpdateEnabled`, `softUpdateEnabled`, localized `title`/`message`, `storeUrl`, `fallbackUrl`, `remindAfterHours`, `maxPromptsPerVersion`, `channels`.

- Server enforcement: protected requests carrying `X-App-Version-Code` below the minimum get `426 E-UNSUPPORTED-VERSION`.
- App: force blocks with a non-dismissible card; soft uses a themed sheet with prompt caps and persisted dismissal.
- Emergency: set `policyEnforcement.enabled=false` in the payload to stop server enforcement without a redeploy; fix the version policy and republish.

## Incident checklist

- API 503 / readiness degraded → check Render logs for Flyway/permission errors, then fix DB privileges or roll back the service to the previous commit.
- Bad config published → roll back to the prior revision; verify `/v1/content/config` and a device refresh.
- Force update too aggressive → lower `minSupportedVersionCode` / disable `forceUpdateEnabled`, publish, verify 200 for the affected clients.
- Dashboard unreachable → Firebase Hosting release history / redeploy; API remains available.

## Verification commands

```bash
cd backend && ./gradlew test
./gradlew :core:featureflags:testAndroidHostTest :core:data:testAndroidHostTest :app:testDebugUnitTest
cd website && npm run lint && npm run build
```
