package com.littlebridge.nudgey.feature.forest

/* PROTOTYPE ART ONLY. These 384px composites are not approved production assets.
 * Production replacement/validation: docs/forest/ART_PRODUCTION_SPECIFICATION.md and
 * ./gradlew forestAssetReleaseGate. Do not represent this art as final. */

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.Painter
import com.littlebridge.nudgey.core.domain.forest.ForestSpecies
import com.littlebridge.nudgey.core.domain.forest.ForestStage
import com.littlebridge.nudgey.feature.forest.resources.Res
import com.littlebridge.nudgey.feature.forest.resources.forest_ground
import com.littlebridge.nudgey.feature.forest.resources.forest_oak_0
import com.littlebridge.nudgey.feature.forest.resources.forest_oak_1
import com.littlebridge.nudgey.feature.forest.resources.forest_oak_2
import com.littlebridge.nudgey.feature.forest.resources.forest_oak_3
import com.littlebridge.nudgey.feature.forest.resources.forest_oak_4
import com.littlebridge.nudgey.feature.forest.resources.forest_oak_5
import com.littlebridge.nudgey.feature.forest.resources.forest_pine_0
import com.littlebridge.nudgey.feature.forest.resources.forest_pine_1
import com.littlebridge.nudgey.feature.forest.resources.forest_pine_2
import com.littlebridge.nudgey.feature.forest.resources.forest_pine_3
import com.littlebridge.nudgey.feature.forest.resources.forest_pine_4
import com.littlebridge.nudgey.feature.forest.resources.forest_pine_5
import com.littlebridge.nudgey.feature.forest.resources.forest_maple_0
import com.littlebridge.nudgey.feature.forest.resources.forest_maple_1
import com.littlebridge.nudgey.feature.forest.resources.forest_maple_2
import com.littlebridge.nudgey.feature.forest.resources.forest_maple_3
import com.littlebridge.nudgey.feature.forest.resources.forest_maple_4
import com.littlebridge.nudgey.feature.forest.resources.forest_maple_5
import com.littlebridge.nudgey.feature.forest.resources.forest_cherry_0
import com.littlebridge.nudgey.feature.forest.resources.forest_cherry_1
import com.littlebridge.nudgey.feature.forest.resources.forest_cherry_2
import com.littlebridge.nudgey.feature.forest.resources.forest_cherry_3
import com.littlebridge.nudgey.feature.forest.resources.forest_cherry_4
import com.littlebridge.nudgey.feature.forest.resources.forest_cherry_5
import com.littlebridge.nudgey.feature.forest.resources.forest_willow_0
import com.littlebridge.nudgey.feature.forest.resources.forest_willow_1
import com.littlebridge.nudgey.feature.forest.resources.forest_willow_2
import com.littlebridge.nudgey.feature.forest.resources.forest_willow_3
import com.littlebridge.nudgey.feature.forest.resources.forest_willow_4
import com.littlebridge.nudgey.feature.forest.resources.forest_willow_5
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.imageResource
import org.jetbrains.compose.resources.painterResource

/** Static sprites and the immersive renderer share these resource keys. */
fun forestStageResource(species: ForestSpecies, stage: ForestStage): DrawableResource {
    val stageIndex = stage.ordinal.coerceIn(0, 5)
    return when (species) {
        ForestSpecies.OAK -> when (stageIndex) {
            0 -> Res.drawable.forest_oak_0
            1 -> Res.drawable.forest_oak_1
            2 -> Res.drawable.forest_oak_2
            3 -> Res.drawable.forest_oak_3
            4 -> Res.drawable.forest_oak_4
            else -> Res.drawable.forest_oak_5
        }
        ForestSpecies.PINE -> when (stageIndex) {
            0 -> Res.drawable.forest_pine_0
            1 -> Res.drawable.forest_pine_1
            2 -> Res.drawable.forest_pine_2
            3 -> Res.drawable.forest_pine_3
            4 -> Res.drawable.forest_pine_4
            else -> Res.drawable.forest_pine_5
        }
        ForestSpecies.MAPLE -> when (stageIndex) {
            0 -> Res.drawable.forest_maple_0
            1 -> Res.drawable.forest_maple_1
            2 -> Res.drawable.forest_maple_2
            3 -> Res.drawable.forest_maple_3
            4 -> Res.drawable.forest_maple_4
            else -> Res.drawable.forest_maple_5
        }
        ForestSpecies.CHERRY -> when (stageIndex) {
            0 -> Res.drawable.forest_cherry_0
            1 -> Res.drawable.forest_cherry_1
            2 -> Res.drawable.forest_cherry_2
            3 -> Res.drawable.forest_cherry_3
            4 -> Res.drawable.forest_cherry_4
            else -> Res.drawable.forest_cherry_5
        }
        ForestSpecies.WILLOW -> when (stageIndex) {
            0 -> Res.drawable.forest_willow_0
            1 -> Res.drawable.forest_willow_1
            2 -> Res.drawable.forest_willow_2
            3 -> Res.drawable.forest_willow_3
            4 -> Res.drawable.forest_willow_4
            else -> Res.drawable.forest_willow_5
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

/** Early stages are authored small inside the 384 canvas; scale them for card/hero use. */
fun forestArtScale(stage: ForestStage): Float = when (stage) {
    ForestStage.SEED -> 2.8f
    ForestStage.SPROUT -> 2.0f
    ForestStage.SAPLING -> 1.5f
    ForestStage.YOUNG -> 1.15f
    ForestStage.MATURE, ForestStage.COMPLETE -> 1f
}

@Composable
fun forestGroundPainter(): Painter = painterResource(Res.drawable.forest_ground)
