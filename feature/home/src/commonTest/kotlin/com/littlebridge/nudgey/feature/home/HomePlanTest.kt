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
    fun `planned minutes use the goal or configured fallback`() {
        assertEquals(15, plannedFocusMinutes(OnboardingGoal.BUILD_HABIT, 25))
        assertEquals(10, plannedFocusMinutes(null, 10))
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
