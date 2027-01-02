# Nudgey — Current Status

Last updated: **2027-01-02**
Scope: Android app, shared KMP modules, backend, marketing website, and Play release.

This is the single current status page. Completed task records, old audits, and superseded planning
documents are kept in the external docs archive; do not use them for release decisions.

---

## At a glance

| Area | State |
|---|---|
| Android app | ✅ Play release `1.0.0` (`versionCode 3`); `development` now carries `1.2.0` (`versionCode 1002000`) with the weekly-goal, living-Progress and notification-center work merged; verified on the Samsung SM-X115 (Android 16 / API 36) |
| Core daily loop | ✅ Home, Focus, Activities, Missions, Progress, Profile, Notifications, Settings |
| Themes | ✅ System, Forest, **Emberlands (Fire)**, Ocean, Light, Dark; default **Forest** |
| Auth | ✅ `nudgey.authMode=provider` with Firebase; local-only guest mode (no cloud identity) |
| Backend | ✅ Live at `https://nudgey.onrender.com`; schema **v14**; config revision **11**; retired `/v1/admin/*` returns 404; runtime DB role DML-only (no `CREATE`, no `nudgey_migrator` membership) |
| Server-driven content | ✅ Activities, missions, quotes, reminder templates, config, feature flags, update policy, maintenance |
| Account sync | ✅ Verified for authenticated users (`test@nudgey.app`: 48 sessions in the cloud); guest mode remains local-only |
| Device identity | ✅ Stable Android ID (`UUIDv5`) replaces the per-install random client id; one FCM token maps to one installation |
| iOS | ⚠️ Shared targets exist; no runnable iOS app shell or notification bridge |
| Release | ✅ `1.0.0` (`versionCode 3`) **live on Play**; Play App Signing confirmed; tag `v1.0.0` |
| Website | ✅ Live at `https://nudgey-littlebridge.web.app`; Ocean default, all themes; legacy `/admin/` returns 404 |
| Product/UX audit | ⚠️ 2026-11-29 audit: the goal promise and 3/week frame are now delivered and the flag-off Today route is removed; App Limits remains beta. |

---

## Emberlands (Fire) — 2026-12-05

- Fire is no longer a palette pass: **Emberlands** is a living volcanic world with five
  procedurally animated fire spirits (Emberling, Sol, Cinder, Flare, Pyra), a five-stage
  phoenix growth companion mapped to the existing `ProgressTreeStage` data, layered volcano/
  lava/crystal/mushroom environments, rare fauna and an original obsidian/phoenix-feather sigil.
- Integrated across Home, Focus, Activities, Missions, Progress, App Limits, Settings,
  Splash, Login and the theme picker; existing themes, data, XP and reward rules are unchanged.
- Verified on the LM-F100: full native unit/host/lint/assemble gate, **46/46 connected tests**
  (Emberlands + existing theme/onboarding/activity/settings regressions), and an Emberlands
  screenshot tour (`build/ui-verification/emberlands/`). Merged to `development` on 2026-12-06; not yet released.

## Home weekly success — 2026-12-05

Merged to `development` on 2026-12-06 as the shared base of #13/#14/#15:

- The onboarding goal now drives Home: hero minutes follow the 10/15/15/25 mapping, and
  **Start Focus starts those minutes**, not the saved default.
- Home and Progress lead with a weekly **3-session** frame; the daily target is optional and
  defaults to 1. The Home weekly strip has calm 0/3–3/3 states with no “behind” copy.
- The flag-off **Today** route, tab, dismiss state and the dead `HomeCheckInCard` are removed;
  the goal plan lives on Home.
- Missions: the weekly session mission targets **3**; manual self-check missions
  (`SHORT_BREAK`, `SOCIAL_FREE`) award **0 XP** and no XP pill; the daily focus mission requires
  the user’s planned minutes rather than a hardcoded 25.
- Verified: full native unit/host/lint/assemble gate, **18/18 connected tests on the LM-F100**
  (`HomeWeeklyHeaderTest` plus theme/onboarding/focus/activity/settings/a11y regressions), then
  **13/13 connected after the independent-review fixes**, plus backend tests with the V8 default
  migration. Real captures and a 15:00 Focus start from both Home and mission detail are in
  `build/ui-verification/home-weekly/20261205-224445/`.
- Device verification also caught and fixed a literal `today\'s` resource escape in the mission
  title; the final capture shows `Complete today’s focus`.

---

## Living Progress, daily missions and notification center — 2026-12-06

Merged to `development` in #13/#14/#15, on top of #11's incremental versionCode scheme and #16's
CI fixes:

- **Progress** — Forest/Ocean living ecosystem world, next-transformation card, real weekly
  reflection, one-time stage celebrations, persisted `EcosystemCelebrationStore`, 200% text and
  TalkBack coverage. Fire/neutral keep the previous Progress UI.
- **Missions** — daily mission trail, featured next mission, weekly context/completion/refresh,
  truthful action resolver, 0-XP manual missions and a plan-aware daily focus mission.
- **Notifications** — compact center with Needs Attention / Worth Knowing / Earlier, repeated-item
  clusters, mark-all-read with undo, truthful action resolution, dedicated preferences
  (permission, channels, digest, quiet hours) and deduplicated break reminders.
- Post-merge follow-ups fixed the mission startup claim race, featured-mission detail navigation,
  quiet-hours digest scheduling, Ocean final-stage copy and the Progress Start-focus plan.
- Verification: merged `development` `:app:assembleDebug`, `:app:testDebugUnitTest`,
  `testAndroidHostTest` and `:app:lintDebug` pass; `scripts/ci/tests` 112 pass; the mission UI
  suite passes 6/6 on the SM-X115; localization, UI-color and hardcoded-text checks pass. The full
  connected suite, Progress/notification connected reruns and performance profiling remain
  outstanding.

## Current development — 2026-12-07

- **Version:** `1.2.0` (`versionCode 1002000`) in `gradle.properties`. Confirm the actual Play
  maximum in the Console before the next upload; see
  [`ANDROID_DISTRIBUTION.md`](ANDROID_DISTRIBUTION.md).
- **Shipped on this branch:** the Home weekly-goal frame, living ecosystem Progress, daily mission
  trail, mindful notification center, Ocean value-proposition art, Journal, focus
  sounds, streak milestones and App Limits v1.
- **Live feature state:** `feature.app_gate=true`; the flag-off `feature.today` route and enum were
  removed, and the goal plan now lives on Home. App Limits remains beta; see the app-limits README
  before promoting hard gates.
- **Verification:** the merged host/unit/lint gate, CI scripts, localization and color checks are
  green. The full connected suite is not green on every device yet; targeted Home, mission and
  notification tests are documented in the sections above.

---

## Release snapshot — 2026-11-21

- **Release line:** `release/1.0.0-v2` at `788a4bb`, tagged **`v1.0.0`**. `main`, `development`, and both
  release branches are aligned at the same commit.
- **Artifact:** signed with the upload key at `~/keystores/nudgey-upload.jks`
  (certificate SHA-256 `EC:55:A1:11:…:4F:C7`); `versionName=1.0.0`, `versionCode=3`.
- **Live:** Play App Signing/upload certificate confirmed, listing complete, and the build promoted
  through the Play tracks. Rollout monitoring reviewed.
- **Device smoke test:** cold launch, Home, Settings, and Progress on the SM-X115; no FATAL/ANR.
- **Production E2E:** account sign-in, sync, export, and delete-account completed with a real user.
- **Launcher icon:** the forest/default icon now uses the provided DPI artwork, inset so launchers do
  not crop the mark. The hand-drawn foreground vector was removed.
- **Backend:** `main` at `788a4bb` redeployed to Render, so the stable-device and one-token-per-install
  cleanup is live. Schema v6 and `/v1/readyz` verified.
- **Remaining risks:** staging separation, backup/restore and rollback exercise, observability/alerting,
  FCM service credentials, and CI as the release gate. These are post-launch hardening items, not
  rollout blockers.

---

## Current themes

| Theme | Notes |
|---|---|
| **System** | Light OS → Light, dark OS → Dark, matching `ThemeChoice.resolve` |
| **Forest** (`FOREST`) | Default; shipped Nudgey identity, now with the provided launcher artwork |
| **Emberlands (Fire)** (`FIRE`) | Dark volcanic world with fire spirits, a phoenix growth companion, Ember Path copy and Ember Garden |
| **Ocean** (`OCEAN`) | Deep-water identity with rays-and-reef backdrop, coral sapling art, Tide Garden copy, Tidal-pause copy, aqua/coral gradients, Ocean system notifications |
| **Light** (`LIGHT`) | Plain neutral surfaces, charcoal accent, grayscale line art |
| **Dark** (`DARK_PLAIN`) | Charcoal surfaces, light-gray accent, grayscale line art |

Retired identities Ocean Light (`OCEAN_LIGHT`) and Charcoal (`DARK`) are removed; stored
selections fold into Ocean and Dark. The theme picker is in Settings → Personalization →
Appearance. The Android app exposes five identities plus System.

---

## Implemented

- Three-page value-proposition carousel and first-run flow (Ocean uses Ocean artwork; Forest and other themes keep the shipped pages)
- Home with live focus stats, streak, Start Focus, and activity discovery
- Focus sessions: start, pause/resume, end confirmation, completion summary, breaks, DND/ongoing notification controls
- Mindful activities: landing, search/filter/sort, favorites, details, timed sessions, completion
- Missions: daily/weekly/special/completed, XP, levels, rewards, mission detail, Start Focus
- Progress: Overview, Focus Time, Streak, Goals, charts, calendar, Focus Tree
- Profile: stats, achievements, focus history, goals, Focus Tree
- Notifications: permission handling, local history, filters, grouping, actions, empty/error states, Ocean styling
- Settings: focus preferences, appearance, language, notification settings, DND, data export, local deletion
- Auth: Firebase email/password and Google sign-in, local-only guest flow (no sync), session persistence, token refresh
- Remote feature flags and typed parameters with cache and safe defaults
- Force/soft update gates, maintenance mode, and Play in-app updates with store fallback
- Server-driven activities, missions, quotes, reminder templates, update policy, and content config
- Remote config is one JSON blob served by `GET /v1/content/config` (no admin CMS/dashboard)
- Local-first storage with SQLDelight; optional account sync for authenticated users
- Stable device identity and FCM token rebinding; duplicate production device rows pruned
- English, Hindi, and Spanish localization

## Partial / stubbed / deferred

| Item | Current state |
|---|---|
| iOS app shell | Shared targets exist; `IosNotificationService` is a no-op and no runnable iOS target is committed |
| Server-side FCM push | Requires `FIREBASE_SERVICE_ACCOUNT_JSON`; `POST /v1/notifications/test` is dev-only. In-app/local notifications work |
| Demo auth provider | `StubAuthProvider` is in-memory and only used when `authMode=open`; current build uses Firebase provider auth |
| Analytics/crash no-ops | Only used when `telemetry=none`; current build uses Firebase telemetry |
| Feature-flag no-op provider | Seam only; the app uses `ApiFeatureFlagProvider` backed by `/v1/content/config` |
| Onboarding goal selection | Goal step implemented and themed; Home uses the onboarding goal for focus minutes, and the goal is not editable |
| Activity metrics in focus progress | Activities keep their own streak; not merged into focus stats (FEAT-03 deferred) |
| App Limits / Usage Access | v1 implemented, feature-flag **on** in production (`feature.app_gate=true`); beta — lifecycle, permission, overlay and accessibility risks in the 2026-11-29 audit |
| App interruption experiments | On hold; no AccessibilityService, no hard blocking outside the app-limits gate |
| Premium / Backgrounds / cloud backup | Not implemented; surfaces hidden |
| Journal | Implemented as a searchable focus-reflection journal, reachable from Profile |
| Deep links | Limited allowlist: Home, Settings, Focus |
| CI | Workflow exists but is not the release gate; tests run locally |

## Backend

**Live:** `https://nudgey.onrender.com`
**API:** v1 · **Environment:** production · **Database:** PostgreSQL via Supabase · **Schema:** V14

Verified on 2027-01-02:

- `GET /v1/healthz` → 200, `dbState: ok`; `GET /v1/readyz` → 200, `database: ok`, `auth: ok`
- `GET /v1/content/config` → revision **11**, **15** feature flags matching `Feature.entries`,
  ETag/304. Android update policy is coherent: latest **1.4.0** / code **1002002**, soft prompt
  **1.4.0** / **1002002**, min supported **1.2.0** / **1002000**.
- Admin config CMS retired in production: `GET /v1/admin/config`, `/v1/admin/roles`,
  `GET/POST /v1/admin/config/publish` and website `/admin/` return 404; `admin_roles`, `audit_log`,
  `config_versions`, `config_drafts`, and `flag_registry` tables dropped (V12).
- Account deletion capability token (V14): `DELETE /v1/me` returns `jobId` + `statusToken`, and
  `GET /v1/me/deletion/{jobId}` accepts `X-Deletion-Token` after the Firebase identity is deleted.
- DB role hardening: `nudgey_api` has DML-only grants on runtime user tables, no `CREATE` on
  `public`, no membership in `nudgey_migrator`, and read-only access to content, announcements,
  mission definitions and flyway history. Default privileges no longer auto-grant DML on future
  tables; `nudgey_migrator` keeps migration privileges.
- Activities: 10 items, revision 1; missions revision 2; quotes 5 items
- Protected routes return 401 without a Firebase ID token; `dev:` tokens are rejected in production;
  anonymous Firebase tokens are rejected with `403 E-GUEST-LOCAL-ONLY`.
- Backend integration suite: **50 tests, 0 failures**; **66.5%** instruction coverage with a **65%**
  JaCoCo floor (`./gradlew check` enforces it)

Full API status and route inventory: [`api/CURRENT_API_STATUS.md`](api/CURRENT_API_STATUS.md).

**Operational caveats:** server FCM delivery depends on the Render service account; Supabase Storage
is optional and falls back to Postgres for export artifacts. App sync is event-driven and manual
(no 15-minute background polling); cold-start restores only flush when the persisted outbox has
pending work, and the pending count is loaded on startup so retry surfaces stay accurate.

## Verification snapshot

| Check | Result |
|---|---|
| Android host tests (`testAndroidHostTest`) | **178 tests, 0 failures** (21 Nov 2026) |
| App unit tests (`:app:testDebugUnitTest`) | **19 tests, 0 failures** (21 Nov 2026) |
| Backend tests (embedded PostgreSQL) | **50 tests, 0 failures**; 66.5% instruction coverage, 65% floor (2 Jan 2027) |
| Android instrumentation | Baseline: 45 tests on SM-X115 (18 Nov). The 21 Nov full re-run was blocked by the tablet sleeping on the lock screen (36 Compose tests reported `No compose hierarchies found`, 5 opt-in skipped, 11 passed); the targeted icon/device suites pass. 29 Nov targeted onboarding: `CriticalFlowTest` 7 + `OceanOnboardingTest` 4 = **11/11**; `OceanOnboardingTest` alone **4/4**; 2 Jan: `AppGateOverlayLayoutTest` **2/2** on LM-F100 |
| Android unit tests | 29 Nov: `:app:testDebugUnitTest` passed; domain+focus host audit **49/49**. 2 Jan: `:core:auth:testAndroidHostTest`, `:core:data:testAndroidHostTest`, `:core:network:testAndroidHostTest`, `:feature:appgate:testAndroidHostTest`, `:app:testDebugUnitTest` passed |
| Release build | Signed APK + AAB, `versionCode 3`; APK smoke-tested on SM-X115. Development APK `1.1.0` (code 5) installed for this audit |
| Android lint | 2 Jan 2027: `:app:lintDebug` passed |
| Docs | This page updated 2027-01-02; historical audits live in the external docs archive |

## Next priorities

1. Create a staging backend/Firebase environment so debug builds stop pointing at production.
2. Restore CI as the release gate (Android, backend, website, lint, localization).
3. Rehearse backup/restore and rollback; add alert routing and trace export.
4. Validate server-side FCM delivery with real credentials and a real token.
5. Re-run the full instrumentation suite on an unlocked SM-X115 and record the result.
6. Continue app improvements and UI smoothing on `feature/app-improvements-ui-smoothing`.
