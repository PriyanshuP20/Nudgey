package com.littlebridge.nudgey.core.domain.focus

enum class FocusSessionStatus { RUNNING, PAUSED }

data class ActiveFocusSession(
    val id: String,
    val status: FocusSessionStatus,
    val durationMillis: Long,
    val startedAtEpochMillis: Long,
    val endsAtEpochMillis: Long,
    val remainingWhenPausedMillis: Long,
)

data class CompletedFocusSession(
    val id: String,
    val durationMillis: Long,
    val startedAtEpochMillis: Long,
    val completedAtEpochMillis: Long,
    val completedEpochDay: Long,
)

data class FocusStats(
    val sessionsToday: Int = 0,
    val minutesToday: Int = 0,
    val streakDays: Int = 0,
)

data class FocusPreferences(
    val defaultDurationMinutes: Int = DEFAULT_DURATION_MINUTES,
    val keepMeInFocus: Boolean = false,
) {
    companion object {
        const val DEFAULT_DURATION_MINUTES = 25
        const val MIN_DURATION_MINUTES = 1
        const val MAX_DURATION_MINUTES = 180
    }
}

object FocusStatsCalculator {
    fun calculate(sessions: List<CompletedFocusSession>, todayEpochDay: Long): FocusStats {
        val todaySessions = sessions.filter { it.completedEpochDay == todayEpochDay }
        val completedDays = sessions.mapTo(mutableSetOf()) { it.completedEpochDay }
        var cursor = if (todayEpochDay in completedDays) todayEpochDay else todayEpochDay - 1
        var streak = 0
        while (cursor in completedDays) {
            streak += 1
            cursor -= 1
        }
        return FocusStats(
            sessionsToday = todaySessions.size,
            minutesToday = (todaySessions.sumOf { it.durationMillis } / 60_000L).toInt(),
            streakDays = streak,
        )
    }
}
