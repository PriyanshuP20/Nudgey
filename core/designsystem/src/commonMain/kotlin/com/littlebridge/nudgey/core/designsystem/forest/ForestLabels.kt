package com.littlebridge.nudgey.core.designsystem.forest

import androidx.compose.runtime.Composable
import com.littlebridge.nudgey.core.domain.forest.ForestSpecies
import com.littlebridge.nudgey.core.domain.forest.ForestStage
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.forest_species_cherry
import com.littlebridge.nudgey.localization.forest_species_maple
import com.littlebridge.nudgey.localization.forest_species_oak
import com.littlebridge.nudgey.localization.forest_species_pine
import com.littlebridge.nudgey.localization.forest_species_willow
import com.littlebridge.nudgey.localization.forest_stage_complete
import com.littlebridge.nudgey.localization.forest_stage_mature
import com.littlebridge.nudgey.localization.forest_stage_sapling
import com.littlebridge.nudgey.localization.forest_stage_seed
import com.littlebridge.nudgey.localization.forest_stage_sprout
import com.littlebridge.nudgey.localization.forest_stage_young
import org.jetbrains.compose.resources.stringResource

@Composable
fun forestSpeciesLabel(species: ForestSpecies): String = stringResource(
    when (species) {
        ForestSpecies.OAK -> Res.string.forest_species_oak
        ForestSpecies.PINE -> Res.string.forest_species_pine
        ForestSpecies.MAPLE -> Res.string.forest_species_maple
        ForestSpecies.CHERRY -> Res.string.forest_species_cherry
        ForestSpecies.WILLOW -> Res.string.forest_species_willow
    },
)

@Composable
fun forestStageLabel(stage: ForestStage): String = stringResource(
    when (stage) {
        ForestStage.SEED -> Res.string.forest_stage_seed
        ForestStage.SPROUT -> Res.string.forest_stage_sprout
        ForestStage.SAPLING -> Res.string.forest_stage_sapling
        ForestStage.YOUNG -> Res.string.forest_stage_young
        ForestStage.MATURE -> Res.string.forest_stage_mature
        ForestStage.COMPLETE -> Res.string.forest_stage_complete
    },
)
