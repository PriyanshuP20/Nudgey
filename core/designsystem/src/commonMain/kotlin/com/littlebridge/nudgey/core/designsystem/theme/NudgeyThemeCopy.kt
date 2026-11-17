package com.littlebridge.nudgey.core.designsystem.theme

import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.focus_settings_ambient_desc
import com.littlebridge.nudgey.localization.progress_focus_tree
import com.littlebridge.nudgey.localization.progress_focus_tree_desc
import com.littlebridge.nudgey.localization.theme_ocean_ambient_desc
import com.littlebridge.nudgey.localization.theme_ocean_focus_journey_body
import com.littlebridge.nudgey.localization.theme_ocean_focus_journey_title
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
)

internal val FOREST_COPY = NudgeyThemeCopy(
    focusJourneyTitle = Res.string.progress_focus_tree,
    focusJourneyBody = Res.string.progress_focus_tree_desc,
    ambientDescription = Res.string.focus_settings_ambient_desc,
)

internal val OCEAN_COPY = NudgeyThemeCopy(
    focusJourneyTitle = Res.string.theme_ocean_focus_journey_title,
    focusJourneyBody = Res.string.theme_ocean_focus_journey_body,
    ambientDescription = Res.string.theme_ocean_ambient_desc,
)
