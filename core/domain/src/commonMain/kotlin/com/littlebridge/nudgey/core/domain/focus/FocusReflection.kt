package com.littlebridge.nudgey.core.domain.focus

/** How the user felt going into a focus session. */
enum class FocusEnergy { LOW, STEADY, HIGH }

/** How the session felt afterwards. */
enum class FocusReflectionMood { DISTRACTED, OKAY, FOCUSED }

/**
 * The user's pre-focus intention and post-focus reflection for one session.
 * Stored locally by session id; intentions are optional.
 */
data class FocusReflection(
    val sessionId: String,
    val intention: String? = null,
    val energy: FocusEnergy? = null,
    val mood: FocusReflectionMood? = null,
    val tag: String? = null,
)

/** One focus session joined with its local reflection, for the journal. */
data class FocusJournalEntry(
    val sessionId: String,
    val completedAtEpochMillis: Long,
    val completedEpochDay: Long,
    val durationMillis: Long,
    val intention: String?,
    val energy: FocusEnergy?,
    val mood: FocusReflectionMood?,
    val tag: String?,
) {
    val durationMinutes: Int get() = (durationMillis / 60_000L).toInt()
}
