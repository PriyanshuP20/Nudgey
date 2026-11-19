package com.littlebridge.nudgey.core.designsystem

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ArtSizeTest {

    @Test
    fun illustrationSizesMatchTheArtSystem() {
        assertEquals(132.dp, NudgeyArtSize.Compact)
        assertEquals(190.dp, NudgeyArtSize.Standard)
        assertEquals(210.dp, NudgeyArtSize.Large)
        assertEquals(220.dp, NudgeyArtSize.Hero)
    }

    @Test
    fun ringWeightsAreOrdered() {
        assertEquals(1.2.dp, NudgeyRingWeight.Thin)
        assertEquals(1.5.dp, NudgeyRingWeight.Standard)
        assertEquals(1.8.dp, NudgeyRingWeight.Emphasized)
        assertEquals(2.dp, NudgeyRingWeight.Heavy)
        assertTrue(NudgeyRingWeight.Thin < NudgeyRingWeight.Standard)
        assertTrue(NudgeyRingWeight.Standard < NudgeyRingWeight.Emphasized)
        assertTrue(NudgeyRingWeight.Emphasized < NudgeyRingWeight.Heavy)
    }
}
