package com.littlebridge.nudgey.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import com.littlebridge.nudgey.core.designsystem.resources.Res
import com.littlebridge.nudgey.core.designsystem.resources.ocean_backdrop
import org.jetbrains.compose.resources.painterResource

/**
 * Ocean uses a bundled deep-water scene (surface rays + reef floor) rather than
 * a flat gradient. ContentScale.Crop in the host screens keeps the composition
 * anchored while the glass overlays preserve text contrast.
 *
 * The slot is kept in the signature so a future theme can provide per-surface
 * crops (for example a calmer Focus-only image) without touching callers.
 */
@Composable
internal fun rememberOceanBackdrop(slot: BackdropSlot): Painter {
    val resource = when (slot) {
        BackdropSlot.LOGIN,
        BackdropSlot.HOME,
        BackdropSlot.FOCUS,
        BackdropSlot.PROGRESS,
        BackdropSlot.MISSIONS,
        BackdropSlot.SETTINGS,
        BackdropSlot.SPLASH,
        -> Res.drawable.ocean_backdrop
    }
    return painterResource(resource)
}
