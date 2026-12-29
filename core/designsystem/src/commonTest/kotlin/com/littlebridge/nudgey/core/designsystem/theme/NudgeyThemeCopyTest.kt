package com.littlebridge.nudgey.core.designsystem.theme

import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.activity_growth_line
import com.littlebridge.nudgey.localization.progress_insight_mood_high_title
import com.littlebridge.nudgey.localization.progress_insight_mood_low_title
import com.littlebridge.nudgey.localization.progress_report_reef
import com.littlebridge.nudgey.localization.progress_report_share_body
import com.littlebridge.nudgey.localization.progress_report_subtitle
import com.littlebridge.nudgey.localization.progress_report_title
import com.littlebridge.nudgey.localization.progress_streak_calendar_desc
import com.littlebridge.nudgey.localization.settings_tune_title
import com.littlebridge.nudgey.localization.theme_fire_completion_line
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
import com.littlebridge.nudgey.localization.theme_neutral_report_share_body
import com.littlebridge.nudgey.localization.theme_neutral_report_stage
import com.littlebridge.nudgey.localization.theme_neutral_report_subtitle
import com.littlebridge.nudgey.localization.theme_neutral_report_title
import com.littlebridge.nudgey.localization.theme_neutral_reset_action
import com.littlebridge.nudgey.localization.theme_neutral_reset_body
import com.littlebridge.nudgey.localization.theme_neutral_reset_title
import com.littlebridge.nudgey.localization.tide_reset_action
import com.littlebridge.nudgey.localization.tide_reset_body
import com.littlebridge.nudgey.localization.tide_reset_title
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

/** Identity copy must not leak another theme's metaphor. */
class NudgeyThemeCopyTest {

    @Test
    fun `fire uses ember completion settings and streak copy`() {
        assertEquals(Res.string.theme_fire_completion_line, FIRE_COPY.completionGrowthLine)
        assertEquals(Res.string.theme_fire_settings_tune, FIRE_COPY.settingsTuneTitle)
        assertEquals(Res.string.theme_fire_streak_desc, FIRE_COPY.streakCalendarDescription)
        assertEquals(Res.string.theme_fire_report_title, FIRE_COPY.reportTitle)
        assertEquals(Res.string.theme_fire_report_subtitle, FIRE_COPY.reportSubtitle)
        assertEquals(Res.string.theme_fire_report_stage, FIRE_COPY.reportStageLabel)
        assertEquals(Res.string.theme_fire_report_share_body, FIRE_COPY.reportShareBody)
        assertEquals(Res.string.theme_fire_mood_low, FIRE_COPY.moodLowTitle)
        assertEquals(Res.string.theme_fire_mood_high, FIRE_COPY.moodHighTitle)
        assertEquals(Res.string.theme_fire_reset_title, FIRE_COPY.resetTitle)
        assertEquals(Res.string.theme_fire_reset_body, FIRE_COPY.resetBody)
        assertEquals(Res.string.theme_fire_reset_action, FIRE_COPY.resetAction)
    }

    @Test
    fun `forest uses grove copy instead of ocean tide wording`() {
        assertEquals(Res.string.theme_forest_report_title, FOREST_COPY.reportTitle)
        assertEquals(Res.string.theme_forest_report_subtitle, FOREST_COPY.reportSubtitle)
        assertEquals(Res.string.theme_forest_report_stage, FOREST_COPY.reportStageLabel)
        assertEquals(Res.string.theme_forest_report_share_body, FOREST_COPY.reportShareBody)
        assertEquals(Res.string.theme_forest_reset_title, FOREST_COPY.resetTitle)
        assertEquals(Res.string.theme_forest_reset_body, FOREST_COPY.resetBody)
        assertEquals(Res.string.theme_forest_reset_action, FOREST_COPY.resetAction)
        assertNotEquals(OCEAN_COPY.resetTitle, FOREST_COPY.resetTitle)
        assertNotEquals(OCEAN_COPY.reportStageLabel, FOREST_COPY.reportStageLabel)
    }

    @Test
    fun `ocean keeps its tide copy`() {
        assertEquals(Res.string.progress_report_title, OCEAN_COPY.reportTitle)
        assertEquals(Res.string.progress_report_subtitle, OCEAN_COPY.reportSubtitle)
        assertEquals(Res.string.progress_report_reef, OCEAN_COPY.reportStageLabel)
        assertEquals(Res.string.progress_report_share_body, OCEAN_COPY.reportShareBody)
        assertEquals(Res.string.tide_reset_title, OCEAN_COPY.resetTitle)
        assertEquals(Res.string.tide_reset_body, OCEAN_COPY.resetBody)
        assertEquals(Res.string.tide_reset_action, OCEAN_COPY.resetAction)
    }

    @Test
    fun `neutral uses plain wording instead of tide or grove metaphor`() {
        assertEquals(Res.string.theme_neutral_report_title, NEUTRAL_COPY.reportTitle)
        assertEquals(Res.string.theme_neutral_report_subtitle, NEUTRAL_COPY.reportSubtitle)
        assertEquals(Res.string.theme_neutral_report_stage, NEUTRAL_COPY.reportStageLabel)
        assertEquals(Res.string.theme_neutral_report_share_body, NEUTRAL_COPY.reportShareBody)
        assertEquals(Res.string.theme_neutral_reset_title, NEUTRAL_COPY.resetTitle)
        assertEquals(Res.string.theme_neutral_reset_body, NEUTRAL_COPY.resetBody)
        assertEquals(Res.string.theme_neutral_reset_action, NEUTRAL_COPY.resetAction)
        assertNotEquals(OCEAN_COPY.resetTitle, NEUTRAL_COPY.resetTitle)
    }

    @Test
    fun `shipped identities keep shared completion settings and streak copy`() {
        listOf(FOREST_COPY, OCEAN_COPY, NEUTRAL_COPY).forEach { copy ->
            assertEquals(Res.string.activity_growth_line, copy.completionGrowthLine)
            assertEquals(Res.string.settings_tune_title, copy.settingsTuneTitle)
            assertEquals(Res.string.progress_streak_calendar_desc, copy.streakCalendarDescription)
            assertEquals(Res.string.progress_insight_mood_low_title, copy.moodLowTitle)
            assertEquals(Res.string.progress_insight_mood_high_title, copy.moodHighTitle)
        }
    }
}
