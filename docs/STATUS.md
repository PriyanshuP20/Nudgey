# Nudgey — Current Status

Last updated: **2026-11-17**
Scope: Android app, shared KMP modules, backend, and marketing website.

This is the single current status page. Completed task records, old audits, and superseded planning
documents live under [`archive/`](archive/README.md); do not use them for release decisions.

---

## At a glance

| Area | State |
|---|---|
| Android app | ✅ Builds, installs, and runs on the connected Samsung SM-X115 (Android 16 / API 36) |
| Core daily loop | ✅ Home, Focus, Activities, Missions, Progress, Profile, Notifications, Settings |
| Themes | ✅ System, Forest, Ocean, Ocean Light, Simple Light, Charcoal, Plain Dark; default **Forest**; Ocean Light uses the Ocean palette/art/copy, Simple Light and Plain Dark are neutral |
| Auth | ✅ `nudgey.authMode=provider` with Firebase; guest mode available |
| Backend | ✅ Live at `https://nudgey.onrender.com`; database and auth ready |
| Server-driven content | ✅ Activities, missions, quotes, reminder templates, config, update policy, feature flags |
| Account sync | ✅ Verified for authenticated users (`test@nudgey.app`: 48 sessions in the cloud); guest mode remains local-only |
| iOS | ⚠️ Shared targets exist; no runnable iOS app shell or notification bridge |
| Release | ⚠️ Debug build installable; release-signing hooks added, but no signed AAB yet — public release remains **NO-GO** |
| Website | ✅ Live at `https://nudgey-littlebridge.web.app`; Ocean is the default theme with all five themes, fresh Ocean app captures, Ocean brand/OG assets, and bubbles |

---

## Remediation snapshot — 2026-11-17

Production-readiness remediation is tracked in [`../PRODUCTION_REMEDIATION_TRACKER.md`](../PRODUCTION_REMEDIATION_TRACKER.md):

- **18 verified, 13 implemented, 0 pending, 7 blocked, 3 deferred** of 41 audit findings.
- Verified: Keystore-encrypted auth storage, consent-gated telemetry with ad-ID permissions removed, production dev-auth guard, real health checks, bounded rate limiter, cached update policy, monotonic timer recovery, debug receiver/token-inspector hardening, dead Post pipeline removal, and the Next.js 16.4.6 upgrade with CSP/HSTS headers.
- 180 automated tests pass (4 app unit, 157 Android/KMP host, 19 backend) plus **40 standard instrumentation tests** and **5 opt-in adaptive tests** (45 total) on the SM-X115 (launch, onboarding/focus, activity, accessibility targets/preferences/semantics, layout regressions, completion, landscape rail/Home/Focus, two-pane Settings/Progress/Missions, theme/icon preferences, notification undo, Tide Garden stage detail, Google/password account linking, four-fish Focus timer school, Tide Garden fish school, Tidal Pause breathing guide, post-focus reflection, Home mood check-in, human Progress empty states, Weekly Tide Report, gentle streak reset, Ocean companion, tide widget, live focus notification, predictive back, activity hero shared element, soundscape playback and volume, radius scale, Tide Garden stage shared hero, illustration/ring size tokens, spacing scale, glass hierarchy, Classic adaptive icon); Android lint reports 0 errors. The full 130% and 200% large-text pass was completed on Home, Progress (charts included), Missions, Settings, Focus, Tide Garden, celebration, and Notifications; the goal ring, chart labels, and celebration window were fixed from that pass, and the system font scale was restored to 1.0.
- Still blocking release: signed AAB/Play signing, staging separation, backup/restore and rollback, UI/E2E gates, backend monitoring, FCM credentials, and website version control.
- Release assessment: [`../RELEASE_READINESS_REPORT.md`](../RELEASE_READINESS_REPORT.md) — **NO-GO** for public release; internal dogfood only.

---

## Current themes

| Theme | Notes |
|---|---|
| **System** | Light OS → Simple Light, dark OS → Plain Dark, matching the app's `ThemeChoice.resolve` |
| **Forest** | Default; shipped Nudgey identity |
| **Ocean** | Deep-water identity with a bundled rays-and-reef backdrop, coral sapling art, Tide Garden copy, Tidal-pause break copy, aqua/coral gradients, and Ocean-themed focus/nudge system notifications |
| **Ocean Light** (`OCEAN_LIGHT`) | Bright aqua surfaces with the Ocean palette, Ocean artwork, and Tide Garden copy |
| **Simple Light** (`LIGHT`) | Plain neutral surfaces, charcoal accent, grayscale line art; no forest or ocean identity |
| **Charcoal** (`DARK`) | Charcoal surfaces with the older lime accent and forest artwork |
| **Plain Dark** (`DARK_PLAIN`) | Charcoal surfaces, light-gray accent, grayscale line art; no forest or ocean identity |

The theme picker is in Settings → Personalization → Appearance. The Android app exposes seven themes; the website currently mirrors the original five with the supplied Ocean screen set and an Ocean art pack.

---

## Implemented

- Three-page value-proposition carousel and first-run flow
- Home with live focus stats, streak, Start Focus, and activity discovery
- Focus sessions: start, pause/resume, end confirmation, completion summary, breaks, DND/ongoing
  notification controls
- Mindful activities: landing, search/filter/sort, favorites, details, timed sessions, pause/resume,
  completion
- Missions: daily/weekly/special/completed, XP, levels, rewards, mission detail, Start Focus
- Progress: Overview, Focus Time, Streak, Goals, charts, calendar, Focus Tree
- Profile: stats, achievements, focus history, goals, Focus Tree
- Notifications: Android permission handling, local history, filters, grouping, read/delete/clear,
  actions, empty/error states
- Settings: focus preferences, appearance themes, language, notification settings, DND, data export
  and local deletion
- Auth: Firebase email/password and Google sign-in, guest flows, session persistence, token refresh
- Remote feature flags with local cache and safe defaults
- Server-driven activities, missions, quotes, reminder templates, update policy, and content config
- Local-first storage with SQLDelight; optional account sync for authenticated users
- English, Hindi, and Spanish localization

## Partial / stubbed / deferred

| Item | Current state |
|---|---|
| iOS app shell | Shared targets exist; `IosNotificationService` is a no-op and no runnable iOS target is committed |
| Server-side FCM push | Requires `FIREBASE_SERVICE_ACCOUNT_JSON`; `POST /v1/notifications/test` is dev-only (403 in production). In-app/local notifications work |
| Demo auth provider | `StubAuthProvider` is in-memory and only used when `authMode=open`; the current build uses Firebase provider auth |
| Analytics/crash no-ops | Only used when `telemetry=none`; current build uses Firebase telemetry and the live `feature.telemetry` flag |
| Feature-flag no-op provider | Seam only; current app uses `ApiFeatureFlagProvider` backed by `/v1/content/config` |
| Focus system-bar composable | Legacy no-op; system bars are applied globally in `MainActivity` |
| Onboarding goal selection / Today | Not implemented; onboarding is the value-proposition carousel |
| Activity metrics in focus progress | Activities keep their own streak; activity completions are not merged into focus stats/missions/progress |
| Notification event coverage | Production events currently come from focus and activity completions |
| Usage Access / interruption | Not implemented; interruption remains on hold pending policy/reliability review |
| Premium / Backgrounds / Widgets / cloud backup | Not implemented; corresponding surfaces are hidden |
| Deep links | Limited allowlist: Home, Settings, Focus |
| Release signing / Play setup | Not configured; current installs are debug builds |
| CI | Workflow exists but is not the current release gate; tests are run locally |

## Backend

**Live:** `https://nudgey.onrender.com`
**API:** v1 · **Environment:** production · **Database:** PostgreSQL via Supabase · **Migrations:** V4

Verified on 2026-11-17:

- `GET /v1` → 200
- `GET /v1/healthz` → 200, `dbState: ok`
- `GET /v1/readyz` → 200, `database: ok`, `auth: ok`
- Activities: 10 items, revision 1
- Missions: revision 1
- Quotes: 5 items
- Reminder templates: revision 1
- Content config: revision 2, all 13 feature flags enabled
- Protected routes return 401 without a Firebase ID token; `dev:` tokens are rejected in production
- Backend integration suite: **5/5 tests passed** against embedded PostgreSQL

Full API status and route inventory: [`api/CURRENT_API_STATUS.md`](api/CURRENT_API_STATUS.md).
Archived implementation contract: [`archive/tasks/task_8/api_inventory.md`](archive/tasks/task_8/api_inventory.md).

**Operational caveats:** production account flows were not re-exercised with a real Firebase user in
this pass; server FCM delivery depends on the Render service account; Supabase Storage is optional and
falls back to Postgres for export artifacts.

## Verification snapshot

| Check | Result |
|---|---|
| Android host tests (`testAndroidHostTest`) | **83 tests, 0 failures, 0 errors** |
| App unit tests | **4 tests, 0 failures** |
| Backend tests (embedded PostgreSQL) | **15 tests, 0 failures; JaCoCo 48.7% instruction (45% gate)** |
| Android instrumentation | **40 standard + 5 opt-in adaptive tests (45 total), 0 failures on SM-X115** |
| Adaptive layouts | Landscape navigation rail, two-column Home, two-pane Focus, two-pane Settings/Progress/Missions |
| Android lint | **67 warnings, 0 errors** |
| Device smoke test | Cold launch, onboarding, Home, Focus start/pause/end, Activities list/detail/session/end, Missions, all Progress tabs, Notifications, Settings/Appearance |
| Theme verification | All five themes; System light/dark; Forest persisted after force-stop/relaunch |
| Crash check | No FATAL/ANR entries during smoke test |
| Docs | This page is current; historical records are archived |

## Next priorities

1. Verify Firebase Auth providers (Email/Password + Anonymous) in the console.
2. Deploy the Ocean website theme (local build ready) and re-run Lighthouse/QA.
3. Configure release signing, Play App Signing, and a versioning policy.
4. Decide on onboarding goal selection / Today, or remove those promises from the product pack.
5. Add server-side FCM delivery credentials or explicitly scope production notifications to local.
6. Decide whether activity completions should feed focus stats/missions/progress.
7. Restore CI as the release gate and run the device/API matrix.
