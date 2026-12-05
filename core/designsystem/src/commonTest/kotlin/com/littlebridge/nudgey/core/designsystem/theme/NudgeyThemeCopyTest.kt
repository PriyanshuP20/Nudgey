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
import com.littlebridge.nudgey.localization.tide_reset_action
import com.littlebridge.nudgey.localization.tide_reset_body
import com.littlebridge.nudgey.localization.tide_reset_title
import kotlin.test.Test
import kotlin.test.assertEquals

/** Identity copy must not leave Forest metaphor in Fire completion/settings/streak. */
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
    fun `shipped identities keep their existing completion settings and streak copy`() {
        listOf(FOREST_COPY, OCEAN_COPY, NEUTRAL_COPY).forEach { copy ->
            assertEquals(Res.string.activity_growth_line, copy.completionGrowthLine)
            assertEquals(Res.string.settings_tune_title, copy.settingsTuneTitle)
            assertEquals(Res.string.progress_streak_calendar_desc, copy.streakCalendarDescription)
            assertEquals(Res.string.progress_report_title, copy.reportTitle)
            assertEquals(Res.string.progress_report_subtitle, copy.reportSubtitle)
            assertEquals(Res.string.progress_report_reef, copy.reportStageLabel)
            assertEquals(Res.string.progress_report_share_body, copy.reportShareBody)
            assertEquals(Res.string.progress_insight_mood_low_title, copy.moodLowTitle)
            assertEquals(Res.string.progress_insight_mood_high_title, copy.moodHighTitle)
            assertEquals(Res.string.tide_reset_title, copy.resetTitle)
            assertEquals(Res.string.tide_reset_body, copy.resetBody)
            assertEquals(Res.string.tide_reset_action, copy.resetAction)
        }
    }
}
