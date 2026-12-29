package com.littlebridge.nudgey.feature.progress

import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.ThemeId
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.progress_ember_complete
import com.littlebridge.nudgey.localization.progress_ember_empty_body
import com.littlebridge.nudgey.localization.progress_ember_empty_title
import com.littlebridge.nudgey.localization.progress_ember_footer
import com.littlebridge.nudgey.localization.progress_ember_new_stage_title
import com.littlebridge.nudgey.localization.progress_ember_stage_blaze
import com.littlebridge.nudgey.localization.progress_ember_stage_blaze_desc
import com.littlebridge.nudgey.localization.progress_ember_stage_everlasting
import com.littlebridge.nudgey.localization.progress_ember_stage_everlasting_desc
import com.littlebridge.nudgey.localization.progress_ember_stage_flame
import com.littlebridge.nudgey.localization.progress_ember_stage_flame_desc
import com.littlebridge.nudgey.localization.progress_ember_stage_spark
import com.littlebridge.nudgey.localization.progress_ember_stage_spark_desc
import com.littlebridge.nudgey.localization.progress_ember_subtitle
import com.littlebridge.nudgey.localization.progress_ember_title
import com.littlebridge.nudgey.localization.progress_ember_unlock_body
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
    fun `fire is the ember garden`() {
        assertEquals(GardenVariant.EMBER, gardenVariantFor(ThemeId.FIRE))
    }

    @Test
    fun `only forest, ocean and fire open the garden from the journey card`() {
        assertTrue(gardenOpensFromJourney(ThemeId.FOREST))
        assertTrue(gardenOpensFromJourney(ThemeId.OCEAN))
        assertTrue(gardenOpensFromJourney(ThemeId.OCEAN_LIGHT))
        assertTrue(gardenOpensFromJourney(ThemeId.FIRE))
        assertFalse(gardenOpensFromJourney(ThemeId.LIGHT))
        assertFalse(gardenOpensFromJourney(ThemeId.DARK))
        assertFalse(gardenOpensFromJourney(ThemeId.DARK_PLAIN))
    }

    @Test
    fun `all variants have the same four thresholds`() {
        val grove = gardenCopyFor(GardenVariant.GROVE)
        val reef = gardenCopyFor(GardenVariant.REEF)
        val ember = gardenCopyFor(GardenVariant.EMBER)
        assertEquals(listOf(0, 5, 10, 20), grove.stages.map { it.threshold })
        assertEquals(listOf(0, 5, 10, 20), reef.stages.map { it.threshold })
        assertEquals(listOf(0, 5, 10, 20), ember.stages.map { it.threshold })
        assertEquals(4, grove.stages.size)
        assertEquals(4, reef.stages.size)
        assertEquals(4, ember.stages.size)
        assertEquals(gardenStageThresholds, grove.stages.map { it.threshold })
        assertEquals(gardenStageThresholds, reef.stages.map { it.threshold })
        assertEquals(gardenStageThresholds, ember.stages.map { it.threshold })
    }

    @Test
    fun `ember copy uses the ember strings and shared garden asset slots`() {
        val ember = gardenCopyFor(GardenVariant.EMBER)
        assertEquals(Res.string.progress_ember_title, ember.titleRes)
        assertEquals(Res.string.progress_ember_subtitle, ember.subtitleRes)
        assertEquals(Res.string.progress_ember_footer, ember.footerRes)
        assertEquals(Res.string.progress_ember_empty_title, ember.emptyTitleRes)
        assertEquals(Res.string.progress_ember_empty_body, ember.emptyBodyRes)
        assertEquals(Res.string.progress_ember_new_stage_title, ember.newStageTitleRes)
        assertEquals(Res.string.progress_ember_unlock_body, ember.unlockBodyRes)
        assertEquals(Res.string.progress_ember_complete, ember.completeRes)
        assertEquals(
            listOf(
                Res.string.progress_ember_stage_spark,
                Res.string.progress_ember_stage_flame,
                Res.string.progress_ember_stage_blaze,
                Res.string.progress_ember_stage_everlasting,
            ),
            ember.stages.map { it.titleRes },
        )
        assertEquals(
            listOf(
                Res.string.progress_ember_stage_spark_desc,
                Res.string.progress_ember_stage_flame_desc,
                Res.string.progress_ember_stage_blaze_desc,
                Res.string.progress_ember_stage_everlasting_desc,
            ),
            ember.stages.map { it.descriptionRes },
        )
        assertEquals(
            listOf(
                GardenStageArt.Asset(ThemeAssetSlot.GARDEN_CORAL),
                GardenStageArt.Asset(ThemeAssetSlot.GARDEN_JELLYFISH),
                GardenStageArt.Asset(ThemeAssetSlot.GARDEN_MANTA),
                GardenStageArt.Asset(ThemeAssetSlot.GARDEN_TURTLE),
            ),
            ember.stages.map { it.art },
        )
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
