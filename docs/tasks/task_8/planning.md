# Task 8 — Backend Integration Plan (working document)

Status: **Decision recorded — implementation planning complete.** Backend
technology chosen and architecture documented on 2026-10-29 from an advisory
implementation guide, reviewed and adapted into this repo's plans. Sections
below reflect the adopted design; open points are listed in §14.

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
integer **seconds** for durations, FKs + unique constraints):

| Table | Purpose |
|---|---|
| `app_users` | internal UUID, unique `firebase_uid`, timestamps |
| `user_preferences` | focus defaults, reminders, theme prefs |
| `user_devices` | registration + last-seen |
| `focus_sessions` | start/end, duration, completion status |
| `daily_progress` | per-user daily aggregates, streaks; recomputed transactionally from validated events |
| `mission_definitions` | rules, reward amount, active dates, `revision` (stable ID) |
| `mission_claims` | unique constraint per (user, mission, period) |
| `xp_ledger` | **append-only** XP credits/adjustments; corrections are new entries |
| `content_revisions` | revision numbers for activities, quotes, remote config |
| `sync_operations` | idempotency keys + processed operation results |
| `account_deletion_jobs` | durable async deletion workflow |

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
`{"operationId","type","schemaVersion","occurredAt","payload"}` with types e.g.
`FOCUS_SESSION_COMPLETED`, `ACTIVITY_SESSION_COMPLETED`, `TOMBSTONE`.

Idempotency: unique (user, `operationId`); op result persisted **in the same
transaction** as the domain change; replay of a committed op returns its
previous result; permanent validation errors distinguished from retryable
failures; retries with exponential backoff + jitter. Keep a stable server
sequence as cursor (never client clock).

| Data | Conflict policy |
|---|---|
| Focus/activity sessions | immutable; dedupe by session/operation ID |
| Preferences | last-write-wins with server-recognized versions |
| Mission claims | server-authoritative |
| XP balance | derived exclusively from ledger |
| Content catalogs | server revision, bundled fallback |
| Progress aggregates | recomputed from validated events |

## 6. Identity mapping

`app_users` maps 1:1 to `firebase_uid` (unique). Ktor derives the identity
**only** from the verified bearer token; `userId` in any request body is
ignored for authorization. First authenticated access upserts the profile.
Works with task 7 guest (`isAnonymous`) accounts — same uid partitioning;
deletion workflow must handle Firebase accounts (incl. anonymous) + Postgres
data jointly (§11). Prerequisite note: iOS backend use requires the iOS
Firebase adapter (task 7 scoped Android first).

## 7. Transport + core/network changes

**API contract: `api_inventory.md` v3** — the complete modular contract:
14 cross-cutting standards (ST-01…ST-14: versioning/deprecation, RFC 9457
`problem+json` errors, idempotency keys, ETag concurrency, cursor pagination,
rate limits, tz-aware period keys), five resource modules (M-1 account ·
M-2 content · M-3 sync & progression · M-4 notifications · M-5 ops), the
sync-stream operation model (§4), the error-code registry (§5, mapped to
`AppError`), and a 14-case edge-case ledger (§6: cold start, 401-mid-batch,
duplicate replay, partial batch outcomes, claim races, stale cursors, remote
account deletion, clock drift, schema mismatch, deletion mid-sync,
localization gaps, offline windows, sideloads, update-gate offline).
Conventions unchanged: `/v1` prefix, `Authorization: Bearer <Firebase ID
token>`, camelCase JSON, UTC ISO-8601, no DB/vendor errors leaked. Client
mechanics: auth interceptor via `TokenProvider`, outbox + `SyncCoordinator`
in `core/data` (UI observes repositories/local DB flows, never sync endpoints
directly); OpenAPI 3.1 spec generated from backend routes at Phase 1 becomes
the machine source of truth and drives KMP client generation.

## 8. Security — day one rules

- Never trust `userId` from the body; scope every user-owned record by the
  verified Firebase UID.
- Supabase credentials never leave the server side: Ktor is the **only** path
  to privileged operations; nothing in app BuildConfig, KMP resources, or
  client config.
- DB constraints as a second line of defense (races, duplicates) on top of
  Kotlin validation.
- Transactions for multi-step changes (claims, XP, sync-op records commit
  atomically).
- Payload size and duration sanity checks; rate limits on claims, feedback,
  sync batches.
- Separate dev/prod configuration; no experimental migrations against prod.
- Never trust a decoded JWT payload without verification — use the Firebase
  Admin SDK (Java) `verifyIdToken` (signature, issuer, audience, expiry) in
  the Ktor auth pipeline. Service account JSON supplied as a secure server
  secret only.
- Deletion/export covers Postgres data **and** the Firebase account, with
  retries when one side fails transiently.
- App Check: optional hardening, evaluated post-v1 (attestation ties API to
  genuine app installs).

## 9. Cost (verify numbers from official pages at build time)

| Layer | Free tier | Trigger to pay |
|---|---|---|
| Render (Ktor) | Free instance: ~15 min idle spin-down, ~≤1 min wake, no persistent disk, ~750 h/mo | Always-on instance / scaling / paid plan |
| Supabase (Postgres) | ~500 MB database, small pooler; **no automatic downloadable backups**; free projects pause after inactivity | >500 MB, backups, bigger compute (**Pro $25/mo**) |
| Firebase Auth (Spark) | All sign-in methods free | — |
| Firebase Analytics/Crashlytics (Spark) | Free | — |
| Blaze (Cloud Functions/Cloud Run) | **not needed** by this architecture | only if we later adopt serverless pieces |

No payroll-grade ops burden; single-developer workable.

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
durable job with retries (one side can transiently fail). Export:
`POST /v1/me/export` builds a packaged export from Postgres (parity with
`SqlDelightUserDataManager` shape), delivered via a readable endpoint/signed
artifact; tombstone purge follows the deletion job.

## 12. Implementation phases (post-decision)

| Phase | Content | Exit criterion |
|---|---|---|
| 1. Ktor foundation | dedicated `nudgey-backend` repo/module (guide's project layout), JSON/serialization, routing, validation, structured logging, `PORT`→`0.0.0.0`, `/healthz` + `/readyz`, migrations + pool | boots on Render with green health checks |
| 2. Firebase auth | shared `authenticate()` KMP contract; platform Firebase impls; bearer verification in Ktor; UID extraction; first-access profile upsert; `/v1/me` | valid/invalid/expired token behavior tested; uid scoping proven |
| 3. PostgreSQL | tables per §4 via Flyway/Hikari; connectivity from deployed service | migrations run from CI + Render |
| 4. Offline sync | outbox + idempotent batch push, delta cursor pulls, tombstones, per-op results | retry never duplicates; cursor advances only after applying |
| 5. Missions + XP | server eligibility, transactional claim + append-only ledger, uniqueness | duplicate claim awards once; client reward amounts ignored |
| 6. Server-driven content | activities/quotes/mission defs/reminder templates/config with revisions + bundled fallbacks | catalog serves with `contentRevision`; offline fallback works |
| 7. Account lifecycle | export, deletion (dual-system), feedback | end-to-end tested |
| 8. Hardening | automated tests, backup/restore prod, quotas, logs | launch checklist §13 green |

**First milestone:** authenticated *focus session → Ktor → PostgreSQL → sync
confirmation* round trip (Android first; iOS needs its Firebase adapter).
Build order per guide: foundation → auth → first vertical slice → sync engine
→ missions/XP → content → account lifecycle → hardening.

## 13. Launch checklist (22 checks)

Foundation: Ktor honors `PORT` · healthz+readyz · migrations run · DB reachable
from Render — Authentication: valid token accepted · invalid/expired rejected ·
user A can't touch user B · unauthenticated can't claim — Offline sync:
offline session survives restart · outbox survives process kill · retry never
duplicates · cursor advances only after apply · tombstones/conflicts handled —
Missions/XP: ineligible claims rejected · concurrent duplicate claims award
once · claim+ledger atomic · client-supplied reward amounts ignored — Deploy:
first-request-after-sleep handled · transient DB failures retried bounded ·
secrets absent from logs/repo · DB export+restore tested · account
export/deletion e2e tested.

## 14. Open questions

**Engineering-requirement sweep (34 items, RULED/OPEN each with
phase-gate deadlines): `requirements_gap.md` — that ledger is binding for
the implementation task; the items below are its R-10/R-11/R-12 view.**

- Supabase region + connection mode (Render network is IPv4-only ⇒ **Supabase
  shared pooler session mode** likely; confirm exact URL/user at build).
- Render instance tier at launch vs sleep behavior tuning (paid cold-start
  insurance is cheap insurance post-feedback).
- Backend repo placement: separate repository (recommended for
  deploy/migrations/tests) vs monorepo module.
- Content authoring workflow: insert content via SQL/scripts v1 vs a minimal
  admin console later.
- Own `/v1/content/config` endpoint outsourced to Remote Config later?
- Resolved from open questions: multi-device → yes, sync design §5; social →
  out of scope v1; FCM push → deferred, G3 endpoints designed only; stats
  authorship → server-computed authoritative aggregates (/v1/progress), client
  keeps local fast paths.
