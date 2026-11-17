package com.littlebridge.nudgey.feature.progress

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TideGardenCelebrationTest {

    @Test
    fun `coral start is not a celebration`() {
        assertNull(nextGardenCelebrationThreshold(sessions = 0, lastCelebratedThreshold = 0))
        assertNull(nextGardenCelebrationThreshold(sessions = 4, lastCelebratedThreshold = 0))
    }

    @Test
    fun `each threshold celebrates once`() {
        assertEquals(5, nextGardenCelebrationThreshold(sessions = 5, lastCelebratedThreshold = 0))
        assertEquals(10, nextGardenCelebrationThreshold(sessions = 10, lastCelebratedThreshold = 5))
        assertEquals(20, nextGardenCelebrationThreshold(sessions = 20, lastCelebratedThreshold = 10))
        assertNull(nextGardenCelebrationThreshold(sessions = 5, lastCelebratedThreshold = 5))
        assertNull(nextGardenCelebrationThreshold(sessions = 10, lastCelebratedThreshold = 10))
        assertNull(nextGardenCelebrationThreshold(sessions = 20, lastCelebratedThreshold = 20))
    }

    @Test
    fun `jumping multiple stages celebrates the highest reached`() {
        assertEquals(20, nextGardenCelebrationThreshold(sessions = 20, lastCelebratedThreshold = 0))
        assertEquals(10, nextGardenCelebrationThreshold(sessions = 19, lastCelebratedThreshold = 5))
    }
}
