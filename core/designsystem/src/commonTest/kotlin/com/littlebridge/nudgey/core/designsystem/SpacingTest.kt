package com.littlebridge.nudgey.core.designsystem

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

class SpacingTest {

    @Test
    fun spacingScaleMatchesTheDesignTokens() {
        assertEquals(4.dp, NudgeySpacing.XSmall)
        assertEquals(8.dp, NudgeySpacing.Small)
        assertEquals(12.dp, NudgeySpacing.Medium)
        assertEquals(16.dp, NudgeySpacing.Large)
        assertEquals(20.dp, NudgeySpacing.XLarge)
        assertEquals(24.dp, NudgeySpacing.XXLarge)
    }
}
