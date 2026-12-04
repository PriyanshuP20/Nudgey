# Home App Limits Discovery Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Show the App Limits discovery card on Home when the feature flag is on, hide the check-in card, and place the card below Focus and the two stat cards.

**Architecture:** `NudgeyApp` already computes `appGateEnabled`; pass it explicitly into `HomeScreen` so visibility is independent of rule count. `HomeScreen` keeps the same card component and click callback, changing only visibility, presence of the check-in card, and ordering.

**Tech Stack:** Kotlin Multiplatform, Compose Multiplatform, Android instrumented Compose tests (`createComposeRule`), Firebase/theme test harness already in `app/src/androidTest`.

**Spec:** `docs/superpowers/specs/2026-11-28-home-app-limits-discovery-design.md`

## Global Constraints

- `commonMain` Compose only; no Android-only APIs in production code.
- Reuse existing `ThemeAssetSlot`/backdrop and `nudgeyTheme()` tokens; no new colors.
- No new localization strings; the card already has copy.
- Preserve existing test tags: `home_scroll`, `home_app_limits`, `home_start_focus`, `home_focus_time_value`.
- Feature flag stays `Feature.APP_GATE`; off means no card.

## Review Focus

- Flag on + zero rules + no permissions → discovery card must still be visible.
- Flag off → card must be absent even if a stale `appLimitsCount` is passed.
- Check-in card tag `home_check_in` must be absent from Home.
- Card bounds must be below `home_focus_time_value` on phone.
- Wide layout must keep two columns and show the card after Focus in the left column.

---

### Task 1: Instrumented regression tests (RED)

**Files:**
- Create: `app/src/androidTest/kotlin/com/littlebridge/nudgey/HomeAppLimitsDiscoveryTest.kt`

**Interfaces:**
- Consumes: `HomeScreen(dateLabel: String, greeting: String, appLimitsEnabled: Boolean, appLimitsCount: Int, ...)`, `AppTheme(ThemeChoice.FOREST)`, tags `home_app_limits`, `home_check_in`, `home_focus_time_value`.
- Produces: three failing tests that pin visibility, ordering, and flag-off behaviour.

- [ ] **Step 1: Write the failing tests**

```kotlin
@Test fun app_limits_card_is_visible_with_zero_rules_when_enabled() {
    composeRule.setContent {
        AppTheme(ThemeChoice.FOREST) {
            HomeScreen(
                dateLabel = "SATURDAY, 28 NOV",
                greeting = "Good afternoon",
                appLimitsEnabled = true,
                appLimitsCount = 0,
            )
        }
    }
    composeRule.onNodeWithTag("home_app_limits").assertExists()
    composeRule.onNodeWithTag("home_check_in").assertDoesNotExist()
}

@Test fun app_limits_card_is_below_focus_and_stats() {
    // same setup, then compare bounds
    val card = composeRule.onNodeWithTag("home_app_limits").fetchSemanticsNode().boundsInRoot
    val stat = composeRule.onNodeWithTag("home_focus_time_value").fetchSemanticsNode().boundsInRoot
    assertTrue(card.top >= stat.bottom)
}

@Test fun app_limits_card_is_hidden_when_flag_is_off() {
    // appLimitsEnabled = false, appLimitsCount = 3
    composeRule.onNodeWithTag("home_app_limits").assertDoesNotExist()
}
```

- [ ] **Step 2: Run to verify RED**

Run: `ANDROID_SERIAL=192.168.1.18:5555 ./gradlew :app:connectedDebugAndroidTest --console=plain`
Expected: compile failure because `appLimitsEnabled` is not yet a `HomeScreen` parameter.

- [ ] **Step 3: Commit the failing tests**

```bash
git add app/src/androidTest/kotlin/com/littlebridge/nudgey/HomeAppLimitsDiscoveryTest.kt
git commit -m "test(home): pin app limits discovery card visibility and order"
```

### Task 2: HomeScreen and NudgeyApp implementation (GREEN)

**Files:**
- Modify: `feature/home/src/commonMain/kotlin/com/littlebridge/nudgey/feature/home/HomeScreen.kt:147-355`
- Modify: `app/src/main/kotlin/com/littlebridge/nudgey/NudgeyApp.kt:896-905` (HomeScreen call site)

**Interfaces:**
- Consumes: `appGateEnabled: Boolean` from `NudgeyApp`; existing `appLimitsCount/Remaining/Total/Apps`, `onAppLimitsClick`, `homeBackdrop`.
- Produces: `HomeScreen(..., appLimitsEnabled: Boolean = false, ...)`; card visible when `appLimitsEnabled`, regardless of count; check-in card removed from both layouts.

- [ ] **Step 1: Add the parameter**

Add `appLimitsEnabled: Boolean = false` to `HomeScreen` next to `appLimitsCount`.

- [ ] **Step 2: Remove the check-in card**

Delete both `HomeCheckInCard(...)` call sites (wide and narrow). Keep the private composable definition for future restoration.

- [ ] **Step 3: Replace visibility condition**

Change both `if (appLimitsCount > 0)` guards around `HomeAppLimitsCard` to `if (appLimitsEnabled)`.

- [ ] **Step 4: Reorder the narrow layout**

Move the `HomeAppLimitsCard` block to immediately after `HomeStats` and before `showTideReset`. Final order: Header → Intro → FocusCard → HomeStats → HomeAppLimitsCard → TideReset → HomeActivities.

- [ ] **Step 5: Adjust the wide layout**

Keep the two columns. In the left column place `HomeAppLimitsCard` immediately after `FocusCard`; remove the old block that followed the check-in card. The right column stays `HomeStats` → TideReset → HomeActivities.

- [ ] **Step 6: Wire the flag**

At the `HomeScreen(...)` call in `NudgeyApp`, pass `appLimitsEnabled = appGateEnabled`.

- [ ] **Step 7: Run verification**

Run: `ANDROID_SERIAL=192.168.1.18:5555 ./gradlew :app:connectedDebugAndroidTest --console=plain`
Expected: BUILD SUCCESSFUL, the three new tests pass.

Run: `./gradlew :app:compileDebugKotlin :app:testDebugUnitTest :app:lintDebug --console=plain`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 8: Commit**

```bash
git add feature/home/src/commonMain/kotlin/com/littlebridge/nudgey/feature/home/HomeScreen.kt \
        app/src/main/kotlin/com/littlebridge/nudgey/NudgeyApp.kt
git commit -m "feat(home): show app limits discovery card upfront"
```
