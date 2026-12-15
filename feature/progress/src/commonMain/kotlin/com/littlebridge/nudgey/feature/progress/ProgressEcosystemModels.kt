package com.littlebridge.nudgey.feature.progress

import androidx.compose.runtime.Immutable
import com.littlebridge.nudgey.core.designsystem.theme.ThemeId
import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.progress_ecosystem_reef_stage_coral_desc
import com.littlebridge.nudgey.localization.progress_ecosystem_reef_stage_jellyfish_desc
import com.littlebridge.nudgey.localization.progress_ecosystem_reef_stage_manta_desc
import com.littlebridge.nudgey.localization.progress_ecosystem_reef_stage_rooted_desc
import com.littlebridge.nudgey.localization.progress_ecosystem_reef_stage_turtle_desc
import com.littlebridge.nudgey.localization.progress_ecosystem_stage_blooming_desc
import com.littlebridge.nudgey.localization.progress_ecosystem_stage_flourishing_desc
import com.littlebridge.nudgey.localization.progress_ecosystem_stage_growing_desc
import com.littlebridge.nudgey.localization.progress_ecosystem_stage_rooted_desc
import com.littlebridge.nudgey.localization.progress_ecosystem_stage_seedling_desc
import org.jetbrains.compose.resources.StringResource

/** The living world shown on the new Progress screen. */
internal enum class EcosystemVariant { GROVE, REEF }

internal fun ecosystemVariantFor(themeId: ThemeId): EcosystemVariant? = when (themeId) {
    ThemeId.FOREST -> EcosystemVariant.GROVE
    ThemeId.OCEAN, ThemeId.OCEAN_LIGHT -> EcosystemVariant.REEF
    ThemeId.FIRE,
    ThemeId.LIGHT,
    ThemeId.DARK,
    ThemeId.DARK_PLAIN,
    -> null
}

/** The next existing [ProgressTreeStage], or null at the final stage. */
internal fun nextEcosystemStage(stage: ProgressTreeStage): ProgressTreeStage? =
    ProgressTreeStage.entries.getOrNull(stage.ordinal + 1)

/** Sessions left in the current 20-session stage; never negative. */
internal fun sessionsUntilNextStage(sessions: Int, target: Int): Int =
    (target - sessions).coerceAtLeast(0)

/**
 * The stage to celebrate now, or null. A null [lastCelebrated] is adoption of
 * the screen by an existing user, not a fresh unlock, so it never celebrates
 * retroactively.
 */
internal fun newlyEarnedEcosystemStage(lastCelebrated: Int?, current: Int): Int? =
    if (lastCelebrated != null && current > lastCelebrated) current else null

/** Which growth moment Progress shows on entry, if any. */
internal enum class GrowthMoment {
    /** A real stage-up: the transformation celebration, arrival or not. */
    STAGE_UP,

    /** A completed session landed with no stage change: arrival copy only. */
    SESSION_ARRIVAL,

    /** Nothing to show. */
    NONE,
}

/**
 * Pure entry decision: a stage-up always wins over a pending arrival, so
 * transformation copy is claimed only for a real stage-up; a pending arrival
 * without one is a plain session landing.
 */
internal fun growthMoment(earnedStageUp: Boolean, pendingArrival: Boolean): GrowthMoment = when {
    earnedStageUp -> GrowthMoment.STAGE_UP
    pendingArrival -> GrowthMoment.SESSION_ARRIVAL
    else -> GrowthMoment.NONE
}

/**
 * The growth word for a stage transition, one per [ProgressTreeStage] stage
 * in order. Kept 1:1 with the stage ordinals. The previous → current stage
 * transition in `growthAnnouncement` uses the true predecessor supplied by
 * the caller (see [growthAnnouncementPreviousStageOrdinal]), not the
 * earned stage alone.
 */
internal enum class AnnouncementVerb(val stageOrdinal: Int) {
    PLANTED(0),
    GROWN(1),
    FLOURISHED(2),
    BLOOMED(3),
    ROOTED(4),
}

/**
 * Pure stage-ordinal → [AnnouncementVerb] mapping; out-of-range ordinals
 * clamp to the first/last verb instead of failing.
 */
internal fun growthAnnouncementVerb(stageOrdinal: Int): AnnouncementVerb =
    AnnouncementVerb.entries[stageOrdinal.coerceIn(AnnouncementVerb.entries.indices)]

/**
 * The true predecessor stage to announce for an earned stage: the stage
 * the user last celebrated ([previousStageOrdinal]), which may sit more
 * than one step behind after a multi-stage jump. Null when there is no
 * true predecessor to announce — none supplied, out of range, or not
 * before the (clamped) current stage — so the announcement never invents
 * a previous stage. The single-step case is unchanged: the predecessor is
 * exactly the last celebrated stage.
 */
internal fun growthAnnouncementPreviousStageOrdinal(
    previousStageOrdinal: Int?,
    stageOrdinal: Int,
): Int? {
    val current = growthAnnouncementVerb(stageOrdinal).stageOrdinal
    val previous = previousStageOrdinal ?: return null
    return previous.takeIf { it in ProgressTreeStage.entries.indices && it < current }
}

internal fun ecosystemStageDescriptionRes(
    variant: EcosystemVariant,
    stage: ProgressTreeStage,
): StringResource = when (variant) {
    EcosystemVariant.GROVE -> when (stage) {
        ProgressTreeStage.SEEDLING -> Res.string.progress_ecosystem_stage_seedling_desc
        ProgressTreeStage.GROWING -> Res.string.progress_ecosystem_stage_growing_desc
        ProgressTreeStage.FLOURISHING -> Res.string.progress_ecosystem_stage_flourishing_desc
        ProgressTreeStage.BLOOMING -> Res.string.progress_ecosystem_stage_blooming_desc
        ProgressTreeStage.ROOTED -> Res.string.progress_ecosystem_stage_rooted_desc
    }
    EcosystemVariant.REEF -> when (stage) {
        ProgressTreeStage.SEEDLING -> Res.string.progress_ecosystem_reef_stage_coral_desc
        ProgressTreeStage.GROWING -> Res.string.progress_ecosystem_reef_stage_jellyfish_desc
        ProgressTreeStage.FLOURISHING -> Res.string.progress_ecosystem_reef_stage_manta_desc
        ProgressTreeStage.BLOOMING -> Res.string.progress_ecosystem_reef_stage_turtle_desc
        ProgressTreeStage.ROOTED -> Res.string.progress_ecosystem_reef_stage_rooted_desc
    }
}

@Immutable
internal data class WeeklyReflection(
    val sessions: Int,
    val activeDays: Int,
    val focusMinutes: Int,
    val previousSessions: Int,
)

/** Real weekly data for the reflection card; null when the week is empty. */
internal fun weeklyReflectionFor(
    current: List<CompletedFocusSession>,
    previous: List<CompletedFocusSession>,
): WeeklyReflection? {
    if (current.isEmpty()) return null
    return WeeklyReflection(
        sessions = current.size,
        activeDays = current.mapTo(hashSetOf()) { it.completedEpochDay }.size,
        focusMinutes = (current.sumOf { it.durationMillis } / 60_000L).toInt(),
        previousSessions = previous.size,
    )
}
