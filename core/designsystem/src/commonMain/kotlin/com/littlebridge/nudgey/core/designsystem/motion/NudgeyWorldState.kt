package com.littlebridge.nudgey.core.designsystem.motion

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.littlebridge.nudgey.core.designsystem.theme.ThemeId

/**
 * Read-only snapshot of the user's journey, exposed to the visual layer.
 *
 * This is an *integration boundary*, not a progression model: every field is
 * copied from data the app already owns (focus history, streak, ecosystem
 * stage, theme). It never computes XP, unlocks stages or writes anything back.
 * A later release can let the environment read [presence] to grow or calm the
 * world without touching business rules.
 */
@Immutable
data class NudgeyWorldState(
    val themeId: ThemeId? = null,
    val sessionsToday: Int = 0,
    val sessionsThisWeek: Int = 0,
    val streakDays: Int = 0,
    /** Existing ecosystem stage ordinal, if the current surface knows it. */
    val stageOrdinal: Int? = null,
) {
    /** Presentational 0..1 presence derived from existing progress only. */
    val presence: Float get() = worldPresence(sessionsToday, streakDays, stageOrdinal)
}

/**
 * Blends existing progress signals into one 0..1 value for environmental
 * intensity. Weights sum to 1; each input is capped at its existing natural
 * maximum so the value is stable and never invents progress.
 */
fun worldPresence(
    sessionsToday: Int,
    streakDays: Int,
    stageOrdinal: Int?,
): Float {
    val daily = sessionsToday.coerceIn(0, DAILY_SESSION_CAP) / DAILY_SESSION_CAP.toFloat()
    val streak = streakDays.coerceIn(0, STREAK_DAY_CAP) / STREAK_DAY_CAP.toFloat()
    val stage = (stageOrdinal ?: 0).coerceIn(0, STAGE_CAP) / STAGE_CAP.toFloat()
    return (daily * 0.5f + streak * 0.3f + stage * 0.2f).coerceIn(0f, 1f)
}

private const val DAILY_SESSION_CAP = 3
private const val STREAK_DAY_CAP = 30
private const val STAGE_CAP = 5

/** Provided once at the app root from existing repositories; safe to leave default. */
val LocalNudgeyWorldState = staticCompositionLocalOf { NudgeyWorldState() }
