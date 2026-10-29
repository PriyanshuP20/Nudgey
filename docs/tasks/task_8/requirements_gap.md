# Task 8 — Missing-Requirements Ledger

Date: 2026-10-29 · Status: **complete sweep, every gap either ruled or listed open**

Method: requirement-by-requirement audit across (1) the advisory guide's
launch checklist, (2) `planning.md` §1–§14, (3) `api_inventory.md` v3
(ST/M/E/CASE §2–§13), (4) the live codebase (`Focus.sq`…`Notifications.sq`,
`FocusModels`, `MissionModels`, `ActivityCatalog`, `NotificationHistory`,
`TokenProvider`, `AuthUser/AuthSession`, `UserDataManager`, Settings UI),
and (5) platform policy obligations (Google Play account deletion & data
safety). Anything **not written down anywhere before today** is an entry
here. Legend: **RULED** = decision made, binding now · **OPEN** = needs a
decision, lists *who/when*.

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
must NOT change uid; if a *new* identity is created instead (user picked a
different Google), the orphan policy applies (deferred candidate #1,
`planning.md §14` + contract §10) — old data stays orphaned, no merge in v1.

**R-03 — Session day attribution & timezone snapshots (RULED).**
Attribution day = **completion day in the device tz at completion time**.
Client sends its current IANA tz in the push envelope (`deviceTimezone`,
added to §13.4 contract today); server refreshes the registered device tz
(last-write-wins) and recomputes day/period keys from verified timestamps +
that tz. Traveling mid-day may shift a session's attributed day — accepted
v1 (streak math is server-recomputed, never client-pasted). Mirrors
ST-09/Mission `periodKey` rules.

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
server ships `xpBalance` only.

**R-06 — Outbox retention policy (RULED).**
Ops persist until `applied`/`duplicate` (never drop on `rejected` — surface
to diagnostics only). After ack, keep the outbox row 30 days for field
diagnosis, then prune. No size cap beyond ST-11's 100-op batch chunking; a
months-offline backlog is reproducible because local rows are the truth.

**R-07 — Sync trigger set (RULED).**
`SyncCoordinator` fires on: (1) app cold start, (2) foreground transition,
(3) session completion, (4) connectivity regained — via Android WorkManager
expedited background work; single coordinator instance (Koin singleton), no
UI-originated sync calls. CASE-12's anti-storm rules apply to all four.

**R-08 — Settings "Data & privacy" reconciliation with server era (RULED
with minor OPEN).**
Today's Settings exports/wipes **local** data only (`SqlDelightUserDataManager`,
confirmed in `SettingsScreen.kt`). Once `backend.enable`: Export must offer
(or chain) the server export (`POST /v1/me/export`), and Delete must
distinguish "delete local data" vs "delete account" — Play policy requires
a discoverable in-app account-deletion path ⇒ it must be reachable from
Settings (and login/account screens). OPEN (minor, product copy): exact
labels/confirmation dialogs — decide before Phase 7.

**R-09 — Notification feature prerequisites before G3 (RULED).**
Logged explicitly so nobody assumes they exist: no FCM integration in code;
the `FocusSchedule` daily-reminder background scheduler is unbuilt (only
in-session break reminders run, via `BreakReminderReceiver`+AlarmManager);
UPDATE feed category has UI but no producer. G3 (`api_inventory.md §13.7`)
requires FCM + scheduler + notification preferences UX to land first.

## B. Backend build & deploy requirements

**R-10 — Backend repo placement (OPEN — decide at Phase 1 start).**
Recommendation stands: separate `nudgey-backend` repository (deployment,
migrations, tests escape the app's Gradle surface). Deciding this first
unblocks Phase 1.

**R-11 — Supabase topology: region, pooler mode, dev/prod split (OPEN at
Phase 3, approach ruled).**
Approach: shared pooler **session mode** (Render is IPv4-only); **two free
Supabase projects** — dev (disposable) + prod. Verify region nearest Render
region and the 2-running-projects free-tier cap at build; put both
connection strings in the env inventory (R-13).

**R-12 — Render instance tier & hour budget (OPEN at Phase 1).**
Free tier = ~750 h/mo **shared across all Render services** — a backend +
any other service must fit. Decide sleep-tolerance posture at launch
(paid always-on is post-feedback insurance, `planning.md §14`).

**R-13 — Environment variable inventory (RULED — complete list).**

| Variable | Purpose | Notes |
|---|---|---|
| `APP_ENV` | dev/prod | drives which Supabase DB + flag verbosity |
| `DATABASE_URL` | JDBC via pooler (session mode) | SSL required |
| `DATABASE_USER` / `DATABASE_PASSWORD` | dedicated least-priv role (R-23) | prod + dev variants |
| `FIREBASE_PROJECT_ID` | token audience check | `littlebridge-nudgey` |
| `FIREBASE_SERVICE_ACCOUNT_JSON` | Admin SDK bootstrap | secret-file alternative allowed |
| `INTERNAL_JOBS_TOKEN` | bearer for `POST /internal/jobs/run` (external cron caller, §22.2) | random 32+ chars, rotateable |
| `SUPABASE_STORAGE_KEY` | service key for the private export bucket | **server-side only** carve-out (§22.1); export artifacts |
| `PORT` | Render bind | `0.0.0.0` |

Nothing DB/Firebase-related may appear in app BuildConfig (day-one rule
`planning.md §8`). Rotation: regenerate service account + DB password on
any suspected leak; document the rotation steps in the backend repo README.

**R-14 — CI pipeline for backend repo (RULED).**
Every PR: Kotlin tests, migration dry-run against disposable Postgres,
OpenAPI spec generation + diff check. Main: deploy hook to Render
(auto-deploy on main for dev; prod deploy manual by choice of owner).

**R-15 — Migration policy (RULED).**
Flyway, forward-only, numbered, reviewed before prod run. Dev DB is
disposable (re-seed allowed); prod migrations run only after a fresh
backup (R-28). No experimental migrations against prod (standing rule
`planning.md §8`).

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
claims ≤ 10/h; feedback ≤ 5/day; export/deletion ≤ 2/day; device (re) register ≤ 6/day. Exhaustion ⇒ `429` + `Retry-After` (outbox honors it
instead of its own backoff). Values tunable via `/v1/content/config`
without redeploy.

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

**R-21 — API base URL configuration (RULED base; pinning OPEN).**
`BuildConfig.API_BASE_URL` per buildType (dev → `nudgey-api-dev` service,
release → prod service or custom domain). No custom domain at launch.
Certificate pinning: optional post-v1 hardening — logged as deferred
candidate #7 in the contract's §10 list.

**R-22 — Content cache format (OPEN — decided at build, task-9 Phase 6).**
Pointer kept from contract §11(3): SQLDelight content tables vs JSON blob
cache. Inputs now confirmed: field-level queries needed for filter chips
(category/duration/energy enums in §13.3) ⇒ tables likely win. Not blocking.

## D. Security, privacy & compliance

**R-23 — Supabase hardening (RULED).**
Ktor is the **only** client of the database: dedicated least-privilege Postgres
role (per-table grants) replaces raw `postgres` superuser for the runtime;
Supabase's auto-generated Data API / anon-key surface is **not used by the
app at all** (no anon key ships, no `supabase-kt` client in the app) —
revoke anon/authenticated grants on all tables at setup. RLS policy authoring:
not required while only the API role talks to the DB; document this choice
in the backend README so a future "direct-to-Supabase" experiment is caught.

**R-24 — Firebase token revocation posture (RULED).**
Default verification: `checkRevoked = false` (performance; per-request cost).
Exceptions with `checkRevoked = true`: `DELETE /v1/me`, `POST /v1/me/export`,
and feedback submission. Documented because the default silently weakens a
policy Play reviewers ask about.

**R-25 — Privacy policy & Play data declarations (OPEN — content by owner;
requirement standing now).**
Before any Play submission: privacy policy URL (must disclose: email for
sign-in modes, focus/mission data stored server-side, feedback free text, crash +
analytics SDKs), Play Data Safety form matching the actual flows above, and
an in-app privacy-policy link (Settings "Data & privacy" section, R-08).
Deletion/export flows already exist as APIs — declarations must match.

**R-26 — Account lifecycle SLAs (RULED).**
Deletion job completes Postgres purge + Firebase account deletion ≤ 72 h
of request (durable, retried). Export downloadable ≤ 24 h after request
(signed URL valid 24 h — contract §13.2). Both surface in-app status (jobId
polling). Guests included.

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

**R-29 — Free-tier quota monitoring (OPEN-lite — choose channel at Phase 8).**
Monthly manual review: Supabase DB size/egress, Render hours, Firebase Auth
MAU count. Alerting automation is out of proportion for a single dev;
the review is a calendar task with explicit thresholds recorded here:
DB > 300 MB (of 500), Render hours > 600/mo, Auth MAUs > 10 k (of 50 k).

**R-30 — Server-side maintenance jobs (RULED — refined to two-tier cron).**
DB-level prunes run on Supabase **`pg_cron`** (free tier; fires even while
Render sleeps): `sync_operations` > 90 days (ST-05), expired export
artifacts (24 h), `change_feed`/tombstone retention. App-level sweeps
(stuck export/deletion job resume) run via an **external scheduled caller**
(GitHub Actions cron) POSTing `POST /internal/jobs/run` guarded by
`INTERNAL_JOBS_TOKEN`. In-process timers are best-effort only — the free
instance sleeps. Full schedule table: `architecture.md` §22.2.

**R-31 — Structured logging & requestId correlation (RULED).**
JSON-structured logs; every request line carries `requestId` (ST-12) so a
client-reported problem+json pinpoints the server trace. Redaction list is
standing: tokens, emails, feedback bodies, IPs beyond coarse prefix. No
alert pipeline v1 — logs are read from the Render dashboard when needed.

## F. Testing requirements

**R-32 — Contract tests per endpoint (RULED).**
Generated from the OpenAPI spec (Phase 1): each M-x endpoint gets request/
response round-trip tests against the §13 schemas, plus E-code mapping
tests (§5) including the less-traveled `410 E-SYNC-CURSOR-GONE`,
`410 E-ACCOUNT-GONE`, `422 E-UNSUPPORTED-SCHEMA`.

**R-33 — Offline chaos matrix for sync (RULED).**
Client-integration tests: kill mid-batch ⇒ resume without loss (outbox
persists pre-send); duplicate replay ⇒ `duplicate`, no double XP; apply
failure during pull ⇒ cursor does not advance; months-offline replay with
clock drift (CASE-08); server asleep during foreground session (CASE-01) ⇒
UI unaffected. Maps 1:1 onto `planning.md §13` Offline-sync checks.

**R-34 — Load sanity on free tier (OPEN-lite — shape at Phase 8).**
Expectation, not a hard gate: a scripted device-sim (≤ 200 sync batches/min
aggregate, claims rampage bounded by R-18) demonstrates the shared pooler
doesn't saturate; document actual conn pool size used and drop the run if
Supabase free-tier limits make it meaningless — record findings in the
backend README instead of enforcing a false CI gate.

---

## Cross-reference to standing docs

- Contract deltas discovered by this sweep and already applied to
  `api_inventory.md`: push envelope `deviceTimezone` (R-03), ST-10 numeric
  budgets (R-18), deferred-candidates += cert pinning (R-21 #7).
- Unchanged open questions in `planning.md §14` remain authoritative where
  they overlap (backend repo location, Supabase region mode, auth or
  region configs — R-10/R-11/R-12 are their ledger view).
- Every RULED item is binding for the implementation task cut from these
  docs (task 9); OPEN items name their phase-gate deadline.
