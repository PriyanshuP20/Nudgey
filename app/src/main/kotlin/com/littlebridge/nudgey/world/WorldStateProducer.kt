package com.littlebridge.nudgey.world

import com.littlebridge.nudgey.core.designsystem.motion.NudgeyWorldState
import com.littlebridge.nudgey.core.designsystem.theme.ThemeId

/**
 * Builds the read-only [NudgeyWorldState] snapshot provided at the app root.
 *
 * Pure mapping only: negative counters (which the repositories never emit, but
 * a caller could) clamp to 0, every other value passes through unchanged.
 */
fun worldStateFor(
    sessionsToday: Int,
    sessionsThisWeek: Int,
    streakDays: Int,
    stageOrdinal: Int?,
    themeId: ThemeId?,
): NudgeyWorldState = NudgeyWorldState(
    themeId = themeId,
    sessionsToday = sessionsToday.coerceAtLeast(0),
    sessionsThisWeek = sessionsThisWeek.coerceAtLeast(0),
    streakDays = streakDays.coerceAtLeast(0),
    stageOrdinal = stageOrdinal?.coerceAtLeast(0),
)

/** Sessions per ecosystem level in Progress (`SESSIONS_PER_TREE_LEVEL`). */
private const val SESSIONS_PER_ECOSYSTEM_LEVEL = 20

/** Ordinal of the final stage (ROOTED) in Progress (`ProgressTreeStage`). */
private const val MAX_ECOSYSTEM_STAGE_ORDINAL = 4

/**
 * Ecosystem stage ordinal (0 = SEEDLING … 4 = ROOTED) for [totalSessions]
 * completed focus sessions.
 *
 * Mirrors the derivation Progress already uses: `gardenProgressFor` completes
 * a level every [SESSIONS_PER_ECOSYSTEM_LEVEL] sessions and a completed level
 * stays on screen until the next session (so 20 sessions is still stage 0,
 * 21 is stage 1), then `treeStage` maps level <= 1 to SEEDLING, 2 to GROWING,
 * 3 to FLOURISHING, 4 to BLOOMING and >= 5 to ROOTED. `ProgressTreeStage` is
 * internal to the progress feature, so the ordinal is replicated here from
 * the same repository data (`FocusRepository.observeCompletedSessions()`)
 * instead of adding a cross-module dependency. Keep the two in sync.
 */
fun ecosystemStageOrdinal(totalSessions: Int): Int {
    val clamped = totalSessions.coerceAtLeast(0)
    if (clamped == 0) return 0
    return ((clamped - 1) / SESSIONS_PER_ECOSYSTEM_LEVEL)
        .coerceAtMost(MAX_ECOSYSTEM_STAGE_ORDINAL)
}
