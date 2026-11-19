package com.littlebridge.nudgey.core.designsystem

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Shared sizes for illustration and medallion artwork. Bespoke garden and
 * activity crops keep their composition-specific sizes, but profile art,
 * empty-state illustrations, and hero artwork use these steps.
 */
object NudgeyArtSize {
    val Compact: Dp = 132.dp
    val Standard: Dp = 190.dp
    val Large: Dp = 210.dp
    val Hero: Dp = 220.dp
}

/** Ring/border weights for illustration medallions. */
object NudgeyRingWeight {
    val Thin: Dp = 1.2.dp
    val Standard: Dp = 1.5.dp
    val Emphasized: Dp = 1.8.dp
    val Heavy: Dp = 2.dp
}
