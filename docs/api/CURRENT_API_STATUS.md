# Nudgey API — Current Status

**Verified:** 2 January 2027 against the live Render deployment
**Base URL:** `https://nudgey.onrender.com`
**Environment:** `production`
**API version:** `v1`
**Database schema:** Flyway **V14**
**Authentication:** Firebase ID token in `Authorization: Bearer <idToken>` (anonymous Firebase tokens return `403 E-GUEST-LOCAL-ONLY`; guest mode is local-only)

Companion files:

- [Postman collection](nudgey.postman_collection.json)
- [Postman environment](nudgey.postman_environment.json)
- The full v1 contract and backend architecture records are kept in the external docs archive.

## Live checks (2027-01-02)

| Check | Result |
|---|---|
| `GET /v1` | ✅ 200 — `appEnv: production` |
| `GET /v1/healthz` | ✅ 200 — `dbState: ok` |
| `GET /v1/readyz` | ✅ 200 — `database: ok`, `auth: ok` |
| `GET /v1/content/activities` | ✅ 200 — revision 1, 10 items |
| `GET /v1/content/missions` | ✅ 200 — revision 2 |
| `GET /v1/content/quotes` | ✅ 200 — revision 1, 5 items |
| `GET /v1/content/reminder-templates` | ✅ 200 — revision 1 |
| `GET /v1/content/config` | ✅ 200 — revision **11**, **15** flags matching `Feature.entries` |
| `GET /v1/bootstrap` | ✅ 200 — activities/missions/quotes/reminders/config revisions |
| `GET /v1/admin/config`, `/v1/admin/roles`, `/v1/admin/config/publish` | ✅ 404 — admin CMS routes retired |
| `POST /v1/admin/config/publish` | ✅ 404 — admin CMS routes retired |
| Protected route without token | ✅ 401 |
| `Authorization: Bearer dev:test` | ✅ 401 (dev auth disabled in production) |
| `POST /v1/notifications/test` | ⚠️ 403 — dev-only route; not available in production |

Backend integration suite: **50 tests, 0 failures** against embedded PostgreSQL, **66.5%**
instruction coverage (JaCoCo floor **65%**).

## Route inventory

“Auth” means the route requires a Firebase ID token; unauthenticated calls return 401. Rate-limited
routes count per user id.

| Method | Path | Auth | Current status |
|---|---|---|---|
| `GET` | `/v1` | No | ✅ Live |
| `GET` | `/v1/healthz` | No | ✅ Live; `dbState` reported |
| `GET` | `/v1/readyz` | No | ✅ Live; database + auth readiness |
| `GET` | `/v1/metrics` | Internal token | 🧪 Implemented; process-local counters |
| `GET` | `/v1/bootstrap` | No | ✅ Live; content revisions + server time |
| `GET` | `/v1/content/activities` | No | ✅ Live; 10 activities, query filters, ETag |
| `GET` | `/v1/content/missions` | No | ✅ Live |
| `GET` | `/v1/content/quotes` | No | ✅ Live |
| `GET` | `/v1/content/reminder-templates` | No | ✅ Live |
| `GET` | `/v1/content/config` | No | ✅ Live; flags, typed values, kill switches, update policy, maintenance, ETag/304 |
| `GET` | `/v1/me` | Bearer | ✅ Implemented; 401 verified without token |
| `GET` | `/v1/me/preferences` | Bearer | ✅ Implemented; covered by integration tests |
| `POST` | `/v1/devices` | Bearer | ✅ Implemented; upsert keyed on the client id (stable Android-ID UUID on current builds) |
| `PATCH` | `/v1/devices/{clientId}` | Bearer | ✅ Implemented; FCM token/topics; one token belongs to one installation |
| `POST` | `/v1/feedback` | Bearer | ✅ Implemented; requires registered device |
| `POST` | `/v1/sync/push` | Bearer | ✅ Implemented; idempotent by `operationId`; 401 verified |
| `GET` | `/v1/sync/pull` | Bearer | ✅ Implemented; cursor feed + tombstones |
| `GET` | `/v1/sync/outbox-status` | Bearer | ✅ Dev diagnostic |
| `POST` | `/v1/missions/{missionId}/claim` | Bearer | ✅ Implemented; idempotency key required |
| `GET` | `/v1/rewards/balance` | Bearer | ✅ Implemented |
| `GET` | `/v1/progress` | Bearer | ✅ Implemented; 401 verified without token |
| `GET` | `/v1/notifications` | Bearer | ✅ Implemented; announcements feed |
| `POST` | `/v1/notifications/{id}/read` | Bearer | ✅ Implemented |
| `POST` | `/v1/notifications/test` | Bearer | ⚠️ Dev-only; 403 in production |
| `POST` | `/v1/me/export` | Bearer | ✅ Implemented; durable export job |
| `GET` | `/v1/me/export/{jobId}` | Bearer | ✅ Implemented; poll status |
| `GET` | `/v1/me/export/{jobId}/download` | Bearer | ✅ Implemented; JSON download |
| `DELETE` | `/v1/me` | Bearer | ✅ Implemented; durable account deletion returns `jobId` + `statusToken` |
| `GET` | `/v1/me/deletion/{jobId}` | `X-Deletion-Token` (Bearer fallback) | ✅ Implemented; deletion status after identity deletion |
| `POST` | `/internal/jobs/run` | Internal token | ⚠️ Restricted; 401 without `INTERNAL_JOBS_TOKEN` |

## Content snapshot

| Content | Revision | Items/notes |
|---|---:|---|
| Activities | 1 | 10: walk, music, stretch, journal, book, cook, tidy, creative, call, longer walk |
| Missions | 2 | Daily/weekly/special definitions |
| Quotes | 1 | 5 weighted quotes |
| Reminder templates | 1 | Fixed/interval reminder definitions |
| Config | **11** | **15** feature flags matching `Feature.entries`, kill switches, sync thresholds, Android/iOS update policy |

All live feature flags are currently `true`, including `feature.app_gate`, `feature.app_gate.hard`,
`feature.backend`, `feature.sync`, `feature.content.remote`, `feature.themes`, and
`feature.telemetry`.

## Deployment notes

- Render service `nudgey` auto-deploys from `main`; database schema is **V14** and config revision
  is **11** (V14 applied 2 Jan 2027).
- The reviewed 1.4.1 backend and website are live: `/v1/admin/*` and the legacy website `/admin/`
  both return 404; V14 adds `account_deletion_jobs.status_token_hash` for `X-Deletion-Token` polling.
- `1.4.0` (`versionCode 1002002`) is the current app release.
- Migrations run through Flyway only. Runtime role `nudgey_api` has DML-only grants on runtime user
  tables, no `CREATE` on `public`, and no membership in `nudgey_migrator`; the separate
  `nudgey_migrator` role owns schema migrations. `nudgey_api` has read-only access to
  `content_payloads`, `content_revisions`, `announcements`, `mission_definitions`, and
  `flyway_schema_history`. Default privileges no longer auto-grant DML on future tables to
  `nudgey_api`; migration SQL must grant runtime privileges explicitly.
- Remote config is a single JSON blob in `content_payloads` served by `GET /v1/content/config`; there
  is no admin dashboard/API. Apply config edits as a new content revision with the migration role.
- The admin CMS tables from earlier builds were archived outside the repo and dropped in V12.

## Known caveats

- **Authenticated production flows** (sync, export, delete, account lifecycle) passed the release
  sign-off with a real Firebase user on 21 Nov 2026.
- **Device rows:** current app builds send a UUIDv5 derived from the Android ID, and the backend keeps
  one FCM token on one installation row. Older random-client-id rows were pruned on 21 Nov 2026.
- **Server push:** FCM delivery requires `FIREBASE_SERVICE_ACCOUNT_JSON` on Render. The test route is
  dev-only; announcement list/read routes work without a service account.
- **Supabase Storage** is optional. Export artifacts fall back to Postgres when storage is not
  configured.
- **Render free tier** may cold-start; first request latency can be higher than `/v1/healthz` after
  idle periods.
- **Admin dashboard:** removed from the website; remote config is edited via config revisions.

## Auth quick check

```bash
# Public
curl -sS https://nudgey.onrender.com/v1/healthz

# Protected (expects 401 without a token)
curl -sS https://nudgey.onrender.com/v1/me

# Dev token must be rejected in production
curl -sS -H 'Authorization: Bearer dev:test' \
  https://nudgey.onrender.com/v1/me
```
