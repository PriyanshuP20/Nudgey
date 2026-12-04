package com.littlebridge.nudgey.feature.activities

import androidx.compose.runtime.Immutable
import com.littlebridge.nudgey.core.domain.activity.ActivityStatsCalculator
import com.littlebridge.nudgey.core.domain.activity.CompletedActivitySession

/**
 * Real progress derived from completed sessions only. No invented XP, levels
 * or currency: every value maps to something the user actually finished.
 */
@Immutable
data class ActivityProgress(
    val triedIds: Set<String> = emptySet(),
    val completedToday: Int = 0,
    val streakDays: Int = 0,
    val totalMinutes: Int = 0,
) {
    val triedCount: Int get() = triedIds.size
}

internal fun activityProgressFor(
    sessions: List<CompletedActivitySession>,
    todayEpochDay: Long,
): ActivityProgress {
    val stats = ActivityStatsCalculator.calculate(sessions, todayEpochDay)
    return ActivityProgress(
        triedIds = sessions.mapTo(mutableSetOf()) { it.activityId },
        completedToday = stats.completedToday,
        streakDays = stats.streakDays,
        totalMinutes = (sessions.sumOf { it.durationMillis } / 60_000L).toInt(),
    )
}

@Immutable
data class TrailProgress(
    val tried: Int,
    val total: Int,
) {
    val complete: Boolean get() = total > 0 && tried >= total
}

/**
 * Per-category tried/total counts. The caller passes `(id, category)` pairs so
 * this stays a pure function of catalogue data and does not depend on UI text
 * resolution.
 */
internal fun trailProgressFor(
    progress: ActivityProgress,
    activities: List<Pair<String, ActivityCategory>>,
): Map<ActivityCategory, TrailProgress> =
    activities
        .groupBy({ it.second }, { it.first })
        .mapValues { (_, ids) ->
            TrailProgress(
                tried = ids.count { it in progress.triedIds },
                total = ids.size,
            )
        }
