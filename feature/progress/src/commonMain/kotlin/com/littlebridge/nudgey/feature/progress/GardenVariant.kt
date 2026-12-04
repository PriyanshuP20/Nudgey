package com.littlebridge.nudgey.feature.progress

import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.ThemeId
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.progress_garden_complete
import com.littlebridge.nudgey.localization.progress_garden_empty_body
import com.littlebridge.nudgey.localization.progress_garden_empty_title
import com.littlebridge.nudgey.localization.progress_garden_footer
import com.littlebridge.nudgey.localization.progress_garden_new_stage_title
import com.littlebridge.nudgey.localization.progress_garden_stage_coral
import com.littlebridge.nudgey.localization.progress_garden_stage_coral_desc
import com.littlebridge.nudgey.localization.progress_garden_stage_jellyfish
import com.littlebridge.nudgey.localization.progress_garden_stage_jellyfish_desc
import com.littlebridge.nudgey.localization.progress_garden_stage_manta
import com.littlebridge.nudgey.localization.progress_garden_stage_manta_desc
import com.littlebridge.nudgey.localization.progress_garden_stage_turtle
import com.littlebridge.nudgey.localization.progress_garden_stage_turtle_desc
import com.littlebridge.nudgey.localization.progress_garden_subtitle
import com.littlebridge.nudgey.localization.progress_garden_title
import com.littlebridge.nudgey.localization.progress_garden_unlock_body
import com.littlebridge.nudgey.localization.progress_grove_complete
import com.littlebridge.nudgey.localization.progress_grove_empty_body
import com.littlebridge.nudgey.localization.progress_grove_empty_title
import com.littlebridge.nudgey.localization.progress_grove_footer
import com.littlebridge.nudgey.localization.progress_grove_new_stage_title
import com.littlebridge.nudgey.localization.progress_grove_stage_flourishing_desc
import com.littlebridge.nudgey.localization.progress_grove_stage_growing_desc
import com.littlebridge.nudgey.localization.progress_grove_stage_rooted_desc
import com.littlebridge.nudgey.localization.progress_grove_stage_seedling_desc
import com.littlebridge.nudgey.localization.progress_grove_subtitle
import com.littlebridge.nudgey.localization.progress_grove_title
import com.littlebridge.nudgey.localization.progress_grove_unlock_body
import com.littlebridge.nudgey.localization.progress_tree_stage_flourishing
import com.littlebridge.nudgey.localization.progress_tree_stage_growing
import com.littlebridge.nudgey.localization.progress_tree_stage_rooted
import com.littlebridge.nudgey.localization.progress_tree_stage_seedling
import org.jetbrains.compose.resources.StringResource

/**
 * Garden growth thresholds, shared by every theme. Coral/seedling (0) is the
 * starting state; 5/10/20 are real unlocks and the only celebrations.
 */
internal val gardenStageThresholds = listOf(0, 5, 10, 20)

/**
 * Which garden identity a theme renders. Forest grows the Focus Grove; every
 * other theme — Ocean and the neutral identities alike — keeps the reef.
 */
internal enum class GardenVariant { GROVE, REEF }

/** How a stage is drawn: a procedural Forest tree or an Ocean theme asset. */
internal sealed interface GardenStageArt {
    /** Grove stages are drawn procedurally so the tree can grow within a stage. */
    data class ProceduralTree(val stageIndex: Int) : GardenStageArt

    /** Reef stages keep the theme-painted Ocean artwork. */
    data class Asset(val slot: ThemeAssetSlot) : GardenStageArt
}

internal data class GardenStageCopy(
    val threshold: Int,
    val titleRes: StringResource,
    val descriptionRes: StringResource,
    val art: GardenStageArt,
)

/** All user-facing copy for one garden identity. */
internal data class GardenCopy(
    val titleRes: StringResource,
    val subtitleRes: StringResource,
    val footerRes: StringResource,
    val emptyTitleRes: StringResource,
    val emptyBodyRes: StringResource,
    val newStageTitleRes: StringResource,
    val unlockBodyRes: StringResource,
    val completeRes: StringResource,
    val stages: List<GardenStageCopy>,
)

/**
 * Theme mapping (design §6): only Forest is the Grove. Ocean/Ocean Light and
 * the neutral themes (including the GARDEN deep link) fall back to the Reef.
 */
internal fun gardenVariantFor(themeId: ThemeId): GardenVariant = when (themeId) {
    ThemeId.FOREST -> GardenVariant.GROVE
    ThemeId.OCEAN,
    ThemeId.OCEAN_LIGHT,
    ThemeId.LIGHT,
    ThemeId.DARK,
    ThemeId.DARK_PLAIN,
    -> GardenVariant.REEF
}

/**
 * Forest's Focus Journey card opens the Garden; Ocean keeps its existing
 * entry point. Neutral themes keep opening Profile and only reach the Reef
 * through the deep link.
 */
internal fun gardenOpensFromJourney(themeId: ThemeId): Boolean =
    themeId == ThemeId.FOREST || themeId.isOcean

internal fun gardenCopyFor(variant: GardenVariant): GardenCopy = when (variant) {
    GardenVariant.GROVE -> groveCopy
    GardenVariant.REEF -> reefCopy
}

/** Forest: reuse the tree stage labels, add grove descriptions and copy. */
private val groveCopy = GardenCopy(
    titleRes = Res.string.progress_grove_title,
    subtitleRes = Res.string.progress_grove_subtitle,
    footerRes = Res.string.progress_grove_footer,
    emptyTitleRes = Res.string.progress_grove_empty_title,
    emptyBodyRes = Res.string.progress_grove_empty_body,
    newStageTitleRes = Res.string.progress_grove_new_stage_title,
    unlockBodyRes = Res.string.progress_grove_unlock_body,
    completeRes = Res.string.progress_grove_complete,
    stages = listOf(
        GardenStageCopy(
            threshold = gardenStageThresholds[0],
            titleRes = Res.string.progress_tree_stage_seedling,
            descriptionRes = Res.string.progress_grove_stage_seedling_desc,
            art = GardenStageArt.ProceduralTree(stageIndex = 0),
        ),
        GardenStageCopy(
            threshold = gardenStageThresholds[1],
            titleRes = Res.string.progress_tree_stage_growing,
            descriptionRes = Res.string.progress_grove_stage_growing_desc,
            art = GardenStageArt.ProceduralTree(stageIndex = 1),
        ),
        GardenStageCopy(
            threshold = gardenStageThresholds[2],
            titleRes = Res.string.progress_tree_stage_flourishing,
            descriptionRes = Res.string.progress_grove_stage_flourishing_desc,
            art = GardenStageArt.ProceduralTree(stageIndex = 2),
        ),
        GardenStageCopy(
            threshold = gardenStageThresholds[3],
            titleRes = Res.string.progress_tree_stage_rooted,
            descriptionRes = Res.string.progress_grove_stage_rooted_desc,
            art = GardenStageArt.ProceduralTree(stageIndex = 3),
        ),
    ),
)

/** Ocean: the existing Tide Garden copy, labels and theme assets, unchanged. */
private val reefCopy = GardenCopy(
    titleRes = Res.string.progress_garden_title,
    subtitleRes = Res.string.progress_garden_subtitle,
    footerRes = Res.string.progress_garden_footer,
    emptyTitleRes = Res.string.progress_garden_empty_title,
    emptyBodyRes = Res.string.progress_garden_empty_body,
    newStageTitleRes = Res.string.progress_garden_new_stage_title,
    unlockBodyRes = Res.string.progress_garden_unlock_body,
    completeRes = Res.string.progress_garden_complete,
    stages = listOf(
        GardenStageCopy(
            threshold = gardenStageThresholds[0],
            titleRes = Res.string.progress_garden_stage_coral,
            descriptionRes = Res.string.progress_garden_stage_coral_desc,
            art = GardenStageArt.Asset(ThemeAssetSlot.GARDEN_CORAL),
        ),
        GardenStageCopy(
            threshold = gardenStageThresholds[1],
            titleRes = Res.string.progress_garden_stage_jellyfish,
            descriptionRes = Res.string.progress_garden_stage_jellyfish_desc,
            art = GardenStageArt.Asset(ThemeAssetSlot.GARDEN_JELLYFISH),
        ),
        GardenStageCopy(
            threshold = gardenStageThresholds[2],
            titleRes = Res.string.progress_garden_stage_manta,
            descriptionRes = Res.string.progress_garden_stage_manta_desc,
            art = GardenStageArt.Asset(ThemeAssetSlot.GARDEN_MANTA),
        ),
        GardenStageCopy(
            threshold = gardenStageThresholds[3],
            titleRes = Res.string.progress_garden_stage_turtle,
            descriptionRes = Res.string.progress_garden_stage_turtle_desc,
            art = GardenStageArt.Asset(ThemeAssetSlot.GARDEN_TURTLE),
        ),
    ),
)
