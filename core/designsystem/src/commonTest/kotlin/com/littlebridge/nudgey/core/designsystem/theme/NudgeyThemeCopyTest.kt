package com.littlebridge.nudgey.core.designsystem.theme

import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.activity_growth_line
import com.littlebridge.nudgey.localization.settings_tune_title
import com.littlebridge.nudgey.localization.theme_fire_completion_line
import com.littlebridge.nudgey.localization.theme_fire_settings_tune
import com.littlebridge.nudgey.localization.theme_fire_streak_desc
import com.littlebridge.nudgey.localization.progress_streak_calendar_desc
import kotlin.test.Test
import kotlin.test.assertEquals

/** Identity copy must not leave Forest metaphor in Fire completion/settings/streak. */
class NudgeyThemeCopyTest {

    @Test
    fun `fire uses ember completion settings and streak copy`() {
        assertEquals(Res.string.theme_fire_completion_line, FIRE_COPY.completionGrowthLine)
        assertEquals(Res.string.theme_fire_settings_tune, FIRE_COPY.settingsTuneTitle)
        assertEquals(Res.string.theme_fire_streak_desc, FIRE_COPY.streakCalendarDescription)
    }

    @Test
    fun `shipped identities keep their existing completion settings and streak copy`() {
        listOf(FOREST_COPY, OCEAN_COPY, NEUTRAL_COPY).forEach { copy ->
            assertEquals(Res.string.activity_growth_line, copy.completionGrowthLine)
            assertEquals(Res.string.settings_tune_title, copy.settingsTuneTitle)
            assertEquals(Res.string.progress_streak_calendar_desc, copy.streakCalendarDescription)
        }
    }
}
