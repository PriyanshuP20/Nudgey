package com.littlebridge.nudgey.feature.missions

import androidx.compose.runtime.Immutable

import com.littlebridge.nudgey.core.domain.content.RemoteMissionCopy

enum class MissionTab {
    DAILY,
    WEEKLY,
    SPECIAL,
    COMPLETED,
}

enum class MissionPeriod {
    DAILY,
    WEEKLY,
    SPECIAL,
}

/**
 * Built-in mission rules. The *definitions* shown in the UI come from the
 * server (task_13); this enum only provides the known progress rules and the
 * bundled fallback catalog. Server-only missions are supported when `manual`.
 */
enum class MissionId(
    val period: MissionPeriod,
    val target: Int,
    val rewardXp: Int,
    val manual: Boolean = false,
) {
    FOCUS_25(MissionPeriod.DAILY, target = 1, rewardXp = 50),
    SHORT_BREAK(MissionPeriod.DAILY, target = 1, rewardXp = 0, manual = true),
    SOCIAL_FREE(MissionPeriod.DAILY, target = 1, rewardXp = 0, manual = true),
    WEEKLY_SESSIONS(MissionPeriod.WEEKLY, target = 3, rewardXp = 150),
    WEEKLY_STREAK(MissionPeriod.WEEKLY, target = 3, rewardXp = 100),
    WEEKLY_FOCUS_TIME(MissionPeriod.WEEKLY, target = 120, rewardXp = 120),
    SEVEN_DAY_CHALLENGE(MissionPeriod.SPECIAL, target = 7, rewardXp = 500),
}

internal fun effectiveMissionTarget(rule: MissionId?, remoteTarget: Int): Int =
    if (rule == MissionId.WEEKLY_SESSIONS) {
        MissionCatalog.WEEKLY_SESSION_TARGET
    } else {
        remoteTarget.coerceAtLeast(1)
    }

internal fun effectiveMissionRewardXp(manual: Boolean, remoteRewardXp: Int): Int =
    if (manual) 0 else remoteRewardXp.coerceAtLeast(0)

/** One mission as rendered and evaluated. */
data class MissionDefinition(
    /** Canonical id used for claims/routes; known ids keep the legacy enum name. */
    val id: String,
    /** Progress rule; null for server-only missions (manual confirmation only). */
    val rule: MissionId?,
    val period: MissionPeriod,
    val target: Int,
    val rewardXp: Int,
    val manual: Boolean,
    val sortKey: Int,
    /** Server copy (English-first) for ids the app does not ship. */
    val copy: RemoteMissionCopy? = null,
)

object MissionCatalog {
    const val WEEKLY_SESSION_TARGET = 3

    /** Bundled fallback: the seven shipped missions in their original order. */
    val bundled: List<MissionDefinition> = MissionId.entries.mapIndexed { index, id ->
        MissionDefinition(
            id = id.name,
            rule = id,
            period = id.period,
            target = id.target,
            rewardXp = id.rewardXp,
            manual = id.manual,
            sortKey = index + 1,
        )
    }
}

enum class MissionLevelStage {
    SEEDLING,
    GROWING,
    FLOURISHING,
    BLOOMING,
    ROOTED,
}

data class MissionProgress(
    val definition: MissionDefinition,
    val current: Int,
    val completed: Boolean,
    val canConfirm: Boolean,
) {
    val id: String get() = definition.id
    val target: Int get() = definition.target
    val rewardXp: Int get() = definition.rewardXp
}

data class MissionHistoryEntry(
    val definition: MissionDefinition,
    val completed: Boolean,
    val daysAgo: Long?,
    val isLastWeek: Boolean,
) {
    val id: String get() = definition.id
    val xp: Int get() = definition.rewardXp
}

@Immutable
data class MissionsUiState(
    val totalXp: Int = 0,
    val level: Int = 1,
    val levelStage: MissionLevelStage = MissionLevelStage.SEEDLING,
    val nextLevelXp: Int = 100,
    /** Lifetime XP at which the current level began; 0 on the first level. */
    val levelStartXp: Int = 0,
    val dailyMissions: List<MissionProgress> = emptyList(),
    val weeklyMissions: List<MissionProgress> = emptyList(),
    val specialMissions: List<MissionProgress> = emptyList(),
    val completedHistory: List<MissionHistoryEntry> = emptyList(),
    val expiredHistory: List<MissionHistoryEntry> = emptyList(),
    val sessionsToday: Int = 0,
    /** Monday..Sunday presence for the current week, from real focus sessions. */
    val weeklyFocusDays: List<Boolean> = emptyList(),
    /** 0 = Monday ... 6 = Sunday for the current day. */
    val todayWeekIndex: Int = 0,
    val loaded: Boolean = false,
    /** True while a user-triggered refresh is in flight. */
    val refreshing: Boolean = false,
    /** True when the last mission refresh failed; mission rules stay unchanged. */
    val error: Boolean = false,
) {
    fun mission(id: String?): MissionProgress? =
        (dailyMissions + weeklyMissions + specialMissions).firstOrNull { it.id == id }

    /** XP earned inside the current level, never negative. */
    val levelXp: Int
        get() = (totalXp - levelStartXp).coerceAtLeast(0)

    /** Total XP the current level spans; zero at the top level. */
    val levelXpSpan: Int
        get() = (nextLevelXp - levelStartXp).coerceAtLeast(0)

    val isMaxLevel: Boolean
        get() = levelXpSpan <= 0

    /** Progress inside the current level, matching the within-level XP numbers. */
    val experienceProgress: Float
        get() = if (isMaxLevel) 1f else (levelXp.toFloat() / levelXpSpan).coerceIn(0f, 1f)
}

/** One reward beat: summed XP for missions that completed together, plus a level-up. */
@Immutable
data class MissionReward(
    val xp: Int,
    val levelUp: Int? = null,
)

/**
 * Builds the single reward for one state emission. Several missions completing
 * together collapse to one summed beat; a level-up is carried with it.
 */
internal fun missionRewardFor(
    newlyCompleted: List<MissionProgress>,
    previousLevel: Int,
    currentLevel: Int,
): MissionReward? {
    if (newlyCompleted.isEmpty()) return null
    val xp = newlyCompleted.sumOf { it.rewardXp }
    val levelUp = currentLevel.takeIf { it > previousLevel }
    if (xp <= 0 && levelUp == null) return null
    return MissionReward(xp = xp, levelUp = levelUp)
}