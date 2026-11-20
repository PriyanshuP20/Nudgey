# Build Progress — Task 15 (v2)

Updated: 21 November 2026 · Branch: `release/1.0.0-v2` / `development` at `788a4bb`

## Phase 0 — Inventory & architecture

| Item | Status | Notes |
|---|---|---|
| Feature inventory draft | ✅ | [feature_inventory.md](feature_inventory.md) — rows verified during Phase 1; remaining rows to confirm at each wiring PR |
| Wire/schema frozen | ✅ | `schemaVersion`, `rules`, `values`, `killSwitches`, `maintenance`, `updatePolicy`, version headers, ETag |
| Flag guide | ✅ | [docs/FLAGS.md](../../FLAGS.md) |
| Coverage baseline | 🟡 | 13 flags / 0 typed / 0 kill-switch / 0 update / 0 maintenance at start; updated as features wire |
| Owner/lifecycle fields | 🟡 | Being filled per row during Phase 4 wiring |

## Phase 1 — Engine, wire & cache

Commit: `8faa40e` — `feat(flags): typed config, targeting, kill switches, and ETag cache`

| Work package | Status | Evidence |
|---|---|---|
| P1.1 Typed registry | ✅ | `FeatureParam.kt`, `FeatureParams` (12 params), constraints |
| P1.2 Rule model + precedence | ✅ | `FeatureFlagRule` (kill/version/platform/channel), `DefaultFeatureFlags` |
| P1.3 Wire DTOs + headers | ✅ | `ContentConfigDto`, `FeatureRuleDto`, `MaintenancePolicyDto`, `PlatformUpdateDto`, `NudgeyApi.configFetch` |
| P1.4 Cache state machine | ✅ | `CachedFeatureConfig`, revision + ETag, valid-empty clears, LKG on failure/invalid |
| P1.5 Provider mapping | ✅ | `ApiFeatureFlagProvider` + legacy aliases; explicit rules win |
| P1.6 Tests | ✅ | 17 engine host tests + 4 app mapping tests; all host tests green |

**Verified:** `./gradlew :core:featureflags:testAndroidHostTest`, `:app:testDebugUnitTest`, `testAndroidHostTest`, `:app:compileDebugKotlin`; debug APK installs and launches without Koin/flag crash.

## Phase 2 — Backend config platform

| Work package | Status | Notes |
|---|---|---|
| P2.1 Flyway V5 | ✅ | `admin_roles`, `config_versions`, `audit_log`, `flag_registry`, device version/channel columns, registry seed; `V6__config_drafts.sql` adds one server-side draft per env |
| P2.2 Domain + validation | ✅ | Payload, rules, typed values, update policy, maintenance, cycles, registry checks |
| P2.3 Admin auth + roles | ✅ | `AuthPrincipal.roles`, `requireAdmin`, dev-mode block; `AdminRoleService` grants/revokes with audit, DB rows override claims (revocation tombstones), `/admin/roles` grant/revoke, `scripts/grant_admin.sh` bootstrap |
| P2.4 Admin API | ✅ | `/v1/admin/me`, config, **draft read/save/discard**, **preview/diff**, history, audit, publish, rollback, registry read/write, roles read/grant/revoke, historical revision |
| P2.5 Config API extensions | ✅ | `meta` (revision/schema/etag), weak-ETag 304 route test |
| P2.6 Force-update/maintenance enforcement | ✅ | `ClientPolicyService` + `/v1` interceptor: 426/E-UNSUPPORTED-VERSION, 503/E-MAINTENANCE, exemptions (config/health/admin), 15s cache, publish invalidation |
| P2.7 CORS/rate limits | ✅ | CORS from `DASHBOARD_ORIGINS`; admin read 120/min + write 30/min per uid |
| P2.8 Tests | ✅ | Publish/rollback/409/invalid/weak-ETag/force/maintenance/interceptor tests green |

**Verified:** `cd backend && ./gradlew test` (21 tests, including role grant/revoke/tombstone, registry upsert, draft save/preview/publish-consumption + audit) and `scripts/grant_admin.sh` against local Postgres 14 (grant → list → revoke → audit rows).

## Phase 3 — Dashboard

| Work package | Status | Evidence |
|---|---|---|
| P3.1 Auth shell | ✅ | `/admin` static route, Firebase Google + email sign-in, ID token to the API, backend admin gate with denied/error/re-auth states |
| P3.2 API client | ✅ | Typed client for me/config/history/audit/registry/roles/draft, envelope + problem errors, bearer token, refresh |
| P3.3 Overview | ✅ | Real revision/state/env, flag and value counts, kill switches, update + maintenance status, recent publishes, managed admins, draft banner |
| P3.4 Features | ✅ | Searchable typed editors (bool/int/long/double/string/enum/list/JSON), rollout, allowlist, prerequisites, version/platform/channel bounds, kill switch, draft save, diff preview, publish |
| P3.5 Update page | ✅ | Version codes/names, force/soft, store URL, localized copy, reminders, max prompts, channels; publish/rollback through the shared review flow |
| P3.6 Maintenance page | ✅ | Toggle, localized message, recovery ETA, retry seconds, publish confirmation |
| P3.7 History/audit | ✅ | Revision and audit views with before/after JSON, live-vs-revision diff, and one-click audited rollback |
| P3.8 Tests | ✅ | Lint/build green; authenticated local E2E: sign-in, load r2, toggle flag, preview, publish r3, diff r2→live, rollback r4, save + discard draft. Test user deleted, local DB disposed |

**Verified (local E2E):** dashboard at `localhost:3000/admin` against the local Ktor backend + local Postgres + a temporary Firebase user. Publish changed the public config revision to r3 (`feature.themes=false`); rollback produced r4 from r2. CORS DELETE preflight fixed and re-tested. Production data untouched.

**Environment:** created Firebase web app `Nudgey Admin` (`1:418159175369:web:91b172f3cadaee03dc0f18`); public config lives in `website/.env.example`, local values in `.env.local`. Backend CORS defaults now include the Firebase Hosting site and auth domain. Editing saves a server draft or publishes directly; invalid payloads are rejected by both preview and publish.

## Phase 4 — Android integration

| Work package | Status | Evidence |
|---|---|---|
| P4.1 Feature wiring | ✅ | Availability gates live; all registered typed params consumed: focus duration/break/interval/auto-start/sound/volume, home daily goal, missions daily count, sync batch size. Update/maintenance copy comes from their policies |
| P4.2 Force update | ✅ | `versionCode` enforcement (name fallback), full-screen themed card over a scrim, back/gesture block, retry, support mailto, store/fallback URL |
| P4.3 Soft update | ✅ | Themed bottom sheet (hero backdrop, app mark, feature row), Update/Later, per-version prompt cap, reminder interval, persisted dismissal, reset on policy revision |
| P4.4 Play in-app updates | ✅ | `AppUpdateProvider` + `PlayAppUpdateProvider` (immediate for force, flexible for soft, auto-complete on download), store-URL fallback when Play is unavailable; fake provider test double |
| P4.5 Maintenance | ✅ | Themed blocking card with localized message, recovery ETA, retry, support; precedence update → maintenance → soft; 24 h offline TTL fails open |
| P4.6 Refresh/reliability | ✅ | FCM data ping (`8655dd1`), publish→ping (`d409d72`), config topic (`d77fe8a`), launch/foreground refresh incl. maintenance; cache/ETag/coalescing/backoff from the engine |
| P4.7 Diagnostics | ✅ | Debug-only Settings FAB: revision, source, ETag, fetched/checked age, last result/error, anonymous ID, kill switches, overrides, typed values, per-flag winning rule, copy-full-report |
| P4.8 Tests | ✅ | Unit tests green (`UpdateDecisionTest`, `AppUpdateProviderTest`, `BackendMaintenanceRepositoryTest`); on-device fixture against a local backend verified soft sheet and force card on LM_F100 in Ocean. Test-only cleartext exception reverted |

**Implemented:** `AppPolicyGate` orchestrates mandatory update → maintenance → soft prompt. Update policy now carries version codes, toggles, localized copy, fallback URL, reminder/prompt limits, channels and revision; caches migrate old v1 values. Both prompts use theme art from `ThemeAssetSlot.UPDATE_HERO` + the themed app mark, with Ocean/Forest/Light/Plain variants. Maintenance is cached with fetch time and expires after 24 h offline. Signed release installed and launched normally with no crash.

## Phase 5 — QA/E2E

| Item | Status | Evidence |
|---|---|---|
| 15-step E2E | ✅ | Local Postgres + Ktor + Next.js + Firebase test users; see [coverage_matrix.md](coverage_matrix.md) |
| Coverage matrix | ✅ | [coverage_matrix.md](coverage_matrix.md) — requirement coverage + known gaps |
| Runbook | ✅ | [runbook.md](runbook.md) — deploy, publish, rollback, kill switch, maintenance, force-update incident |
| Production deploy | ✅ | Backend `788a4bb` live on Render, schema v6, `/v1/readyz` ready; dashboard live at `/admin` |
| Release build | ✅ | `1.0.0` (`versionCode 3`) live on Play, tagged `v1.0.0`; release APK smoke-tested on SM-X115; production account flows verified |
| Remaining gaps | ⚠️ | Play in-app update flow on a Play-distributed install, FCM data-only delivery, staging separation, CI gate |

**Deploy note:** the first production migration attempt failed with `permission denied for schema public` (`nudgey_api`). Service was restored by disabling migrations, then `nudgey_api` was granted `CREATE` on `public` and membership in the table-owning role; the second deploy applied V5+V6 (`schema now at 6`). The owner Firebase account was granted the production `admin` role (audited).

**Release note:** on 21 November the release line (`release/1.0.0-v2`, `788a4bb`) was merged into `main`. Render redeployed `main`, so the backend device-token cleanup (stable Android ID + one-token-to-one-installation) is live in production. `1.0.0` (`versionCode 3`) is live on Play and tagged `v1.0.0`; Play App Signing, the listing, and the rollout are complete.

## Environment notes

- Production writes are limited to deploy/migration fixes and explicit data maintenance (admin bootstrap, duplicate-device cleanup). E2E config work stays on local Postgres.
- Flyway is the only migration source; do not use Supabase `apply_migration`.
- Connected devices: LG Wing (1080×2460), SM-X115 tablet (800×1340 native).
