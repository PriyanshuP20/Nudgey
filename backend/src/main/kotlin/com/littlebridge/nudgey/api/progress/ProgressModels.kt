package com.littlebridge.nudgey.api.progress

import kotlinx.serialization.Serializable

@Serializable
data class FocusProgress(
    val sessionsToday: Int,
    val minutesToday: Int,
    val streakDays: Int,
)

@Serializable
data class ActivityProgress(
    val completedToday: Int,
    val streakDays: Int,
)

@Serializable
data class WeeklyProgress(
    val sessions: Int,
    val focusMinutes: Int,
)

@Serializable
data class MissionProgressResponse(
    val missionId: String,
    val periodKey: String,
    val current: Int,
    val target: Int,
    val completed: Boolean,
)

@Serializable
data class ProgressResponse(
    val timezone: String,
    val epochDay: Int,
    val weeklyPeriodKey: String,
    val focus: FocusProgress,
    val activity: ActivityProgress,
    val weekly: WeeklyProgress,
    val missions: List<MissionProgressResponse>,
)
