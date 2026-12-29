package com.littlebridge.nudgey.core.designsystem.component.emberlands

// theme-allow: Emberlands scenery is an original material-shaded world. Warm
// surfaces come from the Fire palette; crystal violet/turquoise and obsidian
// are intentionally fixed art materials, not UI theme tokens.
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.component.LocalNudgeyLowRam
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.NudgeyPalette
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import kotlin.math.cos
import kotlin.math.sin

private data class SceneCrystal(
    val x: Float,
    val y: Float,
    val scale: Float,
    val color: Color,
    val lean: Float,
)

private data class SceneMushroom(
    val x: Float,
    val y: Float,
    val scale: Float,
    val color: Color,
)

private data class SceneIsland(
    val x: Float,
    val y: Float,
    val width: Float,
    val phase: Float,
)

private data class SceneEmber(
    val x: Float,
    val phase: Float,
    val radius: Float,
    val speed: Float,
)

private class SceneArtwork(
    val size: Size,
    val variant: EmberlandsSceneVariant,
    val palette: NudgeyPalette,
    val sky: Brush,
    val volcano: Path,
    val volcanoGlow: Brush,
    val ridges: List<Path>,
    val ridgeAlphas: List<Float>,
    val river: Path,
    val riverGlow: Brush,
    val foreground: Path,
    val gateLeft: Path,
    val gateRight: Path,
    val gateArch: Path,
    val crystals: List<SceneCrystal>,
    val mushrooms: List<SceneMushroom>,
    val islands: List<SceneIsland>,
    val embers: List<SceneEmber>,
    val fog: Brush,
)

private class SceneCache {
    private var artwork: SceneArtwork? = null

    fun get(
        size: Size,
        variant: EmberlandsSceneVariant,
        palette: NudgeyPalette,
    ): SceneArtwork {
        val cached = artwork
        if (cached != null && cached.size == size && cached.variant == variant && cached.palette == palette) {
            return cached
        }
        return buildScene(size, variant, palette).also { artwork = it }
    }
}

/**
 * The living Emberlands backdrop. One Canvas paints the volcanic kingdom:
 * distant volcano, layered obsidian ridges, a flowing lava river, floating
 * islands, crystal clusters, mushrooms, fog and sparse embers. Static geometry
 * and gradients are cached per size/variant/palette; the animation phase is
 * read only in the draw pass, so the host screen never recomposes per frame.
 *
 * The same scene serves every Fire surface with a variant-specific composition;
 * Settings keeps a restrained version and no creatures are embedded here.
 */
@Composable
fun EmberlandsScene(
    variant: EmberlandsSceneVariant,
    modifier: Modifier = Modifier,
    alpha: Float = 1f,
    animate: Boolean = true,
    tag: String = "emberlands_scene_${variant.name.lowercase()}",
) {
    val theme = nudgeyTheme()
    if (!theme.id.isFire) return
    val palette = theme.palette
    val reduceMotion = rememberReduceMotion()
    val lowRam = LocalNudgeyLowRam.current
    val live = animate && !reduceMotion && !lowRam
    val phaseState = if (live) {
        rememberInfiniteTransition(label = "emberlandsScene_$variant").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = NudgeyMotion.Ambient.Embers,
                    easing = LinearEasing,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "emberlandsPhase",
        )
    } else {
        null
    }
    val cache = remember { SceneCache() }

    Canvas(
        modifier = modifier.testTag(tag),
    ) {
        val scene = cache.get(this.size, variant, palette)
        val phase = phaseState?.value ?: 0.32f
        drawScene(scene, phase, alpha)
    }
}

private fun buildScene(
    size: Size,
    variant: EmberlandsSceneVariant,
    palette: NudgeyPalette,
): SceneArtwork {
    val w = size.width
    val h = size.height
    val horizon = h * 0.62f
    val settings = variant == EmberlandsSceneVariant.SETTINGS
    val sky = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF120B0A),
            Color(0xFF24100D),
            Color(0xFF4A1A11),
            palette.accent.copy(alpha = 0.42f),
        ),
        startY = 0f,
        endY = horizon,
    )
    val volcano = Path().apply {
        moveTo(w * 0.02f, horizon)
        lineTo(w * 0.16f, h * 0.42f)
        lineTo(w * 0.24f, h * 0.48f)
        lineTo(w * 0.34f, h * 0.37f)
        lineTo(w * 0.43f, h * 0.46f)
        lineTo(w * 0.52f, h * 0.40f)
        lineTo(w * 0.64f, horizon)
        close()
    }
    val volcanoGlow = Brush.radialGradient(
        colors = listOf(
            palette.accentTertiary.copy(alpha = 0.42f),
            palette.accent.copy(alpha = 0.14f),
            Color.Transparent,
        ),
        center = Offset(w * 0.33f, h * 0.38f),
        radius = w * 0.34f,
    )
    val ridges = listOf(
        Path().apply {
            moveTo(0f, h * 0.64f)
            lineTo(w * 0.10f, h * 0.52f)
            lineTo(w * 0.22f, h * 0.60f)
            lineTo(w * 0.38f, h * 0.50f)
            lineTo(w * 0.52f, h * 0.61f)
            lineTo(w * 0.70f, h * 0.51f)
            lineTo(w * 0.84f, h * 0.60f)
            lineTo(w, h * 0.53f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        },
        Path().apply {
            moveTo(0f, h * 0.72f)
            lineTo(w * 0.14f, h * 0.61f)
            lineTo(w * 0.30f, h * 0.69f)
            lineTo(w * 0.48f, h * 0.59f)
            lineTo(w * 0.66f, h * 0.70f)
            lineTo(w * 0.82f, h * 0.62f)
            lineTo(w, h * 0.70f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        },
        Path().apply {
            moveTo(0f, h * 0.80f)
            lineTo(w * 0.18f, h * 0.70f)
            lineTo(w * 0.38f, h * 0.78f)
            lineTo(w * 0.58f, h * 0.68f)
            lineTo(w * 0.78f, h * 0.79f)
            lineTo(w, h * 0.72f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        },
    )
    val river = Path().apply {
        moveTo(w * 0.18f, h * 0.90f)
        cubicTo(w * 0.30f, h * 0.82f, w * 0.40f, h * 0.86f, w * 0.48f, h * 0.76f)
        cubicTo(w * 0.58f, h * 0.65f, w * 0.66f, h * 0.70f, w * 0.80f, h * 0.58f)
        cubicTo(w * 0.88f, h * 0.52f, w * 0.94f, h * 0.56f, w, h * 0.50f)
        lineTo(w, h)
        lineTo(0f, h)
        lineTo(0f, h * 0.92f)
        close()
    }
    val riverGlow = Brush.verticalGradient(
        colors = listOf(
            palette.accentTertiary.copy(alpha = 0.10f),
            palette.accent.copy(alpha = 0.55f),
            palette.accentSecondary.copy(alpha = 0.18f),
        ),
        startY = h * 0.58f,
        endY = h,
    )
    val foreground = Path().apply {
        moveTo(0f, h * 0.93f)
        cubicTo(w * 0.12f, h * 0.88f, w * 0.22f, h * 0.97f, w * 0.34f, h * 0.92f)
        cubicTo(w * 0.46f, h * 0.87f, w * 0.58f, h * 0.98f, w * 0.70f, h * 0.93f)
        cubicTo(w * 0.82f, h * 0.89f, w * 0.92f, h * 0.97f, w, h * 0.93f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    val gateLeft = Path().apply {
        moveTo(w * 0.20f, h * 0.88f)
        lineTo(w * 0.22f, h * 0.58f)
        lineTo(w * 0.28f, h * 0.54f)
        lineTo(w * 0.30f, h * 0.88f)
        close()
    }
    val gateRight = Path().apply {
        moveTo(w * 0.70f, h * 0.88f)
        lineTo(w * 0.72f, h * 0.58f)
        lineTo(w * 0.78f, h * 0.54f)
        lineTo(w * 0.80f, h * 0.88f)
        close()
    }
    val gateArch = Path().apply {
        moveTo(w * 0.22f, h * 0.58f)
        cubicTo(w * 0.34f, h * 0.38f, w * 0.66f, h * 0.38f, w * 0.78f, h * 0.58f)
        lineTo(w * 0.74f, h * 0.61f)
        cubicTo(w * 0.63f, h * 0.45f, w * 0.37f, h * 0.45f, w * 0.26f, h * 0.61f)
        close()
    }
    val crystals = listOf(
        SceneCrystal(w * 0.10f, h * 0.78f, 1.0f, EmberCrystalViolet, -0.12f),
        SceneCrystal(w * 0.15f, h * 0.82f, 0.65f, EmberCrystalAqua, 0.16f),
        SceneCrystal(w * 0.88f, h * 0.74f, 0.9f, EmberCrystalAqua, 0.10f),
        SceneCrystal(w * 0.93f, h * 0.80f, 0.55f, EmberCrystalViolet, -0.18f),
        SceneCrystal(w * 0.72f, h * 0.86f, 0.5f, palette.accentTertiary, 0.12f),
    )
    val mushrooms = listOf(
        SceneMushroom(w * 0.07f, h * 0.87f, 0.8f, EmberMushroomMint),
        SceneMushroom(w * 0.20f, h * 0.90f, 0.55f, EmberCrystalAqua),
        SceneMushroom(w * 0.82f, h * 0.90f, 0.7f, EmberMushroomMint),
        SceneMushroom(w * 0.92f, h * 0.87f, 0.5f, EmberCrystalViolet),
    )
    val islands = listOf(
        SceneIsland(w * 0.72f, h * 0.26f, w * 0.18f, 0.10f),
        SceneIsland(w * 0.28f, h * 0.33f, w * 0.12f, 0.55f),
        SceneIsland(w * 0.88f, h * 0.40f, w * 0.10f, 0.80f),
    )
    val embers = List(if (settings) 7 else 15) { index ->
        SceneEmber(
            x = ((index * 0.173f + 0.04f) % 1f),
            phase = (index * 0.137f) % 1f,
            radius = 1.2f + (index % 4) * 0.7f,
            speed = 0.22f + (index % 5) * 0.06f,
        )
    }
    val fog = Brush.verticalGradient(
        colors = listOf(
            Color.Transparent,
            palette.accentSecondary.copy(alpha = 0.055f),
            Color.Transparent,
        ),
        startY = h * 0.46f,
        endY = h * 0.72f,
    )
    return SceneArtwork(
        size = size,
        variant = variant,
        palette = palette,
        sky = sky,
        volcano = volcano,
        volcanoGlow = volcanoGlow,
        ridges = ridges,
        ridgeAlphas = if (settings) listOf(0.55f, 0.50f, 0.55f) else listOf(0.55f, 0.64f, 0.78f),
        river = river,
        riverGlow = riverGlow,
        foreground = foreground,
        gateLeft = gateLeft,
        gateRight = gateRight,
        gateArch = gateArch,
        crystals = crystals,
        mushrooms = mushrooms,
        islands = islands,
        embers = embers,
        fog = fog,
    )
}

private fun DrawScope.drawScene(
    scene: SceneArtwork,
    phase: Float,
    alpha: Float,
) {
    val w = scene.size.width
    val h = scene.size.height
    val wave = phase * 6.2832f
    val calm = scene.variant == EmberlandsSceneVariant.FOCUS ||
        scene.variant == EmberlandsSceneVariant.SETTINGS

    drawRect(brush = scene.sky, alpha = alpha)
    drawCircle(
        brush = scene.volcanoGlow,
        radius = w * 0.34f,
        center = Offset(w * 0.33f, h * 0.38f),
        alpha = alpha,
    )
    drawPath(scene.volcano, color = Color(0xFF21100C), alpha = alpha)
    // Crater glow and lava veins on the distant volcano.
    drawCircle(
        color = scene.palette.accent.copy(alpha = 0.35f),
        radius = w * 0.035f,
        center = Offset(w * 0.33f, h * 0.37f),
    )
    repeat(3) { index ->
        drawLine(
            color = scene.palette.accent.copy(alpha = 0.32f),
            start = Offset(w * 0.33f, h * 0.38f + index * h * 0.02f),
            end = Offset(w * (0.26f - index * 0.02f), h * (0.48f + index * 0.03f)),
            strokeWidth = w * 0.006f,
        )
    }

    scene.ridges.forEachIndexed { index, ridge ->
        val parallax = if (calm) 0f else sin(wave * 0.5f + index) * w * 0.004f * (index + 1)
        withTransform({ translate(parallax, 0f) }) {
            drawPath(
                path = ridge,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF2A1712).copy(alpha = scene.ridgeAlphas[index]),
                        Color(0xFF120B09).copy(alpha = scene.ridgeAlphas[index]),
                    ),
                    startY = h * 0.5f,
                    endY = h,
                ),
                alpha = alpha,
            )
        }
    }

    // Lava river + slow flow highlights.
    drawPath(scene.river, brush = scene.riverGlow, alpha = alpha)
    repeat(9) { index ->
        val offset = (phase * 0.55f + index * 0.11f) % 1f
        val y = h * (0.92f - offset * 0.30f)
        val x = w * (0.18f + offset * 0.62f)
        drawLine(
            color = scene.palette.accentTertiary.copy(alpha = 0.32f),
            start = Offset(x, y),
            end = Offset(x + w * 0.10f, y - h * 0.012f),
            strokeWidth = w * 0.007f,
        )
    }

    // Floating islands with crystal clusters.
    scene.islands.forEachIndexed { index, island ->
        val bob = if (calm) 0f else sin(wave + island.phase * 6.2832f) * h * 0.008f
        withTransform({ translate(0f, bob) }) {
            drawOval(
                color = Color(0xFF20110D).copy(alpha = 0.95f),
                topLeft = Offset(island.x - island.width / 2f, island.y),
                size = Size(island.width, island.width * 0.18f),
            )
            drawOval(
                color = scene.palette.accent.copy(alpha = 0.10f),
                topLeft = Offset(island.x - island.width * 0.55f, island.y + island.width * 0.04f),
                size = Size(island.width * 1.1f, island.width * 0.25f),
            )
            repeat(3) { crystal ->
                val cx = island.x + (crystal - 1) * island.width * 0.16f
                drawCrystal(
                    center = Offset(cx, island.y + island.width * 0.02f),
                    height = island.width * (0.20f + crystal * 0.04f),
                    color = if (crystal % 2 == 0) EmberCrystalAqua else EmberCrystalViolet,
                    pulse = 0.55f + 0.25f * sin(wave * 1.7f + index),
                )
            }
        }
    }

    // Temple / gate variants.
    if (scene.variant == EmberlandsSceneVariant.FOCUS) {
        drawSanctuary(scene, alpha)
    }
    if (scene.variant == EmberlandsSceneVariant.APP_LIMITS) {
        drawGate(scene, alpha, wave)
    }

    // Rare environmental life: one small creature on the exploration/quest
    // surfaces, never in Settings or the calm Focus sanctuary.
    if (!calm && scene.variant != EmberlandsSceneVariant.SPLASH) {
        val creature = when (scene.variant) {
            EmberlandsSceneVariant.HOME -> EmberlandsCreature.VOLCANIC_BIRD
            EmberlandsSceneVariant.ACTIVITIES -> EmberlandsCreature.CRYSTAL_MOTH
            EmberlandsSceneVariant.MISSIONS -> EmberlandsCreature.MAGMA_BEETLE
            EmberlandsSceneVariant.PROGRESS -> EmberlandsCreature.VOLCANIC_BIRD
            else -> null
        }
        if (creature != null) {
            val faunaCenter = when (scene.variant) {
                EmberlandsSceneVariant.ACTIVITIES -> Offset(w * 0.82f, h * 0.66f)
                EmberlandsSceneVariant.MISSIONS -> Offset(w * 0.16f, h * 0.72f)
                EmberlandsSceneVariant.PROGRESS -> Offset(w * 0.84f, h * 0.34f)
                else -> Offset(w * 0.14f, h * 0.58f)
            }
            drawFauna(
                creature = creature,
                center = faunaCenter,
                extent = w * 0.055f,
                phase = phase,
                palette = scene.palette,
            )
        }
    }

    drawRect(brush = scene.fog, alpha = alpha * 0.8f)

    scene.crystals.forEach { crystal ->
        val pulse = 0.55f + 0.35f * sin(wave * 1.3f + crystal.x)
        drawCrystal(
            center = Offset(crystal.x, crystal.y),
            height = w * 0.10f * crystal.scale,
            color = crystal.color,
            pulse = pulse,
            lean = crystal.lean,
        )
    }
    scene.mushrooms.forEachIndexed { index, mushroom ->
        val sway = if (calm) 0f else sin(wave * 0.8f + index) * 3f
        withTransform({ rotate(sway, pivot = Offset(mushroom.x, mushroom.y)) }) {
            drawMushroom(mushroom, alpha)
        }
    }

    drawPath(scene.foreground, color = Color(0xFF0A0605).copy(alpha = 0.96f), alpha = alpha)
    drawOval(
        color = scene.palette.accent.copy(alpha = 0.10f),
        topLeft = Offset(w * 0.30f, h * 0.93f),
        size = Size(w * 0.40f, h * 0.05f),
    )

    // Sparse drifting embers. Focus/Settings keep the field calmer.
    val emberCount = if (calm) scene.embers.size / 2 else scene.embers.size
    repeat(emberCount) { index ->
        val ember = scene.embers[index]
        val rise = (phase * ember.speed + ember.phase) % 1f
        val x = w * ember.x + sin(wave * 1.2f + ember.phase * 6.28f) * w * 0.012f
        val y = h * (0.94f - rise * 0.72f)
        val twinkle = 0.5f + 0.5f * sin(wave * 2.0f + ember.phase * 6.28f)
        drawCircle(
            color = scene.palette.accentTertiary.copy(alpha = 0.42f * twinkle),
            radius = ember.radius.dp.toPx(),
            center = Offset(x, y),
        )
        drawCircle(
            color = scene.palette.accent.copy(alpha = 0.12f * twinkle),
            radius = ember.radius.dp.toPx() * 3.2f,
            center = Offset(x, y),
        )
    }
}

internal fun DrawScope.drawCrystal(
    center: Offset,
    height: Float,
    color: Color,
    pulse: Float,
    lean: Float = 0f,
) {
    val width = height * 0.42f
    withTransform({ rotate(lean * 18f, pivot = center) }) {
        drawCircle(
            color = color.copy(alpha = 0.10f * pulse),
            radius = height * 0.85f,
            center = center,
        )
        val crystal = Path().apply {
            moveTo(center.x, center.y - height)
            lineTo(center.x + width / 2f, center.y - height * 0.30f)
            lineTo(center.x + width * 0.30f, center.y + height * 0.30f)
            lineTo(center.x, center.y + height * 0.52f)
            lineTo(center.x - width * 0.30f, center.y + height * 0.30f)
            lineTo(center.x - width / 2f, center.y - height * 0.30f)
            close()
        }
        drawPath(
            crystal,
            brush = Brush.linearGradient(
                colors = listOf(
                    color.copy(alpha = 0.92f * pulse),
                    color.copy(alpha = 0.30f * pulse),
                ),
                start = Offset(center.x, center.y - height),
                end = Offset(center.x, center.y + height * 0.52f),
            ),
        )
        drawPath(
            crystal,
            color = Color.White.copy(alpha = 0.22f * pulse),
            style = Stroke(height * 0.028f),
        )
        drawLine(
            color = Color.White.copy(alpha = 0.30f * pulse),
            start = Offset(center.x, center.y - height * 0.72f),
            end = Offset(center.x - width * 0.10f, center.y + height * 0.16f),
            strokeWidth = height * 0.022f,
        )
    }
}

private fun DrawScope.drawMushroom(
    mushroom: SceneMushroom,
    alpha: Float,
) {
    val height = 0.085f * size.height * mushroom.scale
    val capWidth = height * 0.95f
    drawLine(
        color = Color(0xFFD8C4A8).copy(alpha = 0.50f * alpha),
        start = Offset(mushroom.x, mushroom.y),
        end = Offset(mushroom.x + height * 0.08f, mushroom.y - height),
        strokeWidth = height * 0.14f,
    )
    drawOval(
        color = mushroom.color.copy(alpha = 0.62f * alpha),
        topLeft = Offset(mushroom.x - capWidth / 2f, mushroom.y - height * 1.18f),
        size = Size(capWidth, height * 0.52f),
    )
    drawOval(
        color = Color.White.copy(alpha = 0.20f * alpha),
        topLeft = Offset(mushroom.x - capWidth * 0.22f, mushroom.y - height * 1.08f),
        size = Size(capWidth * 0.22f, height * 0.10f),
    )
}

private fun DrawScope.drawSanctuary(scene: SceneArtwork, alpha: Float) {
    val w = scene.size.width
    val h = scene.size.height
    // A slim stone arch and two pillars frame the focus ring. Deliberately no
    // giant roof: the timer stays the visual anchor and the scene stays calm.
    val arch = Path().apply {
        moveTo(w * 0.16f, h * 0.46f)
        cubicTo(w * 0.32f, h * 0.29f, w * 0.68f, h * 0.29f, w * 0.84f, h * 0.46f)
    }
    drawPath(
        arch,
        color = Color(0xFF1C100D).copy(alpha = 0.90f * alpha),
        style = Stroke(w * 0.016f),
    )
    drawPath(
        arch,
        color = scene.palette.accent.copy(alpha = 0.30f * alpha),
        style = Stroke(w * 0.004f),
    )
    listOf(0.17f, 0.83f).forEach { x ->
        drawRect(
            color = Color(0xFF21120E).copy(alpha = 0.88f * alpha),
            topLeft = Offset(w * x - w * 0.012f, h * 0.43f),
            size = Size(w * 0.024f, h * 0.49f),
        )
        drawLine(
            color = scene.palette.accentTertiary.copy(alpha = 0.26f * alpha),
            start = Offset(w * x - w * 0.008f, h * 0.50f),
            end = Offset(w * x - w * 0.008f, h * 0.88f),
            strokeWidth = w * 0.002f,
        )
    }
    // Floating brazier glow at the sanctuary centre.
    drawCircle(
        color = scene.palette.accent.copy(alpha = 0.08f * alpha),
        radius = w * 0.16f,
        center = Offset(w * 0.50f, h * 0.58f),
    )
}

private fun DrawScope.drawGate(scene: SceneArtwork, alpha: Float, wave: Float) {
    val w = scene.size.width
    val h = scene.size.height
    drawPath(scene.gateLeft, color = Color(0xFF1C100D).copy(alpha = 0.95f * alpha))
    drawPath(scene.gateRight, color = Color(0xFF1C100D).copy(alpha = 0.95f * alpha))
    drawPath(scene.gateArch, color = Color(0xFF2A1712).copy(alpha = 0.95f * alpha))
    // Magical barrier between the pillars.
    repeat(5) { index ->
        val inset = w * (0.30f + index * 0.015f)
        drawLine(
            color = scene.palette.accentTertiary.copy(alpha = 0.22f - index * 0.025f),
            start = Offset(inset, h * 0.58f),
            end = Offset(inset, h * 0.88f),
            strokeWidth = w * 0.003f,
        )
        drawLine(
            color = EmberCrystalAqua.copy(alpha = 0.12f - index * 0.015f),
            start = Offset(w - inset, h * 0.58f),
            end = Offset(w - inset, h * 0.88f),
            strokeWidth = w * 0.003f,
        )
    }
    drawCircle(
        color = scene.palette.accentTertiary.copy(alpha = 0.16f + 0.06f * sin(wave)),
        radius = w * 0.08f,
        center = Offset(w * 0.50f, h * 0.48f),
    )
    drawCrystal(
        center = Offset(w * 0.50f, h * 0.52f),
        height = w * 0.09f,
        color = EmberCrystalViolet,
        pulse = 0.75f,
    )
}
