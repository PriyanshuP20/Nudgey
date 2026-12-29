package com.littlebridge.nudgey.feature.missions

import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession

/** The concrete thing the primary mission button should do. */
internal enum class MissionActionKind {
    START_FOCUS,
    START_BREAK,
    OPEN_APP_LIMITS,
    CONFIRM,
    COMPLETED,
    UNAVAILABLE,
}

internal enum class MissionUnavailableReason {
    NEEDS_FOCUS,
}

internal sealed interface MissionAction {
    val missionId: String
    val kind: MissionActionKind

    data class StartFocus(override val missionId: String) : MissionAction {
        override val kind: MissionActionKind = MissionActionKind.START_FOCUS
    }

    data class StartBreak(override val missionId: String) : MissionAction {
        override val kind: MissionActionKind = MissionActionKind.START_BREAK
    }

    data class OpenAppLimits(override val missionId: String) : MissionAction {
        override val kind: MissionActionKind = MissionActionKind.OPEN_APP_LIMITS
    }

    data class Confirm(override val missionId: String) : MissionAction {
        override val kind: MissionActionKind = MissionActionKind.CONFIRM
    }

    data class Unavailable(
        override val missionId: String,
        val reason: MissionUnavailableReason,
    ) : MissionAction {
        override val kind: MissionActionKind = MissionActionKind.UNAVAILABLE
    }

    data class Completed(override val missionId: String) : MissionAction {
        override val kind: MissionActionKind = MissionActionKind.COMPLETED
    }
}

/**
 * Primary and optional confirmation actions for one mission. Manual habits use
 * the real habit action first (start a break / open App Limits); confirmation
 * becomes a secondary action only when the authoritative [MissionProgress]
 * says it is eligible.
 */
internal data class MissionActionSet(
    val primary: MissionAction,
    val confirm: MissionAction? = null,
)

internal fun missionActionSet(mission: MissionProgress): MissionActionSet {
    if (mission.completed) {
        return MissionActionSet(MissionAction.Completed(mission.id))
    }
    val rule = mission.definition.rule
    val primary = when (rule) {
        MissionId.FOCUS_25,
        MissionId.WEEKLY_SESSIONS,
        MissionId.WEEKLY_STREAK,
        MissionId.WEEKLY_FOCUS_TIME,
        MissionId.SEVEN_DAY_CHALLENGE,
        -> MissionAction.StartFocus(mission.id)

        MissionId.SHORT_BREAK -> MissionAction.StartBreak(mission.id)
        MissionId.SOCIAL_FREE -> MissionAction.OpenAppLimits(mission.id)

        // Server-only manual missions have no client rule; confirmation is
        // their only authoritative action.
        null -> if (mission.canConfirm) {
            MissionAction.Confirm(mission.id)
        } else {
            MissionAction.Unavailable(mission.id, MissionUnavailableReason.NEEDS_FOCUS)
        }
    }
    val secondaryConfirm = if (
        mission.definition.manual &&
        mission.canConfirm &&
        (rule == MissionId.SHORT_BREAK || rule == MissionId.SOCIAL_FREE)
    ) {
        MissionAction.Confirm(mission.id)
    } else {
        null
    }
    return MissionActionSet(primary = primary, confirm = secondaryConfirm)
}

/**
 * Picks the one daily mission worth surfacing. Quick confirmations win because
 * the user can finish them now; otherwise the focus habit leads, followed by
 * the reset habits. Completed missions are never featured.
 */
internal fun featuredDailyMission(missions: List<MissionProgress>): MissionProgress? =
    missions
        .asSequence()
        .filter { !it.completed }
        .sortedWith(
            compareByDescending<MissionProgress> { it.canConfirm }
                .thenBy { featuredPriority(it) }
                .thenBy { it.definition.sortKey },
        )
        .firstOrNull()

private fun featuredPriority(mission: MissionProgress): Int = when (mission.definition.rule) {
    MissionId.FOCUS_25 -> 0
    MissionId.SHORT_BREAK -> 1
    MissionId.SOCIAL_FREE -> 2
    null -> 3
    else -> 4
}

/** Remaining rows never duplicate the featured mission. */
internal fun remainingDailyMissions(
    missions: List<MissionProgress>,
    featured: MissionProgress?,
): List<MissionProgress> = missions.filter { it.id != featured?.id }

/** XP actually attached to completed daily missions, never invented. */
internal fun dailyMissionXp(missions: List<MissionProgress>): Int =
    missions.filter { it.completed }.sumOf { it.rewardXp }

/** Monday..Sunday presence from real completed sessions. */
internal fun weeklyFocusDayPresence(
    sessions: List<CompletedFocusSession>,
    weekStartEpochDay: Long,
): List<Boolean> = (0..6).map { offset ->
    sessions.any { it.completedEpochDay == weekStartEpochDay + offset }
}

/**
 * The closest unfinished weekly mission, for the compact weekly preview. Uses
 * real progress only; completed missions and the lowest remaining fraction win.
 */
internal fun nextWeeklyMission(missions: List<MissionProgress>): MissionProgress? =
    missions
        .asSequence()
        .filter { !it.completed }
        .maxWithOrNull(
            compareBy<MissionProgress> {
                if (it.target <= 0) 0f else it.current.toFloat() / it.target
            }.thenByDescending { -it.definition.sortKey },
        )
