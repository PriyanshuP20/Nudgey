package com.littlebridge.nudgey.core.domain.backup

/** A compact view of the progress currently stored on this device. */
data class LocalProgressSummary(
    val focusSessions: Int = 0,
    val focusMinutes: Int = 0,
    val currentStreakDays: Int = 0,
    val activities: Int = 0,
)

/**
 * Local-first data ownership seam. Export is a portable JSON document; delete
 * removes Nudgey's local wellbeing data, including preferences and history.
 */
interface UserDataManager {
    suspend fun exportJson(): String
    suspend fun deleteAll()

    /** Summary used to explain what a guest would bring into an account. */
    suspend fun progressSummary(): LocalProgressSummary
}
