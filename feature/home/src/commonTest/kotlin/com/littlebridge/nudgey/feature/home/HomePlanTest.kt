package com.littlebridge.nudgey.feature.home

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.ui.graphics.Color
import com.littlebridge.nudgey.core.designsystem.theme.SharedForestArt
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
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
    fun `planned minutes use the goal or configured fallback`() {
        assertEquals(15, plannedFocusMinutes(OnboardingGoal.BUILD_HABIT, 25))
        assertEquals(10, plannedFocusMinutes(null, 10))
    }

    @Test
    fun `goal prefers its recommended activity first`() {
        val activities = listOf(
            activity("go-for-a-walk"),
            activity("read-a-book"),
            activity("listen-to-music"),
            activity("stretch"),
        )
        val result = homePlan(
            goal = OnboardingGoal.BUILD_HABIT,
            fallbackMinutes = 25,
            sessionsToday = 0,
            dailyGoalSessions = 1,
            activities = activities,
        )
        assertEquals(
            listOf("go-for-a-walk", "read-a-book", "listen-to-music", "stretch"),
            result.orderedActivities.map { it.id },
        )
    }

    @Test
    fun `missing goal keeps configured duration and activity order`() {
        val result = homePlan(
            goal = null,
            fallbackMinutes = 25,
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
        image = SharedForestArt.walkCard,
        artSlot = ThemeAssetSlot.HOME_CARD,
    )
}
