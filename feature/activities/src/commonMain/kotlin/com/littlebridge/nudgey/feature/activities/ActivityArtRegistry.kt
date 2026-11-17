package com.littlebridge.nudgey.feature.activities

import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.feature.activities.resources.Res as ActivitiesRes
import com.littlebridge.nudgey.feature.activities.resources.activity_forest
import com.littlebridge.nudgey.feature.activities.resources.activity_leaves
import com.littlebridge.nudgey.feature.activities.resources.activity_sapling
import com.littlebridge.nudgey.feature.activities.resources.activity_sapling_bright
import com.littlebridge.nudgey.feature.activities.resources.activity_sapling_dim
import com.littlebridge.nudgey.feature.activities.resources.activity_sapling_glow
import com.littlebridge.nudgey.feature.activities.resources.activity_stones
import com.littlebridge.nudgey.feature.activities.resources.activity_walk
import org.jetbrains.compose.resources.DrawableResource

/**
 * Maps the server `art.ref` manifest onto bundled artwork keys (task_12 D-09).
 * Unknown refs fall back to the generic forest artwork; remote images are a
 * later evolution of the contract.
 */
object ActivityArtRegistry {

    fun image(ref: String?): DrawableResource = when (ref) {
        "activity_walk" -> ActivitiesRes.drawable.activity_walk
        "activity_leaves" -> ActivitiesRes.drawable.activity_leaves
        "activity_stones" -> ActivitiesRes.drawable.activity_stones
        "activity_sapling" -> ActivitiesRes.drawable.activity_sapling
        "activity_sapling_bright" -> ActivitiesRes.drawable.activity_sapling_bright
        "activity_sapling_dim" -> ActivitiesRes.drawable.activity_sapling_dim
        "activity_sapling_glow" -> ActivitiesRes.drawable.activity_sapling_glow
        else -> ActivitiesRes.drawable.activity_forest
    }

    fun slot(ref: String?): ThemeAssetSlot = when (ref) {
        "activity_walk" -> ThemeAssetSlot.ACTIVITY_WALK
        "activity_leaves" -> ThemeAssetSlot.ACTIVITY_LEAVES
        "activity_stones" -> ThemeAssetSlot.ACTIVITY_STONES
        "activity_sapling" -> ThemeAssetSlot.ACTIVITY_SAPLING
        "activity_sapling_bright" -> ThemeAssetSlot.ACTIVITY_SAPLING_BRIGHT
        "activity_sapling_dim" -> ThemeAssetSlot.ACTIVITY_SAPLING_DIM
        "activity_sapling_glow" -> ThemeAssetSlot.ACTIVITY_SAPLING_GLOW
        else -> ThemeAssetSlot.ACTIVITY_FOREST
    }
}
