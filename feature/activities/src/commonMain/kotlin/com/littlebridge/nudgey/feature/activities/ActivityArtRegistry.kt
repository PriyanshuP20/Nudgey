package com.littlebridge.nudgey.feature.activities

import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.feature.activities.resources.Res as ActivitiesRes
import org.jetbrains.compose.resources.DrawableResource
import com.littlebridge.nudgey.core.designsystem.theme.SharedForestArt

/**
 * Maps the server `art.ref` manifest onto bundled artwork keys (task_12 D-09).
 * Unknown refs fall back to the generic forest artwork; remote images are a
 * later evolution of the contract.
 */
object ActivityArtRegistry {

    fun image(ref: String?): DrawableResource = when (ref) {
        "activity_walk" -> SharedForestArt.walkCard
        "activity_leaves" -> SharedForestArt.leaves
        "activity_stones" -> SharedForestArt.stretch
        "activity_sapling" -> SharedForestArt.sapling
        "activity_sapling_bright" -> SharedForestArt.read
        "activity_sapling_dim" -> SharedForestArt.music
        "activity_sapling_glow" -> SharedForestArt.saplingGlow
        else -> SharedForestArt.backdrop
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
