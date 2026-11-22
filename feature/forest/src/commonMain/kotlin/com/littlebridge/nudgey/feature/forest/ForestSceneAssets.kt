package com.littlebridge.nudgey.feature.forest

/* Prototype texture set; production art is gated and not yet authored. */

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import com.littlebridge.nudgey.core.domain.forest.ForestSpecies
import com.littlebridge.nudgey.core.domain.forest.ForestStage
import com.littlebridge.nudgey.feature.forest.resources.Res
import com.littlebridge.nudgey.feature.forest.resources.forest_cherry_lod
import com.littlebridge.nudgey.feature.forest.resources.forest_env_bird
import com.littlebridge.nudgey.feature.forest.resources.forest_env_butterfly
import com.littlebridge.nudgey.feature.forest.resources.forest_env_daisies
import com.littlebridge.nudgey.feature.forest.resources.forest_env_deer
import com.littlebridge.nudgey.feature.forest.resources.forest_env_fallen_log
import com.littlebridge.nudgey.feature.forest.resources.forest_env_fern
import com.littlebridge.nudgey.feature.forest.resources.forest_env_flower_bush
import com.littlebridge.nudgey.feature.forest.resources.forest_env_grass
import com.littlebridge.nudgey.feature.forest.resources.forest_env_lantern
import com.littlebridge.nudgey.feature.forest.resources.forest_env_leaf
import com.littlebridge.nudgey.feature.forest.resources.forest_env_mushrooms
import com.littlebridge.nudgey.feature.forest.resources.forest_env_rock_cluster
import com.littlebridge.nudgey.feature.forest.resources.forest_env_squirrel
import com.littlebridge.nudgey.feature.forest.resources.forest_ground
import com.littlebridge.nudgey.feature.forest.resources.forest_maple_lod
import com.littlebridge.nudgey.feature.forest.resources.forest_oak_lod
import com.littlebridge.nudgey.feature.forest.resources.forest_pine_lod
import com.littlebridge.nudgey.feature.forest.resources.forest_shadow
import com.littlebridge.nudgey.feature.forest.resources.forest_sunlight
import com.littlebridge.nudgey.feature.forest.resources.forest_vignette
import com.littlebridge.nudgey.feature.forest.resources.forest_willow_lod
import org.jetbrains.compose.resources.imageResource

internal enum class ForestProp {
    ROCK,
    FERN,
    FLOWERS,
    MUSHROOMS,
    GRASS,
    FALLEN_LOG,
    LANTERN,
    LEAF,
}

internal enum class ForestWildlife {
    BUTTERFLY,
    BIRD,
    DEER,
    SQUIRREL,
}

/** Shared immutable texture set for the scene renderer. Never allocate per tree/frame. */
internal class ForestSceneAssets(
    val active: ImageBitmap,
    val mature: Map<ForestSpecies, ImageBitmap>,
    val lod: Map<ForestSpecies, ImageBitmap>,
    val ground: ImageBitmap,
    val shadow: ImageBitmap,
    val sunlight: ImageBitmap,
    val vignette: ImageBitmap,
    val props: Map<ForestProp, ImageBitmap>,
    val wildlife: Map<ForestWildlife, ImageBitmap>,
)

@Composable
internal fun rememberForestSceneAssets(
    activeSpecies: ForestSpecies,
    activeStage: ForestStage,
): ForestSceneAssets {
    val active = forestTreeBitmap(activeSpecies, activeStage)
    val oak = forestTreeBitmap(ForestSpecies.OAK, ForestStage.COMPLETE)
    val pine = forestTreeBitmap(ForestSpecies.PINE, ForestStage.COMPLETE)
    val maple = forestTreeBitmap(ForestSpecies.MAPLE, ForestStage.COMPLETE)
    val cherry = forestTreeBitmap(ForestSpecies.CHERRY, ForestStage.COMPLETE)
    val willow = forestTreeBitmap(ForestSpecies.WILLOW, ForestStage.COMPLETE)
    val oakLod = imageResource(Res.drawable.forest_oak_lod)
    val pineLod = imageResource(Res.drawable.forest_pine_lod)
    val mapleLod = imageResource(Res.drawable.forest_maple_lod)
    val cherryLod = imageResource(Res.drawable.forest_cherry_lod)
    val willowLod = imageResource(Res.drawable.forest_willow_lod)
    val ground = imageResource(Res.drawable.forest_ground)
    val shadow = imageResource(Res.drawable.forest_shadow)
    val sunlight = imageResource(Res.drawable.forest_sunlight)
    val vignette = imageResource(Res.drawable.forest_vignette)
    val rock = imageResource(Res.drawable.forest_env_rock_cluster)
    val fern = imageResource(Res.drawable.forest_env_fern)
    val flowers = imageResource(Res.drawable.forest_env_flower_bush)
    val mushrooms = imageResource(Res.drawable.forest_env_mushrooms)
    val grass = imageResource(Res.drawable.forest_env_grass)
    val log = imageResource(Res.drawable.forest_env_fallen_log)
    val lantern = imageResource(Res.drawable.forest_env_lantern)
    val leaf = imageResource(Res.drawable.forest_env_leaf)
    val butterfly = imageResource(Res.drawable.forest_env_butterfly)
    val bird = imageResource(Res.drawable.forest_env_bird)
    val deer = imageResource(Res.drawable.forest_env_deer)
    val squirrel = imageResource(Res.drawable.forest_env_squirrel)
    val daisies = imageResource(Res.drawable.forest_env_daisies)

    return remember(
        active,
        oak,
        pine,
        maple,
        cherry,
        willow,
        oakLod,
        pineLod,
        mapleLod,
        cherryLod,
        willowLod,
        ground,
        shadow,
        sunlight,
        vignette,
        rock,
        fern,
        flowers,
        mushrooms,
        grass,
        log,
        lantern,
        leaf,
        butterfly,
        bird,
        deer,
        squirrel,
        daisies,
    ) {
        ForestSceneAssets(
            active = active,
            mature = mapOf(
                ForestSpecies.OAK to oak,
                ForestSpecies.PINE to pine,
                ForestSpecies.MAPLE to maple,
                ForestSpecies.CHERRY to cherry,
                ForestSpecies.WILLOW to willow,
            ),
            lod = mapOf(
                ForestSpecies.OAK to oakLod,
                ForestSpecies.PINE to pineLod,
                ForestSpecies.MAPLE to mapleLod,
                ForestSpecies.CHERRY to cherryLod,
                ForestSpecies.WILLOW to willowLod,
            ),
            ground = ground,
            shadow = shadow,
            sunlight = sunlight,
            vignette = vignette,
            props = mapOf(
                ForestProp.ROCK to rock,
                ForestProp.FERN to fern,
                ForestProp.FLOWERS to flowers,
                ForestProp.MUSHROOMS to mushrooms,
                ForestProp.GRASS to grass,
                ForestProp.FALLEN_LOG to log,
                ForestProp.LANTERN to lantern,
                ForestProp.LEAF to leaf,
            ),
            wildlife = mapOf(
                ForestWildlife.BUTTERFLY to butterfly,
                ForestWildlife.BIRD to bird,
                ForestWildlife.DEER to deer,
                ForestWildlife.SQUIRREL to squirrel,
            ),
        )
    }
}
