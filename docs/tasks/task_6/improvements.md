# Task 6 — Liquid Glass UI Expansion Opportunities

Date: 2026-10-29

## Purpose

This document maps every place in Nudgey where the `KMPLiquidGlass` backdrop treatment can be leveraged to improve UI/UX. It prioritizes reusable surfaces and floating chrome over dense content, and calls out locations where glass would hurt readability or performance.

Line numbers reflect the codebase at the time of this audit and may move as the code changes.

## Current state

- Real liquid glass currently exists only in the bottom navigation:
  - `core/designsystem/src/commonMain/kotlin/com/littlebridge/nudgey/core/designsystem/component/NudgeyBottomNavigationBar.kt:124`
  - `drawBackdrop` at `:153-202`
  - animated sheen at `:371`
- The backdrop is created once in `NudgeyApp.kt:148`, applied to the `NavHost` at `:356`, and passed only to the bottom nav at `:759`.
- No screen-level backdrop is exposed through a `CompositionLocal` or shared primitive yet.
- Several features already imitate glass with static gradients:
  - `SettingsComponents.kt:196` `GlassSection`
  - `MissionsComponents.kt:200` `MissionGlassSection`
  - `ProgressComponents.kt:314` `ProgressGlassCard`
- These static shells are the highest-leverage upgrade targets because one change lifts many screens.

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

Remaining Home candidates from the inventory below: `FocusCard` rim/reflection, `HeroChip`, sticky `HomeHeader`, and selective `ActivityCard` body treatment if a stronger glass read is desired.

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

## Design principles

1. Glass the floating layer, not the background.
2. Use one captured backdrop per screen; avoid one backdrop per list row.
3. Keep primary CTA fills, text fields, progress arcs, charts, and badges solid.
4. Use glass on the shell; keep inner rows, labels, and data flat.
5. Avoid nested glass-on-glass surfaces.
6. Reserve real `drawBackdrop` for high-value surfaces; use a lightweight static glass/sheen for repeated cards.
7. A meaningful backdrop must exist behind the glass. On flat screens, either add a hero/ambient bloom or limit glass to floating chrome.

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
| `feature/settings/src/commonMain/kotlin/com/littlebridge/nudgey/feature/settings/SettingsComponents.kt:196` `GlassSection` | Static dark gradient, 18dp shadow, teal border | Convert to a real backdrop glass shell with blur, vibrancy, lens, highlight, and inner shadow | Lifts Settings, Profile, and Focus Mode settings at once |
| `feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionsComponents.kt:200` `MissionGlassSection` | Static glass gradient and border | Shared real-glass shell for Missions | Lifts level card and mission detail cards |
| `feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/ProgressComponents.kt:314` `ProgressGlassCard` | Static glass gradient and border | Shared real-glass shell for Progress | Lifts charts, insights, calendar, goals, and metric cards |
| `feature/settings/src/commonMain/kotlin/com/littlebridge/nudgey/feature/settings/SettingsComponents.kt:537` `NudgeySettingsDialog` | Opaque custom dialog | Real glass dialog surface with a solid inner content backing | All Settings/Profile/Focus settings dialogs |
| `feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionsComponents.kt:229` `MissionDialog` | Opaque custom dialog | Glass shell, solid body | Missions help/level dialogs |
| `feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/ProgressComponents.kt:795` `ProgressDialog` | Opaque custom dialog | Glass shell, solid body | Date range, goals, milestones, goal details, info |
| `feature/focus/src/commonMain/kotlin/com/littlebridge/nudgey/feature/focus/FocusScreen.kt:1185` `FocusDialog` | Opaque `AlertDialog` | Custom glass dialog with solid action area | End-session, permission, and error decisions |
| `feature/settings/src/commonMain/kotlin/com/littlebridge/nudgey/feature/settings/SettingsComponents.kt:154` `SettingsHeroBackButton` | 80% opaque circle | Glass circle with rim and highlight | Settings, Profile, Focus settings |
| `feature/activities/src/commonMain/kotlin/com/littlebridge/nudgey/feature/activities/ActivityComponents.kt:100` `ActivityCircleButton` | 85% opaque circle | Glass circle with rim and highlight | Back, favorite, share, close across Activities |
| `feature/activities/src/commonMain/kotlin/com/littlebridge/nudgey/feature/activities/ActivityComponents.kt:202` `ActivitySearchField` | 92% opaque capsule | Glass search capsule over the page backdrop | Activity Landing and All Activities |
| `feature/activities/src/commonMain/kotlin/com/littlebridge/nudgey/feature/activities/ActivityComponents.kt:355` `ActivityPill` | 80% opaque capsule | Glass pill over imagery | Duration/category pills on cards and detail |
| `feature/settings/src/commonMain/kotlin/com/littlebridge/nudgey/feature/settings/SettingsComponents.kt:450` `SelectionPill` | Translucent tint and border | Glass pill with a crisp selected highlight | Duration and choice selectors |
| `feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/ProgressComponents.kt:404` `ProgressSegmentedControl` | Flat dark track, flat lime selected segment | Glass track with a selected lens | Repeated chart/goal filters |
| `feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionsComponents.kt:548` `MissionTabRow` | Flat glass track, solid lime selected pill | Glass track with a selected lens | Primary Missions filter |
| `core/designsystem/src/commonMain/kotlin/com/littlebridge/nudgey/core/designsystem/component/StateViews.kt:51` `ErrorState` | Bare text plus default button | Shared glass error card | Consistent recovery across the app |

## Screen catalog

### Home

`feature/home/src/commonMain/kotlin/com/littlebridge/nudgey/feature/home/HomeScreen.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| Notification icon button | 353 | 48dp circle, 40% dark fill, border | **Primary** | Floats over forest art; glass improves icon legibility and matches the nav |
| Profile icon button | 377 | 48dp circle, 40% dark fill, border | **Primary** | Pair with the notification button for one header control system |
| `HeroChip` | 549 | 36dp dark pill, 1dp border | **Primary** | Small info chips over the hero image |
| `StatCard` | 577 | 82dp raised surface, border, 4dp shadow | **Primary** | Focus-time and streak cards gain depth; keep numbers opaque |
| `FocusCard` / `FocusCardSurface` | 397 / 401 | Image, dark scrim, glow, strong shadow | **Secondary** | Add only a glass rim/reflection; keep the image and scrim |
| `HomeHeader` | 330 | Transparent row | **Secondary** | Only if the header becomes sticky |
| `ActivityCard` | 629 | Solid card with photo and text scrim | **Secondary** | Glass the body/edge only; keep the text scrim |
| `HomeBackdrop` | 292 | Full-bleed forest image and scrims | **Avoid** | This is the backdrop source |
| `StartFocusButton` | 483 | Solid lime gradient CTA | **Avoid** | Primary action needs maximum contrast |
| `See all` row | 255 | Text link | **Avoid** | Tertiary action; glass would over-promote it |

### Settings and Profile

`feature/settings/src/commonMain/kotlin/com/littlebridge/nudgey/feature/settings/SettingsScreen.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| `GlassSection` instances | 142, 152, 209, 266, 304, 333 | Static glass cards | **Primary** | Upgrade the shared primitive once |
| Shared dialogs | 373, 662, 679, 706, 751, 808, 829, 852, 900 | Shared opaque dialog | **Primary** | Upgrade `NudgeySettingsDialog` once |
| `SettingsNotificationsDialog` permission row | 760-783 | 5% white rounded row | **Secondary** | Nested status card; keep body text opaque |
| Premium benefit circles | 719-732 | 14% lime circles | **Avoid** | Too small for refraction |
| Section labels, dividers, about lines, developer rows | 140, 150, 207, 264, 302, 882, 916-944 | Text and hairlines | **Avoid** | No surface benefit |

`feature/settings/src/commonMain/kotlin/com/littlebridge/nudgey/feature/settings/SettingsComponents.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| `SettingsBackdrop` / `SettingsPage` | 101 / 126 | Forest image and scroll host | **Avoid** | Backdrop source |
| `GlassSection` | 196 | Static glass shell | **Primary** | Main grouped-card surface |
| `SettingsHeroBackButton` | 154 | Opaque glass-soft circle | **Primary** | Floating control over hero art |
| `SettingsIconTile` | 241 / 260 | Small gradient tile | **Secondary** | Use sparingly; avoid every row |
| `SettingsRow`, `SettingsToggleRow`, switch | 300, 354, 406 | Transparent rows; solid switch | **Avoid** | Already inside a glass section |
| `SelectionPill` | 450 | Translucent pill and border | **Primary** | Main selection control |
| `NudgeySettingsDialog` | 537 | Opaque dialog | **Primary** | All modals inherit |
| Dialog close button | 581 | 6% white circle | **Primary** | Small glass circle |
| `SettingsDialogAction` | 614 | Primary gradient / secondary ghost | **Secondary** | Only the secondary variant should be glass |
| `SettingsChoiceRow` | 653 | Tinted row | **Secondary** | Subtle selected-state glass only |

`feature/settings/src/commonMain/kotlin/com/littlebridge/nudgey/feature/settings/ProfileScreen.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| `ProfileHero` | 190 | Open hero with portrait | **Secondary** | Only a glass identity capsule or rim; do not blur the portrait |
| Avatar ring | 240-268 | Gradient ring and glow | **Secondary** | Glass rim only |
| `ProfileHeroSettingsButton` | 309 | Opaque glass-soft circle | **Primary** | Top-right floating control |
| `ProfileStatsCard` | 334 | `GlassSection` around four stats | **Primary** | Inherits the shared upgrade |
| `FocusTreeCard` | 426 | Image-led gradient card | **Secondary** | Glass rim/sheen only; keep text contrast |
| `ProfileQuoteCard` | 554 | `GlassSection` | **Primary** | Natural glass surface |
| Profile dialogs | 586, 703, 790, 850, 885, 940 | Shared dialog | **Primary** | Inherit the dialog upgrade |
| `ProfileStat`, dividers, stat lines, bars | 376, 416, 741, 756 | Flat content | **Avoid** | Keep data flat |

`feature/settings/src/commonMain/kotlin/com/littlebridge/nudgey/feature/settings/FocusModeSettingsScreen.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| `FocusSettingsHero` | 245 | Hero image | **Avoid** | Art source |
| `DurationSelector` | 325 | Transparent column | **Avoid** | Pills carry the interaction |
| `CustomPill` | 372 | Translucent pill | **Primary** | Match `SelectionPill` |
| `FocusAboutCard` | 426 | `GlassSection` | **Primary** | Inherits the shared upgrade |
| `CustomNumberDialog` | 467 | Shared dialog | **Primary** | Inherits the dialog upgrade |
| `StepperButton` | 529 | 6.5% white circle | **Primary** | Tactile glass stepper |

### Missions

`feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionsScreen.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| `MissionsHero` | 157 | Full-bleed sapling art | **Avoid** | Backdrop source |
| `EmptyMissionMessage` | 372 | 3.5% white panel | **Avoid** | Empty states should recede |

`feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionsComponents.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| `MissionsBackdrop` | 97 | Full-screen forest image | **Avoid** | Backdrop source |
| `MissionsBackButton` | 150 | 80% opaque circle | **Primary** | Floating hero control |
| `MissionsHelpButton` | 175 | 80% opaque circle | **Primary** | Pair with the back button |
| `MissionGlassSection` | 200 | Static glass shell | **Primary** | Shared Missions primitive |
| `MissionDialog` | 229 | Opaque dialog | **Secondary** | Glass shell, solid body |
| `MissionDialogButton` | 303 | Primary gradient / ghost secondary | **Secondary** | Only ghost variant |
| `MissionPrimaryButton` | 338 | Solid lime CTA | **Avoid** | Keep solid |
| `MissionSecondaryButton` | 385 | 5.5% white fill | **Primary** | Good glass action |
| `MissionIconTile` | 410 | Small gradient tile | **Avoid** | Too small for refraction |
| `MissionProgressBar` | 438 | Flat track and fill | **Avoid** | Data clarity |
| `MissionXpPill` | 463 | Tiny tinted pill | **Avoid** | Micro-text |
| `MissionTabRow` | 548 | Glass-soft track, solid selected pill | **Primary** | Primary filter control |
| `MissionLevelCard` | 598 | `MissionGlassSection` and icon tile | **Primary** | Highest-impact Missions card |
| `MissionCard` | 663 | Static glass card | **Secondary** | Rim/sheen or press state only |
| `SpecialMissionCard` | 763 | Art card with green gradients | **Secondary** | Glass rim only; keep art |
| `MissionHistoryCard` | 860 | Flat glass archive row | **Avoid** | Fast scanning |
| `MissionPeriodPill` | 934 | Tiny tinted pill | **Avoid** | Micro status |

`feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionDetailScreen.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| `MissionDetailHero` | 139 | Radial glow and sapling art | **Avoid** | Art source |
| `MissionProgressCard` | 188 | `MissionGlassSection` | **Secondary** | Shell glass, flat bar |
| `MissionCompletedCard` | 223 | Lime tint and solid check | **Avoid** | Success semantics |
| `ManualMissionCard` | 257 | `MissionGlassSection` | **Secondary** | Shell glass |
| `MissionStepRow` | 286 | Small glass circles and connector | **Avoid** | Timeline nodes |
| `MissionWhyCard` | 346 | `MissionGlassSection` | **Secondary** | Soft glass frame |
| Start Focus CTA | 129 | Solid lime button at end of scroll | **Primary** | Pin it in a glass bottom dock; keep the fill solid |

### Progress

`feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/ProgressComponents.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| `ProgressPage` backdrop | 96 / 102 | Forest image and gradient | **Avoid** | Backdrop source |
| `ProgressHeader` | 142 | Hero art | **Avoid** | Art source |
| `ProgressDateChip` | 227 | Glass-soft pill | **Primary** | Floating range filter |
| `ProgressTabs` | 268 | Glass-soft track, solid selected tab | **Primary** | Top-level navigation |
| `ProgressGlassCard` | 314 | Static glass shell | **Primary** | Shared card primitive |
| `ProgressSegmentedControl` | 404 | Flat dark track, flat selected segment | **Primary** | Repeated chart/goal filter |
| `ProgressMetricCard` | 486 | Static glass tile | **Secondary** | Batch/one treatment, not per-card blur |
| `ProgressInsightRow` | 663 | Glass-soft clickable row | **Secondary** | Rim/press only |
| `ProgressQuoteCard` | 723 | Green gradient and art | **Secondary** | Rim/sheen only |
| `ProgressDialog` | 795 | Opaque dialog | **Secondary** | Shell glass, solid body |
| `ProgressDialogAction` | 867 | Solid lime CTA | **Avoid** | Keep solid |
| `ProgressOptionRow` | 898 | Tinted selection row | **Avoid** | Nested in dialog |
| Loading/error/empty | 936, 957, 1002 | Utility states | **Avoid** | No depth benefit |
| Trend chip, icon tile, track bar | 574, 614, 640 | Micro/data surfaces | **Avoid** | Legibility |

`feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/ProgressScreen.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| Date range dialog | 152 | `ProgressDialog` | **Secondary** | Shell only |
| Manage goals dialog | 173 | `ProgressDialog` | **Secondary** | Shell only |
| `GoalStepperButton` | 236 | 15% lime or 3% white circle | **Secondary** | Tactile stepper |
| Milestones dialog | 266 | `ProgressDialog` | **Secondary** | Shell only |
| Goal details dialog | 329 | `ProgressDialog` | **Secondary** | Shell only |
| Info dialog | 394 | `ProgressDialog` | **Secondary** | Shell only |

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
| `ActivityCircleButton` | 100 | 85% opaque circle | **Primary** | Back/favorite/share/close |
| `ActivityTopBar` | 151 | Transparent row | **Secondary** | Only if sticky |
| `ActivitySearchField` | 202 | 92% opaque capsule | **Primary** | Search over page art |
| `ActivityCategoryRail` / `CategoryTile` | 267 / 301 | Solid selected, 90% unselected | **Secondary** | Glass unselected only |
| `ActivityPill` | 355 | 80% opaque capsule | **Primary** | Over card/detail imagery |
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
| Detail top-bar scrim | 275-290 | Animated transparent-to-solid scrim | **Primary** | Glass bar over hero |
| `ActivityMetrics` / `Metric` | 330 / 353 | 90% surface panel | **Primary** | Glass panel, opaque values |
| `ActivityStepRow` | 386 | Text and connector | **Secondary** | Glass number badges or one container |
| Pinned start bar | 292 / 309 | Gradient scrim and solid CTA | **Primary** | Glass dock; keep CTA solid |

`feature/activities/src/commonMain/kotlin/com/littlebridge/nudgey/feature/activities/ActivitySessionScreen.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| Close control | 109 | 85% opaque circle | **Secondary** | Glass close, unmistakable |
| Timer halo / ring | 130 / 302 | Radial gradient and canvas arcs | **Secondary** | Glass rim only; do not cover digits |
| `SessionGuidance` | 267 | 70% surface card | **Primary** | Floating instruction panel over art |
| Pause/resume CTA | 199 | Solid lime capsule | **Avoid** | Primary control |
| End text action | 212 | Text only | **Avoid** | Low emphasis |
| End dialog | 226 | Opaque dialog | **Primary** | Glass shell, solid destructive action |

`feature/activities/src/commonMain/kotlin/com/littlebridge/nudgey/feature/activities/ActivityCompletionScreen.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| `ActivityTopBar` | 134 | Circle controls | **Secondary** | Glass chrome |
| Check badge | 143-169 | Canvas disc and ring | **Secondary** | Glass halo only |
| `CompletionMetrics` | 257 | 90% surface panel | **Primary** | Reward summary glass |
| Done outline button | 213 | Transparent bordered pill | **Secondary** | Glass fill, keep text |
| Find-another CTA | 228 | Solid lime capsule | **Avoid** | Primary action |

### Notifications

`feature/notifications/src/commonMain/kotlin/com/littlebridge/nudgey/feature/notifications/NotificationsScreen.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| `NotificationTopBar` container | 245 | Flat row | **Secondary** | Only if sticky |
| Back button | 258 | 90% opaque circle | **Primary** | Floating navigation |
| Overflow button/menu | 282 / 290 | Bare icon, opaque menu | **Secondary** | Glass hit area; solid menu rows |
| Clear-all dialog | 211 | Opaque dialog | **Primary** | Glass shell, solid destructive action |
| `NotificationFilters` chips | 316 / 326-346 | Solid selected, solid unselected | **Secondary** | Glass unselected only |
| `PermissionBanner` | 434 | Elevated-to-surface gradient | **Primary** | Inline glass prompt |
| `NotificationCard` | 562 | Opaque read/unread cards | **Secondary** | Unread accent/rim only |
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
| Close controls | 398, 746, 875 | Bare transparent 48dp circles | **Primary** | Shared glass close button |
| `FocusTimerRing` | 457 / 478 / 526 | Transparent center, canvas ring | **Primary** | Glass disc/rim behind time |
| `FocusControlPanel` | 550 / 561 | 66% surface panel | **Primary** | Main faux-glass control deck |
| Central pause/resume | 587 | Solid lime gradient circle | **Secondary** | Glass bevel around solid core |
| `FocusControlItem` | 631 / 662 | 7% white circles | **Secondary** | Subtle chips inside panel |
| `FocusQuoteCard` | 707 / 708 | 54% surface card | **Secondary** | Floating glass quote |
| Break pause/resume | 746 / 829 | Solid lime pill | **Secondary** | Glass rim only |
| Break skip | 746 / 863 | Text only | **Avoid** | Low-emphasis escape |
| Completed continue | 875 / 982 | Solid lime pill | **Secondary** | Glass rim only |
| `CompletionStatsCard` | 1024 / 1029 | 70% surface card | **Secondary** | Glass results card |
| Completion stat circles | 1067 / 1078 | 6% white circles | **Avoid** | Nested micro-glass |
| `FocusErrorContent` | 1119 | Bare error column | **Primary** | Glass error card |
| Retry button | 1161 | Solid lime pill | **Avoid** | Keep solid inside card |
| `FocusDialog` | 1185 | Opaque dialog | **Primary** | Glass modal |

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
| Page indicator | 79 / 175 | 85% opaque pill | **Primary** | Glass capsule over artwork |
| CTA button | 195 | Solid emerald button | **Secondary** | Glass rim, solid fill |
| `PagerArrow` | 214 | 28% dark circle | **Secondary** | Glass arrow control |
| Bottom scrim | 131 | Gradient scrim | **Avoid** | Required for contrast |

`app/src/main/kotlin/com/littlebridge/nudgey/SplashScreen.kt`

| Candidate | Line | Current treatment | Priority | Notes |
|---|---:|---|---|---|
| Logo | 38 / 82-88 | 132dp image with shadow | **Primary** | Glass medallion/ring behind logo |
| Tagline | 90 | Plain text | **Avoid** | Keep clean |
| Background | 53 / 59 | Splash art and gradient | **Avoid** | Backdrop source |

### Global and shared UI

| Candidate | Location | Current treatment | Priority | Notes |
|---|---|---|---|---|
| Main snackbar host | `app/src/main/kotlin/com/littlebridge/nudgey/NudgeyApp.kt:339` | Default M3 snackbar | **Secondary** | Custom glass snackbar above nav |
| Feature snackbar hosts | `AllActivitiesScreen.kt:199`, `ActivityDetailScreen.kt:322`, `ActivitySessionScreen.kt:259`, `ActivityLandingScreen.kt:206`, `ActivityCompletionScreen.kt:249` | Default M3 snackbars | **Secondary** | Centralize one glass style |
| `NoFeaturesEnabled` | `NudgeyApp.kt:768` | Bare text and default button | **Secondary** | Shared glass empty state |
| `ErrorState` | `StateViews.kt:51` | Bare text and button | **Primary** | Shared recovery surface |
| `EmptyState` | `StateViews.kt:33` | Bare text | **Secondary** | Lightweight glass card |
| `LoadingState` | `StateViews.kt:21` | Bare spinner | **Secondary** | Small glass capsule |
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

- `NudgeyApp.kt:148` creates `navBackdrop`.
- `NudgeyApp.kt:356` applies `layerBackdrop` to the `NavHost`.
- `NudgeyApp.kt:759` passes it to the bottom nav only.

Recommended:

1. Create one `LayerBackdrop` per screen or reuse the root one.
2. Apply `layerBackdrop` to the screen's background/scroll content.
3. Pass the backdrop into shared glass primitives:
   - `GlassSurface`
   - `GlassCircleButton`
   - `GlassPill`
   - `GlassDialog`
   - `GlassSnackbar`
4. For screens with flat backgrounds, add an ambient bloom or limit glass to floating chrome.
5. Keep a single backdrop source per screen; do not create a backdrop for every card.

## Performance guardrails

- Home has a continuously animating focus-card glow; a live backdrop over it recaptures every frame. Reserve `drawBackdrop` for a few surfaces there.
- Avoid per-row `drawBackdrop` in LazyColumn/LazyRow. Use a static translucent glass style or one shared backdrop for the whole list.
- Prefer one real glass shell plus flat inner content over nested glass layers.
- Test Android API 29/30 fallback behavior; effects degrade below API 31.
- Validate text contrast after lowering surface tint.
- Keep the bottom nav as the only always-on animated glass surface unless performance is measured.

## Recommended rollout

### Phase 1 — Shared primitives and high-value chrome

- Upgrade `GlassSection`, `MissionGlassSection`, and `ProgressGlassCard`.
- Upgrade the shared dialogs: Settings, Missions, Progress, Focus.
- Upgrade circular controls: settings back, missions back/help, activity circle, notification back, focus close.
- Upgrade Home header circles and `StatCard`.
- Add `GlassSurface` and `GlassCircleButton` to the design system.

### Phase 2 — Navigation and filter chrome

- `SelectionPill`, `CustomPill`, `StepperButton`.
- `ProgressTabs`, `ProgressDateChip`, `ProgressSegmentedControl`.
- `MissionTabRow`.
- Activity search field, pills, and detail top bar.
- Notification permission banner and unread-card accent.

### Phase 3 — Floating action and detail surfaces

- Activity detail metrics and pinned Start bar.
- Activity session guidance and completion metrics.
- Focus timer rim, control panel, quote card, completion stats, error card.
- Mission level card and pinned detail CTA dock.
- Profile stats and quote cards.

### Phase 4 — Onboarding and global polish

- Value proposition indicator and pager arrows.
- Splash logo medallion.
- Shared snackbar, loading, empty, and error states.
- Performance and contrast pass across Android and iOS.

## Success criteria

- Glass surfaces feel layered over real content, not like flat translucent panels.
- Primary actions and data remain high contrast.
- No screen uses more than a few real backdrop layers.
- Navigation, settings, dialogs, and floating controls share one visual language.
- Android API 29/30 and iOS retain acceptable fallback behavior.
