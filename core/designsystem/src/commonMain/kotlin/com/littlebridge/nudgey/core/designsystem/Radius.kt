package com.littlebridge.nudgey.core.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The shared corner-radius scale. Cards use [XLarge], dialogs and sheets use
 * [XXLarge], controls use [Large] or [Medium], and compact tiles use [Small].
 * Bespoke hero/illustration radii stay local to their composable.
 */
object NudgeyRadius {
    val Small: Dp = 12.dp
    val Medium: Dp = 16.dp
    val Large: Dp = 20.dp
    val XLarge: Dp = 24.dp
    val XXLarge: Dp = 28.dp

    val SmallShape = RoundedCornerShape(Small)
    val MediumShape = RoundedCornerShape(Medium)
    val LargeShape = RoundedCornerShape(Large)
    val XLargeShape = RoundedCornerShape(XLarge)
    val XXLargeShape = RoundedCornerShape(XXLarge)

    /** Fully rounded capsule used by chips, pills and search fields. */
    val PillShape = RoundedCornerShape(50)
}
