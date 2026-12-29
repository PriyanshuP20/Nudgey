package com.littlebridge.nudgey.feature.home

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.ui.graphics.Color
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.domain.profile.DailyMood
import com.littlebridge.nudgey.core.domain.profile.OnboardingGoal
import com.littlebridge.nudgey.feature.home.resources.Res as HomeRes
import com.littlebridge.nudgey.feature.home.resources.nudgey_home_card_bg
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
    fun `planned minutes use the goal or configured fallback`() {
        assertEquals(15, plannedFocusMinutes(OnboardingGoal.BUILD_HABIT, 25))
        assertEquals(10, plannedFocusMinutes(null, 10))
    }

    @Test
    fun `daily mood tunes the goal plan length within gentle bounds`() {
        assertEquals(15, goalPlanFocusMinutes(OnboardingGoal.BUILD_HABIT, null))
        assertEquals(10, goalPlanFocusMinutes(OnboardingGoal.BUILD_HABIT, DailyMood.LOW))
        assertEquals(20, goalPlanFocusMinutes(OnboardingGoal.BUILD_HABIT, DailyMood.HIGH))
        assertEquals(10, goalPlanFocusMinutes(OnboardingGoal.LESS_FOCUS, DailyMood.LOW))
        assertEquals(15, goalPlanFocusMinutes(OnboardingGoal.LESS_FOCUS, DailyMood.HIGH))
        assertEquals(null, goalPlanFocusMinutes(null, DailyMood.LOW))
    }

    @Test
    fun `no-goal home plan keeps configured focus length regardless of mood`() {
        val result = homePlan(
            goal = null,
            fallbackMinutes = 25,
            mood = DailyMood.LOW,
            sessionsToday = 0,
            dailyGoalSessions = 1,
            activities = emptyList(),
        )
        assertEquals(25, result.focusMinutes)
    }

    @Test
    fun `goal keeps mood ordering for the rest of the activity rail`() {
        val activities = listOf(
            activity("go-for-a-walk"),
            activity("read-a-book"),
            activity("listen-to-music"),
            activity("stretch"),
        )
        val result = homePlan(
            goal = OnboardingGoal.BUILD_HABIT,
            fallbackMinutes = 25,
            mood = DailyMood.LOW,
            sessionsToday = 0,
            dailyGoalSessions = 1,
            activities = activities,
        )
        assertEquals(
            listOf("go-for-a-walk", "listen-to-music", "read-a-book", "stretch"),
            result.orderedActivities.map { it.id },
        )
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

    private fun activity(id: String) = FeaturedActivity(
        id = id,
        title = id,
        duration = "10 min",
        icon = Icons.Outlined.Home,
        tint = Color.Red,
        image = HomeRes.drawable.nudgey_home_card_bg,
        artSlot = ThemeAssetSlot.HOME_CARD,
    )
}
