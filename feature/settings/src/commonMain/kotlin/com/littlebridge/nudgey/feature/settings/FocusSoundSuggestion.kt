package com.littlebridge.nudgey.feature.settings

import com.littlebridge.nudgey.core.designsystem.theme.ThemeId
import com.littlebridge.nudgey.core.domain.focus.FocusSound

/**
 * The focus atmosphere that belongs to the currently active living world.
 * Neutral / plain themes use the neutral white-noise bed. This is only a
 * suggestion in the picker; the user's saved choice stays authoritative.
 */
internal fun suggestedFocusSoundFor(theme: ThemeId): FocusSound = when (theme) {
    ThemeId.FOREST -> FocusSound.FOREST
    ThemeId.FIRE -> FocusSound.EMBERS
    ThemeId.OCEAN, ThemeId.OCEAN_LIGHT -> FocusSound.OCEAN
    ThemeId.LIGHT, ThemeId.DARK, ThemeId.DARK_PLAIN -> FocusSound.WHITE_NOISE
}
