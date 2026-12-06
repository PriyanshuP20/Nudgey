package com.littlebridge.nudgey.feature.missions

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.HourglassBottom
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.littlebridge.nudgey.core.designsystem.theme.WarmAmber
import com.littlebridge.nudgey.core.designsystem.theme.ThemeId
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themeMotif
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

internal enum class MissionStepIcon {
    START,
    TIMER,
    CHECK,
}

internal data class MissionStep(
    val icon: MissionStepIcon,
    val title: String,
    val description: String,
)

internal data class MissionVisual(
    val icon: ImageVector,
    val tint: Color,
    val container: Color,
)

@Composable
internal fun missionVisual(definition: MissionDefinition): MissionVisual {
    val theme = nudgeyTheme()
    val palette = theme.palette
    val neutral = theme.id.isNeutral
    return when (definition.rule) {
        MissionId.FOCUS_25 -> MissionVisual(
            icon = themeMotif(Icons.Outlined.Eco, Icons.Outlined.Waves),
            tint = palette.accentInk,
            container = palette.accentInk.copy(alpha = 0.16f),
        )
        MissionId.SHORT_BREAK -> MissionVisual(
            icon = themeMotif(Icons.Outlined.Spa, Icons.Outlined.WaterDrop),
            tint = if (neutral) palette.accentSecondary else WarmAmber,
            container = (if (neutral) palette.accentSecondary else WarmAmber).copy(alpha = 0.18f),
        )
        MissionId.SOCIAL_FREE -> MissionVisual(
            icon = Icons.Outlined.MenuBook,
            tint = palette.accentInk,
            container = palette.accentInk.copy(alpha = 0.16f),
        )
        MissionId.WEEKLY_SESSIONS -> MissionVisual(
            icon = Icons.Outlined.TrackChanges,
            tint = palette.accentInk,
            container = palette.accentInk.copy(alpha = 0.16f),
        )
        MissionId.WEEKLY_STREAK -> MissionVisual(
            icon = Icons.Outlined.LocalFireDepartment,
            tint = palette.danger,
            container = palette.danger.copy(alpha = 0.16f),
        )
        MissionId.WEEKLY_FOCUS_TIME -> MissionVisual(
            icon = Icons.Outlined.HourglassBottom,
            tint = palette.accentInk,
            container = palette.accentInk.copy(alpha = 0.16f),
        )
        MissionId.SEVEN_DAY_CHALLENGE -> MissionVisual(
            icon = Icons.Outlined.Star,
            tint = if (neutral) palette.accentSecondary else WarmAmber,
            container = (if (neutral) palette.accentSecondary else WarmAmber).copy(alpha = 0.18f),
        )
        null -> MissionVisual(
            icon = themeMotif(Icons.Outlined.Eco, Icons.Outlined.Waves),
            tint = palette.accent,
            container = palette.accent.copy(alpha = 0.16f),
        )
    }
}

@Composable
internal fun missionTitle(definition: MissionDefinition): String {
    val rule = definition.rule
    if (rule == null) return definition.copy?.title ?: definition.id
    return when (rule) {
    MissionId.FOCUS_25 -> stringResource(Res.string.mission_focus_title)
    MissionId.SHORT_BREAK -> stringResource(Res.string.mission_break_title)
    MissionId.SOCIAL_FREE -> stringResource(Res.string.mission_social_title)
    MissionId.WEEKLY_SESSIONS -> stringResource(Res.string.mission_weekly_sessions_title)
    MissionId.WEEKLY_STREAK -> stringResource(Res.string.mission_weekly_streak_title)
    MissionId.WEEKLY_FOCUS_TIME -> stringResource(Res.string.mission_weekly_time_title)
    MissionId.SEVEN_DAY_CHALLENGE -> stringResource(Res.string.mission_special_title)
    }
}


@Composable
internal fun missionDescription(definition: MissionDefinition): String {
    val rule = definition.rule
    if (rule == null) return definition.copy?.description ?: definition.id
    return when (rule) {
    MissionId.FOCUS_25 -> stringResource(Res.string.mission_focus_desc)
    MissionId.SHORT_BREAK -> stringResource(Res.string.mission_break_desc)
    MissionId.SOCIAL_FREE -> stringResource(Res.string.mission_social_desc)
    MissionId.WEEKLY_SESSIONS -> stringResource(Res.string.mission_weekly_sessions_desc)
    MissionId.WEEKLY_STREAK -> stringResource(Res.string.mission_weekly_streak_desc)
    MissionId.WEEKLY_FOCUS_TIME -> stringResource(Res.string.mission_weekly_time_desc)
    MissionId.SEVEN_DAY_CHALLENGE -> stringResource(Res.string.mission_special_desc)
    }
}


@Composable
internal fun missionWhy(definition: MissionDefinition): String {
    val rule = definition.rule
    if (rule == null) return definition.copy?.description ?: definition.id
    return when (rule) {
    MissionId.FOCUS_25 -> stringResource(Res.string.mission_focus_why)
    MissionId.SHORT_BREAK -> stringResource(Res.string.mission_break_why)
    MissionId.SOCIAL_FREE -> stringResource(Res.string.mission_social_why)
    MissionId.WEEKLY_SESSIONS -> stringResource(Res.string.mission_weekly_sessions_why)
    MissionId.WEEKLY_STREAK -> stringResource(Res.string.mission_weekly_streak_why)
    MissionId.WEEKLY_FOCUS_TIME -> stringResource(Res.string.mission_weekly_time_why)
    MissionId.SEVEN_DAY_CHALLENGE -> stringResource(Res.string.mission_special_why)
    }
}


@Composable
private fun weeklyFocusSteps(
    targetTitle: org.jetbrains.compose.resources.StringResource,
    targetDescription: org.jetbrains.compose.resources.StringResource,
): List<MissionStep> = listOf(
    MissionStep(
        icon = MissionStepIcon.START,
        title = stringResource(Res.string.mission_weekly_start_title),
        description = stringResource(Res.string.mission_weekly_start_desc),
    ),
    MissionStep(
        icon = MissionStepIcon.TIMER,
        title = stringResource(targetTitle),
        description = stringResource(targetDescription),
    ),
    MissionStep(
        icon = MissionStepIcon.CHECK,
        title = stringResource(Res.string.mission_auto_step_title),
        description = stringResource(Res.string.mission_auto_step_desc),
    ),
)

@Composable
internal fun missionSteps(definition: MissionDefinition): List<MissionStep> {
    if (definition.rule == null) return emptyList()
    if (definition.rule == MissionId.FOCUS_25) {
        return listOf(
            MissionStep(
                icon = MissionStepIcon.START,
                title = stringResource(Res.string.mission_focus_step1_title),
                description = stringResource(Res.string.mission_focus_step1_desc),
            ),
            MissionStep(
                icon = MissionStepIcon.TIMER,
                title = stringResource(Res.string.mission_focus_step2_title),
                description = stringResource(Res.string.mission_focus_step2_desc),
            ),
            MissionStep(
                icon = MissionStepIcon.CHECK,
                title = stringResource(Res.string.mission_focus_step3_title),
                description = stringResource(Res.string.mission_focus_step3_desc),
            ),
        )
    }
    if (definition.rule == MissionId.SHORT_BREAK) {
        return listOf(
            MissionStep(
                icon = MissionStepIcon.START,
                title = stringResource(Res.string.mission_break_step1_title),
                description = stringResource(Res.string.mission_break_step1_desc),
            ),
            MissionStep(
                icon = MissionStepIcon.TIMER,
                title = stringResource(Res.string.mission_break_step2_title),
                description = stringResource(Res.string.mission_break_step2_desc),
            ),
            MissionStep(
                icon = MissionStepIcon.CHECK,
                title = stringResource(Res.string.mission_break_step3_title),
                description = stringResource(Res.string.mission_break_step3_desc),
            ),
        )
    }
    if (definition.rule == MissionId.SOCIAL_FREE) {
        return listOf(
            MissionStep(
                icon = MissionStepIcon.START,
                title = stringResource(Res.string.mission_social_step1_title),
                description = stringResource(Res.string.mission_social_step1_desc),
            ),
            MissionStep(
                icon = MissionStepIcon.TIMER,
                title = stringResource(Res.string.mission_social_step2_title),
                description = stringResource(Res.string.mission_social_step2_desc),
            ),
            MissionStep(
                icon = MissionStepIcon.CHECK,
                title = stringResource(Res.string.mission_social_step3_title),
                description = stringResource(Res.string.mission_social_step3_desc),
            ),
        )
    }
    if (definition.rule == MissionId.WEEKLY_SESSIONS) {
        return weeklyFocusSteps(
            targetTitle = Res.string.mission_weekly_sessions_step_title,
            targetDescription = Res.string.mission_weekly_sessions_step_desc,
        )
    }
    if (definition.rule == MissionId.WEEKLY_FOCUS_TIME) {
        return weeklyFocusSteps(
            targetTitle = Res.string.mission_weekly_time_step_title,
            targetDescription = Res.string.mission_weekly_time_step_desc,
        )
    }
    if (definition.rule == MissionId.WEEKLY_STREAK) {
        return listOf(
            MissionStep(
                icon = MissionStepIcon.START,
                title = stringResource(Res.string.mission_weekly_streak_step_title),
                description = stringResource(Res.string.mission_weekly_streak_step_desc),
            ),
            MissionStep(
                icon = MissionStepIcon.TIMER,
                title = stringResource(Res.string.mission_weekly_streak_return_title),
                description = stringResource(Res.string.mission_weekly_streak_return_desc),
            ),
            MissionStep(
                icon = MissionStepIcon.CHECK,
                title = stringResource(Res.string.mission_auto_step_title),
                description = stringResource(Res.string.mission_auto_step_desc),
            ),
        )
    }
    if (definition.rule == MissionId.SEVEN_DAY_CHALLENGE) {
        return listOf(
            MissionStep(
                icon = MissionStepIcon.START,
                title = stringResource(Res.string.mission_weekly_start_title),
                description = stringResource(Res.string.mission_weekly_start_desc),
            ),
            MissionStep(
                icon = MissionStepIcon.TIMER,
                title = stringResource(Res.string.mission_special_step_title),
                description = stringResource(Res.string.mission_special_step_desc),
            ),
            MissionStep(
                icon = MissionStepIcon.CHECK,
                title = stringResource(Res.string.mission_special_final_title),
                description = stringResource(Res.string.mission_special_final_desc),
            ),
        )
    }
    return listOf(
        MissionStep(
            icon = MissionStepIcon.START,
            title = stringResource(Res.string.mission_generic_step1_title),
            description = stringResource(Res.string.mission_generic_step1_desc),
        ),
        MissionStep(
            icon = MissionStepIcon.TIMER,
            title = stringResource(Res.string.mission_generic_step2_title),
            description = stringResource(Res.string.mission_generic_step2_desc),
        ),
        MissionStep(
            icon = MissionStepIcon.CHECK,
            title = stringResource(Res.string.mission_generic_step3_title),
            description = stringResource(Res.string.mission_generic_step3_desc),
        ),
    )
}

@Composable
internal fun missionConfirmLabel(definition: MissionDefinition): String = when (definition.rule) {
    MissionId.SHORT_BREAK -> stringResource(Res.string.missions_confirm_break)
    MissionId.SOCIAL_FREE -> stringResource(Res.string.missions_confirm_social)
    else -> stringResource(Res.string.missions_mark_done)
}

@Composable
internal fun missionPeriodLabel(period: MissionPeriod): String = when (period) {
    MissionPeriod.DAILY -> stringResource(Res.string.missions_period_daily)
    MissionPeriod.WEEKLY -> stringResource(Res.string.missions_period_weekly)
    MissionPeriod.SPECIAL -> stringResource(Res.string.missions_period_special)
}

@Composable
internal fun missionLevelStageLabel(stage: MissionLevelStage): String {
    val id = nudgeyTheme().id
    if (id.isOcean) {
        return when (stage) {
            MissionLevelStage.SEEDLING -> stringResource(Res.string.progress_garden_stage_coral)
            MissionLevelStage.GROWING -> stringResource(Res.string.progress_garden_stage_jellyfish)
            MissionLevelStage.FLOURISHING -> stringResource(Res.string.progress_garden_stage_manta)
            MissionLevelStage.BLOOMING, MissionLevelStage.ROOTED ->
                stringResource(Res.string.progress_garden_stage_turtle)
        }
    }
    if (id.isFire) {
        return when (stage) {
            MissionLevelStage.SEEDLING -> stringResource(Res.string.progress_ember_stage_spark)
            MissionLevelStage.GROWING -> stringResource(Res.string.progress_ember_stage_flame)
            MissionLevelStage.FLOURISHING -> stringResource(Res.string.progress_ember_stage_blaze)
            MissionLevelStage.BLOOMING, MissionLevelStage.ROOTED ->
                stringResource(Res.string.progress_ember_stage_everlasting)
        }
    }
    if (id.isNeutral) {
        return when (stage) {
            MissionLevelStage.SEEDLING -> stringResource(Res.string.progress_light_stage_starter)
            MissionLevelStage.GROWING -> stringResource(Res.string.progress_light_stage_building)
            MissionLevelStage.FLOURISHING -> stringResource(Res.string.progress_light_stage_steady)
            MissionLevelStage.BLOOMING -> stringResource(Res.string.progress_light_stage_focused)
            MissionLevelStage.ROOTED -> stringResource(Res.string.progress_light_stage_consistent)
        }
    }
    return when (stage) {
        MissionLevelStage.SEEDLING -> stringResource(Res.string.profile_tree_stage_seedling)
        MissionLevelStage.GROWING -> stringResource(Res.string.profile_tree_stage_growing)
        MissionLevelStage.FLOURISHING -> stringResource(Res.string.profile_tree_stage_flourishing)
        MissionLevelStage.BLOOMING -> stringResource(Res.string.profile_tree_stage_blooming)
        MissionLevelStage.ROOTED -> stringResource(Res.string.profile_tree_stage_rooted)
    }
}

@Composable
internal fun missionHistoryCycleLabel(entry: MissionHistoryEntry): String = when {
    entry.isLastWeek -> stringResource(Res.string.missions_last_week)
    entry.daysAgo == null || entry.daysAgo <= 0L -> stringResource(Res.string.profile_history_today)
    entry.daysAgo == 1L -> stringResource(Res.string.profile_history_yesterday)
    else -> pluralStringResource(
        Res.plurals.profile_history_days_ago,
        entry.daysAgo.toInt(),
        entry.daysAgo.toInt(),
    )
}
