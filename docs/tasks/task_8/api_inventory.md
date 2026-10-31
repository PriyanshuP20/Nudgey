# Task 8 — Nudgey Backend API Contract

Contract version: **v4** · Date: 2026-10-31 · Status: **implementation-ready after review**

> **Normative review corrections (2026-10-31).** This v4 contract supersedes
> v3:
> - All API instants are **Unix epoch milliseconds (UTC)** with an
>   `...EpochMillis` field name. Clients convert to local time; the server
>   stores `TIMESTAMPTZ`. ISO-8601 strings are no longer part of the wire format.
> - Preferences have **one write path**: the `PREFERENCES_UPDATED` outbox op
>   with `baseRowVersion`. The direct `PATCH /v1/me/preferences` is removed;
>   `GET /v1/me/preferences` is added for bootstrap and conflict recovery.
> - Session ops carry their own IANA `timezone`; timezone is not taken from a
>   batch-wide field.
> - Sync cursors are per-user commit-order sequences (`user_feed_state`), not a
>   global `BIGSERIAL`.
> - Session history is pulled across devices; `change_feed` supports
>   `focus_session`, `activity_session`, `mission_claim_result`, `preferences`,
>   `profile`, and `tombstone`.
> - `MISSION_CLAIM` is an outbox operation for offline claims; the synchronous
>   claim endpoint accepts the same payload/idempotency semantics.
> - Notification history never syncs; there is no notification tombstone.
> - `clientId` is the canonical device identifier; responses do not invent a
>   second UUID.
> - Unknown JSON fields are ignored; unknown enum values are rejected.
> - Deletion/export are durably tracked; deletion has its own status endpoint
>   and a deletion-pending auth error. Job rows do not cascade away with the
>   user. The status route stays pollable, and the write block covers every
>   non-`done` state (including terminal `failed`).
> - Push results are terminal or retryable; retryable rejects do not persist a
>   result row, so the same `operationId` remains usable. Non-sync writes use
>   a dedicated `idempotency_keys` replay store.
> - Export is a **composed archive**: server-owned data plus device-only data
>   (active sessions, break state, favorites, notifications, local preference
>   snapshot; theme once `ThemeStore` export wiring lands), not byte-identical
>   database export.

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
| ST-01 **Versioning** | Major version in path (`/v1`). **Additive-only changes** within a major (new optional fields, new endpoints). Removals/renames require a new revision + migration window. Clients and server **ignore unknown object fields**; unknown enum values are rejected unless the schemaVersion window explicitly allows them. |
| ST-02 **Deprecation** | Planned removals surface via RFC 8594 `Sunset` + `Deprecation` headers on responses; app-gate enforcement via `X-Min-App-Version` (see §7). |
| ST-03 **Errors** | RFC 9457 `application/problem+json` — `type` (stable URI), `title`, `status`, `detail`, plus extensions `code` (E-code, §5) and `requestId`. Never leak DB/vendor messages or secrets. Guides' earlier `{"error": …}` envelope is superseded by this. |
| ST-04 **Auth** | `Authorization: Bearer <Firebase ID token>` on protected routes. Server verifies signature, issuer, audience, expiry via Firebase Admin SDK; identity is **only** `uid` from the verified token — any body-supplied `userId` is ignored for authorization. `401` ⇒ single-flight token refresh then replay once (ST-05 makes replay safe). |
| ST-05 **Idempotency** | Sync writes use the operation's `operationId` as the idempotency key, stored in `sync_operations` and persisted with the outbox row client-side. Non-sync unsafe writes (`export`, `delete`, `feedback`, synchronous claim) use `Idempotency-Key: <client UUID>` (fresh per logical write), stored in `idempotency_keys`; replays return the stored result, never double-apply. Sync operation results are retained **180 days** (aligned with feed/cursor window); non-sync idempotency keys **90 days**, stale `in_progress` rows swept after 10 minutes. A duplicate that arrives while the first request is still `in_progress` returns `409 E-CONFLICT` + `Retry-After`. |
| ST-06 **Resource versioning** | Mutable single resources expose a monotonic `rowVersion`/ETag. Preferences writes carry `baseRowVersion` in `PREFERENCES_UPDATED`; a mismatch returns a rejected op with `E-PREFERENCE-VERSION` (412 semantics, retryable) and the client re-fetches `GET /v1/me/preferences` before retrying. There is no direct preference PATCH/PUT shortcut. |
| ST-07 **Pagination** | Cursor-based: opaque `cursor`, `limit` (server clamps, returns applied bound), `nextCursor: null` = end. For `/v1/sync/pull` the cursor encodes a **per-user commit-order sequence** (never a global sequence or client clock); other list endpoints use their own opaque cursor. Sync cursors expire after the **180-day** feed window; because tombstones share that retention, any valid cursor is guaranteed to see every tombstone committed after it. Cursor reuse after expiry → `410` `E-SYNC-CURSOR-GONE`: the client re-pulls the retained window as a baseline (upserts by `sessionId`), keeps older local rows as device history, and obtains full older history from the export archive. |
| ST-08 **Conditional reads** | Content endpoints honor `If-None-Match` + revision checks → `304 Not Modified` keeps mobile data cheap; freshness first-checked via `GET /v1/bootstrap`. |
| ST-09 **Time & numbers** | All API instants are **Unix epoch milliseconds UTC** and end in `EpochMillis` (e.g. `completedAtEpochMillis`). The client converts to local time; the server stores `TIMESTAMPTZ`. Days are `epochDay` integers; durations are integer **seconds**; XP is a non-negative integer. Session ops carry their own IANA `timezone` at completion; the server recomputes attribution day and period keys from that timezone. Weekly keys are ISO-8601 weeks (Monday start) in the session/claim timezone; daily keys are `YYYY-MM-DD`; special keys are the definition's active window. Client-supplied instants are sanity-checked (CASE-08) and drive attribution/period keys; server commit timestamps and the feed sequence remain the ordering/audit authority. |
| ST-10 **Rate limiting** | Class-based per-uid budgets (sync, claims, feedback). Response headers `X-RateLimit-Limit/Remaining/Reset`; exhaustion → `429` + `Retry-After`. Outbox honors `Retry-After` instead of its regular backoff. Numeric defaults (tunable via config, `requirements_gap.md` R-18): push ≤ 6 batches/min, pull ≤ 30/min, progress ≤ 30/min, general reads ≤ 120/min, claims ≤ 10/h, feedback ≤ 5/day, export/deletion ≤ 2/day, device (re)register ≤ 6/day. |
| ST-11 **Limits** | Sync batch ≤ 100 ops / ≤ 512 KB (excess → `413`, client chunks). Payload caps per field type (e.g., feedback text ≤ 2000 chars). Session duration sanity window (CASE-08). |
| ST-12 **Request identity & logging** | Clients MAY send `X-Request-Id`; server always echoes `requestId`. Logs redact tokens, emails, free-text bodies; no PII in analytics-style logs. |
| ST-13 **Localization** | Server-localized content ships **in-payload** (`copy: {en: …, hi: …}`, `locales[]` declared per revision); fallback chain deviceLocale → `en`. Compiled `Res.string` remains for app chrome. |
| ST-14 **Success envelope** | Single resources return `{"data": …, "meta": …}`; lists return `{"data": [...] , "meta": {"nextCursor","appliedLimit","revision"}}` — `meta` carries out-of-band info so `data` stays pure. |

## 3. Modules & endpoints

### M-1 Account & identity

| Endpoint | Purpose | Auth | Offline | Inherited standards |
|---|---|---|---|---|
| `GET /v1/me` | Fetch-or-create profile on first verified access | bearer | cache-first | ST-04, ST-14 |
| `GET /v1/me/preferences` | Fetch preferences + `rowVersion` (ETag) | bearer | cache-first | ST-04, ST-06, ST-08 |
| `POST /v1/devices` | Register device (platform, `appVersion`, `locale`, `timezone`, later FCM) | bearer | interactive-only | ST-09 (tz feeds period semantics) |
| `PATCH /v1/devices/{clientId}` | Update FCM token/topics (G3; schema §13.7) | bearer | interactive-only | ST-04 (idempotent update) |
| `POST /v1/me/export` | Start export job → `202 {data:{jobId}}` | bearer | interactive-only | ST-05, privacy parity §planning-11 |
| `GET /v1/me/export/{jobId}` | Poll export job / signed artifact | bearer | interactive-only | ST-05, R-26 |
| `DELETE /v1/me` | Start durable account deletion (Postgres + Firebase account) | bearer | interactive-only | ST-05, CASE-10, planning §11 |
| `GET /v1/me/deletion/{jobId}` | Poll deletion job / terminal status | bearer | interactive-only | R-26, CASE-10 |
| `POST /v1/feedback` | Free text (≤2000 chars) + optional diagnostic consent | bearer | write-behind (queued, NC-1) | ST-05, ST-10, ST-12 |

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

Content cache design: local SQLDelight content tables keyed by
`contentRevision` (R-22); backend outage ⇒ bundled fallback pack
(repositories degrade, app ships the bundled pack at install).

### M-3 Sync & progression

| Endpoint | Purpose | Offline | Notes |
|---|---|---|---|
| `POST /v1/sync/push` | Batch of queued outbox **operations** | write-behind (NC-2) | §4 semantics; per-op results **not** all-or-nothing |
| `GET /v1/sync/pull` | Delta pull `?cursor=` | cache-first | ST-07; tombstones included; cursor persists **only after** local apply |
| `POST /v1/missions/{missionId}/claim` | Validate + claim | queued confirm | Server-authoritative transaction: eligibility from **server-stored** sessions/progress (never client math), unique (user, mission, period), append-only `xp_ledger` (CASE-05) |
| `GET /v1/rewards/balance` | Server-derived XP balance | cache-first | Optimistic UI allowed, truth = server/ledger |
| `GET /v1/progress?timezone=IANA` | Authoritative aggregates (daily/weekly, streaks, milestones — recomputed) | cache-first | Client stats remain the offline fast path; timezone scopes "today"/week keys (fallback: registered device tz, then UTC) |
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
device (privacy), there are **no notification tombstones**, read-state
stays per-device (each device's feed is its own). `POST /v1/devices` is the
future FCM anchor.

| Endpoint | Status | Purpose |
|---|---|---|
| `GET /v1/content/reminder-templates` (M-2) | **live contract, but depends on an unbuilt client scheduler** | server-penned reminder copy windows for when it lands |
| `PATCH /v1/devices/{clientId}` | implemented — G3 | Attach/rotate FCM token + topics; schema §13.7 |
| `POST /v1/notifications/test` | implemented — G3, dev builds | Test push; returns 503 until FCM service account is configured |
| `GET /v1/notifications` | implemented — G3 message center | UPDATE/TIP announcements with cursor + read state |
| `POST /v1/notifications/{id}/read` | implemented — G3 | Server-side read state for announcements |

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
  "occurredAtEpochMillis": 1761738600000,
  "payload": { "sessionId": "…", "completedEpochDay": 20591,
               "startedAtEpochMillis": 1761737100000,
               "completedAtEpochMillis": 1761738600000,
               "timezone": "Asia/Kolkata",
               "durationSeconds": 1500, "breakSeconds": 300 }
}
```

- Op types v1: `FOCUS_SESSION_COMPLETED`, `ACTIVITY_SESSION_COMPLETED`,
  `MISSION_CLAIM`, `PREFERENCES_UPDATED`, `PROFILE_UPDATED`, `TOMBSTONE`
  (targets focus/activity session rows only — notification history never syncs).
  Field-level payloads per type: **§13.4**.
- Each session op carries the IANA `timezone` at completion. The server uses
  that op-level timezone (not a batch-wide value) for `completedEpochDay` and
  period attribution.
- `MISSION_CLAIM` is the offline/queued claim path; the op envelope's
  `occurredAtEpochMillis` is the claim instant and the payload carries
  `missionId` + `timezone`. `POST /v1/missions/{missionId}/claim` is the
  synchronous equivalent with `{occurredAtEpochMillis, timezone}` and
  `Idempotency-Key`. Both execute the same transactional service with the
  same inputs.
- **Per-op, not batch-atomic:** each op commits (or rolls back) in its own
  transaction. The batch response is
  `{"data": {"results": [{"operationId", "status": "applied" | "duplicate" |
  "rejected", "reason": "<E-code if rejected>", "retryable": bool,
  "rowVersion"?: long, "xpDelta"?: int, "balance"?: int}]}}`. `rowVersion` is
  returned for an applied `PREFERENCES_UPDATED`; `xpDelta`/`balance` for an
  applied `MISSION_CLAIM`.
- **Terminal vs retryable outcomes.** Only terminal outcomes get a
  `sync_operations` row: `applied`, or a **permanent** rejection
  (`E-VALIDATION`, `E-UNSUPPORTED-SCHEMA`, unknown activity, timestamp
  sanity). A **retryable** rejection (`E-PREFERENCE-VERSION`, mission
  evidence not yet present in this batch, transient domain conflict) has no
  domain effect and **keeps no terminal row**, so the client may retry the
  same `operationId` after correcting the cause.
- Client handling: drop/archive only on `applied` or `duplicate` (a replay of
  a prior applied op). `rejected` + `retryable=true` ⇒ keep the outbox row and
  retry after re-fetch/next pull. `rejected` + `retryable=false` ⇒ move
  straight to the local dead-letter/diagnostics table; never retry forever or
  block the queue. Sync errors are diagnostics-only — never user-visible.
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
| `E-CONFLICT` | 409 | **domain-specific**; claim races resolve to `already_claimed` (CASE-05), not 409 | no |
| `E-PREFERENCE-VERSION` | 412 | preferences version conflict; re-fetch and retry | yes |
| `E-RATE-LIMITED` | 429 | backoff | yes + `Retry-After` |
| `E-PAYLOAD-TOO-LARGE` | 413 | chunk smaller | no |
| `E-UNSUPPORTED-SCHEMA` | 422 | app too old for op schema (see §7) | no |
| `E-SYNC-CURSOR-GONE` | 410 | re-pull retained window as baseline | yes |
| `E-ACCOUNT-GONE` | 410 | remote account deleted → local wipe flow | no |
| `E-ACCOUNT-DELETION-PENDING` | 403 | deletion in progress; keep local data, stop writes | no |
| `E-INVALID-TOKEN` | 401 | sign-in required | no (unless refresh helps) |
| `E-SERVER-UNAVAILABLE` | 503 | offline-first: queue, keep UI running | yes |
| `E-INTERNAL` | 500 | `Unknown` | yes (bounded) |

Op-level E-codes are delivered inside the sync push `results` array with HTTP
`200`; the status shown is the semantic equivalent, not a whole-request
response. `E-MISSION-NOT-ELIGIBLE` is a terminal op reason (409 semantics);
the pre-evidence variant is `retryable=true` and uses the same reason.

## 6. Edge-case ledger (CASE)

| ID | Case | Ruling |
|---|---|---|
| CASE-01 | **Render cold start** first request after sleep (~≤60 s wake) | Sync requests use a 90 s request / 60 s connect timeout (separate from the 30 s non-sync default); `503`+`Retry-After` from LB is retryable; UI never blocks on wake (offline-first) |
| CASE-02 | **401 mid-batch** (token expired during push) | ST-04 single-flight refresh, replay the **same** batch — ST-05 dedupe makes replay idempotent |
| CASE-03 | **Duplicate op replay** (retry after timeout where server actually committed) | Stored terminal result returned: prior `applied` ⇒ `duplicate`; prior permanent rejection ⇒ `rejected` with `retryable=false`. Exactly-once effect guaranteed by `sync_operations` constraint |
| CASE-04 | **Partial batch outcomes** | Per-op statuses + `retryable` flag (§4); batch is *not* transactional across ops — each op is atomic alone |
| CASE-05 | **Mission claim race / double-submit** (two devices, jittered retries) | DB unique (user, mission, period) + ledger insert in one transaction; loser gets prior result, one XP credit total |
| CASE-06 | **Stale/expired pull cursor** (rare long-offline) | `410` `E-SYNC-CURSOR-GONE` → client re-pulls the retained 180-day window with upserts (idempotent by sessionId), keeps older local rows, and uses export for full older history. A cursor is valid only while all tombstones after it are retained (same 180-day window) |
| CASE-07 | **Account deleted remotely**, device offline during it comes back | Any authed call except the deletion-status route → `410` `E-ACCOUNT-GONE` → client wipes local user tables, forces sign-in; no zombie data resurrection |
| CASE-08 | **Clock drift / device clock wrong** | Client instants are validated: sessions/claims with `...EpochMillis` > 7 days in the future or > 1 year past are rejected as terminal ops (`E-VALIDATION`, `retryable=false`). Accepted instants drive attribution/period keys; server commit timestamps/sequence remain the ordering authority; interval math is server-side on stored start/end |
| CASE-09 | **Schema/revision mismatch** (content newer than app schema or vice versa) | Clients tolerate unknown fields (ST-01); server ignores unknown payload fields; unknown mission definition ids skipped; op `schemaVersion` mismatch → terminal `E-UNSUPPORTED-SCHEMA` (`retryable=false`), forcing the app-update gate |
| CASE-10 | **Deletion mid-sync / deletion while a pull is in flight** | Two-system deletion job (planning §11) is the truth; new authed calls get `403 E-ACCOUNT-DELETION-PENDING` in any non-`done` state, completed deletion gets `410 E-ACCOUNT-GONE` (status route exempt so polling works); export job is a snapshot job, cancellable before materialization; final sweep tombstones |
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
| Profile + preferences | M-1 + M-3 ops (`GET`/`PREFERENCES_UPDATED` with `baseRowVersion`, `PROFILE_UPDATED`) | Covered |
| Theme + locale UI preferences | Client-local v1 (DataStore); **not synced**. Theme is included in the composed device-only export once `ThemeStore` wiring lands; locale is device display state only | Deliberate |
| Device identity + locale/tz | `POST /v1/devices` by `clientId` | Covered |
| Notification history | Local-only; **no tombstones, no server table**; read-state per-device; UPDATE category producer-free by design → G3 (§13.7) | Covered (deliberate) |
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
3. Catalog format → revision-gated payloads cached in SQLDelight content
   tables with indexed fields (R-22), not an opaque blob.
4. Claim observability → `sync_operations` + ledger audit trail.
5. Export → server-side packaging from PostgreSQL plus device-only
   composition in the app.

## 12. Key response shapes (reference)

```json
// GET /v1/me →
{ "data": { "userId": "01911b2e-…", "isGuest": false, "email": null,
            "emailVerified": true, "displayName": "Alex",
            "createdAtEpochMillis": 1761738600000 },
  "meta": { "requestId": "req_…" } }

// GET /v1/sync/pull?cursor=… →
{ "data": { "results": [ {"type":"FOCUS_SESSION", "seq": 42, …} ],
            "tombstones": [ {"kind":"focus_session", "targetId":"…",
                             "deletedAtEpochMillis": 1761738600000,
                             "seq": 41} ] },
  "meta": { "nextCursor": "71", "appliedLimit": 50,
            "retentionFloorEpochMillis": 1759645800000,
            "schemaVersion": 1 } }

// POST /v1/missions/{id}/claim →
{ "data": { "status": "claimed", "xpDelta": 150, "balance": 1520,
            "missionId": "weekly_sessions",
            "periodKey": "2026-W44" },
  "meta": { "requestId": "req_…" } }

// 422 problem+json (unsupported op schema) →
{ "type": "https://nudgey.app/errors/unsupported-schema",
  "title": "Unsupported schema version",
  "status": 422, "code": "E-UNSUPPORTED-SCHEMA",
  "detail": "Operation schemaVersion 0 is no longer accepted.",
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
| `started_at_epoch_ms` / `completed_at_epoch_ms` | `startedAtEpochMillis` / `completedAtEpochMillis` | Unix epoch milliseconds UTC (ST-09); client converts |
| `completed_epoch_day` | `completedEpochDay` | **informational**; server recomputes day/period from op timezone (ST-09) |
| `focus_completed_session.acknowledged` | — | local UX flag, **never synced** |
| `FocusPreferences` (13 fields) | `preferences` object | same names; exact bounds in §13.2 |
| `MissionId` enum (period, target, rewardXp, manual) | seed for `/v1/content/missions` | §13.4 values must mirror the enum at cutover |
| `Activity` data class (11 fields) | `/v1/content/activities` items | copy → per-locale `copy` (ST-13) |
| `app_notification` (title/description…) | — | history content never leaves device; **no tombstones/server table** |
| `AuthUser{id, email, displayName}` | `/v1/me` response | `email` from verified token; null for guests |
| `ActiveBreakSession` lifecycle | `breakSeconds` in focus op | **nullable** — completed breaks are not separately persisted client-side |

### 13.2 M-1 Account & identity

**GET /v1/me** — request: none beyond bearer.
`data: {userId: uuid, isGuest: bool, email: string?null (from verified token; null for guests), emailVerified: bool, displayName?: string, createdAtEpochMillis: long}`.

**GET /v1/me/preferences** — cache-first; creates the default row on first
access. Response `data: {preferences: {…13 fields…}, rowVersion: long}`,
`meta.etag`. ETag is for conditional reads only; writes are outbox-only.

**PREFERENCES_UPDATED** — the single preference write path. Payload:
`{preferences: {…13 fields…}, baseRowVersion: long?}`. `baseRowVersion` is
the last server row version the client applied (null only when no server row
exists; the server creates row version 1). The server applies
compare-and-swap; a mismatch returns a rejected op with
`E-PREFERENCE-VERSION` (`412` semantics, `retryable=true`), and the client
re-fetches `GET /v1/me/preferences` before retrying. The client keeps **at most one
`PREFERENCES_UPDATED` op in flight**; the next op's `baseRowVersion` is the
`rowVersion` returned by the prior applied result or feed entry. Unknown enum
values are rejected; unknown object fields are ignored per ST-01. There is
**no direct PATCH/PUT** preference endpoint.

The 13 fields and bounds (mirror `FocusPreferences`):

```
defaultDurationMinutes        int  1..180 (default 25)
keepMeInFocus                 bool
shortBreakMinutes             int  1..30  (default 5)
longBreakIntervalSessions     int  1..10  (default 2)
autoStartBreak                bool  (default true)
focusSound                    enum FOREST|RAIN|OCEAN|NONE   ← reserved v1 (UI hidden)
showMotivationalQuotes        bool
ambientAnimation              bool
screenStayAwake               bool
autoStartScheduledSession     bool  (default false)          ← reserved v1 (scheduler unbuilt)
schedule                      enum OFF|DAILY|WEEKDAYS       ← reserved v1
endSessionOnAppExit           bool                           ← reserved v1 (UI hidden)
dailyGoalSessions             int  1..12  (default 4)
```

`focusSound`, `autoStartScheduledSession`, `schedule`, and
`endSessionOnAppExit` are retained for field parity but are not user-editable
in v1; they remain reserved until their client features return. Theme/locale
UI preferences are client-local and intentionally not synced.

**POST /v1/devices** — request:
`{clientId: uuid (client-generated install id, required), platform: "android"|"ios", appVersion: semver ≤32, locale: BCP-47 ≤35, timezone: IANA ≤64, deviceModel?: string ≤100}`.
Upsert by (uid, clientId) ⇒ idempotent re-registration. Response `data:
{clientId: uuid, firstSeenAtEpochMillis: long, lastSeenAtEpochMillis: long}`.
`clientId` is the canonical device identifier everywhere, including
`PATCH /v1/devices/{clientId}`. `timezone` is a hint; each session op carries
its own authoritative timezone.

**PATCH /v1/devices/{clientId}** — (G3 stage) `{fcmToken?: string, topics?: string[]}` (at least one present); detailed schema in §13.7.

**POST /v1/me/export** — request: none. Requires `Idempotency-Key`.
Response `202 data: {jobId}`; a repeated key returns the same job. Poll
`GET /v1/me/export/{jobId}` → `{status: queued|done|failed|expired,
downloadUrl?, expiresAtEpochMillis?}` (signed URL, 24 h expiry). The job must
belong to the caller (404 otherwise). The server artifact is a
JSON document of server-owned data: profile, preferences, devices (without
FCM tokens), completed focus/activity sessions within the raw-retention window,
progress, claims, full ledger, and feedback. The app
combines it with its device-only export document (active sessions, break
state, favorites, notifications, local preference snapshot; theme read from
`ThemeStore` once the local export wiring is added) into one downloadable
archive. This is **parity by composition**, not byte-identical database
export.

**DELETE /v1/me** — request: `{reason?: string ≤500}` (optional,
free-text, redacted from logs). Requires `Idempotency-Key`. Response `202
data: {jobId}`; a repeated request with the same key returns the same job, and
an existing pending job is returned instead of creating a second one.
**Delete gate:** while a job is in any non-`done` state
(`pending`/`purging_db`/`deleting_firebase`/`failed`), every authed route
**except the deletion-status route** returns `403 E-ACCOUNT-DELETION-PENDING`;
after `done`, every route except the deletion-status route returns
`410 E-ACCOUNT-GONE` (CASE-07). `failed` is terminal after the retry budget
and keeps the write block in place until an operator resolves it — a partial
purge never re-opens writes. The status route stays pollable so the client can
observe terminal state before wiping local data.
Poll `GET /v1/me/deletion/{jobId}` →
`{status: pending|purging_db|deleting_firebase|done|failed,
requestedAtEpochMillis, completedAtEpochMillis?, error?}`. Ownership is
resolved by `user_id` before purge and by the verified token's `firebase_uid`
after purge; the job must belong to the caller (404 otherwise). Deletion is
durable across both systems; job rows do not cascade with the account.

**POST /v1/feedback** — request:
`{message: string 1..2000 (required), category: enum BUG|IDEA|OTHER (default OTHER), consentDiagnostics: bool (default false)}`.
Requires `Idempotency-Key`; a replay returns the stored `feedbackId`. Server
auto-attaches `appVersion`, `platform`, `locale` from the caller's device row
— never client-supplied inline; if no device row exists, return `400
E-VALIDATION` (register the device first). Response `202 data: {feedbackId}`.
Feedback rate-limit class (ST-10).

### 13.3 M-2 Content (revision-gated; all GETs honor ST-08 `If-None-Match` → 304)

**GET /v1/bootstrap** — request: none. Response:
`data: {revisions: {activities: int, missions: int, quotes: int, reminderTemplates: int, config: int}, serverTimeEpochMillis: long}`.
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
activeFromEpochDay? int (SPECIAL only)  ← inclusive
activeToEpochDay?   int (SPECIAL only)  ← inclusive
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

**POST /v1/sync/push** — request: `{operations: [Op]}` (no batch-wide
timezone), ≤ 100 ops, ≤ 512 KB (ST-11). Op shape per §4; payload per type:

| Op `type` | Payload fields |
|---|---|
| `FOCUS_SESSION_COMPLETED` | `sessionId (uuid, required), startedAtEpochMillis, completedAtEpochMillis, timezone (IANA), durationSeconds (≥1), completedEpochDay?, breakSeconds? (≤ durationSeconds)` |
| `ACTIVITY_SESSION_COMPLETED` | `sessionId, activityId (validated against active catalog), startedAtEpochMillis, completedAtEpochMillis, timezone (IANA), durationSeconds, completedEpochDay?` |
| `MISSION_CLAIM` | `missionId (slug), timezone (IANA)`; claim instant = op envelope `occurredAtEpochMillis` |
| `PREFERENCES_UPDATED` | `preferences ({…13 fields…}), baseRowVersion: long?` |
| `PROFILE_UPDATED` | `displayName: string?` (1..80 after trim; `null` clears) |
| `TOMBSTONE` | `kind: focus_session|activity_session, targetId (uuid), deletedAtEpochMillis` |

Request-level failures (malformed JSON, >100 ops / >512 KB, missing auth) are
HTTP `400`/`413`/`401` and apply to the whole request. **Op-level** problems
are returned inside `results`, never as a whole-batch `4xx`: shape/bounds/
unknown activity or `schemaVersion` ⇒ `rejected` + `retryable=false`;
preference CAS mismatch ⇒ `rejected` + `E-PREFERENCE-VERSION` +
`retryable=true`; duration sanity ≤ 24 h and timestamp sanity CASE-08 ⇒
terminal validation rejection. Ops are applied in array order; clients put
prerequisite session ops before a dependent `MISSION_CLAIM`. A claim that
arrives before its evidence is `retryable=true`; a claim evaluated after the
batch's session ops and still ineligible is `retryable=false` (terminal
`E-MISSION-NOT-ELIGIBLE`). Response:
`data: {results: [{operationId, status: applied|duplicate|rejected, reason?:
E-code, retryable: bool, rowVersion?: long, xpDelta?: int, balance?: int}]}`
— per-op, never batch-atomic (CASE-04). Terminal
rejections set `retryable=false` and are stored; retryable rejections set
`retryable=true` and are not stored, so the same `operationId` remains
retryable. Session `TOMBSTONE`s recompute progress but **do not claw back
awarded XP**; a mission claim stays terminal for its period (unique guard
prevents a replacement claim).

**GET /v1/sync/pull** (`?cursor&limit≤50`, ST-07) — response:
`data: {results: [entry], tombstones: [{kind, targetId, deletedAtEpochMillis, seq}]}`;
entry (discriminated):

```
{type: FOCUS_SESSION,    seq, session: {sessionId, startedAtEpochMillis, completedAtEpochMillis,
                                         timezone, durationSeconds, completedEpochDay, breakSeconds?}}
{type: ACTIVITY_SESSION, seq, session: {sessionId, activityId, startedAtEpochMillis,
                                         completedAtEpochMillis, timezone, durationSeconds, completedEpochDay}}
{type: MISSION_CLAIM_RESULT, seq, missionId, periodKey, status: claimed|rejected,
                              reason?, xpDelta?, balance?, claimedAtEpochMillis}
{type: PREFERENCES,      seq, preferences, rowVersion}
{type: PROFILE,          seq, displayName: string?}
```

`meta: {nextCursor: ?string, appliedLimit: int, retentionFloorEpochMillis:
long, schemaVersion: int}` — cursor is a **per-user commit-order sequence**
persisted only after local apply; `retentionFloorEpochMillis` is the oldest
feed instant still retained; `schemaVersion` versions the entry shape. Within
a response, `results` are ascending by `seq`; apply them first, then
`tombstones` in ascending `seq` (a tombstone wins for its target), and only
then persist the cursor. Pull application never clobbers local unsynced edits:
if the outbox holds a `PREFERENCES_UPDATED`/`PROFILE_UPDATED`, keep local
values, record the server rowVersion, and let push/CAS resolve. Stale →
`410 E-SYNC-CURSOR-GONE` (CASE-06). Feed retention is 180 days: a stale cursor
re-pulls the retained window; session
history older than retention is available through the export archive, not
incremental pull. Session entries let a second device rebuild recent history;
idempotent upsert is by `sessionId`.

**POST /v1/missions/{missionId}/claim** — path `missionId` = stable slug.
Requires `Idempotency-Key`; a replay returns the stored claim result. Request body:
`{occurredAtEpochMillis, timezone (IANA)}`. No `periodKey` is accepted; the
server computes it from the claim instant + timezone, applies the CASE-08
timestamp sanity window, and validates eligibility from server-stored sessions.
The `MISSION_CLAIM` outbox op is the offline equivalent and executes the same
transactional service. Response:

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

**GET /v1/rewards/balance** — response: `data: {xpBalance: int, balanceVersion: long}`.
Level/progression math stays client-side (`nextLevelXp = 100` pattern in
`MissionsUiState`); server never ships level.

**GET /v1/progress?timezone=IANA** — response (mirrors `FocusStats` +
`ActivityStats` + `MissionProgress`, server-truthed). `timezone` scopes
`epochDay`, `weeklyPeriodKey`, streaks, and mission periods; when omitted the
server uses the registered device timezone hint, then UTC.

```
data: {
  timezone: string, epochDay: int, weeklyPeriodKey: string,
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

**POST /internal/jobs/run** — token-guarded maintenance (not part of the public
OpenAPI, never called by the app). Bearer `INTERNAL_JOBS_TOKEN`; runs the
prune/expiry jobs and resumes durable export/deletion jobs. Response is a
per-job summary JSON.

### 13.6 Schema-evolution rule for this section

Payload field lists above are **schemaVersion 1**. Additive fields = new
optional members, `schemaVersion` stays; a breaking change = `schemaVersion`
2 with the server accepting both for one deprecation window, then a terminal
`E-UNSUPPORTED-SCHEMA` op rejection for v1 senders past the window (forces app
update via §7 — which is why the gate and the schema window ship together).

### 13.7 G3 notification endpoints (implemented server-side)

Status: **implemented ahead of the G3 client stage.** The server routes are
live and the announcement store/read state exists. Actual FCM delivery for
`POST /v1/notifications/test` returns `503 E-SERVER-UNAVAILABLE` until a
Firebase service account is configured. The Android client still has no FCM
integration or daily-reminder scheduler (see §13.3); these endpoints are ready
for that work.

**PATCH /v1/devices/{clientId}** — request:
`{fcmToken?: string, topics?: string[] (allowlist: announcements, reminders,
missions)}` — at least one field required. Topics are stored on the device row.
Idempotent upsert on `(clientId)`; rotating = re-attach. Response:
`data: {clientId: uuid, fcmUpdatedAtEpochMillis: long}`. Errors: `404 E-NOT-FOUND` if the
device isn't the caller's, `400 E-VALIDATION` for unknown topics.

**POST /v1/notifications/test** — request: `{}`. Debug builds only (server
rejects otherwise, `403 E-FORBIDDEN`). Response: `202 data: {messageId}`.

**GET /v1/notifications** — server announcements (UPDATE/TIP message center).
Auth required; cursor pagination (`?cursor&limit≤50`, newest first). Response
`data: {items:[…]}`; `meta.nextCursor` is opaque. Response item:

```
id           uuid
category     UPDATE|TIP                       ← maps to the existing feed enum
copy         {<locale>: {title, body}}        ← ST-13, English fallback
action       {type: deeplink kind, target?: string}
             types mirror NotificationAction: focus | progress | activity_landing | activity(id target) | none
publishedAtEpochMillis  long
expiresAtEpochMillis?   long (feed stops surfacing past it)
```

Cached, revision-free (feed items are time-based, not catalog data) — client
keeps `GET /v1/sync/pull`-independent fetch; `401` handling per ST-04.

**POST /v1/notifications/{id}/read** — request: `{}`. Response:
`202 data: {readAtEpochMillis: long}`. Server-side read state for announcements
only — the **local feed** (`app_notification`) keeps per-device read state
untouched (§M-4 ruling).

Delivery semantics: FCM carries the *tap-to-fetch* trigger; content comes
from these endpoints; the app must render nothing privacy-sensitive in the
tray payload itself (consistent with the redaction rules of ST-12).
