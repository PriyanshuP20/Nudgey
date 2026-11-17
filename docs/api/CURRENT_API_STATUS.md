# Nudgey API — Current Status

**Verified:** 17 November 2026 against the live Render deployment
**Base URL:** `https://nudgey.onrender.com`
**Environment:** `production`
**API version:** `v1`
**Authentication:** Firebase ID token in `Authorization: Bearer <idToken>`

Companion files:

- [Postman collection](nudgey.postman_collection.json)
- [Postman environment](nudgey.postman_environment.json)
- [Full v1 contract (archived implementation record)](../archive/tasks/task_8/api_inventory.md)
- [Backend architecture (archived)](../archive/tasks/task_8/architecture.md)

## Live checks (2026-11-17)

| Check | Result |
|---|---|
| `GET /v1` | ✅ 200 — `appEnv: production` |
| `GET /v1/healthz` | ✅ 200 — `dbState: ok` |
| `GET /v1/readyz` | ✅ 200 — `database: ok`, `auth: ok` |
| `GET /v1/content/activities` | ✅ 200 — revision 1, 10 items |
| `GET /v1/content/missions` | ✅ 200 — revision 1 |
| `GET /v1/content/quotes` | ✅ 200 — revision 1, 5 items |
| `GET /v1/content/reminder-templates` | ✅ 200 — revision 1 |
| `GET /v1/content/config` | ✅ 200 — revision 2, all 13 feature flags enabled |
| `GET /v1/bootstrap` | ✅ 200 — activities/missions/quotes/reminders/config revisions |
| Protected route without token | ✅ 401 |
| `Authorization: Bearer dev:test` | ✅ 401 (dev auth disabled in production) |
| `POST /v1/notifications/test` | ⚠️ 403 — dev-only route; not available in production |

Backend integration suite: **5 tests, 0 failures** against embedded PostgreSQL (migrations/content,
auth/serialization/sync, content revisions, notifications/internal jobs, account deletion).

## Route inventory

“Auth” means the route requires a Firebase ID token; unauthenticated calls return 401.

| Method | Path | Auth | Current status |
|---|---|---|---|
| `GET` | `/v1` | No | ✅ Live |
| `GET` | `/v1/healthz` | No | ✅ Live; `dbState` reported |
| `GET` | `/v1/readyz` | No | ✅ Live; database + auth readiness |
| `GET` | `/v1/metrics` | Internal token | 🧪 Implemented; process-local request/error/latency counters (not yet deployed) |
| `GET` | `/v1/bootstrap` | No | ✅ Live; content revisions + server time |
| `GET` | `/v1/content/activities` | No | ✅ Live; 10 activities, query filters, ETag |
| `GET` | `/v1/content/missions` | No | ✅ Live |
| `GET` | `/v1/content/quotes` | No | ✅ Live |
| `GET` | `/v1/content/reminder-templates` | No | ✅ Live |
| `GET` | `/v1/content/config` | No | ✅ Live; flags, thresholds, update policy |
| `GET` | `/v1/me` | Bearer | ✅ Implemented; 401 verified without token |
| `GET` | `/v1/me/preferences` | Bearer | ✅ Implemented; covered by integration tests |
| `POST` | `/v1/devices` | Bearer | ✅ Implemented; idempotent device upsert |
| `PATCH` | `/v1/devices/{clientId}` | Bearer | ✅ Implemented; FCM token/topics |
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
| `DELETE` | `/v1/me` | Bearer | ✅ Implemented; durable account deletion |
| `GET` | `/v1/me/deletion/{jobId}` | Bearer | ✅ Implemented; deletion status |
| `POST` | `/internal/jobs/run` | Internal token | ⚠️ Restricted; 401 without `INTERNAL_JOBS_TOKEN` |

## Content snapshot

| Content | Revision | Items/notes |
|---|---:|---|
| Activities | 1 | 10: walk, music, stretch, journal, book, cook, tidy, creative, call, longer walk |
| Missions | 1 | Daily/weekly/special definitions |
| Quotes | 1 | 5 weighted quotes |
| Reminder templates | 1 | Fixed/interval reminder definitions |
| Config | 2 | 13 feature flags, sync thresholds, Android/iOS update policy |

All live feature flags are currently `true`, including `feature.backend`, `feature.sync`,
`feature.content.remote`, `feature.themes`, and `feature.telemetry`.

## Known caveats

- **Authenticated production flows** (sync, export, delete, account lifecycle) were verified by the
  backend integration suite, not re-exercised with a real Firebase user during this pass. The Android
  device is currently in Guest mode.
- **Server push:** FCM delivery requires `FIREBASE_SERVICE_ACCOUNT_JSON` on Render. The test route is
  dev-only; production announcement list/read routes work without a service account.
- **Supabase Storage** is optional. Export artifacts fall back to Postgres when storage is not
  configured.
- **Render free tier** may cold-start; first request latency can be higher than `/v1/healthz` after
  idle periods.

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
