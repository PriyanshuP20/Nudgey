# Nudgey UI Inventory — Screens, States, Sheets & Dialogs

**Date:** 29 November 2026
**Method:** source scan of `app/`, `feature/`, `core/` (build outputs excluded). Counts are distinct user-facing composables/surfaces, not call sites.

**2026-11-29 note:** App Limits added a route/screen; Today is implemented but gated by
`Feature.TODAY` (off in the live config). The App Limits and audit findings are in
[`../reviews/2026-11-29-product-ux-audit.md`](../reviews/2026-11-29-product-ux-audit.md).

## Summary

| Category | Count |
|---|---|
| Navigation routes | **19** |
| Active screen composables | **22** (19 routes + Login, Splash, Value Proposition) |
| Unused screen composable | **1** (`TideGardenScreen`) |
| Unused screen-level composable | **1** (`HomeCheckInCard` — no call site) |
| Explicit screen state holders | **14** (`*UiState` / `State`) |
| Additional modal state machines | **4** (Settings 7, Progress 7, Focus permission 2, Update 2) |
| Material bottom sheets | **0** |
| Sheet-styled surfaces | **1** (`SoftUpdateSheet`) |
| Dialog surfaces | **34** (25 named composables + 9 inline/variant surfaces, including 3 shared wrappers) |

## 1. Screens

### Navigation destinations (19)

| Route | Screen | State holder |
|---|---|---|
| `home` | `HomeScreen` | local + `HomeCheckIn.State` |
| `today` | `TodayScreen` (behind `Feature.TODAY`; off in live config) | local + `TodayPlan` |
| `app-limits` | `AppLimitsScreen` (feature-flagged, live) | `AppLimitsUiState` |
| `settings` | `SettingsScreen` | `SettingsUiState` |
| `guest-upgrade` | `GuestUpgradeScreen` | reuses auth/guest state |
| `focus` | `FocusScreen` | `FocusUiState` |
| `focus-settings` | `FocusModeSettingsScreen` | `FocusSettingsUiState` |
| `profile` | `ProfileScreen` | `ProfileUiState` |
| `journal` | `JournalScreen` | local |
| `help` | `HelpScreen` | local |
| `missions` | `MissionsScreen` | `MissionsUiState` |
| `mission/{missionId}` | `MissionDetailScreen` | derived/local |
| `progress` | `ProgressScreen` | `ProgressUiState` + `ProgressOverlay` |
| `notifications` | `NotificationsScreen` | `NotificationsUiState` |
| `activities` | `ActivityLandingScreen` | `ActivityLandingUiState` |
| `activities/all` | `AllActivitiesScreen` | `AllActivitiesUiState` |
| `activities/detail/{id}` | `ActivityDetailScreen` | `ActivityDetailUiState` |
| `activities/session/{id}` | `ActivitySessionScreen` | `ActivitySessionUiState` |
| `activities/complete/{id}/{sessionId}` | `ActivityCompletionScreen` | `ActivityCompletionUiState` |

### Non-route screens (3)

| Screen | Where | State |
|---|---|---|
| `NudgeySplashScreen` | app entry / auth unknown | none |
| `ValuePropositionScreen` | `MainActivity` onboarding pager (step 1) | local pager state |
| `LoginScreen` | pre-auth | `LoginUiState` |

### Unused

| Screen file | Note |
|---|---|
| `TideGardenScreen.kt` | No `TideGardenScreen(` call site; Progress uses `TideGardenDialog` instead |

## 2. Screen states

14 explicit state holders:

| State holder | Screen | Notable states |
|---|---|---|
| `HomeCheckIn.State` | Home | `epochDay`, `mood` |
| `LoginUiState` | Login / Guest upgrade | form errors, action, `completed`, `linkCollision`, `googleLinkRequired`, `guestProgress` |
| `FocusUiState` | Focus | phase, remaining/progress, pause/break, `endSessionDialogVisible`, `permissionDialog`, `error`, completed session/stats, reflection |
| `FocusSettingsUiState` | Focus settings | loaded presets: durations, breaks, sound, animation, schedule, goal |
| `SettingsUiState` | Settings | permissions, account, language, theme, telemetry consent, feature flags, accessibility |
| `ProfileUiState` | Profile | account, avatar, stats, saving/error |
| `MissionsUiState` | Missions | loaded, XP/level, daily/weekly/special/completed/expired |
| `ProgressUiState` | Progress | tabs/data + overlay state |
| `NotificationsUiState` | Notifications | `permissionGranted`, `canRequest`, `denied`, `loaded`, `failed`, `refreshing`, category |
| `ActivityLandingUiState` | Activities landing | query/category/favorites/filters/error |
| `AllActivitiesUiState` | All activities | query/category/duration/sort/favorites/error |
| `ActivityDetailUiState` | Activity detail | favorite ids, error |
| `ActivitySessionUiState` | Activity session | loaded, remaining, progress, `paused`, `showEndDialog`, `completedSessionId`, error |
| `ActivityCompletionUiState` | Activity completion | loaded, activity/session/stats, favorites, error |

Additional state machines:

| State machine | Variants |
|---|---|
| `SettingsDialog` | 7: Notifications, Dnd, Appearance, Accessibility, Language, About, Developer |
| `ProgressOverlay` | 7: DateRange, ManageGoals, Milestones, MonthPicker, Garden, Info, GoalDetails |
| `FocusPermissionDialog` | 2: Notification silence, Notifications |
| `FocusToggleState` | 4: OFF, ON, PERMISSION_REQUIRED, ENABLING |
| Update gate | Force dialog + soft sheet + persisted dismissal |
| `BreathState` | Breathing animation state (not a screen state) |

Local-only screens (no explicit state holder): Splash, Value Proposition, Home, Today, Mission Detail, Journal, Help.

## 3. Bottom sheets

| Type | Count | Details |
|---|---|---|
| Material `ModalBottomSheet` / `BottomSheetScaffold` | **0** | No Material bottom-sheet implementation |
| Sheet-styled dialog | **1** | `SoftUpdateSheet` in `UpdateGate.kt` — visually a sheet, rendered as a dialog |

The Settings Appearance panel and Tide Garden detail are **dialogs**, not bottom sheets.

## 4. Dialogs

**34 dialog surfaces** across 8 areas. Shared wrappers: `NudgeySettingsDialog`, `NudgeyGlassDialog`, `ProgressDialog`.

| Area | Count | Surfaces |
|---|---|---|
| Settings | 16 | 7 settings dialogs (Notifications, DND, Appearance, Accessibility, Language, About, Developer), 4 account/data confirmations (delete account, log out, delete local data, export/import), `CustomNumberDialog`, `ProfileDetailsDialog`, 2 Help dialogs, 1 Journal dialog |
| Progress | 7 | `DateRangeDialog`, `ManageGoalsDialog`, `MonthPickerDialog`, `MilestonesDialog`, `TideGardenDialog`, `InfoDialog`, `GoalDetailsDialog` |
| Auth | 3 | `GoogleLinkDialog`, `GuestConfirmDialog`, `GuestProgressChoiceDialog` |
| Update | 2 | Force-update dialog, `SoftUpdateSheet` |
| Missions | 2 | `MissionDialog` + mission confirmation |
| Focus | 2 | End-session dialog, permission dialog |
| Activities | 1 | End-session / discard confirmation |
| Diagnostics | 1 | `FeatureDiagnosticsDialog` |

### Named dialog composables (25)

`NudgeySettingsDialog`, `NudgeyGlassDialog`, `ProgressDialog`, `CustomNumberDialog`, `DateRangeDialog`, `GoalDetailsDialog`, `InfoDialog`, `ManageGoalsDialog`, `MilestonesDialog`, `MonthPickerDialog`, `SettingsAboutDialog`, `SettingsAccessibilityDialog`, `SettingsActionInfoDialog`, `SettingsDeveloperDialog`, `SettingsLanguageDialog`, `SettingsNotificationsDialog`, `SettingsThemeDialog`, `TideGardenDialog`, `ProfileDetailsDialog`, `FeatureDiagnosticsDialog`, `FocusDialog`, `GoogleLinkDialog`, `GuestConfirmDialog`, `GuestProgressChoiceDialog`, `MissionDialog`.

### Inline/variant surfaces (9)

Update force dialog, soft sheet, mission confirmation, focus end/permission dialogs, activity end dialog, and settings direct confirmation dialogs (delete account, log out, delete local data, export/import).

## Notes

- Screens are counted once even when composed from multiple files.
- `NudgeySettingsDialog` / `NudgeyGlassDialog` / `ProgressDialog` are shared wrappers; they are included in the named count but not counted as separate user-facing destinations.
- The update gate is policy-driven: it can render a blocking dialog or the soft-update sheet.
- If a future change adds `ModalBottomSheet`, update this inventory and the test matrix.
