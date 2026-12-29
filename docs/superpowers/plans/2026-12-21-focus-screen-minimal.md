# Minimal Focus Screen Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Strip the focus session screen to timer + primary control + optional end, moving Block notifications and Keep me in focus into Settings → Focus Mode.

**Architecture:** FocusScreen stops composing header copy/presets/quote/dock toggles. The two session helpers become Focus Mode settings: `blockNotifications` is a local-only `FocusPreferences` field applied by FocusViewModel when a session starts (restored on the existing completion/cancel paths); `keepMeInFocus` already exists and is honored at session start. `FocusSystemController` moves from feature:focus to core:domain so Settings can depend on it cleanly.

**Tech Stack:** Kotlin Multiplatform + Compose, Koin, SQLDelight-backed FocusRepositoryImpl.

**Spec:** `docs/superpowers/specs/2026-12-21-focus-screen-minimal-design.md`

## Global Constraints

- Preserve tags/semantics: `focus_close`, `focus_pause_resume`, `focus_timer_ring`, `focus_state_label`, `focus_timer_pane`, `focus_controls_pane`, `focus_end_session`.
- Break and completion screens unchanged.
- `blockNotifications` is device-local: not in `SyncStore.preferencesPayload`, preserved by `applyRemote`.
- Two new localized description strings in EN/HI/ES; everything else reuses existing strings.
- Verify with host tests, lint, assemble, and LM-F100 captures (ready/running screen, Settings section).

## Review Focus

- 200% font / small screens: content must still scroll and reach Start + End session.
- Permission denied flows: toggling either helper must show the right dialog and not flip the switch on.
- Real session lifecycle: block-notifications silence is restored on completion, cancel, and app restart cleanup; `keepMeInFocus` reminder still starts when a session starts.
- Landscape/foldable layouts keep timer and controls panes side-by-side/around hinge.
- No dead toggles/state left in FocusScreen or Settings.

---

### Task 1: Move FocusSystemController to core:domain

**Files:**
- Create: `core/domain/src/commonMain/kotlin/com/littlebridge/nudgey/core/domain/focus/FocusSystemController.kt`
- Delete: `feature/focus/src/commonMain/kotlin/com/littlebridge/nudgey/feature/focus/session/FocusSystemController.kt`
- Modify imports in: `app/src/main/kotlin/com/littlebridge/nudgey/{NudgeyApp.kt,di/AppModules.kt,focus/AndroidFocusSystemController.kt,focus/FocusSessionService.kt,focus/notification/FocusNotificationActionReceiver.kt}`, `app/src/androidTest/.../CriticalFlowTest.kt`, `feature/focus/src/commonMain/.../FocusViewModel.kt`, `feature/focus/src/{commonTest,androidHostTest}/.../Focus*Test.kt`

- [ ] Move the interface as-is (package `com.littlebridge.nudgey.core.domain.focus`), update all imports from `feature.focus.session.FocusSystemController` to `core.domain.focus.FocusSystemController`.
- [ ] Verify: `./gradlew :core:domain:compileAndroidMain :feature:focus:compileAndroidMain :app:compileDebugKotlin --no-configuration-cache` succeeds.

### Task 2: Add local `blockNotifications` preference

**Files:**
- Modify: `core/domain/src/commonMain/kotlin/com/littlebridge/nudgey/core/domain/focus/FocusModels.kt`
- Modify: `core/data/src/commonMain/kotlin/com/littlebridge/nudgey/core/data/focus/FocusRepositoryImpl.kt`

- [ ] Add `val blockNotifications: Boolean = false` to `FocusPreferences`.
- [ ] In `FocusRepositoryImpl`: load via `preferenceBoolean(KEY_BLOCK_NOTIFICATIONS, false)`, persist `KEY_BLOCK_NOTIFICATIONS`, define `KEY_BLOCK_NOTIFICATIONS = "block_notifications"`, and in `applyRemote` preserve local value with `blockNotifications = preferenceBoolean(KEY_BLOCK_NOTIFICATIONS, preferences.blockNotifications)`.
- [ ] Do not add to `SyncStore.preferencesPayload`.

### Task 3: Minimal FocusScreen

**Files:**
- Modify: `feature/focus/src/commonMain/kotlin/com/littlebridge/nudgey/feature/focus/FocusScreen.kt`
- Modify: `app/src/androidTest/kotlin/com/littlebridge/nudgey/FoldPostureTest.kt` (update FocusScreen call sites to removed params)

- [ ] `FocusHeader`: only close button (keep tooltip, testTag `focus_close`, 48dp target); remove logo/eyebrow/title/subtitle.
- [ ] `FocusInProgressContent`: portrait uses centered column (`heightIn(min = maxHeight)` inside scroll) with optional intention pill, ring (slightly larger cap 360dp), primary control, optional End session (`RUNNING`/`PAUSED` only). Landscape/book/tabletop keep `focus_timer_pane`/`focus_controls_pane` panes with the same minimal child content.
- [ ] Add `FocusPrimaryControl` extracted from the old central 86dp/94dp button (keeps `focus_pause_resume` tag, Start/Pause/Resume icon + onClickLabel).
- [ ] Remove `FocusPresetSelector`, `FocusBottomDock`, `FocusControlPanel`, `FocusControlItem`, `FocusQuoteCard`, `FocusHeader` copy, preset/quote/note rendering, permission dialogs in FocusScreen, and the corresponding callbacks from `FocusRoute`/`FocusScreen`; update FoldPostureTest calls.
- [ ] Remove now-unused imports only.

### Task 4: FocusViewModel session-helper behaviour + dead toggle cleanup

**Files:**
- Modify: `feature/focus/src/commonMain/kotlin/com/littlebridge/nudgey/feature/focus/FocusViewModel.kt`
- Modify: `feature/focus/src/commonMain/kotlin/com/littlebridge/nudgey/feature/focus/FocusUiState.kt`
- Test: `feature/focus/src/androidHostTest/kotlin/com/littlebridge/nudgey/feature/focus/FocusViewModelTest.kt`

- [ ] Remove toggle/permission API (`toggleNotificationSilencing`, `toggleKeepMeInFocus`, `dismissPermissionDialog`, `openPermissionSettings`, `FocusPermissionDialog`, `FocusToggleState`, related UiState fields).
- [ ] Read `prefs.blockNotifications` on initialize; helper applies silence when a session starts or is restored active and `system.canSilenceNotifications()`/`!isNotificationSilencingActive()`.
- [ ] `refreshSystemStateInternal` keeps only the notification-permission reset of `keepRequested`/preference/stop reminder.
- [ ] `syncReminderService` uses `keepRequested || blockNotificationsEnabled || soundEnabled`.
- [ ] Tests: new FocusViewModelTest verifying `blockNotifications = true` triggers `silenceNotifications()` on start and `false` does not; existing FocusViewModelTest/Failure tests updated for FakeSystem tracking.
- [ ] Verify: `./gradlew :feature:focus:testAndroidHostTest` green.

### Task 5: Settings → Focus Mode controls

**Files:**
- Modify: `feature/settings/src/commonMain/kotlin/com/littlebridge/nudgey/feature/settings/FocusSettingsViewModel.kt`
- Modify: `feature/settings/src/commonMain/kotlin/com/littlebridge/nudgey/feature/settings/FocusModeSettingsScreen.kt`
- Modify: `core/localization/src/commonMain/composeResources/values{,-hi,-es}/strings.xml`
- Test: `feature/settings/src/commonTest/kotlin/com/littlebridge/nudgey/feature/settings/FocusSettingsViewModelTest.kt` (+ `kotlinx-coroutines-test` in `feature/settings/build.gradle.kts` commonTest if needed)

- [ ] ViewModel: inject `FocusSystemController`; add `blockNotifications`, `silenceAccessGranted`, `notificationsPermissionGranted` to UiState; load prefs + permission flags; `refreshPermissionState()`; `setBlockNotifications(enabled)` (guards DND access, restores silencing when disabling while active); `setKeepMeInFocus(enabled)` (guards notification permission, stops reminder when disabled); `openNotificationSilenceSettings()`, `openNotificationSettings()`. Include `blockNotifications` in `toUiState`/`toPreferences`.
- [ ] Remove `setShowMotivationalQuotes` and the “Show motivational quotes” SettingsToggleRow + unused FormatQuote import.
- [ ] Screen: add `Focus session controls` GlassSection with Block notifications + Keep me in focus `SettingsToggleRow`s (tags `focus_settings_block_notifications`, `focus_settings_keep_in_focus`), lifecycle `ON_RESUME` refresh, permission dialogs reusing existing title/body/open-settings/not-now strings.
- [ ] Strings EN/HI/ES: `focus_settings_block_notifications_desc`, `focus_settings_keep_in_focus_desc`.
- [ ] Tests: FocusSettingsViewModel persistence/guard behavior with fakes.
- [ ] Verify: `./gradlew :feature:settings:testAndroidHostTest :app:lintDebug :app:assembleDebug` green; full host gate green.

### Task 6: Device verification + commits

- [ ] Install build on LM-F100; capture Focus READY from Home (minimal top/ring/primary button, no presets/quote/dock/legal note, End session hidden), start session and capture RUNNING (Pause icon, End session visible), pause capture, close/confirm.
- [ ] Open Settings → Focus Mode, scroll to new section, capture both rows; toggle Block notifications (permission dialog or switch) and Keep me in focus (permission behavior).
- [ ] Commit in logical batches; leave app on Home; no system settings changed.
