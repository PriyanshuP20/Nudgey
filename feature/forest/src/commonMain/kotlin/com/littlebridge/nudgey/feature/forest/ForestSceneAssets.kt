package com.littlebridge.nudgey.feature.forest

/* Protected prototype texture set; see ForestArtwork.kt and docs/forest/ART_ASSET_INVENTORY.md. */

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import com.littlebridge.nudgey.core.domain.forest.ForestSpecies
import com.littlebridge.nudgey.core.domain.forest.ForestStage
import com.littlebridge.nudgey.feature.forest.resources.Res
import com.littlebridge.nudgey.feature.forest.resources.atmosphere_mist_overlay
import com.littlebridge.nudgey.feature.forest.resources.atmosphere_sun_shafts_day
import com.littlebridge.nudgey.feature.forest.resources.effects_fireflies_cluster
import com.littlebridge.nudgey.feature.forest.resources.effects_firefly_01
import com.littlebridge.nudgey.feature.forest.resources.effects_firefly_02
import com.littlebridge.nudgey.feature.forest.resources.effects_firefly_03
import com.littlebridge.nudgey.feature.forest.resources.effects_firefly_04
import com.littlebridge.nudgey.feature.forest.resources.effects_mist_small
import com.littlebridge.nudgey.feature.forest.resources.effects_selection_ring
import com.littlebridge.nudgey.feature.forest.resources.forest_backdrop_day
import com.littlebridge.nudgey.feature.forest.resources.forest_canopy_oak
import com.littlebridge.nudgey.feature.forest.resources.forest_canopy_willow
import com.littlebridge.nudgey.feature.forest.resources.forest_ground
import com.littlebridge.nudgey.feature.forest.resources.forest_shadow
import com.littlebridge.nudgey.feature.forest.resources.forest_vignette
import com.littlebridge.nudgey.feature.forest.resources.props_boulder_cluster
import com.littlebridge.nudgey.feature.forest.resources.props_broadleaf_shrub
import com.littlebridge.nudgey.feature.forest.resources.props_daisy_patch
import com.littlebridge.nudgey.feature.forest.resources.props_fern
import com.littlebridge.nudgey.feature.forest.resources.props_forest_stones
import com.littlebridge.nudgey.feature.forest.resources.props_grass_patch
import com.littlebridge.nudgey.feature.forest.resources.props_mossy_boulder
import com.littlebridge.nudgey.feature.forest.resources.props_mossy_log
import com.littlebridge.nudgey.feature.forest.resources.props_mossy_stones
import com.littlebridge.nudgey.feature.forest.resources.props_mushrooms_brown
import com.littlebridge.nudgey.feature.forest.resources.props_mushrooms_red
import com.littlebridge.nudgey.feature.forest.resources.props_mushrooms_white
import com.littlebridge.nudgey.feature.forest.resources.props_pink_flower_bush
import com.littlebridge.nudgey.feature.forest.resources.props_pond
import com.littlebridge.nudgey.feature.forest.resources.props_red_bush
import com.littlebridge.nudgey.feature.forest.resources.props_roundleaf_bush
import com.littlebridge.nudgey.feature.forest.resources.props_sapling_large
import com.littlebridge.nudgey.feature.forest.resources.props_sapling_medium
import com.littlebridge.nudgey.feature.forest.resources.props_sapling_small
import com.littlebridge.nudgey.feature.forest.resources.props_stump
import com.littlebridge.nudgey.feature.forest.resources.props_tall_grass
import com.littlebridge.nudgey.feature.forest.resources.props_waterfall
import com.littlebridge.nudgey.feature.forest.resources.props_white_flower_bush
import com.littlebridge.nudgey.feature.forest.resources.props_wildflowers_pink
import com.littlebridge.nudgey.feature.forest.resources.props_young_oak
import com.littlebridge.nudgey.feature.forest.resources.props_young_tree_small
import com.littlebridge.nudgey.feature.forest.resources.trees_cherry_blossom_mature
import com.littlebridge.nudgey.feature.forest.resources.trees_maple_mature
import com.littlebridge.nudgey.feature.forest.resources.trees_oak_mature_alternate
import com.littlebridge.nudgey.feature.forest.resources.trees_pine_mature
import com.littlebridge.nudgey.feature.forest.resources.trees_willow_mature
import com.littlebridge.nudgey.feature.forest.resources.wildlife_bird_perched
import com.littlebridge.nudgey.feature.forest.resources.wildlife_butterfly_blue_01
import com.littlebridge.nudgey.feature.forest.resources.wildlife_butterfly_blue_02
import com.littlebridge.nudgey.feature.forest.resources.wildlife_butterfly_blue_03
import com.littlebridge.nudgey.feature.forest.resources.wildlife_butterfly_blue_04
import com.littlebridge.nudgey.feature.forest.resources.wildlife_deer_fawn
import com.littlebridge.nudgey.feature.forest.resources.wildlife_squirrel
import org.jetbrains.compose.resources.imageResource

internal enum class ForestProp {
    BOULDER,
    MOSSY_BOULDER,
    MOSSY_STONES,
    FOREST_STONES,
    MOSSY_LOG,
    STUMP,
    FERN,
    GRASS,
    TALL_GRASS,
    DAISIES,
    WILDFLOWERS,
    WHITE_FLOWERS,
    PINK_FLOWERS,
    RED_BUSH,
    BROADLEAF_BUSH,
    ROUNDLEAF_BUSH,
    MUSHROOMS_RED,
    MUSHROOMS_BROWN,
    MUSHROOMS_WHITE,
    POND,
    WATERFALL,
    SAPLING,
    SAPLING_MEDIUM,
    SAPLING_LARGE,
    YOUNG_OAK,
    YOUNG_TREE,
}

internal enum class ForestWildlife {
    BUTTERFLY_A,
    BUTTERFLY_B,
    BUTTERFLY_C,
    BUTTERFLY_D,
    BIRD,
    SQUIRREL,
    DEER,
}

internal class ForestSceneAssets(
    val active: ImageBitmap,
    val backdrop: ImageBitmap,
    val canopyOak: ImageBitmap,
    val canopyWillow: ImageBitmap,
    val mature: Map<ForestSpecies, ImageBitmap>,
    val ground: ImageBitmap,
    val shadow: ImageBitmap,
    val vignette: ImageBitmap,
    val sunShafts: ImageBitmap,
    val mist: ImageBitmap,
    val mistSmall: ImageBitmap,
    val fireflies: List<ImageBitmap>,
    val fireflyCluster: ImageBitmap,
    val selectionRing: ImageBitmap,
    val props: Map<ForestProp, ImageBitmap>,
    val wildlife: Map<ForestWildlife, ImageBitmap>,
)

@Composable
internal fun rememberForestSceneAssets(
    activeSpecies: ForestSpecies,
    activeStage: ForestStage,
): ForestSceneAssets {
    val active = forestTreeBitmap(activeSpecies, activeStage)
    val backdrop = imageResource(Res.drawable.forest_backdrop_day)
    val canopyOak = imageResource(Res.drawable.forest_canopy_oak)
    val canopyWillow = imageResource(Res.drawable.forest_canopy_willow)
    val oak = imageResource(Res.drawable.trees_oak_mature_alternate)
    val pine = imageResource(Res.drawable.trees_pine_mature)
    val maple = imageResource(Res.drawable.trees_maple_mature)
    val cherry = imageResource(Res.drawable.trees_cherry_blossom_mature)
    val willow = imageResource(Res.drawable.trees_willow_mature)
    val ground = imageResource(Res.drawable.forest_ground)
    val shadow = imageResource(Res.drawable.forest_shadow)
    val vignette = imageResource(Res.drawable.forest_vignette)
    val sunShafts = imageResource(Res.drawable.atmosphere_sun_shafts_day)
    val mist = imageResource(Res.drawable.atmosphere_mist_overlay)
    val mistSmall = imageResource(Res.drawable.effects_mist_small)
    val firefly1 = imageResource(Res.drawable.effects_firefly_01)
    val firefly2 = imageResource(Res.drawable.effects_firefly_02)
    val firefly3 = imageResource(Res.drawable.effects_firefly_03)
    val firefly4 = imageResource(Res.drawable.effects_firefly_04)
    val fireflyCluster = imageResource(Res.drawable.effects_fireflies_cluster)
    val selectionRing = imageResource(Res.drawable.effects_selection_ring)
    val boulder = imageResource(Res.drawable.props_boulder_cluster)
    val mossyBoulder = imageResource(Res.drawable.props_mossy_boulder)
    val mossyStones = imageResource(Res.drawable.props_mossy_stones)
    val forestStones = imageResource(Res.drawable.props_forest_stones)
    val mossyLog = imageResource(Res.drawable.props_mossy_log)
    val stump = imageResource(Res.drawable.props_stump)
    val fern = imageResource(Res.drawable.props_fern)
    val grass = imageResource(Res.drawable.props_grass_patch)
    val tallGrass = imageResource(Res.drawable.props_tall_grass)
    val daisies = imageResource(Res.drawable.props_daisy_patch)
    val wildflowers = imageResource(Res.drawable.props_wildflowers_pink)
    val whiteFlowers = imageResource(Res.drawable.props_white_flower_bush)
    val pinkFlowers = imageResource(Res.drawable.props_pink_flower_bush)
    val redBush = imageResource(Res.drawable.props_red_bush)
    val broadleafBush = imageResource(Res.drawable.props_broadleaf_shrub)
    val roundleafBush = imageResource(Res.drawable.props_roundleaf_bush)
    val mushroomsRed = imageResource(Res.drawable.props_mushrooms_red)
    val mushroomsBrown = imageResource(Res.drawable.props_mushrooms_brown)
    val mushroomsWhite = imageResource(Res.drawable.props_mushrooms_white)
    val pond = imageResource(Res.drawable.props_pond)
    val waterfall = imageResource(Res.drawable.props_waterfall)
    val sapling = imageResource(Res.drawable.props_sapling_small)
    val saplingMedium = imageResource(Res.drawable.props_sapling_medium)
    val saplingLarge = imageResource(Res.drawable.props_sapling_large)
    val youngOak = imageResource(Res.drawable.props_young_oak)
    val youngTree = imageResource(Res.drawable.props_young_tree_small)
    val bird = imageResource(Res.drawable.wildlife_bird_perched)
    val squirrel = imageResource(Res.drawable.wildlife_squirrel)
    val deer = imageResource(Res.drawable.wildlife_deer_fawn)
    val butterflyA = imageResource(Res.drawable.wildlife_butterfly_blue_01)
    val butterflyB = imageResource(Res.drawable.wildlife_butterfly_blue_02)
    val butterflyC = imageResource(Res.drawable.wildlife_butterfly_blue_03)
    val butterflyD = imageResource(Res.drawable.wildlife_butterfly_blue_04)

    return remember(
        active,
        backdrop,
        canopyOak,
        canopyWillow,
        oak,
        pine,
        maple,
        cherry,
        willow,
        ground,
        shadow,
        vignette,
        sunShafts,
        mist,
        mistSmall,
        firefly1,
        firefly2,
        firefly3,
        firefly4,
        fireflyCluster,
        selectionRing,
        boulder,
        mossyBoulder,
        mossyStones,
        forestStones,
        mossyLog,
        stump,
        fern,
        grass,
        tallGrass,
        daisies,
        wildflowers,
        whiteFlowers,
        pinkFlowers,
        redBush,
        broadleafBush,
        roundleafBush,
        mushroomsRed,
        mushroomsBrown,
        mushroomsWhite,
        pond,
        waterfall,
        sapling,
        saplingMedium,
        saplingLarge,
        youngOak,
        youngTree,
        bird,
        squirrel,
        deer,
        butterflyA,
        butterflyB,
        butterflyC,
        butterflyD,
    ) {
        ForestSceneAssets(
            active = active,
            backdrop = backdrop,
            canopyOak = canopyOak,
            canopyWillow = canopyWillow,
            mature = mapOf(
                ForestSpecies.OAK to oak,
                ForestSpecies.PINE to pine,
                ForestSpecies.MAPLE to maple,
                ForestSpecies.CHERRY to cherry,
                ForestSpecies.WILLOW to willow,
            ),
            ground = ground,
            shadow = shadow,
            vignette = vignette,
            sunShafts = sunShafts,
            mist = mist,
            mistSmall = mistSmall,
            fireflies = listOf(firefly1, firefly2, firefly3, firefly4),
            fireflyCluster = fireflyCluster,
            selectionRing = selectionRing,
            props = mapOf(
                ForestProp.BOULDER to boulder,
                ForestProp.MOSSY_BOULDER to mossyBoulder,
                ForestProp.MOSSY_STONES to mossyStones,
                ForestProp.FOREST_STONES to forestStones,
                ForestProp.MOSSY_LOG to mossyLog,
                ForestProp.STUMP to stump,
                ForestProp.FERN to fern,
                ForestProp.GRASS to grass,
                ForestProp.TALL_GRASS to tallGrass,
                ForestProp.DAISIES to daisies,
                ForestProp.WILDFLOWERS to wildflowers,
                ForestProp.WHITE_FLOWERS to whiteFlowers,
                ForestProp.PINK_FLOWERS to pinkFlowers,
                ForestProp.RED_BUSH to redBush,
                ForestProp.BROADLEAF_BUSH to broadleafBush,
                ForestProp.ROUNDLEAF_BUSH to roundleafBush,
                ForestProp.MUSHROOMS_RED to mushroomsRed,
                ForestProp.MUSHROOMS_BROWN to mushroomsBrown,
                ForestProp.MUSHROOMS_WHITE to mushroomsWhite,
                ForestProp.POND to pond,
                ForestProp.WATERFALL to waterfall,
                ForestProp.SAPLING to sapling,
                ForestProp.SAPLING_MEDIUM to saplingMedium,
                ForestProp.SAPLING_LARGE to saplingLarge,
                ForestProp.YOUNG_OAK to youngOak,
                ForestProp.YOUNG_TREE to youngTree,
            ),
            wildlife = mapOf(
                ForestWildlife.BUTTERFLY_A to butterflyA,
                ForestWildlife.BUTTERFLY_B to butterflyB,
                ForestWildlife.BUTTERFLY_C to butterflyC,
                ForestWildlife.BUTTERFLY_D to butterflyD,
                ForestWildlife.BIRD to bird,
                ForestWildlife.SQUIRREL to squirrel,
                ForestWildlife.DEER to deer,
            ),
        )
    }
}
