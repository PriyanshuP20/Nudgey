# Task 8 — Backend Integration Plan (working document)

Status: **Decision recorded — implementation planning complete (reviewed 2026-10-31).** Backend
technology chosen and architecture documented on 2026-10-29 from an advisory
implementation guide, reviewed and corrected on 2026-10-31. Sections below
reflect the adopted design; review decisions are summarized in §15.

## 0. Verified inputs (do not re-research blindly)

- App data is device-local SQLDelight: focus sessions (active + completed,
  monotonic remeasure rules), missions (weekly/daily claim-once XP, currently
  **code-defined** `MissionId`), activities, notification history (local
  scheduling, **no FCM in code yet**), user data export manager.
- Network: Ktor `HttpClientFactory` expect/actual, `NetworkModule`; template
  `PostApi`/`PostRepositoryImpl` leftovers will be deleted on implementation.
- Auth: task 7 (Firebase email + Google + anonymous, tokens via
  `core/common/TokenProvider`), project `littlebridge-nudgey`, Spark plan
  (**billing disabled**), Firebase Analytics + Crashlytics already wired.
- Rollout gate: `core/featureflags` for flag-gated rollout.

## 1. Functional scope

**Server-driven content** (read-mostly, cached): activity catalog, mission
definitions (moving the code-defined `MissionId` + copy server-side), focus
quote pool, reminder templates, public remote config / flags / thresholds,
content revisions (versioned payloads with bundled fallbacks).

**User data synced** (server persists): completed focus + break and activity
sessions, mission claims, XP ledger + server-computed balance, authoritative
progress aggregates (daily/weekly, recomputed server-side from validated
events), user preferences, profile, device registrations.

**Stays local-only / SDK-direct:** live session recording and local
notification scheduling (must run with zero network); analytics/crash via
Firebase SDKs; offline claim queue (claims are *queued* offline, confirmed by
server).

## 2. Options matrix

| | Data fit | Cost | KMP | Security surface | Migration-out | Verdict |
|---|---|---|---|---|---|---|
| A. Firebase-native (Firestore+Functions) | Good, but docs-oriented | **Functions ⇒ mandatory Blaze** even at zero usage; billing-disabled project would have to open billing to proceed | SDK-first on Android/iOS | Rules + Functions | Export pain (proprietary) | Rejected: "no billing" is a hard product constraint today |
| B. Pure Supabase client (RLS, no custom API) | Postgres → SQL ally of SQLDelight models | Free tier fits v1 | supabase-kt exists | RLS alone can't run multi-table transactional claim rules + ledger safely without RPC sprawl | Excellent (plain SQL dump) | Rejected as *full* architecture; retained as **database layer** |
| C. Ktor API (Render) + Supabase PostgreSQL (source of truth) + Firebase Auth | Fits domain exactly | All layers free-tier-viable (Render spins down; Supabase 500 MB) | Kotlin native to repo; `TokenProvider` seam already built | App never touches DB; Ktor is only privileged actor | Low (SQL + Ktor both portable) | **Adopted** |
| D. Device-local only | Zero sync | Zero | — | Minimal | — | Rejected: server-driven content is already a product requirement |

## 3. Decision

**Ktor REST API on Render · Supabase PostgreSQL as source of truth · Firebase
Auth as identity provider · app stays offline-first.**

- **Boundary statement:** Firebase establishes *who* the user is; Ktor decides
  *what that user is allowed to do*; PostgreSQL stores *authoritative data*.
  The mobile app must never be trusted to award XP or confirm a mission claim.
- Responsibilities: app = UI + local cache + offline focus tracking + outbox +
  retry; Firebase Auth = sign-in/identity/token refresh; Ktor = API, token
  verification, authorization, validation, sync orchestration; Supabase PG =
  users/sessions/missions/claims/XP ledger/content revisions; Render =
  hosting; Firebase Analytics/Crashlytics remains client-direct.
- **Why:** avoids the Blaze requirement entirely (Functions-free design),
  keeps a single managed Postgres, reuses the KMP Ktor stack and the task-7
  `TokenProvider` bearers, and preserves offline-first as the product's
  bedrock rather than a server lease. Component/module/physical
  architecture (module tree, data model, hosting posture): `architecture.md`
  in this folder.
- Re-review triggers: Supabase free-tier pause/data risk after real users;
  Render cold-start UX; DB > 500 MB; if push delivery or social features
  materialize.

## 4. Data model + mapping

PostgreSQL schema (versioned Flyway migrations; UUID PKs, `TIMESTAMPTZ`,
integer **seconds** for durations, epoch-millisecond instants at the API
boundary, FKs + unique constraints):

| Table | Purpose |
|---|---|
| `app_users` | internal UUID, unique `firebase_uid`, display name, guest/deletion state |
| `user_preferences` | 13 focus/break fields + `rowVersion`; outbox-only CAS writes |
| `user_devices` | canonical `clientId`, platform, locale, last-seen |
| `focus_sessions` | start/end, duration, completion status |
| `activity_sessions` | completed mindful-activity records |
| `daily_progress` | per-user daily aggregates; recomputed transactionally from validated events |
| `mission_definitions` | rules, reward amount, active dates, `revision` (stable ID) |
| `mission_claims` | unique constraint per (user, mission, period) |
| `xp_ledger` + `xp_balance` | append-only credits/adjustments + row-locked balance projection |
| `content_revisions` + payloads | revision numbers/payloads for activities, missions, quotes, templates, config |
| `sync_operations` | operationId idempotency + processed results |
| `idempotency_keys` | non-sync `Idempotency-Key` replay store (claim/feedback/export/delete) |
| `user_feed_state` + `change_feed` | per-user commit-order cursor + deltas (sessions included) |
| `feedback`, `export_jobs`, `account_deletion_jobs` | feedback, export, and durable dual-system deletion |

Design rules: Firebase UID is a unique *external* identity, never a
client-controlled authorization parameter. Every user-owned record is scoped
to the verified UID. **Reward amounts are server-owned data** (definition
table/backend config), never accepted from a request body. Client mapping:
SQLDelight stores remain device truth; sync maps via `sessionId`-keyed
dedupe; missions converge on server ledger state after sync.

## 5. Sync strategy

Client flow (per completed session): save to SQLDelight immediately → write
outbox operation (client UUID + payload) → `SyncCoordinator` drains with
bounded batches when online → Ktor validates, dedupes, commits → pull deltas
by server cursor → persist cursor **only after applying all returned changes**.

Operation shape (typed stream, schemaVersion'd):
`{"operationId","type","schemaVersion","occurredAtEpochMillis","payload"}` with
types `FOCUS_SESSION_COMPLETED`, `ACTIVITY_SESSION_COMPLETED`, `MISSION_CLAIM`,
`PREFERENCES_UPDATED`, `PROFILE_UPDATED`, `TOMBSTONE`. All API instants are
epoch milliseconds; clients convert to local display. Session ops carry their
own IANA `timezone` so offline/traveled sessions attribute correctly.

Idempotency: unique (user, `operationId`); a terminal op result is persisted
**in the same transaction** as the domain change; replay of a committed op
returns its previous result. A `rejected` result carries `retryable`:
retryable rejections (preference CAS, missing claim evidence) commit nothing
and keep the same `operationId` usable; terminal rejections (validation,
schema, unknown catalog id) go straight to the client dead-letter. Retries use
exponential backoff + jitter. The pull cursor is a **per-user commit-order
sequence** from `user_feed_state` (never a global sequence or client clock).
Feed and tombstone retention are 180 days; older session history is available
via the export archive, not incremental pull.

| Data | Conflict policy |
|---|---|
| Focus/activity sessions | immutable; dedupe by session/operation ID; **pulled as feed entries for multi-device** |
| Preferences | outbox-only CAS on `rowVersion`; mismatch returns `E-PREFERENCE-VERSION` and re-fetch |
| Profile display name | last-write-wins by server receipt; pull result is authoritative |
| Mission claims | server-authoritative; `MISSION_CLAIM` op or synchronous endpoint |
| XP balance | derived from ledger with a row-locked projection |
| Content catalogs | server revision, bundled fallback |
| Progress aggregates | recomputed from validated events |
| Deletions | session tombstones only; notification history never syncs |

## 6. Identity mapping

`app_users` maps 1:1 to `firebase_uid` (unique). Ktor derives the identity
**only** from the verified bearer token; `userId` in any request body is
ignored for authorization. First authenticated access upserts the profile.
Works with task 7 guest (`isAnonymous`) accounts — same uid partitioning;
deletion workflow must handle Firebase accounts (incl. anonymous) + Postgres
data jointly (§11). Prerequisite note: iOS backend use requires the iOS
Firebase adapter (task 7 scoped Android first).

## 7. Transport + core/network changes

**API contract: `api_inventory.md` v4** — the complete modular contract:
14 cross-cutting standards (ST-01…ST-14: versioning/deprecation, RFC 9457
`problem+json` errors, idempotency keys, resource versioning, cursor pagination,
rate limits, tz-aware period keys), five resource modules (M-1 account ·
M-2 content · M-3 sync & progression · M-4 notifications · M-5 ops), the
sync-stream operation model (§4), the error-code registry (§5, mapped to
`AppError`), and a 15-case edge-case ledger (§6: cold start, 401-mid-batch,
duplicate replay, partial batch outcomes, claim races, stale cursors, remote
account deletion, clock drift, schema mismatch, deletion mid-sync,
localization gaps, offline windows, sideloads, update-gate offline).
Conventions unchanged: `/v1` prefix, `Authorization: Bearer <Firebase ID
token>`, camelCase JSON, epoch-millisecond instants, no DB/vendor errors
leaked. Client mechanics: auth interceptor via `TokenProvider`, outbox +
`SyncCoordinator` in `core/data` (UI observes repositories/local DB flows,
never sync endpoints directly); OpenAPI 3.1 spec generated from backend routes
at Phase 1 becomes the machine source of truth and drives KMP client
generation.

## 8. Security — day one rules

- Never trust `userId` from the body; scope every user-owned record by the
  verified Firebase UID.
- Supabase credentials never leave the server side: Ktor is the **only** path
  to privileged operations; the private export Storage bucket is the one
  server-side Supabase platform carve-out. Nothing in app BuildConfig, KMP
  resources, or client config.
- Separate roles: `nudgey_api` (DML only, runtime) and `nudgey_migrator`
  (DDL, CI/pre-deploy only). Prod migrations are backup-gated.
- DB constraints as a second line of defense (races, duplicates) on top of
  Kotlin validation.
- Transactions for multi-step changes (claims, XP, sync-op records commit
  atomically); `xp_balance` is row-locked.
- Payload size and duration sanity checks; rate limits on claims, feedback,
  sync batches.
- Separate dev/prod configuration; no experimental migrations against prod.
- Never trust a decoded JWT payload without verification — use the Firebase
  Admin SDK (Java) `verifyIdToken` (signature, issuer, audience, expiry) in
  the Ktor auth pipeline. Service account JSON supplied as a secure server
  secret only.
- Deletion/export covers Postgres data **and** the Firebase account, with
  retries when one side fails transiently; job rows survive the user purge.
- **Trust model:** v1 validates shape/bounds/dedupe/eligibility but does not
  attest that a client session truly happened. XP is motivational; App Check/
  Play Integrity is deferred until XP becomes an economy.

## 9. Cost (verify numbers from official pages at build time)

| Layer | Free tier | Trigger to pay |
|---|---|---|
| Render (Ktor) | Free instance: ~15 min idle spin-down, ~≤1 min wake, no persistent disk, ~750 h/mo | Always-on instance / scaling / paid plan |
| Supabase (Postgres) | ~500 MB database, small pooler; **no automatic downloadable backups**; free projects pause after inactivity | >500 MB, backups, bigger compute (**Pro $25/mo**) |
| Firebase Auth (Spark) | All sign-in methods free | — |
| Firebase Analytics/Crashlytics (Spark) | Free | — |
| Blaze (Cloud Functions/Cloud Run) | **not needed** by this architecture | only if we later adopt serverless pieces |

No payroll-grade ops burden; single-developer workable.

**Capacity/retention:** raw session rows dominate storage. At ~2 sessions/day
per user, 1k users generate roughly 0.7M focus/activity rows/year (~100 MB
with indexes); 10k users can exceed the 500 MB free tier within a year. Plan:
retain raw sessions 24 months, roll older data into daily aggregates/archive,
and move to Supabase Pro ($25/mo) before the 300 MB warning threshold if
growth is real. This is a cost trigger, not a launch blocker.

## 10. Rollout

`core/featureflags`: `backend.enable`, `sync.enable`,
`content.serverDriven` — sequence: (1) shadow phase — sync runs read-only
while UI stays local; (2) opt-in sync for testers; (3) default-on. Kill switch
= flag off ⇒ app remains fully functional local-only. Cold-start UX: Render
sleep is *expected* — optimistic local UI + background retry; never block the
timer on a first-request wake.

**Force/soft update:** governed per-platform by `/v1/content/config`
`updatePolicy` (force = raise `minSupportedVersion` → non-dismissable gate,
Play IMMEDIATE flow first, offline uses last-cached policy and failures
**fail-open**; soft = dismissible, frequency-capped prompt with Play FLEXIBLE,
never mid-session). Full contract in `api_inventory.md §Update governance`.
Update cron is server-side; no redeploy needed to move thresholds.

## 11. Deletion & export

`DELETE /v1/me` (or the account lifecycle flow) orchestrates two systems:
Postgres account data purge and the Firebase Auth account deletion — as a
durable job with retries (one side can transiently fail). While the job is in
any non-`done` state, auth calls return `403 E-ACCOUNT-DELETION-PENDING`;
after `done`, `410 E-ACCOUNT-GONE` (the deletion-status route is exempt so the
client can poll terminal state; `failed` keeps the block). Job rows do not
cascade with the user. Export:
`POST /v1/me/export` builds a packaged **server-owned** document from Postgres
(profile, preferences, devices without FCM tokens, completed sessions,
progress, claims, ledger, feedback); the app combines it with its local export
document (active
sessions, break state, favorites, notifications, local preference snapshot;
theme once `ThemeStore` export wiring lands) into one archive.
Status endpoints: `GET /v1/me/export/{jobId}` and
`GET /v1/me/deletion/{jobId}`.

## 12. Implementation phases (post-decision)

| Phase | Content | Exit criterion |
|---|---|---|
| 1. Ktor foundation | dedicated `nudgey-backend` repo/module, JSON/serialization, routing, validation, structured logging, `PORT`→`0.0.0.0`, `/healthz` + `/readyz`, migration roles + pool | boots on Render with green health checks |
| 2. Firebase auth | shared `authenticate()` KMP contract; platform Firebase impls; bearer verification in Ktor; UID extraction; guest-flag reconciliation; first-access profile upsert; `/v1/me` | valid/invalid/expired token behavior tested; uid scoping proven; **task 7 adapter or test verifier available** |
| 3. PostgreSQL | tables per §4 via Flyway with `nudgey_migrator`; runtime `nudgey_api`; connectivity from deployed service | migrations run from CI after backup; runtime role cannot DDL |
| 4. Offline sync | outbox + idempotent batch push, per-op timezone, delta cursor pulls, session feed entries, tombstones, per-op results, dead-letter | retry never duplicates; cursor advances only after applying; second device rebuilds history |
| 5. Missions + XP | server eligibility, `MISSION_CLAIM` op + synchronous claim, transactional claim + append-only ledger, row-locked balance, uniqueness | duplicate claim awards once; client reward amounts ignored |
| 6. Server-driven content | activities/quotes/mission defs/reminder templates/config with revisions + bundled fallbacks | catalog serves with `contentRevision`; offline fallback works |
| 7. Account lifecycle | export composition, deletion status/blocking, dual-system delete, feedback | end-to-end tested; job rows survive purge |
| 8. Hardening | automated tests, backup/restore prod, quotas, logs | launch checklist §13 green |

**First milestone:** authenticated *focus session → Ktor → PostgreSQL → sync
confirmation* round trip (Android first; iOS needs its Firebase adapter).
Build order per guide: foundation → auth → first vertical slice → sync engine
→ missions/XP → content → account lifecycle → hardening.

## 13. Launch checklist (22 checks)

Foundation: Ktor honors `PORT` · healthz+readyz · migrations run · DB reachable
from Render — Authentication: valid token accepted · invalid/expired rejected ·
user A can't touch user B · unauthenticated can't claim · deletion-pending
returns 403 — Offline sync: offline session survives restart · outbox survives
process kill · retry never duplicates · cursor advances only after apply ·
per-op timezone attribution correct · second device rebuilds history ·
preferences conflict re-fetches — Missions/XP: ineligible claims rejected ·
concurrent duplicate claims award once · claim+ledger atomic · client-supplied
reward amounts ignored — Deploy: first-request-after-sleep handled · transient
DB failures retried bounded · secrets absent from logs/repo · DB export+restore
tested · account export/deletion e2e tested · deletion/export jobs survive user
purge.

## 14. Decisions closed at review

**Engineering-requirement sweep (34 items, all ruled): `requirements_gap.md`
— that ledger is binding for the implementation task.** The decisions that
were previously open are now fixed:

- Backend placement: **colocated `backend/` directory in the Nudgey repo**
  (override of "separate `nudgey-backend` repository", 2026-10-31 — the
  existing Render service binds this repo). Still outside the app Gradle
  surface: standalone Gradle root, not included by the root
  `settings.gradle.kts`; builds/deploy via a repository-root `Dockerfile`.
- Supabase: two free projects (dev/prod), shared pooler **session mode**;
  choose the region nearest Render and record the actual host/region.
- Render: free tier at launch; sleep accepted; no keep-alive pinger; paid
  always-on only as post-feedback insurance.
- Content authoring: SQL/scripts + reviewed migrations in v1; no admin
  console. Remote Config is not used; `/v1/content/config` remains ours.
- Content cache: SQLDelight tables with indexed fields, not an opaque blob.
- Privacy policy/Play Data Safety: engineering requirement closed; owner
  supplies the legal copy and console declarations before submission.
- Load sanity: bounded device-sim, findings in the backend README, not a CI
  gate.
- Product scope unchanged: multi-device sync yes (§5); social out of scope
  v1; FCM push deferred (G3 endpoints designed only); stats authorship =
  server-computed authoritative aggregates, client keeps local fast paths.

## 15. Review resolutions (2026-10-31)

The following review findings are resolved normatively in `api_inventory.md`
v4 and `architecture.md` v1.1:

- API time is epoch milliseconds (`...EpochMillis`), client-converted; DB stays
  `TIMESTAMPTZ`.
- Per-operation IANA timezone for sessions/claims; no batch timezone.
- One preferences write path (`PREFERENCES_UPDATED` + `baseRowVersion`);
  `GET /v1/me/preferences` added; direct PATCH removed.
- Per-user commit-order `change_feed` sequence, session entries included for
  multi-device history.
- Offline `MISSION_CLAIM` operation; synchronous claim uses the same service
  inputs and idempotency semantics. Push results carry `retryable`; only
  terminal outcomes persist, so retryable rejects can reuse the `operationId`.
- Non-sync writes use a dedicated `idempotency_keys` replay store; stale
  `in_progress` rows are swept and completed keys retained 90 days.
- Deletion blocks writes in every non-`done` state, including terminal
  `failed`; the status route remains pollable and job ownership survives the
  user purge via `firebase_uid`.
- Notification history never syncs and has no tombstones.
- `clientId` is canonical; no server-generated duplicate device ID.
- Deletion/export job rows survive user purge; deletion status endpoint,
  pending-auth error, and composed export archive defined.
- Separate runtime/migration DB roles; CI/pre-deploy migrations with a backup
  gate; runtime boots validate-only.
- Supabase Storage explicitly limited to server-side export artifacts.
- Unknown object fields ignored; unknown enum values rejected.
- Trust model, data retention/capacity, and cold-start timeout expectations
  documented.
- Session/claim source timezones are stored for audit and progress
  recomputation; `/v1/progress` accepts a timezone to scope "today"/week keys.
