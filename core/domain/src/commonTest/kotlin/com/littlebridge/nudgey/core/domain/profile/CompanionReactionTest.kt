package com.littlebridge.nudgey.core.domain.profile

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CompanionReactionTest {

    @Test
    fun `companion lift grows with the streak and then caps`() {
        assertEquals(2f, companionLiftDp(0), 0.001f)
        assertTrue(companionLiftDp(3) > companionLiftDp(1))
        assertEquals(companionLiftDp(7), companionLiftDp(50), 0.001f)
    }

    @Test
    fun `a companion starts thriving after three days`() {
        assertFalse(companionIsThriving(0))
        assertFalse(companionIsThriving(2))
        assertTrue(companionIsThriving(3))
        assertTrue(companionIsThriving(10))
    }
}
