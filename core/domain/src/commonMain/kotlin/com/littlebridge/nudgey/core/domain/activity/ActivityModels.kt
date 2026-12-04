package com.littlebridge.nudgey.core.domain.activity

import kotlinx.coroutines.flow.Flow

enum class ActivitySessionStatus { RUNNING, PAUSED }

data class ActiveActivitySession(
    val id: String,
    val activityId: String,
    val status: ActivitySessionStatus,
    val durationMillis: Long,
    val startedAtEpochMillis: Long,
    val endsAtEpochMillis: Long,
    val remainingWhenPausedMillis: Long,
)

data class CompletedActivitySession(
    val id: String,
    val activityId: String,
    val durationMillis: Long,
    val startedAtEpochMillis: Long,
    val completedAtEpochMillis: Long,
    val completedEpochDay: Long,
)

data class ActivityStats(
    val completedToday: Int = 0,
    val streakDays: Int = 0,
)

object ActivityStatsCalculator {
    fun calculate(sessions: List<CompletedActivitySession>, todayEpochDay: Long): ActivityStats {
        val completedToday = sessions.count { it.completedEpochDay == todayEpochDay }
        val days = sessions.mapTo(mutableSetOf()) { it.completedEpochDay }
        var cursor = if (todayEpochDay in days) todayEpochDay else todayEpochDay - 1
        var streak = 0
        while (cursor in days) {
            streak += 1
            cursor -= 1
        }
        return ActivityStats(completedToday = completedToday, streakDays = streak)
    }
}

/** Persisted activity favorites and session lifecycle. */
interface ActivityStore {
    fun observeFavoriteIds(): Flow<Set<String>>
    suspend fun setFavorite(activityId: String, favorite: Boolean, nowEpochMillis: Long)
    fun observeActiveSession(): Flow<ActiveActivitySession?>
    suspend fun getActiveSession(): ActiveActivitySession?
    suspend fun saveActiveSession(session: ActiveActivitySession)
    suspend fun clearActiveSession()
    suspend fun completeSession(session: CompletedActivitySession)
    suspend fun getCompletedSession(id: String): CompletedActivitySession?
    fun observeCompletedSessions(): Flow<List<CompletedActivitySession>>
}

/**
 * Time source for activity sessions. Android binds a monotonic elapsed clock
 * plus the device wall clock for persistence and local-day calculations.
 */
interface ActivityClock {
    fun elapsedRealtimeMillis(): Long
    fun epochMillis(): Long
    fun localEpochDay(): Long
    fun localEpochDayAt(epochMillis: Long): Long = epochMillis / 86_400_000L
    fun timeZoneId(): String = "UTC"

    /** Identifier that changes when the device reboots; null when unsupported. */
    fun bootId(): String? = null
}
