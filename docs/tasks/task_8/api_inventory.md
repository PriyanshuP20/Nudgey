# Task 8 — Nudgey Backend API Contract

Contract version: **v3** · Date: 2026-10-29 · Status: **draft-for-implementation**
Architecture: Ktor on Render · Supabase PostgreSQL source of truth · Firebase
Auth identity (see `planning.md §3`). Offline-first is a product invariant —
every endpoint declares its offline contract.

## 1. How this contract works (modular)

- **§2 Standards (ST-xx)** — reusable, cross-endpoint rules. Referenced by
  endpoints as `ST-05` etc.; never repeated inline.
- **§3 Modules (M-xx)** — resource groups; each endpoint lists only what makes
  it special, everything else inherits the standards.
- **§4 Operation model** — the sync stream's exact semantics (the most
  failure-prone part of the system).
- **§5 Error registry (E-codes)** — stable machine-readable `code`, HTTP
  status, client `AppError` mapping, retryability.
- **§6 Edge-case ledger (CASE-xx)** — every non-happy path thought through
  once, in one place.
- **§7–§11** — update governance (product-confirmed), domain coverage audit,
  SDK-direct list, deferred candidates, resolved decisions.
- **§12–§13** — reference response shapes + **per-endpoint request/response
  schemas** (field-level, grounded in the client's SQLDelight/domain models).
- At implementation, the backend repo publishes an **OpenAPI 3.1 spec**
  generated from routes (source of truth for server *and* KMP client
  generation); this file stays the human-readable contract summary and the
  arbiter of intent.

JSON casing: **camelCase** (matches KMP `kotlinx.serialization` and the
advisory guide). IDs: **UUIDv7** server-side (time-ordered, index-friendly).

## 2. Standards (ST)

| ID | Standard |
|---|---|
| ST-01 **Versioning** | Major version in path (`/v1`). **Additive-only changes** within a major (new optional fields, new endpoints). Removals/renames require a new revision + migration window. Clients must **ignore unknown fields** (both server and client). |
| ST-02 **Deprecation** | Planned removals surface via RFC 8594 `Sunset` + `Deprecation` headers on responses; app-gate enforcement via `X-Min-App-Version` (see §7). |
| ST-03 **Errors** | RFC 9457 `application/problem+json` — `type` (stable URI), `title`, `status`, `detail`, plus extensions `code` (E-code, §5) and `requestId`. Never leak DB/vendor messages or secrets. Guides' earlier `{"error": …}` envelope is superseded by this. |
| ST-04 **Auth** | `Authorization: Bearer <Firebase ID token>` on protected routes. Server verifies signature, issuer, audience, expiry via Firebase Admin SDK; identity is **only** `uid` from the verified token — any body-supplied `userId` is ignored for authorization. `401` ⇒ single-flight token refresh then replay once (ST-05 makes replay safe). |
| ST-05 **Idempotency** | All unsafe writes take `Idempotency-Key: <client UUID>` (persisted with the outbox row client-side; op results stored server-side in `sync_operations`). Replays return the **stored result**, never double-apply. Keys retained for 90 days. |
| ST-06 **Concurrency** | Mutable single resources (`/v1/me/preferences`) support ETag + `If-Match`; mismatch → `412`. Providing the ETag is how LWW is made safe in `planning.md §5`'s conflict table. |
| ST-07 **Pagination** | Cursor-based: opaque `cursor`, `limit` (server clamps, returns applied bound), `nextCursor: null` = end. Cursor encodes a stable **server-sequence** position (never client clock). Cursor reuse after retention window → `410` `E-SYNC-CURSOR-GONE` (re-pull from start). |
| ST-08 **Conditional reads** | Content endpoints honor `If-None-Match` + revision checks → `304 Not Modified` keeps mobile data cheap; freshness first-checked via `GET /v1/bootstrap`. |
| ST-09 **Time & numbers** | Timestamps UTC ISO-8601 (`TIMESTAMPTZ` server-side). Durations = integer **seconds**. XP = non-negative integer `xpDelta`. Client `occurredAt`/`clientEpochMs` are informational; ordering authority is the server clock (clock-drift policy: CASE-08). Weekly/daily period keys (`2026-W44`, epoch day) are computed in the **device-declared IANA tz** registered at `POST /v1/devices`; the server recomputes with the stored tz, not raw client claims. |
| ST-10 **Rate limiting** | Class-based per-uid budgets (sync, claims, feedback). Response headers `X-RateLimit-Limit/Remaining/Reset`; exhaustion → `429` + `Retry-After`. Outbox honors `Retry-After` instead of its regular backoff. Numeric defaults (tunable via config, `requirements_gap.md` R-18): push ≤ 6 batches/min, pull ≤ 30/min, claims ≤ 10/h, feedback ≤ 5/day, export/deletion ≤ 2/day, device (re)register ≤ 6/day. |
| ST-11 **Limits** | Sync batch ≤ 100 ops / ≤ 512 KB (excess → `413`, client chunks). Payload caps per field type (e.g., feedback text ≤ 2000 chars). Session duration sanity window (CASE-08). |
| ST-12 **Request identity & logging** | Clients MAY send `X-Request-Id`; server always echoes `requestId`. Logs redact tokens, emails, free-text bodies; no PII in analytics-style logs. |
| ST-13 **Localization** | Server-localized content ships **in-payload** (`copy: {en: …, hi: …}`, `locales[]` declared per revision); fallback chain deviceLocale → `en`. Compiled `Res.string` remains for app chrome. |
| ST-14 **Success envelope** | Single resources return `{"data": …, "meta": …}`; lists return `{"data": [...] , "meta": {"nextCursor","appliedLimit","revision"}}` — `meta` carries out-of-band info so `data` stays pure. |

## 3. Modules & endpoints

### M-1 Account & identity

| Endpoint | Purpose | Auth | Offline | Inherited standards |
|---|---|---|---|---|
| `GET /v1/me` | Fetch-or-create profile on first verified access | bearer | cache-first | ST-04, ST-14 |
| `PATCH /v1/me/preferences` | Full-object replace of prefs (maps `FocusPreferences`) | bearer | write-behind | ST-05, **ST-06 ETag/If-Match**, ST-09 |
| `POST /v1/devices` | Register device (platform, `appVersion`, `locale`, `timezone`, later FCM) | bearer | interactive-only | ST-09 (tz feeds ST-09 period semantics) |
| `PATCH /v1/devices/{id}` | Rotate FCM token / topics | bearer | interactive-only | — (G3 stage) |
| `POST /v1/me/export` | Start export job → `202 {data:{jobId}}` | bearer | interactive-only | privacy parity §planning-11 |
| `DELETE /v1/me` | Start durable account deletion (Postgres + Firebase account) | bearer | interactive-only | CASE-10, planning §11 |
| `POST /v1/feedback` | Free text (≤2000 chars) + optional diagnostic consent | bearer | write-behind (queued, NC-1) | ST-10, ST-12 |

Account-status flavor: `/v1/me` includes `isGuest`; UI governs upgrade flow.

### M-2 Content (server-driven, revision-gated)

| Endpoint | Purpose | Offline | Notes |
|---|---|---|---|
| `GET /v1/bootstrap` | Revision pointer bundle (activities/missions/quotes/templates/config) | cache-first | One round-trip at launch; empty responses skipped when all revisions match |
| `GET /v1/content/activities` | Activity catalog (id, category, durations, energy, art manifest, localized copy) | cache-first | ST-08; filter params: `category`, `durationBand`, `energy` (server-clamped sets) |
| `GET /v1/content/missions` | Mission **definitions** (rules, rewards, active windows, revision) — supersedes code-defined `MissionId` | cache-first | Server is eligibility authority (M-3 claim) |
| `GET /v1/content/quotes` | Quote pool (tone/weight for rotation) | cache-first | — |
| `GET /v1/content/reminder-templates` | Reminder copy + scheduling windows | cache-first | Client composes local schedules; tz per ST-09. ⚠ server-side scheduling none in v1; **the client-side daily scheduler is not built yet** (`FocusSchedule` enum has no background producer today — see §13.7) |
| `GET /v1/content/config` | Public config: flags, kill switches, thresholds, `updatePolicy`, `minSupportedAppVersion` | cache-first | Powers §7 gates + `planning.md §10` flags |

Content cache design: local content tables/blobs keyed by `contentRevision`;
backend outage ⇒ bundled fallback pack (repositories degrade, app ships the
bundled pack at install).

### M-3 Sync & progression

| Endpoint | Purpose | Offline | Notes |
|---|---|---|---|
| `POST /v1/sync/push` | Batch of queued outbox **operations** | write-behind (NC-2) | §4 semantics; per-op results **not** all-or-nothing |
| `GET /v1/sync/pull` | Delta pull `?cursor=` | cache-first | ST-07; tombstones included; cursor persists **only after** local apply |
| `POST /v1/missions/{missionId}/claim` | Validate + claim | queued confirm | Server-authoritative transaction: eligibility from **server-stored** sessions/progress (never client math), unique (user, mission, period), append-only `xp_ledger` (CASE-05) |
| `GET /v1/rewards/balance` | Server-derived XP balance | cache-first | Optimistic UI allowed, truth = server/ledger |
| `GET /v1/progress` | Authoritative aggregates (daily/weekly, streaks, milestones — recomputed) | cache-first | Client stats remain the offline fast path |
| `GET /v1/sync/outbox-status` | Queue depth/last errors for field debugging | dev-only | — |

### M-4 Notifications (designed now, stage deferred)

**Scoping ruling (grounded 2026-10-29):** notifications are **device-local
end to end v1**. The in-app feed is the `app_notification` SQLDelight table:
REMINDER entries are composed by focus flows, TIP entries by activity
completion (bundle-local copy + `OpenActivity(id)` deep link). The UPDATE
category exists in the feed UI with **no producer** — reserved for the G3
message center. System-tray side: session-state notifications and in-session
break reminders (AlarmManager) — runtime-local, never server-initiated. v1
API surface for notifications ≈ none: history content never leaves the
device (privacy), deletions propagate as `TOMBSTONE` ops (§13.4), read-state
stays per-device (each device's feed is its own). `POST /v1/devices` is the
future FCM anchor.

| Endpoint | Status | Purpose |
|---|---|---|
| `GET /v1/content/reminder-templates` (M-2) | **live contract, but depends on an unbuilt client scheduler** | server-penned reminder copy windows for when it lands |
| (future) `PATCH /v1/devices/{id}/fcm` | designed — G3 | Attach/rotate FCM token; schema §13.7 |
| (future) `POST /v1/notifications/test` | designed — G3, debug builds | Test push to caller; schema §13.7 |
| (future) `GET /v1/notifications` | designed — G3 message center | UPDATE-category announcements; schema §13.7 |
| (future) `POST /v1/notifications/{id}/read` | designed — G3 | Server-side read state for announcements; schema §13.7 |

Delivery (FCM) stays SDK-direct (§9). Precondition note: **no FCM exists in
code today**; the client-side daily-reminder scheduler (`FocusSchedule`
preference) is also unbuilt — only in-session break reminders are live.
Full G3 request/response schemas: **§13.7** — designed now so G3 invents
nothing later.

### M-5 Operations

| Endpoint | Purpose | Auth |
|---|---|---|
| `GET /v1/healthz` | Process liveness (deploy/CI; wake path) | none |
| `GET /v1/readyz` | Dependency readiness incl. DB | none (rate-limited) |

## 4. Operation model (the sync stream)

```json
{
  "operationId": "uuidv7-client-generated",
  "type": "FOCUS_SESSION_COMPLETED",
  "schemaVersion": 1,
  "occurredAt": "2026-10-29T12:30:00Z",
  "occurredAtClientEpochMs": 1761738600000,
  "payload": { "sessionId": "…", "completedEpochDay": 20591,
               "durationSeconds": 1500, "breakSeconds": 300 }
}
```

- Op types v1: `FOCUS_SESSION_COMPLETED`, `ACTIVITY_SESSION_COMPLETED`,
  `PREFERENCES_UPDATED`, `PROFILE_UPDATED`, `TOMBSTONE` (targets three resource
  kinds: focus session / activity / notification-history rows).
  Field-level payloads per type: **§13.4**.
- **Per-op, not batch-atomic:** each op commits in its own transaction with
  its `Idempotency-Key` recorded; the batch response is
  `{"data": {"results": [{"operationId", "status": "applied" | "duplicate" |
  "rejected", "reason": "<E-code if rejected>"}]}}`. Client drops outbox rows
  only on `applied`/`duplicate`; `rejected` is surfaced to diagnostics (and
  diagnostics only — no user-visible error for sync).
- Server validation covers payload shape, schemaVersion, reasonable duration
  bounds, timestamp sanity (CASE-08), and per-user quota. **Server-owned
  values (rewards, streak math, eligibility) are never read from the
  request.**

## 5. Error registry (E-codes)

| Code | HTTP | Client `AppError` | Retryable |
|---|---|---|---|
| `E-VALIDATION` | 400 | `Validation` | no |
| `E-UNAUTHENTICATED` | 401 | auth → refresh path | yes (once) |
| `E-FORBIDDEN` | 403 | `Unknown` (+telemetry) | no |
| `E-NOT-FOUND` | 404 | `UserNotFound`/resource | no |
| `E-CONFLICT` | 409 | **domain-specific** (e.g. claim race) | no |
| `E-PRECONDITION-FAILED` | 412 | stale ETag → re-fetch then retry queue | yes |
| `E-RATE-LIMITED` | 429 | backoff | yes + `Retry-After` |
| `E-PAYLOAD-TOO-LARGE` | 413 | chunk smaller | no |
| `E-UNSUPPORTED-SCHEMA` | 422 | app too old for op schema (see §7) | no |
| `E-SYNC-CURSOR-GONE` | 410 | full re-pull | yes |
| `E-ACCOUNT-GONE` | 410 | remote account deleted → local wipe flow | no |
| `E-INVALID-TOKEN` | 401 | sign-in required | no (unless refresh helps) |
| `E-SERVER-UNAVAILABLE` | 503 | offline-first: queue, keep UI running | yes |
| `E-INTERNAL` | 500 | `Unknown` | yes (bounded) |

## 6. Edge-case ledger (CASE)

| ID | Case | Ruling |
|---|---|---|
| CASE-01 | **Render cold start** first request after sleep (~≤60 s wake) | Client default timeouts accommodate; `503`+`Retry-After` from LB is retryable; UI never blocks on wake (offline-first) |
| CASE-02 | **401 mid-batch** (token expired during push) | ST-04 single-flight refresh, replay the **same** batch — ST-05 dedupe makes replay idempotent |
| CASE-03 | **Duplicate op replay** (retry after timeout where server actually committed) | Stored result returned as `duplicate`; exactly-once effect guaranteed by `sync_operations` constraint |
| CASE-04 | **Partial batch outcomes** | Per-op statuses (§4); batch is *not* transactional across ops — each op is atomic alone |
| CASE-05 | **Mission claim race / double-submit** (two devices, jittered retries) | DB unique (user, mission, period) + ledger insert in one transaction; loser gets prior result, one XP credit total |
| CASE-06 | **Stale/expired pull cursor** (rare long-offline) | `410` `E-SYNC-CURSOR-GONE` → client re-pulls from scratch with upserts (idempotent by sessionId) |
| CASE-07 | **Account deleted remotely**, device offline during it comes back | Any authed call → `410` `E-ACCOUNT-GONE` → client wipes local user tables, forces sign-in; no zombie data resurrection |
| CASE-08 | **Clock drift / device clock wrong** | Server timestamps rule; sessions with `completedAt` > 7 days in the future or > 1 year past are rejected `422` `E-VALIDATION`; interval math is server-side on stored start/end |
| CASE-09 | **Schema/revision mismatch** (content newer than app schema or vice versa) | Clients tolerate unknown fields (ST-01); server ignores unknown payload fields; unknown mission definition ids skipped; `schemaVersion` mismatch on op → `422` `E-UNSUPPORTED-SCHEMA` |
| CASE-10 | **Deletion mid-sync / deletion while a pull is in flight** | Two-system deletion job (planning §11) is the truth; in-flight calls get `401`/`410` and a final sweep tombstones; export job is a snapshot job, cancellable before materialization |
| CASE-11 | **Localization gap** | Chain per ST-13; config-driven kill switch can revert app to bundled content entirely |
| CASE-12 | **Fluid intermittent connectivity** (app runs hours offline) | Outbox ordering stable, attempts bounded with jitter; no sync storms on foreground (foreground schedule + connectivity events + restore hooks) |
| CASE-13 | **Sideloading / no Play services** (Edge for Google sign-in & updates) | Sign-in path via Firebase email or anonymous; update flows hide Play-specific UI; gate falls back to `storeUrl` link |
| CASE-14 | **Force-update gate vs offline** | Offline uses last cached policy; no cached policy ever ⇒ fail-open (never first-run-bricked) — see §7 |
| CASE-15 | **Manual claims have no server evidence** (`manual=true`: `short_break`, `social_free`) | Accepted as user-asserted with per-period uniqueness (1 claim/period) + rate limiting; eligibility for automated missions (`focus_25`, weekly set) is always verified against server-stored session/progress data |

## 7. Update governance (force vs soft)

**Product-owner confirmed (2026-10-29):** force update = non-dismissable dialog
that **blocks all app access** until updated; soft update = dismissible
dialog; app use continues normally after dismissal.

**Policy source:** `GET /v1/content/config` → revision-gated `updatePolicy`
per platform, compared against `BuildConfig.VERSION_NAME` (semver):

```json
"updatePolicy": {
  "android": { "minSupportedVersion": "1.4.0", "softPromptVersion": "1.5.0",
               "latestVersion": "1.6.2", "storeUrl": "…", "releaseNotes": ["…"] },
  "ios": { "…same shape…" }
}
```

- **Force:** `< minSupportedVersion` → blocking gate; **Play In-App Updates
  IMMEDIATE** first (billing-compat fallback: `storeUrl`); offline evaluate
  last cached policy; never-cached ⇒ **fail-open** (never brick a fresh
  install; server outage bricks nobody).
- **Soft:** in `[softPromptVersion, latest)` → dismissible banner, frequency-
  capped (~1/3 days), **never mid-session**; Android Play FLEXIBLE flow.
- **Rollout:** `"rollout": {"1.6.2": 10}` = percentage ramp via the same
  revision pipeline — no redeploy to move thresholds.
- API tripwire: `X-Min-App-Version` + `410` on deprecated-version requests
  feeds the same gate (ST-02).

## 8. Domain coverage audit (2026-10-29)

| Domain surface | API story | Status |
|---|---|---|
| Focus sessions (focus + breaks) | M-3 sync ops | Covered |
| Activity sessions | M-3 sync ops | Covered |
| Mission store + claims | M-2 definitions + M-3 claim/ledger | Covered |
| Progress stats / streaks / milestones | **Derived** — server-recomputed (`daily_progress`, `GET /v1/progress`); never first-class records | Covered |
| Profile + preferences + theme prefs | M-1 + M-3 ops (`PREFERENCES_UPDATED`; theme = bundled assets, prefs data only) | Covered |
| Device identity + locale/tz | `POST /v1/devices` | Covered |
| Notification history | Local-only; deletions via `TOMBSTONE`; read-state per-device; UPDATE category producer-free by design → G3 (§13.7) | Covered (deliberate) |
| Reminder templates → local scheduler | M-2 content | Covered |
| Activity catalog + localized copy + art manifest | M-2 content | Covered |
| Freshness/versioning | `GET /v1/bootstrap` + revisions + `X-Min-App-Version` | Covered |
| Update gates (force/soft) | `updatePolicy` in `/v1/content/config` | Covered |
| Account lifecycle (export/delete) | M-1, dual-system job | Covered |
| Feedback | `POST /v1/feedback` | Covered |
| Ops/health/wake | `healthz`/`readyz`, CASE-01 | Covered |
| Sign-in/session/token refresh | Firebase Auth SDK (direct, task 7); server only verifies | By design |

## 9. SDK-direct (never our REST surface)

Firebase Auth session & refresh · Firebase Analytics funnels · Crashlytics ·
FCM delivery (until G3 adoption) · Play/iOS update flows.

## 10. Deferred candidates (surfaced by 2026-10-29 audit)

1. **Account merge/orphan policy** — anonymous→Google link keeps one uid, but
   switching between distinct identities yields two FUIDs; v1 = orphan policy,
   `POST /v1/account/merge` deferred.
2. **IAP receipt validation** — monetization non-goal until product says.
3. **Feedback attachments** — would need storage + signed uploads; text-only v1.
4. **Announcements / UPDATE-category notifications** — future G3/message center.
5. **Catalog art assets** — binaries app-bundled; signed-CDN endpoint only if
   server-driven art is required.
6. **Help/FAQ/onboarding copy** — bundled v1; content-delivery candidate later.
7. **Certificate pinning** — optional post-v1 hardening; base-URL-per-buildType
   config is the shipped requirement (`requirements_gap.md` R-21).

## 11. Resolved per-endpoint decisions

1. Progress authorship → server-computed authoritative aggregates; local fast
   paths stay.
2. Remote config → own revision-gated `/v1/content/config` (Remote Config
   re-eval deferred).
3. Catalog format → revision-gated payloads, cache tables vs blobs decided at
   build in task 9.
4. Claim observability → `sync_operations` + ledger audit trail.
5. Export → server-side packaging from PostgreSQL.

## 12. Key response shapes (reference)

```json
// GET /v1/me →
{ "data": { "userId": "01911b2e-…", "isGuest": false,
            "displayName": "Alex", "emailVerified": true },
  "meta": { "requestId": "req_…" } }

// GET /v1/sync/pull?cursor=… →
{ "data": { "results": [ {"type":"MISSION_CLAIM_RESULT", …} ],
            "tombstones": [ {"kind":"focus_session","id":"…"} ] },
  "meta": { "nextCursor": "c_71aja…", "revision": 42 } }

// POST /v1/missions/{id}/claim →
{ "data": { "status": "claimed", "xpDelta": 150, "balance": 1520,
            "missionId": "weekly_sessions",
            "periodKey": "2026-W44" },
  "meta": { "requestId": "req_…" } }

// 409 problem+json (claim race) →
{ "type": "https://nudgey.app/errors/claim-conflict",
  "title": "Mission already claimed",
  "status": 409, "code": "E-CONFLICT",
  "detail": "This mission claim was already processed on another device.",
  "requestId": "req_…" }
```

## 13. Per-endpoint request/response schemas

Field-level definitions, **grounded in the client's SQLDelight schema and
domain models** (2026-10-29 codebase sweep: `Focus.sq`, `Breaks.sq`,
`Activities.sq`, `Notifications.sq`, `FocusModels.kt`, `ActivityModels.kt`,
`ActivityCatalog.kt`, `MissionModels.kt` (`MissionId` enum),
`NotificationHistory.kt`, `AuthUser`/`AuthSession`, `UserDataManager`).
Conventions: `data`/`meta` envelope (ST-14), problem+json on error (ST-03),
camelCase. All auth'd endpoints also take ST-04 bearer + ST-05 idempotency
where write.

### 13.1 Client → contract field map (why each payload field exists)

| Client source | Contract field | Rule |
|---|---|---|
| `duration_ms` (Long, all session tables) | `durationSeconds` | `floor(ms/1000)`; committed sessions `≥ 1` |
| `started_at_epoch_ms` / `completed_at_epoch_ms` | `startedAt` / `completedAt` | ISO-8601 UTC (ST-09) |
| `completed_epoch_day` | `completedEpochDay` | **informational**; server recomputes day/period in device tz (ST-09) |
| `focus_completed_session.acknowledged` | — | local UX flag, **never synced** |
| `FocusPreferences` (13 fields) | `preferences` object | same names; exact bounds in §13.2 |
| `MissionId` enum (period, target, rewardXp, manual) | seed for `/v1/content/missions` | §13.4 values must mirror the enum at cutover |
| `Activity` data class (11 fields) | `/v1/content/activities` items | copy → per-locale `copy` (ST-13) |
| `app_notification` (title/description…) | tombstones only | history content never leaves device; audit sync = deletes |
| `AuthUser{id, email, displayName}` | `/v1/me` response | `email` null for guests |
| `ActiveBreakSession` lifecycle | `breakSeconds` in focus op | **nullable** — completed breaks are not separately persisted client-side |

### 13.2 M-1 Account & identity

**GET /v1/me** — request: none beyond bearer.
`data: {userId: uuid, isGuest: bool, email: string?null (null for guests), emailVerified: bool, displayName?: string, createdAt: ISO}`.

**PATCH /v1/me/preferences** — request body: full-replace object (all fields
required; mirrors `FocusPreferences`; client ranges are the same constants):

```
defaultDurationMinutes        int  1..180 (default 25)
keepMeInFocus                 bool
shortBreakMinutes             int  1..30  (default 5)
longBreakIntervalSessions     int  1..10  (default 2)
autoStartBreak                bool  (default true)
focusSound                    enum FOREST|RAIN|OCEAN|NONE
showMotivationalQuotes        bool
ambientAnimation              bool
screenStayAwake               bool
autoStartScheduledSession     bool  (default false)
schedule                      enum OFF|DAILY|WEEKDAYS
endSessionOnAppExit           bool
dailyGoalSessions             int  1..12  (default 4)
```

Out-of-bounds/unknown enum ⇒ `400 E-VALIDATION`; unknown *fields* → `422
E-VALIDATION` (additive-only ST-01 means the server accepts **known
supersets**, and this version's server knows exactly these 13).
Headers: optional `If-Match` (ST-06). Offline edits queue as
`PREFERENCES_UPDATED` (§13.6) — same object, same validation.
Response: `data: {preferences: {…13 fields…}, updatedAt: ISO}`, `meta.etag`.

**POST /v1/devices** — request:
`{clientId: uuid (client-generated install id, required), platform: "android"|"ios", appVersion: semver, locale: BCP-47, timezone: IANA, deviceModel?: string}`.
Upsert by (uid, clientId) ⇒ idempotent re-registration. Response `data:
{deviceId: uuid, firstSeenAt, lastSeenAt}`. `timezone` here grounds ST-09
period-key math (CLAIM/progress derive `periodKey` from it).

**PATCH /v1/devices/{id}** — (G3 stage) `{fcmToken?: string, topics?: string[]}`.

**POST /v1/me/export** — request: none. Response `202 data: {jobId}`. Poll
`GET /v1/me/export/{jobId}` → `{status: queued|done|failed, downloadUrl?}`
(signed URL, 24 h expiry). Export JSON shape matches `UserDataManager`
portable document.

**DELETE /v1/me** — request: `{reason?: string ≤500}` (optional,
free-text, redacted from logs). Response `202 data: {jobId}` — durable
dual-system job (planning §11); once complete, any authed call → `410
E-ACCOUNT-GONE` (CASE-07).

**POST /v1/feedback** — request:
`{message: string 1..2000 (required), category: enum BUG|IDEA|OTHER (default OTHER), consentDiagnostics: bool (default false)}`.
Server auto-attaches `appVersion`, `platform`, `locale` from the device row —
never client-supplied inline. Response `202 data: {feedbackId}`. Feedback
rate-limit class (ST-10).

### 13.3 M-2 Content (revision-gated; all GETs honor ST-08 `If-None-Match` → 304)

**GET /v1/bootstrap** — request: none. Response:
`data: {revisions: {activities: int, missions: int, quotes: int, reminderTemplates: int, config: int}, serverTime: ISO}`.
Client fetches only endpoints whose cached revision mismatches.

**GET /v1/content/activities** (`?category&energy&durationBand`, server-clamped sets)
Response `data: {revision, items: []}`; item:

```
id             string (slug, stable)
category       MOVE|CREATE|UNWIND|LEARN|CONNECT      ← enum
durationMinutes int                                   ← min/max clamped server-side
energy         LOW|MEDIUM|HIGH
bestTime       ANY_TIME|MORNING|EVENING
popularity     int
addedOrder     int                                   ← determines stable catalog order
copy           {<locale>: {title, shortDescription, whyItHelps, steps:[{title, body}], tips:[string]}}
art            {ref: string (bundled asset key), fallback?: any}   ← binaries stay app-bundled (deferred #5)
```

**GET /v1/content/missions** — response item:

```
id        string slug — seeded from MissionId enum (cutover par §13.4)
period    DAILY|WEEKLY|SPECIAL
target    int
rewardXp  int
manual    bool        ← drives claim UX (user-confirm before claim request)
sortKey   int
copy      {<locale>: {title, description}}
```

Seed values (must mirror `MissionId` enum at migration): `focus_25`
(daily, 1, 50), `short_break` (daily, 1, 20, manual), `social_free` (daily,
1, 30, manual), `weekly_sessions` (weekly, 5, 150), `weekly_streak` (weekly,
3, 100), `weekly_focus_time` (weekly, 120, 120), `seven_day_challenge`
(special, 7, 500). Display visuals (`MissionCopy`/`MissionVisual`) stay
client-bundled v1.

**GET /v1/content/quotes** — response item: `{id, copy: {<locale>: text}, author?: string, tone?: string, weight: int}` (weight drives rotation).

**GET /v1/content/reminder-templates** — response item:
`{id, copy: {<locale>: {title, body}}, scheduling: {kind: fixed|interval, windowStartHour?: int, windowEndHour?: int, spacingHours?: int}}` — no server-side scheduling v1. ⚠ Honest status: the **client-side scheduler consuming these is not built yet** (`FocusSchedule` OFF/DAILY/WEEKDAYS + `autoStartScheduledSession` exist as preferences with no background producer; only in-session break reminders run today via AlarmManager). This endpoint is future-proofing, not a v1 dependency.

**GET /v1/content/config** — response:
`data: {revision, flags: {<key>: bool|number|string}, killSwitches: {<key>: bool}, thresholds: {<key>: number}, latestAppVersion: semver, updatePolicy: {android: {…§7…}, ios: {…§7…}}}`.
Map keys server-owned; clients ignore unknown keys (ST-01).

### 13.4 M-3 Sync & progression

**POST /v1/sync/push** — request: `{operations: [Op], deviceTimezone?: IANA-tz-string}`
(tz snapshot grounds day/period attribution — `requirements_gap.md` R-03;
server refreshes the registered device tz, last-write-wins, ST-09);
≤ 100 ops, ≤ 512 KB
(ST-11). Op shape per §4; payload per type:

| Op `type` | Payload fields |
|---|---|
| `FOCUS_SESSION_COMPLETED` | `sessionId (uuid, required), startedAt, completedAt, durationSeconds (≥1), completedEpochDay?, breakSeconds?` |
| `ACTIVITY_SESSION_COMPLETED` | `sessionId, activityId (foreign ref to catalog), startedAt, completedAt, durationSeconds, completedEpochDay?` |
| `PREFERENCES_UPDATED` | `preferences ({…13 fields…}), updatedAt` |
| `PROFILE_UPDATED` | `displayName` |
| `TOMBSTONE` | `kind: focus_session|activity_session|notification, targetId (uuid), deletedAt` |

Validation → `400 E-VALIDATION` (shape/bounds), `422 E-UNSUPPORTED-SCHEMA`
(schemaVersion), duration sanity ≤ 24 h, timestamp sanity CASE-08.
Response: `data: {results: [{operationId, status: applied|duplicate|rejected, reason?: E-code}]}` — per-op, never batch-atomic (CASE-04).

**GET /v1/sync/pull** (`?cursor&limit≤50`, ST-07) — response:
`data: {results: [entry], tombstones: [{kind, targetId, deletedAt, seq}]}`;
entry (discriminated):

```
{type: MISSION_CLAIM_RESULT, seq, missionId, periodKey, status: claimed|rejected, reason?, xpDelta?, balance?, claimedAt}
{type: PREFERENCES,          seq, preferences, updatedAt}
{type: PROFILE,              seq, displayName}
```

`meta: {nextCursor: ?string, appliedLimit: int}` — cursor persisted only
after local apply; stale → `410 E-SYNC-CURSOR-GONE` (CASE-06).

**POST /v1/missions/{missionId}/claim** — path `missionId` = stable slug;
**no periodKey in request** (server computes it in the registered device tz —
ST-09 anti-trust rule). Request body: `{}`. Response:

```
data: {status: claimed | already_claimed | rejected,
       reason?: domain reason E-code,         // when rejected
       xpDelta?: int,                         // definition's rewardXp, only when claimed/newly
       balance: int,                          // ledger state post-op
       missionId, periodKey}
```

Race loser gets `already_claimed` + original `xpDelta` visible (CASE-05).
`manual` missions accept user-asserted claims (CASE-15); automated missions
verify eligibility from server-stored sessions (claim → 50 xp for ≥1 session
today ⇒ derived from synced ops).

**GET /v1/rewards/balance** — response: `data: {xpBalance: int, ledgerVersion: long}`.
Level/progression math stays client-side (`nextLevelXp = 100` pattern in
`MissionsUiState`); server never ships level.

**GET /v1/progress** — response (mirrors `FocusStats` + `ActivityStats` +
`MissionProgress`, server-truthed):

```
data: {
  focus:   {sessionsToday: int, minutesToday: int, streakDays: int},
  activity:{completedToday: int, streakDays: int},
  weekly:  {sessions: int, focusMinutes: int},
  missions:[{missionId, periodKey, current: int, target: int, completed: bool}]
}
```

### 13.5 M-5 Operations

**GET /v1/healthz** → `200 {"status":"ok"}` (no auth).
**GET /v1/readyz** → `200 {"status":"ready","checks":{"database":"ok"}}` |
`503 {"checks":{"database":"down"}}` (rate-limited).

### 13.6 Schema-evolution rule for this section

Payload field lists above are **schemaVersion 1**. Additive fields = new
optional members, `schemaVersion` stays; a breaking change = `schemaVersion`
2 with the server accepting both for one deprecation window, then `422
E-UNSUPPORTED-SCHEMA` for v1 senders past the window (forces app update via
§7 — which is why the gate and the schema window ship together).

### 13.7 G3 notification endpoints (designed, stage-deferred)

Status: **designed only** — excluded from the v1 build; recorded so the G3
stage invents nothing. Codebase preconditions to clear first: no FCM
integration exists in code today; Play-services availability matters
(CASE-13 sideload caveat); the client-side daily-reminder scheduler is
unbuilt (see §13.3 warning).

**PATCH /v1/devices/{id}/fcm** — request:
`{fcmToken: string (required), topics?: string[] (allowlist, server-clamped)}`.
Idempotent upsert on `(deviceId)`; rotating = re-attach. Response:
`data: {deviceId: uuid, fcmUpdatedAt: ISO}`. Errors: `404 E-NOT-FOUND` if the
device isn't the caller's, `400 E-VALIDATION` for unknown topics.

**POST /v1/notifications/test** — request: `{}`. Debug builds only (server
rejects otherwise, `403 E-FORBIDDEN`). Response: `202 data: {messageId}`.

**GET /v1/notifications** — server announcements (UPDATE category / message
center). Cursor pagination (ST-07): `?cursor&limit≤50`. Response item:

```
id           uuid
category     UPDATE|TIP                       ← maps to the existing feed enum
copy         {<locale>: {title, body}}        ← ST-13, English fallback
action       {type: deeplink kind, target?: string}
             types mirror NotificationAction: focus | progress | activity_landing | activity(id target) | none
publishedAt  ISO
expiresAt?   ISO (feed stops surfacing past it)
```

Cached, revision-free (feed items are time-based, not catalog data) — client
keeps `GET /v1/sync/pull`-independent fetch; `401` handling per ST-04.

**POST /v1/notifications/{id}/read** — request: `{}`. Response:
`202 data: {readAt: ISO}`. Server-side read state for announcements only —
the **local feed** (`app_notification`) keeps per-device read state untouched
(§M-4 ruling).

Delivery semantics: FCM carries the *tap-to-fetch* trigger; content comes
from these endpoints; the app must render nothing privacy-sensitive in the
tray payload itself (consistent with the redaction rules of ST-12).
