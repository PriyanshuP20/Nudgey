package com.littlebridge.nudgey.core.designsystem.motion

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NudgeyAmbientMotionTest {

    @Test
    fun `phase wraps and is normalized`() {
        assertEquals(0f, ambientPhase(seconds = 0f, periodSeconds = 10f))
        assertEquals(0.5f, ambientPhase(seconds = 5f, periodSeconds = 10f))
        assertEquals(0.25f, ambientPhase(seconds = 12.5f, periodSeconds = 10f))
        assertEquals(0.5f, ambientPhase(seconds = 5f, periodSeconds = 10f, offset = 1f))
    }

    @Test
    fun `phase is independent per period and offset`() {
        val seconds = 7.3f
        val slow = ambientPhase(seconds, periodSeconds = 18f, offset = 0.10f)
        val medium = ambientPhase(seconds, periodSeconds = 16f, offset = 0.28f)
        val fast = ambientPhase(seconds, periodSeconds = 9f, offset = 0.42f)
        assertTrue(abs(slow - medium) > 0.001f || abs(medium - fast) > 0.001f)
        assertTrue(slow in 0f..1f && medium in 0f..1f && fast in 0f..1f)
    }

    @Test
    fun `phase handles invalid periods and non-finite time`() {
        assertEquals(0f, ambientPhase(1f, periodSeconds = 0f))
        assertEquals(0f, ambientPhase(1f, periodSeconds = -4f))
        assertEquals(0f, ambientPhase(Float.NaN, periodSeconds = 10f))
    }

    @Test
    fun `advance scales by speed and wraps the cycle`() {
        val oneFrame = 100_000_000L
        assertEquals(0.1f, ambientAdvance(0f, oneFrame, speed = 1f))
        assertEquals(0.2f, ambientAdvance(0f, oneFrame, speed = 2f))
        assertEquals(
            0.05f,
            ambientAdvance(AmbientPhaseCycleSeconds - 0.05f, oneFrame, speed = 1f),
            absoluteTolerance = 0.001f,
        )
    }

    @Test
    fun `advance clamps background jumps and ignores invalid frames`() {
        val backgroundGap = 60_000_000_000L
        assertEquals(0.1f, ambientAdvance(0f, backgroundGap, speed = 1f))
        assertEquals(3f, ambientAdvance(3f, deltaNanos = 0L, speed = 1f))
        assertEquals(3f, ambientAdvance(3f, deltaNanos = -5L, speed = 1f))
        assertEquals(3f, ambientAdvance(3f, 1_000_000L, speed = 0f))
    }

    @Test
    fun `resolved intensity suppresses motion and dims while interacting`() {
        val base = NudgeyAmbientMotionConfig(intensity = 1f)
        assertEquals(1f, base.resolvedIntensity())
        assertEquals(
            NudgeyAmbientMotionConfig.InteractionDimming,
            base.copy(interacting = true).resolvedIntensity(),
        )
        assertEquals(0f, base.copy(reducedMotion = true).resolvedIntensity())
        assertEquals(0f, base.copy(intensity = 0f).resolvedIntensity())
    }

    @Test
    fun `profiles have distinct personalities`() {
        val profiles = listOf(
            NudgeyAmbientProfile.Inviting,
            NudgeyAmbientProfile.Active,
            NudgeyAmbientProfile.Settled,
            NudgeyAmbientProfile.Reveal,
        )
        assertEquals(profiles.size, profiles.map { it.intensity }.distinct().size)
        assertTrue(profiles.all { it.speed > 0f && it.amplitude > 0f })
    }

    @Test
    fun `still clock never advances`() {
        assertEquals(0f, NudgeyAmbientClock.Still.seconds.value)
        assertEquals(0.2f, NudgeyAmbientClock.Still.phase(periodSeconds = 10f, offset = 0.2f))
    }
}
