package com.littlebridge.nudgey.feature.missions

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

enum class MissionId(
    val period: MissionPeriod,
    val target: Int,
    val rewardXp: Int,
    val manual: Boolean = false,
) {
    FOCUS_25(MissionPeriod.DAILY, target = 1, rewardXp = 50),
    SHORT_BREAK(MissionPeriod.DAILY, target = 1, rewardXp = 20, manual = true),
    SOCIAL_FREE(MissionPeriod.DAILY, target = 1, rewardXp = 30, manual = true),
    WEEKLY_SESSIONS(MissionPeriod.WEEKLY, target = 5, rewardXp = 150),
    WEEKLY_STREAK(MissionPeriod.WEEKLY, target = 3, rewardXp = 100),
    WEEKLY_FOCUS_TIME(MissionPeriod.WEEKLY, target = 120, rewardXp = 120),
    SEVEN_DAY_CHALLENGE(MissionPeriod.SPECIAL, target = 7, rewardXp = 500),
}

enum class MissionLevelStage {
    SEEDLING,
    GROWING,
    FLOURISHING,
    BLOOMING,
    ROOTED,
}

data class MissionProgress(
    val id: MissionId,
    val current: Int,
    val target: Int,
    val completed: Boolean,
    val canConfirm: Boolean,
)

data class MissionHistoryEntry(
    val id: MissionId,
    val completed: Boolean,
    val daysAgo: Long?,
    val isLastWeek: Boolean,
    val xp: Int,
)

data class MissionsUiState(
    val totalXp: Int = 0,
    val level: Int = 1,
    val levelStage: MissionLevelStage = MissionLevelStage.SEEDLING,
    val nextLevelXp: Int = 100,
    val dailyMissions: List<MissionProgress> = emptyList(),
    val weeklyMissions: List<MissionProgress> = emptyList(),
    val specialMissions: List<MissionProgress> = emptyList(),
    val completedHistory: List<MissionHistoryEntry> = emptyList(),
    val expiredHistory: List<MissionHistoryEntry> = emptyList(),
    val sessionsToday: Int = 0,
    val loaded: Boolean = false,
) {
    fun mission(id: MissionId): MissionProgress? =
        (dailyMissions + weeklyMissions + specialMissions).firstOrNull { it.id == id }

    val experienceProgress: Float
        get() = if (nextLevelXp <= 0) 0f else (totalXp.toFloat() / nextLevelXp).coerceIn(0f, 1f)
}
