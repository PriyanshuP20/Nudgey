package com.littlebridge.nudgey.core.designsystem.theme

import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.focus_break_body
import com.littlebridge.nudgey.localization.focus_break_eyebrow
import com.littlebridge.nudgey.localization.focus_break_title_long
import com.littlebridge.nudgey.localization.focus_break_title_short
import com.littlebridge.nudgey.localization.focus_settings_ambient_desc
import com.littlebridge.nudgey.localization.progress_focus_tree
import com.littlebridge.nudgey.localization.progress_focus_tree_desc
import com.littlebridge.nudgey.localization.theme_fire_ambient_desc
import com.littlebridge.nudgey.localization.theme_fire_break_body
import com.littlebridge.nudgey.localization.theme_fire_break_eyebrow
import com.littlebridge.nudgey.localization.theme_fire_break_title_long
import com.littlebridge.nudgey.localization.theme_fire_break_title_short
import com.littlebridge.nudgey.localization.theme_fire_focus_journey_body
import com.littlebridge.nudgey.localization.theme_fire_focus_journey_title
import com.littlebridge.nudgey.localization.theme_light_ambient_desc
import com.littlebridge.nudgey.localization.theme_light_break_body
import com.littlebridge.nudgey.localization.theme_light_break_eyebrow
import com.littlebridge.nudgey.localization.theme_light_break_title_long
import com.littlebridge.nudgey.localization.theme_light_break_title_short
import com.littlebridge.nudgey.localization.theme_light_focus_journey_body
import com.littlebridge.nudgey.localization.theme_light_focus_journey_title
import com.littlebridge.nudgey.localization.theme_ocean_ambient_desc
import com.littlebridge.nudgey.localization.theme_ocean_break_body
import com.littlebridge.nudgey.localization.theme_ocean_break_eyebrow
import com.littlebridge.nudgey.localization.theme_ocean_break_title_long
import com.littlebridge.nudgey.localization.theme_ocean_break_title_short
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
    val breakEyebrow: StringResource,
    val breakTitleShort: StringResource,
    val breakTitleLong: StringResource,
    val breakBody: StringResource,
)

internal val FOREST_COPY = NudgeyThemeCopy(
    focusJourneyTitle = Res.string.progress_focus_tree,
    focusJourneyBody = Res.string.progress_focus_tree_desc,
    ambientDescription = Res.string.focus_settings_ambient_desc,
    breakEyebrow = Res.string.focus_break_eyebrow,
    breakTitleShort = Res.string.focus_break_title_short,
    breakTitleLong = Res.string.focus_break_title_long,
    breakBody = Res.string.focus_break_body,
)

internal val FIRE_COPY = NudgeyThemeCopy(
    focusJourneyTitle = Res.string.theme_fire_focus_journey_title,
    focusJourneyBody = Res.string.theme_fire_focus_journey_body,
    ambientDescription = Res.string.theme_fire_ambient_desc,
    breakEyebrow = Res.string.theme_fire_break_eyebrow,
    breakTitleShort = Res.string.theme_fire_break_title_short,
    breakTitleLong = Res.string.theme_fire_break_title_long,
    breakBody = Res.string.theme_fire_break_body,
)

internal val OCEAN_COPY = NudgeyThemeCopy(
    focusJourneyTitle = Res.string.theme_ocean_focus_journey_title,
    focusJourneyBody = Res.string.theme_ocean_focus_journey_body,
    ambientDescription = Res.string.theme_ocean_ambient_desc,
    breakEyebrow = Res.string.theme_ocean_break_eyebrow,
    breakTitleShort = Res.string.theme_ocean_break_title_short,
    breakTitleLong = Res.string.theme_ocean_break_title_long,
    breakBody = Res.string.theme_ocean_break_body,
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
)
