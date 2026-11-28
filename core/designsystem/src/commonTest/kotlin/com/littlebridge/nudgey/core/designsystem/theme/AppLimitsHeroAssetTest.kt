package com.littlebridge.nudgey.core.designsystem.theme

import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class AppLimitsHeroAssetTest {

    @Test
    fun forestAndOceanProvideAppLimitsHeroSlot() {
        assertNotNull(ForestThemeAssets.drawable(ThemeAssetSlot.APP_LIMITS_HERO))
        assertNotNull(OceanThemeAssets.drawable(ThemeAssetSlot.APP_LIMITS_HERO))
    }

    @Test
    fun lightAndPlainDoNotProvideAppLimitsHeroSlot() {
        assertNull(LightThemeAssets.drawable(ThemeAssetSlot.APP_LIMITS_HERO))
        assertNull(PlainThemeAssets.drawable(ThemeAssetSlot.APP_LIMITS_HERO))
    }
}
