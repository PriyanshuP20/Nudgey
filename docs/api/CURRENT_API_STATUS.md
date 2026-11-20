# Nudgey API — Current Status

**Verified:** 21 November 2026 against the live Render deployment
**Base URL:** `https://nudgey.onrender.com`
**Deployed commit:** `788a4bb`
**Environment:** `production`
**API version:** `v1`
**Database schema:** Flyway **V6**
**Authentication:** Firebase ID token in `Authorization: Bearer <idToken>`

Companion files:

- [Postman collection](nudgey.postman_collection.json)
- [Postman environment](nudgey.postman_environment.json)
- [Full v1 contract (archived implementation record)](../archive/tasks/task_8/api_inventory.md)
- [Backend architecture (archived)](../archive/tasks/task_8/architecture.md)

## Live checks (2026-11-21)

| Check | Result |
|---|---|
| `GET /v1` | ✅ 200 — `appEnv: production` |
| `GET /v1/healthz` | ✅ 200 — `dbState: ok` |
| `GET /v1/readyz` | ✅ 200 — `database: ok`, `auth: ok` |
| `GET /v1/content/activities` | ✅ 200 — revision 1, 10 items |
| `GET /v1/content/missions` | ✅ 200 — revision 1 |
| `GET /v1/content/quotes` | ✅ 200 — revision 1, 5 items |
| `GET /v1/content/reminder-templates` | ✅ 200 — revision 1 |
| `GET /v1/content/config` | ✅ 200 — revision **5**, **16** feature flags, ETag; `If-None-Match` → 304 |
| `GET /v1/bootstrap` | ✅ 200 — activities/missions/quotes/reminders/config revisions |
| `GET /v1/admin/me` without token | ✅ 401 |
| `GET /v1/admin/me` as owner | ✅ 200 — `roles: ["admin"]` |
| `GET /v1/admin/me` as non-admin | ✅ 403 `E-ADMIN-REQUIRED` |
| Protected route without token | ✅ 401 |
| `Authorization: Bearer dev:test` | ✅ 401 (dev auth disabled in production) |
| `POST /v1/notifications/test` | ⚠️ 403 — dev-only route; not available in production |

Backend integration suite: **30 tests, 0 failures** against embedded PostgreSQL (migrations/content,
auth/serialization/sync, content revisions, notifications/internal jobs, account deletion, admin
roles/registry/drafts/preview/publish/rollback/conflict, force-update/maintenance enforcement, device
token rebinding).

## Route inventory

“Auth” means the route requires a Firebase ID token; unauthenticated calls return 401. Admin routes
additionally require an active managed `admin` role and are rate-limited per uid.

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
| `DELETE` | `/v1/me` | Bearer | ✅ Implemented; durable account deletion |
| `GET` | `/v1/me/deletion/{jobId}` | Bearer | ✅ Implemented; deletion status |
| `GET` | `/v1/admin/me` | Admin | ✅ Live; roles for the signed-in uid |
| `GET` | `/v1/admin/config` | Admin | ✅ Live; current payload, revision, schema, ETag |
| `GET` | `/v1/admin/config/draft` | Admin | ✅ Live; server-side draft per environment |
| `PUT` | `/v1/admin/config/draft` | Admin | ✅ Live; expected revision required |
| `DELETE` | `/v1/admin/config/draft` | Admin | ✅ Live; discard |
| `POST` | `/v1/admin/config/preview` | Admin | ✅ Live; diff against the live revision |
| `GET` | `/v1/admin/config/history` | Admin | ✅ Live; revision list |
| `GET` | `/v1/admin/config/revisions/{revision}` | Admin | ✅ Live; historical payload |
| `GET` | `/v1/admin/config/audit` | Admin | ✅ Live; before/after audit rows |
| `POST` | `/v1/admin/config/publish` | Admin | ✅ Live; atomic publish, 409 on stale revision |
| `POST` | `/v1/admin/config/rollback` | Admin | ✅ Live; creates a new revision from a historical payload |
| `GET` | `/v1/admin/registry` | Admin | ✅ Live; 25 registered keys with type/owner/constraints |
| `PUT` | `/v1/admin/registry/{key}` | Admin | ✅ Live; audited upsert |
| `GET` | `/v1/admin/roles` | Admin | ✅ Live; managed roles |
| `POST` | `/v1/admin/roles` | Admin | ✅ Live; audited grant |
| `DELETE` | `/v1/admin/roles/{uid}` | Admin | ✅ Live; audited revoke/tombstone |
| `POST` | `/internal/jobs/run` | Internal token | ⚠️ Restricted; 401 without `INTERNAL_JOBS_TOKEN` |

## Content snapshot

| Content | Revision | Items/notes |
|---|---:|---|
| Activities | 1 | 10: walk, music, stretch, journal, book, cook, tidy, creative, call, longer walk |
| Missions | 1 | Daily/weekly/special definitions |
| Quotes | 1 | 5 weighted quotes |
| Reminder templates | 1 | Fixed/interval reminder definitions |
| Config | **5** | **16** feature flags, typed values, kill switches, sync thresholds, Android/iOS update policy, maintenance |
| Admin registry | — | **25** keys (16 flag keys + 9 typed-value keys) |

All live feature flags are currently `true`, including `feature.backend`, `feature.sync`,
`feature.content.remote`, `feature.themes`, and `feature.telemetry`.

## Deployment notes

- Render service `nudgey` auto-deploys from `main`; the live commit is `788a4bb` and the schema is V6.
- `1.0.0` (`versionCode 3`) is live on Play, tagged `v1.0.0`.
- Migrations run through Flyway only. Production needed a one-time privilege fix: `nudgey_api` has
  `CREATE` on schema `public` and membership in the table-owning role (`nudgey_migrator`).
- The owner Firebase account (`Vp7A2bnbOZgWN8CcP60LN7ICy7C2`) holds the managed production admin role,
  granted through the audited bootstrap path.
- The first admin is created with `scripts/grant_admin.sh <firebase-uid>`; later grants/revokes go
  through `/v1/admin/roles`.

## Known caveats

- **Authenticated production flows** (sync, export, delete, account lifecycle) passed the release
  sign-off with a real Firebase user on 21 Nov 2026.
- **Device rows:** current app builds send a UUIDv5 derived from the Android ID, and the backend keeps
  one FCM token on one installation row. Older random-client-id rows were pruned on 21 Nov 2026.
- **Server push:** FCM delivery requires `FIREBASE_SERVICE_ACCOUNT_JSON` on Render. The test route is
  dev-only; announcement list/read routes work without a service account. Config-refresh pings are
  best-effort.
- **Supabase Storage** is optional. Export artifacts fall back to Postgres when storage is not
  configured.
- **Render free tier** may cold-start; first request latency can be higher than `/v1/healthz` after
  idle periods.
- **Dashboard:** `https://nudgey-littlebridge.web.app/admin/` uses Firebase Auth; the hosting CSP now
  allows `identitytoolkit.googleapis.com`, `securetoken.googleapis.com`, and
  `https://nudgey.onrender.com`.

## Auth quick check

```bash
# Public
curl -sS https://nudgey.onrender.com/v1/healthz

# Protected (expects 401 without a token)
curl -sS https://nudgey.onrender.com/v1/me

# Dev token must be rejected in production
curl -sS -H 'Authorization: Bearer dev:test' \
  https://nudgey.onrender.com/v1/me

# Admin (expects 401 without a token)
curl -sS https://nudgey.onrender.com/v1/admin/me
```
