package com.littlebridge.nudgey.feature.progress

import androidx.compose.ui.graphics.Color
import com.littlebridge.nudgey.core.designsystem.theme.FIRE_PALETTE
import com.littlebridge.nudgey.core.designsystem.theme.NudgeyThemeBundles
import com.littlebridge.nudgey.core.designsystem.theme.OCEAN_PALETTE
import kotlin.test.Test
import kotlin.test.assertEquals

/** The progress accent must follow the identity, never leak Forest green into Fire. */
class ProgressGreenTest {

    @Test
    fun `fire progress green uses the ember success token`() {
        assertEquals(
            FIRE_PALETTE.success,
            progressGreenFor(NudgeyThemeBundles.FIRE),
        )
    }

    @Test
    fun `existing identities keep their previous progress green`() {
        assertEquals(Color(0xFF22C55E), progressGreenFor(NudgeyThemeBundles.FOREST))
        assertEquals(OCEAN_PALETTE.accentSecondary, progressGreenFor(NudgeyThemeBundles.OCEAN))
        assertEquals(
            NudgeyThemeBundles.LIGHT.palette.accentSecondary,
            progressGreenFor(NudgeyThemeBundles.LIGHT),
        )
    }
}
