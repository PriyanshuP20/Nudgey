package com.littlebridge.nudgey.core.designsystem

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotSame
import kotlin.test.assertTrue

class MotionTokensTest {

    @Test
    fun uiDurationsFormAnIncreasingScale() {
        assertEquals(0, NudgeyMotion.Instant)
        assertEquals(160, NudgeyMotion.Fast)
        assertEquals(220, NudgeyMotion.Standard)
        assertEquals(320, NudgeyMotion.Emphasized)
        assertEquals(480, NudgeyMotion.Slow)
        assertEquals(700, NudgeyMotion.ExtraSlow)
    }

    @Test
    fun distancesFormAnIncreasingScale() {
        val distances = listOf(
            NudgeyMotion.DistanceXSmall,
            NudgeyMotion.DistanceSmall,
            NudgeyMotion.DistanceMedium,
            NudgeyMotion.DistanceLarge,
            NudgeyMotion.DistanceXLarge,
            NudgeyMotion.DistanceHuge,
        )
        assertEquals(distances.sortedBy { it.value }, distances)
        assertTrue(distances.all { it.value > 0f })
    }

    @Test
    fun ambientDurationsArePositiveAndBounded() {
        val ambient = listOf(
            NudgeyMotion.Ambient.Shimmer,
            NudgeyMotion.Ambient.FishTail,
            NudgeyMotion.Ambient.Pulse,
            NudgeyMotion.Ambient.FocusGlow,
            NudgeyMotion.Ambient.Profile,
            NudgeyMotion.Ambient.Focus,
            NudgeyMotion.Ambient.ShortLoop,
            NudgeyMotion.Ambient.MediumLoop,
            NudgeyMotion.Ambient.NavSheen,
            NudgeyMotion.Ambient.Bubbles,
            NudgeyMotion.Ambient.LongLoop,
            NudgeyMotion.Ambient.HomeFocus,
            NudgeyMotion.Ambient.Drift,
            NudgeyMotion.Ambient.SlowDrift,
            NudgeyMotion.Ambient.MaxDrift,
        )
        assertTrue(ambient.all { it in 1_000..30_000 })
    }

    @Test
    fun reducedMotionCollapsesUiDurationsToZero() {
        assertEquals(0, motionDuration(NudgeyMotion.Standard, reduceMotion = true))
        assertEquals(0, motionDuration(NudgeyMotion.ExtraSlow, reduceMotion = true))
        assertEquals(NudgeyMotion.Standard, motionDuration(NudgeyMotion.Standard, reduceMotion = false))
    }

    @Test
    fun resolvedReduceMotionLetsPlatformWin() {
        assertTrue(resolveReduceMotion(appPreference = false, platformReduceMotion = true))
        assertTrue(resolveReduceMotion(appPreference = true, platformReduceMotion = false))
        assertTrue(resolveReduceMotion(appPreference = true, platformReduceMotion = true))
        assertEquals(false, resolveReduceMotion(appPreference = false, platformReduceMotion = false))
    }

    @Test
    fun navigationSlideStaysSubtle() {
        assertTrue(NudgeyMotion.NavigationSlideFraction in 0.01f..0.25f)
    }

    @Test
    fun easingTokensAreDistinct() {
        assertNotSame(NudgeyMotion.StandardEasing, NudgeyMotion.Linear)
        assertNotSame(NudgeyMotion.EnterEasing, NudgeyMotion.ExitEasing)
    }
}
