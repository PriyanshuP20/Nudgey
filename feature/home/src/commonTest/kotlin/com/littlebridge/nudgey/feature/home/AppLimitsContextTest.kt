package com.littlebridge.nudgey.feature.home

import com.littlebridge.nudgey.core.domain.profile.DailyMood
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AppLimitsContextTest {

    @Test
    fun `low mood surfaces the outcome framed card`() {
        assertTrue(
            shouldSurfaceAppLimitsOutcome(
                checkInMood = DailyMood.LOW,
                sessionsToday = 0,
                dailyGoalSessions = 4,
            ),
        )
    }

    @Test
    fun `met daily goal surfaces the outcome framed card`() {
        assertTrue(
            shouldSurfaceAppLimitsOutcome(
                checkInMood = DailyMood.HIGH,
                sessionsToday = 4,
                dailyGoalSessions = 4,
            ),
        )
        assertTrue(
            shouldSurfaceAppLimitsOutcome(
                checkInMood = null,
                sessionsToday = 5,
                dailyGoalSessions = 4,
            ),
        )
    }

    @Test
    fun `ordinary context keeps the card quiet`() {
        assertFalse(
            shouldSurfaceAppLimitsOutcome(
                checkInMood = DailyMood.STEADY,
                sessionsToday = 2,
                dailyGoalSessions = 4,
            ),
        )
        assertFalse(
            shouldSurfaceAppLimitsOutcome(
                checkInMood = null,
                sessionsToday = 0,
                dailyGoalSessions = 4,
            ),
        )
        // A disabled goal must not make an empty day look like a win.
        assertFalse(
            shouldSurfaceAppLimitsOutcome(
                checkInMood = DailyMood.HIGH,
                sessionsToday = 0,
                dailyGoalSessions = 0,
            ),
        )
    }
}
