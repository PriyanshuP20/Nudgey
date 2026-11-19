package com.littlebridge.nudgey.core.designsystem

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Fixed glass recipes for the three surface depths. Page chrome and dialogs
 * get the deepest blur and shadow; cards sit one step down; controls and pills
 * stay tight so they never compete with content.
 */
enum class NudgeyGlassLevel(
    val blurRadius: Dp,
    val lensHeight: Dp,
    val lensAmount: Dp,
    val shadowRadius: Dp,
    val innerShadowRadius: Dp,
    val highlightAlpha: Float,
    val sheenAlpha: Float,
    val veilAlpha: Float,
) {
    Page(
        blurRadius = 18.dp,
        lensHeight = 26.dp,
        lensAmount = 34.dp,
        shadowRadius = 22.dp,
        innerShadowRadius = 15.dp,
        highlightAlpha = 0.94f,
        sheenAlpha = 0.08f,
        veilAlpha = 0.02f,
    ),
    Card(
        blurRadius = 12.dp,
        lensHeight = 20.dp,
        lensAmount = 26.dp,
        shadowRadius = 16.dp,
        innerShadowRadius = 11.dp,
        highlightAlpha = 0.92f,
        sheenAlpha = 0.10f,
        veilAlpha = 0.02f,
    ),
    Control(
        blurRadius = 8.dp,
        lensHeight = 10.dp,
        lensAmount = 14.dp,
        shadowRadius = 8.dp,
        innerShadowRadius = 6.dp,
        highlightAlpha = 0.92f,
        sheenAlpha = 0f,
        veilAlpha = 0f,
    ),
    Pill(
        blurRadius = 6.dp,
        lensHeight = 8.dp,
        lensAmount = 10.dp,
        shadowRadius = 8.dp,
        innerShadowRadius = 6.dp,
        highlightAlpha = 0.85f,
        sheenAlpha = 0.06f,
        veilAlpha = 0f,
    ),
}
