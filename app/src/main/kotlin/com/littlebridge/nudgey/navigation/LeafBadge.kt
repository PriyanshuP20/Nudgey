package com.littlebridge.nudgey.navigation

/**
 * Whether the non-numeric leaf badge sprouts on the Progress tab: growth has
 * been earned (a pending Focus completion, or the weekly goal completed) and
 * Progress has not been opened since that earn.
 */
fun leafBadgeVisible(
    pendingGrowth: Boolean,
    weeklyComplete: Boolean,
    visitedSinceEarn: Boolean,
): Boolean = (pendingGrowth || weeklyComplete) && !visitedSinceEarn
