package com.littlebridge.nudgey.feature.progress

import com.littlebridge.nudgey.core.domain.progress.shouldPlayArrival
import kotlin.test.Test
import kotlin.test.assertEquals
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

    @Test
    fun `stage-up takes precedence over a pending arrival`() {
        // A real stage-up keeps the transformation celebration, arrival or not;
        // only an arrival without a stage-up is a plain session landing.
        assertEquals(
            GrowthMoment.STAGE_UP,
            growthMoment(earnedStageUp = true, pendingArrival = true),
        )
        assertEquals(
            GrowthMoment.STAGE_UP,
            growthMoment(earnedStageUp = true, pendingArrival = false),
        )
        assertEquals(
            GrowthMoment.SESSION_ARRIVAL,
            growthMoment(earnedStageUp = false, pendingArrival = true),
        )
        assertEquals(
            GrowthMoment.NONE,
            growthMoment(earnedStageUp = false, pendingArrival = false),
        )
    }
}
