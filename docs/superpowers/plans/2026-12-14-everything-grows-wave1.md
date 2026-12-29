# Everything Grows — Wave 1 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Ship Wave 1 of the Everything Grows redesign — one growth grammar across Home, Focus completion, Progress, Notifications, Settings/Profile, and the widget, with the five user-selected signature gestures.

**Architecture:** A small set of shared foundations lands first (world-presence wiring at the app root, a local Calm↔Intensity preference, text-twin announcements, a pending-growth handoff from Focus to Progress), then each surface consumes them independently per module. Plain/light themes keep today's components as fallbacks; ecosystem themes get the new renderings. No data-model, sync, or navigation-destination changes.

**Tech Stack:** Kotlin Multiplatform + Jetpack Compose (Android target first), Canvas/draw scopes, `Animatable`, shared elements, `HorizontalPager`, SQLDelight/SharedPreferences via existing stores, JUnit host tests (`testAndroidHostTest`), `:app:testDebugUnitTest`, `:app:lintDebug`.

**Spec:** `docs/superpowers/specs/2026-12-14-everything-grows-design.md`

**Scope note:** One plan for Wave 1 because Tasks 1–3 define interfaces (presence, intensity mode, pending growth) that Tasks 4–10 consume. Wave-2 items (Activities Foraging/path reskin, Missions Pilgrimage, Onboarding flow, Account Transplant framing, Sync Weather, Admin Season Composer) are excluded and get their own short specs later, per the design doc.

## Global Constraints

- Accessibility is a hard gate: ≥48dp targets, a button/semantics twin for every gesture, reduced-motion freezes ambient motion to still frames, 200% text remains valid. Every growth animation has a text twin; animation-only meaning is banned.
- The shared ambient clock (`NudgeyAmbientClock`) is read only in draw scopes — never in composition — so no task may introduce recomposition from the clock.
- Zero data-model/sync-contract/navigation-destination changes. New persistence is local-only, in the same style as existing local stores (`EcosystemCelebrationStore`, motion preferences).
- No auto-navigation on Focus completion; the growth flight is presentational only.
- The widget stays `TideWidget` (RemoteViews + bitmap snapshot). Tap behavior is preserved exactly: deep-link to Focus-ready with planned minutes; never auto-start a timer.
- Plain/light themes keep existing charts/calendar/pickers as static fallbacks; new ecosystem-only renderings must not break them.
- Copy follows the shipped voice: calm, no "behind"/shame language, dormant/seeded metaphors for empty states. New strings land in en/es/hi in the same commit as their code.
- Test commands (from repo root): `./gradlew :feature:<m>:testAndroidHostTest`, `./gradlew :app:testDebugUnitTest`, `./gradlew :app:lintDebug`, `./gradlew :app:assembleDebug`. Device gate on LM-F100 via `android` CLI screenshots/layout dumps (physical device only, explicit serial from `adb devices -l`).

## Review Focus

The five conditions most likely to bite a real person, none of which the happy-path tests above would catch:

1. **Reduced motion ON:** every new gesture (orb drag, tug-the-vine, tide scrub, pager) must degrade to its button twin and ambient scenes must freeze — a user who enabled it expects stillness, not a slower animation. Pinned by device check in Task 12 (reduce-motion ON screenshot pass) and by keeping drag code behind `rememberReduceMotion()` gates in Tasks 4, 6, 8, 9.
2. **TalkBack + 200% text:** growth must be understandable with eyes closed — text twins announce stage changes, stones expose per-day summaries, tide selection exposes slider semantics per day. Pinned by semantics assertions in Tasks 3 and 6 and layout-dump checks in Task 12.
3. **Plain/light theme user:** opening Progress/Settings on a plain theme must render the existing components unchanged and crash-free. Pinned by keeping old render paths behind the ecosystem-variant gate in Tasks 6 and 9, plus a plain-theme screenshot in Task 12.
4. **Brand-new user, zero sessions:** seeds dormant, presence 0, widget shows seed stage, stones empty — no division-by-zero, no blank charts, no "behind" copy anywhere. Pinned by empty-input cases in the pure-logic tests of Tasks 1, 4, 6, 10.
5. **Guest/offline user:** presence and growth derive only from on-device repositories; with sync unavailable the world still renders from local data and the degraded/sync banners behave as shipped. Pinned by Task 1 tests with empty flows and Task 12's offline spot-check (airplane mode on/off).

## File Map

New shared foundations:

- `app/src/main/kotlin/com/littlebridge/nudgey/NudgeyApp.kt` — provide `LocalNudgeyWorldState` at the root provider; compute leaf badge for bottom nav.
- `app/src/main/kotlin/com/littlebridge/nudgey/world/WorldStateProducer.kt` (new) — pure mapper `worldStateFor(...)` + flow combiner over existing repositories.
- `core/designsystem/src/commonMain/kotlin/com/littlebridge/nudgey/core/designsystem/Motion.kt` (+ androidMain/iosMain actuals) — `IntensityMode`, `rememberIntensityMode()` sharing the existing motion-prefs storage.
- `core/domain/src/commonMain/kotlin/com/littlebridge/nudgey/core/domain/progress/PendingGrowthStore.kt` (new) — local pending-growth handoff store, mirroring `EcosystemCelebrationStore`'s mechanism.
- `feature/progress/.../ProgressFormat.kt` — `growthAnnouncement(...)` text-twin builders.

Per-surface:

- `feature/home/.../HomeScreen.kt` — dormant seed slots in the hero weekly strip; daylight-orb drag.
- `feature/focus/.../FocusScreen.kt` — mark pending growth on completion (existing completion `LaunchedEffect`).
- `feature/progress/.../ProgressScreen.kt` — consume pending growth on entry; stage-up text twin announcement.
- `feature/progress/.../ProgressCharts.kt` — `TideChart` (scrubable weekly columns) replacing weekly bars in ecosystem variants.
- `feature/progress/.../ProgressStreakComponents.kt` — `StoneGarden` replacing `CalendarGrid` in ecosystem variants.
- `feature/progress/.../ProgressStreakTab.kt`, `ProgressFocusTab.kt` — variant gates + calm-mode gating of streak/XP numbers.
- `feature/notifications/.../NotificationsScreen.kt` + `NotificationLivingSeed.kt` — tug-the-vine drag, Whispers severity knots, sleeping vine in quiet hours.
- `feature/notifications/.../NotificationFeedModel.kt` — `notificationSeverity(section)` pure mapper.
- `feature/settings/.../SettingsScreen.kt` — Homeland pager, passport profile header, App Limits gate framing, intensity-mode toggle row.
- `core/designsystem/.../component/NudgeyBottomNavigationBar.kt` — non-numeric leaf badge type.
- `app/src/main/kotlin/com/littlebridge/nudgey/widget/TideWidget.kt` + `app/src/main/res/layout/widget_tide.xml` — Pocket Grove plant stage.

---

### Task 1: World-presence wiring at the app root

**Files:**
- Create: `app/src/main/kotlin/com/littlebridge/nudgey/world/WorldStateProducer.kt`
- Modify: `app/src/main/kotlin/com/littlebridge/nudgey/NudgeyApp.kt` (root `CompositionLocalProvider` ~line 327; add `LocalNudgeyWorldState`)
- Test: `app/src/test/kotlin/com/littlebridge/nudgey/world/WorldStateProducerTest.kt`

**Interfaces:**
- Consumes: `NudgeyWorldState(themeId, sessionsToday, sessionsThisWeek, streakDays, stageOrdinal)`, `worldPresence(...)`, `LocalNudgeyWorldState` (all in `core/designsystem/.../motion/NudgeyWorldState.kt`).
- Produces: `fun worldStateFor(sessionsToday: Int, sessionsThisWeek: Int, streakDays: Int, stageOrdinal: Int?, themeId: ThemeId?): NudgeyWorldState` — clamps negatives to 0, passes values through unchanged otherwise.

- [ ] **Step 1: Write the failing test**

```kotlin
@Test fun `worldStateFor clamps negatives and passes values through`() {
    val s = worldStateFor(sessionsToday = -1, sessionsThisWeek = 2, streakDays = 7, stageOrdinal = 3, themeId = ThemeId.FOREST)
    assertEquals(0, s.sessionsToday); assertEquals(2, s.sessionsThisWeek)
    assertEquals(7, s.streakDays); assertEquals(3, s.stageOrdinal)
    assertTrue(s.presence > 0f)
}
@Test fun `worldStateFor with all-zero inputs is the empty world`() {
    assertEquals(0f, worldStateFor(0, 0, 0, null, null).presence)
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests '*WorldStateProducerTest*'`
Expected: FAIL (unresolved `worldStateFor`).

- [ ] **Step 3: Implement `WorldStateProducer.kt`**

Pure mapper as above. Then wire it: in `NudgeyApp`, collect the already-available app-level flows that expose today's sessions / this-week sessions / streak / ecosystem stage (reuse whatever the shell already injects; if a signal is only available inside Progress, read the same repository flow the ProgressViewModel reads — do not add new queries to the data layer). Provide `LocalNudgeyWorldState provides worldStateFor(...)` inside the existing root `CompositionLocalProvider`. ThemeId comes from the existing theme state already collected at the root.

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew :app:testDebugUnitTest --tests '*WorldStateProducerTest*'`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/kotlin/com/littlebridge/nudgey/world/WorldStateProducer.kt app/src/main/kotlin/com/littlebridge/nudgey/NudgeyApp.kt app/src/test/kotlin/com/littlebridge/nudgey/world/WorldStateProducerTest.kt
git commit -m "feat(world): provide LocalNudgeyWorldState at the app root"
```

### Task 2: Calm↔Intensity preference (local-only)

**Files:**
- Modify: `core/designsystem/src/commonMain/kotlin/com/littlebridge/nudgey/core/designsystem/Motion.kt` + its androidMain/iosMain actual files (same storage mechanism as reduce-motion)
- Create: `core/designsystem/src/commonTest/kotlin/com/littlebridge/nudgey/core/designsystem/motion/IntensityModeTest.kt`
- Modify: `feature/settings/.../SettingsScreen.kt` (toggle row next to Reduce motion ~line 1064), `SettingsViewModel.kt` if the row needs state
- Modify: `feature/progress/.../ProgressStreakTab.kt` (calm gating), strings en/es/hi (`settings_intensity_mode`, `settings_intensity_mode_desc`, calm streak summary copy)
- Test: `core/designsystem/src/commonTest/.../IntensityModeTest.kt`

**Interfaces:**
- Consumes: existing motion-prefs storage in `Motion.kt` actuals.
- Produces: `enum class IntensityMode { CALM, INTENSE }` (default INTENSE to preserve current behavior), `@Composable expect fun rememberIntensityMode(): IntensityMode`, `fun intensityShowsStreakNumbers(mode: IntensityMode): Boolean` (= `mode == INTENSE`), and a setter hoisted through Settings state (mirror how reduce-motion is toggled today).

- [ ] **Step 1: Write the failing test**

```kotlin
@Test fun `calm hides numeric streak intensity`() {
    assertFalse(intensityShowsStreakNumbers(IntensityMode.CALM))
    assertTrue(intensityShowsStreakNumbers(IntensityMode.INTENSE))
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :core:designsystem:testAndroidHostTest --tests '*IntensityModeTest*'`
Expected: FAIL (unresolved).

- [ ] **Step 3: Implement**

Add `IntensityMode` + pure gate fun in commonMain; extend the existing motion-prefs actuals with the new key; add the Settings row (title/desc from new strings in all three locales); in `ProgressStreakTab`, when CALM, replace numeric streak/XP readouts with the calm weekly summary (dots + "this week" copy) — layout otherwise unchanged.

- [ ] **Step 4: Run tests to verify they pass**

Run: `./gradlew :core:designsystem:testAndroidHostTest :feature:progress:testAndroidHostTest :feature:settings:testAndroidHostTest`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add core/designsystem feature/settings feature/progress core/localization
git commit -m "feat(settings): add local Calm/Intensity preference gating streak intensity"
```

### Task 3: Text twins for growth moments

**Files:**
- Modify: `feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/ProgressFormat.kt`
- Modify: `feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/ProgressScreen.kt` (announcement next to existing celebration block ~line 144)
- Test: `feature/progress/src/commonTest/kotlin/com/littlebridge/nudgey/feature/progress/ProgressGrowthAnnouncementTest.kt`
- Strings: en/es/hi (`progress_growth_announcement`)

**Interfaces:**
- Consumes: `newlyEarnedEcosystemStage(lastCelebrated, current)` (`ProgressEcosystemModels.kt:45`), stage labels already used by the ecosystem UI.
- Produces: `internal fun growthAnnouncementVerb(stageOrdinal: Int): AnnouncementVerb` — pure mapping consumed by the composable `growthAnnouncement(stageOrdinal, sessionsThisWeek, weeklyTarget)` in `ProgressFormat.kt`, which renders a polite live-region text ("Sapling → Young Tree · 2 of 3 sessions").

- [ ] **Step 1: Write the failing test**

```kotlin
@Test fun `each stage ordinal has a growth verb`() {
    // every ordinal 0..4 maps to a distinct verb; out-of-range clamps to the extremes
    val verbs = (0..4).map { growthAnnouncementVerb(it) }
    assertEquals(5, verbs.toSet().size)
    assertEquals(verbs.first(), growthAnnouncementVerb(-1))
    assertEquals(verbs.last(), growthAnnouncementVerb(99))
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :feature:progress:testAndroidHostTest --tests '*ProgressGrowthAnnouncementTest*'`
Expected: FAIL (unresolved).

- [ ] **Step 3: Implement**

Pure verb mapping in `ProgressEcosystemModels.kt` (next to `newlyEarnedEcosystemStage`); composable formatter + live-region announcement in `ProgressScreen` rendered when `celebrationStage != null`. Strings in all three locales.

- [ ] **Step 4: Run tests to verify they pass**

Run: `./gradlew :feature:progress:testAndroidHostTest`
Expected: PASS (existing ecosystem tests included).

- [ ] **Step 5: Commit**

```bash
git add feature/progress core/localization
git commit -m "feat(progress): announce growth moments as text twins"
```

### Task 4: Home — dormant seeds + daylight orb

**Files:**
- Modify: `feature/home/src/commonMain/kotlin/com/littlebridge/nudgey/feature/home/HomeScreen.kt` (hero weekly strip ~line 703; hero orb area)
- Test: `feature/home/src/commonTest/kotlin/com/littlebridge/nudgey/feature/home/HomeGrowthTest.kt`
- Strings: none new expected (reuse weekly copy); only if a new slot label is introduced, add en/es/hi in the same commit.

**Interfaces:**
- Consumes: `weeklyCurrent`/`weeklyTarget` already passed into the hero (lines ~161/256), `onStartFocus(focusDurationMinutes)` callback, `rememberReduceMotion()`.
- Produces: `enum class SeedState { SPROUTED, DORMANT }`, `fun seedSlots(weeklyCurrent: Int, weeklyTarget: Int): List<SeedState>` (target coerced 1..8 as today; first `weeklyCurrent` slots SPROUTED), and `fun orbReleaseTriggers(dragDyPx: Float, thresholdPx: Float): Boolean` (= `dragDyPx >= thresholdPx`, threshold passed in dp-converted px by the caller).

- [ ] **Step 1: Write the failing test**

```kotlin
@Test fun `seeds sprout in order and clamp`() {
    assertEquals(listOf(SeedState.SPROUTED, SeedState.DORMANT, SeedState.DORMANT), seedSlots(1, 3))
    assertEquals(listOf(SeedState.DORMANT), seedSlots(0, 1))
    assertEquals(3, seedSlots(9, 3).count { it == SeedState.SPROUTED })
}
@Test fun `orb release triggers only past threshold`() {
    assertFalse(orbReleaseTriggers(40f, 120f)); assertTrue(orbReleaseTriggers(120f, 120f))
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :feature:home:testAndroidHostTest --tests '*HomeGrowthTest*'`
Expected: FAIL (unresolved).

- [ ] **Step 3: Implement**

In the hero: render `seedSlots(...)` as the weekly indicator (world-appropriate glyph still exists via current artwork; slots are the new element). Daylight orb: `detectDragGestures` on the hero orb with `Animatable` offset read inside the hero backdrop's `drawBehind`; light tint lerps dawn→dusk by drag progress; on release, `orbReleaseTriggers` with a 120dp threshold calls the existing `onStartFocus(plannedMinutes)`. Gated off entirely when `rememberReduceMotion()` is true (Start Focus button remains, as today).

- [ ] **Step 4: Run tests to verify they pass**

Run: `./gradlew :feature:home:testAndroidHostTest`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add feature/home
git commit -m "feat(home): dormant week seeds and drag-the-daylight orb into Focus"
```

### Task 5: Focus→Progress pending-growth handoff

**Files:**
- Create: `core/domain/src/commonMain/kotlin/com/littlebridge/nudgey/core/domain/progress/PendingGrowthStore.kt`
- Modify: `feature/focus/src/commonMain/kotlin/com/littlebridge/nudgey/feature/focus/FocusScreen.kt` (completion `LaunchedEffect` ~line 450)
- Modify: `feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/ProgressScreen.kt` (consume on entry, next to celebration handling ~line 135-154)
- Test: `feature/progress/src/commonTest/kotlin/com/littlebridge/nudgey/feature/progress/PendingGrowthTest.kt`

**Interfaces:**
- Consumes: `EcosystemCelebrationStore` storage mechanism (mirror it exactly — same prefs file pattern, no new DI style).
- Produces: `interface PendingGrowthStore { fun markPending(sessionId: String); fun consumePending(): String?; fun hasPending(): Boolean }` and pure `fun shouldPlayArrival(pendingSessionId: String?, alreadyCelebratedSessionId: String?): Boolean` (true iff pending != null && != alreadyCelebrated).

- [ ] **Step 1: Write the failing test**

```kotlin
@Test fun `arrival plays once per pending session`() {
    assertTrue(shouldPlayArrival("s1", null))
    assertFalse(shouldPlayArrival("s1", "s1"))
    assertFalse(shouldPlayArrival(null, null))
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :feature:progress:testAndroidHostTest --tests '*PendingGrowthTest*'`
Expected: FAIL (unresolved).

- [ ] **Step 3: Implement**

Store interface + platform impl mirroring `EcosystemCelebrationStore` (find its impl and copy the mechanism; register in the same DI module). Focus completion effect also calls `markPending(sessionId)`. Progress entry effect: `consumePending()` → if `shouldPlayArrival(...)`, run the existing celebration/unfurl path and record the session as celebrated. **No navigation change anywhere.**

- [ ] **Step 4: Run tests to verify they pass**

Run: `./gradlew :feature:progress:testAndroidHostTest :feature:focus:testAndroidHostTest`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add core/domain feature/focus feature/progress app/src/main/kotlin/com/littlebridge/nudgey/di
git commit -m "feat(progress): plant completed Focus sessions on next Progress visit"
```

### Task 6: Progress — Scrub-the-Tide + Stone Garden (replace in ecosystem themes)

**Files:**
- Modify: `feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/ProgressCharts.kt` (add `TideChart`)
- Modify: `feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/ProgressStreakComponents.kt` (add `StoneGarden`; gate in `ProgressStreakTab.kt`)
- Modify: `feature/progress/.../ProgressFocusTab.kt` (wave-1 chart path uses TideChart in ecosystem variants)
- Create: `feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/ProgressTide.kt` (pure scrub/stone logic)
- Test: `feature/progress/src/commonTest/kotlin/com/littlebridge/nudgey/feature/progress/ProgressTideTest.kt`

**Interfaces:**
- Consumes: existing chart data (`ChartPoint`s from `ProgressViewModel` — note the HF-130-4 scoped buckets are already in), `CalendarData` (streak tab), `ecosystemVariantFor(theme)` gate already used in `ProgressScreen`.
- Produces: `fun scrubIndexFor(pointerX: Float, chartWidthPx: Float, count: Int): Int` (clamped 0..count-1; count<=0 → 0), `data class StoneDaySummary(val day: Long, val sessions: Int, val minutes: Int, val mood: DailyMood?, val reflection: String?)`, `fun stoneSummary(day: Long, sessions: List<CompletedFocusSession>, mood: DailyMood?, reflections: List<FocusReflection>): StoneDaySummary`, `fun isMilestoneStone(day: Long, stageUpDays: Set<Long>, streakMilestoneDays: Set<Long>): Boolean`.

- [ ] **Step 1: Write the failing test**

```kotlin
@Test fun `scrub index clamps to chart bounds`() {
    assertEquals(0, scrubIndexFor(-50f, 700f, 7))
    assertEquals(3, scrubIndexFor(350f, 700f, 7))
    assertEquals(6, scrubIndexFor(9999f, 700f, 7))
    assertEquals(0, scrubIndexFor(100f, 700f, 0))
}
@Test fun `stone summary aggregates one day`() {
    val s = stoneSummary(day = 10L, sessions = listOf(session(minutes = 10), session(minutes = 15)), mood = DailyMood.STEADY, reflections = emptyList())
    assertEquals(2, s.sessions); assertEquals(25, s.minutes); assertEquals(DailyMood.STEADY, s.mood)
}
```

(Use the existing test fixtures/builders in progress commonTest for `CompletedFocusSession`/`FocusReflection` construction; do not invent new ones if helpers exist.)

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :feature:progress:testAndroidHostTest --tests '*ProgressTideTest*'`
Expected: FAIL (unresolved).

- [ ] **Step 3: Implement**

`ProgressTide.kt`: pure logic above. `TideChart` in `ProgressCharts.kt`: Canvas columns on a wave baseline; horizontal drag → `scrubIndexFor`; selected column lifts, wave line follows (draw scope), tooltip card shows day/minutes/sessions from chart points; per-day slider semantics; reduced-motion → tappable column buttons + values (reuse existing bar-chart semantics pattern). `StoneGarden` in `ProgressStreakComponents.kt`: stones along the existing grove path art; tap/long-press → summary card from `stoneSummary`; milestone stones bloom; per-stone content descriptions always present. Gates: both render only when `ecosystemVariantFor(nudgeyTheme().id) != null`; plain themes keep `ProgressBarChart`/`CalendarGrid` untouched. Update/remove only the ecosystem-variant regression tests that pinned the replaced renderings.

- [ ] **Step 4: Run tests to verify they pass**

Run: `./gradlew :feature:progress:testAndroidHostTest`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add feature/progress
git commit -m "feat(progress): scrub-the-tide chart and stepping-stone garden for ecosystem themes"
```

### Task 7: Leaf badge on the Progress tab

**Files:**
- Modify: `core/designsystem/src/commonMain/kotlin/com/littlebridge/nudgey/core/designsystem/component/NudgeyBottomNavigationBar.kt` (item model ~line 101, badge render ~line 532)
- Modify: `app/src/main/kotlin/com/littlebridge/nudgey/NudgeyApp.kt` (badge wiring next to `badgeCount` ~line 767; clear on Progress destination select)
- Test: `app/src/test/kotlin/com/littlebridge/nudgey/navigation/LeafBadgeTest.kt`

**Interfaces:**
- Consumes: numeric `badgeCount` as today; `PendingGrowthStore` (Task 5) / celebration state for stage-up signal.
- Produces: `val badgeLeaf: Boolean = false` new field on the nav item model (leaf glyph rendered instead of count when true; count wins if both set — document precedence in code), and pure `fun leafBadgeVisible(pendingGrowth: Boolean, weeklyComplete: Boolean, visitedSinceEarn: Boolean): Boolean` (= `(pendingGrowth || weeklyComplete) && !visitedSinceEarn`).

- [ ] **Step 1: Write the failing test**

```kotlin
@Test fun `leaf badge shows on earn and clears on visit`() {
    assertTrue(leafBadgeVisible(pendingGrowth = true, weeklyComplete = false, visitedSinceEarn = false))
    assertTrue(leafBadgeVisible(pendingGrowth = false, weeklyComplete = true, visitedSinceEarn = false))
    assertFalse(leafBadgeVisible(pendingGrowth = true, weeklyComplete = true, visitedSinceEarn = true))
    assertFalse(leafBadgeVisible(pendingGrowth = false, weeklyComplete = false, visitedSinceEarn = false))
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests '*LeafBadgeTest*'`
Expected: FAIL (unresolved).

- [ ] **Step 3: Implement**

Add `badgeLeaf` to the nav item; render leaf + dot semantics ("New growth in Progress") when set. App root computes visibility via `leafBadgeVisible(...)` from Task 5's store signal + weekly completion (existing app-level state; reuse, don't add queries); selecting the Progress destination marks visited (clears). Numeric notification badge behavior unchanged.

- [ ] **Step 4: Run tests to verify they pass**

Run: `./gradlew :app:testDebugUnitTest :core:designsystem:testAndroidHostTest`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add core/designsystem app/src/main/kotlin/com/littlebridge/nudgey/NudgeyApp.kt app/src/test
git commit -m "feat(nav): leaf badge on Progress for earned growth"
```

### Task 8: Notifications — Tug-the-Vine + Whispers severity

**Files:**
- Modify: `feature/notifications/src/commonMain/kotlin/com/littlebridge/nudgey/feature/notifications/NotificationFeedModel.kt` (severity mapper)
- Modify: `feature/notifications/.../NotificationLivingSeed.kt` (vine bow in `drawBehind`)
- Modify: `feature/notifications/.../NotificationsScreen.kt` (`NotificationCard` drag + severity knots; sleeping-vine flag from UiState)
- Test: `feature/notifications/src/commonTest/kotlin/com/littlebridge/nudgey/feature/notifications/NotificationSeverityTest.kt` (extend existing feed-model test file if present)

**Interfaces:**
- Consumes: `NotificationFeedSection`/`NotificationSection` (NEEDS_ATTENTION / WORTH_KNOWING / EARLIER as already modeled), existing swipe-to-dismiss (read/delete) and card semantics from HF-130-1, quiet-hours state already in the notifications UiState (if not exposed, add the read-through in the ViewModel — presentation only).
- Produces: `enum class NotificationSeverity { BUD, LEAF, FADED }`, `fun notificationSeverity(section: NotificationSection): NotificationSeverity` (NEEDS_ATTENTION→BUD, WORTH_KNOWING→LEAF, EARLIER→FADED), and card-local drag state (no new public API; vine bow amount is a private draw parameter).

- [ ] **Step 1: Write the failing test**

```kotlin
@Test fun `sections map to whispers severity`() {
    assertEquals(NotificationSeverity.BUD, notificationSeverity(NotificationSection.NEEDS_ATTENTION))
    assertEquals(NotificationSeverity.LEAF, notificationSeverity(NotificationSection.WORTH_KNOWING))
    assertEquals(NotificationSeverity.FADED, notificationSeverity(NotificationSection.EARLIER))
}
```

(Adjust enum entry names to the actual `NotificationSection` entries in the model file — read them first; the mapping above is the contract.)

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :feature:notifications:testAndroidHostTest --tests '*NotificationSeverityTest*'`
Expected: FAIL (unresolved).

- [ ] **Step 3: Implement**

Severity mapper + card styling: BUD cards get the knot treatment + always-visible actions; LEAF standard; FADED lowered alpha (text contrast must still pass — fade surfaces, not text below readable contrast). Tug-the-Vine: long-press horizontal drag on the card (`detectDragGesturesAfterLongPress`) — while held, drag offset feeds the vine's `drawBehind` quadratic bow in `NotificationLivingSeed` and reveals 48dp Open/Snooze buttons under the card; release before threshold snaps back, past threshold triggers the action. Swipe-to-dismiss and all click semantics stay byte-for-byte behaviorally identical. Sleeping vine: when quiet hours are active, vine alpha/particle emission drops to the existing settled profile (reuse ambient config, don't invent new constants). Reduced-motion: no tug (buttons only, as today post-HF-130-1).

- [ ] **Step 4: Run tests to verify they pass**

Run: `./gradlew :feature:notifications:testAndroidHostTest`
Expected: PASS (37 existing + new).

- [ ] **Step 5: Commit**

```bash
git add feature/notifications
git commit -m "feat(notifications): tug-the-vine actions and whispers severity"
```

### Task 9: Settings — Homeland pager, passport profile, world gate

**Files:**
- Modify: `feature/settings/src/commonMain/kotlin/com/littlebridge/nudgey/feature/settings/SettingsScreen.kt` (theme section; account card ~line 2500 post-HF-130-2; App Limits row)
- Modify: `feature/settings/.../SettingsViewModel.kt` only if state needed for pager selection (prefer local remember state)
- Test: `feature/settings/src/commonTest/kotlin/com/littlebridge/nudgey/feature/settings/HomelandPagerTest.kt` (or extend existing settings tests)
- Strings: en/es/hi for gate framing copy if new (`settings_app_limits_gate_title/desc`), passport helpers reuse existing profile strings where possible

**Interfaces:**
- Consumes: `ThemeId` entries + existing theme application path used by today's picker (reuse its apply callback exactly); account streak/session data already in the account card.
- Produces: `fun homelandPages(): List<ThemeId>` (living worlds first — FOREST, OCEAN, EMBERLANDS/FIRE as named in code — then remaining themes; order is the contract), pager selected-page state local to the composable.

- [ ] **Step 1: Write the failing test**

```kotlin
@Test fun `homeland pages lead with the living worlds`() {
    val pages = homelandPages()
    assertEquals(ThemeId.FOREST, pages.first())
    assertTrue(pages.contains(ThemeId.OCEAN))
    assertEquals(pages.size, pages.toSet().size) // no duplicates
}
```

(Assert against the real `ThemeId` entries found in the theme picker code: FOREST first, OCEAN present, living worlds before the plain fallbacks, no duplicates.)

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :feature:settings:testAndroidHostTest --tests '*HomelandPagerTest*'`
Expected: FAIL (unresolved) — if the settings module has no host-test source set, put the pure-function test in `:app:testDebugUnitTest` instead and note it in the commit.

- [ ] **Step 3: Implement**

Replace the theme picker content with a `HorizontalPager` over `homelandPages()`: each page is a living mini-world preview (existing themed backdrop + ambient at low cost); swiping changes only the preview, tap Apply commits through the existing apply path. Reduced-motion: pager without animated transitions (snap), previews static. Passport header: account card avatar gains a ring driven by existing streak/session values (no new data); keep HF-130-2 guest rows exactly as shipped. App Limits row: gate framing copy/icon (strings); behavior (usage-access flow) unchanged. Accessibility live preview: the existing reduce-motion/font-scale rows already recompute the app; add a preview strip under Accessibility that visibly reflects current values (text sample at current font scale, motion state label) — no new settings machinery.

- [ ] **Step 4: Run tests to verify they pass**

Run: `./gradlew :feature:settings:testAndroidHostTest :app:testDebugUnitTest`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add feature/settings core/localization
git commit -m "feat(settings): homeland theme pager, passport profile, world-gate limits"
```

### Task 10: Widget — Pocket Grove stage

**Files:**
- Modify: `app/src/main/kotlin/com/littlebridge/nudgey/widget/TideWidget.kt` (`TideWidgetSnapshot`, RemoteViews binding)
- Modify: `app/src/main/res/layout/widget_tide.xml` (add plant ImageView), drawables as needed (reuse existing ecosystem stage art if available as drawable resources; otherwise simple vector drawables added under `res/drawable/`)
- Test: `app/src/test/kotlin/com/littlebridge/nudgey/widget/TideWidgetStageTest.kt`

**Interfaces:**
- Consumes: `TideWidgetSnapshot` fields as today (sessionsThisWeek etc. — read the current snapshot definition first).
- Produces: `fun widgetStageArt(stageOrdinal: Int?, sessionsThisWeek: Int): WidgetStageArt` returning an enum `{ SEED, SPROUT, YOUNG, MATURE }` (mapping: stageOrdinal ?: derived from sessionsThisWeek thresholds 0/1/2/3+ — builder: reuse the ecosystem stage thresholds already in code if present, else these), mapped to drawable + label in the provider. Tap intents untouched.

- [ ] **Step 1: Write the failing test**

```kotlin
@Test fun `widget stage art grows with the week`() {
    assertEquals(WidgetStageArt.SEED, widgetStageArt(null, 0))
    assertEquals(WidgetStageArt.SPROUT, widgetStageArt(null, 1))
    assertEquals(WidgetStageArt.MATURE, widgetStageArt(stageOrdinal = 4, sessionsThisWeek = 1))
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests '*TideWidgetStageTest*'`
Expected: FAIL (unresolved).

- [ ] **Step 3: Implement**

Add plant ImageView to `widget_tide.xml`; provider sets artwork from `widgetStageArt(...)` of the updated snapshot on the existing refresh path. Copy: keep today's widget strings; add "tap to start" only if not already present (check layout/strings first). No PendingIntent changes.

- [ ] **Step 4: Run tests to verify they pass**

Run: `./gradlew :app:testDebugUnitTest --tests '*TideWidgetStageTest*'`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/kotlin/com/littlebridge/nudgey/widget app/src/main/res app/src/test
git commit -m "feat(widget): pocket grove plant reflects this week's growth"
```

### Task 11: World grammar for shared states

**Files:**
- Modify: `core/designsystem/src/commonMain/kotlin/com/littlebridge/nudgey/core/designsystem/component/StateViews.kt` (existing loading/empty/error views — keep public signatures stable so callers don't change)
- Test: `core/designsystem/src/commonTest/kotlin/com/littlebridge/nudgey/core/designsystem/component/StateMotifTest.kt`
- Strings: reuse existing state copy; new strings only with en/es/hi in the same commit

**Interfaces:**
- Consumes: current `StateViews` composables and their callers (signatures unchanged).
- Produces: `enum class StateMotif { MIST, SEED, FROST, GATE }` and `fun stateMotifFor(kind: StateViewKind): StateMotif` — pure mapping the restyled views render from (loading→MIST, empty→SEED, error→FROST, permission-denied→GATE). If `StateViews.kt` has no kind enum today, introduce the mapping over its existing entry points with the smallest API addition that keeps callers compiling unchanged.

- [ ] **Step 1: Write the failing test**

```kotlin
@Test fun `each shared state maps to its world motif`() {
    assertEquals(StateMotif.MIST, stateMotifFor(StateViewKind.LOADING))
    assertEquals(StateMotif.SEED, stateMotifFor(StateViewKind.EMPTY))
    assertEquals(StateMotif.FROST, stateMotifFor(StateViewKind.ERROR))
    assertEquals(StateMotif.GATE, stateMotifFor(StateViewKind.PERMISSION_DENIED))
}
```

(Adapt `StateViewKind` entry names to the real ones in `StateViews.kt` — the four-way mapping and motif names are the contract.)

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :core:designsystem:testAndroidHostTest --tests '*StateMotifTest*'`
Expected: FAIL (unresolved).

- [ ] **Step 3: Implement**

Restyle inside `StateViews.kt` only: loading → mist-haze skeleton (static under reduced motion), empty → dormant seed motif (current world glyph, still), error → frosted retry card (existing retry semantics/targets unchanged), permission-denied → closed-gate presentation keeping the existing Settings action. Offline keeps the shipped quiet status banner (no change beyond motif alignment if it already uses these views). No caller changes.

- [ ] **Step 4: Run tests to verify they pass**

Run: `./gradlew :core:designsystem:testAndroidHostTest`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add core/designsystem core/localization
git commit -m "feat(designsystem): shared states speak the world grammar"
```

### Task 12: Verification gate (host suite + LM-F100 device pass)

**Files:**
- None (verification only; fixes from failures go into the owning task's commit as follow-up fixes, called out in the report)

**Interfaces:**
- Consumes: Tasks 1–10 builds.
- Produces: evidence record in the delivery report (commands + exit codes + screenshot paths).

- [ ] **Step 1: Full host verification**

Run: `./gradlew :feature:progress:testAndroidHostTest :feature:notifications:testAndroidHostTest :feature:focus:testAndroidHostTest :core:designsystem:testAndroidHostTest :app:testDebugUnitTest :app:lintDebug`
Expected: BUILD SUCCESSFUL, 0 lint errors. (Known pre-existing failure excluded and not counted: connected `MindfulNotificationCenterTest`/`ProgressScrollTest` Compose-idle timeouts, verified identical on base `de2d598`.)

- [ ] **Step 2: Assemble + install**

Run: `./gradlew :app:assembleDebug -Pnudgey.versionCode=<next> -Pnudgey.versionName=1.3.0 && adb -s <LM-F100 serial from 'adb devices -l'> install -r app/build/outputs/apk/debug/app-debug.apk`
Expected: installed versionCode matches; app launches, no entries in `logcat -b crash`.

- [ ] **Step 3: Device pass — Forest + Ocean, per surface**

For each of Home / Focus-complete / Progress (tide + stones) / Notifications (vine tug + severity) / Settings (pager + passport) / widget home-screen: install, navigate, capture `android screen capture` into `build/ui-verification/everything-grows-wave1/<run-id>/`, and compare against the spec's per-screen signatures. Specifically confirm: dormant seeds at 0/3; orb drag sprouts Focus; completion plants on next Progress visit; calm mode hides streak numbers; guest rows unchanged (HF-130-2 regression check).

- [ ] **Step 4: Device pass — Review Focus conditions**

Reduced-motion ON: orb/tug/scrub/pager degrade to buttons, scenes frozen (screenshot). 200% font: no clipped actions on tide/stones (layout dump). Plain theme: old charts/pickers render (screenshot). Airplane mode toggle: world renders from local data, banners behave as shipped. Brand-new-user state is covered by host tests (empty inputs); do not wipe device data to force it.

- [ ] **Step 5: Report**

Record exact commands, exit codes, skipped checks (connected tests, with pre-existing classification), artifact paths, and any deviations found. Do not claim visual parity from compilation alone.
