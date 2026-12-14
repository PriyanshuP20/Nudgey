package com.littlebridge.nudgey.feature.progress

import com.littlebridge.nudgey.core.domain.progress.shouldPlayArrival
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PendingGrowthTest {

    @Test
    fun `arrival plays once per pending session`() {
        assertTrue(shouldPlayArrival("s1", null))
        assertFalse(shouldPlayArrival("s1", "s1"))
        assertFalse(shouldPlayArrival(null, null))
        assertTrue(shouldPlayArrival("s2", "s1"))
        assertFalse(shouldPlayArrival(null, "s1"))
    }
}
