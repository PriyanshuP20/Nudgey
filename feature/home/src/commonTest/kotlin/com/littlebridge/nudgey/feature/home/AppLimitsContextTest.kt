package com.littlebridge.nudgey.feature.home

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AppLimitsContextTest {

    @Test
    fun `met daily goal surfaces the outcome framed card`() {
        assertTrue(
            shouldSurfaceAppLimitsOutcome(
                sessionsToday = 4,
                dailyGoalSessions = 4,
            ),
        )
        assertTrue(
            shouldSurfaceAppLimitsOutcome(
                sessionsToday = 5,
                dailyGoalSessions = 4,
            ),
        )
    }

    @Test
    fun `ordinary context keeps the card quiet`() {
        assertFalse(
            shouldSurfaceAppLimitsOutcome(
                sessionsToday = 2,
                dailyGoalSessions = 4,
            ),
        )
        assertFalse(
            shouldSurfaceAppLimitsOutcome(
                sessionsToday = 0,
                dailyGoalSessions = 4,
            ),
        )
        // A disabled goal must not make an empty day look like a win.
        assertFalse(
            shouldSurfaceAppLimitsOutcome(
                sessionsToday = 0,
                dailyGoalSessions = 0,
            ),
        )
    }
}
