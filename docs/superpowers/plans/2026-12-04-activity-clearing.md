# Try Something Instead — The Clearing Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Turn the activity landing into a living clearing: a real explorer crest, mood/time choices, five category trails, and a featured quest — with real progression from completed sessions and no lost actions.

**Architecture:** Keep the landing as the composition root and the catalogue/session logic untouched. Add one pure `ActivityProgress` model + trail helper, extend the existing filter with an optional energy filter, add completed-session progress to the landing ViewModel, and build the new cleaning components in a focused `ActivityClearingComponents.kt`. Reuse the existing featured/quick-pick cards with optional badges.

**Tech Stack:** Kotlin Multiplatform, Compose Multiplatform 1.7.3, Material 3, Compose resources, Koin, Compose UI tests, Gradle 9.6.

**Spec:** `docs/superpowers/specs/2026-12-04-activity-clearing-design.md`

## Global Constraints

- No XP, currency, levels, loot or invented progress. Real data only: favourites, completed sessions, distinct tried IDs, minutes, completed today, activity-day streak, catalogue counts.
- No changes to the catalogue, session/completion logic, detail/session/completion screens, All Activities, or navigation.
- Keep tags: `activity_landing`, `activity_landing_list`, `activity_featured`, `activity_card_*`, `activity_favorite`, search/filter tags, shared-element art keys.
- Keep search, the category filter panel, favourites toggle, empty states, snackbar errors, quick picks and `onOpenAll`.
- Catalogue is 10 activities today; every denominator is derived from `catalogue.size` / per-category counts, never hardcoded.
- The energy dial renders only energies present in the catalogue (today Low + Medium; no dead High stop).
- Six new strings only: `activity_tried` = "Tried", `activity_trails_title` = "Explore trails", `activity_energy_prompt` = "Pick your energy", `activity_time_prompt` = "How much time?", `activity_trail_complete` = "Trail complete", `activity_today` = "Today".
- Respect `rememberReduceMotion()` / `LocalNudgeyLowRam`; one ambient animation.
- 48dp targets, headings, selected/state descriptions, no colour-only state.
- Forest first; Ocean via palette tokens.
- LM-F100 only (`ANDROID_SERIAL=192.168.1.30:5555`); never use the tablet; never run `wm size`.
- Stage only the files named per task; the tree has unrelated uncommitted work.

## Review Focus

1. **Real progress:** tried IDs are distinct, minutes/streak/today come from completed sessions, trail denominators are catalogue-derived, and values refresh after returning from a completed activity.
2. **Filters:** energy/time selection + tap-again clears, result count updates, featured/quick picks derive from the filtered list; search/category/favourites/empty states unchanged.
3. **Nothing lost:** existing tags/actions/All Activities/shared transitions still work; `NavigationMotionTest` and `AccessibilityTargetTest` stay green.
4. **A11y:** crest progress and label-first stats, 48dp dial/tokens with selected semantics, trail state descriptions, headings, large-font layout.
5. **Motion/perf:** one ambient, no per-card infinite loops, favourite spark one-shot, reduced-motion/low-RAM static.

## File Structure

- `feature/activities/.../ActivityProgress.kt` (new) — pure progress + trail model.
- `feature/activities/.../ActivityFilters.kt` — optional energy filter.
- `feature/activities/.../ActivityDiscoveryViewModels.kt` — landing state/VM.
- `feature/activities/.../ActivityClearingComponents.kt` (new) — crest, mood dial, time tokens, trail card, badges.
- `feature/activities/.../ActivityComponents.kt` — optional energy/tried params on featured/quick-pick cards.
- `feature/activities/.../ActivityLandingScreen.kt` — composition.
- `core/localization/.../values/strings.xml` — six strings.
- `feature/activities/src/commonTest/.../ActivityProgressTest.kt` (new), `ActivityFiltersEnergyTest.kt` (new).
- `app/src/androidTest/.../ActivityLandingTest.kt` (new).

---

### Task 1: Progress model, energy filter, VM state

**Files:**
- Create: `feature/activities/src/commonMain/kotlin/com/littlebridge/nudgey/feature/activities/ActivityProgress.kt`
- Create: `feature/activities/src/commonTest/kotlin/com/littlebridge/nudgey/feature/activities/ActivityProgressTest.kt`
- Create: `feature/activities/src/commonTest/kotlin/com/littlebridge/nudgey/feature/activities/ActivityFiltersEnergyTest.kt`
- Modify: `feature/activities/src/commonMain/kotlin/com/littlebridge/nudgey/feature/activities/ActivityFilters.kt`
- Modify: `feature/activities/src/commonMain/kotlin/com/littlebridge/nudgey/feature/activities/ActivityDiscoveryViewModels.kt`
- Modify: `core/localization/src/commonMain/composeResources/values/strings.xml`

**Interfaces:**
- Produces: `@Immutable data class ActivityProgress(val triedIds: Set<String> = emptySet(), val completedToday: Int = 0, val streakDays: Int = 0, val totalMinutes: Int = 0)` with `triedCount: Int`.
- Produces: `internal fun activityProgressFor(sessions: List<CompletedActivitySession>, todayEpochDay: Long): ActivityProgress`.
- Produces: `@Immutable data class TrailProgress(val tried: Int, val total: Int)` with `complete: Boolean`.
- Produces: `internal fun trailProgressFor(progress: ActivityProgress, activities: List<Pair<String, ActivityCategory>>): Map<ActivityCategory, TrailProgress>` (ids + categories; the screen builds the pairs, tests do not need to construct `ResolvedActivity`).
- Produces: `filterActivities(..., energy: ActivityEnergy? = null)` (default keeps existing callers).
- Produces on `ActivityLandingUiState`: `energy: ActivityEnergy? = null`, `duration: ActivityDurationFilter = ALL`, `progress: ActivityProgress = ActivityProgress()`.
- Produces on `ActivityLandingViewModel`: `selectEnergy(ActivityEnergy)` (toggles), `selectDuration(ActivityDurationFilter)` (toggles).

- [ ] **Step 1: Write the failing progress tests**

```kotlin
class ActivityProgressTest {
    @Test fun `empty sessions are zero progress`() {
        assertEquals(ActivityProgress(), activityProgressFor(emptyList(), 100))
    }

    @Test fun `distinct tried ids and minutes are counted`() {
        val p = activityProgressFor(
            listOf(session("go-for-a-walk", day = 100, minutes = 5), session("go-for-a-walk", day = 99, minutes = 5), session("journal", day = 100, minutes = 10)),
            100,
        )
        assertEquals(setOf("go-for-a-walk", "journal"), p.triedIds)
        assertEquals(2, p.triedCount)
        assertEquals(20, p.totalMinutes)
    }

    @Test fun `today and streak use completed days`() {
        val p = activityProgressFor(
            listOf(session("a", 100, 5), session("b", 99, 5), session("c", 98, 5)),
            100,
        )
        assertEquals(1, p.completedToday)
        assertEquals(3, p.streakDays)
    }

    @Test fun `trail counts are per category and complete at the catalogue total`() {
        val activities = listOf("a" to ActivityCategory.MOVE, "b" to ActivityCategory.MOVE, "c" to ActivityCategory.CREATE)
        val p = ActivityProgress(triedIds = setOf("a", "b"))
        val trails = trailProgressFor(p, activities)
        assertEquals(2, trails.getValue(ActivityCategory.MOVE).tried)
        assertEquals(2, trails.getValue(ActivityCategory.MOVE).total)
        assertTrue(trails.getValue(ActivityCategory.MOVE).complete)
        assertEquals(0, trails.getValue(ActivityCategory.CREATE).tried)
        assertEquals(1, trails.getValue(ActivityCategory.CREATE).total)
        assertFalse(trails.getValue(ActivityCategory.CREATE).complete)
    }
}
```

Add a small `session()` / `resolved()` helper in the test.

- [ ] **Step 2: Run the tests to verify they fail**

Run: `./gradlew :feature:activities:testAndroidHostTest --tests "*ActivityProgressTest"`
Expected: FAIL — `ActivityProgress` / `activityProgressFor` / `trailProgressFor` unresolved.

- [ ] **Step 3: Implement the progress + trail model and strings**

`activityProgressFor` builds distinct IDs, sums `durationMillis / 60_000`, and uses `ActivityStatsCalculator.calculate` for today/streak. `trailProgressFor` groups the `(id, category)` pairs by category and counts tried IDs. Add the six strings.

- [ ] **Step 4: Add the energy filter test**

```kotlin
@Test fun `energy filter keeps only matching activities`() {
    val activities = listOf(resolved("low", energy = LOW), resolved("med", energy = MEDIUM), resolved("high", energy = HIGH))
    assertEquals(listOf("med"), filterActivities(activities, "", null, ALL, POPULAR, emptySet(), energy = MEDIUM).map { it.id })
    assertEquals(listOf("low"), filterActivities(activities, "", null, ALL, POPULAR, emptySet(), energy = LOW).map { it.id })
    assertEquals(3, filterActivities(activities, "", null, ALL, POPULAR, emptySet(), energy = null).size)
}
```

- [ ] **Step 5: Implement the energy filter and run the tests**

Add `energy: ActivityEnergy? = null` to `filterActivities` and filter `activity.activity.energy == energy` when non-null.

Run: `./gradlew :feature:activities:testAndroidHostTest`
Expected: PASS.

- [ ] **Step 6: Add the VM state/collector**

In `ActivityLandingUiState` add `energy`, `duration`, `progress`. In the VM init:

```kotlin
viewModelScope.launch {
    store.observeCompletedSessions()
        .catch { emit(emptyList()) }
        .collect { sessions ->
            _state.update { it.copy(progress = activityProgressFor(sessions, clock.localEpochDay())) }
        }
}
```

Add `selectEnergy(energy)` and `selectDuration(duration)` that toggle to null / ALL when the same value is selected.

- [ ] **Step 7: Compile and commit**

Run: `./gradlew :feature:activities:testAndroidHostTest :app:assembleDebug`
Expected: BUILD SUCCESSFUL.

```bash
git add feature/activities/src/commonMain/kotlin/com/littlebridge/nudgey/feature/activities/ActivityProgress.kt \
  feature/activities/src/commonMain/kotlin/com/littlebridge/nudgey/feature/activities/ActivityFilters.kt \
  feature/activities/src/commonMain/kotlin/com/littlebridge/nudgey/feature/activities/ActivityDiscoveryViewModels.kt \
  feature/activities/src/commonTest/kotlin/com/littlebridge/nudgey/feature/activities/ActivityProgressTest.kt \
  feature/activities/src/commonTest/kotlin/com/littlebridge/nudgey/feature/activities/ActivityFiltersEnergyTest.kt \
  core/localization/src/commonMain/composeResources/values/strings.xml
git commit -m "feat(activities): progress, trail and energy model"
```

---

### Task 2: Instrumented contract tests (red first)

**Files:**
- Create: `app/src/androidTest/kotlin/com/littlebridge/nudgey/ActivityLandingTest.kt`

**Interfaces:**
- Consumes tags from Tasks 3–4: `activity_explorer_crest`, `activity_tried_stat`, `activity_streak_stat`, `activity_today_stat`, `activity_energy_low`, `activity_energy_medium`, `activity_time_5`, `activity_time_10`, `activity_time_15`, `activity_time_30`, `activity_trail_move/create/unwind/learn/connect`, `activity_featured`.
- Navigation: `home_see_all_activities` → `activity_landing` (same as NavigationMotionTest).

- [ ] **Step 1: Write the tests**

- `clearingShowsCrestAndChoices`: launch, navigate landing, wait `activity_explorer_crest`, assert the three stat tags, the Low/Medium energy stops (today only these exist), the four time tokens, and `activity_featured`.
- `energyChoiceFilters`: click `activity_energy_medium`, assert it is selected (`SemanticsProperties.Selected == true`) and the crest/quest still exist; click again, assert unselected.
- `timeChoiceFilters`: click `activity_time_5`, assert selected; click again, assert unselected.
- `trailsExist`: scroll to and assert all five `activity_trail_*` tags, and that the trail card for Move exists with a non-empty content description.

- [ ] **Step 2: Run RED**

Run: `ANDROID_SERIAL=192.168.1.30:5555 ./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.littlebridge.nudgey.ActivityLandingTest`
Expected: FAIL — new tags missing.

- [ ] **Step 3: Commit**

```bash
git add app/src/androidTest/kotlin/com/littlebridge/nudgey/ActivityLandingTest.kt
git commit -m "test(activities): clearing contract tests"
```

---

### Task 3: Clearing components

**Files:**
- Create: `feature/activities/src/commonMain/kotlin/com/littlebridge/nudgey/feature/activities/ActivityClearingComponents.kt`
- Modify: `feature/activities/src/commonMain/kotlin/com/littlebridge/nudgey/feature/activities/ActivityComponents.kt` (optional card params only)

**Interfaces:**
- Produces:
  - `ActivityExplorerCrest(tried: Int, total: Int, completedToday: Int, streakDays: Int, modifier: Modifier = Modifier)`
  - `ActivityMoodDial(selected: ActivityEnergy?, available: List<ActivityEnergy>, onSelect: (ActivityEnergy) -> Unit, modifier: Modifier = Modifier)`
  - `ActivityTimeTokens(selected: ActivityDurationFilter, onSelect: (ActivityDurationFilter) -> Unit, modifier: Modifier = Modifier)`
  - `ActivityTrailCard(category: ActivityCategory, tried: Int, total: Int, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier)`
- Extends with defaults:
  - `FeaturedActivityCard(..., energyLabel: String? = null, tried: Boolean = false)`
  - `QuickPickCard(..., energyLabel: String? = null, tried: Boolean = false)`

Required tags: `activity_explorer_crest`, `activity_tried_stat`, `activity_streak_stat`, `activity_today_stat`, `activity_energy_<name>`, `activity_time_5/10/15/30`, `activity_trail_<category>`.

- [ ] **Step 1: Explorer crest**

A row of three stat chips: `tried / total` + "Tried", `streakDays` + "Streak" (`activity_completed_streak`), `completedToday` + "Today"; a progress ring for `tried/total`; merged content description; tag the crest and each stat.

- [ ] **Step 2: Mood dial**

Segmented stops generated from `available`; each 48dp, icon + label, selected glow + `selectableGroup` + `Role.RadioButton` + `selected` + state description; tag `activity_energy_${energy.name.lowercase()}`. No High stop unless present.

- [ ] **Step 3: Time tokens**

Four 48dp chips from `ActivityDurationFilter` (5/10/15/30); selected glow; `selectableGroup`; tags `activity_time_5/10/15/30`; tap again clears (caller handles toggle).

- [ ] **Step 4: Trail card**

Glass card with the category icon/label, `tried / total`, a progress bar/ring, a "Trail complete" check badge when complete, selected ring/glow; clickable; the tag node owns the selectable state and a merged `contentDescription` including the category, tried/total and complete state (the contract test requires a non-empty description), plus `stateDescription` including selected/tried/total/complete; tag `activity_trail_${category.name.lowercase()}`. Selected must be explicitly true/false on the tagged node, as the test checks both.

- [ ] **Step 5: Card badges**

Add the optional `energyLabel` and `tried` params to the featured/quick cards with defaults (no visual change when null/false): an energy/user pill beside the duration and a check "Tried" chip. Keep existing tags and click.

- [ ] **Step 6: Compile and commit**

Run: `./gradlew :feature:activities:compileAndroidMain`
Expected: BUILD SUCCESSFUL.

```bash
git add feature/activities/src/commonMain/kotlin/com/littlebridge/nudgey/feature/activities/ActivityClearingComponents.kt \
  feature/activities/src/commonMain/kotlin/com/littlebridge/nudgey/feature/activities/ActivityComponents.kt
git commit -m "feat(activities): clearing components"
```

---

### Task 4: Screen composition

**Files:**
- Modify: `feature/activities/src/commonMain/kotlin/com/littlebridge/nudgey/feature/activities/ActivityLandingScreen.kt`

**Interfaces:**
- Consumes everything from Tasks 1 and 3.
- Produces the composed screen with all tags from Task 2.

- [ ] **Step 1: Compute the clearing state**

`filterActivities(..., energy = state.energy, duration = state.duration)`; `availableEnergies` from the catalogue; intersect the progress tried IDs with the local catalogue before rendering: `val localTried = state.progress.triedIds intersect all.map { it.id }.toSet()`; `trails = trailProgressFor(state.progress.copy(triedIds = localTried), all.map { it.id to it.activity.category })`; `resultCount = activities.size`. The crest uses `localTried.size`, never the raw set, so a remote ID from a newer client cannot exceed the catalogue total.

- [ ] **Step 2: Hero crest and choices**

After the subtitle: `ActivityExplorerCrest(state.progress.triedCount, all.size, state.progress.completedToday, state.progress.streakDays)`. After the search: `ActivityMoodDial` (if energies exist), `ActivityTimeTokens`, and one live result count using `activity_result_count` with `Modifier.testTag("activity_result_count")` (`liveRegion = Polite`). All new tags must remain descendants of `activity_landing_list`. Then the trails section (`activity_trails_title`, 2-column grid narrow / 5 across wide; call `selectCategory` and toggle).

- [ ] **Step 3: Quest and quick picks**

Pass `energyLabel = stringResource(activity.activity.energy.label)` and `tried = activity.id in state.progress.triedIds` to the featured card and quick picks. Keep `activity_featured` on the featured card and all `activity_card_*` tags. Keep the shared-element art keys.

- [ ] **Step 4: Width cap and layout**

Keep the LazyColumn; cap content width at 760dp centered (`widthIn(max = 760.dp)` before `fillMaxWidth`), leaving the backdrop full width. Keep the top bar, search, filter panel, favourites toggle, empty states, snackbar and `onOpenAll`.

- [ ] **Step 5: Strengthen the filter test**

Extend `ActivityLandingTest.energyChoiceFilters` (test file) to verify the screen wiring, not just selection: read the `activity_result_count` text, select Medium, wait until the text changes, deselect, wait until it returns to the original. Do not hardcode counts (catalogue-derived). This makes a missing `energy` pass-through fail.

- [ ] **Step 6: Run the contract tests**

Run: `ANDROID_SERIAL=192.168.1.30:5555 ./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.littlebridge.nudgey.ActivityLandingTest`
Expected: 4 tests PASS.

- [ ] **Step 7: Run the existing gates**

Run: `./gradlew :app:assembleDebug :feature:activities:testAndroidHostTest :app:testDebugUnitTest :core:designsystem:testAndroidHostTest`
Expected: BUILD SUCCESSFUL.
Run on LM-F100: `NavigationMotionTest`, `ActivityFlowTest`, `AccessibilityTargetTest` (confirm only the two known pre-existing failures: `calendar_arrow` 44dp and Activities favorite timeout; the activity checks must pass).
Do not run `AdaptiveLayoutTest` (it uses `wm size`, which is forbidden).

- [ ] **Step 8: Commit**

```bash
git add feature/activities/src/commonMain/kotlin/com/littlebridge/nudgey/feature/activities/ActivityLandingScreen.kt
git commit -m "feat(activities): the clearing landing"
```

---

### Task 5: Verification, screenshots and independent review

**Files:** none (read-only except `build/ui-verification/`).

- [ ] **Step 1: Forest device pass (LM-F100)**

Capture top (crest + choices), trails, quest, quick picks, favourites spark, search, filter, empty state, detail and back under `build/ui-verification/activities-redesign/final/`.

- [ ] **Step 2: Ocean pass**

Switch Settings → Appearance → Ocean; capture top + one trail; restore Forest.

- [ ] **Step 3: Independent review**

`pr-reviewer` + `accessibility-auditor` read-only on the diff; verify and fix confirmed findings only.

- [ ] **Step 4: Report**

Commands, exit codes, screenshots, review findings, unverified large-font/TalkBack/RTL checks.

## Self-Review Notes

- Spec coverage: progress/streak (Task 1), crest/choices/trails/components (Task 3), composition (Task 4), tests (Tasks 1/2/4), verification (Task 5).
- No catalogue/session/detail/All Activities changes; no XP/currency.
- Energy stops derive from the catalogue; High is absent today by design.
- All six new strings are fixed; reuse `activity_result_count`, `activity_streak_days`, `activity_completed_streak`, `activity_start`.
- The new components live in a focused file instead of growing `ActivityComponents.kt`; the two reusable cards get optional defaults.
- Contract tests navigate with `home_see_all_activities`, the same path as `NavigationMotionTest`.
