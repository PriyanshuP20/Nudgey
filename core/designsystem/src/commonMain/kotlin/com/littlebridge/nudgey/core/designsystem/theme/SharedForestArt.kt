package com.littlebridge.nudgey.core.designsystem.theme

import com.littlebridge.nudgey.core.designsystem.resources.Res
import com.littlebridge.nudgey.core.designsystem.resources.forest_leaves_art
import com.littlebridge.nudgey.core.designsystem.resources.forest_music_art
import com.littlebridge.nudgey.core.designsystem.resources.forest_read_art
import com.littlebridge.nudgey.core.designsystem.resources.forest_sapling
import com.littlebridge.nudgey.core.designsystem.resources.forest_sapling_glow
import com.littlebridge.nudgey.core.designsystem.resources.forest_stretch_art
import com.littlebridge.nudgey.core.designsystem.resources.forest_update_backdrop
import com.littlebridge.nudgey.core.designsystem.resources.forest_walk_card
import org.jetbrains.compose.resources.DrawableResource

/**
 * Single copies of the shared Forest artwork.
 *
 * Feature modules used to bundle byte-identical copies of these drawables as
 * their default-theme fallbacks. Keep one copy here and resolve it through
 * [ThemeAssetSlot] / [SharedForestArt] instead of shipping the same PNG in
 * every feature module.
 */
object SharedForestArt {
    val backdrop: DrawableResource get() = Res.drawable.forest_update_backdrop
    val walkCard: DrawableResource get() = Res.drawable.forest_walk_card
    val sapling: DrawableResource get() = Res.drawable.forest_sapling
    val stretch: DrawableResource get() = Res.drawable.forest_stretch_art
    val music: DrawableResource get() = Res.drawable.forest_music_art
    val read: DrawableResource get() = Res.drawable.forest_read_art
    val saplingGlow: DrawableResource get() = Res.drawable.forest_sapling_glow
    val leaves: DrawableResource get() = Res.drawable.forest_leaves_art
}
