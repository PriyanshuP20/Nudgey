package com.littlebridge.nudgey.core.domain.appgate

enum class AppLimitMode {
    /** Show a themed nudge after the limit; "Continue anyway" stays available. */
    NUDGE,

    /** Show a hard gate after the limit; no normal continue action. */
    PREVENT,
}

data class AppLimitRule(
    val id: String,
    val packageName: String,
    val appLabel: String,
    val mode: AppLimitMode,
    val dailyLimitMinutes: Int,
    val openPauseSeconds: Int = 0,
    val cooldownMinutes: Int = DEFAULT_COOLDOWN_MINUTES,
    val enabled: Boolean = true,
    val snoozeUntilEpochMillis: Long = 0L,
    val graceUntilEpochMillis: Long = 0L,
    val pauseUntilEpochMillis: Long = 0L,
    val createdAtEpochMillis: Long = 0L,
) {
    val isSnoozed: Boolean get() = snoozeUntilEpochMillis > 0L
    val isGrace: Boolean get() = graceUntilEpochMillis > 0L

    companion object {
        const val MIN_LIMIT_MINUTES = 5
        const val MAX_LIMIT_MINUTES = 240
        const val DEFAULT_LIMIT_MINUTES = 30
        const val DEFAULT_COOLDOWN_MINUTES = 15
        const val MIN_OPEN_PAUSE_SECONDS = 0
        const val MAX_OPEN_PAUSE_SECONDS = 30
        const val DEFAULT_SNOOZE_MINUTES = 5
        const val DEFAULT_GRACE_MINUTES = 2
        const val MAX_SNOOZES_PER_DAY = 3

        fun normalizeLimit(minutes: Int): Int = minutes.coerceIn(MIN_LIMIT_MINUTES, MAX_LIMIT_MINUTES)
        fun normalizePause(seconds: Int): Int =
            seconds.coerceIn(MIN_OPEN_PAUSE_SECONDS, MAX_OPEN_PAUSE_SECONDS)
    }
}

enum class AppGateAction { NONE, OPEN_PAUSE, NUDGE, HARD_GATE }

enum class AppGateEventType {
    OPEN_PAUSE_SHOWN,
    OPEN_PAUSE_COMPLETED,
    OPEN_PAUSE_SKIPPED,
    LIMIT_NUDGE_SHOWN,
    LIMIT_GATE_SHOWN,
    CONTINUED_ANYWAY,
    SNOOZED,
    FOCUS_STARTED,
}

data class AppGateEvent(
    val id: Long = 0L,
    val packageName: String,
    val type: AppGateEventType,
    val timestampEpochMillis: Long,
    val epochDay: Long,
)

interface AppGateRepository {
    fun observeRules(): kotlinx.coroutines.flow.Flow<List<AppLimitRule>>
    suspend fun rules(): List<AppLimitRule>
    suspend fun enabledRules(): List<AppLimitRule>
    suspend fun rule(packageName: String): AppLimitRule?
    suspend fun upsert(rule: AppLimitRule)
    suspend fun delete(packageName: String)
    suspend fun setEnabled(packageName: String, enabled: Boolean)
    suspend fun setSnooze(packageName: String, untilEpochMillis: Long)
    suspend fun setGrace(packageName: String, untilEpochMillis: Long)
    suspend fun setPauseUntil(packageName: String, untilEpochMillis: Long)
    suspend fun saveUsage(epochDay: Long, packageName: String, minutes: Int)
    suspend fun usageFor(epochDay: Long): Map<String, Int>
    suspend fun recordEvent(event: AppGateEvent)
    suspend fun events(limit: Int = 200): List<AppGateEvent>

    /** Exact count for a local day; unlike [events], this is not windowed. */
    suspend fun snoozeCountForDay(packageName: String, epochDay: Long): Int
}
