# Settings Keeper's Workshop Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Turn Settings into the keeper's workshop: a living orrery with real harmony, a real keeper crest, a tune track, and six distinct rooms — without losing a single row, action, tag or deep link.

**Architecture:** Keep `SettingsScreen` as the composition root and `SettingsUiState` as the only screen state. Add one focused `SettingsRooms.kt` for room cards, tune chips, keeper stats, swatches and the breathing leaf; add a pure `SettingsTune` model with unit tests; pass three existing focus stats from `NudgeyApp`. No ViewModel, DI or settings data changes.

**Tech Stack:** Kotlin Multiplatform, Compose Multiplatform 1.7.3, Material 3, Compose resources, Koin, Compose UI tests, Gradle 9.6.

**Spec:** `docs/superpowers/specs/2026-12-03-settings-keeper-workshop-design.md`

## Global Constraints

- No new settings, permissions, storage, server calls, ViewModel or DI changes.
- No XP, currency, levels or invented progress. Harmony is exactly four real capabilities: app limits, notification permission, DND access, focus goal.
- Every existing row, toggle, dialog, search entry, recent row, deep link and action stays reachable. Rooms never collapse.
- Keep tags: `settings_back`, `settings_appearance`, `settings_focus_mode`, `settings_app_limits`, `settings_help`, `settings_haptics`, `settings_reduce_motion`, `settings_language`, `settings_goal`, `settings_profile_preview`, `settings_wide`, `settings_left_column`, `settings_right_column`, `settings_recent_*`, `dialog_close`.
- Bell themes (Light, Dark, Dark Plain) keep the bell hero; only Forest and Ocean get the orrery.
- Four new strings only: `settings_tune_title`, `settings_tuned_count`, `settings_keeper_today`, `settings_tune_goal`. Reuse `focus_state_on` / `focus_state_off`, `home_current_streak`, `profile_stat_best_streak`, `app_limits_title`, `settings_notifications_title`, `settings_dnd_title`.
- Respect `rememberReduceMotion()` and `LocalNudgeyLowRam`; one ambient animation per screen.
- 48dp targets; room titles are headings; tune chips carry state descriptions; no colour-only state.
- Forest first; Ocean through palette tokens. Do not touch the bottom nav or unrelated files.
- The tree has unrelated uncommitted work. Stage only the files named in each task.

## Review Focus

1. **Nothing lost:** every row/divider/tag/action/dialog from the six sections survives inside the rooms; the conditional App-limits row stays conditional.
2. **Truthful tuning:** harmony and tune chips come from real state and refresh after returning from App Limits or a permission change; no score pressure.
3. **Large font / narrow:** hero, tune chips, keeper stats and room headers never clip or overlap at 2x on a 360dp screen.
4. **Search and deep links:** search/recent still find and open the same rows; `initialRow` still routes after the recomposition.
5. **Wide and bell themes:** `settings_wide` columns remain side by side; Light/Dark keep the bell hero with the harmony chip.

## File Structure

- `feature/settings/.../SettingsTune.kt` (new) — pure tuning model + `settingsTuneFor`.
- `feature/settings/.../SettingsRooms.kt` (new) — room card, tune track, keeper stats, harmony chip, status lamp, swatches, breathing leaf.
- `feature/settings/.../SettingsScreen.kt` — hero orrery, order, stats threading, room wrappers, search tags.
- `app/src/main/kotlin/com/littlebridge/nudgey/NudgeyApp.kt` — pass the three existing stats.
- `core/localization/.../values/strings.xml` — four strings.
- `feature/settings/src/commonTest/.../SettingsTuneTest.kt` (new).
- `app/src/androidTest/.../SettingsWorkshopTest.kt` (new).

---

### Task 1: Tune model, strings, stat plumbing

**Files:**
- Create: `feature/settings/src/commonMain/kotlin/com/littlebridge/nudgey/feature/settings/SettingsTune.kt`
- Create: `feature/settings/src/commonTest/kotlin/com/littlebridge/nudgey/feature/settings/SettingsTuneTest.kt`
- Modify: `core/localization/src/commonMain/composeResources/values/strings.xml`
- Modify: `feature/settings/src/commonMain/kotlin/com/littlebridge/nudgey/feature/settings/SettingsScreen.kt` (signature + threading only)
- Modify: `app/src/main/kotlin/com/littlebridge/nudgey/NudgeyApp.kt`

**Interfaces:**
- Produces: `@Immutable data class SettingsTuneState(val limits: Boolean = false, val notifications: Boolean = false, val dnd: Boolean = false, val goal: Boolean = false)` with `tunedCount: Int` and `total: Int = 4`.
- Produces: `internal fun settingsTuneFor(appLimitsEnabled: Boolean, notificationGranted: Boolean, dndGranted: Boolean, hasGoal: Boolean): SettingsTuneState`.
- Produces: `SettingsScreen(..., streakDays: Int = 0, sessionsToday: Int = 0, bestStreakDays: Int = 0)`; the same three values thread through `SettingsContent` and `SettingsAccountSection`.
- Produces strings: `settings_tune_title` = "Tune your grove", `settings_tuned_count` = "%1$d of %2$d tuned", `settings_keeper_today` = "Today", `settings_tune_goal` = "Focus goal".

- [ ] **Step 1: Write the failing tune tests**

```kotlin
class SettingsTuneTest {
    @Test fun `nothing tuned when all capabilities are off`() {
        val tune = settingsTuneFor(false, false, false, false)
        assertEquals(0, tune.tunedCount)
        assertEquals(4, tune.total)
    }

    @Test fun `counts every enabled capability`() {
        val tune = settingsTuneFor(true, true, false, true)
        assertTrue(tune.limits)
        assertTrue(tune.notifications)
        assertFalse(tune.dnd)
        assertTrue(tune.goal)
        assertEquals(3, tune.tunedCount)
    }

    @Test fun `all four tuned`() {
        assertEquals(4, settingsTuneFor(true, true, true, true).tunedCount)
    }
}
```

- [ ] **Step 2: Run the tests to verify they fail**

Run: `./gradlew :feature:settings:testAndroidHostTest --tests "*SettingsTuneTest"`
Expected: FAIL — `SettingsTuneState` / `settingsTuneFor` unresolved.

- [ ] **Step 3: Implement the model and strings**

Create `SettingsTune.kt` with the data class and `settingsTuneFor`. `tunedCount` counts the four booleans. Add the four strings next to the other settings strings.

- [ ] **Step 4: Thread the stats**

Add the three parameters with defaults to `SettingsScreen`, pass them to `SettingsContent` and `SettingsAccountSection` (unused visually until Task 4; Kotlin may warn, fine). In `NudgeyApp` pass:

```kotlin
streakDays = focusStats.streakDays,
sessionsToday = focusStats.sessionsToday,
bestStreakDays = bestStreakDays,
```

- [ ] **Step 5: Run the tests and compile**

Run: `./gradlew :feature:settings:testAndroidHostTest :app:assembleDebug`
Expected: 3 tune tests PASS, BUILD SUCCESSFUL.

- [ ] **Step 6: Commit**

```bash
git add feature/settings/src/commonMain/kotlin/com/littlebridge/nudgey/feature/settings/SettingsTune.kt \
  feature/settings/src/commonTest/kotlin/com/littlebridge/nudgey/feature/settings/SettingsTuneTest.kt \
  core/localization/src/commonMain/composeResources/values/strings.xml \
  feature/settings/src/commonMain/kotlin/com/littlebridge/nudgey/feature/settings/SettingsScreen.kt \
  app/src/main/kotlin/com/littlebridge/nudgey/NudgeyApp.kt
git commit -m "feat(settings): tune state and keeper stat plumbing"
```

---

### Task 2: Instrumented contract tests (red first)

**Files:**
- Create: `app/src/androidTest/kotlin/com/littlebridge/nudgey/SettingsWorkshopTest.kt`

**Interfaces:**
- Consumes tags from Tasks 3–4: `settings_harmony`, `settings_tune_track`, `settings_tune_limits`, `settings_tune_notifications`, `settings_tune_dnd`, `settings_tune_goal`, `settings_room_focus`, `settings_room_style`, `settings_room_quiet`, `settings_room_roots`, `settings_room_about`, `settings_keeper_streak`, `settings_keeper_today`, `settings_keeper_best`, `settings_search`, `settings_search_result_appearance`.

- [ ] **Step 1: Write the tests**

Follow the `ActivityScenario` + `waitForTag` pattern in `AccessibilityPreferencesTest`:

- `harmonyAndTuneTrackShow`: launch, tap `nav_settings`, wait `settings_harmony`, assert `settings_tune_track` and the four tune chips exist.
- `tuneGoalOpensGoalDialog`: launch, tap `nav_settings`, click `settings_tune_goal`, wait for text "What brings you here?".
- `roomsAndKeeperStatsExist`: launch, tap `nav_settings`; scroll to and assert `settings_room_focus`, `settings_room_style`, `settings_room_quiet`, `settings_room_roots`, `settings_room_about`; assert `settings_keeper_streak`, `settings_keeper_today`, `settings_keeper_best`.
- `searchStillOpensAppearance`: launch, tap `nav_settings`, click `settings_search`, type "appearance", click `settings_search_result_appearance`, wait `theme_forest` (Appearance dialog).

- [ ] **Step 2: Run them to verify they fail**

Run: `ANDROID_SERIAL=192.168.1.30:5555 ./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.littlebridge.nudgey.SettingsWorkshopTest`
Expected: FAIL — new tags missing.

- [ ] **Step 3: Commit**

```bash
git add app/src/androidTest/kotlin/com/littlebridge/nudgey/SettingsWorkshopTest.kt
git commit -m "test(settings): workshop contract tests"
```

---

### Task 3: Settings room components

**Files:**
- Create: `feature/settings/src/commonMain/kotlin/com/littlebridge/nudgey/feature/settings/SettingsRooms.kt`

**Interfaces:**
- Consumes: `SettingsTuneState`, existing `GlassSection`, `SettingsIconTile`, `SettingsChevron`, `NudgeyThemeBundles`, `ThemeChoice`, `nudgeyTheme`, `rememberReduceMotion`, `LocalNudgeyLowRam`, `NudgeyMotion`, strings.
- Produces exactly:
  - `SettingsRoom(title: String, icon: ImageVector, tint: Color, container: Color, tag: String, index: Int, modifier: Modifier = Modifier, status: (@Composable RowScope.() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit)`
  - `SettingsTuneTrack(tune: SettingsTuneState, onLimits: () -> Unit, onNotifications: () -> Unit, onDnd: () -> Unit, onGoal: () -> Unit, modifier: Modifier = Modifier)`
  - `SettingsHarmonyChip(tuned: Int, total: Int, modifier: Modifier = Modifier)`
  - `SettingsKeeperStats(streakDays: Int, sessionsToday: Int, bestStreakDays: Int, modifier: Modifier = Modifier)`
  - `SettingsStatusLamp(label: String, on: Boolean, modifier: Modifier = Modifier)`
  - `SettingsThemeSwatches(selected: ThemeChoice, onClick: () -> Unit, modifier: Modifier = Modifier)`
  - `SettingsBreathingLeaf(animate: Boolean, modifier: Modifier = Modifier)`

Required tags: `settings_tune_track`, `settings_tune_limits`, `settings_tune_notifications`, `settings_tune_dnd`, `settings_tune_goal`, `settings_harmony`, `settings_keeper_streak`, `settings_keeper_today`, `settings_keeper_best`, `settings_room_status_limits`, `settings_room_status_alerts`, `settings_room_status_quiet`, `settings_theme_swatches`, `settings_breathing_leaf`. `SettingsRoom` applies the passed `tag`.

- [ ] **Step 1: Room card**

One `GlassSection` per room; inside it, a tinted header band with a 44dp icon medallion, the title (heading semantics), and the optional status row; then a divider and the room content. One-shot entrance using `Animatable` alpha + 12dp rise, `index * 40ms` stagger, snapped under reduce motion/low RAM; read alpha/translation only inside `graphicsLayer` so ticks don't recompose.

- [ ] **Step 2: Tune track**

Label `settings_tune_title`, then a 2x2 grid of chips (one row of four when width allows). Each chip: icon, label, filled seal when tuned, `stateDescription = focus_state_on/off`, 48dp, tag. Labels: `app_limits_title`, `settings_notifications_title`, `settings_dnd_title`, `settings_tune_goal`. Tag the section `settings_tune_track`.

- [ ] **Step 3: Harmony chip**

Compact pill with `settings_tuned_count(tuned, total)` and four small ticks (filled = tuned); tag `settings_harmony`. Display only.

- [ ] **Step 4: Keeper stats**

Three compact stat chips: value + `home_current_streak`, `settings_keeper_today`, `profile_stat_best_streak`; tag each. Row with equal weights; labels may wrap two lines.

- [ ] **Step 5: Status lamp, swatches, breathing leaf**

Status lamp: label + on/off dot + `stateDescription`. Swatches: four representative `ThemeChoice`s with real palettes via `NudgeyThemeBundles.of(choice.resolve(isSystemInDarkTheme()))`, current highlighted, tap opens the Appearance dialog. Breathing leaf: small Canvas leaf that scales/glows with a single ambient loop only when `animate`; static otherwise.

- [ ] **Step 6: Compile and commit**

Run: `./gradlew :feature:settings:compileAndroidMain`
Expected: BUILD SUCCESSFUL.

```bash
git add feature/settings/src/commonMain/kotlin/com/littlebridge/nudgey/feature/settings/SettingsRooms.kt
git commit -m "feat(settings): workshop room components"
```

---

### Task 4: Screen composition

**Files:**
- Modify: `feature/settings/src/commonMain/kotlin/com/littlebridge/nudgey/feature/settings/SettingsScreen.kt`
- Modify: `feature/settings/src/commonMain/kotlin/com/littlebridge/nudgey/feature/settings/SettingsComponents.kt` (only if a shared helper is needed)

**Interfaces:**
- Consumes everything from Tasks 1 and 3 and the three stat parameters.
- Produces the composed screen with all tags from Task 2.

- [ ] **Step 1: Hero orrery**

`SettingsHero` takes `tuned`, `total`. In the gear branch:
- gear turns in Forest too (`animate = !reduceMotion && !lowRam`, not Ocean-only);
- leaf glyph orbit Canvas around the gear (Forest) or keep the whirlpool (Ocean);
- harmony arc with four ticks, filled `tuned/4`, around the gear;
- harmony chip under the subtitle (`settings_harmony`);
- hero height grows with font scale; above 1.5x hide the gear/bell art, keep title + chip.
Bell themes keep the bell image and still show the harmony chip. `settings_back` stays.

- [ ] **Step 2: Order and tune track**

Compose: hero → `SettingsTuneTrack` → search/recent → keeper crest/rooms. Compute `tune = settingsTuneFor(appLimitsEnabled, state.notificationPermissionGranted, dndAccessGranted, onboardingGoal != null)`. Tune callbacks: app limits → `onAppLimitsClick`, notifications → `SettingsDialog.Notifications`, DND → `SettingsDialog.Dnd`, goal → `SettingsDialog.Goal`.

- [ ] **Step 3: Search tags**

Add `testTag("settings_search")` to the search field and `testTag("settings_search_result_${entry.id}")` to the search result rows. No behavior change.

- [ ] **Step 4: Keeper crest**

Pass the three stats into `SettingsAccountSection`/`ProfilePreviewRow`. Render the avatar/name row plus `SettingsKeeperStats`; the whole crest stays clickable (`settings_profile_preview`). Sign-in / log-out rows unchanged.

- [ ] **Step 5: Rooms**

Replace each `SettingsSectionLabel + GlassSection` in the six section composables with `SettingsRoom`:
- Account: tag `settings_room_account`, icon `Icons.Outlined.Person`.
- Focus: tag `settings_room_focus`, status = three `SettingsStatusLamp`s (Limits/Alerts/Quiet).
- Style: tag `settings_room_style`, status = `SettingsThemeSwatches(state.themeChoice) { dialog = Appearance }`.
- Quiet: tag `settings_room_quiet`, status = `SettingsBreathingLeaf(animate = !state.reduceMotion)`.
- Roots: tag `settings_room_roots`.
- About: tag `settings_room_about`.
Keep every row, divider, tag and action exactly as-is (App-limits row stays conditional).
Keep the two wide columns and their tags.

- [ ] **Step 6: Run the contract tests**

Run: `ANDROID_SERIAL=192.168.1.30:5555 ./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.littlebridge.nudgey.SettingsWorkshopTest`
Expected: 4 tests PASS.

- [ ] **Step 7: Run the existing gates**

Run: `./gradlew :app:assembleDebug :feature:settings:testAndroidHostTest :app:testDebugUnitTest :core:designsystem:testAndroidHostTest`
Expected: BUILD SUCCESSFUL.
Run: `ANDROID_SERIAL=192.168.1.30:5555 ./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.littlebridge.nudgey.AccessibilityPreferencesTest,com.littlebridge.nudgey.AdaptiveLayoutTest`
Expected: PASS.
Run `AccessibilityTargetTest` separately and confirm only the two known pre-existing failures (`calendar_arrow` 44dp, Activities favorite timeout); the settings target checks must pass.

- [ ] **Step 8: Commit**

```bash
git add feature/settings/src/commonMain/kotlin/com/littlebridge/nudgey/feature/settings/SettingsScreen.kt \
  feature/settings/src/commonMain/kotlin/com/littlebridge/nudgey/feature/settings/SettingsComponents.kt
git commit -m "feat(settings): keeper workshop screen"
```

---

### Task 5: Verification, screenshots and independent review

**Files:** none (read-only except `build/ui-verification/`).

- [ ] **Step 1: Forest device pass**

Launch on LM-F100 (`ANDROID_SERIAL=192.168.1.30:5555`). Capture top, tune track, keeper crest, each room, search result, appearance dialog, goal dialog, notifications/DND dialogs, app limits entry, profile entry, delete dialogs under `build/ui-verification/settings-redesign/final/`.

- [ ] **Step 2: Ocean pass**

Switch Settings → Appearance → Ocean; capture top + one room; restore Forest.

- [ ] **Step 3: Independent review**

`pr-reviewer` and `accessibility-auditor` read-only in parallel on the diff; verify and fix confirmed findings only.

- [ ] **Step 4: Report**

Commands, exit codes, screenshots, review findings, unverified large-font/TalkBack/RTL checks.

## Self-Review Notes

- Spec coverage: orrery/harmony (Task 4), tune track (Tasks 1/3/4), keeper crest (Tasks 1/4), rooms (Tasks 3/4), search/deep links (Task 4), tests (Tasks 1/2/4), verification (Task 5).
- No SettingsViewModel/DI changes; stats come from `NudgeyApp`.
- Rooms never collapse; all rows stay.
- Bell themes keep the bell; only Forest/Ocean get the orrery.
- The four new strings are the only localization change.
