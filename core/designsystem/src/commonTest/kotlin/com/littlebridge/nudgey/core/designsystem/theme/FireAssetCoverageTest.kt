package com.littlebridge.nudgey.core.designsystem.theme

import com.littlebridge.nudgey.core.designsystem.resources.Res
import com.littlebridge.nudgey.core.designsystem.resources.app_limits_hero_forest
import com.littlebridge.nudgey.core.designsystem.resources.first_session_fire
import com.littlebridge.nudgey.core.designsystem.resources.first_session_forest
import com.littlebridge.nudgey.core.designsystem.resources.first_session_ocean
import com.littlebridge.nudgey.core.designsystem.resources.forest_settings_hero_gear
import com.littlebridge.nudgey.core.designsystem.resources.forest_update_backdrop
import com.littlebridge.nudgey.core.designsystem.resources.nudgey_logo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull

/**
 * Guards the Fire art contract: every [ThemeAssetSlot] resolves to Fire artwork
 * so no Fire surface silently falls back to Forest art, and the first-session
 * backdrop is the Fire resource.
 */
class FireAssetCoverageTest {

    @Test
    fun `fire covers every asset slot`() {
        ThemeAssetSlot.entries.forEach { slot ->
            assertNotNull(FireThemeAssets.drawable(slot), "Fire is missing $slot")
        }
    }

    @Test
    fun `fire slots do not reuse forest fallbacks`() {
        val forestSlots = mapOf(
            ThemeAssetSlot.APP_LIMITS_HERO to Res.drawable.app_limits_hero_forest,
            ThemeAssetSlot.SETTINGS_HERO_GEAR to Res.drawable.forest_settings_hero_gear,
            ThemeAssetSlot.UPDATE_HERO to Res.drawable.forest_update_backdrop,
            ThemeAssetSlot.LOGO to Res.drawable.nudgey_logo,
        )
        forestSlots.forEach { (slot, forest) ->
            assertNotEquals(
                forest,
                FireThemeAssets.drawable(slot),
                "Fire $slot fell back to Forest artwork",
            )
        }
    }

    @Test
    fun `fire first session uses the fire backdrop`() {
        assertEquals(Res.drawable.first_session_fire, firstSessionArtDrawable(ThemeId.FIRE))
        assertNotEquals(
            Res.drawable.first_session_forest,
            firstSessionArtDrawable(ThemeId.FIRE),
        )
    }

    @Test
    fun `other themes keep their first session backdrops`() {
        assertEquals(Res.drawable.first_session_ocean, firstSessionArtDrawable(ThemeId.OCEAN))
        assertEquals(Res.drawable.first_session_ocean, firstSessionArtDrawable(ThemeId.OCEAN_LIGHT))
        assertEquals(Res.drawable.first_session_forest, firstSessionArtDrawable(ThemeId.FOREST))
        assertEquals(Res.drawable.first_session_forest, firstSessionArtDrawable(ThemeId.LIGHT))
        assertEquals(Res.drawable.first_session_forest, firstSessionArtDrawable(ThemeId.DARK_PLAIN))
    }
}
