# nudgey-backend

Ktor REST API for Nudgey. **Colocated** in the Nudgey repository as `backend/`
(task_8 R-10 override, 2026-10-31) — a separate repo was the original ruling;
the existing Render service is bound to this repo, so the backend ships from
here with a root-level `Dockerfile` (Render `rootDir=""`,
`dockerfilePath="./Dockerfile"`).

This tree is a **standalone Gradle project** — it is not included by the
Android app's root Gradle build (no `include()` in the root
`settings.gradle.kts`), fulfilling R-10's intent: backend build/deploy/tests
stay out of the app's Gradle surface.

## Version pins (match the app's `gradle/libs.versions.toml`)

| Component | Version |
|---|---|
| Kotlin | 2.4.21 |
| Ktor (server) | 3.6.0 (family-aligned with the app's Ktor client) |
| Gradle | 9.6.0 (wrapper) |
| JDK | 21 (Docker: `eclipse-temurin:21`) |
| Postgres driver | 42.7.14 |
| Flyway | 13.12.0 |
| HikariCP | 7.1.0 |
| Firebase Admin | 9.11.0 |

## Local run

```bash
cd backend
./gradlew installDist
PORT=8080 \
APP_ENV=dev \
AUTH_DEV_MODE=true \
DATABASE_URL='jdbc:postgresql://localhost:5432/nudgey' \
DATABASE_USER=postgres DATABASE_PASSWORD=postgres \
DB_MIGRATE_ON_START=true \
./build/install/nudgey-backend/bin/nudgey-backend
# GET http://localhost:8080/v1/healthz
```

Production auth accepts Firebase ID tokens. With a service account, the
Admin SDK verifies and manages accounts. Without one, the server verifies
signatures/claims with Google’s public keys and uses the Identity Toolkit REST
API (with `FIREBASE_WEB_API_KEY`) for revocation checks and self-service
account deletion. Anonymous Firebase tokens are rejected with
`403 E-GUEST-LOCAL-ONLY`: Nudgey guest mode is local-only and never sends data
to the cloud. Dev auth tokens use `Authorization: Bearer dev:<uid>` only
when `AUTH_DEV_MODE=true`; that flag must remain false in production.

## Deployment

- Render service **Nudgey** (free, Oregon): <https://nudgey.onrender.com>
- Auto-deploys from `main` through the repository-root `Dockerfile`.
- Current readiness (verified 2026-11-17): `/v1/healthz` → 200; `/v1/readyz` → **200** with
  Supabase Postgres + Firebase auth configured. Supabase Storage is optional
  and only affects export artifact delivery.

## Implemented v1 surface

| Area | Routes |
|---|---|
| Ops | `GET /v1`, `/v1/healthz`, `/v1/readyz` |
| Account | `GET /v1/me`, `GET /v1/me/preferences`, `POST /v1/devices`, `PATCH /v1/devices/{clientId}`, `POST /v1/feedback` |
| Content | `GET /v1/bootstrap`, `/v1/content/activities`, `/missions`, `/quotes`, `/reminder-templates`, `/config` |
| Sync | `POST /v1/sync/push`, `GET /v1/sync/pull`, `GET /v1/sync/outbox-status` (dev) |
| Progression | `POST /v1/missions/{missionId}/claim`, `GET /v1/rewards/balance`, `GET /v1/progress` |
| Lifecycle | `POST /v1/me/export`, `GET /v1/me/export/{jobId}`, `GET /v1/me/export/{jobId}/download`, `DELETE /v1/me`, `GET /v1/me/deletion/{jobId}` |
| Notifications (G3) | `PATCH /v1/devices/{clientId}`, `GET /v1/notifications`, `POST /v1/notifications/{id}/read`, `POST /v1/notifications/test` |
| Internal jobs | `POST /internal/jobs/run` (token-guarded; not public OpenAPI) |

`DELETE /v1/me` returns `{jobId, statusToken}`. Because the Firebase account
(and its bearer token) is deleted during the request, poll
`GET /v1/me/deletion/{jobId}` with `X-Deletion-Token: <statusToken>` instead of
the user's bearer token. The bearer fallback on the status route only works
while the identity is still valid (for example a pending retry).

The current API status is `docs/api/CURRENT_API_STATUS.md`. Remote config is a
single JSON blob in `content_payloads` (`kind = 'config'`) served by
`GET /v1/content/config`; update it with a new content revision/migration (no
draft/publish CMS or admin API). Export artifacts use
Supabase Storage when `SUPABASE_URL` + `SUPABASE_STORAGE_KEY` are configured;
otherwise the artifact is stored in Postgres and served through the authenticated
download route (safe fallback for local/dev).

Current Supabase project: `vjhqjzcjzkbmzodujrje` (eu-central-1), session-mode
pooler `aws-1-eu-central-1.pooler.supabase.com:5432`. Runtime role
`nudgey_api` is used by the API; `nudgey_migrator` owns the schema and is the
only role with `CREATE`/migration privileges. Flyway is at version 14 (V1
baseline, V2 content, V3 notifications, V4 config flags, V5/V6 legacy admin
tables, V7 registry, V8-V11 app data, V12 drops the admin CMS tables, V13
aligns the config JSON blob, V14 adds the deletion status token hash). `nudgey_api` has DML-only grants on runtime user tables,
no `CREATE` on `public`, and no membership in `nudgey_migrator`; it has
read-only access to `content_payloads`, `content_revisions`, `announcements`,
`mission_definitions`, and `flyway_schema_history`. Migration owners no longer
auto-grant DML to `nudgey_api` on future tables (new runtime-writable tables
must be granted explicitly). `anon`/`authenticated` have no schema or table
grants; RLS remains disabled by design while the Data API is unused.
Production must run with `DB_MIGRATE_ON_START=false`. Apply pending migrations
with the `nudgey_migrator` credentials before deploying (Flyway against
`DATABASE_URL`), then start/move the runtime service with `nudgey_api`. The
hardening SQL and verification queries live in
`backend/ops/harden_runtime_role.sql`.
`POST /v1/notifications/test` is dev-only and returns 403 in production; FCM
delivery itself requires a Firebase service account and returns 503 when it is
not configured. Announcement list/read routes work without one.

## Environment

| Variable | Required | Purpose |
|---|---|---|
| `PORT` | no | Render bind port (default 8080) |
| `APP_ENV` | yes | `dev` / `prod` |
| `DATABASE_URL` | yes for data routes | JDBC or `postgresql://` URL; SSL is added for non-local hosts |
| `DATABASE_USER` / `DATABASE_PASSWORD` | yes | Runtime DB role (`nudgey_api`) |
| `DATABASE_MAX_POOL_SIZE` | no | Pool size, default 5 |
| `DB_MIGRATE_ON_START` | no | `true` only for local/dev migrations; production must be `false` (migrations run as `nudgey_migrator`) |
| `FIREBASE_PROJECT_ID` | yes for auth | `nudgey-littlebridge` |
| `FIREBASE_SERVICE_ACCOUNT_JSON` | preferred for auth | service-account JSON or a file path; enables Admin SDK account management |
| `FIREBASE_WEB_API_KEY` | fallback auth | public Firebase Web API key; enables public-key verification + REST revocation/deletion without a service account |
| `AUTH_DEV_MODE` | dev only | accepts `dev:` bearer tokens; never enable in prod |
| `SUPABASE_URL` | optional | Storage API base for export artifacts |
| `SUPABASE_STORAGE_KEY` | optional | server-side Storage service key |
| `EXPORT_BUCKET` | no | default `nudgey-exports` |
| `PUBLIC_BASE_URL` | no | default `https://nudgey.onrender.com` |
| `INTERNAL_JOBS_TOKEN` | required for `/internal/jobs/run` | random 32+ chars; never sent to the app |

## Tests

```bash
cd backend
./gradlew test jacocoTestReport jacocoTestCoverageVerification
```

Tests start an embedded PostgreSQL instance (Zonky) and run Flyway, the account
flow, sync push/pull, preferences CAS, claims, progress, content, config
contract, client policy, export, and account deletion. No Docker is required.
JaCoCo enforces the instruction-coverage floor in `build.gradle.kts`.

## Runbooks & specs

- Current API status and route inventory: `docs/api/CURRENT_API_STATUS.md`
- Historical architecture/contract records live in the external docs archive.
