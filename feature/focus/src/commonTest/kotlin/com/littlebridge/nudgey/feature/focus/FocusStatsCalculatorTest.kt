package com.littlebridge.nudgey.feature.focus

import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusStatsCalculator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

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

    @Test
    fun longestStreakFindsTheBestConsecutiveRun() {
        val sessions = listOf(
            session("a", 25, day = 100),
            session("b", 25, day = 99),
            session("c", 25, day = 98),
            session("d", 25, day = 95),
            session("e", 25, day = 90),
            session("f", 25, day = 91),
        )

        assertEquals(3, FocusStatsCalculator.longestStreak(sessions))
        assertEquals(1, FocusStatsCalculator.longestStreak(listOf(session("g", 25, day = 50))))
        assertEquals(0, FocusStatsCalculator.longestStreak(emptyList()))
    }

    @Test
    fun tideResetOnlyAfterARealStreakIsLost() {
        assertFalse(FocusStatsCalculator.shouldOfferTideReset(currentStreak = 0, longestStreak = 0))
        assertFalse(FocusStatsCalculator.shouldOfferTideReset(currentStreak = 0, longestStreak = 1))
        assertTrue(FocusStatsCalculator.shouldOfferTideReset(currentStreak = 0, longestStreak = 2))
        assertFalse(FocusStatsCalculator.shouldOfferTideReset(currentStreak = 3, longestStreak = 5))
    }

    private fun session(id: String, minutes: Int, day: Long) = CompletedFocusSession(
        id = id,
        durationMillis = minutes * 60_000L,
        startedAtEpochMillis = 0L,
        completedAtEpochMillis = 0L,
        completedEpochDay = day,
    )
}
