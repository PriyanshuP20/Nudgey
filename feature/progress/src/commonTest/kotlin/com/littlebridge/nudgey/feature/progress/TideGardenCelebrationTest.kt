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

class GardenProgressTest {

    @Test
    fun `a completed level stays at twenty sessions`() {
        assertEquals(GardenProgress(level = 1, sessions = 0), gardenProgressFor(0))
        assertEquals(GardenProgress(level = 1, sessions = 19), gardenProgressFor(19))
        assertEquals(GardenProgress(level = 1, sessions = 20), gardenProgressFor(20))
        assertEquals(GardenProgress(level = 2, sessions = 1), gardenProgressFor(21))
        assertEquals(GardenProgress(level = 2, sessions = 20), gardenProgressFor(40))
    }

    @Test
    fun `the turtle threshold is reachable at the end of a level`() {
        val sessions = gardenProgressFor(20).sessions
        assertEquals(20, nextGardenCelebrationThreshold(sessions, lastCelebratedThreshold = 10))
    }
}
