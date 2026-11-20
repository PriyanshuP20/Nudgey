# Task 15 — Remote Config Platform, Admin Dashboard & Update Management (instruction record)

Date: 2026-11-20 · Status: **Backlog — v2 scope locked, implementation not started**
Backlog ID: **E-12** · P1 · Effort: **XL (30–40 dev-days)** · Area: flags/ops · Pairs with: F-07, B-08/F-09, X-10 (absorbs), M-03, H-10 (touches), M-05 (absorbs)
Backlog: [`../BACKLOG.md`](../BACKLOG.md)

**Canonical documents**

| Document | Contents |
|---|---|
| This file | Scope, locked decisions, requirements, eligibility rules, DoD |
| [implementation_plan.md](implementation_plan.md) | Phased dev plan, work packages, estimates, dependencies, test matrix, checkpoints |
| [feature_inventory.md](feature_inventory.md) | Feature inventory and coverage baseline (Phase 0 working document) |
| [progress.md](progress.md) | Build progress and evidence by phase |

## 1. Objective

Make every **eligible** app capability remotely controllable through one typed, versioned, auditable configuration platform:

- Admin dashboard → backend publish → Android evaluation → runtime behavior → verification/rollback.
- Feature availability, typed parameters, rollouts, allowlists, prerequisites, kill switches.
- Force/soft update policy with Play in-app updates and a store fallback.
- Maintenance mode with server-side enforcement.
- Config delivery that is reliable offline, versioned, ETagged, and revision-aware.

Reuse the existing flag engine and `content_payloads` / `content_revisions` / Flyway. Do not introduce a competing config source.

## 2. Locked decisions (v2, 20 Nov 2026)

| ID | Decision |
|---|---|
| S-01 | **Kill switches are in scope** and are first-class: a server kill switch cannot be bypassed by local/debug overrides. |
| S-02 | **Update policy is in scope** with `versionCode` enforcement, force/soft switches, title/message, destination, reminder intervals, channels, history and rollback. |
| S-03 | **Play in-app updates are in scope**: immediate for force, flexible for soft, with a store-URL fallback and a fake provider for tests. |
| S-04 | **Maintenance mode is in scope**: screen, message, ETA, retry, history, and backend enforcement. |
| S-05 | **Dashboard is fully functional**: overview, typed parameter editor, update and maintenance pages, history/diff/rollback, real backend data. |
| S-06 | **Single `admin` role** for launch. Least-privilege splitting (`viewer`/`editor`/`publisher`) is deferred, but authorization is enforced server-side. |
| S-07 | **Precedence:** mandatory update → maintenance → kill switch → debug override → remote rule → default. Soft update prompt comes after feature evaluation. |
| S-08 | **Typed values** are supported: `BOOL`, `INT`, `LONG`, `DOUBLE`, `STRING`, `ENUM`, `STRING_LIST`, `JSON` (validated, size-capped escape hatch). |
| S-09 | **Single environment** for now. The schema reserves `env` so staging can be added without a migration. No env tabs in the dashboard until staging exists (OPS-02). |
| S-10 | **Production DB is read-only for development.** All migrations and destructive tests run against local Postgres or a staging branch. |
| S-11 | **Version identity:** `versionCode` drives enforcement; `versionName` is display/release-notes metadata. |
| S-12 | **Server-side enforcement** covers force update and maintenance, but only for requests that carry version headers. Shipped 1.0.0 builds are client-gated only. |
| S-13 | **Copy localization:** server-supplied update/maintenance text is a per-locale map with an app-localized fallback. |
| S-14 | **FCM refresh is a data-only message**; it never carries the config payload and never requires notification permission. Polling remains the correctness path. |
| S-15 | **Audit retention:** 24 months by default; every admin mutation is logged with actor, before/after, and request metadata. |
| S-16 | **No client flags for security:** auth/authorization, account deletion, privacy consent, legal/age gates, data integrity and accessibility user preferences are never remotely gated. |

Inherited from the v1 review (now requirements): client ETag/304, revision-aware cache, empty-config cache clearing, data-only FCM handler, version/platform headers, CORS, registry, dashboard auth, maintenance/update offline semantics, and no production writes.

## 3. Eligibility

A feature is **eligible** if all are true:

1. Runtime behavior can safely vary between users/builds.
2. It is not an authorization, security, privacy-consent, legal, or data-integrity control.
3. It has a safe default that preserves current behavior.
4. It can be evaluated without a server round-trip per use.
5. It has an owner and an expected lifecycle.

Group related controls; **do not** create a flag per UI component. Every flag/parameter must be registered, typed, documented, and covered by a test that proves it changes behavior.

## 4. Requirements

### 4.1 Config model & evaluation

- Typed registry: `Feature` (availability) + `FeatureParam<T>` (values) with key, type, default, constraints, description, owner, introduced/removed versions, platform.
- Rules: `enabled`, `killSwitch`, `rollout` (0–100), `allowlist` (anonymous IDs and/or hashed UIDs), `prerequisites`, `minVersionCode`, `maxVersionCode`, `platforms`, `channels`, optional locale/device-class targeting.
- Deterministic bucketing per `anonymousId + key`; stable across revisions; document reinstall re-bucketing.
- Precedence per S-07. Kill switches beat overrides. Debug overrides remain `BuildConfig.DEBUG` only and cannot bypass update/maintenance/authorization.
- Detect prerequisite cycles; reject invalid config atomically (never partially apply).
- Unknown keys/rules are ignored by old clients; removed features resolve to defaults.
- A debug diagnostics view shows the winning rule and the evaluation trace.

### 4.2 Typed values

- Server validates type, range, length, enum membership and required values before publish.
- Client validates again and falls back to the registered default on invalid data.
- Values are cached with the rule set and exposed through reactive providers.
- Initial parameter candidates are in [feature_inventory.md](feature_inventory.md) (focus durations, breaks, sound, XP/thresholds, notification cadence, update/maintenance copy, sync limits).

### 4.3 Backend management

Reuse `content_payloads`, `content_revisions`, Flyway. Add via a single Flyway migration:

- `config_versions` (revision, env, state, author, notes, timestamps)
- `admin_roles` (single `admin` role; uid, granted_by/at, revoked_at)
- `audit_log` (actor, action, entity, before/after, request metadata)
- `flag_registry` (key, type, description, platform, introduced/removed, owner)
- Update/maintenance policies (can live in the config payload with typed validation)

Admin API (`/v1/admin/*`):

- Draft read/write with `If-Match` expected revision; preview/diff; publish; rollback; history; audit; registry; update policy; maintenance.
- Atomic publish: validate → insert payload → bump revision → supersede previous → metadata + audit, in one transaction.
- `HTTP 409` on conflicting publishes; rollback creates a new revision from the old payload.
- `requireAdmin` from verified Firebase claims; revoked-token check; no admin in `AUTH_DEV_MODE`; rate limiting; CORS allowlist for the dashboard origin.
- Validation rejects min > soft, unknown versions, invalid store URLs, rollout outside 0–100, typed-value mismatches, prerequisite cycles, and critical-flag lockouts.
- Server middleware enforces unsupported-version (`E-UNSUPPORTED-VERSION`) and maintenance (`E-MAINTENANCE`) with structured recovery payloads; exemptions: health, ready, config, update-policy, auth. Enforcement has its own global kill switch.

### 4.4 Config API & delivery

`GET /v1/content/config` stays backward compatible:

- `schemaVersion`, `revision`, `flags` (legacy booleans), `rules`, `values`, `killSwitches`, `maintenance`, `updatePolicy`.
- ETag/`If-None-Match` → `304`; on 304 preserve current config.
- Headers: `X-App-Version-Code`, `X-App-Version-Name`, `X-App-Platform`, `X-App-Channel`, `X-App-Locale`.
- Valid empty config clears cached rules; invalid config is rejected and the last-known-good config stays.
- Distinguish: no config / unchanged / valid empty / invalid / network failure.

Android delivery:

- Cache: last-known-good, atomic replacement, schema version + migration from the current cache, bounded freshness, retry with backoff.
- Triggers: launch, foreground, explicit refresh, FCM data event, cache expiry, network recovery; coalesce concurrent requests and keep the 60 s throttle.
- FCM: data-only `{type:"config_changed", revision}` handled before title/body checks; no notification permission; announcements behavior unchanged; backend data-message support; send failures never block publish.
- Debug diagnostics: revision, source, ETag, age, last error, evaluation trace.

### 4.5 Update policy & UX

Policy fields (per platform/channel):

- `minSupportedVersionCode`, `softPromptVersionCode`, `latestVersionCode`, `latestVersionName`
- `forceUpdateEnabled`, `softUpdateEnabled`
- localized `title`/`message`, `storeUrl`, `fallbackUrl`, `releaseNotes`
- `remindAfterHours`, `maxPromptsPerVersion`, `channels`

Android:

- `versionCode` comparisons; force below minimum; soft below soft threshold; force wins.
- Blocking screen: non-dismissible (back/gesture blocked), reason, working update action, retry policy check, support link, re-evaluate on resume; no unrecoverable dead end.
- Soft prompt: Update/Later, session limit, interval, persisted dismissal, reset when `policyRevision` changes.
- Play in-app updates behind `AppUpdateProvider`: immediate for force, flexible for soft, store fallback; fake provider for tests without Play Console.
- Server-side unsupported-version enforcement per S-12.

### 4.6 Maintenance

- Policy: `enabled`, localized `message`, `recoveryAt`/ETA, `retryAfterSeconds`, optional version/channel allowlist, revision.
- Precedence per S-07; retry button; ETA display; restore automatically after expiry/clear.
- Offline: cached state with bounded TTL (default 24 h); expired cache fails open; a cached enabled state is honoured until TTL; never permanently brick an offline user.
- Backend: `503 E-MAINTENANCE` for protected routes; exemptions as above; explicit admin confirmation; history/audit.

### 4.7 Dashboard

`/admin` in the existing Next.js site, Firebase sign-in, backend ID token, server-side admin gate.

- **Overview:** published revision, active/inactive flags, active kill switches, rollout summary, force/soft status, maintenance status, recent changes, last successful publish — all real data.
- **Features:** search/categorized; typed editors with validation; rollout, allowlist, prerequisites, version/channel bounds; kill switch; defaults/effective rule; diff preview before publish.
- **Update:** all policy fields above, channels, reminder behavior, history, publish/rollback.
- **Maintenance:** toggle, message, ETA, retry, history, confirmation.
- **History:** drafts, published revisions, diff, actor, timestamps, rollback, audit.
- Responsive; explicit loading/error/empty states; no hardcoded statistics; no secrets in the browser.

### 4.8 Testing & evidence

- Android: precedence, typed values, rollout determinism, prerequisites, kill switches, allowlists, version/channel bounds, ETag/304, cache states, migration, offline, process death, force blocking, soft reminders, maintenance transitions, feature visibility, Play-update provider.
- Backend: auth/role, atomic publish, 409, rollback, revision integrity, validation, ETag, server enforcement, audit, legacy clients, CORS/rate limits.
- Dashboard: auth gate, editing, validation, preview/publish, conflicts, rollback, update/maintenance, error/loading.
- E2E: the doc's 15-step scenario on local backend + local Postgres + Firebase test users + dashboard + device; production remains untouched.
- Evidence: coverage matrix, test output, revision/audit screenshots, final DoD checklist.

## 5. Review history (v1 → v2)

The v1 review verified the engine and corrected four assumptions: config is already revisioned; refresh is launch + foreground, not sync; ETag is server-only; and the wire is boolean-only. It also found dead `killSwitches`, dropped data-only FCM, missing CORS, no version headers, and zombie-rule cache behavior. All are now requirements in §4. The former amendments A-01–A-10 are absorbed by S-01…S-16 and §4.

## 6. Non-goals & never

- No flags for auth, authorization, account deletion, privacy consent, legal/age gates, data integrity, or accessibility preferences.
- No per-UI-component flag sprawl.
- No competing config store; Flyway is the only migration path (do not use Supabase `apply_migration`).
- No writes to production config during development/testing.
- No hardcoded dashboard values.
- Out of scope: Play Store listing/admin, signing, publishing approval, screenshots, marketing, external staging provisioning.
- Deferred: experiments/A-B segments, scheduled publishing windows, config signing, GitOps export, rollout automation, viewer/editor/publisher role split.

## 7. Definition of done

- Inventory: 100% of eligible features listed, classified, owned, typed, and covered.
- Dashboard controls persist to the backend; publish/rollback are atomic and audited.
- Published config reaches Android on launch/foreground/FCM; kill switches and rollouts behave; 304/empty/invalid/offline states are correct.
- Force update blocks unsupported versions on-device and server-side; soft update is optional with correct reminders; Play in-app updates work with fallback.
- Maintenance blocks and recovers with backend enforcement.
- Admin endpoints reject non-admins; CORS/rate limits verified.
- All test suites pass; the 15-step E2E is evidenced; coverage matrix is published.
- No production config was modified during development.
