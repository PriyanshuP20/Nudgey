package com.littlebridge.nudgey.feature.home

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HomeGrowthTest {

    @Test
    fun `seeds sprout in order and clamp`() {
        assertEquals(listOf(SeedState.SPROUTED, SeedState.DORMANT, SeedState.DORMANT), seedSlots(1, 3))
        assertEquals(listOf(SeedState.DORMANT), seedSlots(0, 1))
        assertEquals(3, seedSlots(9, 3).count { it == SeedState.SPROUTED })
    }

    @Test
    fun `orb release triggers only past threshold`() {
        assertFalse(orbReleaseTriggers(40f, 120f))
        assertTrue(orbReleaseTriggers(120f, 120f))
    }
}
