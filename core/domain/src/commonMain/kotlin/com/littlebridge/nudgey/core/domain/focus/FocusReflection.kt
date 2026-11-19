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
)
