package com.littlebridge.nudgey.core.designsystem.theme

import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.activity_growth_line
import com.littlebridge.nudgey.localization.focus_break_body
import com.littlebridge.nudgey.localization.focus_break_eyebrow
import com.littlebridge.nudgey.localization.focus_break_title_long
import com.littlebridge.nudgey.localization.focus_break_title_short
import com.littlebridge.nudgey.localization.focus_settings_ambient_desc
import com.littlebridge.nudgey.localization.progress_focus_tree
import com.littlebridge.nudgey.localization.progress_focus_tree_desc
import com.littlebridge.nudgey.localization.progress_insight_mood_high_title
import com.littlebridge.nudgey.localization.progress_insight_mood_low_title
import com.littlebridge.nudgey.localization.progress_report_reef
import com.littlebridge.nudgey.localization.progress_report_share_body
import com.littlebridge.nudgey.localization.progress_report_subtitle
import com.littlebridge.nudgey.localization.progress_report_title
import com.littlebridge.nudgey.localization.progress_streak_calendar_desc
import com.littlebridge.nudgey.localization.settings_tune_title
import com.littlebridge.nudgey.localization.theme_fire_ambient_desc
import com.littlebridge.nudgey.localization.theme_fire_break_body
import com.littlebridge.nudgey.localization.theme_fire_break_eyebrow
import com.littlebridge.nudgey.localization.theme_fire_break_title_long
import com.littlebridge.nudgey.localization.theme_fire_break_title_short
import com.littlebridge.nudgey.localization.theme_fire_completion_line
import com.littlebridge.nudgey.localization.theme_fire_focus_journey_body
import com.littlebridge.nudgey.localization.theme_fire_focus_journey_title
import com.littlebridge.nudgey.localization.theme_fire_mood_high
import com.littlebridge.nudgey.localization.theme_fire_mood_low
import com.littlebridge.nudgey.localization.theme_fire_report_share_body
import com.littlebridge.nudgey.localization.theme_fire_report_stage
import com.littlebridge.nudgey.localization.theme_fire_report_subtitle
import com.littlebridge.nudgey.localization.theme_fire_report_title
import com.littlebridge.nudgey.localization.theme_fire_reset_action
import com.littlebridge.nudgey.localization.theme_fire_reset_body
import com.littlebridge.nudgey.localization.theme_fire_reset_title
import com.littlebridge.nudgey.localization.theme_fire_settings_tune
import com.littlebridge.nudgey.localization.theme_fire_streak_desc
import com.littlebridge.nudgey.localization.theme_forest_report_share_body
import com.littlebridge.nudgey.localization.theme_forest_report_stage
import com.littlebridge.nudgey.localization.theme_forest_report_subtitle
import com.littlebridge.nudgey.localization.theme_forest_report_title
import com.littlebridge.nudgey.localization.theme_forest_reset_action
import com.littlebridge.nudgey.localization.theme_forest_reset_body
import com.littlebridge.nudgey.localization.theme_forest_reset_title
import com.littlebridge.nudgey.localization.theme_light_ambient_desc
import com.littlebridge.nudgey.localization.theme_light_break_body
import com.littlebridge.nudgey.localization.theme_light_break_eyebrow
import com.littlebridge.nudgey.localization.theme_light_break_title_long
import com.littlebridge.nudgey.localization.theme_light_break_title_short
import com.littlebridge.nudgey.localization.theme_light_focus_journey_body
import com.littlebridge.nudgey.localization.theme_light_focus_journey_title
import com.littlebridge.nudgey.localization.theme_neutral_report_share_body
import com.littlebridge.nudgey.localization.theme_neutral_report_stage
import com.littlebridge.nudgey.localization.theme_neutral_report_subtitle
import com.littlebridge.nudgey.localization.theme_neutral_report_title
import com.littlebridge.nudgey.localization.theme_neutral_reset_action
import com.littlebridge.nudgey.localization.theme_neutral_reset_body
import com.littlebridge.nudgey.localization.theme_neutral_reset_title
import com.littlebridge.nudgey.localization.theme_ocean_ambient_desc
import com.littlebridge.nudgey.localization.theme_ocean_break_body
import com.littlebridge.nudgey.localization.theme_ocean_break_eyebrow
import com.littlebridge.nudgey.localization.theme_ocean_break_title_long
import com.littlebridge.nudgey.localization.theme_ocean_break_title_short
import com.littlebridge.nudgey.localization.theme_ocean_focus_journey_body
import com.littlebridge.nudgey.localization.theme_ocean_focus_journey_title
import com.littlebridge.nudgey.localization.tide_reset_action
import com.littlebridge.nudgey.localization.tide_reset_body
import com.littlebridge.nudgey.localization.tide_reset_title
import org.jetbrains.compose.resources.StringResource

/**
 * Small, high-signal copy layer for identity-specific metaphors. Screens keep
 * the Forest wording by default; Ocean can rename the growth journey without
 * forking the whole localization catalogue.
 */
data class NudgeyThemeCopy(
    val focusJourneyTitle: StringResource,
    val focusJourneyBody: StringResource,
    val ambientDescription: StringResource,
    val breakEyebrow: StringResource,
    val breakTitleShort: StringResource,
    val breakTitleLong: StringResource,
    val breakBody: StringResource,
    val completionGrowthLine: StringResource,
    val settingsTuneTitle: StringResource,
    val streakCalendarDescription: StringResource,
    val reportTitle: StringResource,
    val reportSubtitle: StringResource,
    val reportStageLabel: StringResource,
    val reportShareBody: StringResource,
    val moodLowTitle: StringResource,
    val moodHighTitle: StringResource,
    val resetTitle: StringResource,
    val resetBody: StringResource,
    val resetAction: StringResource,
)

internal val FOREST_COPY = NudgeyThemeCopy(
    focusJourneyTitle = Res.string.progress_focus_tree,
    focusJourneyBody = Res.string.progress_focus_tree_desc,
    ambientDescription = Res.string.focus_settings_ambient_desc,
    breakEyebrow = Res.string.focus_break_eyebrow,
    breakTitleShort = Res.string.focus_break_title_short,
    breakTitleLong = Res.string.focus_break_title_long,
    breakBody = Res.string.focus_break_body,
    completionGrowthLine = Res.string.activity_growth_line,
    settingsTuneTitle = Res.string.settings_tune_title,
    streakCalendarDescription = Res.string.progress_streak_calendar_desc,
    reportTitle = Res.string.theme_forest_report_title,
    reportSubtitle = Res.string.theme_forest_report_subtitle,
    reportStageLabel = Res.string.theme_forest_report_stage,
    reportShareBody = Res.string.theme_forest_report_share_body,
    moodLowTitle = Res.string.progress_insight_mood_low_title,
    moodHighTitle = Res.string.progress_insight_mood_high_title,
    resetTitle = Res.string.theme_forest_reset_title,
    resetBody = Res.string.theme_forest_reset_body,
    resetAction = Res.string.theme_forest_reset_action,
)

internal val FIRE_COPY = NudgeyThemeCopy(
    focusJourneyTitle = Res.string.theme_fire_focus_journey_title,
    focusJourneyBody = Res.string.theme_fire_focus_journey_body,
    ambientDescription = Res.string.theme_fire_ambient_desc,
    breakEyebrow = Res.string.theme_fire_break_eyebrow,
    breakTitleShort = Res.string.theme_fire_break_title_short,
    breakTitleLong = Res.string.theme_fire_break_title_long,
    breakBody = Res.string.theme_fire_break_body,
    completionGrowthLine = Res.string.theme_fire_completion_line,
    settingsTuneTitle = Res.string.theme_fire_settings_tune,
    streakCalendarDescription = Res.string.theme_fire_streak_desc,
    reportTitle = Res.string.theme_fire_report_title,
    reportSubtitle = Res.string.theme_fire_report_subtitle,
    reportStageLabel = Res.string.theme_fire_report_stage,
    reportShareBody = Res.string.theme_fire_report_share_body,
    moodLowTitle = Res.string.theme_fire_mood_low,
    moodHighTitle = Res.string.theme_fire_mood_high,
    resetTitle = Res.string.theme_fire_reset_title,
    resetBody = Res.string.theme_fire_reset_body,
    resetAction = Res.string.theme_fire_reset_action,
)

internal val OCEAN_COPY = NudgeyThemeCopy(
    focusJourneyTitle = Res.string.theme_ocean_focus_journey_title,
    focusJourneyBody = Res.string.theme_ocean_focus_journey_body,
    ambientDescription = Res.string.theme_ocean_ambient_desc,
    breakEyebrow = Res.string.theme_ocean_break_eyebrow,
    breakTitleShort = Res.string.theme_ocean_break_title_short,
    breakTitleLong = Res.string.theme_ocean_break_title_long,
    breakBody = Res.string.theme_ocean_break_body,
    completionGrowthLine = Res.string.activity_growth_line,
    settingsTuneTitle = Res.string.settings_tune_title,
    streakCalendarDescription = Res.string.progress_streak_calendar_desc,
    reportTitle = Res.string.progress_report_title,
    reportSubtitle = Res.string.progress_report_subtitle,
    reportStageLabel = Res.string.progress_report_reef,
    reportShareBody = Res.string.progress_report_share_body,
    moodLowTitle = Res.string.progress_insight_mood_low_title,
    moodHighTitle = Res.string.progress_insight_mood_high_title,
    resetTitle = Res.string.tide_reset_title,
    resetBody = Res.string.tide_reset_body,
    resetAction = Res.string.tide_reset_action,
)

/** Neutral wording shared by Simple Light and Plain Dark. */
internal val NEUTRAL_COPY = NudgeyThemeCopy(
    focusJourneyTitle = Res.string.theme_light_focus_journey_title,
    focusJourneyBody = Res.string.theme_light_focus_journey_body,
    ambientDescription = Res.string.theme_light_ambient_desc,
    breakEyebrow = Res.string.theme_light_break_eyebrow,
    breakTitleShort = Res.string.theme_light_break_title_short,
    breakTitleLong = Res.string.theme_light_break_title_long,
    breakBody = Res.string.theme_light_break_body,
    completionGrowthLine = Res.string.activity_growth_line,
    settingsTuneTitle = Res.string.settings_tune_title,
    streakCalendarDescription = Res.string.progress_streak_calendar_desc,
    reportTitle = Res.string.theme_neutral_report_title,
    reportSubtitle = Res.string.theme_neutral_report_subtitle,
    reportStageLabel = Res.string.theme_neutral_report_stage,
    reportShareBody = Res.string.theme_neutral_report_share_body,
    moodLowTitle = Res.string.progress_insight_mood_low_title,
    moodHighTitle = Res.string.progress_insight_mood_high_title,
    resetTitle = Res.string.theme_neutral_reset_title,
    resetBody = Res.string.theme_neutral_reset_body,
    resetAction = Res.string.theme_neutral_reset_action,
)
