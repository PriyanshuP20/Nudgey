package com.littlebridge.nudgey.feature.focus

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FocusMotionTest {

    @Test
    fun `every phase has a bounded, valid profile`() {
        FocusPhase.entries.forEach { phase ->
            val motion = focusRingMotion(phase)
            assertTrue(motion.glowAlpha in 0f..1f, "glow for $phase")
            assertTrue(motion.arcAlpha in 0f..1f, "arc for $phase")
            assertTrue(motion.breathAmplitude >= 0f, "amplitude for $phase")
            assertTrue(motion.breathPeriodSeconds >= 0f, "period for $phase")
        }
    }

    @Test
    fun `running is the most alive resting state`() {
        val running = focusRingMotion(FocusPhase.RUNNING)
        val ready = focusRingMotion(FocusPhase.READY)
        val paused = focusRingMotion(FocusPhase.PAUSED)
        assertTrue(running.breathAmplitude > ready.breathAmplitude)
        assertTrue(running.breathAmplitude > paused.breathAmplitude)
        assertTrue(running.glowAlpha > ready.glowAlpha)
        assertTrue(running.glowAlpha > paused.glowAlpha)
        assertTrue(running.arcAlpha > paused.arcAlpha)
    }

    @Test
    fun `paused settles without looking identical to ready`() {
        val ready = focusRingMotion(FocusPhase.READY)
        val paused = focusRingMotion(FocusPhase.PAUSED)
        assertTrue(paused.breathAmplitude < ready.breathAmplitude)
        assertTrue(paused.glowAlpha < ready.glowAlpha)
        assertTrue(paused.arcAlpha < ready.arcAlpha)
        assertTrue(paused.breathPeriodSeconds > ready.breathPeriodSeconds)
        assertTrue(paused.ambientProfile.intensity < ready.ambientProfile.intensity)
    }

    @Test
    fun `terminal and error states hold still`() {
        listOf(FocusPhase.COMPLETING, FocusPhase.COMPLETED, FocusPhase.ERROR).forEach { phase ->
            val motion = focusRingMotion(phase)
            assertFalse(motion.breathing, "expected $phase to hold still")
        }
    }

    @Test
    fun `break keeps a gentle breath`() {
        assertTrue(focusRingMotion(FocusPhase.BREAK).breathing)
    }

    @Test
    fun `only running and break use the active ambient profile`() {
        assertEquals(
            focusRingMotion(FocusPhase.RUNNING).ambientProfile,
            focusRingMotion(FocusPhase.BREAK).ambientProfile,
        )
    }
}
