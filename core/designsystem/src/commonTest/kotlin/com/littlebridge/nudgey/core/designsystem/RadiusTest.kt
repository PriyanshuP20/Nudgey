package com.littlebridge.nudgey.core.designsystem

import androidx.compose.foundation.shape.CornerSize
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

class RadiusTest {

    @Test
    fun radiusScaleMatchesTheDesignTokens() {
        assertEquals(12.dp, NudgeyRadius.Small)
        assertEquals(16.dp, NudgeyRadius.Medium)
        assertEquals(20.dp, NudgeyRadius.Large)
        assertEquals(24.dp, NudgeyRadius.XLarge)
        assertEquals(28.dp, NudgeyRadius.XXLarge)
    }

    @Test
    fun namedShapesUseTheMatchingScaleStep() {
        assertEquals(CornerSize(12.dp), NudgeyRadius.SmallShape.topStart)
        assertEquals(CornerSize(16.dp), NudgeyRadius.MediumShape.topStart)
        assertEquals(CornerSize(20.dp), NudgeyRadius.LargeShape.topStart)
        assertEquals(CornerSize(24.dp), NudgeyRadius.XLargeShape.topStart)
        assertEquals(CornerSize(28.dp), NudgeyRadius.XXLargeShape.topStart)
    }
}
