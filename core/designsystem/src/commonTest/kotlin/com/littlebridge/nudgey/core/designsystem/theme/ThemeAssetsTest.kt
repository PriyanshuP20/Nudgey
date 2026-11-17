package com.littlebridge.nudgey.core.designsystem.theme

import kotlin.test.Test
import kotlin.test.assertNotNull

class ThemeAssetsTest {

    @Test
    fun everyOceanSlotHasArtwork() {
        ThemeAssetSlot.entries.forEach { slot ->
            assertNotNull(OceanThemeAssets.drawable(slot), "Missing Ocean artwork for $slot")
        }
    }
}
