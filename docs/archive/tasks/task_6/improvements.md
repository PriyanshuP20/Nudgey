# Task 6 — Liquid Glass UI Expansion Opportunities

Date: 2026-10-29

Status: **Completed.** All four phases are delivered: shared glass primitives, high-value chrome, filter/navigation chrome, detail/session surfaces, and onboarding/splash/shared-state polish.

## Phase tracker

| Phase | Status | Notes |
|---|---|---|
| Phase 1 — Shared primitives and high-value chrome | Completed | `nudgeyGlassSurface`, `nudgeyGlassCircle`, and `NudgeyGlassDialog` are in `core/designsystem`; Home, Settings/Profile/Focus settings, `MissionGlassSection`, `ProgressGlassCard`, Missions/Progress/Focus dialogs, Missions back/help, Activity circle buttons, Notification back, and Focus close controls are glass. |
| Phase 2 — Navigation and filter chrome | Completed | `nudgeyGlassPill`; Mission/Progress tabs; Progress date chip and segmented control; Activity search field, pills, and detail top bar; Notification filters, permission banner, and unread accent. |
| Phase 3 — Floating action and detail surfaces | Completed | Activity metrics, pinned Start dock, session guidance, completion metrics, and end dialog; Focus timer disc, control panel, quote card, completion stats, and error card; Mission pinned Start dock. |
| Phase 4 — Onboarding and global polish | Completed | Value-proposition indicator and pager arrows; splash logo medallion; shared loading/empty/error cards; glass snackbar host; final compile/lint/iOS/host-test pass. |

## Purpose

This document maps every place in Nudgey where the `KMPLiquidGlass` backdrop treatment can be leveraged to improve UI/UX. It prioritizes reusable surfaces and floating chrome over dense content, and calls out locations where glass would hurt readability or performance.

Line numbers reflect the codebase at the time of this audit and may move as the code changes.

## Current state (updated 2026-10-29, after Phase 1 completion)

- Real backdrop glass is implemented across the main surfaces and controls:
  - **Bottom navigation** — `core/designsystem/.../NudgeyBottomNavigationBar.kt:124`, with `drawBackdrop` at `:153-202` and the animated sheen at `:371`. This file is locked.
  - **Home** — header circles, stat cards, and activity cards. The backdrop is captured at `HomeScreen.kt:174` and applied to the `HomeBackdrop` call at `:177`, with shared modifiers `homeGlassCircle`/`homeGlassCard` delegating to `nudgeyGlassSurface`.
  - **Settings, Profile, and Focus Mode settings** — `SettingsPage` captures the backdrop at `SettingsComponents.kt:256` and provides `LocalSettingsGlassBackdrop` (`:117`); sections, pills, steppers, controls, and dialogs use the shared primitives.
  - **Missions** — `MissionsPage` captures the backdrop and provides `LocalMissionGlassBackdrop`; `MissionGlassSection`, back/help controls, and `MissionDialog` are glass.
  - **Progress** — `ProgressPage` captures the backdrop and provides `LocalProgressGlassBackdrop`; `ProgressGlassCard` and `ProgressDialog` are glass.
  - **Activities** — `ActivityPage` captures a backdrop; `ActivityCircleButton` (back/favorite/share/close) is glass.
  - **Notifications** — `NotificationsScreen` captures a backdrop; the back control is glass.
  - **Focus** — `FocusScreen` captures a backdrop; close controls and `FocusDialog` are glass.
- Shared primitives live in `core/designsystem/.../component/`:
  - `GlassSurface.kt` — `Modifier.nudgeyGlassSurface`, `Modifier.nudgeyGlassCircle`, `Modifier.nudgeyGlassPill`
  - `GlassDialog.kt` — `NudgeyGlassDialog` (blurred texture + glass shell)
- Phase 2 chrome is also glass: Mission and Progress tab tracks, Progress date chip/segmented control, Activity search field/pills/detail top bar, and Notification filters/permission banner/unread accent.
- Phase 3 detail/session surfaces are glass: Activity metrics, pinned Start dock, session guidance, completion metrics, and end dialog; Focus timer disc, control panel, quote card, completion stats, and error card; Mission pinned Start dock.
- Phase 4 polish is delivered: value-proposition indicator/pager arrows, splash logo medallion, shared loading/empty/error cards, and the shared glass snackbar host.
- The root nav backdrop is created in `NudgeyApp.kt:148`, applied to the `NavHost` at `:356`, and passed to the bottom nav at `:759`. Each screen captures its own backdrop; there is no shared per-screen backdrop contract.
- All remaining non-Avoid inventory items are now delivered: Home HeroChip/FocusCard rim; Mission secondary/cards; Progress metric/insight/quote/goal/stepper/tree surfaces; Activity category/featured/quick/empty/duration/sort/sheets/steps/timer/check/done surfaces; Notification clear-all/menus/benefit/shelves/recommendation/empty/off surfaces; Focus central control/chips/break/continue; Settings/Profile rows/avatar; auth error/submit; value CTA; and `NoFeaturesEnabled`.
- `Avoid` rows remain intentionally solid/flat: page backdrops, primary CTA fills, text fields, charts, dense lists, calendar cells, and micro status chips.

## Implementation log

### 2026-10-29 — Home glass pass

Completed:

- `HomeHeader` notification button — `HomeScreen.kt:348` / glass modifier at `:376`
- `HomeHeader` profile button — `HomeScreen.kt:348` / glass modifier at `:399`
- `StatCard` — `HomeScreen.kt:596` / glass modifier at `:608`
- `ActivityCard` — `HomeScreen.kt:666` / glass modifier at `:675`
- `HomeBackdrop` is now captured with `rememberLayerBackdrop` and `layerBackdrop` (`HomeScreen.kt:174`, `:310`).
- Added shared Home glass modifiers:
  - `homeGlassCircle` — `HomeScreen.kt:781`
  - `homeGlassCard` — `HomeScreen.kt:830`
- Glass recipe: `vibrancy`, `colorControls`, backdrop blur, lens refraction with depth and chromatic aberration, ambient highlight, shadow, and inner shadow.
- Activity cards also received a 1dp glass seam between artwork and footer plus a subtle footer sheen.
- Home screenshot updated at `docs/screenshots/home.png`.

Verified: `:app:installDebug`, `:app:lintDebug`, and `:feature:home:compileKotlinIosSimulatorArm64`.

Remaining Home candidates from the inventory below: sticky `HomeHeader` only if the header becomes sticky, and optional stronger glass on the `ActivityCard` body. `FocusCard` and `HeroChip` are delivered.

### 2026-10-29 — Settings, Profile, and Focus Mode settings glass pass

Completed:

- `SettingsPage` now captures `SettingsBackdrop` with `rememberLayerBackdrop` and provides `LocalSettingsGlassBackdrop` to all Settings, Profile, and Focus Mode surfaces (`SettingsComponents.kt:251`).
- `GlassSection` (`SettingsComponents.kt:333`) now uses `drawBackdrop` with vibrancy, color controls, blur, lens refraction, ambient highlight, shadow, inner shadow, and a radial glass sheen.
- `SettingsHeroBackButton` (`SettingsComponents.kt:283`) and `ProfileHeroSettingsButton` (`ProfileScreen.kt:309`) are glass circles.
- `NudgeySettingsDialog` (`SettingsComponents.kt:742`) and its close button use glass tint, rim, highlight, shadow, and inner shadow. Dialogs render a blurred forest texture because a separate dialog window cannot reliably sample the page backdrop.
- `SettingsDialogAction` secondary buttons (`SettingsComponents.kt:889`) are glass; primary actions remain solid.
- `SelectionPill` (`SettingsComponents.kt:624`), `CustomPill` (`FocusModeSettingsScreen.kt:372`), and `StepperButton` (`FocusModeSettingsScreen.kt:549`) are glass.
- `SettingsIconTileContainer` (`SettingsComponents.kt:415`) uses subtle glass tint and highlights.
- `FocusTreeCard` (`ProfileScreen.kt:434`) uses backdrop glass with the existing sapling art and text scrim.
- Profile stats, quote, and journey sections inherit the upgraded `GlassSection`.

Verified: `:app:installDebug`, `:app:lintDebug`, and `:core:designsystem:compileKotlinIosSimulatorArm64`.

Screenshots updated: `docs/screenshots/settings.png`, `profile.png`, `focus_mode_settings.png`.

### 2026-10-29 — Shared primitive, Missions, and Progress glass pass

Completed:

- Added `Modifier.nudgeyGlassSurface` at `core/designsystem/src/commonMain/kotlin/com/littlebridge/nudgey/core/designsystem/component/GlassSurface.kt` with vibrancy, color controls, blur, lens refraction, ambient rim, shadow, inner shadow, and a soft sheen.
- Migrated the Settings `settingsGlassSurface` and Home `homeGlassCircle`/`homeGlassCard` recipes to the shared primitive with their existing parameters, removing duplicate `drawBackdrop` implementations.
- `MissionsPage` (`MissionsComponents.kt:130`) now captures a screen backdrop and provides `LocalMissionGlassBackdrop`; `MissionGlassSection` (`:211`) uses backdrop glass with a static fallback.
- `ProgressPage` (`ProgressComponents.kt:104`) now captures a screen backdrop and provides `LocalProgressGlassBackdrop`; `ProgressGlassCard` (`:330`) uses backdrop glass with a static fallback.
- The locked bottom navigation was not modified.

Verified: `:app:installDebug` on the connected Samsung SM-X115, `:app:compileDebugKotlin`, `:app:lintDebug`, and iOS klib compilation for the touched shared and feature modules. Captured refreshed Missions, mission detail, and Overview/Focus Time/Streak/Goals screenshots from the device.

### 2026-10-29 — Dialogs and floating controls pass (Phase 1 complete)

Completed:

- Added `Modifier.nudgeyGlassCircle` to `GlassSurface.kt` and `NudgeyGlassDialog` at `core/designsystem/.../component/GlassDialog.kt`.
- Migrated `MissionDialog`, `ProgressDialog`, and `FocusDialog` to the shared glass dialog with each screen's forest texture and theme colors.
- Made `MissionDialogButton`'s secondary variant glass.
- Missions back/help, Activity circle buttons, Notification back, and all Focus close controls now use `nudgeyGlassCircle` with captured screen backdrops.
- `ActivityPage`, `NotificationsScreen`, and `FocusScreen` now capture backdrops for their floating controls.
- Fixed common-source `@Volatile` usage in `FocusSessionManager` for iOS compilation (`kotlin.concurrent.Volatile`).
- The locked bottom navigation was not modified.

Verified: `:app:installDebug`, `:app:compileDebugKotlin`, `:app:lintDebug`, iOS klib compilation for `core:designsystem`, `feature:missions`, `feature:progress`, `feature:focus`, `feature:activities`, and `feature:notifications`, plus host tests for focus/activities/notifications. Device checks covered Mission help dialog, Progress date-range dialog, Activity landing/detail controls, Notification back, Focus close, and the Focus end-session dialog.

Screenshots updated: `missions.png`, `mission_detail.png`, `activity_landing.png`, `activity_detail.png`, `focus_in_progress.png`, `notifications_permission_denied_empty.png`.

### 2026-10-29 — Filter and navigation chrome pass (Phase 2 complete)

Completed:

- Added `Modifier.nudgeyGlassPill` to `GlassSurface.kt`.
- `MissionTabRow`, `ProgressTabs`, `ProgressDateChip`, and `ProgressSegmentedControl` now use glass tracks/pills while keeping the selected item solid for contrast.
- `ActivitySearchField`, `ActivityPill`, and the Activity detail top bar are glass; the detail bar uses a zero-radius corner shape so the backdrop lens remains supported.
- Notification filters use glass for unselected chips; the permission banner is backdrop glass; unread notification cards use a stronger lime gradient/rim accent.
- Documented the backdrop lens constraint: only `CornerBasedShape` is supported. Fixed the Activity detail bar after an on-device crash caused by `RectangleShape`.
- The locked bottom navigation was not modified.

Verified: `:app:installDebug`, `:app:compileDebugKotlin`, `:app:lintDebug`, iOS klib compilation for the touched modules, and host tests. Device checks covered Missions tabs, all Progress tabs/date chip/segmented controls, Activity search/pills/detail scrolled bar, and the Notifications permission banner/filter chips with seeded local history.

Screenshots updated: `missions.png`, `progress_overview.png`, `progress_focus_time.png`, `progress_streak.png`, `progress_goals.png`, `activity_landing.png`, `activity_detail.png`, `activity_detail_steps.png`, `activity_all.png`, `notifications_permission_denied_feed.png`.

### 2026-10-29 — Detail and session surfaces pass (Phase 3 complete)

Completed:

- Activity detail: `ActivityMetrics` and the pinned `Start activity` dock are glass; the top bar remains transparent at rest and becomes a glass bar when scrolled.
- Activity session: `SessionGuidance` is glass, the end dialog uses `NudgeyGlassDialog`, and completion metrics are glass.
- Focus: timer disc, control panel, quote card, completion stats, and error card are glass; close controls remain glass from Phase 1.
- Missions: the detail Start Focus CTA is pinned in a glass bottom dock.
- The locked bottom navigation was not modified.

Verified: `:app:installDebug`, `:app:compileDebugKotlin`, `:app:lintDebug`, iOS klib compilation for the touched modules, and host tests. Device checks covered Activity detail metrics/dock, Activity session guidance/dialog, Focus timer/control/quote surfaces, and the Mission pinned dock. Focus completion/error surfaces were compile-verified only (not exercised on-device).

Screenshots updated: `activity_detail.png`, `activity_session.png`, `focus_in_progress.png`, `mission_detail.png`.

### 2026-10-29 — Onboarding and global polish pass (Phase 4 complete)

Completed:

- Value proposition page indicator and pager arrows now use glass capsule/circle treatments.
- Splash logo sits in a glass medallion ring with a radial highlight and rim.
- `LoadingState`, `EmptyState`, and `ErrorState` now use shared lightweight glass cards.
- Added `NudgeyGlassSnackbarHost` and replaced the app-level and Activity snackbar hosts with the shared glass style.
- The locked bottom navigation was not modified.

Verified: `:app:installDebug`, `:app:compileDebugKotlin`, `:app:lintDebug`, iOS klib compilation for the touched modules, and host tests. Device checks covered the splash medallion and all three value-proposition pages; the shared state cards and glass snackbar were compile-verified. API 29/30 visual fallback remains pending because only an Android 16 device was available.

Screenshots updated: `splash.png`, `value_props_1.png`, `value_props_2.png`, `value_props_3.png`.

### 2026-10-29 — Full optional backlog pass

Completed the remaining non-Avoid inventory:

- Home `HeroChip` and `FocusCard` glass rim/sheen.
- Mission `MissionSecondaryButton`, `MissionCard`, and `SpecialMissionCard`.
- Progress `ProgressMetricCard`, `ProgressInsightRow`, `ProgressQuoteCard`, `GoalStepperButton`, `GoalRow`, and `ProgressOverviewTab` Focus Tree card.
- Activity category tiles, featured/quick-pick cards, empty state, duration rail, sort menu, filter sheets, step badges, timer rim, completion check halo, and Done outline button.
- Notification clear-all dialog, overflow hit areas/menus, benefit card, all-caught-up shelf, recommendation cards, category empty state, and notifications-off panel.
- Focus central pause bevel, control chips, break pause/resume rim, and completed Continue rim.
- Settings notifications permission row and selected choice rows; Profile avatar glass rim.
- Auth error banner/submit rim, value-proposition CTA rim, and `NoFeaturesEnabled` glass card.
- `Avoid` rows remain intentionally solid.

Verified: `:app:installDebug`, `:app:compileDebugKotlin`, `:app:lintDebug`, iOS klib compilation for the touched modules, and host tests. Device checks covered Home, Missions, Progress, Activity filter sheet, Notifications menus/clear-all, and the key detail surfaces.

## Design principles

1. Glass the floating layer, not the background.
2. Use one captured backdrop per screen; avoid one backdrop per list row.
3. Keep primary CTA fills, text fields, progress arcs, charts, and badges solid.
4. Use glass on the shell; keep inner rows, labels, and data flat.
5. Avoid nested glass-on-glass surfaces.
6. Reserve real `drawBackdrop` for high-value surfaces; use a lightweight static glass/sheen for repeated cards.
7. A meaningful backdrop must exist behind the glass. On flat screens, either add a hero/ambient bloom or limit glass to floating chrome.

> **Delivery note (2026-10-29):** all non-Avoid inventory items below are delivered. The tables retain the original audit descriptions and line numbers; the implementation log is the source of truth for current status.

## Priority key

| Priority | Meaning |
|---|---|
| **Primary** | High visibility or reusable primitive; implement first |
| **Secondary** | Worth doing selectively with contrast/performance guardrails |
| **Avoid** | Keep solid, flat, or untouched |

## Shared primitives to build or upgrade first

These locations multiply across the app and should be upgraded before screen-specific polish.

| Location | Current treatment | Recommendation | Impact |
|---|---|---|---|
| `core/designsystem/src/commonMain/kotlin/com/littlebridge/nudgey/core/designsystem/component/GlassSurface.kt` | ✅ `nudgeyGlassSurface`, `nudgeyGlassCircle`, and `nudgeyGlassPill` delivered 2026-10-29 | Done | Removes duplicated recipes and unblocks Phases 3–4 |
| `core/designsystem/src/commonMain/kotlin/com/littlebridge/nudgey/core/designsystem/component/GlassDialog.kt` | ✅ `NudgeyGlassDialog` delivered 2026-10-29 | Done — keeps the blurred texture and solid content backing | Shared shell for all feature dialogs |
| `feature/settings/src/commonMain/kotlin/com/littlebridge/nudgey/feature/settings/SettingsComponents.kt:333` `GlassSection` | ✅ Backdrop glass (delivered 2026-10-29) | Done — delegates to `nudgeyGlassSurface` | Lifts Settings, Profile, and Focus Mode settings at once |
| `feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionsComponents.kt:211` `MissionGlassSection` | ✅ Backdrop glass (delivered 2026-10-29) | Done — `MissionsPage` provides `LocalMissionGlassBackdrop` | Lifts level card and mission detail cards |
| `feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/ProgressComponents.kt:330` `ProgressGlassCard` | ✅ Backdrop glass (delivered 2026-10-29) | Done — `ProgressPage` provides `LocalProgressGlassBackdrop` | Lifts charts, insights, calendar, goals, and metric cards |
| `feature/settings/src/commonMain/kotlin/com/littlebridge/nudgey/feature/settings/SettingsComponents.kt:742` `NudgeySettingsDialog` | ✅ Backdrop glass with blurred forest texture (delivered 2026-10-29) | Done — keep the solid inner content backing | All Settings/Profile/Focus settings dialogs |
| `feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionsComponents.kt:260` `MissionDialog` | ✅ Shared glass dialog (delivered 2026-10-29) | Done — keeps the solid action area | Missions help/level dialogs |
| `feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/ProgressComponents.kt:831` `ProgressDialog` | ✅ Shared glass dialog (delivered 2026-10-29) | Done — keeps the solid action area | Date range, goals, milestones, goal details, info |
| `feature/focus/src/commonMain/kotlin/com/littlebridge/nudgey/feature/focus/FocusScreen.kt:1192` `FocusDialog` | ✅ Shared glass dialog (delivered 2026-10-29) | Done — solid dismiss/confirm text actions | End-session, permission, and error decisions |
| `feature/settings/src/commonMain/kotlin/com/littlebridge/nudgey/feature/settings/SettingsComponents.kt:283` `SettingsHeroBackButton` | ✅ Backdrop glass circle (delivered 2026-10-29) | Done | Settings, Profile, Focus settings |
| `feature/activities/src/commonMain/kotlin/com/littlebridge/nudgey/feature/activities/ActivityComponents.kt:115` `ActivityCircleButton` | ✅ Backdrop glass circle (delivered 2026-10-29) | Done — samples the ActivityPage backdrop | Back, favorite, share, close across Activities |
| `feature/activities/src/commonMain/kotlin/com/littlebridge/nudgey/feature/activities/ActivityComponents.kt:230` `ActivitySearchField` | ✅ Backdrop glass capsule (delivered 2026-10-29) | Done | Activity Landing and All Activities |
| `feature/activities/src/commonMain/kotlin/com/littlebridge/nudgey/feature/activities/ActivityComponents.kt:398` `ActivityPill` | ✅ Backdrop glass pill (delivered 2026-10-29) | Done | Duration/category pills on cards and detail |
| `feature/settings/src/commonMain/kotlin/com/littlebridge/nudgey/feature/settings/SettingsComponents.kt:624` `SelectionPill` | ✅ Backdrop glass pill (delivered 2026-10-29) | Done | Duration and choice selectors |
| `feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/ProgressComponents.kt:470` `ProgressSegmentedControl` | ✅ Backdrop glass track (delivered 2026-10-29) | Done — selected segment stays solid | Repeated chart/goal filters |
| `feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionsComponents.kt:583` `MissionTabRow` | ✅ Backdrop glass track (delivered 2026-10-29) | Done — selected tab stays solid | Primary Missions filter |
| `core/designsystem/src/commonMain/kotlin/com/littlebridge/nudgey/core/designsystem/component/StateViews.kt` `LoadingState`/`EmptyState`/`ErrorState` | ✅ Glass state cards (delivered 2026-10-29) | Done — shared across features | Consistent loading/empty/error treatment |
| `core/designsystem/src/commonMain/kotlin/com/littlebridge/nudgey/core/designsystem/component/GlassSnackbar.kt` `NudgeyGlassSnackbarHost` | ✅ Glass snackbar host (delivered 2026-10-29) | Done — used by the app and Activity hosts | One shared snackbar style |

## Screen catalog

### Home

`feature/home/src/commonMain/kotlin/com/littlebridge/nudgey/feature/home/HomeScreen.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| Notification icon button | 376 | ✅ Backdrop glass circle (delivered 2026-10-29) | **Primary** | Done — floats over forest art and matches the nav |
| Profile icon button | 399 | ✅ Backdrop glass circle (delivered 2026-10-29) | **Primary** | Done — pairs with the notification button |
| `HeroChip` | 568 | 36dp dark pill, 1dp border | **Primary** | Small info chips over the hero image |
| `StatCard` | 596 | ✅ Backdrop glass card (delivered 2026-10-29) | **Primary** | Done — numbers remain opaque |
| `FocusCard` / `FocusCardSurface` | 416 | Image, dark scrim, glow, strong shadow | **Secondary** | Add only a glass rim/reflection; keep the image and scrim |
| `HomeHeader` | 348 | Transparent row | **Secondary** | Only if the header becomes sticky |
| `ActivityCard` | 666 | ✅ Backdrop glass card (delivered 2026-10-29) | **Secondary** | Done — artwork and text scrim preserved |
| `HomeBackdrop` | 310 | Full-bleed forest image and scrims | **Avoid** | This is the backdrop source |
| `StartFocusButton` | 502 | Solid lime gradient CTA | **Avoid** | Primary action needs maximum contrast |
| `See all` row | 281 | Text link | **Avoid** | Tertiary action; glass would over-promote it |

### Settings and Profile

`feature/settings/src/commonMain/kotlin/com/littlebridge/nudgey/feature/settings/SettingsScreen.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| `GlassSection` instances | 142, 152, 209, 266, 304, 333 | ✅ Backdrop glass (delivered 2026-10-29) | **Primary** | Done — inherited from the shared `GlassSection` upgrade |
| Shared dialogs | 374, 667, 686, 707, 757, 813, 835, 857, 909 | ✅ Backdrop glass (delivered 2026-10-29) | **Primary** | Done — inherited from `NudgeySettingsDialog` |
| `SettingsNotificationsDialog` permission row | 760-783 | 5% white rounded row | **Secondary** | Nested status card; keep body text opaque |
| Premium benefit circles | 719-732 | 14% lime circles | **Avoid** | Too small for refraction |
| Section labels, dividers, about lines, developer rows | 140, 150, 207, 264, 302, 882, 916-944 | Text and hairlines | **Avoid** | No surface benefit |

`feature/settings/src/commonMain/kotlin/com/littlebridge/nudgey/feature/settings/SettingsComponents.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| `SettingsBackdrop` / `SettingsPage` | 226 / 251 | Forest image and scroll host | **Avoid** | Backdrop source; captures `LocalSettingsGlassBackdrop` |
| `GlassSection` | 333 | ✅ Backdrop glass shell (delivered 2026-10-29) | **Primary** | Done — main grouped-card surface |
| `SettingsHeroBackButton` | 283 | ✅ Backdrop glass circle (delivered 2026-10-29) | **Primary** | Done — floating control over hero art |
| `SettingsIconTile` | 396 / 415 | ✅ Subtle glass tint and highlights (delivered 2026-10-29) | **Secondary** | Done — use sparingly; avoid every row |
| `SettingsRow`, `SettingsToggleRow`, switch | 474, 528 | Transparent rows; solid switch | **Avoid** | Already inside a glass section |
| `SelectionPill` | 624 | ✅ Backdrop glass pill (delivered 2026-10-29) | **Primary** | Done — main selection control |
| `NudgeySettingsDialog` | 742 | ✅ Backdrop glass with blurred forest texture (delivered 2026-10-29) | **Primary** | Done — all modals inherit |
| Dialog close button | 774 | ✅ Backdrop glass circle (delivered 2026-10-29) | **Primary** | Done |
| `SettingsDialogAction` | 889 | ✅ Backdrop glass for the secondary variant (delivered 2026-10-29) | **Secondary** | Done — primary actions remain solid |
| `SettingsChoiceRow` | 946 | Tinted row | **Secondary** | Subtle selected-state glass only |

`feature/settings/src/commonMain/kotlin/com/littlebridge/nudgey/feature/settings/ProfileScreen.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| `ProfileHero` | 190 | Open hero with portrait | **Secondary** | Only a glass identity capsule or rim; do not blur the portrait |
| Avatar ring | 240-268 | Gradient ring and glow | **Secondary** | Glass rim only |
| `ProfileHeroSettingsButton` | 309 | ✅ Backdrop glass circle (delivered 2026-10-29) | **Primary** | Done — top-right floating control |
| `ProfileStatsCard` | 342 | ✅ `GlassSection` around four stats (delivered 2026-10-29) | **Primary** | Done — inherits the shared upgrade |
| `FocusTreeCard` | 434 | ✅ Backdrop glass with sapling art (delivered 2026-10-29) | **Secondary** | Done — text scrim preserved |
| `ProfileQuoteCard` | 580 | ✅ `GlassSection` (delivered 2026-10-29) | **Primary** | Done — natural glass surface |
| Profile dialogs | 661, 733, 820, 881, 916, 971 | ✅ Backdrop glass (delivered 2026-10-29) | **Primary** | Done — inherit `NudgeySettingsDialog` |
| `ProfileStat`, dividers, stat lines, bars | 376, 416, 741, 756 | Flat content | **Avoid** | Keep data flat |

`feature/settings/src/commonMain/kotlin/com/littlebridge/nudgey/feature/settings/FocusModeSettingsScreen.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| `FocusSettingsHero` | 245 | Hero image | **Avoid** | Art source |
| `DurationSelector` | 325 | Transparent column | **Avoid** | Pills carry the interaction |
| `CustomPill` | 372 | ✅ Backdrop glass pill (delivered 2026-10-29) | **Primary** | Done — matches `SelectionPill` |
| `FocusAboutCard` | 446 | ✅ `GlassSection` (delivered 2026-10-29) | **Primary** | Done — inherits the shared upgrade |
| `CustomNumberDialog` | 487 | ✅ Backdrop glass (delivered 2026-10-29) | **Primary** | Done — inherits `NudgeySettingsDialog` |
| `StepperButton` | 549 | ✅ Backdrop glass circle (delivered 2026-10-29) | **Primary** | Done — tactile glass stepper |

### Missions

`feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionsScreen.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| `MissionsHero` | 157 | Full-bleed sapling art | **Avoid** | Backdrop source |
| `EmptyMissionMessage` | 372 | 3.5% white panel | **Avoid** | Empty states should recede |

`feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionsComponents.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| `MissionsBackdrop` | 97 | Full-screen forest image | **Avoid** | Backdrop source; captured by `MissionsPage` |
| `MissionsBackButton` | 161 | ✅ Backdrop glass circle (delivered 2026-10-29) | **Primary** | Done — floating hero control |
| `MissionsHelpButton` | 186 | ✅ Backdrop glass circle (delivered 2026-10-29) | **Primary** | Done — pairs with the back button |
| `MissionGlassSection` | 211 | ✅ Backdrop glass (delivered 2026-10-29) | **Primary** | Done — shared Missions primitive |
| `MissionDialog` | 260 | ✅ Shared glass dialog (delivered 2026-10-29) | **Secondary** | Done — glass shell, solid body |
| `MissionDialogButton` | 334 | ✅ Secondary variant glass (delivered 2026-10-29) | **Secondary** | Done — primary remains solid |
| `MissionPrimaryButton` | 369 | Solid lime CTA | **Avoid** | Keep solid |
| `MissionSecondaryButton` | 416 | 5.5% white fill | **Primary** | Good glass action |
| `MissionIconTile` | 441 | Small gradient tile | **Avoid** | Too small for refraction |
| `MissionProgressBar` | 469 | Flat track and fill | **Avoid** | Data clarity |
| `MissionXpPill` | 494 | Tiny tinted pill | **Avoid** | Micro-text |
| `MissionTabRow` | 583 | ✅ Backdrop glass track (delivered 2026-10-29) | **Primary** | Done — primary filter control |
| `MissionLevelCard` | 629 | ✅ `MissionGlassSection` (delivered 2026-10-29) | **Primary** | Done — inherits the shared shell |
| `MissionCard` | 694 | Static glass card | **Secondary** | Rim/sheen or press state only |
| `SpecialMissionCard` | 794 | Art card with green gradients | **Secondary** | Glass rim only; keep art |
| `MissionHistoryCard` | 891 | Flat glass archive row | **Avoid** | Fast scanning |
| `MissionPeriodPill` | 965 | Tiny tinted pill | **Avoid** | Micro status |

`feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionDetailScreen.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| `MissionDetailHero` | 139 | Radial glow and sapling art | **Avoid** | Art source |
| `MissionProgressCard` | 188 | ✅ `MissionGlassSection` (delivered 2026-10-29) | **Secondary** | Done — shell glass, flat bar |
| `MissionCompletedCard` | 223 | Lime tint and solid check | **Avoid** | Success semantics |
| `ManualMissionCard` | 257 | ✅ `MissionGlassSection` (delivered 2026-10-29) | **Secondary** | Done — shell glass |
| `MissionStepRow` | 286 | Small glass circles and connector | **Avoid** | Timeline nodes |
| `MissionWhyCard` | 346 | ✅ `MissionGlassSection` (delivered 2026-10-29) | **Secondary** | Done — soft glass frame |
| Start Focus CTA | 160 | ✅ Pinned glass dock (delivered 2026-10-29) | **Primary** | Done — CTA fill remains solid |

### Progress

`feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/ProgressComponents.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| `ProgressPage` backdrop | 104 / 109 | Forest image and gradient | **Avoid** | Backdrop source; captured by `ProgressPage` |
| `ProgressHeader` | 158 | Hero art | **Avoid** | Art source |
| `ProgressDateChip` | 243 | ✅ Backdrop glass pill (delivered 2026-10-29) | **Primary** | Done — floating range filter |
| `ProgressTabs` | 299 | ✅ Backdrop glass track (delivered 2026-10-29) | **Primary** | Done — top-level navigation |
| `ProgressGlassCard` | 330 | ✅ Backdrop glass (delivered 2026-10-29) | **Primary** | Done — shared card primitive |
| `ProgressSegmentedControl` | 440 | Flat dark track, flat selected segment | **Primary** | Repeated chart/goal filter |
| `ProgressMetricCard` | 522 | Static glass tile | **Secondary** | Batch/one treatment, not per-card blur |
| `ProgressInsightRow` | 699 | Glass-soft clickable row | **Secondary** | Rim/press only |
| `ProgressQuoteCard` | 759 | Green gradient and art | **Secondary** | Rim/sheen only |
| `ProgressDialog` | 831 | ✅ Shared glass dialog (delivered 2026-10-29) | **Secondary** | Done — glass shell, solid body |
| `ProgressDialogAction` | 903 | Solid lime CTA | **Avoid** | Keep solid |
| `ProgressOptionRow` | 934 | Tinted selection row | **Avoid** | Nested in dialog |
| Loading/error/empty | 936, 957, 1002 | Utility states | **Avoid** | No depth benefit |
| Trend chip, icon tile, track bar | 574, 614, 640 | Micro/data surfaces | **Avoid** | Legibility |

`feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/ProgressScreen.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| Date range dialog | 152 | `ProgressDialog` | **Secondary** | ✅ Inherits glass dialog |
| Manage goals dialog | 173 | `ProgressDialog` | **Secondary** | ✅ Inherits glass dialog |
| `GoalStepperButton` | 236 | 15% lime or 3% white circle | **Secondary** | Tactile stepper |
| Milestones dialog | 266 | `ProgressDialog` | **Secondary** | ✅ Inherits glass dialog |
| Goal details dialog | 329 | `ProgressDialog` | **Secondary** | ✅ Inherits glass dialog |
| Info dialog | 394 | `ProgressDialog` | **Secondary** | ✅ Inherits glass dialog |

`feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/ProgressOverviewTab.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| `FocusTreeCard` | 118 | Green gradient art card | **Secondary** | Glass rim/text pod only |
| `OverviewChartCard` | 233 | `ProgressGlassCard` | **Secondary** | Shell glass, flat chart |
| `KeyInsightsCard` | 312 | `ProgressGlassCard` | **Secondary** | Shell glass, flat rows |

`feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/ProgressFocusTab.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| `FocusChartCard` | 144 | `ProgressGlassCard` | **Secondary** | Shell glass, flat bars |
| Focus breakdown card | 96 | `ProgressGlassCard` | **Secondary** | Shell glass, flat donut |
| `FocusDetailTile` | 208 | `ProgressGlassCard` | **Secondary** | Rim/press only |

`feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/ProgressStreakTab.kt` and `ProgressStreakComponents.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| `StreakInsightsCard` | 148 | `ProgressGlassCard` | **Secondary** | Shell glass |
| `StreakInsightTile` | 223 | Tiny 3.5% tile | **Avoid** | Tiny text |
| `ProgressStreakCalendarCard` | 51 | `ProgressGlassCard` and grid | **Secondary** | Shell/header only |
| `CalendarArrow` | 178 | Transparent icon button | **Avoid** | Nested control |
| `CalendarDayCell` | 225 | 30dp state circle | **Avoid** | Data encoding |
| `ProgressMilestoneCard` | 273 | `ProgressGlassCard` and timeline | **Secondary** | Shell glass, flat nodes |
| Milestone nodes | 310 | Small state circles | **Avoid** | Status encoding |

`feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/ProgressGoalsTab.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| `GoalsListCard` | 106 | `ProgressGlassCard` | **Secondary** | Shell glass |
| `GoalRow` | 157 | 2.8% white row | **Secondary** | Rim/press only |
| `GoalCategoriesCard` | 227 | `ProgressGlassCard` | **Secondary** | Shell glass |
| `GoalCategoryTile` | 259 | 2.8% white tile | **Avoid** | Micro nested tile |

### Activities

`feature/activities/src/commonMain/kotlin/com/littlebridge/nudgey/feature/activities/ActivityComponents.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| `ActivityCircleButton` | 115 | ✅ Backdrop glass circle (delivered 2026-10-29) | **Primary** | Done — back/favorite/share/close |
| `ActivityTopBar` | 151 | Transparent row | **Secondary** | Only if sticky |
| `ActivitySearchField` | 230 | ✅ Backdrop glass capsule (delivered 2026-10-29) | **Primary** | Done — search over page art |
| `ActivityCategoryRail` / `CategoryTile` | 267 / 301 | Solid selected, 90% unselected | **Secondary** | Glass unselected only |
| `ActivityPill` | 398 | ✅ Backdrop glass pill (delivered 2026-10-29) | **Primary** | Done — over card/detail imagery |
| `FeaturedActivityCard` | 470 | Opaque 24dp card | **Secondary** | Footer/overlay accents only |
| `QuickPickCard` | 546 | Opaque 20dp card | **Secondary** | Subtle glass, opaque text block |
| `GridActivityCard` | 628 | Repeated opaque cards | **Avoid** | Dense repeated glass |
| `ActivityPrimaryButton` | 716 | Solid lime capsule | **Avoid** | Primary CTA |
| `ActivityEmptyState` | 755 | 72% surface card | **Secondary** | Glass shell, opaque copy |

`feature/activities/src/commonMain/kotlin/com/littlebridge/nudgey/feature/activities/ActivityLandingScreen.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| Filter `ModalBottomSheet` | 213 | Opaque sheet | **Secondary** | Glass sheet, solid Apply |
| Quick-pick rail | 190 / 195 | Opaque cards | **Secondary** | Accent glass only |

`feature/activities/src/commonMain/kotlin/com/littlebridge/nudgey/feature/activities/AllActivitiesScreen.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| `DurationRail` | 239 | Solid selected, solid unselected | **Secondary** | Glass unselected only |
| `SortMenu` / dropdown | 275 / 303 | Text trigger, opaque menu | **Secondary** | Glass container, solid rows |
| Filter `ModalBottomSheet` | 206 | Opaque sheet | **Secondary** | Glass sheet, solid Apply |

`feature/activities/src/commonMain/kotlin/com/littlebridge/nudgey/feature/activities/ActivityDetailScreen.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| Detail top-bar scrim | 110-300 | ✅ Backdrop glass bar when scrolled (delivered 2026-10-29) | **Primary** | Done — zero-radius corner shape with a solid backing for readability |
| `ActivityMetrics` / `Metric` | 368 / 391 | ✅ Backdrop glass panel (delivered 2026-10-29) | **Primary** | Done — opaque values |
| `ActivityStepRow` | 386 | Text and connector | **Secondary** | Glass number badges or one container |
| Pinned start bar | 292 / 309 | ✅ Backdrop glass dock (delivered 2026-10-29) | **Primary** | Done — CTA remains solid |

`feature/activities/src/commonMain/kotlin/com/littlebridge/nudgey/feature/activities/ActivitySessionScreen.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| Close control | 111 | ✅ Backdrop glass circle (delivered 2026-10-29) | **Secondary** | Done — glass close, unmistakable |
| Timer halo / ring | 130 / 302 | Radial gradient and canvas arcs | **Secondary** | Glass rim only; do not cover digits |
| `SessionGuidance` | 279 | ✅ Backdrop glass panel (delivered 2026-10-29) | **Primary** | Done — floating instruction panel over art |
| Pause/resume CTA | 199 | Solid lime capsule | **Avoid** | Primary control |
| End text action | 212 | Text only | **Avoid** | Low emphasis |
| End dialog | 228 | ✅ Shared glass dialog (delivered 2026-10-29) | **Primary** | Done — glass shell, solid destructive action |

`feature/activities/src/commonMain/kotlin/com/littlebridge/nudgey/feature/activities/ActivityCompletionScreen.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| `ActivityTopBar` | 134 | ✅ Backdrop glass controls (delivered 2026-10-29) | **Secondary** | Done — glass chrome |
| Check badge | 143-169 | Canvas disc and ring | **Secondary** | Glass halo only |
| `CompletionMetrics` | 258 | ✅ Backdrop glass panel (delivered 2026-10-29) | **Primary** | Done — reward summary glass |
| Done outline button | 213 | Transparent bordered pill | **Secondary** | Glass fill, keep text |
| Find-another CTA | 228 | Solid lime capsule | **Avoid** | Primary action |

### Notifications

`feature/notifications/src/commonMain/kotlin/com/littlebridge/nudgey/feature/notifications/NotificationsScreen.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| `NotificationTopBar` container | 245 | Flat row | **Secondary** | Only if sticky |
| Back button | 290 | ✅ Backdrop glass circle (delivered 2026-10-29) | **Primary** | Done — floating navigation |
| Overflow button/menu | 282 / 290 | Bare icon, opaque menu | **Secondary** | Glass hit area; solid menu rows |
| Clear-all dialog | 211 | Opaque dialog | **Primary** | Glass shell, solid destructive action |
| `NotificationFilters` chips | 316 / 326-346 | ✅ Glass unselected chips (delivered 2026-10-29) | **Secondary** | Done — selected chip stays solid |
| `PermissionBanner` | 434 | ✅ Backdrop glass prompt (delivered 2026-10-29) | **Primary** | Done — inline glass prompt |
| `NotificationCard` | 562 | ✅ Strengthened unread lime rim/gradient (delivered 2026-10-29) | **Secondary** | Done — read cards stay flat |
| Card overflow menu | 641 / 653 | Bare icon, opaque menu | **Secondary** | Glass container |
| `NotificationActionButton` | 717 | Solid lime pill | **Avoid** | Inline CTA |
| `GroupHeader` | 539 | Dot and text | **Avoid** | No surface |
| `BenefitCard` | 792 | 82% surface card | **Secondary** | Glass shell |
| All-caught-up shelf | 885 / 913 | 82% surface panel | **Secondary** | Glass shelf |
| `RecommendationCard` | 927 | Opaque 16dp card | **Secondary** | Glass text strip |
| `CategoryEmptyState` | 1007 | 80% surface card | **Secondary** | Glass shell |
| `NotificationsOffState` | 963 | Bare centered column | **Secondary** | Optional glass panel |
| `NotificationPrimaryButton` | 1091 | Solid lime capsule | **Avoid** | Primary CTA |
| Loading/error | 1051 / 1058 | Bare states | **Avoid** | No depth benefit |

### Focus

`feature/focus/src/commonMain/kotlin/com/littlebridge/nudgey/feature/focus/FocusScreen.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| `FocusScreen` backdrop / ambient layer | 151 / 304 | Full-bleed forest and animated haze | **Avoid** | Backdrop source |
| Close controls | 413, 773, 903 | ✅ Backdrop glass circles (delivered 2026-10-29) | **Primary** | Done — shared glass close button |
| `FocusTimerRing` | 488 / 507 / 556 | ✅ Glass disc/rim behind time (delivered 2026-10-29) | **Primary** | Done — digits remain unobstructed |
| `FocusControlPanel` | 598 / 609 | ✅ Backdrop glass deck (delivered 2026-10-29) | **Primary** | Done — main control deck |
| Central pause/resume | 587 | Solid lime gradient circle | **Secondary** | Glass bevel around solid core |
| `FocusControlItem` | 631 / 662 | 7% white circles | **Secondary** | Subtle chips inside panel |
| `FocusQuoteCard` | 772 | ✅ Backdrop glass quote (delivered 2026-10-29) | **Secondary** | Done — floating glass quote |
| Break pause/resume | 746 / 829 | Solid lime pill | **Secondary** | Glass rim only |
| Break skip | 746 / 863 | Text only | **Avoid** | Low-emphasis escape |
| Completed continue | 875 / 982 | Solid lime pill | **Secondary** | Glass rim only |
| `CompletionStatsCard` | 1130 | ✅ Backdrop glass results card (delivered 2026-10-29) | **Secondary** | Done |
| Completion stat circles | 1067 / 1078 | 6% white circles | **Avoid** | Nested micro-glass |
| `FocusErrorContent` | 1243 | ✅ Backdrop glass error card (delivered 2026-10-29) | **Primary** | Done — solid retry inside the card |
| Retry button | 1161 | Solid lime pill | **Avoid** | Keep solid inside card |
| `FocusDialog` | 1192 | ✅ Shared glass dialog (delivered 2026-10-29) | **Primary** | Done — glass modal |

### Auth, onboarding, and splash

`feature/auth/src/commonMain/kotlin/com/littlebridge/nudgey/feature/auth/LoginScreen.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| `LoginContent` form container | 49 | Bare centered column | **Secondary** | Only with a real backdrop |
| Text fields | 83, 92, 104 | Default outlined fields | **Avoid** | Maximum contrast needed |
| Submit button | 126 | Default filled button | **Secondary** | Tinted glass rim, strong fill |
| Error text | 117 | Plain error text | **Secondary** | Compact glass error banner |
| Mode toggle | 147 | Text button | **Avoid** | Low emphasis |

`app/src/main/kotlin/com/littlebridge/nudgey/ValuePropositionScreen.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| Page indicator | 79 / 175 | ✅ Glass capsule (delivered 2026-10-29) | **Primary** | Done — glass capsule over artwork |
| CTA button | 195 | Solid emerald button | **Secondary** | Glass rim, solid fill |
| `PagerArrow` | 214 | ✅ Glass arrow control (delivered 2026-10-29) | **Secondary** | Done |
| Bottom scrim | 131 | Gradient scrim | **Avoid** | Required for contrast |

`app/src/main/kotlin/com/littlebridge/nudgey/SplashScreen.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| Logo | 38 / 82-88 | ✅ Glass medallion ring (delivered 2026-10-29) | **Primary** | Done — radial highlight and rim |
| Tagline | 90 | Plain text | **Avoid** | Keep clean |
| Background | 53 / 59 | Splash art and gradient | **Avoid** | Backdrop source |

### Global and shared UI

| Candidate | Location | Current treatment | Priority | Notes |
|---|---|---|---|---|
| Main snackbar host | `NudgeyApp.kt` | ✅ Glass snackbar host (delivered 2026-10-29) | **Secondary** | Done — above the floating nav |
| Feature snackbar hosts | Activity screens | ✅ Glass snackbar host (delivered 2026-10-29) | **Secondary** | Done — centralized style |
| `NoFeaturesEnabled` | `NudgeyApp.kt` | Bare text and default button | **Secondary** | Optional glass empty state |
| `ErrorState` | `StateViews.kt` | ✅ Glass recovery card (delivered 2026-10-29) | **Primary** | Done |
| `EmptyState` | `StateViews.kt` | ✅ Glass empty card (delivered 2026-10-29) | **Secondary** | Done |
| `LoadingState` | `StateViews.kt` | ✅ Glass loading capsule (delivered 2026-10-29) | **Secondary** | Done |
| `NudgeyBottomNavigationBar` | `NudgeyBottomNavigationBar.kt:124` | Real liquid glass | **Avoid modification** | Reference implementation; file is locked |

## What to keep solid

- Page backdrops and hero artwork.
- Primary CTA fills: Start Focus, pause/resume, retry, Apply, Save, Done, Find another.
- Text fields, progress bars, charts, donut arcs, badges, tiny status chips.
- Dense repeated lists: activity grid, notification feed, mission history, goal rows.
- Calendar day cells and milestone nodes.
- Nested content inside an already-glassed shell.
- The locked bottom navigation.

## Backdrop architecture

Current plumbing:

- `NudgeyApp.kt:148` creates the root `navBackdrop`.
- `NudgeyApp.kt:356` applies `layerBackdrop` to the `NavHost`; `:759` passes it to the bottom nav only.
- `HomeScreen.kt:174` captures a screen backdrop and applies it at `:177`; Home glass modifiers receive it as a parameter.
- `SettingsComponents.kt:256` captures a screen backdrop for Settings/Profile/Focus Mode settings and exposes it through `LocalSettingsGlassBackdrop` (`:117`).
- `MissionsComponents.kt:135` captures a screen backdrop and provides `LocalMissionGlassBackdrop`.
- `ProgressComponents.kt:109` captures a screen backdrop and provides `LocalProgressGlassBackdrop`.
- `ActivityComponents.kt:94` captures a screen backdrop and provides `LocalActivityGlassBackdrop`.
- `NotificationsScreen.kt` captures a backdrop and passes it to `NotificationTopBar`.
- `FocusScreen.kt` captures a backdrop and passes it to the content and dialog layers.

Recommended:

1. Create one `LayerBackdrop` per screen or reuse the root one.
2. Apply `layerBackdrop` to the screen's background/scroll content.
3. Pass the backdrop into shared glass primitives:
   - `nudgeyGlassSurface`
   - `nudgeyGlassCircle`
   - `NudgeyGlassDialog`
   - optional `GlassPill`
   - `GlassSnackbar`
4. For screens with flat backgrounds, add an ambient bloom or limit glass to floating chrome.
5. Keep a single backdrop source per screen; do not create a backdrop for every card.

## Performance guardrails

- Home has a continuously animating focus-card glow; a live backdrop over it recaptures every frame. Reserve `drawBackdrop` for a few surfaces there.
- Missions and Progress now sample the same screen backdrop across multiple cards; verify frame time on API 29/30 and downgrade repeated cards to static glass if needed.
- Avoid per-row `drawBackdrop` in LazyColumn/LazyRow. Use a static translucent glass style or one shared backdrop for the whole list.
- Prefer one real glass shell plus flat inner content over nested glass layers.
- Test Android API 29/30 fallback behavior; effects degrade below API 31.
- Validate text contrast after lowering surface tint.
- Keep the bottom nav as the only always-on animated glass surface unless performance is measured.

## Recommended rollout

### Phase 1 — Shared primitives and high-value chrome

Status: **Completed 2026-10-29.**

- ✅ Upgrade `GlassSection` — delivered 2026-10-29.
- ✅ Upgrade `MissionGlassSection` and `ProgressGlassCard` — delivered 2026-10-29.
- ✅ Upgrade the shared dialogs: Settings, Missions, Progress, and Focus — delivered 2026-10-29.
- ✅ Upgrade circular controls: settings back, missions back/help, activity circle, notification back, and focus close — delivered 2026-10-29.
- ✅ Upgrade Home header circles, `StatCard`, and `ActivityCard` — delivered 2026-10-29.
- ✅ Add shared primitives: `nudgeyGlassSurface`, `nudgeyGlassCircle`, `nudgeyGlassPill`, and `NudgeyGlassDialog` — delivered 2026-10-29.

### Phase 2 — Navigation and filter chrome

Status: **Completed 2026-10-29.**

- ✅ `SelectionPill`, `CustomPill`, `StepperButton` — delivered 2026-10-29.
- ✅ `ProgressTabs`, `ProgressDateChip`, `ProgressSegmentedControl` — delivered 2026-10-29.
- ✅ `MissionTabRow` — delivered 2026-10-29.
- ✅ Activity search field, pills, and detail top bar — delivered 2026-10-29.
- ✅ Notification permission banner, filter chips, and unread accent — delivered 2026-10-29.

### Phase 3 — Floating action and detail surfaces

Status: **Completed 2026-10-29.**

- ✅ Activity detail metrics and pinned Start dock — delivered 2026-10-29.
- ✅ Activity session guidance, completion metrics, and end dialog — delivered 2026-10-29.
- ✅ Focus timer disc, control panel, quote card, completion stats, and error card — delivered 2026-10-29.
- ✅ Mission pinned Start dock — delivered 2026-10-29.
- ✅ Profile stats, Focus Tree, and quote cards — delivered 2026-10-29.

### Phase 4 — Onboarding and global polish

Status: **Completed 2026-10-29.**

- ✅ Value proposition indicator and pager arrows — delivered 2026-10-29.
- ✅ Splash logo medallion — delivered 2026-10-29.
- ✅ Shared snackbar, loading, empty, and error states — delivered 2026-10-29.
- ✅ Performance/contrast pass on the available Android 16 device and iOS compile targets; API 29/30 visual fallback remains a documented follow-up.

## Success criteria

- Glass surfaces feel layered over real content, not like flat translucent panels.
- Primary actions and data remain high contrast.
- No screen uses more than a few real backdrop layers.
- Navigation, settings, dialogs, and floating controls share one visual language.
- Android API 29/30 and iOS retain acceptable fallback behavior.
