# Task 8 — Nudgey Backend Architecture

Version: **1.1** · Date: 2026-10-31 · Status: **Adopted (Android-first, reviewed)**

> **Normative review corrections (2026-10-31).** The DDL and rules below are
> updated for: per-user commit-order `change_feed` sequences
> (`user_feed_state`), epoch-millisecond API instants, per-op timezone,
> non-cascading deletion/export job rows, a separate migration role with
> backup-gated CI migrations, a Supabase Storage carve-out for export
> artifacts, session history in pull, and a single outbox preference write
> path. Earlier v1.0 text is superseded where it conflicts.

Companion documents — this file is the **component/module/physical**
architecture; it does not restate theirs:

| Doc | Owns |
|---|---|
| `api_inventory.md` (v4) | API contract: standards, modules, per-endpoint schemas §13, errors, edge cases |
| `planning.md` | Decision record (§3 boundary), sync strategy §5, phases §12, checklist |
| `requirements_gap.md` | Requirement ledger R-01…R-34 (all ruled; owner copy tracked) — binding rulings are cited here as `R-xx` |
| `instruction.md` | Task frame |

Adapted from an external advisory architecture; deliberately **not a copy** —
key divergences are listed in §21.

---

## 1. Purpose and scope

Nudgey is a digital-wellbeing app: focus sessions with breaks, mindful
activities, missions with XP rewards, progress tracking, an in-app
notification feed, and update governance.

The backend provides: secure identity verification, durable authoritative
storage, offline-tolerant synchronization, server-driven content, and
server-authoritative mission rewards — while the app remains **fully usable
with no network**.

**Scope ruling:** the client integration target for v1 is **Android only**
(iOS Firebase adapters deferred per task 7). Every shared seam this
architecture defines (Ktor client behind `HttpClientFactory`, auth behind
`TokenProvider`/`AuthProvider` contracts) keeps iOS a drop-in later — no
backend redesign required, no iOS DoD item in §20.

## 2. System components

| Component | Responsibility | Hosting |
|---|---|---|
| **Nudgey Android app** (KMP + Compose) | UI, SQLDelight local truth, focus/break/activity experience, outbox + `SyncCoordinator`, WorkManager background sync (R-07), notification scheduling (local), Firebase SDKs | Device |
| **Ktor backend** | Bearer verification, authorization, validation, sync orchestration, transactional claims/XP, content delivery with revisions, export/deletion jobs, maintenance jobs | Render web service |
| **Supabase (PostgreSQL)** | Authoritative store for synced data, mission eligibility evidence, claims, XP ledger, content definitions/revisions, idempotency store, job state | Supabase (managed Postgres + server-side export Storage carve-out — §12/§15) |
| **Firebase Authentication** | Sign-in (email/password, Google, anonymous silent guest), token issuance & refresh | Firebase |
| **Firebase Analytics / Crashlytics** | Client telemetry funnels + crash diagnostics | Firebase (SDK-direct) |
| **Render** | Run/deploy Ktor, HTTPS termination, env-based config | Render |

**Flow that never touches Ktor** (SDK-direct by design — contract §9):
Analytics events, Crashlytics crash upload, Play in-app-update flows,
notification *delivery* after future FCM adoption (G3), Firebase token
refresh. Ktor sees exactly one Firebase artifact: the ID token it verifies.

```text
Android app (offline-first)
  Compose UI → ViewModels → repositories (SQLDelight = local truth)
                                      |
                         outbox ops → SyncCoordinator (WorkManager triggers)
  Authentication: Firebase SDK → TokenProvider (refresh on demand)
                                      |  HTTPS + Bearer ID token
                                      v
Ktor on Render ── plugins: auth · error(problem+json) · serialization · monitoring
  routes → services → repositories → transactions
                                      |
                                      v
Supabase PostgreSQL (source of truth)
  app_users · preferences · devices · focus/activity sessions · daily_progress
  mission_definitions/claims · xp_ledger · content_revisions · sync_operations
  feedback · export_jobs · account_deletion_jobs · idempotency_keys
```

## 3. Architectural principles

1. **Offline-first, fail-safe by default.** Local DB is the immediate truth
   for the running UI. Every server-dependent feature degrades gracefully:
   sync queues, content falls back to bundled packs, update gate is
   fail-open with no cached policy (contract §7).
2. **Server authority.** Eligibility, claims, XP credits/balance, conflict
   resolution, content revisions, account operations — ruled by the backend.
   Clients may show provisional states (R-05) but never establish rewards.
3. **Explicit ownership, least trust.** Identity comes from the verified
   token only; body `userId` is ignored for authorization; client-supplied
   reward amounts, `periodKey`, and eligibility evidence are ignored by
   design (CASE-15 nuance in §10).
4. **Idempotency on every unsafe write.** Client-generated `operationId` +
   DB uniqueness + transactional result persistence (CASE-03/05). This is
   the anti-duplicate backbone, never an API-layer nicety.
5. **One durable state: PostgreSQL.** Render Free restarts instances freely
   ⇒ **no in-memory state may be authoritative** — idempotency results,
   cursors, job states, rate budgets all live in Postgres (or are treated as
   advisory caches with correct rebuild semantics).
6. **Modular monolith.** One deployable, feature-oriented packages,
   route→service→repository. Microservices rejected: single-developer ops
   budget (planning §2).
7. **Contract-first.** `api_inventory.md` v4 is the human contract;
   generated **OpenAPI 3.1** from routes is the machine truth driving the
   KMP client. Additive-only within `/v1`; schemaVersion windows tied to the
   update gate (contract §13.6).
8. **Single-developer operability.** Free-tier posture, manual monthly
   review instead of pager duty, runbooks in-repo (R-28/R-29/R-31).

## 4. Technology choices

| Concern | Choice | Notes |
|---|---|---|
| Runtime | Kotlin/JVM | Same language family as the KMP app |
| HTTP | Ktor (server) | Version family aligned with the app's Ktor client at Phase 1; versions pinned |
| Token verification | Firebase Admin SDK (Java) | `verifyIdToken`; revocation posture R-24 |
| Database | Supabase PostgreSQL | Used as **managed Postgres**; the only Supabase platform carve-out is a private server-side Storage bucket for export artifacts (R-13/R-23). No Data API, anon key, or app-side SDK. |
| DB access | JDBC `postgresql` driver | SSL required; session-mode pooler (R-11) |
| Pooling | HikariCP | Small pool (start ≤ 4–6 conns; free pooler limits verified at build) |
| Migrations | Flyway | Forward-only, numbered (R-15); **CI/pre-deploy only** with a backup gate; runtime boots with `validate` only |
| Serialization | kotlinx.serialization | camelCase JSON; all API instants are epoch milliseconds (ST-09) |
| Config | env only | Inventory R-13; no secrets in image/repo/BuildConfig |
| Packaging | Dockerfile, multi-stage | Render Docker runtime; `PORT` → `0.0.0.0` |
| Client identity | Firebase Auth | task 7 scope: email/password + Google + anonymous guest |
| Telemetry | Firebase Analytics/Crashlytics | Client-direct; backend logs complement, never duplicate (§14) |

## 5. Backend module structure

```text
nudgey-backend/
├── src/main/kotlin/com/littlebridge/nudgey/api/
│   ├── Application.kt                 # engine boot, PORT bind, plugin install
│   ├── config/
│   │   ├── EnvironmentConfig.kt       # APP_ENV-typed config, fail-fast on missing
│   │   └── DatabaseConfig.kt          # pool, SSL, role
│   ├── plugins/
│   │   ├── Serialization.kt           # kotlinx, camelCase, lenient unknown-ignoring
│   │   ├── Authentication.kt          # verifyIdToken, revocation posture, uid principal
│   │   ├── ErrorHandling.kt           # → RFC 9457 problem+json, E-codes, requestId
│   │   └── Monitoring.kt              # structured logs, request correlation
│   ├── features/                      # mirrors contract M-x
│   │   ├── account/                   # M-1: me, preferences, devices, export, deletion, feedback
│   │   ├── content/                   # M-2: bootstrap, catalogs, config (revisions)
│   │   ├── sync/                      # M-3: push, pull  (operation ledger)
│   │   ├── progression/               # M-3: claims, balance, progress (aggregates)
│   │   └── ops/                       # M-5: healthz, readyz; internal maintenance jobs
│   ├── database/
│   │   ├── repositories/
│   │   ├── transactions/              # unitOfWork helper; row locks for recompute
│   │   └── mappers/
│   └── shared/
│       ├── errors/                    # E-code registry (contract §5)
│       ├── validation/                # bounds incl. FocusPreferences constants parity
│       └── idempotency/
├── src/main/resources/db/migration/   # Flyway V1__*, V2__* …
├── src/test/kotlin/                   # contract/unit/integration/security (§17)
├── Dockerfile · build.gradle.kts · settings.gradle.kts · README.md (runbooks)
```

Layer rules:
- **Routes:** parse, authenticate-requirement, structural validation, map
  results to HTTP. No business logic. Import: repo layer = SQL only; service
  layer = rules + transactions; DTOs = API shapes, isolated from DB rows.
- **Services** own transaction boundaries; **repositories** never embed rules.
- Raw SQL lives in repositories/migrations only; every timestamp UTC;
  UUIDv7 server-generated IDs.

## 6. Database architecture

| Table | Responsibility | Notes |
|---|---|---|
| `app_users` | Internal UUID identity ↔ `firebase_uid` (unique), guest flag, display name, deletion state, lifecycle timestamps | Keys everything; email is read from the verified Firebase token, not duplicated |
| `user_preferences` | The 13-field preferences set with contract §13.2 bounds | Outbox-only writes with `rowVersion` CAS; ETag for reads |
| `user_devices` | Client-generated `clientId`, platform, appVersion, locale, **timezone** hint, FCM token, topics, lastSeen | `clientId` is canonical; per-session ops carry their own timezone; topics allowlist is server-clamped |
| `focus_sessions` | Completed focus records | Immutable; dedupe by id |
| `focus_break_seconds` *(or columns)* | Aggregated break seconds per session | Breaks aren't stored completed client-side (`Breaks.sq`) — nullable on op (contract §13.4) |
| `activity_sessions` | Completed activity records (`activityId` validated against active catalog) | **Activity domain is first-class** |
| `daily_progress` | Recomputed aggregates (focus + activity), per attribution day | Recomputed transactionally per op; row-locked |
| `mission_definitions` | Rules, periods, targets, rewardXp, manual flag, revisions | Seeded to mirror `MissionId` enum (R-16 parity test) |
| `mission_claims` | Unique (user, mission, periodKey) claims | periodKey computed from claim time + op timezone — never from request |
| `xp_ledger` | **Append-only** credits/adjustments | Corrections = new entries; on conflict guard = claim FK unique |
| `xp_balance` | Per-user balance projection, row-locked | Required for `balance_after` consistency; rebuildable from ledger |
| `content_revisions` + content tables | Versioned activities/missions/quotes/reminder-templates/config payloads | Monotonic revision per kind |
| `sync_operations` | (user, operationId) idempotency + terminal result/status | Pruned > 180 day (R-30) |
| `idempotency_keys` | Non-sync `Idempotency-Key` replay store (claim/feedback/export/delete) | Retained 90 day; stale `in_progress` swept |
| `user_feed_state` + `change_feed` | Per-user commit-order feed sequence + delta entries | Cursor is `(user, seq)`; session entries included for multi-device |
| `feedback` | Message (≤2000), category, consent flag, auto-captured version/platform/locale | v1 `POST /v1/feedback`; purged with the account |
| `export_jobs` | Durable export packaging state + signed URL expiry | Retained after user purge so artifacts can be cleaned |
| `account_deletion_jobs` | Dual-system deletion workflow state | Retained after user purge; `user_id` nullable, `firebase_uid` retained until terminal |
| `announcements` + `announcement_reads` | G3 server message-center announcements + per-user read state | Separate from the device-local `app_notification` history; no notification tombstones |
| — *no notification-history table* | **Deliberate**: the local feed never leaves the device. Only G3 announcements/read state touch the server | M-4 ruling |

Integrity rules (binding):
1. UUID PKs; `firebase_uid` unique on `app_users`; **raw UID never a client
   controllable authorization parameter**.
2. Every user-owned row FK's the internal user id; scoping enforced at query
   level (defense in depth, §8).
3. API instants are epoch milliseconds UTC; DB stores `TIMESTAMPTZ`;
   attribution day/period uses the per-session/per-claim IANA timezone
   (R-03/R-04). Clients convert epoch millis to local display.
4. Durations integer **seconds** ≥ 1 (client ms → floor conversion, contract
   §13.1); session-duration sanity window (CASE-08 bounds).
5. Claims unique (user, mission, periodKey); reward amounts **only** from
   `mission_definitions`.
6. Ledger append-only; `xp_balance` is row-locked in the same transaction so
   `balance_after` is serialized per user.
7. `(user, operationId)` unique; result row written **in the same
   transaction** as domain effects (CASE-03).
8. Content revisions monotonic per kind; unknown object fields tolerated,
   unknown enum values rejected (ST-01).
9. Jobs (export/deletion) durable with retry-safe step recording and **no
   cascade deletion from `app_users`**.
10. Server content validated at authoring time (locale completeness R-27).
11. `change_feed` sequence is assigned from `user_feed_state` under row lock in
    the same transaction, so per-user `seq` increases in commit order.
12. Session history is included in the feed for multi-device rebuild; local
    notification history is not.
13. `xp_ledger.claim_user` must equal `user_id` for claim rows (CHECK), and
    activity IDs are validated against the active content revision.

## 7. Identity, authorization, token posture

```text
1 app signs in via Firebase (task 7 modes; silent guest on first launch)
2 TokenProvider hands the ID token per request (pre-flight refresh R-17)
3 Authorization: Bearer <token>
4 Ktor verifyIdToken (signature/issuer/audience/expiry)
5 Firebase UID → app_users resolution (first-access upsert)
6 Service executes with uid principal; repositories re-scope by uid
```

- **Guest parity (R-01):** anonymous sessions sync like any user; the
  account-continuity rule on `linkWithCredential` (same uid, no migration,
  regression-tested — R-02); distinct-identity switches ⇒ orphan policy
  (merge deferred, `requirements_gap.md` deferred + contract §10). On every
  authenticated request the server reconciles `app_users.is_guest` with the
  verified token's sign-in provider, so linking to Google/email clears the
  guest flag.
- **Revocation posture (R-24):** `checkRevoked=false` by default; `true`
  for `DELETE /v1/me`, `POST /v1/me/export`, and feedback submission.
- **Deletion gate:** while an `account_deletion_jobs` row is in any
  non-`done` state, all authed routes except `GET /v1/me/deletion/{jobId}`
  return `403 E-ACCOUNT-DELETION-PENDING`; after `done` they return
  `410 E-ACCOUNT-GONE`. Terminal `failed` keeps the block so a partial purge
  never re-opens writes. The status route remains pollable (ownership by
  `user_id` before purge, by verified `firebase_uid` after) so the device can
  finish its wipe flow. The job row survives the user purge.
- **Authorization model:** single role dimension ("authenticated owner of
  self") — no admin roles server-side v1; content authoring bypasses the
  runtime role (migration/console, R-23).
- Auth errors map to contract §5: invalid/expired ⇒ `401 E-INVALID-TOKEN`
  (client: ST-04 refresh path), missing ⇒ `401 E-UNAUTHENTICATED`, remote
  account gone ⇒ `410 E-ACCOUNT-GONE` (CASE-07 wipe flow; deletion-status
  route exempt, §7).

## 8. API surface (view from architecture)

Endpoints, schemas, and status codes are **owned by the contract** — this
section only fixes the architectural shape: `/v1` prefix, bearer on
protected routes, `application/json` camelCase, `{"data","meta"}` envelope,
RFC 9457 `problem+json` with E-codes + `requestId`, `Idempotency-Key` on
unsafe writes, resource versioning, cursor pagination, numeric
rate budgets (ST-10 + R-18), strict payload caps (ST-11). Tripwire headers
(`X-Min-App-Version`, `410` on deprecation windows) feed the update gate
without a config fetch (§12).

Module ↔ feature mapping: contract M-1 → `features/account/` · M-2 →
`features/content/` · M-3 → `features/sync/` + `features/progression/` ·
M-4 (G3, designed-only) → future `features/notifications/` with schemas from
contract §13.7 (nothing is built for it before FCM/scheduler prerequisites
R-09 land) · M-5 → `features/ops/`.

## 9. Offline synchronization architecture

Client-side components (all inside the app monorepo — no backend code):
- **Outbox** (`core/data`): persisted *before* UI leaves the action; terminal
  rejections (`retryable=false`) move straight to a local dead-letter/
  diagnostics table, retryable rejections stay queued and retry with the same
  `operationId` (R-06); normal acked rows are pruned 30 day post-ack.
- **`SyncCoordinator`** (Koin singleton): the only caller of sync endpoints.
  Triggers (R-07): app start, foreground, session completion, connectivity
  regained (WorkManager expedited). Anti-storm: bounded attempts + jitter;
  honors `Retry-After` (CASE-12).
- **Pre-flight token freshness** (R-17) before push; 401 single-flight
  replay fallback (CASE-02) is safe precisely because push is idempotent.
- Batch chunking at 100 ops / 512 KB (ST-11) for months-offline backlogs.

Server-side push pipeline (per op):
`schema/type validate → bounds/sanity (CASE-08) → dedupe (user,operationId)
→ per-op transaction (domain writes + sync_operations result row) → status
row` — never batch-atomic (CASE-04); partial outcomes are the contract.
Only terminal outcomes persist a result row (`applied` or permanent
rejection); retryable rejections roll back and keep the `operationId`
retryable. Ops are applied in array order; a `MISSION_CLAIM` must follow its
session evidence in the batch. If it arrives first, it is rejected with
`retryable=true`; if it is evaluated after the batch's session ops and still
fails eligibility, it is a terminal `E-MISSION-NOT-ELIGIBLE` rejection.

Pull pipeline: per-user **commit-order sequence** cursor (assigned under
`user_feed_state` row lock, never client clock) →
entries (focus/activity sessions, claim results, preferences/profile deltas,
tombstones) → client applies `results` in `seq` order, then tombstones in `seq`
order (delete wins) → **then** persists new cursor (CASE-06: reuse after retention ⇒
`410 E-SYNC-CURSOR-GONE` ⇒ re-pull the retained window as a baseline,
idempotent by sessionId; older local rows stay as device history). Feed and
tombstone retention are the same **180 days**, so any valid cursor sees every
tombstone after it; older history is available via export, not incremental
pull.

| Data | Resolution |
|---|---|
| Focus/activity sessions | Immutable; dedupe by sessionId/opId; **pulled as `FOCUS_SESSION`/`ACTIVITY_SESSION` feed entries for multi-device** |
| Preferences | Outbox-only CAS on `rowVersion`, ETag for reads; conflict ⇒ re-fetch, retry; pull never clobbers a queued local edit |
| Mission claims | Server-authoritative, unique; `MISSION_CLAIM` op for offline, same service as synchronous endpoint |
| XP balance | Derived from ledger with row-locked `xp_balance` projection |
| Content | Revision-gated + bundled fallback |
| Deletions | Session tombstones until every live cursor passes them; progress recomputes, awarded XP is not clawed back (claim remains terminal per period); notification history never syncs |
| Day/period attribution | Per-op IANA timezone at completion/claim (R-03); ISO-8601 week, Monday start |

## 10. Mission & XP integrity

Claim transaction (all-or-nothing in one Postgres transaction):
load definition → eligibility evidence from **server-stored** data →
insert claim (unique guard) → lock/update `xp_balance` → ledger insert →
bump `user_feed_state`/feed entry → commit → return
`{status, xpDelta = definition's rewardXp, balance …}`. Any failure rolls back;
concurrent duplicates yield one award, loser gets `already_claimed` + original
result (CASE-05). `xp_ledger` claim rows must satisfy `claim_user = user_id`.

**Nudgey-specific split (CASE-15):**
- *Automated* missions (`focus_25`, `weekly_sessions`, `weekly_streak`,
  `weekly_focus_time`, `seven_day_challenge`): eligibility verified against
  stored sessions/progress (e.g. ≥ 1 completed focus session in period;
  weekly aggregates from `daily_progress`).
- *Manual* missions (`short_break`, `social_free` — `manual=true` in the
  enum): **no server evidence exists**; treated as user-asserted, capped by
  1-per-period uniqueness + claim rate budget (R-18).

**Trust model (explicit):** v1 validates shape, bounds, dedupe, and
eligibility against server-stored session events, but it does **not** attest
that a client-reported session actually happened. XP is motivational, not a
financial asset. App Check/Play Integrity can be added later without changing
the API; if XP becomes an economy, attestation becomes a launch requirement.

Parity guard (R-16): definition fixtures mirror the `MissionId` enum
(contract §13.4 values); drift fails CI. Progress aggregates are
recomputed transactionally per applied op into `daily_progress` (row-locked
upserts), so `GET /v1/progress` reads projections, never client math.

## 11. Update governance & rollout (first-class architectural element)

- `GET /v1/content/config` carries `updatePolicy` per platform
  (force/soft thresholds, `storeUrl`, staged `rollout` %) — moving a
  threshold is a content revision, never a redeploy.
- **Product-confirmed behavior:** force = non-dismissable dialog blocking
  all app access; soft = dismissible, frequency-capped, never mid-session.
- Offline: last-cached policy; never-cached ⇒ fail-open (never brick a
  fresh install); Play IMMEDIATE/FLEXIBLE flows with fallbacks (CASE-13).
- Feature-flag rollout (`planning.md §10`): `backend.enable`, `sync.enable`,
  `content.serverDriven` — shadow (read-only sync) → opt-in testers →
  default-on; kill switch = flags off ⇒ fully local app.
- Coupling: `schemaVersion` windows (contract §13.6) ship **with** the
  force-gate — an unsupported schema must be updatable, not just understandable.

## 12. Hosting & deployment

- Render web service; Dockerfile multi-stage; binds `0.0.0.0:$PORT`;
  `/v1/healthz` (process) / `/v1/readyz` (DB readiness, rate-limited).
- **Migrations run in CI/pre-deploy, not on app boot:** a separate
  `nudgey_migrator` role runs Flyway from a protected CI job after a fresh
  backup; the runtime `nudgey_api` role is DML-only and the container boot runs
  `flyway validate` (read-only). This keeps prod migrations backup-gated and
  the runtime role least-privilege (R-14/R-15/R-23).
- Secrets via Render env only (R-13 inventory); rotation runbook in README.
- Databases: **two Supabase free projects** — dev (disposable) + prod
  (R-11); APP_ENV selects config; runtime role is least-privilege (R-23).
- **Storage carve-out:** the private `nudgey-exports` Supabase Storage bucket is
  the one allowed Supabase platform API, used server-side only for export
  artifacts. No anon key, Data API, or storage SDK ships in the app.
- Hour budget: Render ~750 h/mo **shared** (R-12) — service keep-down
  posture accepted; sleep is expected traffic, not an incident.
- Free-tier posture: no local-disk durability (Postgres-only state, §3.5),
quota watch (R-29), manual backups + restore drill (R-28). This is
  development/early-testing class availability by design.

## 13. Observability & operations

- Structured JSON logs; `requestId` correlation end-to-end (ST-12); redact
  tokens/emails/free-text/IP-precision.
- Metric set v1 (logs-driven, no APM on free tier): request rate/status,
  auth failures by cause, sync op success/fail by type, idempotency
  duplicates seen, claim rejections vs duplicates, DB failures, cold-start
  readiness failures, schemaVersion rejection counter (drives §13.6 window
  decisions).
- Maintenance jobs: **two-tier cron** (§22.2) — DB-level schedules via
  Supabase `pg_cron` (works while Render sleeps) plus an external scheduled
  caller POSTing a token-guarded internal endpoint for app-level sweeps;
  in-process timers are best-effort only because the free instance sleeps
  (R-30).
- Client telemetry posture: sync failures are never user-facing errors —
  breadcrumbs + one aggregated event family, no PII (R-20).

## 14. Privacy & account lifecycle

- **Export (SLA ≤ 24 h, R-26):** durable job → JSON packaged from Postgres
  (profile, preferences, devices without FCM tokens, completed sessions within
  the raw-retention window, progress, claim + full ledger history, feedback) →
  signed URL 24 h; status polled; the app composes
  it with the device-only export document (active sessions, break state,
  favorites, notifications, local preference snapshot; theme once `ThemeStore`
  export wiring lands) into one archive for the user.
- **Deletion (SLA ≤ 72 h, R-26):** accept → write block → durable job:
  cancel pending exports and delete their artifacts → device rows, domain
  rows, projections, idempotency rows → Firebase account deletion (incl.
  anonymous) → tombstone purge flows for other devices (CASE-10) →
  terminal-state reporting. While in any non-`done` state, authed calls except
  `GET /v1/me/deletion/{jobId}` return `403 E-ACCOUNT-DELETION-PENDING`;
  after `done` they return `410 E-ACCOUNT-GONE` (a terminal `failed` keeps the
  block). The status route stays pollable (job ownership by `firebase_uid`
  after purge). Job/export rows are retained (user FK nullable) so retries
  and artifact cleanup survive the user purge.
- **Play compliance (R-25/R-08):** in-app delete + export discoverable from
  Settings "Data & privacy" (today they call the local manager only —
  server-era reconciliation is R-08, open product copy); privacy policy +
  Data Safety declarations must match the flows above.
- Feedback retention: purge feedback with the account; diagnostics flag
  never enables raw free-text collection beyond the message itself.

## 15. Security posture summary

Bearer verification (never trust decoded JWT) · revocation posture R-24 ·
uid scoping at query level · Supabase = managed Postgres plus the private
server-side export Storage bucket; no Data API, anon key, or supabase-kt in
app · dedicated least-priv runtime role (`nudgey_api`) + separate migration
role (`nudgey_migrator`) · RLS waived *while* only the API role connects
(documented decision, R-23) · secrets server-side only · payload size/duration
bounds + numeric rate budgets · no SQL/vendor errors in responses (ST-03) ·
HTTPS only · deferred hardening: App Check attestation, TLS pinning (contract
§10 #7) — revisited post-v1.

## 16. Testing strategy

| Layer | Content |
|---|---|
| Unit | Eligibility rules per mission; validation bounds (mirroring `FocusPreferences` constants); conflict resolution; E-code mapping |
| Contract | Generated from OpenAPI — per-endpoint request/response round-trips incl. epoch-millisecond fields, preferences CAS, deletion-pending, feed cursor, and rare `403/410/412/422` codes (R-32) |
| Integration | Postgres repositories against disposable dev DB (Testcontainers); migrations; transaction rollback; sync + non-sync idempotent replays; concurrent claims; per-user feed sequence commit order; deletion/export job survival after user purge |
| Security | Missing/expired/invalid tokens; cross-user access attempts; reward/periodKey injection attempts; oversized payloads |
| Sync chaos (R-33) | Kill mid-batch; duplicate replay; cursor rollback; months-offline + per-op timezone drift; apply-failure ⇒ no cursor advance; cold-start during foreground session; second-device history rebuild; preference conflict retry |
| Parity (R-16) | Enum ↔ definitions fixture test |
| Load sanity (R-34) | Bounded device-sim; findings recorded, not a hard CI gate |

## 17. Implementation roadmap

Same phasing as `planning.md §12` (single source of truth); architectural
deltas this doc pins: Phase 1 = repo structure §5 + OpenAPI 3.1 pipeline +
R-13 env config; Phase 3 = per-op timezone + attribution from day one;
Phase 5 = the §10 split (manual vs automated); Phase 7 = R-08 settings
reconciliation on the app side; Phase 8 = §16 matrix complete. Phase 2
depends on task 7's Firebase adapter; if it is not landed, build against a
local token-verifier test double first.

**First milestone (unchanged):** authenticated *focus session → Ktor →
PostgreSQL → sync confirmation* round trip on Android.

## 18. Key architecture decisions

| Decision | Rationale | Recorded |
|---|---|---|
| Ktor API on Render + Supabase Postgres + Firebase Auth | Avoids mandatory Blaze; Kotlin-native to repo; TokenProvider seam exists | `planning.md §2–§3` |
| Modular monolith, one deployable | Single-dev ops budget; free-tier reality | `planning.md §2` |
| Postgres as *only* durable state (no in-memory authority) | Render Free restarts freely | this doc §3.5 |
| Notifications: no server table in v1 | History is device-local (privacy + product shape) | `api_inventory.md` M-4 |
| Manual/automated mission split | Real `MissionId.manual` semantics; CASE-15 | contract §6 |
| Per-op timezone for period math | Travel correctness; anti-trust | R-03, ST-09 |
| Fail-open update gate + flags/shadow rollout | Never brick users or app | product-owner confirm, planning §10 |
| OpenAPI 3.1 machine truth | KMP client gen + contract tests | contract §1 |

## 19. Future evolution (options, not prerequisites)

Paid always-on instance → bigger DB + automated backups → G3 notifications
(FCM + message center; prerequisites R-09: FCM code, reminder scheduler,
notification prefs UX) → App Check attestation → content admin console →
`/account/merge` endpoint → iOS adapters (backend needs *nothing*, app-side
only) → service extraction only when scale justifies it.

## 20. Definition of done (v1 backend)

- Authenticated Android flows: token verified, per-user authorization proven
  (cross-user denial tested).
- Offline focus/activity session recorded, later synced, retrieved intact;
  retries never duplicate; a second device rebuilds recent history from the
  feed; per-op timezone attribution is correct.
- Preferences read/write via `GET` + outbox CAS; conflicts re-fetch and retry.
- Mission claims + XP ledger transactional and authoritative; manual-vs-auto
  split enforced; client-supplied rewards ignored; balance writes serialized.
- Content revisions serve catalogs/config with bundled fallback; update
  governance honors cached-policy offline and holds the product-confirmed
  gate behavior.
- Export and deletion complete across both systems within SLA, reachable from
  the app; deletion-pending blocks writes; export/delete job state survives
  user purge.
- Secrets server-side only; no Supabase credential in the app; migration and
  runtime roles separated; prod migrations backed up first.
- Deployment + rollback, backups + restore drill, runbooks documented and
  drilled; launch checklist (`planning.md §13`) green.

**Final principle:** Nudgey must remain fully useful when the backend is
asleep or absent — PostgreSQL and Ktor remain authoritative for synced
state, claims, and XP only.

## 21. Deliberate divergences from the advisory reference

1. **Android-first** (not Android+iOS DoD); iOS deferred, seams preserved.
2. **Extra tables** the domain actually needs: `activity_sessions`,
   `feedback`, `export_jobs`; notification-history deliberately has **no**
   server table.
3. **Device endpoints follow our contract** (`POST /v1/devices` upsert by
   `clientId` + `PATCH`), not `PUT /v1/devices/{id}` with server-generated ids.
4. **Manual mission split** (CASE-15) is absent from the reference — added.
5. **Supabase posture hardened beyond the reference:** managed Postgres plus
   the private server-side export Storage carve-out; no anon key/Data API/SDK
   anywhere; least-priv runtime + migration roles; "RLS for future direct
   client access" replaced with a documented no-direct-access decision.
6. All R-01…R-34 rulings folded in (pre-flight refresh, revocation
   exceptions, budgets, SLAs, maintenance jobs, parity guard) — the
   reference's generic statements are replaced with Nudgey's concrete rules.
7. Update governance/flags/shadow-rollout elevated to first-class
   architecture sections (absent from the reference).
8. CI/pre-deploy migration discipline with a separate migration role and
   backup gate (runtime boots `flyway validate` only); plus the two-tier cron
   design (§22) — both absent from the reference.

## 22. Operational setup requirements

The pieces needed for a *properly operating* backend beyond code and docs.

### 22.1 One-time setup runbook (ordered)

| # | Step | Where |
|---|---|---|
| L1 | Create Supabase **prod + dev** project pair (R-11); pick region closest to the chosen Render region | Supabase console |
| L2 | Lock down the auto API: `REVOKE ALL ON SCHEMA public FROM anon, authenticated;` and `ALTER DEFAULT PRIVILEGES ... REVOKE ...` — the app/DB talks JDBC only (R-23) | SQL editor |
| L3 | Create runtime role `nudgey_api` (LOGIN, DML-only per-table grants) and migration role `nudgey_migrator` (DDL, CI-only); use runtime creds in the service env (R-13) | SQL editor |
| L4 | Enable **`pg_cron`** extension | Database → Extensions |
| L5 | Create private storage bucket `nudgey-exports`; server-side service key only; configure bucket lifecycle for 24 h artifacts | Storage; the single server-side carve-out (§12/§15); nothing app-side |
| L6 | Register `pg_cron` schedules from §22.2 | SQL editor |
| L7 | Render web service bound to **this repo's `backend/` subtree** (root `Dockerfile`, R-10 override): Docker runtime, `PORT` bind, env vars (R-13 incl. `INTERNAL_JOBS_TOKEN`) | Render dashboard |
| L8 | Firebase: create service account (Admin SDK private key) → store as Render secret; set `FIREBASE_PROJECT_ID=nudgey-littlebridge` | Firebase console |
| L9 | Smoke: `/v1/healthz` + `/v1/readyz` green; push a test session through sync; take baseline backup | curl + pg_dump (R-28) |
| L10 | Calendar: monthly quota review + first restore drill slot | owner calendar (R-29) |

### 22.2 Cron jobs — yes, required (the schedule table)

**Why not in-process timers:** the free Render instance sleeps after ≈ 15
min idle — background schedulers inside the service do not tick while
asleep and are wiped on restart. Correct mechanics:

- **DB-level (`pg_cron`)** — pure-SQL jobs; run even while the service is
  asleep; zero marginal cost on free tier. **Preferred for pruning.**
- **External scheduled caller** — a scheduled GitHub Actions workflow POSTs
  `POST /internal/jobs/run` with `Authorization: Bearer INTERNAL_JOBS_TOKEN`
  (constant-time compare). Wakes the service when needed; double-triggers
  harmless (jobs idempotent).
- **In-process timers** — allowed only as best-effort accelerators while
  awake; never relied on for correctness.

| Job | Cadence (UTC) | Tier | Task |
|---|---|---|---|
| Prune `sync_operations` | daily 03:30 | `pg_cron` | DELETE rows older than 180 d (ST-05 retention) |
| Prune `idempotency_keys` | daily 03:35 | `pg_cron` | DELETE `completed` rows older than 90 d; DELETE stale `in_progress` older than 10 min |
| Expire export artifacts | hourly | `pg_cron` | mark `export_jobs` expired and delete objects through the Storage API/lifecycle policy; retain job status for audit |
| Prune `change_feed`/tombstones | weekly Sun 03:00 | `pg_cron` | rows older than 180 d; stale cursors re-pull the retained window (CASE-06); older history via export |
| Prune terminal job rows | weekly Sun 03:15 | `pg_cron` | `export_jobs` (`expired`/`failed`) and `account_deletion_jobs` (`done`) older than 1 year; `failed` deletion jobs are kept for operator follow-up |
| Raw-session retention | monthly 1st 03:00 | `pg_cron` | once DB > 300 MB: roll sessions > 24 months into daily aggregates/archive, then delete raw rows; record the retention decision in the README |
| Sweep stuck export/deletion jobs | daily 04:00 | external caller | app-level resume/retry of durable jobs whose `next_retry_at` ≤ now |
| DB backup `pg_dump` | weekly Mon 04:15 | external caller/GitHub Actions | dump via pooler to a 90-day artifact — automation **on top of** the manual R-28 cadence |
| Quota + metric review | monthly | **manual calendar** (R-29) | DB size/egress, Render hours, Auth MAUs vs §E thresholds |

Internal endpoint contract: `POST /internal/jobs/run` — excluded from the
public OpenAPI, never called by the app, token never derivable from user
data; response = per-job summary JSON; failures logged, never fatal.

### 22.3 DB migration discipline

- Flyway, **forward-only**, `V{n}__description.sql`; **never edit a merged
  migration** (checksum enforcement).
- Destructive changes = two-phase (deprecate column/table → migrate readers
  → drop in a later migration) unless the table is disposable dev data.
- One PR = at least one migration + repository tests; CI runs migrations
  from an **empty** DB (Testcontainers) **and** asserts the second run is a
  no-op; production migrations run from a protected CI/pre-deploy job with the
  `nudgey_migrator` role, only after a fresh backup exists (R-28). The runtime
  service boots with `flyway validate` only.
- **Seed data are migrations**: `V1__baseline.sql` (§23), then
  `V2__seed_content.sql` (activities/quotes/reminder-the config defaults,
  content revision 1) and mission definitions seeded with R-16 parity
  fixtures generated from the contract's §13.4 enum table.
- No migration runs from the application entrypoint; cold starts and restarts
  only validate the schema.

### 22.4 Runtime niceties

- **Graceful shutdown:** SIGTERM drain ≈ 20–30 s (Render deploys send
  SIGTERM); mid-drain op replays are safe by idempotency (CASE-03).
- **No keep-alive pinger** — it would burn the shared 750 h/mo budget
  (R-12); sleep posture is accepted.
- **Pool:** HikariCP ≤ 5 connections, session-mode pooler; per-app math
  stays far under the Supabase connection ceiling (R-11).
- **No CORS middleware** — clients are native (mobile); a future web admin
  console would add restricted CORS at that point.
- **TLS termination** at Render; no HTTP/2 requirement v1.

## 23. V1 baseline schema (advisory `V1__baseline.sql`)

The seed artifact for Phase 3 — field-level API schemas live in
contract §13; this DDL locks the **physical** model and constraint parity.
Column bounds mirror `FocusPreferences` constants and contract §13.2/§13.4
so server validation has a second line of defense.

```sql
-- concrete constraint parity: API bounds (contract §13.2) enforced at DB level
CREATE TABLE app_users (
  id           UUID PRIMARY KEY,
  firebase_uid TEXT        NOT NULL UNIQUE,
  is_guest     BOOLEAN     NOT NULL DEFAULT true,
  display_name TEXT        NULL,
  deletion_requested_at TIMESTAMPTZ NULL,   -- auth writes blocked while set
  created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE user_preferences (
  user_id                      UUID PRIMARY KEY REFERENCES app_users(id) ON DELETE CASCADE,
  default_duration_minutes     INTEGER NOT NULL DEFAULT 25
    CHECK (default_duration_minutes BETWEEN 1 AND 180),
  keep_me_in_focus             BOOLEAN NOT NULL DEFAULT false,
  short_break_minutes          INTEGER NOT NULL DEFAULT 5
    CHECK (short_break_minutes BETWEEN 1 AND 30),
  long_break_interval_sessions INTEGER NOT NULL DEFAULT 2
    CHECK (long_break_interval_sessions BETWEEN 1 AND 10),
  auto_start_break             BOOLEAN NOT NULL DEFAULT true,
  focus_sound                  TEXT    NOT NULL DEFAULT 'FOREST'
    CHECK (focus_sound IN ('FOREST','RAIN','OCEAN','NONE')),
  show_motivational_quotes     BOOLEAN NOT NULL DEFAULT true,
  ambient_animation            BOOLEAN NOT NULL DEFAULT true,
  screen_stay_awake            BOOLEAN NOT NULL DEFAULT true,
  auto_start_scheduled_session BOOLEAN NOT NULL DEFAULT false,
  schedule                     TEXT    NOT NULL DEFAULT 'OFF'
    CHECK (schedule IN ('OFF','DAILY','WEEKDAYS')),
  end_session_on_app_exit      BOOLEAN NOT NULL DEFAULT false,
  daily_goal_sessions          INTEGER NOT NULL DEFAULT 4
    CHECK (daily_goal_sessions BETWEEN 1 AND 12),
  row_version                  BIGINT  NOT NULL DEFAULT 1,      -- ETag basis (ST-06)
  updated_at                   TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE user_devices (
  user_id        UUID NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
  client_id      UUID NOT NULL,                 -- canonical client install id
  platform       TEXT NOT NULL CHECK (platform IN ('android','ios')),
  app_version    TEXT NOT NULL,
  locale         TEXT NOT NULL,
  timezone       TEXT NOT NULL,                 -- hint only; per-op tz is authoritative
  device_model   TEXT NULL,
  fcm_token      TEXT NULL,                     -- G3 only; unused v1
  first_seen_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
  last_seen_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
  PRIMARY KEY (user_id, client_id)
);

CREATE TABLE focus_sessions (
  user_id          UUID   NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
  id               UUID   NOT NULL,            -- client session uuid
  started_at       TIMESTAMPTZ NOT NULL,
  completed_at     TIMESTAMPTZ NOT NULL,
  timezone         TEXT    NOT NULL,               -- per-op IANA source (audit/recompute)
  duration_seconds INTEGER NOT NULL
    CHECK (duration_seconds BETWEEN 1 AND 86400),   -- 24 h sanity (CASE-08)
  completed_day    INTEGER NOT NULL,               -- server-computed attribution day (ST-09)
  break_seconds    INTEGER NULL
    CHECK (break_seconds >= 0 AND break_seconds <= duration_seconds),
  created_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
  PRIMARY KEY (user_id, id)                        -- composite: no cross-user collisions
);
CREATE INDEX idx_focus_user_completed ON focus_sessions (user_id, completed_at DESC);

CREATE TABLE activity_sessions (
  user_id          UUID   NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
  id               UUID   NOT NULL,
  activity_id      TEXT   NOT NULL,             -- catalog slug
  started_at       TIMESTAMPTZ NOT NULL,
  completed_at     TIMESTAMPTZ NOT NULL,
  timezone         TEXT   NOT NULL,             -- per-op IANA source (audit/recompute)
  duration_seconds INTEGER NOT NULL
    CHECK (duration_seconds BETWEEN 1 AND 86400),
  completed_day    INTEGER NOT NULL,             -- server-computed attribution day
  created_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
  PRIMARY KEY (user_id, id)
);
CREATE INDEX idx_activity_user_completed ON activity_sessions (user_id, completed_at DESC);

CREATE TABLE daily_progress (                      -- recomputed per applied op (§10)
  user_id              UUID    NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
  progress_day         INTEGER NOT NULL,         -- completion/claim timezone attribution day (R-03/R-04)
  focus_sessions_count INTEGER NOT NULL DEFAULT 0,
  focus_minutes        INTEGER NOT NULL DEFAULT 0,
  activity_count       INTEGER NOT NULL DEFAULT 0,
  updated_at           TIMESTAMPTZ NOT NULL DEFAULT now(),
  PRIMARY KEY (user_id, progress_day)
);  -- streaks computed at read (consecutive-day scan), never stored as truth

CREATE TABLE mission_definitions (
  id          TEXT PRIMARY KEY,        -- slug; R-16 parity with MissionId enum
  period      TEXT    NOT NULL CHECK (period IN ('DAILY','WEEKLY','SPECIAL')),
  target      INTEGER NOT NULL CHECK (target >= 1),
  reward_xp   INTEGER NOT NULL CHECK (reward_xp >= 1),
  manual      BOOLEAN NOT NULL DEFAULT false,
  sort_key    INTEGER NOT NULL DEFAULT 0,
  revision    INTEGER NOT NULL DEFAULT 1,
  active_from DATE NULL,
  active_to   DATE NULL
);

CREATE TABLE mission_claims (
  user_id    UUID        NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
  mission_id TEXT        NOT NULL REFERENCES mission_definitions(id),
  period_key TEXT        NOT NULL,           -- server-computed from claim time + op tz (ST-09)
  claim_timezone TEXT    NOT NULL,           -- per-op IANA source (audit)
  xp_delta   INTEGER     NOT NULL CHECK (xp_delta > 0),  -- copied from definition at claim time
  claimed_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  PRIMARY KEY (user_id, mission_id, period_key)  -- duplicate-claim guard (CASE-05)
);

CREATE TABLE xp_ledger (                           -- append-only (§6)
  id                    UUID        PRIMARY KEY,
  user_id               UUID        NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
  delta                 INTEGER     NOT NULL CHECK (delta <> 0),
  reason                TEXT        NOT NULL CHECK (reason IN ('mission_claim','adjustment')),
  claim_user            UUID        NULL,
  claim_mission         TEXT        NULL,
  claim_period          TEXT        NULL,
  balance_after         INTEGER     NOT NULL CHECK (balance_after >= 0),
  created_at            TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE (claim_user, claim_mission, claim_period),   -- one award per claim (adjustments have NULLs)
  FOREIGN KEY (claim_user, claim_mission, claim_period)
    REFERENCES mission_claims (user_id, mission_id, period_key) ON DELETE CASCADE,
  CHECK (claim_user IS NULL OR claim_user = user_id)  -- no cross-user ledger rows
);
CREATE INDEX idx_ledger_user ON xp_ledger (user_id, created_at DESC);

CREATE TABLE xp_balance (                          -- row-locked projection (§10)
  user_id    UUID    PRIMARY KEY REFERENCES app_users(id) ON DELETE CASCADE,
  balance    INTEGER NOT NULL DEFAULT 0 CHECK (balance >= 0),
  version    BIGINT  NOT NULL DEFAULT 0,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE content_revisions (                   -- bootstrap pointer (M-2)
  kind     TEXT PRIMARY KEY
    CHECK (kind IN ('activities','missions','quotes','reminder_templates','config')),
  revision INTEGER NOT NULL
);

CREATE TABLE content_payloads (                    -- resolves R-22 for v1: typed JSONB payloads
  kind         TEXT    NOT NULL
    CHECK (kind IN ('activities','missions','quotes','reminder_templates','config')),
  revision     INTEGER NOT NULL,
  locales      TEXT[]  NOT NULL DEFAULT '{en}',   -- R-27 completeness rule applies
  payload      JSONB   NOT NULL,
  published_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  PRIMARY KEY (kind, revision)
);

CREATE TABLE sync_operations (                     -- idempotency store (ST-05)
  user_id        UUID   NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
  operation_id   UUID   NOT NULL,
  op_type        TEXT   NOT NULL,
  schema_version INTEGER NOT NULL CHECK (schema_version >= 1),
  status         TEXT   NOT NULL CHECK (status IN ('applied','rejected')),
  reject_reason  TEXT   NULL,                      -- terminal rejections only
  result         JSONB  NULL,                      -- replay payload (rowVersion/xpDelta/balance)
  created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
  PRIMARY KEY (user_id, operation_id)
);  -- pg_cron prunes > 180 d; retryable rejects roll back (no row)

CREATE TABLE idempotency_keys (                    -- non-sync unsafe writes (ST-05)
  user_id    UUID   NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
  idem_key   UUID   NOT NULL,
  endpoint   TEXT   NOT NULL,
  status     TEXT   NOT NULL CHECK (status IN ('in_progress','completed')),
  response   JSONB  NULL,                         -- stored result for replay
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  completed_at TIMESTAMPTZ NULL,
  PRIMARY KEY (user_id, idem_key)
);  -- in_progress rows older than 10 min are swept; completed pruned > 90 d

CREATE TABLE user_feed_state (                     -- per-user commit-order sequence
  user_id UUID   PRIMARY KEY REFERENCES app_users(id) ON DELETE CASCADE,
  last_seq BIGINT NOT NULL DEFAULT 0 CHECK (last_seq >= 0)
);

CREATE TABLE change_feed (                         -- pull-cursor delta stream (ST-07)
  user_id    UUID   NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
  seq        BIGINT NOT NULL,                     -- assigned under user_feed_state row lock
  kind       TEXT   NOT NULL
    CHECK (kind IN ('focus_session','activity_session','mission_claim_result','preferences','profile','tombstone')),
  payload    JSONB  NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  PRIMARY KEY (user_id, seq)
);
CREATE INDEX idx_feed_user ON change_feed (user_id, seq DESC);  -- pruned > 180 d

CREATE TABLE feedback (
  id                  UUID   PRIMARY KEY,
  user_id             UUID   NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
  message             TEXT   NOT NULL CHECK (char_length(message) BETWEEN 1 AND 2000),
  category            TEXT   NOT NULL DEFAULT 'OTHER' CHECK (category IN ('BUG','IDEA','OTHER')),
  consent_diagnostics BOOLEAN NOT NULL DEFAULT false,
  app_version         TEXT   NOT NULL,             -- auto-captured server-side (§13.2)
  platform            TEXT   NOT NULL,
  locale              TEXT   NOT NULL,
  created_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE export_jobs (
  id            UUID        PRIMARY KEY,
  user_id       UUID        NULL REFERENCES app_users(id) ON DELETE SET NULL,
  status        TEXT        NOT NULL CHECK (status IN ('queued','done','failed','expired')),
  attempts      INTEGER     NOT NULL DEFAULT 0 CHECK (attempts >= 0),
  next_retry_at TIMESTAMPTZ NULL,                  -- swept daily (§22.2)
  requested_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
  completed_at  TIMESTAMPTZ NULL,
  expires_at    TIMESTAMPTZ NULL,                  -- signed URL validity (R-26)
  artifact_path TEXT        NULL,                  -- nudgey-exports bucket object (§12)
  artifact_sha256 TEXT      NULL,
  error         TEXT        NULL
);

CREATE TABLE account_deletion_jobs (
  id            UUID        PRIMARY KEY,
  user_id       UUID        NULL UNIQUE REFERENCES app_users(id) ON DELETE SET NULL,
  firebase_uid  TEXT        NOT NULL UNIQUE,        -- one deletion job per identity
  status        TEXT        NOT NULL
    CHECK (status IN ('pending','purging_db','deleting_firebase','done','failed')),
  attempts      INTEGER     NOT NULL DEFAULT 0 CHECK (attempts >= 0),
  next_retry_at TIMESTAMPTZ NULL,                  -- swept daily (§22.2)
  created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
  terminal_at   TIMESTAMPTZ NULL
);
```

Notes: `xp_ledger` claim-link columns are NULL for balance adjustments and
UNIQUE-guarded for claims (Postgres treats NULLs as distinct — adjustments
unaffected). `xp_balance` is the row-locked serialization point for
`balance_after`. `export_jobs` and `account_deletion_jobs` use
`ON DELETE SET NULL` so job state/artifact cleanup survives user deletion.
Raw `firebase_uid` is stored in `app_users` and the deletion job only; no
other table carries it.
