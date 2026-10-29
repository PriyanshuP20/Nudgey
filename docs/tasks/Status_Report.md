# Nudgey Status Report

Last updated: 2026-10-29

Baseline commit: `9af7d9b` (`Add activity journeys, notification center, and premium Home redesign`)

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
| Task 6 glass expansion | 0 | 1 | 0 |
| Follow-up fixes (fixes_1.md) | 8 | 1 | 8 |
| Open product decisions | — | — | 2 |

**Overall assessment:** the core daily loop and the P0 Focus Mode/settings/privacy corrections are implemented. Remaining release work is concentrated in product/platform completeness (notification coverage, onboarding, auth, flags, iOS).

## Product task tracker

| ID | Task | Priority | Status | Impact | Gist of delivered changes |
|---|---|---|---|---|---|
| TASK-01 | Bottom navigation | P1 | Completed | High | Custom floating emerald bar with lime selected bubble; approved destinations Home, Missions, Progress, Settings; navigation contract locked in `.kiro/steering/ui.md` and `navigation.md`; previews added. |
| TASK-02 | Try something instead | P1 | Completed | High | New activity feature: 10-activity catalog, search, categories, duration filters, sorting, favorites, details, timed sessions, completion, local persistence, migrations, tests, screenshots. |
| TASK-03 | Notifications | P1 | Completed | High | New notification center with four permission/feed states, real Android permission handling, persisted in-app history, filters, grouping, read/delete/clear, typed actions, empty states, and Home-bell entry. |
| TASK-04 | Home redesign | P1 | Completed | High | Dark forest Home, atmospheric background, breathing lime glow and perimeter light, themed stats/activity cards, image-led suggestions, dark system bars; existing actions and locked nav preserved. |
| TASK-05 | Liquid-glass bottom navigation | P1 | Completed | High | Reworked the existing bar with `KMPLiquidGlass` live backdrop blur, vibrancy, lens refraction, ambient rim, shadow, inner shadow, slow sheen, and a luminous lime selected capsule; routes, order, labels, geometry, and interaction logic preserved. |
| TASK-06 | Liquid-glass UI expansion | P2 | In progress | High | Home header controls, stat cards, and activity cards are glass; Settings, Profile, and Focus Mode settings now use backdrop glass for sections, icon tiles, pills, steppers, back controls, and dialogs. Remaining inventory is tracked in `task_6/improvements.md`. |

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

Current verified state for tasks 1–4:

- Android debug build succeeds.
- Unit tests for core, focus, activities, notifications, and navigation pass.
- `lintDebug` passes.
- Focus database migrations verify.
- Relevant iOS klib compilation passes for the touched shared modules.
- Home, activity, notification, permission, and navigation flows have been exercised on the connected device.

## Related task files

- [Task 1 — Bottom navigation](task_1/task_1.md)
- [Task 2 — Try something instead](task_2/instructions.md)
- [Task 3 — Notifications](task_3/instructions.md)
- [Task 4 — Home redesign](task_4/instructions.md)
- [Task 5 — Liquid-glass navigation](task_5/instruction.md)
- [Follow-up fix plan](fixes/fixes_1.md)
