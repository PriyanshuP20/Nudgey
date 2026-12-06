# Nudgey — Current Status

Last updated: **2026-12-07**
Scope: Android app, shared KMP modules, backend, marketing website, and Play release.

This is the single current status page. Completed task records, old audits, and superseded planning
documents live under [`archive/`](archive/README.md); do not use them for release decisions.

---

## At a glance

| Area | State |
|---|---|
| Android app | ✅ Play release `1.0.0` (`versionCode 3`); `development` now carries `1.2.0` (`versionCode 1002000`) with the weekly-goal, living-Progress and notification-center work merged; verified on the Samsung SM-X115 (Android 16 / API 36) |
| Core daily loop | ✅ Home, Focus, Activities, Missions, Progress, Profile, Notifications, Settings |
| Themes | ✅ System, Forest, **Emberlands (Fire)**, Ocean, Ocean Light, Simple Light, Charcoal, Plain Dark; default **Forest** |
| Auth | ✅ `nudgey.authMode=provider` with Firebase; guest mode available |
| Backend | ✅ Live at `https://nudgey.onrender.com`; deployed from `788a4bb`; schema **v6** |
| Server-driven content | ✅ Activities, missions, quotes, reminder templates, config, feature flags, update policy, maintenance |
| Admin dashboard | ✅ Live at `https://nudgey-littlebridge.web.app/admin/`; Firebase auth, config publish/rollback, drafts, registry, roles, audit |
| Account sync | ✅ Verified for authenticated users (`test@nudgey.app`: 48 sessions in the cloud); guest mode remains local-only |
| Device identity | ✅ Stable Android ID (`UUIDv5`) replaces the per-install random client id; one FCM token maps to one installation |
| iOS | ⚠️ Shared targets exist; no runnable iOS app shell or notification bridge |
| Release | ✅ `1.0.0` (`versionCode 3`) **live on Play**; Play App Signing confirmed; tag `v1.0.0` |
| Website | ✅ Live at `https://nudgey-littlebridge.web.app`; Ocean default, all themes, admin dashboard, CSP allows Firebase Auth/API |
| Product/UX audit | ⚠️ 2026-11-29 audit: the goal promise and 3/week frame are now delivered and the flag-off Today route is removed; App Limits remains beta. See [`reviews/2026-11-29-product-ux-audit.md`](reviews/2026-11-29-product-ux-audit.md) |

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
  `testAndroidHostTest` and `:app:lintDebug` pass; `scripts/ci/tests` 112 pass; targeted connected
  suites pass 28/28 on the SM-X115 (missions 6; Progress, Home weekly, notifications, TalkBack,
  accessibility targets and adaptive layout 22); localization, UI-color and hardcoded-text checks
  pass. The full connected suite and performance profiling remain outstanding.

## Current development — 2026-12-07

- **Version:** `1.2.0` (`versionCode 1002000`) in `gradle.properties`. Confirm the actual Play
  maximum in the Console before the next upload; see
  [`ANDROID_DISTRIBUTION.md`](ANDROID_DISTRIBUTION.md).
- **Shipped on this branch:** the Home weekly-goal frame, living ecosystem Progress, daily mission
  trail, mindful notification center, Ocean/Ocean Light value-proposition art, Journal, focus
  sounds, streak milestones and App Limits v1.
- **Live feature state:** `feature.app_gate=true`; the flag-off `feature.today` route and enum were
  removed, and the goal plan now lives on Home. App Limits remains beta; see the app-limits README
  before promoting hard gates.
- **Verification:** the merged host/unit/lint gate, CI scripts, localization and color checks are
  green, and targeted connected Home/Progress/mission/notification suites pass 28/28 on the
  SM-X115. The full connected suite on every device remains outstanding. See
  [`reviews/2026-11-29-product-ux-audit.md`](reviews/2026-11-29-product-ux-audit.md).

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
| **System** | Light OS → Simple Light, dark OS → Plain Dark, matching `ThemeChoice.resolve` |
| **Forest** | Default; shipped Nudgey identity, now with the provided launcher artwork |
| **Ocean** | Deep-water identity with rays-and-reef backdrop, coral sapling art, Tide Garden copy, Tidal-pause copy, aqua/coral gradients, Ocean system notifications |
| **Ocean Light** (`OCEAN_LIGHT`) | Bright aqua surfaces with the Ocean palette, artwork, and Tide Garden copy |
| **Simple Light** (`LIGHT`) | Plain neutral surfaces, charcoal accent, grayscale line art |
| **Charcoal** (`DARK`) | Charcoal surfaces, older lime accent, forest artwork |
| **Plain Dark** (`DARK_PLAIN`) | Charcoal surfaces, light-gray accent, grayscale line art |

The theme picker is in Settings → Personalization → Appearance. The Android app exposes seven themes.

---

## Implemented

- Three-page value-proposition carousel and first-run flow (Ocean and Ocean Light use Ocean artwork; Forest and other themes keep the shipped pages)
- Home with live focus stats, streak, Start Focus, and activity discovery
- Focus sessions: start, pause/resume, end confirmation, completion summary, breaks, DND/ongoing notification controls
- Mindful activities: landing, search/filter/sort, favorites, details, timed sessions, completion
- Missions: daily/weekly/special/completed, XP, levels, rewards, mission detail, Start Focus
- Progress: Overview, Focus Time, Streak, Goals, charts, calendar, Focus Tree
- Profile: stats, achievements, focus history, goals, Focus Tree
- Notifications: permission handling, local history, filters, grouping, actions, empty/error states, Ocean styling
- Settings: focus preferences, appearance, language, notification settings, DND, data export, local deletion
- Auth: Firebase email/password and Google sign-in, guest flows, session persistence, token refresh
- Remote feature flags and typed parameters with cache and safe defaults
- Force/soft update gates, maintenance mode, and Play in-app updates with store fallback
- Server-driven activities, missions, quotes, reminder templates, update policy, and content config
- Admin dashboard: overview, editors, preview/publish, drafts, history/rollback, registry, roles, audit
- Local-first storage with SQLDelight; optional account sync for authenticated users
- Stable device identity and FCM token rebinding; duplicate production device rows pruned
- English, Hindi, and Spanish localization

## Partial / stubbed / deferred

| Item | Current state |
|---|---|
| iOS app shell | Shared targets exist; `IosNotificationService` is a no-op and no runnable iOS target is committed |
| Server-side FCM push | Requires `FIREBASE_SERVICE_ACCOUNT_JSON`; `POST /v1/notifications/test` is dev-only. In-app/local notifications and config pings work |
| Demo auth provider | `StubAuthProvider` is in-memory and only used when `authMode=open`; current build uses Firebase provider auth |
| Analytics/crash no-ops | Only used when `telemetry=none`; current build uses Firebase telemetry |
| Feature-flag no-op provider | Seam only; the app uses `ApiFeatureFlagProvider` backed by `/v1/content/config` |
| Onboarding goal selection / Today | Goal step implemented and themed; Today code implemented behind `Feature.TODAY`, which is **off** in the live config (rev 9); the goal is not editable and Home does not use the goal plan |
| Activity metrics in focus progress | Activities keep their own streak; not merged into focus stats (FEAT-03 deferred) |
| App Limits / Usage Access | v1 implemented, feature-flag **on** in production (`feature.app_gate=true`); beta — lifecycle, permission, overlay and accessibility risks in the 2026-11-29 audit |
| App interruption experiments | On hold; no AccessibilityService, no hard blocking outside the app-limits gate |
| Premium / Backgrounds / cloud backup | Not implemented; surfaces hidden |
| Journal | Implemented as a searchable focus-reflection journal, reachable from Profile |
| Deep links | Limited allowlist: Home, Settings, Focus |
| CI | Workflow exists but is not the release gate; tests run locally |

## Backend

**Live:** `https://nudgey.onrender.com`
**Deployed commit:** `788a4bb` · **API:** v1 · **Environment:** production · **Database:** PostgreSQL via Supabase · **Schema:** V6

Verified on 2026-11-21 and rechecked 2026-11-29:

- `GET /v1/healthz` → 200, `dbState: ok`
- `GET /v1/readyz` → 200, `database: ok`, `auth: ok`
- `GET /v1/content/config` → revision **9** (29 Nov; revision 5 on 21 Nov), **16** feature flags,
  ETag/304. The 29 Nov check confirms `feature.app_gate=true`; `feature.today` is absent.
- Activities: 10 items, revision 1
- Missions: revision 1
- Quotes: 5 items
- Admin API: `/v1/admin/me`, config, drafts, preview, history, audit, revisions, registry, roles, publish, rollback
- Protected routes return 401 without a Firebase ID token; `dev:` tokens are rejected in production
- Backend integration suite: **30/30 tests passed** against embedded PostgreSQL

Full API status and route inventory: [`api/CURRENT_API_STATUS.md`](api/CURRENT_API_STATUS.md).

**Operational caveats:** production config is now at revision **9** (29 Nov; not the untouched
revision from the E2E); server FCM delivery depends on the Render service account; Supabase Storage
is optional and falls back to Postgres for export artifacts.

## Verification snapshot

| Check | Result |
|---|---|
| Android host tests (`testAndroidHostTest`) | **178 tests, 0 failures** (21 Nov 2026) |
| App unit tests (`:app:testDebugUnitTest`) | **19 tests, 0 failures** (21 Nov 2026) |
| Backend tests (embedded PostgreSQL) | **30 tests, 0 failures** (21 Nov 2026) |
| Android instrumentation | Baseline: 45 tests on SM-X115 (18 Nov). The 21 Nov full re-run was blocked by the tablet sleeping on the lock screen (36 Compose tests reported `No compose hierarchies found`, 5 opt-in skipped, 11 passed); the targeted icon/device suites pass. 29 Nov targeted onboarding: `CriticalFlowTest` 7 + `OceanOnboardingTest` 4 = **11/11**; `OceanOnboardingTest` alone **4/4** |
| Android unit tests | 29 Nov: `:app:testDebugUnitTest` passed; domain+focus host audit **49/49** |
| Release build | Signed APK + AAB, `versionCode 3`; APK smoke-tested on SM-X115. Development APK `1.1.0` (code 5) installed for this audit |
| Android lint | Last full run: 8 pre-existing errors in untouched `themes.xml`/`strings.xml` (29 Nov); no findings in the Ocean onboarding files |
| Docs | This page updated 29 Nov 2026; product/UX audit at [`reviews/2026-11-29-product-ux-audit.md`](reviews/2026-11-29-product-ux-audit.md) |

## Next priorities

1. Create a staging backend/Firebase environment so debug builds stop pointing at production.
2. Restore CI as the release gate (Android, backend, website, lint, localization).
3. Rehearse backup/restore and rollback; add alert routing and trace export.
4. Validate server-side FCM delivery with real credentials and a real token.
5. Re-run the full instrumentation suite on an unlocked SM-X115 and record the result.
6. Continue app improvements and UI smoothing on `feature/app-improvements-ui-smoothing`.
