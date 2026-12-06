package com.littlebridge.nudgey

import com.littlebridge.nudgey.core.designsystem.theme.ThemeId

/** Baked intro artwork for the shipped Forest identity. */
internal val ForestValuePropositionArt = listOf(
    R.drawable.nudgey_value_prop_1,
    R.drawable.nudgey_value_prop_2,
    R.drawable.nudgey_value_prop_3,
)

/** Baked intro artwork for the Ocean identity (Ocean and Ocean Light). */
internal val OceanValuePropositionArt = listOf(
    R.drawable.nudgey_value_prop_ocean_1,
    R.drawable.nudgey_value_prop_ocean_2,
    R.drawable.nudgey_value_prop_ocean_3,
)

/** Baked intro artwork for the dark Ember identity. */
internal val FireValuePropositionArt = listOf(
    R.drawable.nudgey_value_prop_fire_1,
    R.drawable.nudgey_value_prop_fire_2,
    R.drawable.nudgey_value_prop_fire_3,
)

/**
 * Ocean and Ocean Light use their own full-bleed intro art, Ember uses its
 * volcanic pages, and every other theme keeps the shipped Forest pages. Copy
 * and order are shared.
 */
internal fun valuePropositionArt(themeId: ThemeId): List<Int> = when {
    themeId.isFire -> FireValuePropositionArt
    themeId.isOcean -> OceanValuePropositionArt
    else -> ForestValuePropositionArt
}
