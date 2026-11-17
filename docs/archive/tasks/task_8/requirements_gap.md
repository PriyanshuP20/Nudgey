# Task 8 — Missing-Requirements Ledger

Date: 2026-10-29 · Status: **complete sweep; all engineering gaps ruled (owner-supplied policy copy tracked in R-25)**

Method: requirement-by-requirement audit across (1) the advisory guide's
launch checklist, (2) `planning.md` §1–§15, (3) `api_inventory.md` v4
(ST/M/E/CASE §2–§13), (4) the live codebase (`Focus.sq`…`Notifications.sq`,
`FocusModels`, `MissionModels`, `ActivityCatalog`, `NotificationHistory`,
`TokenProvider`, `AuthUser/AuthSession`, `UserDataManager`, Settings UI),
and (5) platform policy obligations (Google Play account deletion & data
safety). Anything **not written down anywhere before today** is an entry
here. Legend: **RULED** = decision made, binding now · **OPEN** = owner-
supplied copy or a deliberately deferred capability (never a spec ambiguity).

Ownership note: single-developer project; "who" is the product owner
(sometimes with implementation agent input). Items open at a phase gate
must be closed before that phase exits (per `planning.md §12`).

---

## A. Product & data requirements

**R-01 — Sign-in is optional; guests get full parity (RULED).**
Anonymous accounts (task 7 silent guest) sync like anyone else: server
identity is the verified Firebase `uid`, anonymous included; no server
surface requires an upgraded account. Product intent: the app must never
block core features behind sign-in. Regression test: all M-1…M-3 endpoints
accept anonymous bearer tokens identically.

**R-02 — Guest→account upgrade data continuity (RULED).**
`linkWithCredential` keeps the same Firebase uid ⇒ the `app_users` row and
all server data survive the link untouched. Add a Phase-2 test: link flow
must NOT change uid; the server also reconciles `is_guest` from the verified
token provider on each request, so the guest flag clears after linking. If a
*new* identity is created instead (user picked a different Google), the
orphan policy applies (deferred candidate #1, contract §10) — old data stays
orphaned, no merge in v1.

**R-03 — Session day attribution & timezone snapshots (RULED).**
Attribution day = **completion day in the IANA timezone supplied on that
operation**. Every focus/activity/claim operation carries its own `timezone`;
there is no batch-wide timezone. The server recomputes `completedEpochDay` and
period keys from `...AtEpochMillis` + that timezone, and may refresh the
device's timezone hint (last-write-wins) for diagnostics. Traveling mid-day
may shift a session's day — accepted v1 (streak math is server-recomputed,
never client-pasted). Client instants are CASE-08 sanity-checked; server
commit timestamps/sequence remain the ordering/audit authority. Weekly keys
are ISO-8601 weeks, Monday start.

**R-04 — Midnight-spanning / multi-day sessions (RULED).**
A session that starts 23:40 and completes 00:10 belongs entirely to the
completion day. Client's `completedEpochDay` already implements this
(`Focus.sq`); server replicates it — session count/day math uses one
attribution day per session, agreed to be completion day.

**R-05 — XP display rule during sync (RULED).**
Client shows: local optimistic XP (existing `totalXp` math, `nextLevelXp =
100` progression) that **converges to server truth after each pull**
(preferences: server balance is authoritative; optimistic deltas only from
unsynced local claims). Contract §12 reminder: level math stays client-side,
server ships `xpBalance` only. Trust model: v1 validates shape/bounds/dedupe/
eligibility but does not attest that a session actually occurred; XP is
motivational, and App Check/Play Integrity is deferred until XP becomes an
economy.

**R-06 — Outbox retention policy (RULED).**
Ops persist until `applied`/`duplicate`. A `rejected` + `retryable=false` op is
moved immediately to a local dead-letter/diagnostics table (terminal server
rejection); a `rejected` + `retryable=true` op stays queued and retries with
the same `operationId` after the cause is corrected (e.g. preference re-fetch
or next pull). Nothing retries forever or blocks the queue. After ack, keep
normal outbox rows 30 days for field diagnosis, then prune. No size cap beyond
ST-11's 100-op batch chunking; a months-offline backlog is reproducible
because local rows are the truth.

**R-07 — Sync trigger set (RULED).**
`SyncCoordinator` fires on: (1) app cold start, (2) foreground transition,
(3) session completion, (4) connectivity regained — via Android WorkManager
expedited background work; single coordinator instance (Koin singleton), no
UI-originated sync calls. CASE-12's anti-storm rules apply to all four.

**R-08 — Settings "Data & privacy" reconciliation with server era (RULED;
owner copy pending).**
Today's Settings exports/wipes **local** data only (`SqlDelightUserDataManager`,
confirmed in `SettingsScreen.kt`). Once `backend.enable`: export offers a
**composed archive** — server-owned JSON (profile, preferences, devices
without FCM tokens, completed sessions, progress, claims, ledger, feedback)
plus device-only JSON
(active sessions, break state, favorites, notifications, local preference
snapshot; theme once `ThemeStore` export wiring lands); delete offers
local-only vs account deletion, with `GET /v1/me/deletion/{jobId}` status
polling. Play policy requires a discoverable in-app account-deletion path from
Settings and login/account screens. Owner action (minor, product copy): exact
labels/confirmation dialogs — decide before Phase 7; the engineering flow is
fixed.

**R-09 — Notification feature prerequisites before G3 (RULED; server routes
now implemented).**
The server-side message center is implemented (`GET /v1/notifications`,
`POST /v1/notifications/{id}/read`, `PATCH /v1/devices/{clientId}`,
`POST /v1/notifications/test`). The client still has no FCM integration and
the `FocusSchedule` daily-reminder background scheduler is unbuilt (only
in-session break reminders run, via `BreakReminderReceiver`+AlarmManager);
the UPDATE feed category still has no producer. FCM test delivery returns
`503` until a Firebase service account is configured. G3 client work still
requires FCM + scheduler + notification preferences UX.

## B. Backend build & deploy requirements

**R-10 — Backend repo placement (RULED, OVERRIDDEN → colocated 2026-10-31).**
The original ruling was a separate `nudgey-backend` repository. Overridden
the same day: the backend lives **colocated as `backend/` in this repo**,
because the already-created Render web service (R-12) is bound to
`PriyanshuP20/Nudgey` and Render MCP cannot re-point a service's repo.
The R-10 *intent* still holds intact: `backend/` is a standalone Gradle
project (own `settings.gradle.kts`/wrapper), never included in the app's
root Gradle build, and deployment builds exclusively through the
repository-root `Dockerfile` with `.dockerignore` whitelisting only the
`backend/` subtree. Auto-deploy on `main` pushes that touch `backend/**`
builds and deploys the real API.

**R-11 — Supabase topology: region, pooler mode, dev/prod split (RULED;
bring-up recorded).**
Current bring-up project: `vjhqjzcjzkbmzodujrje`, region **eu-central-1**,
session-mode pooler `aws-1-eu-central-1.pooler.supabase.com:5432` (Render is
IPv4-only). Roles are `nudgey_api` (login, DML-only, runtime) and
`nudgey_migrator` (login, schema owner/DDL, CI); `anon`/`authenticated` have
no schema/table grants. Flyway applied baseline 0 + V1/V2/V3 (version 3).
A second disposable dev project and a separate prod project remain a
pre-launch split; one project is used for bring-up. Recorded 2026-10-31:
Supabase MCP is connected and authenticated (config in
`~/.config/opencode/opencode.json` and `.jsonc`), the pooler host was verified
from the local machine, and the schema is at Flyway version 2. Render is in
Oregon while Supabase is eu-central-1; cross-region latency is accepted for
bring-up and can be revisited before launch.

**R-12 — Render instance tier & hour budget (RULED).**
Launch on the free tier (~750 h/mo shared across Render services), accept
sleep as normal traffic, and keep no keep-alive pinger (`architecture.md`
§12 / R-30). Paid always-on is post-feedback insurance only; it must not be
required for v1 correctness. Recorded 2026-10-31 (Render MCP): workspace `My Workspace`
(`tea-d1epaqffte5s73feunhg`); a **Nudgey** web service already exists —
`srv-dbip0fks728c73ftsa60`, https://nudgey.onrender.com — docker runtime,
starter build plan, **plan free, region oregon**, 1 instance, autoDeploy on
commit to `main` of `PriyanshuP20/Nudgey`, Dockerfile path `./Dockerfile`
(created 2026-10-31). Workspace also holds a legacy unrelated service
(`zenzoneBe`); no Render Postgres or Key Value instances (by design —
Supabase is the store, R-11). **Pipeline verified live 2026-10-31:**
repository-root `Dockerfile` (multi-stage temurin:21) + `.dockerignore`
whitelist; commit `4f38764` → deploy `dep-dbipj2rm8hqs73f2s2f0` built and
live in under 2 min; `GET https://nudgey.onrender.com/v1/healthz`
returns 200 JSON (`nudgey-backend`, appEnv `dev`); `/v1/readyz` is 503 by
design until task 9 wires the Supabase pool + Flyway validate (§12).
`APP_ENV=dev` and `FIREBASE_PROJECT_ID=nudgey-littlebridge` are set on the
service (2026-10-31); database and Firebase service-account secrets remain
task 9 wiring.

**R-13 — Environment variable inventory (RULED — complete list).**

| Variable | Purpose | Notes |
|---|---|---|
| `APP_ENV` | dev/prod | drives which Supabase DB + flag verbosity |
| `DATABASE_URL` | JDBC or `postgresql://` via pooler (session mode) | SSL added for non-local hosts |
| `DATABASE_USER` / `DATABASE_PASSWORD` | dedicated least-priv runtime role (`nudgey_api`) | prod + dev variants |
| `DATABASE_MAX_POOL_SIZE` | runtime pool size | default 5; keep under pooler limits |
| `DB_MIGRATE_ON_START` | bootstrap migration switch | `true` only for the first dev/bring-up boot, then validate-only |
| `MIGRATION_DATABASE_URL` / `MIGRATION_DATABASE_USER` / `MIGRATION_DATABASE_PASSWORD` | Flyway-only DDL role (`nudgey_migrator`) | CI/pre-deploy secret, never runtime |
| `FIREBASE_PROJECT_ID` | token audience check | `nudgey-littlebridge` |
| `FIREBASE_SERVICE_ACCOUNT_JSON` | Admin SDK bootstrap (preferred) | JSON value or file path; server-side only |
| `FIREBASE_WEB_API_KEY` | public-key verification + REST revocation/deletion fallback | public client key; no service-account secret required |
| `AUTH_DEV_MODE` | dev-only `dev:` bearer tokens | **must be false in prod** |
| `INTERNAL_JOBS_TOKEN` | bearer for `POST /internal/jobs/run` (external cron caller, §22.2) | random 32+ chars, rotateable |
| `SUPABASE_URL` | Storage API base (server-side) | only needed for export artifacts |
| `SUPABASE_STORAGE_KEY` | service key for the private export bucket | **server-side only** allowed Storage carve-out; export artifacts |
| `EXPORT_BUCKET` | private export bucket name | default `nudgey-exports` |
| `PUBLIC_BASE_URL` | public API origin for fallback download URLs | default `https://nudgey.onrender.com` |
| `PORT` | Render bind | `0.0.0.0` |

Nothing DB/Firebase-related may appear in app BuildConfig (day-one rule
`planning.md §8`). Rotation: regenerate service account + DB password on
any suspected leak; document the rotation steps in the backend repo README.

**R-14 — CI pipeline for backend repo (RULED).**
Every PR: Kotlin tests, migration dry-run against disposable Postgres,
OpenAPI spec generation + diff check. Main: build image, run a protected
pre-deploy migration job with `nudgey_migrator` after a fresh backup, then
deploy to Render (auto-deploy for dev; prod deploy manual by owner choice).

**R-15 — Migration policy (RULED).**
Flyway, forward-only, numbered, reviewed before prod run. The `nudgey_migrator`
role runs migrations in a protected CI/pre-deploy job after a fresh backup;
the runtime `nudgey_api` role has no DDL and boots with `flyway validate` only.
Dev DB is disposable (re-seed allowed); no experimental migrations against
prod (standing rule `planning.md §8`).

**R-16 — Mission-definition parity guard (RULED).**
`/v1/content/missions` seed values must mirror the `MissionId` enum at
cutover (contract §13.4). Backend repo carries an automated parity test
(fixtures generated from the enum values documented in the contract) so a
server-side definition drift fails CI, not the app.

## C. Client integration requirements

**R-17 — Pre-flight token freshness on sync (RULED).**
`SyncCoordinator` obtains the bearer via `TokenProvider`; **if the stored
token is expired/near-expiry it calls `refreshAccessToken()` before the
push** (the seam supports demand refresh — verified in `core/common`).
ST-04's single-flight refresh on `401` remains the fallback, not the plan;
a months-offline device must not burn its first batch on a predictable 401.
`onAuthenticationLost()` maps to the auth-loss flow task 7 owns.

**R-18 — Rate-limit budgets (RULED — numeric defaults, tunable via config).**
Recorded in contract ST-10: sync push ≤ 6 batches/min/uid; pull ≤ 30/min;
progress ≤ 30/min; general reads ≤ 120/min; claims ≤ 10/h; feedback ≤ 5/day;
export/deletion ≤ 2/day; device (re)register ≤ 6/day. Exhaustion ⇒ `429` +
`Retry-After` (outbox honors it instead of its own backoff). Values tunable
via `/v1/content/config` without redeploy.

**R-19 — Error decode & localization (RULED).**
`core/network` gains a `problem+json` decoder mapping E-codes → `AppError`
per contract §5. **The client never renders server `detail` strings** —
all user-visible copy is client-localized per E-code; server detail is
diagnostics-only. This also pins the "no DB/vendor errors leak" rule
server-side (ST-03).

**R-20 — Sync telemetry posture (RULED).**
Sync failures are never user-visible UI errors (CASE contract §4); they
breadcrumb into diagnostics (Crashlytics breadcrumbs + the `sync_operations`
audit trail) with redaction per ST-12. One analytics event family max for
sync outcome (`applied_ops_count`, `failure_e_code`) — no PII.

**R-21 — API base URL configuration (RULED; pinning deferred).**
`BuildConfig.API_BASE_URL` per buildType. Current single Render service:
debug → `https://nudgey.onrender.com`; release uses the same URL until the
prod service/custom domain exists (R-12). The build fails if
`nudgey.apiBaseUrl`/`nudgey.apiBaseUrlRelease` is missing;
`jsonplaceholder.typicode.com` is forbidden as a default. No custom domain at
launch. Certificate pinning: optional post-v1 hardening — logged as deferred
candidate #7 in the contract's §10 list.

**R-22 — Content cache format (RULED).**
Use SQLDelight content tables (not an opaque JSON blob): filter chips need
field-level queries on category/duration/energy (§13.3), and migrations need
typed columns. Store the full payload JSON alongside indexed fields if
needed for forward compatibility.

## D. Security, privacy & compliance

**R-23 — Supabase hardening (RULED).**
Ktor is the **only** client of the database: dedicated least-privilege runtime
role (`nudgey_api`, DML only) plus a migration role (`nudgey_migrator`, DDL,
CI-only). Supabase's auto-generated Data API / anon-key surface is **not used
by the app at all** (no anon key ships, no `supabase-kt` client in the app) —
revoke anon/authenticated grants on all tables and configure default
privileges. The private `nudgey-exports` Storage bucket is the single
server-side platform carve-out; no client access. RLS policy authoring is not
required while only the API role talks to the DB; document this choice in the
backend README so a future "direct-to-Supabase" experiment is caught. The
Supabase security advisor still flags RLS as disabled; that is expected under
this server-only grant model. If the Data API is ever enabled, add RLS policies
before granting `anon`/`authenticated` access.

**R-24 — Firebase token revocation posture (RULED).**
Default verification: `checkRevoked = false` (performance; per-request cost).
Exceptions with `checkRevoked = true`: `DELETE /v1/me`, `POST /v1/me/export`,
and feedback submission. Documented because the default silently weakens a
policy Play reviewers ask about.

**R-25 — Privacy policy & Play data declarations (RULED requirement;
owner-supplied copy).**
Before any Play submission: privacy policy URL (must disclose: email for
sign-in modes, focus/mission data stored server-side, feedback free text,
crash + analytics SDKs), Play Data Safety form matching the actual flows
above, and an in-app privacy-policy link (Settings "Data & privacy" section,
R-08). The engineering requirement is closed; only the legal/policy copy and
console declarations remain owner actions, and they must match the shipped
flows.

**R-26 — Account lifecycle SLAs (RULED).**
Deletion job completes Postgres purge + Firebase account deletion ≤ 72 h
of request (durable, retried). Export downloadable ≤ 24 h after request
(signed URL valid 24 h — contract §13.2). Both surface in-app status via
`GET /v1/me/export/{jobId}` and `GET /v1/me/deletion/{jobId}`. Any non-`done`
deletion state returns `403 E-ACCOUNT-DELETION-PENDING`; `done` returns
`410 E-ACCOUNT-GONE` — the deletion-status route is exempt so clients can poll
terminal state, and a terminal `failed` keeps the write block until resolved.
Account deletion also cancels pending exports and deletes their artifacts.
Guests included. Job rows survive the user purge and remain owned by the
verified `firebase_uid` after it.

**R-27 — Server content localization pipeline (RULED).**
Each content revision declares `locales[]` (ST-13). Authoring rule: a
revision must not ship with a missing key for any declared locale —
validation runs at revision publish time (SQL/script check for v1, admin
console later). `en` is the mandatory fallback and must exist for every
item; the deviceLocale → `en` fallback chain suffices.

## E. Ops & observability

**R-28 — Backup & restore procedure (RULED).**
Supabase free has **no automatic backups** — process: manual `pg_dump` via
pooler (1) monthly, (2) before every prod migration or destructive change,
(3) restore drill quarterly on the dev project. Runbook lives in the
backend repo README; first drill is a Phase 8 exit criterion (matches
`planning.md §13` "DB export+restore tested"). Optional automation on top:
a weekly scheduled GitHub Action `pg_dump` into 90-day artifacts
(`architecture.md` §22.2) — manual remains the baseline when automation is
stale or failing.

**R-29 — Free-tier quota monitoring (RULED).**
Monthly manual review is the channel (no alerting automation for a single
dev): Supabase DB size/egress, Render hours, Firebase Auth MAU count. The
review is a calendar task with explicit thresholds: DB > 300 MB (of 500),
Render hours > 600/mo, Auth MAUs > 10 k (of 50 k).
Capacity plan: retain raw sessions 24 months, roll older data into daily
aggregates/archive, and move to Supabase Pro before sustained 10k-user growth.

**R-30 — Server-side maintenance jobs (RULED — refined to two-tier cron).**
DB-level prunes run on Supabase **`pg_cron`** (free tier; fires even while
Render sleeps): `sync_operations` > 180 days (ST-05), completed
`idempotency_keys` > 90 days plus stale `in_progress` > 10 min, expired export
artifacts via Storage API/lifecycle (24 h), `change_feed`/tombstone retention
(180 d), terminal job rows after 1 year (failed deletion jobs retained), and
raw-session rollup/retention once the DB approaches the 300 MB trigger. App-level sweeps (stuck export/deletion job resume) run via an
**external scheduled caller** (GitHub Actions cron) POSTing
`POST /internal/jobs/run` guarded by `INTERNAL_JOBS_TOKEN`. In-process timers
are best-effort only — the free instance sleeps. Full schedule table:
`architecture.md` §22.2.

**R-31 — Structured logging & requestId correlation (RULED).**
JSON-structured logs; every request line carries `requestId` (ST-12) so a
client-reported problem+json pinpoints the server trace. Redaction list is
standing: tokens, emails, feedback bodies, IPs beyond coarse prefix. No
alert pipeline v1 — logs are read from the Render dashboard when needed.

## F. Testing requirements

**R-32 — Contract tests per endpoint (RULED).**
Generated from the OpenAPI spec (Phase 1): each M-x endpoint gets request/
response round-trip tests against the §13 schemas, plus E-code mapping
tests (§5) including `410 E-SYNC-CURSOR-GONE`, `410 E-ACCOUNT-GONE`,
`403 E-ACCOUNT-DELETION-PENDING`, `412 E-PREFERENCE-VERSION`, and
`422 E-UNSUPPORTED-SCHEMA`.

**R-33 — Offline chaos matrix for sync (RULED).**
Client-integration tests: kill mid-batch ⇒ resume without loss (outbox
persists pre-send); duplicate replay ⇒ `duplicate`, no double XP; apply
failure during pull ⇒ cursor does not advance; months-offline replay with
clock drift (CASE-08); server asleep during foreground session (CASE-01) ⇒
UI unaffected; per-op timezone attribution across travel; second device
rebuilds session history from feed entries; preferences CAS conflict →
re-fetch and retry. Maps 1:1 onto `planning.md §13` Offline-sync checks.

**R-34 — Load sanity on free tier (RULED).**
Expectation, not a hard CI gate: a scripted device-sim (≤ 200 sync
batches/min aggregate, claim volume bounded by R-18) demonstrates the shared
pooler does not saturate. Record the actual pool size and findings in the
backend README; if Supabase free-tier limits make the run meaningless, stop
the run and record that, rather than enforcing a false gate.

---

## Cross-reference to standing docs

- Contract deltas discovered by this sweep and already applied to
  `api_inventory.md`: epoch-millisecond instants (`...EpochMillis`), per-op
  `timezone` (R-03), ST-10 numeric budgets (R-18), deferred-candidates +=
  cert pinning (R-21 #7), single preferences write path, deletion/export
  status endpoints, commit-order feed, and composed export.
- Decisions closed in `planning.md §14` are authoritative where they overlap
  (backend repo location, Supabase region/pooler, Render tier — R-10/R-11/R-12
  are their ledger view).
- Every RULED item is binding for the implementation task cut from these docs
  (task 9); deferred capabilities name their trigger and are not v1
  dependencies.
