package com.littlebridge.nudgey.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kashif_e.backdrop.Backdrop
import com.kashif_e.backdrop.drawBackdrop
import com.kashif_e.backdrop.effects.blur
import com.kashif_e.backdrop.effects.colorControls
import com.kashif_e.backdrop.effects.lens
import com.kashif_e.backdrop.effects.vibrancy
import com.kashif_e.backdrop.highlight.Highlight
import com.kashif_e.backdrop.shadow.InnerShadow
import com.kashif_e.backdrop.shadow.Shadow
import com.littlebridge.nudgey.core.designsystem.NudgeyGlassLevel
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius

/**
 * Shared backdrop-sampled glass shell.
 *
 * The screen must expose a captured [Backdrop] through `Modifier.layerBackdrop(...)`
 * on its background art; pass the same backdrop here. The recipe matches the
 * Settings/Home glass language: vibrancy, restrained color controls, blur, lens
 * refraction, ambient rim, depth shadow, inner shadow, and a soft diagonal sheen.
 *
 * Keep inner content flat. Do not use this on dense repeated rows or on primary CTAs.
 *
 * [shape] must be a corner-based shape (`RoundedCornerShape`, `CircleShape`, or a
 * custom `CornerBasedShape`); the backdrop lens effect does not support arbitrary shapes.
 */
/**
 * Process-wide hint set by a scrolling surface. While true, glass draws a
 * flat tint instead of a live backdrop blur/lens, which keeps low-end devices
 * close to 60 fps during drag. It is a performance hint only, not user state.
 */
/**
 * Scoped hint from a scrolling surface. Only content inside the provider draws
 * the flat low-RAM fallback; other screens keep live glass.
 */
val LocalGlassSimplified = staticCompositionLocalOf { false }

@Composable
fun Modifier.nudgeyGlassSurface(
    backdrop: Backdrop,
    shape: Shape,
    tintTop: Color,
    tintBottom: Color,
    level: NudgeyGlassLevel = NudgeyGlassLevel.Card,
    blurRadius: Dp = level.blurRadius,
    lensHeight: Dp = level.lensHeight,
    lensAmount: Dp = level.lensAmount,
    brightness: Float = -0.04f,
    contrast: Float = 1.08f,
    saturation: Float = 1.16f,
    shadowRadius: Dp = level.shadowRadius,
    shadowColor: Color = Color.Black.copy(alpha = 0.30f),
    innerShadowRadius: Dp = level.innerShadowRadius,
    innerShadowColor: Color = Color.Black.copy(alpha = 0.18f),
    highlightAlpha: Float = level.highlightAlpha,
    sheenAlpha: Float = level.sheenAlpha,
    veilAlpha: Float = level.veilAlpha,
    border: BorderStroke? = null,
): Modifier {
    if (LocalGlassSimplified.current) {
        // The flat fallback is used while scrolling on low-RAM devices. Keep it
        // opaque enough that cards never read as transparent, and retain a
        // subtle sheen + border so the surface still looks like a glass card.
        val solidTop = tintTop.copy(alpha = tintTop.alpha.coerceAtLeast(0.88f))
        val solidBottom = tintBottom.copy(alpha = tintBottom.alpha.coerceAtLeast(0.92f))
        return this
            .clip(shape)
            .background(Brush.verticalGradient(listOf(solidTop, solidBottom)))
            .drawBehind {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.06f),
                            Color.Transparent,
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height),
                    ),
                )
            }
            .border(1.dp, tintTop.copy(alpha = 0.40f), shape)
    }
    val glass = drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            vibrancy()
            colorControls(
                brightness = brightness,
                contrast = contrast,
                saturation = saturation,
            )
            blur(radius = blurRadius.toPx())
            lens(
                refractionHeight = lensHeight.toPx(),
                refractionAmount = lensAmount.toPx(),
                depthEffect = true,
                chromaticAberration = true,
            )
        },
        highlight = {
            Highlight.Ambient.copy(
                width = 1.dp,
                blurRadius = 1.dp,
                alpha = highlightAlpha,
            )
        },
        shadow = {
            Shadow(
                radius = shadowRadius,
                color = shadowColor,
            )
        },
        innerShadow = {
            InnerShadow(
                radius = innerShadowRadius,
                color = innerShadowColor,
            )
        },
        onDrawSurface = {
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(tintTop, tintBottom),
                ),
            )
            if (sheenAlpha > 0f) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = sheenAlpha), // theme-allow: glass sheen highlight is white by design
                            Color.Transparent,
                        ),
                        center = Offset.Zero,
                        radius = size.width * 0.9f,
                    ),
                )
            }
            if (veilAlpha > 0f) {
                drawRect(Color.White.copy(alpha = veilAlpha))
            }
        },
    )
    val clipped = glass.clip(shape)
    return if (border != null) {
        clipped.border(border, shape)
    } else {
        clipped
    }
}

/**
 * Shared "card" glass recipe used by metric/detail cards. Handles the
 * no-backdrop flat fallback so call sites do not repeat the numeric recipe.
 */
@Composable
fun Modifier.nudgeyCardGlass(
    backdrop: Backdrop?,
    shape: Shape,
    tintTop: Color,
    tintBottom: Color,
): Modifier = if (backdrop != null) {
    nudgeyGlassSurface(
        backdrop = backdrop,
        shape = shape,
        tintTop = tintTop,
        tintBottom = tintBottom,
        blurRadius = 10.dp,
        lensHeight = 12.dp,
        lensAmount = 18.dp,
        shadowRadius = 12.dp,
        shadowColor = Color.Black.copy(alpha = 0.28f),
    )
} else {
    clip(shape).background(tintTop.copy(alpha = 0.9f))
}

/**
 * Compact circular variant for floating back/close/favorite controls.
 * Uses the same captured backdrop as [nudgeyGlassSurface] but with a tighter
 * blur, lens, and shadow so the control keeps its tap-target hierarchy.
 */
@Composable
fun Modifier.nudgeyGlassCircle(
    backdrop: Backdrop,
    tintTop: Color,
    tintBottom: Color,
    level: NudgeyGlassLevel = NudgeyGlassLevel.Control,
    blurRadius: Dp = level.blurRadius,
    lensHeight: Dp = level.lensHeight,
    lensAmount: Dp = level.lensAmount,
    shadowRadius: Dp = level.shadowRadius,
    shadowColor: Color = Color.Black.copy(alpha = 0.30f),
    brightness: Float = -0.04f,
    saturation: Float = 1.16f,
    highlightAlpha: Float = level.highlightAlpha,
): Modifier = nudgeyGlassSurface(
    backdrop = backdrop,
    shape = CircleShape,
    tintTop = tintTop,
    tintBottom = tintBottom,
    level = level,
    blurRadius = blurRadius,
    lensHeight = lensHeight,
    lensAmount = lensAmount,
    brightness = brightness,
    saturation = saturation,
    shadowRadius = shadowRadius,
    shadowColor = shadowColor,
    highlightAlpha = highlightAlpha,
    sheenAlpha = 0f,
    veilAlpha = 0f,
)

/**
 * Compact pill/capsule variant for chips, search fields, and segmented tracks.
 */
@Composable
fun Modifier.nudgeyGlassPill(
    backdrop: Backdrop,
    shape: Shape = RoundedCornerShape(NudgeyRadius.Large),
    tintTop: Color,
    tintBottom: Color,
    level: NudgeyGlassLevel = NudgeyGlassLevel.Pill,
    blurRadius: Dp = level.blurRadius,
    lensHeight: Dp = level.lensHeight,
    lensAmount: Dp = level.lensAmount,
    shadowRadius: Dp = level.shadowRadius,
    shadowColor: Color = Color.Black.copy(alpha = 0.24f),
    highlightAlpha: Float = level.highlightAlpha,
): Modifier = nudgeyGlassSurface(
    backdrop = backdrop,
    shape = shape,
    tintTop = tintTop,
    tintBottom = tintBottom,
    level = level,
    blurRadius = blurRadius,
    lensHeight = lensHeight,
    lensAmount = lensAmount,
    shadowRadius = shadowRadius,
    shadowColor = shadowColor,
    highlightAlpha = highlightAlpha,
    sheenAlpha = 0.06f,
    veilAlpha = 0f,
)

/**
 * Lightweight glass look for repeated rows, cards, menus, and sheets where a
 * live backdrop sample would be too expensive or where no meaningful backdrop
 * exists. Uses a translucent gradient, radial sheen, optional rim, and shadow.
 */
fun Modifier.nudgeyStaticGlass(
    shape: Shape,
    tintTop: Color,
    tintBottom: Color,
    borderBrush: Brush? = null,
    borderWidth: Dp = 1.dp,
    shadowRadius: Dp = 12.dp,
    shadowColor: Color = Color.Black.copy(alpha = 0.24f),
    sheenAlpha: Float = 0.08f,
): Modifier {
    var modifier = this
        .shadow(
            elevation = shadowRadius,
            shape = shape,
            ambientColor = shadowColor,
            spotColor = shadowColor,
        )
        .clip(shape)
        .drawBehind {
            drawRect(
                brush = Brush.verticalGradient(listOf(tintTop, tintBottom)),
            )
            if (sheenAlpha > 0f) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = sheenAlpha), // theme-allow: glass sheen highlight is white by design
                            Color.Transparent,
                        ),
                        center = Offset.Zero,
                        radius = size.width * 0.9f,
                    ),
                )
            }
        }
    if (borderBrush != null) {
        modifier = modifier.border(borderWidth, borderBrush, shape)
    }
    return modifier
}
