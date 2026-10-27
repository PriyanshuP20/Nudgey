package com.littlebridge.nudgey.feature.focus

import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusStatsCalculator
import kotlin.test.Test
import kotlin.test.assertEquals

class FocusStatsCalculatorTest {

    @Test
    fun countsTodayAndConsecutiveStreak() {
        val sessions = listOf(
            session("a", 25, day = 100),
            session("b", 25, day = 99),
            session("c", 10, day = 98),
            session("d", 25, day = 95),
        )

        val stats = FocusStatsCalculator.calculate(sessions, todayEpochDay = 100)

        assertEquals(1, stats.sessionsToday)
        assertEquals(25, stats.minutesToday)
        assertEquals(3, stats.streakDays)
    }

    @Test
    fun streakAllowsTodayToBeEmptyButCountsBackFromYesterday() {
        val sessions = listOf(
            session("a", 25, day = 99),
            session("b", 25, day = 98),
        )

        val stats = FocusStatsCalculator.calculate(sessions, todayEpochDay = 100)

        assertEquals(0, stats.sessionsToday)
        assertEquals(0, stats.minutesToday)
        assertEquals(2, stats.streakDays)
    }

    @Test
    fun missingYesterdayBreaksStreak() {
        val sessions = listOf(
            session("a", 25, day = 100),
            session("b", 25, day = 98),
        )

        val stats = FocusStatsCalculator.calculate(sessions, todayEpochDay = 100)

        assertEquals(1, stats.streakDays)
    }

    private fun session(id: String, minutes: Int, day: Long) = CompletedFocusSession(
        id = id,
        durationMillis = minutes * 60_000L,
        startedAtEpochMillis = 0L,
        completedAtEpochMillis = 0L,
        completedEpochDay = day,
    )
}
