package com.littlebridge.nudgey.feature.home

import com.littlebridge.nudgey.core.domain.profile.DailyMood
import com.littlebridge.nudgey.core.domain.profile.OnboardingGoal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TodayPlanTest {

    @Test
    fun `goal and mood shape the recommended focus length`() {
        assertEquals(15, plan(OnboardingGoal.BUILD_HABIT, null).focusMinutes)
        assertEquals(10, plan(OnboardingGoal.BUILD_HABIT, DailyMood.LOW).focusMinutes)
        assertEquals(20, plan(OnboardingGoal.BUILD_HABIT, DailyMood.HIGH).focusMinutes)
        assertEquals(25, plan(OnboardingGoal.LESS_FOCUS, null).focusMinutes)
        assertEquals(20, plan(OnboardingGoal.SLEEP_BETTER, null).focusMinutes)
    }

    @Test
    fun `met daily goal keeps the suggested session short`() {
        val result = recommendToday(
            goal = OnboardingGoal.LESS_FOCUS,
            mood = DailyMood.HIGH,
            sessionsToday = 4,
            dailyGoalSessions = 4,
            activities = emptyList(),
        )
        assertEquals(15, result.focusMinutes)
        assertEquals(TodayReason.GOAL_MET, result.reason)
        assertNull(result.activity)
    }

    @Test
    fun `first session length follows the chosen intention`() {
        assertEquals(10, firstSessionMinutes(OnboardingGoal.LESS_FOCUS))
        assertEquals(15, firstSessionMinutes(OnboardingGoal.BUILD_HABIT))
        assertEquals(15, firstSessionMinutes(OnboardingGoal.SLEEP_BETTER))
        assertEquals(25, firstSessionMinutes(OnboardingGoal.REDUCE_SCROLLING))
    }

    private fun plan(goal: OnboardingGoal, mood: DailyMood?) = recommendToday(
        goal = goal,
        mood = mood,
        sessionsToday = 0,
        dailyGoalSessions = 4,
        activities = emptyList(),
    )
}
