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

enum class BreakType { SHORT, LONG }

data class ActiveBreakSession(
    val id: String,
    val type: BreakType,
    val status: FocusSessionStatus,
    val durationMillis: Long,
    val startedAtEpochMillis: Long,
    val endsAtEpochMillis: Long,
    val remainingWhenPausedMillis: Long,
)

data class FocusStats(
    val sessionsToday: Int = 0,
    val minutesToday: Int = 0,
    val streakDays: Int = 0,
)

enum class FocusSound {
    FOREST,
    RAIN,
    OCEAN,
    NONE,
}

enum class FocusSchedule {
    OFF,
    DAILY,
    WEEKDAYS,
}

data class FocusPreferences(
    val defaultDurationMinutes: Int = DEFAULT_DURATION_MINUTES,
    val keepMeInFocus: Boolean = false,
    val shortBreakMinutes: Int = DEFAULT_SHORT_BREAK_MINUTES,
    val longBreakIntervalSessions: Int = DEFAULT_LONG_BREAK_INTERVAL,
    val autoStartBreak: Boolean = true,
    val focusSound: FocusSound = FocusSound.FOREST,
    val showMotivationalQuotes: Boolean = true,
    val ambientAnimation: Boolean = true,
    val screenStayAwake: Boolean = true,
    val autoStartScheduledSession: Boolean = false,
    val schedule: FocusSchedule = FocusSchedule.OFF,
    val endSessionOnAppExit: Boolean = false,
    val dailyGoalSessions: Int = DEFAULT_DAILY_GOAL_SESSIONS,
) {
    companion object {
        const val DEFAULT_DURATION_MINUTES = 25
        const val MIN_DURATION_MINUTES = 1
        const val MAX_DURATION_MINUTES = 180

        const val DEFAULT_SHORT_BREAK_MINUTES = 5
        const val MIN_SHORT_BREAK_MINUTES = 1
        const val MAX_SHORT_BREAK_MINUTES = 30

        const val DEFAULT_LONG_BREAK_INTERVAL = 2
        const val MIN_LONG_BREAK_INTERVAL = 1
        const val MAX_LONG_BREAK_INTERVAL = 10

        const val DEFAULT_DAILY_GOAL_SESSIONS = 4
        const val MIN_DAILY_GOAL_SESSIONS = 1
        const val MAX_DAILY_GOAL_SESSIONS = 12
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
