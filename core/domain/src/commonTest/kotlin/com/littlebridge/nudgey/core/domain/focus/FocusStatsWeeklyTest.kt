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
            session(20786), // Two weeks before the current Monday
            session(20793), // Sunday immediately before the current Monday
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
