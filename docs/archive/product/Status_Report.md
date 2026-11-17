> **ARCHIVED 2026-11-17.** This report is historical and contains outdated backend/theming status.
> Current status: [`../../STATUS.md`](../../STATUS.md).

# Nudgey Status Report

Last updated: 2026-11-01

Baseline commit: `df3322e` (`Add focus break flow, privacy controls, and liquid-glass UI`)

Prior product baseline: `9af7d9b` (`Add activity journeys, notification center, and premium Home redesign`)

Scope: `docs/tasks/task_1` through `task_6`, plus the follow-up audit in `docs/tasks/fixes/fixes_1.md`

## Status legend

| Status | Meaning |
|---|---|
| **Completed** | Implemented and verified; no blocking follow-up for the approved scope |
| **In progress** | Partially delivered; remaining work is identified |
| **Pending** | Not started or intentionally deferred |
| **Decision needed** | Requires a product/scope choice before implementation |

## Snapshot

| Area | Completed | In progress | Pending |
|---|---:|---:|---:|
| Product tasks (task_1–task_5) | 5 | 0 | 0 |
| Task 6 glass expansion | 1 | 0 | 0 |
| Follow-up fixes (fixes_1.md) | 8 | 1 | 8 |
| Open product decisions | — | — | 2 |

**Overall assessment:** the core daily loop, the P0 Focus Mode/settings/privacy corrections, and Task 6 (liquid-glass expansion) are implemented. Task 6 covers all four phases and the remaining non-Avoid glass backlog: shared primitives, Home/Settings/Missions/Progress glass, dialogs, floating controls, filter chrome, detail/session surfaces, onboarding/splash polish, shared state cards, glass snackbar, and the optional secondary surfaces. Remaining release work is product/platform completeness (notification coverage, onboarding goals, auth, flags, iOS) plus the documented API 29/30 visual fallback check.

## Product task tracker

| ID | Task | Priority | Status | Impact | Gist of delivered changes |
|---|---|---|---|---|---|
| TASK-01 | Bottom navigation | P1 | Completed | High | Custom floating emerald bar with lime selected bubble; approved destinations Home, Missions, Progress, Settings; navigation contract locked in `.kiro/steering/ui.md` and `navigation.md`; previews added. |
| TASK-02 | Try something instead | P1 | Completed | High | New activity feature: 10-activity catalog, search, categories, duration filters, sorting, favorites, details, timed sessions, completion, local persistence, migrations, tests, screenshots. |
| TASK-03 | Notifications | P1 | Completed | High | New notification center with four permission/feed states, real Android permission handling, persisted in-app history, filters, grouping, read/delete/clear, typed actions, empty states, and Home-bell entry. |
| TASK-04 | Home redesign | P1 | Completed | High | Dark forest Home, atmospheric background, breathing lime glow and perimeter light, themed stats/activity cards, image-led suggestions, dark system bars; existing actions and locked nav preserved. |
| TASK-05 | Liquid-glass bottom navigation | P1 | Completed | High | Reworked the existing bar with `KMPLiquidGlass` live backdrop blur, vibrancy, lens refraction, ambient rim, shadow, inner shadow, slow sheen, and a luminous lime selected capsule; routes, order, labels, geometry, and interaction logic preserved. |
| TASK-06 | Liquid-glass UI expansion | P2 | Completed | High | All four phases delivered: shared glass primitives; Home, Settings/Profile/Focus Mode settings, Missions, and Progress glass; dialogs; floating controls; filter chrome; Activity/Focus detail and session surfaces; onboarding/splash polish; shared state cards and glass snackbar. |
| TASK-07 | Auth (email/Google/guest) | P1 | Completed | High | Provider-mode auth wired to Firebase `nudgey-littlebridge` (email/password + Google + anonymous guest), guest progress merge/discard flows, collision handling, session persistence. Console check outstanding: verify providers enabled remotely. |
| TASK-08 | Backend integration planning | P1 | Completed | High | Full backend plan + docs (Ktor/Render · Supabase Postgres · Firebase Auth, offline-first preserved); `backend/` colocated stub deployed live on Render; API/UI/SUPA/Render wiring pending in implementation task. |
| TASK-10 | Dynamic theming plan | P2 | Pending | High | Centralised theme manager plan complete and approved (Forest/White/Dark); engine + ~237-literal sweep + icons/loaders/splash/auth/notification asset theming; implementation not yet started. |
| TASK-13 | Backend-driven content (missions · quotes · updates · flags) | P1 | Completed | High | Missions definitions/copy, quote pool, force/soft update policy and all 13 feature flags now server-driven with SQLDelight caches + bundled fallbacks; notification recommendations from activity content. Device-verified add/remove/re-target missions, quote fetch, blocking + soft update gates. Docs: `task_13_backend_driven_content/`. |
| TASK-12 | Server-driven activities | P1 | Completed | High | Activity catalog now backend-driven: revisioned `/v1/content/activities` consumed through a cached repository (SQLDelight v6), bundled fallback, bundled-copy precedence, Home featured from the same snapshot, admin via content payload revision. Device-verified add/remove + offline cache. Docs: `task_12_server_driven_activities/`. |
| TASK-11 | Theming implementation | P2 | Completed | High | Forest/White/Dark live and device-verified: engine bundles/palette/controller v2, full feature sweep (auth/home/focus/missions/activities/notifications/settings/progress), themed splash/loaders/nav/glass/system-bars/notification accents; CI color lint; picker gated by `Feature.THEMES`. ThemeGallery storybook deferred. Evidence: `task_11_theme_implementation/screenshots/`. |

### TASK-01 — Bottom navigation

- **Status:** Completed for the approved four-destination set.
- **Delivered:** `NudgeyBottomNavigationBar`, lime selection geometry, badge support, accessibility semantics, previews, and the locked steering contract.
- **Approved destinations:** Home, Missions, Progress, Settings.
- **Known deviation:** task reference initially described Home/Focus/Progress/Profile and later Notifications; the user-approved locked contract supersedes those references.
- **Follow-up:** none for code; FIX-16 documents the navigation deviation.

### TASK-02 — Activity discovery and mindful breaks

- **Status:** Completed.
- **Delivered:** landing, full library, details, session, completion, favorites, filtering, sorting, search, persistence, SQLDelight migrations, localization, tests, and screenshots.
- **Open follow-ups:** FIX-08 (activity/focus metric integration); FIX-15 documentation path completed, with catalog/asset expansion remaining optional.
- **Asset limitation:** original lifestyle photos were not supplied; approved Nudgey botanical/forest artwork is used and documented.

### TASK-03 — Notifications

- **Status:** Completed for the approved scope.
- **Delivered:** permission banner, permission empty state, granted feed, all-caught-up state, category filters, grouped history, unread/read state, actions, delete/clear, recommendations, and Android permission recheck.
- **Known deviations/limits:** Notifications is a full-screen destination from the Home bell because the locked bottom bar has no Notifications tab; production event generation currently covers focus/activity completions only.
- **Open follow-ups:** FIX-07 (production event coverage); FIX-16 completed for the navigation deviation.

### TASK-04 — Home redesign

- **Status:** Completed.
- **Delivered:** dark emerald background/vignette, breathing focus-card glow, 10-second perimeter comet, pressed Start Focus response, backdrop-sampled glass header controls/stat cards/activity cards, four image-led activity cards, and preserved navigation/actions.
- **Follow-ups:** FIX-04 completed (Home now uses the configured default duration); FIX-15 documentation path completed for the approved-art fallback.

### TASK-05 — Liquid-glass bottom navigation

- **Status:** Completed.
- **Delivered:** translucent emerald glass rendered with `KMPLiquidGlass` (`backdrop`): live backdrop sampling, blur, vibrancy, lens refraction, ambient highlights, inner shadow, reflective rims, a slow 8.5-second liquid sheen, luminous lime selected capsule, and subtle press scaling.
- **Preserved:** Home/Missions/Progress/Settings order, routes, labels, icons, badges, equal slot widths, capsule geometry, selected-route source, and navigation behavior.
- **Accessibility:** labels and icons remain readable over the glass; selected state uses icon/label emphasis in addition to color; touch targets unchanged.
- **Docs:** Home screenshot and navigation styling specification updated.

### TASK-06 — Liquid-glass UI expansion

- **Status:** Completed across all four phases.
- **Completed:** Shared `nudgeyGlassSurface`, `nudgeyGlassCircle`, `nudgeyGlassPill`, `NudgeyGlassDialog`, `nudgeyStaticGlass`, and `NudgeyGlassSnackbarHost` primitives; Home; Settings/Profile/Focus Mode settings; Missions; Progress; Activity detail/session/completion surfaces; Notifications filters/banner/cards/menus/clear-all; Focus timer/control/quote/stats/error/dialogs; value-proposition indicator/arrows; splash medallion; shared loading/empty/error cards; and the remaining optional non-Avoid inventory items.
- **Follow-up:** API 29/30 visual fallback still needs a physical/emulator check; Focus completion/error and Activity completion screenshots need a full timed-session capture.
- **Reference:** full inventory, guardrails, and rollout order in [`task_6/improvements.md`](task_6/improvements.md).
- **Known risk:** Home and the Mission/Progress shells use live backdrop sampling on repeated cards; Activities/Notifications sample a flat screen gradient for their chrome. Validate on API 29/30 or downgrade repeated cards to static glass.

### TASK-07 — Auth (email / Google / guest)

- **Status:** Implemented (code-complete); one console action outstanding.
- **Delivered:** Firebase provider adapter (`FirebaseAuthProvider`) behind `nudgey.authMode=provider`; email/password, Google sign-in, anonymous guest; guest-progress merge/discard dialogs; email-in-use → different-sign-in-method guidance (2026-11-01); debug signing consolidated to repo `keystores/debug.keystore` (SHA registered via MCP on app `1:418159175369:android:fde422d6671d9232dc0f18`).
- **Outstanding:** verify Email/Password + Anonymous enabled in the Firebase console (MCP has no provider-config tool).
- **Docs:** `task_7/instruction.md`.

### TASK-08 — Backend integration planning

- **Status:** Planning complete + infrastructure live.
- **Delivered:** decision set (Ktor REST on Render · Supabase PostgreSQL · Firebase Auth; offline-first preserved; API contract v3; two-tier cron; §23 baseline DDL); colocated standalone `backend/` Ktor project building via repo-root Dockerfile; live on Render (`https://nudgey.onrender.com/v1/healthz` → 200, service `srv-dbip0fks728c73ftsa60`, free/Oregon).
- **Outstanding:** implementation task (real §5 stack, Supabase pool, Flyway, env vars, migrations) not started; Supabase project ref recorded in task_8 R-11 (`vjhqjzcjzkbmzodujrje`).
- **Docs:** `task_8/` (planning, architecture, api_inventory, requirements_gap, instruction).

### TASK-10 — Dynamic theming (planning)

- **Status:** Planning complete — approved 2026-11-01; implementation pending.
- **Delivered plan:** centralised theme manager; Forest/White/Dark as complete resource bundles (M3 schemes + extended palette + asset slots); engine in `core:designsystem`; Settings picker behind `Feature.THEMES`; `ThemeGallery` debug storybook; CI color lint.
- **Coverage additions (rev 2):** themed icons (material tints + custom art slots incl. reserved future **music** slots), loader family, cold-start splash + in-app splash, auth suite, notification surfaces (build-time theme resolution; live switch = silent re-post; never dismiss).
- **Docs:** `task_10_dynamic_theming/` (planning D-01…D-16, architecture, instruction record).

## Recent infrastructure records (2026-10-31 – 2026-11-01)

- **Legal websites live** (Google Play requirement): Terms of Service and Privacy Policy on two free Firebase Hosting sites — `https://nudgey-littlebridge-terms.web.app`, `https://nudgey-littlebridge-privacy.web.app` (`web/legal/` in repo; HTML no-cache, images 1-day; support mail `littlebridge.team@gmail.com`). Linked from `LegalFooter` on Login + Guest-upgrade screens via `UrlOpener` DI seam (in-app legal dialog removed).
- **CI triggers disabled** (`.github/workflows/ci.yml` → `workflow_dispatch` only; every push to `main` was burning free minutes and failing on gitignored `google-services.json` + `nudgey.telemetry=firebase` mismatch). Re-enable checklist in the workflow header.
- **Chucker in-app HTTP inspector** (debug-only via `library-no-op` release variant) wired through `OkHttpTooling` seam in `core:network`; okhttp pinned 5.5.0/Ktor 3.6.0.

## Follow-up fix tracker

Source: [`fixes_1.md`](fixes/fixes_1.md)

| ID | Priority | Status | Effort | Impact | Gist / next action |
|---|---|---|---|---|---|
| FIX-01 | P0 | Completed | L | High | Real short/long break flow implemented: persisted break session, auto-start, long-break cadence, pause/resume, skip, configured reminder delay, and break UI. |
| FIX-02 | P0 | Completed | M | High | Screen-stay-awake and ambient animation are wired to focus behavior; focus sound and end-on-exit were hidden because no approved audio/behavior contract exists yet. |
| FIX-03 | P0 | Completed | S | High | Removed the fixed-9:00 schedule and auto-start UI; scheduling remains deferred until a real scheduler/time picker exists. |
| FIX-04 | P0 | Completed | S | High | Home now loads the configured focus default and uses it in the hero title and duration chip. |
| FIX-05 | P0 | Completed | M | High | Removed dead Premium/Backgrounds/Widgets/Backup/Privacy rows and changed the profile edit affordance to read-only profile details. |
| FIX-06 | P0 | Completed | L | High | Added JSON export, confirmed local-data deletion, disabled OS backup, and excluded databases from backup/transfer rules. |
| FIX-07 | P0 | Pending | M | Medium | Expand production notification generation beyond focus/activity completion, or explicitly scope the feed to those events. |
| FIX-08 | P1 | Pending | M | Medium | Decide whether activity completions merge into focus stats/Missions/Progress/Profile; otherwise label those surfaces as focus-only. |
| FIX-09 | P1 | Pending | L | High | Implement onboarding goal selection and Today, or remove those commitments from product documentation. |
| FIX-10 | P1 | Pending | M | High | Replace the demo auth provider/identity or clearly label provider mode and open-mode profile as demo-only. |
| FIX-11 | P1 | Pending | S/M | Medium | Replace in-memory feature flags with a real provider or document local-only rollout behavior. |
| FIX-12 | P1 | Pending | L | High | Complete the iOS shell/notification/permission bridge, or explicitly label the project Android-first/shared-only. |
| FIX-13 | P1 | Pending | S/M | Medium | Expand deep links beyond Home/Settings/Focus or document the limited allowlist. |
| FIX-14 | P2 | Pending | S | Low | Remove unused HomeViewModel/Post demo flow and rename the leftover `sample_general` channel ID. |
| FIX-15 | P2 | Completed | S/M | Low | Catalog remains 10 activities and uses approved art; README/UX now document the catalog size and asset fallback. |
| FIX-16 | P2 | Completed | S | Low | Locked-navigation deviation documented: Notifications is full-screen and the bar remains Home/Missions/Progress/Settings. |
| FIX-17 | P2 | In progress | M | Medium | Verification/documentation closure: current tests/lint/migrations/iOS pass; add future tests for break flow, data controls, notification generation, and auth modes. |

## Open product decisions

| ID | Decision | Recommendation | Blocks |
|---|---|---|---|
| D3 | Unify activity and focus progress or keep separate | Keep separate but label metrics explicitly | FIX-08 |
| D4 | Real auth/iOS now or document demo/shared-only status | Document demo/shared-only for this release | FIX-10, FIX-12 |

## Recommended milestones

### Milestone A — Make Focus Mode truthful — Completed

1. FIX-01, FIX-02, FIX-03, FIX-04, FIX-05, and FIX-06 completed.

### Milestone B — Trust and data ownership

1. FIX-07: notification event coverage.
2. FIX-08: activity/focus metrics decision.

### Milestone C — Product/platform completeness

1. FIX-09: onboarding goal/Today decision.
2. FIX-10: auth identity.
3. FIX-11: feature-flag provider.
4. FIX-12: iOS scope.
5. FIX-13: deep-link coverage.

### Milestone D — Cleanup and closure

1. FIX-14: dead code/sample IDs.
2. FIX-17: tests, docs, and release verification.

## Verification baseline

Recorded verification at `df3322e` plus the 2026-10-29 Phase 1–4 glass passes:

- Baseline `df3322e`: Android debug install (`:app:installDebug`), core/focus/activities/notifications/navigation unit tests, `:app:lintDebug`, focus database migrations, and connected-device flows passed.
- Phase 1–4 glass passes: `:app:installDebug` on the connected Samsung SM-X115, `:app:compileDebugKotlin`, and `:app:lintDebug` pass; iOS klib compilation passes for `core:designsystem`, `feature:home`, `feature:settings`, `feature:missions`, `feature:progress`, `feature:focus`, `feature:activities`, and `feature:notifications`. Common-source `@Volatile` usage in `FocusSessionManager` was made iOS-portable.
- Home, activity, notification, permission, navigation, Settings, Profile, and Focus Mode settings flows have been exercised on the connected device. Device checks covered dialogs, filter chrome, Activity detail/session surfaces, Focus timer/control/quote surfaces, the Mission pinned dock, splash medallion, all three value-proposition pages, the Activity filter sheet, and Notification menus/clear-all dialog.
- Module host tests pass for `feature:focus`, `feature:activities`, and `feature:notifications`; `feature:missions` and `feature:progress` have no host tests.
- Screenshots refreshed on 2026-10-29: splash, all value-proposition pages, Missions, mission detail, all four Progress tabs, Activity landing/details/scrolled details/all activities/session, Notifications permission-empty/feed, and Focus in-progress. Focus completion/error and Activity completion screenshots remain pending a full timed-session capture; API 29/30 visual fallback remains a follow-up.

## Related task files

- [Task 1 — Bottom navigation](task_1/task_1.md)
- [Task 2 — Try something instead](task_2/instructions.md)
- [Task 3 — Notifications](task_3/instructions.md)
- [Task 4 — Home redesign](task_4/instructions.md)
- [Task 5 — Liquid-glass navigation](task_5/instruction.md)
- [Task 6 — Liquid-glass UI expansion](task_6/improvements.md)
- [Task 7 — Auth](task_7/instruction.md)
- [Task 8 — Backend integration planning](task_8/instruction.md)
- [Task 10 — Dynamic theming plan](task_10_dynamic_theming/instruction.md)
- [Task 11 — Theming implementation](task_11_theme_implementation/instruction.md)
- [Follow-up fix plan](fixes/fixes_1.md)
