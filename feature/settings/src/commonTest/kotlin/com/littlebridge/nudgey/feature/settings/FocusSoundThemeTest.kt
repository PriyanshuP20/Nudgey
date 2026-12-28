package com.littlebridge.nudgey.feature.settings

import com.littlebridge.nudgey.core.designsystem.theme.ThemeId
import com.littlebridge.nudgey.core.domain.focus.FocusSound
import kotlin.test.Test
import kotlin.test.assertEquals

class FocusSoundThemeTest {

    @Test
    fun `each living world suggests its matching atmosphere`() {
        assertEquals(FocusSound.FOREST, suggestedFocusSoundFor(ThemeId.FOREST))
        assertEquals(FocusSound.OCEAN, suggestedFocusSoundFor(ThemeId.OCEAN))
        assertEquals(FocusSound.OCEAN, suggestedFocusSoundFor(ThemeId.OCEAN_LIGHT))
        assertEquals(FocusSound.EMBERS, suggestedFocusSoundFor(ThemeId.FIRE))
        assertEquals(FocusSound.WHITE_NOISE, suggestedFocusSoundFor(ThemeId.LIGHT))
        assertEquals(FocusSound.WHITE_NOISE, suggestedFocusSoundFor(ThemeId.DARK))
        assertEquals(FocusSound.WHITE_NOISE, suggestedFocusSoundFor(ThemeId.DARK_PLAIN))
    }
}
