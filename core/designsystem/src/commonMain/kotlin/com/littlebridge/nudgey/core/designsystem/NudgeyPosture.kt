package com.littlebridge.nudgey.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Physical posture reported by the windowing layer. */
enum class NudgeyPosture {
    STANDARD,
    TABLETOP,
    BOOK,
}

/**
 * Fold-aware window state. The hinge thickness is the non-display gap around
 * which content must be laid out; it is zero outside a half-opened foldable or
 * a split-screen seam.
 */
data class NudgeyWindowPosture(
    val posture: NudgeyPosture = NudgeyPosture.STANDARD,
    val hingeThickness: Dp = 0.dp,
) {
    val isTabletop: Boolean get() = posture == NudgeyPosture.TABLETOP
    val isBook: Boolean get() = posture == NudgeyPosture.BOOK
    val hasHinge: Boolean get() = hingeThickness > 0.dp
}

val LocalNudgeyPosture = staticCompositionLocalOf { NudgeyWindowPosture() }

/** Resolve the current fold posture from the platform windowing layer. */
@Composable
expect fun rememberNudgeyPosture(): NudgeyWindowPosture
