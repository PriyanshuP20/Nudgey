package com.littlebridge.nudgey.core.domain.focus

import kotlin.test.Test
import kotlin.test.assertEquals

class FocusPreferencesDefaultTest {

    @Test
    fun `daily goal defaults to one session`() {
        assertEquals(1, FocusPreferences.DEFAULT_DAILY_GOAL_SESSIONS)
        assertEquals(1, FocusPreferences().dailyGoalSessions)
    }
}
