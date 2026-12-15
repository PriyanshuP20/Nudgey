package com.littlebridge.nudgey.feature.progress

import com.littlebridge.nudgey.core.designsystem.component.emberlands.PhoenixStage
import com.littlebridge.nudgey.core.designsystem.theme.ThemeId
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.emberlands_phoenix_egg
import com.littlebridge.nudgey.localization.emberlands_phoenix_evolved
import com.littlebridge.nudgey.localization.emberlands_phoenix_growing
import com.littlebridge.nudgey.localization.emberlands_phoenix_hatchling
import com.littlebridge.nudgey.localization.emberlands_phoenix_young
import com.littlebridge.nudgey.localization.progress_ember_stage_blaze
import com.littlebridge.nudgey.localization.progress_ember_stage_everlasting
import com.littlebridge.nudgey.localization.progress_ember_stage_flame
import com.littlebridge.nudgey.localization.progress_ember_stage_spark
import com.littlebridge.nudgey.localization.progress_garden_stage_coral
import com.littlebridge.nudgey.localization.progress_garden_stage_jellyfish
import com.littlebridge.nudgey.localization.progress_garden_stage_manta
import com.littlebridge.nudgey.localization.progress_garden_stage_reef_rooted
import com.littlebridge.nudgey.localization.progress_garden_stage_turtle
import com.littlebridge.nudgey.localization.progress_light_stage_building
import com.littlebridge.nudgey.localization.progress_light_stage_consistent
import com.littlebridge.nudgey.localization.progress_light_stage_focused
import com.littlebridge.nudgey.localization.progress_light_stage_starter
import com.littlebridge.nudgey.localization.progress_light_stage_steady
import com.littlebridge.nudgey.localization.progress_tree_stage_blooming
import com.littlebridge.nudgey.localization.progress_tree_stage_flourishing
import com.littlebridge.nudgey.localization.progress_tree_stage_growing
import com.littlebridge.nudgey.localization.progress_tree_stage_rooted
import com.littlebridge.nudgey.localization.progress_tree_stage_seedling
import org.jetbrains.compose.resources.StringResource
import kotlin.test.Test
import kotlin.test.assertEquals

class ProgressFormatTest {

    @Test
    fun `fire tree stages use the ember stage names`() {
        assertStages(
            themeId = ThemeId.FIRE,
            expected = mapOf(
                ProgressTreeStage.SEEDLING to Res.string.progress_ember_stage_spark,
                ProgressTreeStage.GROWING to Res.string.progress_ember_stage_flame,
                ProgressTreeStage.FLOURISHING to Res.string.progress_ember_stage_blaze,
                ProgressTreeStage.BLOOMING to Res.string.progress_ember_stage_everlasting,
                ProgressTreeStage.ROOTED to Res.string.progress_ember_stage_everlasting,
            ),
        )
    }

    @Test
    fun `phoenix labels mirror the existing five tree stages`() {
        val expected = mapOf(
            PhoenixStage.EGG to Res.string.emberlands_phoenix_egg,
            PhoenixStage.HATCHLING to Res.string.emberlands_phoenix_hatchling,
            PhoenixStage.YOUNG to Res.string.emberlands_phoenix_young,
            PhoenixStage.GROWING to Res.string.emberlands_phoenix_growing,
            PhoenixStage.EVOLVED to Res.string.emberlands_phoenix_evolved,
        )
        PhoenixStage.entries.forEach { stage ->
            assertEquals(expected.getValue(stage), progressPhoenixStageLabelRes(stage), "$stage")
        }
        // The same stage index the hero passes to ProgressTreeStage.ordinal.
        ProgressTreeStage.entries.forEach { stage ->
            assertEquals(stage.ordinal, PhoenixStage.fromStageIndex(stage.ordinal).ordinal)
        }
    }

    @Test
    fun `forest and charcoal keep the tree stage names`() {
        val tree = mapOf(
            ProgressTreeStage.SEEDLING to Res.string.progress_tree_stage_seedling,
            ProgressTreeStage.GROWING to Res.string.progress_tree_stage_growing,
            ProgressTreeStage.FLOURISHING to Res.string.progress_tree_stage_flourishing,
            ProgressTreeStage.BLOOMING to Res.string.progress_tree_stage_blooming,
            ProgressTreeStage.ROOTED to Res.string.progress_tree_stage_rooted,
        )
        assertStages(ThemeId.FOREST, tree)
        // Charcoal has no identity of its own and keeps the Forest fallback.
        assertStages(ThemeId.DARK, tree)
    }

    @Test
    fun `ocean keeps the tide garden stage names`() {
        val garden = mapOf(
            ProgressTreeStage.SEEDLING to Res.string.progress_garden_stage_coral,
            ProgressTreeStage.GROWING to Res.string.progress_garden_stage_jellyfish,
            ProgressTreeStage.FLOURISHING to Res.string.progress_garden_stage_manta,
            ProgressTreeStage.BLOOMING to Res.string.progress_garden_stage_turtle,
            ProgressTreeStage.ROOTED to Res.string.progress_garden_stage_reef_rooted,
        )
        assertStages(ThemeId.OCEAN, garden)
        assertStages(ThemeId.OCEAN_LIGHT, garden)
    }

    @Test
    fun `neutral themes keep the simple light stage names`() {
        val light = mapOf(
            ProgressTreeStage.SEEDLING to Res.string.progress_light_stage_starter,
            ProgressTreeStage.GROWING to Res.string.progress_light_stage_building,
            ProgressTreeStage.FLOURISHING to Res.string.progress_light_stage_steady,
            ProgressTreeStage.BLOOMING to Res.string.progress_light_stage_focused,
            ProgressTreeStage.ROOTED to Res.string.progress_light_stage_consistent,
        )
        assertStages(ThemeId.LIGHT, light)
        assertStages(ThemeId.DARK_PLAIN, light)
    }

    @Test
    fun `active days tile is affirmative in calm only when there were active days`() {
        // Calm with activity: non-numeric affirmative, never "Not yet".
        assertEquals(
            ActiveDaysTileValue.CALM_PRESENT,
            activeDaysTileValue(showStreakNumbers = false, activeDays = 1),
        )
        assertEquals(
            ActiveDaysTileValue.CALM_PRESENT,
            activeDaysTileValue(showStreakNumbers = false, activeDays = 30),
        )
        // Calm without activity: empty value only here.
        assertEquals(
            ActiveDaysTileValue.EMPTY,
            activeDaysTileValue(showStreakNumbers = false, activeDays = 0),
        )
        assertEquals(
            ActiveDaysTileValue.EMPTY,
            activeDaysTileValue(showStreakNumbers = false, activeDays = -1),
        )
    }

    @Test
    fun `active days tile always shows the fraction when streak numbers show`() {
        assertEquals(
            ActiveDaysTileValue.FRACTION,
            activeDaysTileValue(showStreakNumbers = true, activeDays = 0),
        )
        assertEquals(
            ActiveDaysTileValue.FRACTION,
            activeDaysTileValue(showStreakNumbers = true, activeDays = 7),
        )
    }

    private fun assertStages(
        themeId: ThemeId,
        expected: Map<ProgressTreeStage, StringResource>,
    ) {
        ProgressTreeStage.entries.forEach { stage ->
            assertEquals(
                expected.getValue(stage),
                progressTreeStageLabelRes(themeId, stage),
                "$themeId/$stage",
            )
        }
    }
}
