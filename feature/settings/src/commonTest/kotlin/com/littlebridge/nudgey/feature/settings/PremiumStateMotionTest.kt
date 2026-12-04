package com.littlebridge.nudgey.feature.settings

import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PremiumStateMotionTest {

    @Test
    fun `theme wash is brief and skipped for reduced motion or low ram`() {
        assertEquals(0, themeWashDurationMs(reduceMotion = true, lowRam = false))
        assertEquals(0, themeWashDurationMs(reduceMotion = false, lowRam = true))
        assertEquals(0, themeWashDurationMs(reduceMotion = true, lowRam = true))
        val normal = themeWashDurationMs(reduceMotion = false, lowRam = false)
        assertTrue(normal > 0)
        assertTrue(normal <= NudgeyMotion.Slow)
    }

    @Test
    fun `count up lands exactly on the target`() {
        assertEquals(0, profileCountUpValue(42, progress = 0f))
        assertEquals(21, profileCountUpValue(42, progress = 0.5f))
        assertTrue(profileCountUpValue(42, progress = 0.999f) in 41..42)
        assertEquals(42, profileCountUpValue(42, progress = 1f))
        assertEquals(42, profileCountUpValue(42, progress = 2f))
    }

    @Test
    fun `zero and negative stats never animate from a bogus value`() {
        assertEquals(0, profileCountUpValue(0, progress = 0f))
        assertEquals(0, profileCountUpValue(-3, progress = 0.4f))
    }

    @Test
    fun `stat stagger is capped`() {
        assertEquals(0, profileStaggerDelay(0))
        assertEquals(45, profileStaggerDelay(1))
        assertEquals(180, profileStaggerDelay(4))
        assertEquals(180, profileStaggerDelay(99))
        assertTrue(profileStaggerDelay(-1) >= 0)
    }
}
