package com.littlebridge.nudgey.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import com.littlebridge.nudgey.core.designsystem.resources.Res
import com.littlebridge.nudgey.core.designsystem.resources.forest_leaves_art
import com.littlebridge.nudgey.core.designsystem.resources.forest_music_art
import com.littlebridge.nudgey.core.designsystem.resources.forest_read_art
import com.littlebridge.nudgey.core.designsystem.resources.forest_sapling
import com.littlebridge.nudgey.core.designsystem.resources.forest_sapling_glow
import com.littlebridge.nudgey.core.designsystem.resources.forest_settings_hero_gear
import com.littlebridge.nudgey.core.designsystem.resources.forest_stretch_art
import com.littlebridge.nudgey.core.designsystem.resources.forest_update_backdrop
import com.littlebridge.nudgey.core.designsystem.resources.forest_walk_card
import com.littlebridge.nudgey.core.designsystem.resources.first_session_forest
import com.littlebridge.nudgey.core.designsystem.resources.first_session_ocean
import com.littlebridge.nudgey.core.designsystem.resources.plain_activity_forest
import com.littlebridge.nudgey.core.designsystem.resources.plain_activity_leaves
import com.littlebridge.nudgey.core.designsystem.resources.plain_activity_sapling
import com.littlebridge.nudgey.core.designsystem.resources.plain_activity_sapling_glow
import com.littlebridge.nudgey.core.designsystem.resources.plain_activity_walk
import com.littlebridge.nudgey.core.designsystem.resources.nudgey_logo
import com.littlebridge.nudgey.core.designsystem.resources.app_limits_hero_forest
import com.littlebridge.nudgey.core.designsystem.resources.app_limits_hero_ocean
import com.littlebridge.nudgey.core.designsystem.resources.plain_backdrop
import com.littlebridge.nudgey.core.designsystem.resources.plain_focus_sapling
import com.littlebridge.nudgey.core.designsystem.resources.plain_focus_settings_hero_leaves
import com.littlebridge.nudgey.core.designsystem.resources.plain_garden_jellyfish
import com.littlebridge.nudgey.core.designsystem.resources.plain_garden_manta
import com.littlebridge.nudgey.core.designsystem.resources.plain_garden_turtle
import com.littlebridge.nudgey.core.designsystem.resources.plain_home_activity_music
import com.littlebridge.nudgey.core.designsystem.resources.plain_home_activity_stretch
import com.littlebridge.nudgey.core.designsystem.resources.plain_home_card_bg
import com.littlebridge.nudgey.core.designsystem.resources.plain_logo
import com.littlebridge.nudgey.core.designsystem.resources.plain_missions_sapling
import com.littlebridge.nudgey.core.designsystem.resources.plain_notifications_all_caught_up
import com.littlebridge.nudgey.core.designsystem.resources.plain_notifications_bell
import com.littlebridge.nudgey.core.designsystem.resources.plain_profile_sapling
import com.littlebridge.nudgey.core.designsystem.resources.plain_progress_tide_garden
import com.littlebridge.nudgey.core.designsystem.resources.plain_recommendation_journal
import com.littlebridge.nudgey.core.designsystem.resources.plain_recommendation_music
import com.littlebridge.nudgey.core.designsystem.resources.plain_recommendation_walk
import com.littlebridge.nudgey.core.designsystem.resources.plain_settings_hero_bell
import com.littlebridge.nudgey.core.designsystem.resources.plain_settings_hero_gear
import com.littlebridge.nudgey.core.designsystem.resources.light_activity_forest
import com.littlebridge.nudgey.core.designsystem.resources.light_activity_leaves
import com.littlebridge.nudgey.core.designsystem.resources.light_activity_sapling
import com.littlebridge.nudgey.core.designsystem.resources.light_activity_sapling_glow
import com.littlebridge.nudgey.core.designsystem.resources.light_activity_walk
import com.littlebridge.nudgey.core.designsystem.resources.light_backdrop
import com.littlebridge.nudgey.core.designsystem.resources.light_focus_sapling
import com.littlebridge.nudgey.core.designsystem.resources.light_focus_settings_hero_leaves
import com.littlebridge.nudgey.core.designsystem.resources.light_garden_jellyfish
import com.littlebridge.nudgey.core.designsystem.resources.light_garden_manta
import com.littlebridge.nudgey.core.designsystem.resources.light_home_activity_music
import com.littlebridge.nudgey.core.designsystem.resources.light_home_activity_stretch
import com.littlebridge.nudgey.core.designsystem.resources.light_home_card_bg
import com.littlebridge.nudgey.core.designsystem.resources.light_logo
import com.littlebridge.nudgey.core.designsystem.resources.light_missions_sapling
import com.littlebridge.nudgey.core.designsystem.resources.light_notifications_all_caught_up
import com.littlebridge.nudgey.core.designsystem.resources.light_notifications_bell
import com.littlebridge.nudgey.core.designsystem.resources.light_profile_sapling
import com.littlebridge.nudgey.core.designsystem.resources.light_progress_tide_garden
import com.littlebridge.nudgey.core.designsystem.resources.light_recommendation_journal
import com.littlebridge.nudgey.core.designsystem.resources.light_recommendation_music
import com.littlebridge.nudgey.core.designsystem.resources.light_recommendation_walk
import com.littlebridge.nudgey.core.designsystem.resources.light_settings_hero_bell
import com.littlebridge.nudgey.core.designsystem.resources.light_settings_hero_gear
import com.littlebridge.nudgey.core.designsystem.resources.light_garden_turtle
import com.littlebridge.nudgey.core.designsystem.resources.ocean_activity_forest
import com.littlebridge.nudgey.core.designsystem.resources.ocean_activity_leaves
import com.littlebridge.nudgey.core.designsystem.resources.ocean_activity_sapling
import com.littlebridge.nudgey.core.designsystem.resources.ocean_activity_sapling_bright
import com.littlebridge.nudgey.core.designsystem.resources.ocean_activity_sapling_dim
import com.littlebridge.nudgey.core.designsystem.resources.ocean_activity_sapling_glow
import com.littlebridge.nudgey.core.designsystem.resources.ocean_activity_stones
import com.littlebridge.nudgey.core.designsystem.resources.ocean_activity_walk
import com.littlebridge.nudgey.core.designsystem.resources.ocean_backdrop
import com.littlebridge.nudgey.core.designsystem.resources.ocean_focus_sapling
import com.littlebridge.nudgey.core.designsystem.resources.ocean_focus_settings_hero_leaves
import com.littlebridge.nudgey.core.designsystem.resources.ocean_garden_jellyfish
import com.littlebridge.nudgey.core.designsystem.resources.ocean_garden_manta
import com.littlebridge.nudgey.core.designsystem.resources.ocean_home_activity_music
import com.littlebridge.nudgey.core.designsystem.resources.ocean_home_activity_read
import com.littlebridge.nudgey.core.designsystem.resources.ocean_home_activity_stretch
import com.littlebridge.nudgey.core.designsystem.resources.ocean_home_activity_walk
import com.littlebridge.nudgey.core.designsystem.resources.ocean_home_card_bg
import com.littlebridge.nudgey.core.designsystem.resources.ocean_logo
import com.littlebridge.nudgey.core.designsystem.resources.ocean_missions_sapling
import com.littlebridge.nudgey.core.designsystem.resources.ocean_notifications_all_caught_up
import com.littlebridge.nudgey.core.designsystem.resources.ocean_notifications_bell
import com.littlebridge.nudgey.core.designsystem.resources.ocean_profile_sapling
import com.littlebridge.nudgey.core.designsystem.resources.ocean_progress_tide_garden
import com.littlebridge.nudgey.core.designsystem.resources.ocean_recommendation_journal
import com.littlebridge.nudgey.core.designsystem.resources.ocean_recommendation_music
import com.littlebridge.nudgey.core.designsystem.resources.ocean_recommendation_walk
import com.littlebridge.nudgey.core.designsystem.resources.ocean_settings_hero_bell
import com.littlebridge.nudgey.core.designsystem.resources.ocean_settings_hero_gear
import com.littlebridge.nudgey.core.designsystem.resources.first_session_fire
import com.littlebridge.nudgey.core.designsystem.resources.fire_activity_forest
import com.littlebridge.nudgey.core.designsystem.resources.fire_activity_leaves
import com.littlebridge.nudgey.core.designsystem.resources.fire_activity_sapling
import com.littlebridge.nudgey.core.designsystem.resources.fire_activity_sapling_bright
import com.littlebridge.nudgey.core.designsystem.resources.fire_activity_sapling_dim
import com.littlebridge.nudgey.core.designsystem.resources.fire_activity_sapling_glow
import com.littlebridge.nudgey.core.designsystem.resources.fire_activity_stones
import com.littlebridge.nudgey.core.designsystem.resources.fire_activity_walk
import com.littlebridge.nudgey.core.designsystem.resources.fire_all_caught_up
import com.littlebridge.nudgey.core.designsystem.resources.fire_app_limits_hero
import com.littlebridge.nudgey.core.designsystem.resources.fire_focus_hero_leaves
import com.littlebridge.nudgey.core.designsystem.resources.fire_focus_sapling
import com.littlebridge.nudgey.core.designsystem.resources.fire_garden_backdrop
import com.littlebridge.nudgey.core.designsystem.resources.fire_garden_coral
import com.littlebridge.nudgey.core.designsystem.resources.fire_garden_jellyfish
import com.littlebridge.nudgey.core.designsystem.resources.fire_garden_manta
import com.littlebridge.nudgey.core.designsystem.resources.fire_garden_turtle
import com.littlebridge.nudgey.core.designsystem.resources.fire_home_activity_music
import com.littlebridge.nudgey.core.designsystem.resources.fire_home_activity_read
import com.littlebridge.nudgey.core.designsystem.resources.fire_home_activity_stretch
import com.littlebridge.nudgey.core.designsystem.resources.fire_home_activity_walk
import com.littlebridge.nudgey.core.designsystem.resources.fire_home_card_bg
import com.littlebridge.nudgey.core.designsystem.resources.fire_logo
import com.littlebridge.nudgey.core.designsystem.resources.fire_missions_sapling
import com.littlebridge.nudgey.core.designsystem.resources.fire_notification_bell
import com.littlebridge.nudgey.core.designsystem.resources.fire_profile_sapling
import com.littlebridge.nudgey.core.designsystem.resources.fire_progress_sapling
import com.littlebridge.nudgey.core.designsystem.resources.fire_recommendation_journal
import com.littlebridge.nudgey.core.designsystem.resources.fire_recommendation_music
import com.littlebridge.nudgey.core.designsystem.resources.fire_recommendation_walk
import com.littlebridge.nudgey.core.designsystem.resources.fire_settings_hero_bell
import com.littlebridge.nudgey.core.designsystem.resources.fire_settings_hero_gear
import com.littlebridge.nudgey.core.designsystem.resources.fire_update_hero
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/**
 * Stable semantic art slots. Screens keep their bundled Forest drawable as the
 * fallback and ask the active theme for an override. Ocean and Ocean Light
 * share one artwork pack; Simple Light and Plain Dark have their own neutral
 * line-art packs.
 *
 * Adding another full theme means adding one map here, not touching screens.
 */
enum class ThemeAssetSlot {
    HOME_CARD,
    HOME_ACTIVITY_WALK,
    HOME_ACTIVITY_READ,
    HOME_ACTIVITY_MUSIC,
    HOME_ACTIVITY_STRETCH,
    ACTIVITY_FOREST,
    ACTIVITY_LEAVES,
    ACTIVITY_STONES,
    ACTIVITY_WALK,
    ACTIVITY_SAPLING,
    ACTIVITY_SAPLING_BRIGHT,
    ACTIVITY_SAPLING_DIM,
    ACTIVITY_SAPLING_GLOW,
    FOCUS_SAPLING,
    FOCUS_HERO_LEAVES,
    MISSIONS_SAPLING,
    PROGRESS_SAPLING,
    PROFILE_SAPLING,
    SETTINGS_HERO_BELL,
    SETTINGS_HERO_GEAR,
    NOTIFICATION_BELL,
    ALL_CAUGHT_UP,
    RECOMMENDATION_WALK,
    RECOMMENDATION_MUSIC,
    RECOMMENDATION_JOURNAL,
    LOGO,
    GARDEN_CORAL,
    GARDEN_JELLYFISH,
    GARDEN_MANTA,
    GARDEN_TURTLE,
    GARDEN_BACKDROP,
    APP_LIMITS_HERO,
    UPDATE_HERO,
}

internal object OceanThemeAssets {
    private val drawables: Map<ThemeAssetSlot, DrawableResource> = mapOf(
        ThemeAssetSlot.HOME_CARD to Res.drawable.ocean_home_card_bg,
        ThemeAssetSlot.HOME_ACTIVITY_WALK to Res.drawable.ocean_home_activity_walk,
        ThemeAssetSlot.HOME_ACTIVITY_READ to Res.drawable.ocean_home_activity_read,
        ThemeAssetSlot.HOME_ACTIVITY_MUSIC to Res.drawable.ocean_home_activity_music,
        ThemeAssetSlot.HOME_ACTIVITY_STRETCH to Res.drawable.ocean_home_activity_stretch,
        ThemeAssetSlot.ACTIVITY_FOREST to Res.drawable.ocean_activity_forest,
        ThemeAssetSlot.ACTIVITY_LEAVES to Res.drawable.ocean_activity_leaves,
        ThemeAssetSlot.ACTIVITY_STONES to Res.drawable.ocean_activity_stones,
        ThemeAssetSlot.ACTIVITY_WALK to Res.drawable.ocean_activity_walk,
        ThemeAssetSlot.ACTIVITY_SAPLING to Res.drawable.ocean_activity_sapling,
        ThemeAssetSlot.ACTIVITY_SAPLING_BRIGHT to Res.drawable.ocean_activity_sapling_bright,
        ThemeAssetSlot.ACTIVITY_SAPLING_DIM to Res.drawable.ocean_activity_sapling_dim,
        ThemeAssetSlot.ACTIVITY_SAPLING_GLOW to Res.drawable.ocean_activity_sapling_glow,
        ThemeAssetSlot.FOCUS_SAPLING to Res.drawable.ocean_focus_sapling,
        ThemeAssetSlot.FOCUS_HERO_LEAVES to Res.drawable.ocean_focus_settings_hero_leaves,
        ThemeAssetSlot.MISSIONS_SAPLING to Res.drawable.ocean_missions_sapling,
        ThemeAssetSlot.PROGRESS_SAPLING to Res.drawable.ocean_progress_tide_garden,
        ThemeAssetSlot.PROFILE_SAPLING to Res.drawable.ocean_profile_sapling,
        ThemeAssetSlot.SETTINGS_HERO_BELL to Res.drawable.ocean_settings_hero_bell,
        ThemeAssetSlot.SETTINGS_HERO_GEAR to Res.drawable.ocean_settings_hero_gear,
        ThemeAssetSlot.NOTIFICATION_BELL to Res.drawable.ocean_notifications_bell,
        ThemeAssetSlot.ALL_CAUGHT_UP to Res.drawable.ocean_notifications_all_caught_up,
        ThemeAssetSlot.RECOMMENDATION_WALK to Res.drawable.ocean_recommendation_walk,
        ThemeAssetSlot.RECOMMENDATION_MUSIC to Res.drawable.ocean_recommendation_music,
        ThemeAssetSlot.RECOMMENDATION_JOURNAL to Res.drawable.ocean_recommendation_journal,
        ThemeAssetSlot.LOGO to Res.drawable.ocean_logo,
        ThemeAssetSlot.GARDEN_CORAL to Res.drawable.ocean_progress_tide_garden,
        ThemeAssetSlot.GARDEN_JELLYFISH to Res.drawable.ocean_garden_jellyfish,
        ThemeAssetSlot.GARDEN_MANTA to Res.drawable.ocean_garden_manta,
        ThemeAssetSlot.GARDEN_TURTLE to Res.drawable.ocean_missions_sapling,
        ThemeAssetSlot.GARDEN_BACKDROP to Res.drawable.ocean_backdrop,
        ThemeAssetSlot.APP_LIMITS_HERO to Res.drawable.app_limits_hero_ocean,
        ThemeAssetSlot.UPDATE_HERO to Res.drawable.ocean_backdrop,
    )

    fun drawable(slot: ThemeAssetSlot): DrawableResource? = drawables[slot]
}


internal object LightThemeAssets {
    private val drawables: Map<ThemeAssetSlot, DrawableResource> = mapOf(
        ThemeAssetSlot.HOME_CARD to Res.drawable.light_home_card_bg,
        ThemeAssetSlot.HOME_ACTIVITY_WALK to Res.drawable.light_activity_walk,
        ThemeAssetSlot.HOME_ACTIVITY_READ to Res.drawable.light_activity_leaves,
        ThemeAssetSlot.HOME_ACTIVITY_MUSIC to Res.drawable.light_home_activity_music,
        ThemeAssetSlot.HOME_ACTIVITY_STRETCH to Res.drawable.light_home_activity_stretch,
        ThemeAssetSlot.ACTIVITY_FOREST to Res.drawable.light_activity_forest,
        ThemeAssetSlot.ACTIVITY_LEAVES to Res.drawable.light_activity_leaves,
        ThemeAssetSlot.ACTIVITY_STONES to Res.drawable.light_activity_forest,
        ThemeAssetSlot.ACTIVITY_WALK to Res.drawable.light_activity_walk,
        ThemeAssetSlot.ACTIVITY_SAPLING to Res.drawable.light_activity_sapling,
        ThemeAssetSlot.ACTIVITY_SAPLING_BRIGHT to Res.drawable.light_activity_sapling,
        ThemeAssetSlot.ACTIVITY_SAPLING_DIM to Res.drawable.light_activity_sapling,
        ThemeAssetSlot.ACTIVITY_SAPLING_GLOW to Res.drawable.light_activity_sapling_glow,
        ThemeAssetSlot.FOCUS_SAPLING to Res.drawable.light_focus_sapling,
        ThemeAssetSlot.FOCUS_HERO_LEAVES to Res.drawable.light_focus_settings_hero_leaves,
        ThemeAssetSlot.MISSIONS_SAPLING to Res.drawable.light_missions_sapling,
        ThemeAssetSlot.PROGRESS_SAPLING to Res.drawable.light_progress_tide_garden,
        ThemeAssetSlot.PROFILE_SAPLING to Res.drawable.light_profile_sapling,
        ThemeAssetSlot.SETTINGS_HERO_BELL to Res.drawable.light_settings_hero_bell,
        ThemeAssetSlot.SETTINGS_HERO_GEAR to Res.drawable.light_settings_hero_gear,
        ThemeAssetSlot.NOTIFICATION_BELL to Res.drawable.light_notifications_bell,
        ThemeAssetSlot.ALL_CAUGHT_UP to Res.drawable.light_notifications_all_caught_up,
        ThemeAssetSlot.RECOMMENDATION_WALK to Res.drawable.light_recommendation_walk,
        ThemeAssetSlot.RECOMMENDATION_MUSIC to Res.drawable.light_recommendation_music,
        ThemeAssetSlot.RECOMMENDATION_JOURNAL to Res.drawable.light_recommendation_journal,
        ThemeAssetSlot.LOGO to Res.drawable.light_logo,
        ThemeAssetSlot.GARDEN_CORAL to Res.drawable.light_progress_tide_garden,
        ThemeAssetSlot.GARDEN_JELLYFISH to Res.drawable.light_garden_jellyfish,
        ThemeAssetSlot.GARDEN_MANTA to Res.drawable.light_garden_manta,
        ThemeAssetSlot.GARDEN_TURTLE to Res.drawable.light_garden_turtle,
        ThemeAssetSlot.GARDEN_BACKDROP to Res.drawable.light_backdrop,
        ThemeAssetSlot.UPDATE_HERO to Res.drawable.light_backdrop,
    )

    fun drawable(slot: ThemeAssetSlot): DrawableResource? = drawables[slot]
}

internal object PlainThemeAssets {
    private val drawables: Map<ThemeAssetSlot, DrawableResource> = mapOf(
        ThemeAssetSlot.HOME_CARD to Res.drawable.plain_home_card_bg,
        ThemeAssetSlot.HOME_ACTIVITY_WALK to Res.drawable.plain_activity_walk,
        ThemeAssetSlot.HOME_ACTIVITY_READ to Res.drawable.plain_activity_leaves,
        ThemeAssetSlot.HOME_ACTIVITY_MUSIC to Res.drawable.plain_home_activity_music,
        ThemeAssetSlot.HOME_ACTIVITY_STRETCH to Res.drawable.plain_home_activity_stretch,
        ThemeAssetSlot.ACTIVITY_FOREST to Res.drawable.plain_activity_forest,
        ThemeAssetSlot.ACTIVITY_LEAVES to Res.drawable.plain_activity_leaves,
        ThemeAssetSlot.ACTIVITY_STONES to Res.drawable.plain_activity_forest,
        ThemeAssetSlot.ACTIVITY_WALK to Res.drawable.plain_activity_walk,
        ThemeAssetSlot.ACTIVITY_SAPLING to Res.drawable.plain_activity_sapling,
        ThemeAssetSlot.ACTIVITY_SAPLING_BRIGHT to Res.drawable.plain_activity_sapling,
        ThemeAssetSlot.ACTIVITY_SAPLING_DIM to Res.drawable.plain_activity_sapling,
        ThemeAssetSlot.ACTIVITY_SAPLING_GLOW to Res.drawable.plain_activity_sapling_glow,
        ThemeAssetSlot.FOCUS_SAPLING to Res.drawable.plain_focus_sapling,
        ThemeAssetSlot.FOCUS_HERO_LEAVES to Res.drawable.plain_focus_settings_hero_leaves,
        ThemeAssetSlot.MISSIONS_SAPLING to Res.drawable.plain_missions_sapling,
        ThemeAssetSlot.PROGRESS_SAPLING to Res.drawable.plain_progress_tide_garden,
        ThemeAssetSlot.PROFILE_SAPLING to Res.drawable.plain_profile_sapling,
        ThemeAssetSlot.SETTINGS_HERO_BELL to Res.drawable.plain_settings_hero_bell,
        ThemeAssetSlot.SETTINGS_HERO_GEAR to Res.drawable.plain_settings_hero_gear,
        ThemeAssetSlot.NOTIFICATION_BELL to Res.drawable.plain_notifications_bell,
        ThemeAssetSlot.ALL_CAUGHT_UP to Res.drawable.plain_notifications_all_caught_up,
        ThemeAssetSlot.RECOMMENDATION_WALK to Res.drawable.plain_recommendation_walk,
        ThemeAssetSlot.RECOMMENDATION_MUSIC to Res.drawable.plain_recommendation_music,
        ThemeAssetSlot.RECOMMENDATION_JOURNAL to Res.drawable.plain_recommendation_journal,
        ThemeAssetSlot.LOGO to Res.drawable.plain_logo,
        ThemeAssetSlot.GARDEN_CORAL to Res.drawable.plain_progress_tide_garden,
        ThemeAssetSlot.GARDEN_JELLYFISH to Res.drawable.plain_garden_jellyfish,
        ThemeAssetSlot.GARDEN_MANTA to Res.drawable.plain_garden_manta,
        ThemeAssetSlot.GARDEN_TURTLE to Res.drawable.plain_garden_turtle,
        ThemeAssetSlot.GARDEN_BACKDROP to Res.drawable.plain_backdrop,
        ThemeAssetSlot.UPDATE_HERO to Res.drawable.plain_backdrop,
    )

    fun drawable(slot: ThemeAssetSlot): DrawableResource? = drawables[slot]
}

internal object ForestThemeAssets {
    private val drawables: Map<ThemeAssetSlot, DrawableResource> = mapOf(
        ThemeAssetSlot.HOME_CARD to Res.drawable.forest_walk_card,
        ThemeAssetSlot.HOME_ACTIVITY_WALK to Res.drawable.forest_walk_card,
        ThemeAssetSlot.HOME_ACTIVITY_READ to Res.drawable.forest_read_art,
        ThemeAssetSlot.HOME_ACTIVITY_MUSIC to Res.drawable.forest_music_art,
        ThemeAssetSlot.HOME_ACTIVITY_STRETCH to Res.drawable.forest_stretch_art,
        ThemeAssetSlot.ACTIVITY_FOREST to Res.drawable.forest_update_backdrop,
        ThemeAssetSlot.ACTIVITY_LEAVES to Res.drawable.forest_leaves_art,
        ThemeAssetSlot.ACTIVITY_STONES to Res.drawable.forest_stretch_art,
        ThemeAssetSlot.ACTIVITY_WALK to Res.drawable.forest_walk_card,
        ThemeAssetSlot.ACTIVITY_SAPLING to Res.drawable.forest_sapling,
        ThemeAssetSlot.ACTIVITY_SAPLING_BRIGHT to Res.drawable.forest_read_art,
        ThemeAssetSlot.ACTIVITY_SAPLING_DIM to Res.drawable.forest_music_art,
        ThemeAssetSlot.ACTIVITY_SAPLING_GLOW to Res.drawable.forest_sapling_glow,
        ThemeAssetSlot.FOCUS_HERO_LEAVES to Res.drawable.forest_leaves_art,
        ThemeAssetSlot.MISSIONS_SAPLING to Res.drawable.forest_sapling,
        ThemeAssetSlot.PROGRESS_SAPLING to Res.drawable.forest_sapling,
        ThemeAssetSlot.PROFILE_SAPLING to Res.drawable.forest_sapling,
        ThemeAssetSlot.RECOMMENDATION_WALK to Res.drawable.forest_walk_card,
        ThemeAssetSlot.RECOMMENDATION_MUSIC to Res.drawable.forest_music_art,
        ThemeAssetSlot.RECOMMENDATION_JOURNAL to Res.drawable.forest_leaves_art,
        ThemeAssetSlot.GARDEN_BACKDROP to Res.drawable.forest_update_backdrop,
        ThemeAssetSlot.APP_LIMITS_HERO to Res.drawable.app_limits_hero_forest,
        ThemeAssetSlot.SETTINGS_HERO_GEAR to Res.drawable.forest_settings_hero_gear,
        ThemeAssetSlot.UPDATE_HERO to Res.drawable.forest_update_backdrop,
        ThemeAssetSlot.LOGO to Res.drawable.nudgey_logo,
    )

    fun drawable(slot: ThemeAssetSlot): DrawableResource? = drawables[slot]
}

/** Ember/Fire pack. Every slot resolves to a Fire drawable so no Fire surface
 * falls back to Forest artwork. */
internal object FireThemeAssets {
    private val drawables: Map<ThemeAssetSlot, DrawableResource> = mapOf(
        ThemeAssetSlot.HOME_CARD to Res.drawable.fire_home_card_bg,
        ThemeAssetSlot.HOME_ACTIVITY_WALK to Res.drawable.fire_home_activity_walk,
        ThemeAssetSlot.HOME_ACTIVITY_READ to Res.drawable.fire_home_activity_read,
        ThemeAssetSlot.HOME_ACTIVITY_MUSIC to Res.drawable.fire_home_activity_music,
        ThemeAssetSlot.HOME_ACTIVITY_STRETCH to Res.drawable.fire_home_activity_stretch,
        ThemeAssetSlot.ACTIVITY_FOREST to Res.drawable.fire_activity_forest,
        ThemeAssetSlot.ACTIVITY_LEAVES to Res.drawable.fire_activity_leaves,
        ThemeAssetSlot.ACTIVITY_STONES to Res.drawable.fire_activity_stones,
        ThemeAssetSlot.ACTIVITY_WALK to Res.drawable.fire_activity_walk,
        ThemeAssetSlot.ACTIVITY_SAPLING to Res.drawable.fire_activity_sapling,
        ThemeAssetSlot.ACTIVITY_SAPLING_BRIGHT to Res.drawable.fire_activity_sapling_bright,
        ThemeAssetSlot.ACTIVITY_SAPLING_DIM to Res.drawable.fire_activity_sapling_dim,
        ThemeAssetSlot.ACTIVITY_SAPLING_GLOW to Res.drawable.fire_activity_sapling_glow,
        ThemeAssetSlot.FOCUS_SAPLING to Res.drawable.fire_focus_sapling,
        ThemeAssetSlot.FOCUS_HERO_LEAVES to Res.drawable.fire_focus_hero_leaves,
        ThemeAssetSlot.MISSIONS_SAPLING to Res.drawable.fire_missions_sapling,
        ThemeAssetSlot.PROGRESS_SAPLING to Res.drawable.fire_progress_sapling,
        ThemeAssetSlot.PROFILE_SAPLING to Res.drawable.fire_profile_sapling,
        ThemeAssetSlot.SETTINGS_HERO_BELL to Res.drawable.fire_settings_hero_bell,
        ThemeAssetSlot.SETTINGS_HERO_GEAR to Res.drawable.fire_settings_hero_gear,
        ThemeAssetSlot.NOTIFICATION_BELL to Res.drawable.fire_notification_bell,
        ThemeAssetSlot.ALL_CAUGHT_UP to Res.drawable.fire_all_caught_up,
        ThemeAssetSlot.RECOMMENDATION_WALK to Res.drawable.fire_recommendation_walk,
        ThemeAssetSlot.RECOMMENDATION_MUSIC to Res.drawable.fire_recommendation_music,
        ThemeAssetSlot.RECOMMENDATION_JOURNAL to Res.drawable.fire_recommendation_journal,
        ThemeAssetSlot.LOGO to Res.drawable.fire_logo,
        ThemeAssetSlot.GARDEN_CORAL to Res.drawable.fire_garden_coral,
        ThemeAssetSlot.GARDEN_JELLYFISH to Res.drawable.fire_garden_jellyfish,
        ThemeAssetSlot.GARDEN_MANTA to Res.drawable.fire_garden_manta,
        ThemeAssetSlot.GARDEN_TURTLE to Res.drawable.fire_garden_turtle,
        ThemeAssetSlot.GARDEN_BACKDROP to Res.drawable.fire_garden_backdrop,
        ThemeAssetSlot.APP_LIMITS_HERO to Res.drawable.fire_app_limits_hero,
        ThemeAssetSlot.UPDATE_HERO to Res.drawable.fire_update_hero,
    )

    fun drawable(slot: ThemeAssetSlot): DrawableResource? = drawables[slot]
}

/** Resolve themed artwork at the last possible moment. */
@Composable
fun themeDrawable(slot: ThemeAssetSlot, fallback: DrawableResource): DrawableResource {
    val theme = nudgeyTheme()
    return when (theme.id) {
        ThemeId.OCEAN, ThemeId.OCEAN_LIGHT -> OceanThemeAssets.drawable(slot) ?: fallback
        ThemeId.LIGHT -> LightThemeAssets.drawable(slot) ?: fallback
        ThemeId.DARK_PLAIN -> PlainThemeAssets.drawable(slot) ?: fallback
        ThemeId.FIRE -> FireThemeAssets.drawable(slot) ?: fallback
        ThemeId.FOREST -> ForestThemeAssets.drawable(slot) ?: fallback
        else -> fallback
    }
}

@Composable
fun themePainter(slot: ThemeAssetSlot, fallback: DrawableResource): Painter =
    painterResource(themeDrawable(slot, fallback))

/** Painter for themes that supply this slot, or null when they do not (safe for optional decoration). */
@Composable
fun themePainterOrNull(slot: ThemeAssetSlot): Painter? {
    val drawable = when (nudgeyTheme().id) {
        ThemeId.OCEAN, ThemeId.OCEAN_LIGHT -> OceanThemeAssets.drawable(slot)
        ThemeId.LIGHT -> LightThemeAssets.drawable(slot)
        ThemeId.DARK_PLAIN -> PlainThemeAssets.drawable(slot)
        ThemeId.FIRE -> FireThemeAssets.drawable(slot)
        ThemeId.FOREST -> ForestThemeAssets.drawable(slot)
        else -> null
    } ?: return null
    return painterResource(drawable)
}

/** Bright, text-free first-session backdrop. Ocean identities get the sunlit
 * water scene; Ember gets its volcanic scene; every other theme (including
 * Charcoal, which shares the Forest artwork family) gets the light botanical
 * scene. All ThemeIds are covered so the full-bleed surface is never
 * transparent. */
@Composable
fun firstSessionArtPainter(): Painter =
    painterResource(firstSessionArtDrawable(nudgeyTheme().id))

/** Resource backing [firstSessionArtPainter]. Kept free of composition so the
 * identity mapping can be unit-tested. */
internal fun firstSessionArtDrawable(themeId: ThemeId): DrawableResource = when (themeId) {
    ThemeId.OCEAN, ThemeId.OCEAN_LIGHT -> Res.drawable.first_session_ocean
    ThemeId.FIRE -> Res.drawable.first_session_fire
    else -> Res.drawable.first_session_forest
}
