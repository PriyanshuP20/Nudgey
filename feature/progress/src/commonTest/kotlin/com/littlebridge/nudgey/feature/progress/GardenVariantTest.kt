package com.littlebridge.nudgey.feature.progress

import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.ThemeId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GardenVariantTest {

    @Test
    fun `forest is the grove and neutral deep links stay reef`() {
        assertEquals(GardenVariant.GROVE, gardenVariantFor(ThemeId.FOREST))
        assertEquals(GardenVariant.REEF, gardenVariantFor(ThemeId.OCEAN))
        assertEquals(GardenVariant.REEF, gardenVariantFor(ThemeId.OCEAN_LIGHT))
        assertEquals(GardenVariant.REEF, gardenVariantFor(ThemeId.LIGHT))
        assertEquals(GardenVariant.REEF, gardenVariantFor(ThemeId.DARK_PLAIN))
    }

    @Test
    fun `only forest and ocean open the garden from the journey card`() {
        assertTrue(gardenOpensFromJourney(ThemeId.FOREST))
        assertTrue(gardenOpensFromJourney(ThemeId.OCEAN))
        assertTrue(gardenOpensFromJourney(ThemeId.OCEAN_LIGHT))
        assertFalse(gardenOpensFromJourney(ThemeId.LIGHT))
        assertFalse(gardenOpensFromJourney(ThemeId.DARK))
        assertFalse(gardenOpensFromJourney(ThemeId.DARK_PLAIN))
    }

    @Test
    fun `both variants have the same four thresholds`() {
        val grove = gardenCopyFor(GardenVariant.GROVE)
        val reef = gardenCopyFor(GardenVariant.REEF)
        assertEquals(listOf(0, 5, 10, 20), grove.stages.map { it.threshold })
        assertEquals(listOf(0, 5, 10, 20), reef.stages.map { it.threshold })
        assertEquals(4, grove.stages.size)
        assertEquals(4, reef.stages.size)
        assertEquals(gardenStageThresholds, grove.stages.map { it.threshold })
        assertEquals(gardenStageThresholds, reef.stages.map { it.threshold })
    }

    @Test
    fun `grove stages are procedural and reef stages keep the theme assets`() {
        val groveArt = gardenCopyFor(GardenVariant.GROVE).stages.map { it.art }
        assertEquals(
            listOf(0, 1, 2, 3).map { GardenStageArt.ProceduralTree(it) },
            groveArt,
        )
        val reefArt = gardenCopyFor(GardenVariant.REEF).stages.map { it.art }
        assertEquals(
            listOf(
                GardenStageArt.Asset(ThemeAssetSlot.GARDEN_CORAL),
                GardenStageArt.Asset(ThemeAssetSlot.GARDEN_JELLYFISH),
                GardenStageArt.Asset(ThemeAssetSlot.GARDEN_MANTA),
                GardenStageArt.Asset(ThemeAssetSlot.GARDEN_TURTLE),
            ),
            reefArt,
        )
    }
}
