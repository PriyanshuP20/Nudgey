package com.littlebridge.nudgey.feature.focus

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BreathingGuideTest {

    @Test
    fun `the cycle starts with a four second inhale`() {
        val start = breathState(0)
        assertEquals(BreathPhase.INHALE, start.phase)
        assertEquals(0f, start.phaseProgress, 0.0001f)
        assertEquals(0.94f, breathRingScale(start), 0.0001f)

        val halfway = breathState(BREATH_INHALE_MILLIS / 2)
        assertEquals(BreathPhase.INHALE, halfway.phase)
        assertEquals(0.5f, halfway.phaseProgress, 0.0001f)
        assertTrue(breathRingScale(halfway) > 0.94f)
        assertTrue(breathRingScale(halfway) < 1.06f)
    }

    @Test
    fun `the hold follows the inhale and keeps the ring expanded`() {
        val hold = breathState(BREATH_INHALE_MILLIS)
        assertEquals(BreathPhase.HOLD, hold.phase)
        assertEquals(0f, hold.phaseProgress, 0.0001f)
        assertEquals(1.06f, breathRingScale(hold), 0.0001f)
        assertEquals(1.06f, breathRingScale(breathState(5_000)), 0.0001f)
    }

    @Test
    fun `the exhale settles back to the resting scale`() {
        val exhaleStart = breathState(BREATH_INHALE_MILLIS + BREATH_HOLD_MILLIS)
        assertEquals(BreathPhase.EXHALE, exhaleStart.phase)
        assertEquals(1.06f, breathRingScale(exhaleStart), 0.0001f)

        val exhaleEnd = breathState(BREATH_CYCLE_MILLIS - 1)
        assertEquals(BreathPhase.EXHALE, exhaleEnd.phase)
        assertTrue(breathRingScale(exhaleEnd) < 0.95f)
    }

    @Test
    fun `the cycle wraps cleanly`() {
        val wrapped = breathState(BREATH_CYCLE_MILLIS)
        assertEquals(BreathPhase.INHALE, wrapped.phase)
        assertEquals(0f, wrapped.phaseProgress, 0.0001f)
        assertEquals(breathState(0), wrapped)
    }

    @Test
    fun `negative elapsed time clamps to the start of the cycle`() {
        assertEquals(breathState(0), breathState(-1_000))
    }

    @Test
    fun `ring scale stays inside the breathing bounds`() {
        (0L..BREATH_CYCLE_MILLIS step 100).forEach { elapsed ->
            val scale = breathRingScale(breathState(elapsed))
            assertTrue(scale in 0.94f..1.06f, "scale $scale at $elapsed")
        }
    }
}
