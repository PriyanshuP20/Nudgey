package com.littlebridge.nudgey.feature.forest

/* PROTOTYPE ART ONLY. The starter sprite set is classified prototype material.
 * Production replacement/validation: docs/forest/ART_PRODUCTION_SPECIFICATION.md and
 * ./gradlew forestAssetReleaseGate. Do not represent this art as final. */

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.Painter
import com.littlebridge.nudgey.core.domain.forest.ForestSpecies
import com.littlebridge.nudgey.core.domain.forest.ForestStage
import com.littlebridge.nudgey.feature.forest.resources.Res
import com.littlebridge.nudgey.feature.forest.resources.forest_backdrop_day
import com.littlebridge.nudgey.feature.forest.resources.forest_ground
import com.littlebridge.nudgey.feature.forest.resources.props_sapling_large
import com.littlebridge.nudgey.feature.forest.resources.props_sapling_small
import com.littlebridge.nudgey.feature.forest.resources.props_young_tree_small
import com.littlebridge.nudgey.feature.forest.resources.trees_cherry_blossom_mature
import com.littlebridge.nudgey.feature.forest.resources.trees_maple_mature
import com.littlebridge.nudgey.feature.forest.resources.trees_oak_mature
import com.littlebridge.nudgey.feature.forest.resources.trees_oak_mature_alternate
import com.littlebridge.nudgey.feature.forest.resources.trees_oak_sapling
import com.littlebridge.nudgey.feature.forest.resources.trees_oak_seed
import com.littlebridge.nudgey.feature.forest.resources.trees_oak_sprout
import com.littlebridge.nudgey.feature.forest.resources.trees_oak_young
import com.littlebridge.nudgey.feature.forest.resources.trees_pine_mature
import com.littlebridge.nudgey.feature.forest.resources.trees_willow_mature
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.imageResource
import org.jetbrains.compose.resources.painterResource

/**
 * The starter pack only ships an authored five-stage oak sequence. Other species have mature
 * trees, so their early stages use the pack's generic saplings until species growth art exists.
 * This is an intentional prototype limitation, not a species claim.
 */
fun forestStageResource(species: ForestSpecies, stage: ForestStage): DrawableResource =
    when (species) {
        ForestSpecies.OAK -> when (stage) {
            ForestStage.SEED -> Res.drawable.trees_oak_seed
            ForestStage.SPROUT -> Res.drawable.trees_oak_sprout
            ForestStage.SAPLING -> Res.drawable.trees_oak_sapling
            ForestStage.YOUNG -> Res.drawable.trees_oak_young
            ForestStage.MATURE -> Res.drawable.trees_oak_mature
            ForestStage.COMPLETE -> Res.drawable.trees_oak_mature_alternate
        }
        ForestSpecies.PINE,
        ForestSpecies.MAPLE,
        ForestSpecies.CHERRY,
        ForestSpecies.WILLOW,
        -> when (stage) {
            ForestStage.SEED -> Res.drawable.props_sapling_small
            ForestStage.SPROUT -> Res.drawable.props_sapling_small
            ForestStage.SAPLING -> Res.drawable.props_sapling_large
            ForestStage.YOUNG -> Res.drawable.props_young_tree_small
            ForestStage.MATURE,
            ForestStage.COMPLETE,
            -> when (species) {
                ForestSpecies.PINE -> Res.drawable.trees_pine_mature
                ForestSpecies.MAPLE -> Res.drawable.trees_maple_mature
                ForestSpecies.CHERRY -> Res.drawable.trees_cherry_blossom_mature
                ForestSpecies.WILLOW -> Res.drawable.trees_willow_mature
                ForestSpecies.OAK -> Res.drawable.trees_oak_mature
            }
        }
    }

@Composable
fun forestTreePainter(species: ForestSpecies, stage: ForestStage): Painter =
    painterResource(forestStageResource(species, stage))

@Composable
fun forestTreeBitmap(species: ForestSpecies, stage: ForestStage): ImageBitmap =
    imageResource(forestStageResource(species, stage))

@Composable
fun forestMaturePainter(species: ForestSpecies): Painter =
    forestTreePainter(species, ForestStage.COMPLETE)

/** Early stages are visually smaller inside the same card slot. */
fun forestArtScale(stage: ForestStage): Float = when (stage) {
    ForestStage.SEED -> 0.42f
    ForestStage.SPROUT -> 0.56f
    ForestStage.SAPLING -> 0.74f
    ForestStage.YOUNG -> 0.90f
    ForestStage.MATURE, ForestStage.COMPLETE -> 1f
}

@Composable
fun forestGroundPainter(): Painter = painterResource(Res.drawable.forest_ground)

@Composable
fun forestBackdropPainter(): Painter = painterResource(Res.drawable.forest_backdrop_day)
