# Task 15 — Backend-Driven Feature Flags, Updates & Admin Dashboard (instruction record)

Date: 2026-11-20 · Status: **Backlog — spec reviewed 20 Nov 2026, not scheduled**
Backlog ID: **E-12** · P1 · Effort: **L (3–5 d, likely 5–7 after review)** · Area: flags/ops · Pairs with: F-07, B-08/F-09, X-10 (absorbs), M-03, H-10 (touches)
Backlog: [`../BACKLOG.md`](../BACKLOG.md)

## Objective

Make every remote capability — feature toggles, soft/force updates, maintenance mode — controllable from a web dashboard by authorized admins, without an app release. Ships: versioned flag/update config model + admin API, admin roles (Firebase claims + DB table), a `website/admin` dashboard, FCM flag-change propagation, and a documented add-a-flag workflow scoped to app-side flag-dependent feature handling.

## Canonical documents

| Document | Contents |
|---|---|
| This file | Scope, review findings, decision ledger + amendments, ground truth, phase plan P0–P5, acceptance criteria, test matrix, risks, open questions |
| (on start) `planning.md` | DB schema DDL, admin API contract (OpenAPI-ish), dashboard route map, flag registry payload, FCM ping payload |

## Review findings (2026-11-20)

The flag engine and config pipeline were re-read end-to-end. Most of the original plan holds; four assumptions were wrong and three gaps change the work estimate.

### Verified as built

| Area | Evidence |
|---|---|
| Typed flag contract | `Feature` enum, 13 keys, all `defaultValue = true` (`core/featureflags/.../Feature.kt`) |
| Evaluation engine | `DefaultFeatureFlags`: local override → remote rule → enum default; allowlist → prerequisites → deterministic rollout (`anonymousId + key` hash bucket) |
| Local persistence | SharedPreferences (Android) / NSUserDefaults (iOS); cached rules, overrides, stable anonymous ID |
| Debug overrides | Developer tools dialog is gated by `AppEnvironment(BuildConfig.DEBUG)` — release builds cannot override (`AppModules.kt:107`, `SettingsViewModel.debugTools`) |
| Engine tests | 8 host tests: defaults, remote disable, override precedence, failed prerequisite, allowlist, rollout 0/100, offline cache fallback, prerequisite cycles |
| Wire + provider | `GET /v1/content/config` → `{revision, flags, thresholds, latestAppVersion, updatePolicy}` + ETag; `ApiFeatureFlagProvider` maps `flags` onto the enum; legacy aliases `sync.enable` / `backend.enable` still mapped |
| Backend storage | Flyway `content_payloads` + `content_revisions`; config seeded at revision 2 by `V4__config_feature_flags.sql`; `ContentService.config()` returns revision + payload + ETag |
| Update policy | `BackendUpdatePolicyRepository` parses `updatePolicy.android` and caches it; `UpdateGate` blocks below `minSupportedVersion`, soft-prompts below `softPromptVersion` once per version; offline cache prevents bypass |
| Auth | `AuthPrincipal` = uid/email/emailVerified/displayName/isAnonymous — **no roles**; service-account Admin SDK and public-key verifiers exist; dev mode is blocked in production; `firebase-admin` is already a backend dependency |
| FCM plumbing | Device tokens + topics stored in `user_devices`; app subscribes to `announcements`, `reminders`, `missions`; backend `PushSender` + `NotificationService` exist but server-side delivery is still unverified (FEAT-05) |
| Dashboard host | `website/` is Next.js 16.4.6 / React 19.3; **no `/admin` route and no `firebase` npm dependency** |

### Corrections to the original spec

1. **Config is already versioned.** `content_payloads(kind, revision, payload)` + `content_revisions` are immutable revisions with a pointer. D-07's "replacing today's single JSON blob" is wrong; the task is to add **lifecycle states, environment, publishing, rollback and audit on top of the existing revision model**.
2. **Polling is not sync-driven.** `FeatureFlags.refresh()` runs at startup and on `ON_RESUME`, throttled to 60 s (`NudgeyApp.kt:178-193`, `REMOTE_REFRESH_MIN_INTERVAL_MS = 60_000`). There is no sync-triggered refresh.
3. **ETag is server-only.** The backend emits and honours `If-None-Match` (`ContentRoutes.kt`), but `NudgeyApi.config()` never sends it, so every refresh downloads the full payload.
4. **The wire carries booleans only.** `ContentConfigDto.flags` is `Map<String, Boolean>`, and `ApiFeatureFlagProvider` constructs `FeatureFlagRule(key, enabled)` with rollout 100 and no allowlist/prerequisites. The engine supports richer rules, but **they cannot be set remotely today**.
5. **`killSwitches` is dead payload.** `V4__config_feature_flags.sql` includes a `killSwitches` object, but `ContentConfigDto` has no such field and `Json { ignoreUnknownKeys = true }` silently drops it.
6. **Data-only FCM pings are dropped.** `NudgeyMessagingService.onMessageReceived` returns unless `notification.title/body` or `data["title"]/["body"]` exist (`app/.../push/NudgeyMessagingService.kt:28-37`). A `{type: "config_changed"}` ping needs a handler branch added **before** that check, and `PushSender` only builds notification messages.
7. **No CORS configuration exists.** The backend has no CORS plugin; a dashboard on the website origin calling `nudgey.onrender.com` with an `Authorization` header will be blocked by the browser.
8. **The app does not send its version or platform** on `/content/config`; there is no registry and no min/max-version evaluation.

### Gaps that change the plan

- **No admin identity path:** no roles in `AuthPrincipal`, no `requireAdmin`, no admin DB table, no bootstrap script.
- **No config lifecycle:** revisions are immutable but there is no draft/published/superseded state, author, notes, audit, or transactional publish/rollback.
- **No maintenance mode:** nothing in the app or config payload blocks the app with a message.
- **No registry:** the backend has no machine-readable list of flag keys per app version, so the dashboard cannot warn about publishing keys an installed build doesn't understand.
- **Dashboard needs Firebase auth + CORS:** the website has no Firebase SDK, and the API has no origin allowlist.

## Decisions (locked 2026-11-20, owner-approved in chat)

| ID | Gist |
|---|---|
| D-01 | Dashboard lives in the existing Next.js website as an `/admin` section (shared deps, one deploy) |
| D-02 | Admin roles: Firebase custom claim `role: admin` enforced server-side (`AuthPrincipal.roles` + `requireAdmin`) **and** a DB `admin_roles` table managed through the admin API; grants sync claims via the Admin SDK |
| D-03 | First admin bootstrap: one-time script (`scripts/bootstrap_admin.sh`) + console fallback |
| D-04 | Flag propagation: existing startup/sync polling + ETag stays; a **FCM data ping** on publish gives near-real-time kill switches |
| D-05 | Maintenance mode is in scope: config entry (message + optional version allowlist) → blocking in-app screen, admin-visible state |
| D-06 | History: every publish creates a version; dashboard can diff and roll back to any published config; audit log for all admin mutations |
| D-07 | Config model: versioned documents (`config_versions`: draft → published → superseded) replacing today's single JSON blob; wire format stays backward-compatible (`flags: Map<String,Boolean>` + legacy aliases) so existing app builds keep working |
| D-08 | Flag definition: key + enabled + env + min/max app version + rollout % (+ segments reserved, **deferred**) — the existing app `FeatureFlagRule` already evaluates rollout deterministically per user |
| D-09 | Update policy model extends the existing one (minSupported/softPrompt/latest/storeUrl/releaseNotes) with per-env values; `UpdateGate` UI unchanged unless a policy field demands it |
| D-10 | Registry: backend exposes the flag registry (keys shipped per app version); the dashboard renders unknown keys with a "create flag" affordance |
| D-11 | Add-a-flag workflow: enum entry in `Feature.kt` → registry auto-discovery → single entry-point gate in app code → conventions doc (default-on UI, default-off risky/network, QA override tag, localized "flag off" states) |
| D-12 | App flag handling pattern (scoped): entry-point gate only, enum-default fallback, offline last-known snapshot, debug overrides, unknown keys ignored; kill-switch propagation through D-04 |
| D-13 | First real consumer of the workflow: `feature.theme.packs` gates the dynamic theme-pack downloader (task_14 / E-11) so it rolls out/back without a release |
| D-14 | Play In-App Updates (M-05) stays out of this task; the update-policy model leaves a seam for it |

### Review amendments (supersede the rows above where they conflict)

| ID | Amendment |
|---|---|
| **A-01** (supersedes D-04) | Keep startup/resume polling (60 s throttle). Add **client ETag caching** (`If-None-Match` → 304) because the server already supports it. Add an **FCM data-only** `{type: "config_changed", revision}` ping: backend `PushSender` needs a data-message method; app handler must check `data["type"]` before requiring title/body. Use the already-subscribed `announcements` topic for shipped builds and add a dedicated `config` topic for new builds. Ping failure must never block publish; clients still poll. |
| **A-02** (supersedes D-07) | Do not replace the config store. Keep `content_payloads` + `content_revisions`; add `config_versions` metadata (state, env, author, notes, timestamps) referencing a payload revision. Publish is one transaction: insert payload → bump revision → mark previous published superseded → write metadata + audit. Rollback republishes an old payload as a new revision; history is never mutated. Keep `revision`, ETag, `flags` map and legacy aliases for old builds. |
| **A-03** (supersedes D-08) | The wire must grow a backward-compatible `rules` array: `{key, enabled, rollout, allowlist, prerequisites, minVersion, maxVersion}`. Keep `flags` as shorthand (bool wins only when no rule exists for the key). App sends `X-App-Version` and `X-App-Platform`; client applies min/max version bounds. Allowlist means **force-on** and bypasses prerequisites by design (matches current engine tests). Anonymous IDs are **per install**, not per account; reinstall re-buckets. |
| **A-04** (supersedes D-10) | Registry is version-aware. Add `flag_registry(key, platform, description, introduced_in, removed_in, owner, updated_at)` and use the app version header. Dashboard warns when publishing a key not present in the minimum-supported version; old builds ignore unknown keys (already true because `ApiFeatureFlagProvider` filters to the enum). |
| **A-05** (new) | Dashboard auth: add `firebase` (JS SDK) to `website`, use `NEXT_PUBLIC_FIREBASE_*`; sign in with Firebase, send the ID token to the admin API, call `getIdToken(true)` after role changes. Backend adds a CORS allowlist for the website origin + `Authorization`, and admin routes verify with `checkRevoked = true` + `requireAdmin`. Admin routes must hard-fail when `AUTH_DEV_MODE` is on. |
| **A-06** (new) | Maintenance semantics: precedence **maintenance > forced update > soft update**. Fail-open when no cached state exists; honour a cached enabled state until its TTL expires; admin can set message + optional min-version allowlist + optional expiry. Blocking screen links to support + update. Scheduled windows are deferred. |
| **A-07** (new) | Cache correctness: `DefaultFeatureFlags.refresh()` only replaces cached rules when the server returns a non-empty list. Make the cache **revision-aware**: persist the rule-set revision and replace even with an empty set when the revision advances. Prevents zombie rules after a config cleanup. |
| **A-08** (new) | `killSwitches` is unused. Fold it into `flags` (recommended) and keep it in the payload for old builds until the next schema version; do not build a second switch mechanism. |
| **A-09** (new) | Developer tools are debug-only; add a "copy anonymous ID" action there so admins can build allowlists without reading logcat. Release builds keep no override path (by design). |
| **A-10** (new) | `Feature.THEMES` description is stale ("Forest / White / Dark"); the app ships System, Forest, Ocean, White, Dark. Update it when touching `Feature.kt`. |

## Ground truth (verified 2026-11-20)

- **Already built:** typed `Feature` enum + reactive `FeatureFlags` (rules, rollout %, allowlist, prerequisites, local overrides, local store) in `core/featureflags`; `ApiFeatureFlagProvider` maps `/v1/content/config.flags` onto the enum; `UpdateGate` force/soft dialogs with offline cache (`BackendUpdatePolicyRepository`); backend serves config from DB payloads with revision + ETag (`ContentService.config`, `ContentRoutes`); Firebase token verification yields `AuthPrincipal` — **no roles**; Firebase Admin SDK is a backend dependency; FCM token/topic registration and `PushSender` exist.
- **Missing:** admin role concept + `requireAdmin` + bootstrap; admin API; dashboard UI; config lifecycle + audit; client ETag caching; data-only FCM ping + handler; maintenance mode; registry; rule-rich wire format; version/platform headers; CORS; documented flag workflow; client revision-aware cache.

## Scope adjustments from the review

1. **Environment tabs are deferred until staging exists (OPS-02).** There is one deployed backend and debug builds point at production. Keep an `env` column in the schema so a migration is not needed later, but ship the dashboard against a single environment now. Do not let a "dev" tab write config that production clients read.
2. **Rule-rich config is the core of the task, not a follow-on.** The dashboard's rollout slider and version ranges are meaningless until the wire carries `rules`. This is P0/P4 work, not P5 polish.
3. **Add CORS + dashboard auth to P2/P3.** Without them the dashboard cannot call the API.
4. **Sequence D-13 with task_14.** `feature.theme.packs` does not exist in the enum yet and task_14 is planning-only. Add the flag (default **off**) when the downloader lands; do not ship a dead toggle that suggests a capability is present.

## Execution protocol (when implementation starts)

### P0 — Model, lifecycle & wire compatibility

- Flyway migration: `config_versions` (revision FK, state, env, author, notes, timestamps), `flag_registry`, `audit_log`, `admin_roles`.
- Seed the current config revision as the first published version (rev 2, env `prod`).
- Extend the payload contract with `rules` (optional) while keeping `flags` + aliases; update `ContentConfigDto` with a nullable `rules` list and ignore unknown keys as today.
- Transactional publish helper (insert payload + bump `content_revisions` + supersede previous + audit) and rollback-as-new-revision.
- **Acceptance:** current app builds decode the new payload unchanged (contract test); a publish/rollback test proves atomicity and monotonic revisions; `/content/config` still returns `flags`, `revision`, ETag; empty `rules` → bool map behaviour unchanged.

### P1 — Admin identity

- Parse `roles` from verified Firebase token claims into `AuthPrincipal`; add `requireAdmin` (403 for missing role).
- `GET/PUT/DELETE /v1/admin/roles` with DB persistence and Admin SDK claim sync; revoked-token check for admin routes.
- `scripts/bootstrap_admin.sh` (idempotent; refuses production unless explicitly confirmed); console fallback documented.
- **Acceptance:** no-role token → 403; admin token → 200; dev mode → 403; revoked token → 401; grant/revoke changes take effect after `getIdToken(true)`; every mutation writes an audit row.

### P2 — Admin API & CORS

- Routes: draft read/write (with `If-Match` revision), publish, rollback, history, audit, registry, role management, maintenance toggle.
- CORS allowlist for the website origin + `Authorization`; preflight test.
- Validation: semver ordering (`min ≤ soft ≤ latest`), rollout 0–100, keys `feature.*`, message length, store URL.
- **Acceptance:** two concurrent publishes → one wins via revision guard, the other gets 409; invalid payloads → 422 with field errors; ETag 304 works; audit rows for every mutation; rate-limit admin routes.

### P3 — Dashboard

- `/admin` route with Firebase email sign-in → role gate → 403 state.
- Flag list/search: env (single for now), enabled, rollout slider, allowlist (paste anonymous IDs), prerequisites, min/max version.
- Update policy form; maintenance form; publish diff review; history + rollback; audit view; registry warnings.
- **Acceptance:** no secret env values in the client bundle; expired token → re-auth prompt; publish diff matches the API preview; rollback restores the exact prior payload; dashboard works at phone/tablet widths.

### P4 — App side

- Version/platform headers on `/content/config`; `If-None-Match` + persisted ETag; 304 handling.
- Map `rules` into `FeatureFlagRule` (rollout/allowlist/prereqs/version bounds); keep bool fallback.
- Revision-aware rule cache (A-07).
- Data-only FCM handler: `type=config_changed` → `featureFlags.refresh()` → no user-visible notification; duplicate/stale pings ignored.
- Maintenance gate with offline TTL and precedence over update dialogs.
- `feature.theme.packs` enum entry + gate when task_14 lands (default off).
- Debug tools: copy anonymous ID.
- **Acceptance:** kill switch reaches a backgrounded app within one ping or one resume; offline start uses cache; maintenance blocks and recovers after the admin clears it; version bounds evaluate correctly (`1.0.0` vs `1.0.1`); old bool-only payloads behave identically.

### P5 — QA, docs & security review

- Tests per the matrix below; wire-compat fixture from the current release.
- Docs: flag guide, dashboard runbook, bootstrap + rollback drill, audit retention.
- Security review: token verification, CORS, rate limits, no admin in dev mode, secret handling, audit coverage.
- **Acceptance:** CI green on Android + backend + website; runbook tested once end-to-end against the staging/dev setup (when available); no P0/P1 findings.

## Data model direction

```text
admin_roles(uid PK, role, granted_by, granted_at, revoked_at)
config_versions(id PK, revision FK -> content_payloads, env, state, author_uid,
                notes, created_at, published_at, superseded_at)
flag_registry(key, platform, description, introduced_in, removed_in, owner, updated_at)
audit_log(id PK, actor_uid, action, entity, entity_id, before JSONB, after JSONB,
          ip, user_agent, created_at)
```

- `content_payloads` / `content_revisions` remain the payload store.
- Only one `published` row per `(env)` at a time; publish flips states in one transaction.
- Rollback inserts a new revision copied from the target payload; never mutates old rows.

## Wire contract direction

`GET /v1/content/config` (public, unchanged for old builds):

```json
{
  "revision": 3,
  "flags": { "feature.home": true, "sync.enable": true },
  "rules": [
    {
      "key": "feature.theme.packs",
      "enabled": true,
      "rollout": 25,
      "allowlist": ["<anonymous-id>"],
      "prerequisites": ["feature.themes"],
      "minVersion": "1.1.0",
      "maxVersion": null
    }
  ],
  "maintenance": { "enabled": false, "message": "", "minVersion": null, "expiresAt": null },
  "updatePolicy": { "android": { "...": "unchanged" }, "ios": { "...": "unchanged" } }
}
```

Headers from the app: `X-App-Version: 1.1.0`, `X-App-Platform: android`; `If-None-Match: "config-2"`.
Backward compatibility: `flags` stays authoritative for keys without a `rules` entry; unknown keys are ignored.

## Test matrix

| Layer | Tests |
|---|---|
| Engine | rollout boundaries 1/99, determinism across runs, allowlist force-on with failing prerequisite, unknown keys, malformed rule, revision-aware cache, version-bound evaluation |
| Wire | old bool-only payload → identical behaviour; new `rules` payload; missing/extra fields; legacy aliases; ETag 304 |
| Backend | publish atomicity + concurrency 409, rollback-as-new-revision, revision monotonicity, audit rows, role gating (no-role/dev/revoked), CORS preflight, validation 422, rate limit |
| App | maintenance precedence + offline TTL, FCM data-only ping + duplicate/stale, force/soft update boundaries, cache fallback |
| E2E | dashboard publish → app poll/ping → flag flips; kill switch disables a feature; rollback restores it; maintenance on/off |

## Risks

- **Wire-compat regression:** keep `flags` + aliases and add tests against a current-release fixture before touching the payload.
- **Admin surface:** new privileged API; require revoked-token checks, rate limits, audit, no dev-mode admin, and CORS allowlisting. Treat a leaked admin token as a full config compromise.
- **Claims lag:** newly granted admins hold stale tokens until refresh; dashboard must force `getIdToken(true)` and handle 403 without loops.
- **FCM is unverified (FEAT-05):** the ping is an optimization. Polling must remain the correctness path; a failed send must never fail a publish.
- **Single environment + debug builds on production:** env tabs can cause a dev publish to hit real users. Defer tabs until staging (OPS-02); keep the schema ready.
- **Config cache zombies:** revision-aware cache (A-07) prevents removed rules surviving forever.
- **Dashboard dependency:** adding Firebase JS to the website increases the bundle and auth surface; keep the admin route isolated (no shared secret, no service-account key in the browser).
- **Rollout fairness:** anonymous ID is per install, so reinstall re-buckets and account-level consistency is not guaranteed; acceptable for feature rollouts, not for billing-like behavior.

## Open questions

1. **Environment strategy:** single-env now (recommended) vs env tabs before staging exists?
2. **FCM path:** reuse `announcements` for shipped builds + add `config` topic (recommended) vs device fan-out from `user_devices`?
3. **Maintenance offline TTL:** how long should a cached "maintenance on" state be honoured without a successful refresh (recommend 24 h)?
4. **Audit retention:** how long to keep `audit_log` (recommend 24 months) and who can read it?
5. **Unused config fields:** `latestAppVersion` and `releaseNotes` are parsed but unused by the app; expose them in the dashboard only, or remove them from the wire?
6. **Role model:** is one `admin` role enough for launch, or do we need `viewer` / `publisher` split now? (Recommend one role, add later.)

## Out of scope

- Play In-App Updates (M-05) — seam only (D-14).
- Per-user segments / A/B targeting (deferred, A-03).
- Remote config for copy/content payloads (M-02/M-03 territory).
- iOS-specific push/UI (Android-first; iOS keeps polling).
- Rewriting the existing app-side flag engine — it is reused as-is, with the wire/caching additions above.
- Scheduled maintenance windows (deferred from A-06).
