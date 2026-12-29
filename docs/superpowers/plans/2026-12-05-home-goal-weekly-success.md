# Home Goal Plan and Weekly Success Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Make the onboarding goal drive Home's focus plan and make three intentional sessions per week the primary success frame, without changing the focus engine, XP thresholds, themes, or saved user data.

**Architecture:** A pure `HomePlan` helper in `:feature:home` selects plan minutes from `firstSessionMinutes(goal)` and orders the activity rail with `recommendToday`. `FocusStatsCalculator` gains a Monday-based `sessionsThisWeek`. Home renders a three-segment weekly strip. `MissionCenter` applies an app-side policy: the weekly session mission targets 3, manual missions award 0 XP, and a `FocusPlanProvider` makes the daily focus mission require the user's planned minutes. The flag-off Today route, its dismiss state, and the dead `HomeCheckInCard` are removed.

**Tech Stack:** Kotlin Multiplatform, Compose Multiplatform, Koin, kotlin.test/JUnit4, Compose UI tests, Gradle, Compose resources.

**Spec:** Requirements are the 2026-12-05 full-app review items 2 and 3, reproduced in the Requirements section below. No external spec file exists for this change.

## Requirements

**Item 2 — goal-driven Home**
- Home hero minutes must equal: `LESS_FOCUS 10`, `BUILD_HABIT 15`, `SLEEP_BETTER 15`, `REDUCE_SCROLLING 25`.
- The first replacement activity must follow the same goal mapping (via `recommendToday`).
- Changing the goal in Settings must update Home immediately.
- Retire the Today route/tab and remove the dead Home check-in card.

**Item 3 — weekly success**
- Home and Progress lead with a weekly 3-session frame.
- Daily target becomes an optional setting with default 1; it is not the Home header.
- The weekly session mission targets 3.
- The daily focus mission derives from the same goal plan (10/15/15/25).
- Manual/self-report missions award 0 XP.
- A 3x/week user never sees "behind"; 3/3 has a calm completion state.

## Global Constraints

- Do not modify `FocusSessionManager`, session persistence, completion idempotency, notification behavior, theme bundles, or the six-level XP thresholds.
- Do not add dependencies.
- All new copy must exist in `values`, `values-hi`, and `values-es`.
- `WEEKLY_SESSIONS` target is exactly 3; `SHORT_BREAK` and `SOCIAL_FREE` reward 0 XP.
- Manual claims contribute 0 XP, including claims already stored on the device. This intentionally removes manual XP from the displayed total; it is the approved policy change, not a migration bug.
- Default daily goal is 1; existing users with a saved goal keep their saved value.
- Weeks start Monday, using the app's epoch-day clock.
- Emberlands/Fire rendering is untouched.
- Every behavior change starts with a failing test. Never edit production code before the test run fails for the expected reason.
- Physical-device verification only: LM-F100 `192.168.1.30:5555`; no emulator or tablet.
- Preserve user changes and do not push, merge, or publish without approval.

## Review Focus

These are the failure modes most likely to bite a user, and each is pinned to a task's tests:

1. **Goal is null or skipped** — Home must fall back to the configured duration and preserve current activity ordering, not crash or show 0 minutes. (Task 1)
2. **Goal changes while Home is visible** — the hero minutes and activity ordering must recompose immediately from the new goal. (Tasks 1–2)
3. **Week boundary and timezone** — a Sunday session must belong to the week that started the previous Monday; a session from the previous week must not count. (Task 2)
4. **Server mission content disagrees** — a server target of 5 or a manual reward of 30 must still render 3 and 0; historical claims must not gain new XP. (Task 5)
5. **Plan change or short session** — a 10-minute session must complete a 10-minute plan but not a 25-minute plan, including after the goal changes mid-day. (Task 6)

---

## File Structure

**Create**
- `feature/home/src/commonMain/kotlin/com/littlebridge/nudgey/feature/home/HomePlan.kt` — pure goal → minutes/activity order.
- `feature/home/src/commonTest/kotlin/com/littlebridge/nudgey/feature/home/HomePlanTest.kt`
- `core/domain/src/commonTest/kotlin/com/littlebridge/nudgey/core/domain/focus/FocusStatsWeeklyTest.kt`
- `core/domain/src/commonMain/kotlin/com/littlebridge/nudgey/core/domain/focus/FocusPlanProvider.kt`
- `feature/missions/src/commonTest/kotlin/com/littlebridge/nudgey/feature/missions/MissionPolicyTest.kt`
- `feature/missions/src/commonTest/kotlin/com/littlebridge/nudgey/feature/missions/MissionPlanPolicyTest.kt`
- `app/src/androidTest/kotlin/com/littlebridge/nudgey/HomeWeeklyHeaderTest.kt`

**Modify**
- `feature/home/src/commonMain/kotlin/com/littlebridge/nudgey/feature/home/HomeScreen.kt`
- `app/src/main/kotlin/com/littlebridge/nudgey/NudgeyApp.kt`
- `app/src/main/kotlin/com/littlebridge/nudgey/OnboardingPreferences.kt`
- `core/domain/src/commonMain/kotlin/com/littlebridge/nudgey/core/domain/focus/FocusModels.kt`
- `feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/ProgressCanopy.kt`
- `feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/ProgressScreen.kt`
- `feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/ProgressModels.kt`
- `feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionModels.kt`
- `feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionCenter.kt`
- `feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/di/MissionsModule.kt`
- `app/src/main/kotlin/com/littlebridge/nudgey/di/AppModules.kt`
- `feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionsComponents.kt`
- `feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionDetailScreen.kt`
- `core/navigation/src/commonMain/kotlin/com/littlebridge/nudgey/core/navigation/AppRoute.kt`
- `core/localization/src/commonMain/composeResources/values/strings.xml`
- `core/localization/src/commonMain/composeResources/values-hi/strings.xml`
- `core/localization/src/commonMain/composeResources/values-es/strings.xml`

**Delete**
- `feature/home/src/commonMain/kotlin/com/littlebridge/nudgey/feature/home/TodayScreen.kt`
- `app/src/androidTest/kotlin/com/littlebridge/nudgey/TodayScreenFlowTest.kt`

---

### Task 1: Goal-driven Home plan helper

**Files:**
- Create: `feature/home/src/commonMain/kotlin/com/littlebridge/nudgey/feature/home/HomePlan.kt`
- Create: `feature/home/src/commonTest/kotlin/com/littlebridge/nudgey/feature/home/HomePlanTest.kt`
- Modify: `feature/home/src/commonMain/kotlin/com/littlebridge/nudgey/feature/home/HomeScreen.kt`
- Modify: `app/src/main/kotlin/com/littlebridge/nudgey/NudgeyApp.kt`

**Interfaces:**
- Produces: `internal data class HomePlan(val focusMinutes: Int, val orderedActivities: List<FeaturedActivity>)`
- Produces: `internal fun homePlan(goal: OnboardingGoal?, fallbackMinutes: Int, mood: DailyMood?, sessionsToday: Int, dailyGoalSessions: Int, activities: List<FeaturedActivity>): HomePlan`
- Changes: `HomeScreen(onStartFocus: (Int) -> Unit)` so the hero's Start action uses the planned minutes, not the saved default.
- Consumes: `firstSessionMinutes(goal)` and `recommendToday(...)` from `TodayPlan.kt`; `FeaturedActivity` from `HomeFeaturedActivities.kt`; `FocusStartRequests` in `NudgeyApp`.

- [ ] **Step 1: Write the failing test**

```kotlin
package com.littlebridge.nudgey.feature.home

import com.littlebridge.nudgey.core.domain.profile.DailyMood
import com.littlebridge.nudgey.core.domain.profile.OnboardingGoal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HomePlanTest {

    @Test
    fun `goal sets home focus minutes`() {
        assertEquals(10, plan(OnboardingGoal.LESS_FOCUS).focusMinutes)
        assertEquals(15, plan(OnboardingGoal.BUILD_HABIT).focusMinutes)
        assertEquals(15, plan(OnboardingGoal.SLEEP_BETTER).focusMinutes)
        assertEquals(25, plan(OnboardingGoal.REDUCE_SCROLLING).focusMinutes)
    }

    @Test
    fun `missing goal keeps configured duration and activity order`() {
        val result = homePlan(
            goal = null,
            fallbackMinutes = 25,
            mood = DailyMood.LOW,
            sessionsToday = 0,
            dailyGoalSessions = 1,
            activities = emptyList(),
        )
        assertEquals(25, result.focusMinutes)
        assertTrue(result.orderedActivities.isEmpty())
    }

    private fun plan(goal: OnboardingGoal) = homePlan(
        goal = goal,
        fallbackMinutes = 25,
        mood = null,
        sessionsToday = 0,
        dailyGoalSessions = 1,
        activities = emptyList(),
    )
}
```

- [ ] **Step 2: Run the test and watch it fail**

Run: `./gradlew :feature:home:testAndroidHostTest --tests "*HomePlanTest" --console=plain`
Expected: FAIL with "unresolved reference: homePlan" or `HomePlan`.

- [ ] **Step 3: Implement `HomePlan.kt`**

```kotlin
package com.littlebridge.nudgey.feature.home

import com.littlebridge.nudgey.core.domain.profile.DailyMood
import com.littlebridge.nudgey.core.domain.profile.OnboardingGoal

internal data class HomePlan(
    val focusMinutes: Int,
    val orderedActivities: List<FeaturedActivity>,
)

internal fun homePlan(
    goal: OnboardingGoal?,
    fallbackMinutes: Int,
    mood: DailyMood?,
    sessionsToday: Int,
    dailyGoalSessions: Int,
    activities: List<FeaturedActivity>,
): HomePlan {
    if (goal == null) {
        val ordered = if (mood == null) activities else personalizeFeaturedActivities(activities, mood)
        return HomePlan(focusMinutes = fallbackMinutes, orderedActivities = ordered)
    }
    val recommended = recommendToday(
        goal = goal,
        mood = mood,
        sessionsToday = sessionsToday,
        dailyGoalSessions = dailyGoalSessions,
        activities = activities,
    )
    val preferred = recommended.activity
    val ordered = if (preferred == null) {
        if (mood == null) activities else personalizeFeaturedActivities(activities, mood)
    } else {
        listOf(preferred) + activities.filterNot { it.id == preferred.id }
    }
    return HomePlan(
        focusMinutes = firstSessionMinutes(goal),
        orderedActivities = ordered,
    )
}
```

- [ ] **Step 4: Run the test and make it pass**

Run: `./gradlew :feature:home:testAndroidHostTest --tests "*HomePlanTest" --console=plain`
Expected: PASS, 2 tests.

- [ ] **Step 5: Wire HomeScreen and NudgeyApp**

In `HomeScreen.kt`:
- Add parameters after `focusDurationMinutes`:
```kotlin
onboardingGoal: OnboardingGoal? = null,
```
- Replace the two lines that compute `orderedActivities`:
```kotlin
val plan = remember(
    activities,
    onboardingGoal,
    checkInMood,
    sessionsToday,
    dailyGoalSessions,
    focusDurationMinutes,
) {
    homePlan(
        goal = onboardingGoal,
        fallbackMinutes = focusDurationMinutes,
        mood = checkInMood,
        sessionsToday = sessionsToday,
        dailyGoalSessions = dailyGoalSessions,
        activities = activities,
    )
}
val orderedActivities = plan.orderedActivities
```
- Pass `focusDurationMinutes = plan.focusMinutes` to both `FocusCard` calls.
- Change the `HomeScreen` parameter and `FocusCard` signature to:
```kotlin
onStartFocus: (Int) -> Unit = {},
```
- In `FocusCard`, keep `focusDurationMinutes` and make the button call `onStartFocus(focusDurationMinutes)`.
- In both `FocusCard` call sites, pass the plan minutes. In both `TideResetCard` call sites, change `onStart = onStartFocus` to `onStart = { onStartFocus(plan.focusMinutes) }`.
- Import `OnboardingGoal`.

In `NudgeyApp.kt`:
- In the Home composable, pass:
```kotlin
onboardingGoal = onboardingGoal,
```
- Change the Home `onStartFocus` callback to:
```kotlin
onStartFocus = { minutes ->
    if (focusEnabled) {
        focusStartRequests.requestStart(minutes)
        navController.navigate(AppRoute.Focus.route) { launchSingleTop = true }
    } else {
        scope.launch { snackbarHostState.showSnackbar(comingSoonMessage) }
    }
},
```
- The `onboardingGoal` state already updates from the Settings callback at `NudgeyApp.kt:1121-1125`, so no new state is needed. Because `HomeScreen` reads `onboardingGoal` through `homePlan`, a Settings change recomposes the hero minutes immediately.
- Reuse the existing `TodayScreen` start pattern at `NudgeyApp.kt:937-943`; `FocusStartRequests` stores the pending duration, so emitting before navigation is safe.

- [ ] **Step 6: Run the module tests and compile**

Run: `./gradlew :feature:home:testAndroidHostTest :app:compileDebugKotlin --console=plain`
Expected: PASS and successful compile.

- [ ] **Step 7: Commit**

```bash
git add feature/home/src/commonMain/kotlin/com/littlebridge/nudgey/feature/home/HomePlan.kt feature/home/src/commonTest/kotlin/com/littlebridge/nudgey/feature/home/HomePlanTest.kt feature/home/src/commonMain/kotlin/com/littlebridge/nudgey/feature/home/HomeScreen.kt app/src/main/kotlin/com/littlebridge/nudgey/NudgeyApp.kt
git commit -m "feat(home): drive the hero plan from the onboarding goal"
```

---

### Task 2: Weekly session stats and Home weekly header

**Files:**
- Modify: `core/domain/src/commonMain/kotlin/com/littlebridge/nudgey/core/domain/focus/FocusModels.kt`
- Create: `core/domain/src/commonTest/kotlin/com/littlebridge/nudgey/core/domain/focus/FocusStatsWeeklyTest.kt`
- Modify: `app/src/main/kotlin/com/littlebridge/nudgey/NudgeyApp.kt`
- Modify: `feature/home/src/commonMain/kotlin/com/littlebridge/nudgey/feature/home/HomeScreen.kt`
- Create: `app/src/androidTest/kotlin/com/littlebridge/nudgey/HomeWeeklyHeaderTest.kt`
- Modify: `core/localization/src/commonMain/composeResources/values/strings.xml`
- Modify: `core/localization/src/commonMain/composeResources/values-hi/strings.xml`
- Modify: `core/localization/src/commonMain/composeResources/values-es/strings.xml`

**Interfaces:**
- Produces: `FocusStats.sessionsThisWeek: Int`
- Produces: `FocusStatsCalculator.weekStart(epochDay: Long): Long`
- Produces: `WeeklySuccessHeader(greeting: String, sessionsThisWeek: Int, weeklyTarget: Int, ...)` in `HomeScreen.kt`.
- Consumes: `FocusStatsCalculator.calculate(...).sessionsThisWeek`.

- [ ] **Step 1: Write the failing week-boundary test**

```kotlin
package com.littlebridge.nudgey.core.domain.focus

import kotlin.test.Test
import kotlin.test.assertEquals

class FocusStatsWeeklyTest {

    @Test
    fun `monday starts the week`() {
        // 2026-12-05 is Saturday 20792; the week starts Monday 2026-11-30.
        assertEquals(20787, FocusStatsCalculator.weekStart(20792))
        // 2026-12-07 is Monday 20794.
        assertEquals(20794, FocusStatsCalculator.weekStart(20794))
    }

    @Test
    fun `sessions this week include today and exclude last week`() {
        val sessions = listOf(
            session(20786), // Sunday before the current Monday
            session(20794), // Monday
            session(20800), // Sunday
        )
        val stats = FocusStatsCalculator.calculate(sessions, todayEpochDay = 20800)
        assertEquals(2, stats.sessionsThisWeek)
        assertEquals(1, stats.sessionsToday)
    }

    private fun session(day: Long) = CompletedFocusSession(
        id = "s-$day",
        durationMillis = 15 * 60_000L,
        startedAtEpochMillis = 0,
        completedAtEpochMillis = 0,
        completedEpochDay = day,
    )
}
```

- [ ] **Step 2: Run it and watch it fail**

Run: `./gradlew :core:domain:testAndroidHostTest --tests "*FocusStatsWeeklyTest" --console=plain`
Expected: FAIL with "unresolved reference: weekStart" or `sessionsThisWeek`.

- [ ] **Step 3: Implement the weekly fields and helper**

In `FocusModels.kt`:
```kotlin
data class FocusStats(
    val sessionsToday: Int = 0,
    val minutesToday: Int = 0,
    val streakDays: Int = 0,
    val sessionsThisWeek: Int = 0,
)
```
Add to `FocusStatsCalculator`:
```kotlin
/** Monday-based epoch-day start of the week containing [epochDay]. */
fun weekStart(epochDay: Long): Long {
    val offset = ((epochDay + 3) % 7 + 7) % 7
    return epochDay - offset
}
```
In `calculate`, compute:
```kotlin
val weekStart = weekStart(todayEpochDay)
val sessionsThisWeek = sessions.count {
    it.completedEpochDay in weekStart..todayEpochDay
}
```
and include `sessionsThisWeek = sessionsThisWeek` in the returned `FocusStats`.

- [ ] **Step 4: Run the test and make it pass**

Run: `./gradlew :core:domain:testAndroidHostTest --tests "*FocusStatsWeeklyTest" --console=plain`
Expected: PASS, 2 tests.

- [ ] **Step 5: Replace the Home daily ring with a weekly strip**

In `HomeScreen.kt`:
- Add parameters:
```kotlin
sessionsThisWeek: Int = 0,
weeklyTarget: Int = 3,
```
- Replace `DailyGoalHeader` with `WeeklySuccessHeader` inside `HomeHeader`. Keep the large-font `Column` branch.
- Implement `WeeklySuccessHeader(greeting, sessionsThisWeek, weeklyTarget, modifier, showGreeting)` as a `Column`:
  - Optional greeting text at `titleMedium` bold.
  - A `Row` of `weeklyTarget` 10.dp pips; fill `index < sessionsThisWeek.coerceIn(0, target)` with `palette.accentInk`, otherwise `palette.glassBorderTop.copy(alpha = 0.45f)`. Mark each pip `clearAndSetSemantics {}` so TalkBack reads the text once, not each dot.
  - A `Text` tagged `home_week_progress`: `home_week_complete` when full, otherwise `home_week_progress` with `capped` and `target`; `accentInk` when complete, `textMid` otherwise.
  - Use `NudgeySpacing.XSmall`/`Small`; do not add a progress bar or a "behind" state.
- In the large-font branch, call `WeeklySuccessHeader(..., showGreeting = false)`.
- Delete `DailyGoalHeader` if it has no other call sites.
- In `NudgeyApp.kt`, pass:
```kotlin
sessionsThisWeek = focusStats.sessionsThisWeek,
weeklyTarget = 3,
```

- [ ] **Step 6: Add strings in all three locales**

`values/strings.xml`:
```xml
<string name="home_week_progress">%1$d of %2$d sessions</string>
<string name="home_week_complete">Week complete</string>
```
`values-hi/strings.xml`:
```xml
<string name="home_week_progress">%2$d में से %1$d सेशन</string>
<string name="home_week_complete">सप्ताह पूरा</string>
```
`values-es/strings.xml`:
```xml
<string name="home_week_progress">%1$d de %2$d sesiones</string>
<string name="home_week_complete">Semana completa</string>
```

- [ ] **Step 7: Add the Home header UI test**

```kotlin
package com.littlebridge.nudgey

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.littlebridge.nudgey.core.designsystem.theme.AppTheme
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import com.littlebridge.nudgey.core.domain.profile.OnboardingGoal
import com.littlebridge.nudgey.feature.home.HomeScreen
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test

class HomeWeeklyHeaderTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun weeklyStripShowsThreeSessionTarget() {
        composeRule.setContent {
            AppTheme(choice = ThemeChoice.FOREST) {
                HomeScreen(
                    dateLabel = "SATURDAY, DEC 5",
                    greeting = "Good morning",
                    sessionsThisWeek = 2,
                    weeklyTarget = 3,
                )
            }
        }
        composeRule.onNodeWithTag("home_week_progress").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("2 of 3 sessions").assertIsDisplayed()
    }

    @Test
    fun goalChangeUpdatesHeroAndStartMinutes() {
        var goal by mutableStateOf(OnboardingGoal.BUILD_HABIT)
        var startedMinutes: Int? = null
        composeRule.setContent {
            AppTheme(choice = ThemeChoice.FOREST) {
                HomeScreen(
                    dateLabel = "SATURDAY, DEC 5",
                    greeting = "Good morning",
                    onboardingGoal = goal,
                    onStartFocus = { startedMinutes = it },
                )
            }
        }
        composeRule.onNodeWithText("Take 15 minutes back.").assertIsDisplayed()
        composeRule.onNodeWithTag("home_start_focus").performClick()
        assertEquals(15, startedMinutes)

        composeRule.runOnIdle { goal = OnboardingGoal.REDUCE_SCROLLING }
        composeRule.onNodeWithText("Take 25 minutes back.").assertIsDisplayed()
        composeRule.onNodeWithTag("home_start_focus").performClick()
        assertEquals(25, startedMinutes)
    }
}
```
Adjust the test helper/theme import to the repository's existing Compose test pattern if `AppTheme` needs additional providers; copy the wrapper from `AccessibilityPreferencesTest.kt`.

- [ ] **Step 8: Run the host tests, compile, and the device test**

Run:
```bash
./gradlew :core:domain:testAndroidHostTest --tests "*FocusStatsWeeklyTest" :app:compileDebugKotlin --console=plain
ANDROID_SERIAL=192.168.1.30:5555 ./gradlew :app:connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=com.littlebridge.nudgey.HomeWeeklyHeaderTest --console=plain
```
Expected: host tests PASS; compile PASS; 1 connected test PASS on LM-F100.

- [ ] **Step 9: Commit**

```bash
git add core/domain/src/commonMain/kotlin/com/littlebridge/nudgey/core/domain/focus/FocusModels.kt core/domain/src/commonTest/kotlin/com/littlebridge/nudgey/core/domain/focus/FocusStatsWeeklyTest.kt feature/home/src/commonMain/kotlin/com/littlebridge/nudgey/feature/home/HomeScreen.kt app/src/main/kotlin/com/littlebridge/nudgey/NudgeyApp.kt app/src/androidTest/kotlin/com/littlebridge/nudgey/HomeWeeklyHeaderTest.kt core/localization/src/commonMain/composeResources/values/strings.xml core/localization/src/commonMain/composeResources/values-hi/strings.xml core/localization/src/commonMain/composeResources/values-es/strings.xml
git commit -m "feat(home): make three sessions per week the primary success frame"
```

---

### Task 3: Retire Today and remove dead Home code

**Files:**
- Modify: `core/navigation/src/commonMain/kotlin/com/littlebridge/nudgey/core/navigation/AppRoute.kt`
- Modify: `app/src/main/kotlin/com/littlebridge/nudgey/NudgeyApp.kt`
- Modify: `app/src/main/kotlin/com/littlebridge/nudgey/OnboardingPreferences.kt`
- Modify: `feature/home/src/commonMain/kotlin/com/littlebridge/nudgey/feature/home/HomeScreen.kt`
- Delete: `feature/home/src/commonMain/kotlin/com/littlebridge/nudgey/feature/home/TodayScreen.kt`
- Delete: `app/src/androidTest/kotlin/com/littlebridge/nudgey/TodayScreenFlowTest.kt`

**Interfaces:**
- Removes: `AppRoute.Today`, Today nav item, Today route, `todayAvailable`, `todayDismissedEpochDay`, `OnboardingPreferences.todayDismissedEpochDay`, `OnboardingPreferences.dismissToday`, `HomeCheckInCard`.
- Preserves: `OnboardingPreferences.goal`, `hasSeen`, `page`, `markSeen`, `setPage`.

- [ ] **Step 1: Prove the dead references**

Run:
```bash
grep -rn "AppRoute.Today\|TodayScreen\|dismissToday\|todayDismissed" app feature core --include='*.kt' | grep -v build/
```
Expected: the references listed in the Files block. Save the output in the task log.

- [ ] **Step 2: Remove the route and nav**

In `AppRoute.kt`, delete `data object Today`.
In `NudgeyApp.kt`:
- Remove `import com.littlebridge.nudgey.feature.home.TodayScreen`.
- Remove `todayDismissedEpochDay`, `todayAvailable`, and the Today nav item.
- Remove the `AppRoute.Today.route` allow-list branch and composable block.
- Remove the dismiss callback that calls `OnboardingPreferences.dismissToday` and `popUpTo(AppRoute.Today.route)`.
- Keep `onboardingGoal` and pass it to Home.
In `OnboardingPreferences.kt`, delete `KEY_TODAY_DISMISSED` and both Today methods.

- [ ] **Step 3: Delete dead files and the check-in card**

Delete `TodayScreen.kt` and `TodayScreenFlowTest.kt`.
In `HomeScreen.kt`, delete the entire `HomeCheckInCard` composable (starts at the `@Composable` before `private fun HomeCheckInCard`; ends before the next `@Composable`). Remove imports that become unused.

- [ ] **Step 4: Verify no references and compile**

Run:
```bash
grep -rn "AppRoute.Today\|TodayScreen\|dismissToday\|todayDismissed\|HomeCheckInCard" app feature core --include='*.kt' | grep -v build/ || true
./gradlew :app:compileDebugKotlin --console=plain
```
Expected: no grep matches; compile PASS.

- [ ] **Step 5: Run the affected host tests**

Run: `./gradlew :feature:home:testAndroidHostTest :app:testDebugUnitTest --console=plain`
Expected: PASS. If a navigation test asserts Today, update it to assert the current route set without Today.

- [ ] **Step 6: Commit**

```bash
git add -A
git commit -m "refactor(navigation): retire the flag-off Today destination"
```

---

### Task 4: Default daily goal of one

**Files:**
- Modify: `core/domain/src/commonMain/kotlin/com/littlebridge/nudgey/core/domain/focus/FocusModels.kt`
- Modify: `feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/ProgressModels.kt`
- Modify: tests that assert the old default.

**Interfaces:**
- `FocusPreferences.DEFAULT_DAILY_GOAL_SESSIONS = 1`.
- `GoalsData.dailyTarget` default 1.

- [ ] **Step 1: Write the failing default test**

Add to `core/domain/src/commonTest/.../FocusModelsTest.kt` or the existing defaults test:
```kotlin
@Test
fun `daily goal defaults to one session`() {
    assertEquals(1, FocusPreferences.DEFAULT_DAILY_GOAL_SESSIONS)
    assertEquals(1, FocusPreferences().dailyGoalSessions)
}
```

- [ ] **Step 2: Run it and watch it fail**

Run: `./gradlew :core:domain:testAndroidHostTest --tests "*FocusModelsTest" --console=plain`
Expected: FAIL, expected 1 but was 2.

- [ ] **Step 3: Change the defaults**

`FocusModels.kt`: `const val DEFAULT_DAILY_GOAL_SESSIONS = 1`.
`ProgressModels.kt`: `val dailyTarget: Int = 1`.

- [ ] **Step 4: Update tests that hard-code 2**

Run: `grep -rn "DEFAULT_DAILY_GOAL_SESSIONS\|dailyTarget = 2\|dailyGoalSessions = 2" core feature app --include='*.kt' | grep -v build/`
Update only tests that assert the default; keep explicit user values unchanged.

- [ ] **Step 5: Run the tests**

Run: `./gradlew :core:domain:testAndroidHostTest :feature:progress:testAndroidHostTest :feature:settings:testAndroidHostTest --console=plain`
Expected: PASS.

- [ ] **Step 6: Commit**

```bash
git add core/domain/src/commonMain/kotlin/com/littlebridge/nudgey/core/domain/focus/FocusModels.kt feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/ProgressModels.kt core/domain/src/commonTest feature/progress/src/commonTest feature/settings/src/commonTest
git commit -m "feat(goal): default the daily target to one session"
```

---

### Task 5: Mission policy — weekly 3, manual XP 0

**Files:**
- Modify: `feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionModels.kt`
- Modify: `feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionCenter.kt`
- Modify: `feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionsComponents.kt`
- Modify: `feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionDetailScreen.kt`
- Create: `feature/missions/src/commonTest/kotlin/com/littlebridge/nudgey/feature/missions/MissionPolicyTest.kt`
- Modify: `core/localization/src/commonMain/composeResources/values/strings.xml`
- Modify: `core/localization/src/commonMain/composeResources/values-hi/strings.xml`
- Modify: `core/localization/src/commonMain/composeResources/values-es/strings.xml`

**Interfaces:**
- Produces: `internal fun effectiveMissionTarget(rule: MissionId?, remoteTarget: Int): Int`
- Produces: `internal fun effectiveMissionRewardXp(manual: Boolean, remoteRewardXp: Int): Int`
- Produces: `MissionCatalog.WEEKLY_SESSION_TARGET = 3`
- `MissionId.SHORT_BREAK.rewardXp = 0`, `MissionId.SOCIAL_FREE.rewardXp = 0`, `MissionId.WEEKLY_SESSIONS.target = 3`.

- [ ] **Step 1: Write the failing policy test**

```kotlin
package com.littlebridge.nudgey.feature.missions

import kotlin.test.Test
import kotlin.test.assertEquals

class MissionPolicyTest {

    @Test
    fun `weekly sessions are capped at three`() {
        assertEquals(3, effectiveMissionTarget(MissionId.WEEKLY_SESSIONS, 5))
        assertEquals(3, effectiveMissionTarget(MissionId.WEEKLY_SESSIONS, 2))
        assertEquals(3, MissionCatalog.WEEKLY_SESSION_TARGET)
    }

    @Test
    fun `manual missions have no xp`() {
        assertEquals(0, effectiveMissionRewardXp(manual = true, remoteRewardXp = 30))
        assertEquals(50, effectiveMissionRewardXp(manual = false, remoteRewardXp = 50))
        assertEquals(0, MissionCatalog.bundled.first { it.id == "SOCIAL_FREE" }.rewardXp)
        assertEquals(0, MissionCatalog.bundled.first { it.id == "SHORT_BREAK" }.rewardXp)
    }
}
```

- [ ] **Step 2: Run it and watch it fail**

Run: `./gradlew :feature:missions:testAndroidHostTest --tests "*MissionPolicyTest" --console=plain`
Expected: FAIL with unresolved references.

- [ ] **Step 3: Implement the policy**

In `MissionModels.kt`:
```kotlin
enum class MissionId(...) {
    FOCUS_25(MissionPeriod.DAILY, target = 1, rewardXp = 50),
    SHORT_BREAK(MissionPeriod.DAILY, target = 1, rewardXp = 0, manual = true),
    SOCIAL_FREE(MissionPeriod.DAILY, target = 1, rewardXp = 0, manual = true),
    WEEKLY_SESSIONS(MissionPeriod.WEEKLY, target = 3, rewardXp = 150),
    ...
}

object MissionCatalog {
    const val WEEKLY_SESSION_TARGET = 3
    ...
}

internal fun effectiveMissionTarget(rule: MissionId?, remoteTarget: Int): Int =
    if (rule == MissionId.WEEKLY_SESSIONS) {
        MissionCatalog.WEEKLY_SESSION_TARGET
    } else {
        remoteTarget.coerceAtLeast(1)
    }

internal fun effectiveMissionRewardXp(manual: Boolean, remoteRewardXp: Int): Int =
    if (manual) 0 else remoteRewardXp.coerceAtLeast(0)
```

In `MissionCenter.definitions()`:
```kotlin
val manual = remote.manual || rule == null
MissionDefinition(
    ...
    target = effectiveMissionTarget(rule, remote.target),
    rewardXp = effectiveMissionRewardXp(manual, remote.rewardXp),
    manual = manual,
    ...
)
```
Note: compute `manual` before the `MissionDefinition` constructor so the same value is used.

- [ ] **Step 4: Run the policy test and make it pass**

Run: `./gradlew :feature:missions:testAndroidHostTest --tests "*MissionPolicyTest" --console=plain`
Expected: PASS, 2 tests.

- [ ] **Step 5: Hide zero-XP rewards**

In `MissionsComponents.kt`, at the start of `MissionXpPill`:
```kotlin
if (xp <= 0) return
```
In `MissionDetailScreen.kt`, in `MissionCompletedCard`, when `rewardXp <= 0` use the new string `missions_detail_completed_no_xp`; otherwise keep the current XP text.
Add the string:
- en: `<string name="missions_detail_completed_no_xp">Completed</string>`
- hi: `<string name="missions_detail_completed_no_xp">पूरा हुआ</string>`
- es: `<string name="missions_detail_completed_no_xp">Completada</string>`

- [ ] **Step 6: Update the weekly mission copy**

Change in all three locales:
- `mission_weekly_sessions_title` → 3 (en: "Complete 3 focus sessions"; hi: "3 फ़ोकस सेशन पूरे करें"; es: "Completa 3 sesiones de enfoque").
- Keep the description/why generic.

- [ ] **Step 7: Run module tests and compile**

Run: `./gradlew :feature:missions:testAndroidHostTest :app:compileDebugKotlin --console=plain`
Expected: PASS.

- [ ] **Step 8: Commit**

```bash
git add feature/missions core/localization/src/commonMain/composeResources
git commit -m "feat(missions): cap the weekly target at three and remove manual xp"
```

---

### Task 6: Plan-aware daily focus mission

**Files:**
- Create: `core/domain/src/commonMain/kotlin/com/littlebridge/nudgey/core/domain/focus/FocusPlanProvider.kt`
- Create: `feature/missions/src/commonTest/kotlin/com/littlebridge/nudgey/feature/missions/MissionPlanPolicyTest.kt`
- Modify: `feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionCenter.kt`
- Modify: `feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/di/MissionsModule.kt`
- Modify: `app/src/main/kotlin/com/littlebridge/nudgey/di/AppModules.kt`
- Modify: `core/localization/src/commonMain/composeResources/values/strings.xml`
- Modify: `core/localization/src/commonMain/composeResources/values-hi/strings.xml`
- Modify: `core/localization/src/commonMain/composeResources/values-es/strings.xml`

**Interfaces:**
- Produces: `fun interface FocusPlanProvider { fun plannedMinutes(): Int }`
- Produces: `internal fun qualifiesForDailyPlan(sessionMinutes: Int, planMinutes: Int): Boolean`
- `MissionCenter` constructor gains `planProvider: FocusPlanProvider = FocusPlanProvider { 25 }`.
- DI binds `FocusPlanProvider` from `OnboardingPreferences.goal(...)` and `firstSessionMinutes(...)`.

- [ ] **Step 1: Write the failing plan test**

```kotlin
package com.littlebridge.nudgey.feature.missions

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MissionPlanPolicyTest {

    @Test
    fun `daily plan requires the planned minutes`() {
        assertTrue(qualifiesForDailyPlan(sessionMinutes = 10, planMinutes = 10))
        assertTrue(qualifiesForDailyPlan(sessionMinutes = 25, planMinutes = 15))
        assertFalse(qualifiesForDailyPlan(sessionMinutes = 10, planMinutes = 25))
    }

    @Test
    fun `zero plan falls back to one minute`() {
        assertTrue(qualifiesForDailyPlan(sessionMinutes = 1, planMinutes = 0))
    }
}
```

- [ ] **Step 2: Run it and watch it fail**

Run: `./gradlew :feature:missions:testAndroidHostTest --tests "*MissionPlanPolicyTest" --console=plain`
Expected: FAIL with unresolved reference `qualifiesForDailyPlan`.

- [ ] **Step 3: Implement the provider and rule**

`FocusPlanProvider.kt`:
```kotlin
package com.littlebridge.nudgey.core.domain.focus

/** Supplies the user's current planned focus length in minutes. */
fun interface FocusPlanProvider {
    fun plannedMinutes(): Int
}
```

`MissionCenter.kt`:
```kotlin
class MissionCenter(
    ...
    private val featureFlags: FeatureFlags? = null,
    private val planProvider: FocusPlanProvider = FocusPlanProvider { 25 },
) { ... }
```
Replace `DailyMetrics.has25MinuteSession` with `hasPlanSession`.
Add the pure helper:
```kotlin
internal fun qualifiesForDailyPlan(sessionMinutes: Int, planMinutes: Int): Boolean =
    sessionMinutes >= planMinutes.coerceAtLeast(1)
```
In `dailyMetrics`:
```kotlin
val planMinutes = planProvider.plannedMinutes().coerceAtLeast(1)
hasPlanSession = todaySessions.any {
    qualifiesForDailyPlan(
        sessionMinutes = (it.durationMillis / 60_000L).toInt(),
        planMinutes = planMinutes,
    )
}
```
In `currentProgress`, `MissionId.FOCUS_25 -> if (daily.hasPlanSession) 1 else 0`.

`MissionsModule.kt`: add `planProvider = get()`.

`AppModules.kt`: add the binding:
```kotlin
single<FocusPlanProvider> {
    val context = androidContext()
    FocusPlanProvider {
        OnboardingPreferences.goal(context)
            ?.let(::firstSessionMinutes)
            ?: FocusPreferences.DEFAULT_DURATION_MINUTES
    }
}
```
Import `FocusPlanProvider`, `FocusPreferences`, `OnboardingPreferences`, `firstSessionMinutes`.

- [ ] **Step 4: Run the plan test and make it pass**

Run: `./gradlew :feature:missions:testAndroidHostTest --tests "*MissionPlanPolicyTest" --console=plain`
Expected: PASS, 2 tests.

- [ ] **Step 5: Make the daily-mission copy plan-neutral**

Change in all three locales:
- en: `mission_focus_title` "Complete today's focus"; `mission_focus_desc` "Finish one focus session at your planned length."; step 1 "Start today's focus session"; step 3 "Finish your planned session".
- hi: "आज का फ़ोकस पूरा करें"; "अपनी योजना की अवधि का एक फ़ोकस सेशन पूरा करें।"; step 1 "आज का फ़ोकस सेशन शुरू करें"; step 3 "अपना योजित सेशन पूरा करें".
- es: "Completa el enfoque de hoy"; "Completa una sesión de enfoque con la duración de tu plan."; step 1 "Inicia el enfoque de hoy"; step 3 "Termina tu sesión planificada".
Remove the 25-minute claim from the why copy; use a general sentence about one planned session.

- [ ] **Step 6: Run the module tests and compile**

Run: `./gradlew :feature:missions:testAndroidHostTest :app:compileDebugKotlin --console=plain`
Expected: PASS.

- [ ] **Step 7: Commit**

```bash
git add core/domain/src/commonMain/kotlin/com/littlebridge/nudgey/core/domain/focus/FocusPlanProvider.kt feature/missions app/src/main/kotlin/com/littlebridge/nudgey/di/AppModules.kt core/localization/src/commonMain/composeResources
git commit -m "feat(missions): derive the daily focus mission from the goal plan"
```

---

### Task 7: Progress weekly-first strip

**Files:**
- Modify: `feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/ProgressCanopy.kt`
- Modify: `feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/ProgressScreen.kt`
- Modify: `feature/progress/src/commonTest` tests that reference `TodayQuestStrip`.

**Interfaces:**
- Renames `TodayQuestStrip(streakDays, dailyCurrent, dailyTarget, ...)` to `WeeklyQuestStrip(streakDays, weeklyCurrent, weeklyTarget, ...)`.
- `ProgressScreen` passes `state.goals.weeklyCurrent` and `state.goals.weeklyTarget`.

- [ ] **Step 1: Write the failing progress test**

Find the existing Progress host test that asserts the daily strip; add:
```kotlin
@Test
fun `progress strip uses the weekly three-session target`() {
    val goals = GoalsData(weeklyCurrent = 2, weeklyTarget = 3)
    assertEquals(2, goals.weeklyCurrent)
    assertEquals(3, goals.weeklyTarget)
}
```
If the existing test is a UI test, assert the `progress_metric_weekly_goals` string is present on first paint.

- [ ] **Step 2: Run it and watch it fail**

Run: `./gradlew :feature:progress:testAndroidHostTest --console=plain`
Expected: FAIL if the helper/field is missing; if it passes because `GoalsData` already has weekly fields, move the assertion to the UI test so it fails on the old daily label.

- [ ] **Step 3: Change the strip**

In `ProgressCanopy.kt`:
- Rename `TodayQuestStrip` to `WeeklyQuestStrip`.
- Replace `dailyCurrent`/`dailyTarget` with `weeklyCurrent`/`weeklyTarget`.
- Use `Res.string.progress_metric_weekly_goals` for the label.
- Keep the streak on the left; use `progress_tree_sessions` for the right value.
- `segments = weeklyTarget.coerceIn(1, 3)`.

In `ProgressScreen.kt`, pass `state.goals.weeklyCurrent` / `state.goals.weeklyTarget`.
Keep the daily goal only in `ProgressGoalsTab`.

- [ ] **Step 4: Run progress tests and compile**

Run: `./gradlew :feature:progress:testAndroidHostTest :app:compileDebugKotlin --console=plain`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add feature/progress
git commit -m "feat(progress): lead with the weekly three-session frame"
```

---

### Task 8: Localization, full verification, and independent review

**Files:** all changed files.

- [ ] **Step 1: Verify locale parity**

Run:
```bash
grep -c "home_week_progress\|home_week_complete" core/localization/src/commonMain/composeResources/values*/strings.xml
```
Expected: each locale contains both keys.

- [ ] **Step 2: Run the full native gate**

```bash
./gradlew :app:testDebugUnitTest testAndroidHostTest :app:lintDebug :app:assembleDebug --console=plain
python3 scripts/check_ui_colors.py
git diff --check
```
Expected: build successful; color lint clean; no whitespace errors.

- [ ] **Step 3: Run the connected regression set on LM-F100**

```bash
ANDROID_SERIAL=192.168.1.30:5555 ./gradlew :app:connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=com.littlebridge.nudgey.HomeWeeklyHeaderTest,com.littlebridge.nudgey.ThemeAndIconPreferenceTest,com.littlebridge.nudgey.FireIdentityTest,com.littlebridge.nudgey.FocusCompletionTest,com.littlebridge.nudgey.ActivityLandingTest,com.littlebridge.nudgey.SettingsWorkshopTest,com.littlebridge.nudgey.AccessibilityPreferencesTest --console=plain
```
Expected: all tests PASS. Record the XML result count.

- [ ] **Step 4: Capture the real screens**

Install the debug build, select Forest and Fire, and capture:
- Home at 0/3, 2/3, and 3/3.
- Progress first paint.
- Missions daily/weekly.
Store under `build/ui-verification/home-weekly/<run-id>/`.

- [ ] **Step 5: Independent review**

Dispatch `pr-reviewer` on the changed files with the acceptance criteria. Do not let the implementer approve their own work. Fix verified findings, then re-run the affected gates.

- [ ] **Step 6: Update docs**

Update `docs/STATUS.md` and the Home/Progress sections of `docs/Nudgey_Documentation_Pack/02_DESIGN/UX_UI_SPEC.md` to describe:
- goal-derived Home minutes;
- weekly 3-session frame;
- retired Today route;
- plan-derived daily mission;
- manual missions with no XP.

- [ ] **Step 7: Commit**

```bash
git add -A
git commit -m "docs: record the goal-driven home and weekly success model"
```

---

## Follow-on plans

Items 4–7 of the approved review are separate subsystems and will be planned after this one lands green:

- **Plan 2 — Completion and return:** pinned Continue, optional reflection, offline banner suppression, post-first-session reminder with time chips, notification permission in context.
- **Plan 3 — Accessibility finishability:** 200% font, Fire contrast, modal semantics, 48 dp controls, focus rings, TalkBack order.
- **Plan 4 — App Limits containment:** zero-rule hiding, global off, permission sequencing, truthful degraded mode, local error copy, polling reduction.
- **Plan 5 — Performance guardrails:** scene outside live glass layers, cached paths/brushes, one ambient clock, 1 Hz Focus ticker, notification update cadence, Baseline Profile module.

Each plan must preserve the focus engine and the existing themes, and each ends with the full native gate plus a device capture.
