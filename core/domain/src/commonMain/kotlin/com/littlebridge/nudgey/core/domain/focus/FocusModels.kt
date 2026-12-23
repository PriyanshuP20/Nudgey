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
    val sessionsThisWeek: Int = 0,
)

enum class FocusSound {
    FOREST,
    RAIN,
    OCEAN,
    EMBERS,
    MUSIC,
    TICK_TOCK,
    WHITE_NOISE,
    VIBRATION,
    NONE;

    /** Audible options loop through SoundscapePlayer; Vibration is haptic-only. */
    val hasAudioTrack: Boolean
        get() = this != NONE && this != VIBRATION
}

/** One-tap focus rhythms. CUSTOM keeps the user's current duration/break. */
enum class FocusPreset(
    val durationMinutes: Int?,
    val breakMinutes: Int?,
) {
    CLASSIC(25, 5),
    DEEP(50, 10),
    SPRINT(15, 3),
    CUSTOM(null, null);

    companion object {
        fun from(durationMinutes: Int, breakMinutes: Int): FocusPreset =
            entries.firstOrNull {
                it.durationMinutes == durationMinutes && it.breakMinutes == breakMinutes
            } ?: CUSTOM
    }
}

enum class FocusSchedule {
    OFF,
    DAILY,
    WEEKDAYS,
}

data class FocusPreferences(
    val defaultDurationMinutes: Int = DEFAULT_DURATION_MINUTES,
    val keepMeInFocus: Boolean = false,
    /** Device-local: silence non-priority alerts while a focus session runs. */
    val blockNotifications: Boolean = false,
    val shortBreakMinutes: Int = DEFAULT_SHORT_BREAK_MINUTES,
    val longBreakIntervalSessions: Int = DEFAULT_LONG_BREAK_INTERVAL,
    val autoStartBreak: Boolean = true,
    val focusSound: FocusSound = FocusSound.FOREST,
    /** Device-local playback level for [focusSound], 0–100. */
    val focusSoundVolume: Int = DEFAULT_FOCUS_SOUND_VOLUME,
    val showMotivationalQuotes: Boolean = true,
    val ambientAnimation: Boolean = true,
    val screenStayAwake: Boolean = true,
    val autoStartScheduledSession: Boolean = false,
    val schedule: FocusSchedule = FocusSchedule.OFF,
    val endSessionOnAppExit: Boolean = false,
    val dailyGoalSessions: Int = DEFAULT_DAILY_GOAL_SESSIONS,
    val preset: FocusPreset = FocusPreset.CLASSIC,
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

        const val DEFAULT_FOCUS_SOUND_VOLUME = 55
        const val MIN_FOCUS_SOUND_VOLUME = 0
        const val MAX_FOCUS_SOUND_VOLUME = 100

        const val DEFAULT_DAILY_GOAL_SESSIONS = 1
        const val MIN_DAILY_GOAL_SESSIONS = 1
        const val MAX_DAILY_GOAL_SESSIONS = 12
    }
}

object FocusStatsCalculator {
    /** Monday-based epoch-day start of the week containing [epochDay]. */
    fun weekStart(epochDay: Long): Long {
        val offset = ((epochDay + 3) % 7 + 7) % 7
        return epochDay - offset
    }

    /** The best consecutive-day run anywhere in the history. */
    fun longestStreak(sessions: List<CompletedFocusSession>): Int {
        val days = sessions.map { it.completedEpochDay }.distinct().sorted()
        var best = 0
        var current = 0
        var previous: Long? = null
        for (day in days) {
            current = if (previous != null && day == previous + 1) {
                current + 1
            } else {
                1
            }
            if (current > best) best = current
            previous = day
        }
        return best
    }

    /**
     * Offers a gentle restart only when a real streak was lost and the user is
     * not already focusing today. A single focused day is not a "lost streak".
     */
    fun shouldOfferTideReset(currentStreak: Int, longestStreak: Int): Boolean =
        currentStreak == 0 && longestStreak >= 2

    fun calculate(sessions: List<CompletedFocusSession>, todayEpochDay: Long): FocusStats {
        val todaySessions = sessions.filter { it.completedEpochDay == todayEpochDay }
        val completedDays = sessions.mapTo(mutableSetOf()) { it.completedEpochDay }
        var cursor = if (todayEpochDay in completedDays) todayEpochDay else todayEpochDay - 1
        var streak = 0
        while (cursor in completedDays) {
            streak += 1
            cursor -= 1
        }
        val startOfWeek = weekStart(todayEpochDay)
        val sessionsThisWeek = sessions.count {
            it.completedEpochDay in startOfWeek..todayEpochDay
        }
        return FocusStats(
            sessionsToday = todaySessions.size,
            minutesToday = (todaySessions.sumOf { it.durationMillis } / 60_000L).toInt(),
            streakDays = streak,
            sessionsThisWeek = sessionsThisWeek,
        )
    }
}
