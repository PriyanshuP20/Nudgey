package com.littlebridge.nudgey.core.designsystem.theme

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class OceanPaletteTest {
    @Test
    fun `ocean gradients use aqua and coral instead of forest green`() {
        assertEquals(OCEAN_PALETTE.accentInk, OCEAN_PALETTE.accentSecondary)
        assertEquals(OCEAN_PALETTE.danger, OCEAN_PALETTE.accentTertiary)
        assertNotEquals(FOREST_PALETTE.accentSecondary, OCEAN_PALETTE.accentSecondary)
    }

    @Test
    fun `ocean break copy is identity-specific`() {
        assertNotEquals(FOREST_COPY.breakEyebrow, OCEAN_COPY.breakEyebrow)
        assertNotEquals(FOREST_COPY.breakTitleShort, OCEAN_COPY.breakTitleShort)
        assertNotEquals(FOREST_COPY.breakBody, OCEAN_COPY.breakBody)
    }

    @Test
    fun `forest keeps its existing green gradient stops`() {
        assertEquals(GrowthGreen, FOREST_PALETTE.accentSecondary)
        assertEquals(NudgeyEmerald, FOREST_PALETTE.accentTertiary)
    }
}
