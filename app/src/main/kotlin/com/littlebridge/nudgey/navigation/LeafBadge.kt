package com.littlebridge.nudgey.navigation

import com.littlebridge.nudgey.core.domain.progress.LeafVisitMarker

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

/**
 * Whether the persisted visit marker covers the earn currently outstanding:
 * Progress was visited at exactly this completed-session count in this week.
 * A later session (higher count) or a new week is a new earn the marker does
 * not cover, so the leaf sprouts again. Pure so the cross-restart decision
 * can be unit-tested without storage.
 */
fun leafVisitedForCurrentEarn(
    marker: LeafVisitMarker?,
    completedSessions: Int,
    weekStartEpochDay: Long,
): Boolean = marker != null &&
    marker.completedSessions == completedSessions &&
    marker.weekStartEpochDay == weekStartEpochDay
