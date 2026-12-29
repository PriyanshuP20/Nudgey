package com.littlebridge.nudgey.feature.progress

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CalmWeeklySummaryTest {

    @Test
    fun `spoken counts use real weekly counts not capped segments`() {
        assertEquals(4 to 5, calmWeeklySpokenCounts(weeklyCurrent = 4, weeklyTarget = 5))
        assertEquals(2 to 3, calmWeeklySpokenCounts(weeklyCurrent = 2, weeklyTarget = 3))
        assertEquals(0 to 3, calmWeeklySpokenCounts(weeklyCurrent = 0, weeklyTarget = 3))
    }

    @Test
    fun `spoken counts clamp out of range currents`() {
        assertEquals(5 to 5, calmWeeklySpokenCounts(weeklyCurrent = 7, weeklyTarget = 5))
        assertEquals(0 to 5, calmWeeklySpokenCounts(weeklyCurrent = -1, weeklyTarget = 5))
    }

    @Test
    fun `spoken counts are absent when target is not positive`() {
        assertNull(calmWeeklySpokenCounts(weeklyCurrent = 2, weeklyTarget = 0))
        assertNull(calmWeeklySpokenCounts(weeklyCurrent = 2, weeklyTarget = -3))
    }
}
