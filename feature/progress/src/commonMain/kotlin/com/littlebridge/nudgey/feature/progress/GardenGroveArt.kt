package com.littlebridge.nudgey.feature.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.NudgeyRingWeight
import com.littlebridge.nudgey.core.designsystem.component.LocalNudgeyLowRam
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.NudgeyPalette
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * The shared ambient phase for the grove art.
 *
 * The garden screen owns exactly one infinite transition and provides this
 * local around the trail/detail so every medallion bobs on the same clock.
 * When nobody provides it the default is static, which is also what the
 * medallions fall back to under reduced motion / low-RAM.
 *
 * [GroveHero] takes the phase explicitly; [GroveStageMedallion] reads it from
 * here so its public signature stays small.
 */
internal val LocalGroveBobPhase = compositionLocalOf<State<Float>> {
    mutableStateOf(0.35f)
}

private const val TAU = 6.2831855f
private const val GROVE_STAGE_COUNT = 5

/** Growth units per reveal window; keeps stage boundaries continuous. */
private const val REVEAL_WINDOW = 0.85f

/** The trunk is fully grown from the first frame. */
private const val TRUNK_REVEAL = -0.9f

/**
 * `stageIndex + fraction` is the one growth axis for the whole grove. Every
 * element has a reveal point on that axis, so 0 → 1 of a stage adds geometry
 * continuously and stage N at fraction 1 matches stage N+1 at fraction 0.
 */
private fun growthReveal(growth: Float, revealAt: Float): Float {
    val t = ((growth - revealAt) / REVEAL_WINDOW).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

// ---------------------------------------------------------------------------
// Cached unit geometry
//
// All paths are built once in normalized space and drawn through canvas
// transforms. A frame therefore only computes positions, never Path objects.
// ---------------------------------------------------------------------------

/**
 * Tapered trunk from (0, 0) at the base to (0, -0.82) inside the crown. The
 * first segment flares into roots so the tree reads as planted, not floating.
 */
private val groveUnitTrunk: Path = Path().apply {
    moveTo(-0.058f, 0f)
    quadraticTo(-0.046f, -0.08f, -0.026f, -0.24f)
    quadraticTo(-0.021f, -0.52f, -0.008f, -0.82f)
    lineTo(0.008f, -0.82f)
    quadraticTo(0.021f, -0.52f, 0.026f, -0.24f)
    quadraticTo(0.046f, -0.08f, 0.058f, 0f)
    close()
}

/** A light-catching sliver painted on top of the trunk. */
private val groveUnitTrunkHighlight: Path = Path().apply {
    moveTo(-0.038f, -0.01f)
    quadraticTo(-0.027f, -0.16f, -0.018f, -0.34f)
    quadraticTo(-0.013f, -0.56f, -0.005f, -0.78f)
    lineTo(0.003f, -0.78f)
    quadraticTo(-0.004f, -0.56f, -0.010f, -0.34f)
    quadraticTo(-0.019f, -0.16f, -0.027f, -0.01f)
    close()
}

/** A gently bent branch, one unit long, growing up from the origin. */
private val groveUnitBranch: Path = Path().apply {
    moveTo(-0.50f, 0f)
    quadraticTo(-0.10f, -0.55f, 0.06f, -1f)
    quadraticTo(0.24f, -0.55f, 0.50f, 0f)
    close()
}

/** A pointed leaf centered on the origin; length is one unit. */
private val groveUnitLeaf: Path = Path().apply {
    moveTo(0f, -0.5f)
    quadraticTo(0.30f, 0f, 0f, 0.5f)
    quadraticTo(-0.30f, 0f, 0f, -0.5f)
    close()
}

/** Five overlapping petals, one unit across. */
private val groveUnitBlossom: Path = Path().apply {
    repeat(5) { petal ->
        val angle = petal * TAU / 5f
        val cx = cos(angle) * 0.30f
        val cy = sin(angle) * 0.30f
        addOval(
            Rect(
                offset = Offset(cx - 0.22f, cy - 0.22f),
                size = Size(0.44f, 0.44f),
            ),
        )
    }
}

// ---------------------------------------------------------------------------
// Scene model
// ---------------------------------------------------------------------------

private data class GroveBranch(
    val startX: Float,
    val startY: Float,
    val angleDeg: Float,
    val length: Float,
    val width: Float,
    val revealAt: Float,
)

private data class GroveCluster(
    val x: Float,
    val y: Float,
    val radius: Float,
    val revealAt: Float,
    val sway: Float,
    val swayPhase: Float,
    val layer: Int,
)

private data class GroveBlossom(
    val x: Float,
    val y: Float,
    val size: Float,
    val revealAt: Float,
    val rotation: Float,
    val swayPhase: Float,
)

private data class GroveFirefly(
    val x: Float,
    val y: Float,
    val driftX: Float,
    val driftY: Float,
    val phase: Float,
    /** Whole wander cycles per ambient loop, so the loop restart never snaps. */
    val driftCycles: Int,
    /** Whole twinkle cycles per ambient loop. */
    val twinkleCycles: Int,
    val radius: Float,
)

private data class GroveLeaf(
    val x: Float,
    val y: Float,
    /** Whole falls per ambient loop; fractional wraps would jump at restart. */
    val wraps: Int,
    val sway: Float,
    val swayPhase: Float,
    val size: Float,
    val tone: Int,
)

private data class GroveHill(
    val path: Path,
    val colorIndex: Int,
    val alpha: Float,
)

/**
 * Per-stage, per-frame-free geometry. Built once per stage index and only
 * reads primitives while drawing.
 */
private class GroveScene(
    val branches: List<GroveBranch>,
    val canopyLayers: List<List<GroveCluster>>,
    val blossoms: List<GroveBlossom>,
    val hills: List<GroveHill>,
    val fireflies: List<GroveFirefly>,
    val leaves: List<GroveLeaf>,
)

private data class GroveTreeFrame(
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float,
)

// ---------------------------------------------------------------------------
// Palette-derived colors
// ---------------------------------------------------------------------------

/**
 * Every color and brush the draw callbacks use. Built once per palette so a
 * frame only mixes cached colors; no lists or gradients are constructed while
 * drawing.
 */
private class GroveColors(palette: NudgeyPalette) {
    private val backdrop = palette.backdropGradient
    private val deep = backdrop.lastOrNull() ?: palette.glassTintTop

    /** Soft light wash over the top of the hero. */
    val skyWash: Brush = Brush.verticalGradient(
        colors = listOf(
            palette.accentGlow.copy(alpha = 0.10f),
            Color.Transparent,
        ),
    )

    val hills: List<Color> = listOf(
        lerp(deep, palette.accentSecondary, 0.10f).copy(alpha = 0.65f),
        lerp(deep, palette.accentSecondary, 0.18f).copy(alpha = 0.72f),
        lerp(deep, palette.accentSecondary, 0.08f).copy(alpha = 0.82f),
    )
    val groundShadow: Color = deep.copy(alpha = 0.50f)

    val trunk: Color = lerp(deep, palette.accentSecondary, 0.42f).copy(alpha = 0.92f)
    val trunkHighlight: Color = lerp(palette.accentSecondary, palette.textMid, 0.40f).copy(alpha = 0.30f)

    /**
     * Opaque, cooler greens for the back of the crown and warmer lime for the
     * sunlit front. The old translucent fills washed out over the backdrop;
     * these read as real depth and let the highlights sculpt the canopy.
     */
    val canopyLayers: List<Color> = listOf(
        lerp(deep, palette.accentTertiary, 0.32f).copy(alpha = 0.98f),
        lerp(deep, palette.accentSecondary, 0.60f).copy(alpha = 0.98f),
        lerp(palette.accentSecondary, palette.accentGlow, 0.32f).copy(alpha = 0.97f),
    )

    /** Mid-tone lobes on each puff; offset up-left toward the key light. */
    val canopyLightLayers: List<Color> = listOf(
        lerp(deep, palette.accentSecondary, 0.54f).copy(alpha = 0.86f),
        lerp(palette.accentSecondary, palette.accentGlow, 0.20f).copy(alpha = 0.84f),
        lerp(palette.accentGlow, palette.textHigh, 0.30f).copy(alpha = 0.68f),
    )

    /** Small, bright leaf catches along the top of the front layer. */
    val canopyRimLayers: List<Color> = listOf(
        lerp(palette.accentSecondary, palette.accentGlow, 0.40f).copy(alpha = 0.42f),
        lerp(palette.accentGlow, palette.textHigh, 0.22f).copy(alpha = 0.46f),
        lerp(palette.accentGlow, palette.textHigh, 0.52f).copy(alpha = 0.58f),
    )

    /** Deep silhouette that keeps the crown separate from the backdrop. */
    val canopyShadow: Color = lerp(deep, Color.Black, 0.30f).copy(alpha = 0.62f)

    val canopyHaloFar: Color = palette.accentGlow.copy(alpha = 0.030f)
    val canopyHaloOuter: Color = palette.accentGlow.copy(alpha = 0.055f)
    val canopyHaloInner: Color = palette.accentGlow.copy(alpha = 0.095f)

    val blossomPetal: Color = lerp(palette.textHigh, palette.accentGlow, 0.32f).copy(alpha = 0.84f)
    val blossomCore: Color = palette.accentTertiary.copy(alpha = 0.90f)

    val lightShafts: List<Color> = listOf(
        palette.accentGlow.copy(alpha = 0.030f),
        palette.accentGlow.copy(alpha = 0.055f),
    )

    val fireflyHalo: Color = palette.accentGlow
    val fireflyCore: Color = lerp(palette.accentGlow, palette.textHigh, 0.50f)
    val leafTones: List<Color> = listOf(
        palette.accentSecondary.copy(alpha = 0.38f),
        lerp(palette.accentSecondary, palette.accentGlow, 0.55f).copy(alpha = 0.44f),
        palette.accentTertiary.copy(alpha = 0.36f),
    )

    val silhouette: Color = palette.textMid.copy(alpha = 0.45f)
    val silhouetteSoft: Color = palette.textMid.copy(alpha = 0.32f)

    val medallionDisc: Color = lerp(palette.glassTintTop, deep, 0.45f).copy(alpha = 0.94f)
    val medallionHaloFar: Color = palette.accentGlow.copy(alpha = 0.040f)
    val medallionHaloOuter: Color = palette.accentGlow.copy(alpha = 0.055f)
    val medallionHaloMid: Color = palette.accentGlow.copy(alpha = 0.075f)
    val medallionHaloInner: Color = palette.accentGlow.copy(alpha = 0.100f)
    val ringUnlocked: Color = palette.accent.copy(alpha = 0.74f)
    val ringLocked: Color = palette.textMid.copy(alpha = 0.26f)
    val rimHighlight: Color = lerp(palette.accentGlow, palette.textHigh, 0.40f).copy(alpha = 0.24f)
}

// ---------------------------------------------------------------------------
// Scene construction
// ---------------------------------------------------------------------------

/**
 * Builds the stage's geometry once. Elements for later stages are omitted
 * (they are invisible at this growth anyway), while each element's shape is
 * seeded by its own index so stage boundaries never shift existing branches
 * or leaves.
 */
private fun buildGroveScene(stageIndex: Int, hero: Boolean): GroveScene {
    val stage = stageIndex.coerceIn(0, GROVE_STAGE_COUNT - 1)
    val limit = stage + 1f

    val branches = ArrayList<GroveBranch>(24)
    val primaryReveals = floatArrayOf(-0.9f, -0.55f, -0.15f, 0.30f, 0.72f, 1.15f, 1.60f, 2.05f, 2.50f)
    primaryReveals.forEachIndexed { index, reveal ->
        if (reveal <= limit) {
            val random = Random(0x47524F + index)
            val side = if (index % 2 == 0) 1f else -1f
            branches += GroveBranch(
                startX = 0.5f - side * 0.006f,
                startY = (0.40f + index * 0.048f + random.nextFloat() * 0.035f).coerceAtMost(0.92f),
                angleDeg = side * (32f + random.nextFloat() * 26f),
                length = 0.15f + random.nextFloat() * 0.10f + index * 0.004f,
                width = 0.013f + random.nextFloat() * 0.007f,
                revealAt = reveal,
            )
        }
    }
    repeat(13) { index ->
        val reveal = -0.5f + index * 0.30f
        if (reveal <= limit) {
            val random = Random(0x54B1 + index)
            val side = if (index % 2 == 0) -1f else 1f
            branches += GroveBranch(
                startX = 0.5f - side * 0.006f,
                startY = (0.34f + index * 0.042f + random.nextFloat() * 0.03f).coerceAtMost(0.88f),
                angleDeg = side * (46f + random.nextFloat() * 30f),
                length = 0.09f + random.nextFloat() * 0.075f,
                width = 0.007f + random.nextFloat() * 0.005f,
                revealAt = reveal,
            )
        }
    }

    val backClusters = ArrayList<GroveCluster>(14)
    val midClusters = ArrayList<GroveCluster>(14)
    val frontClusters = ArrayList<GroveCluster>(14)
    repeat(30) { index ->
        val random = Random(0x53A7 + index)
        val angle = random.nextFloat() * TAU
        val distance = sqrt(random.nextFloat())
        val x = 0.5f + cos(angle) * distance * 0.34f
        val y = 0.30f + sin(angle) * distance * 0.21f
        // The crown fills from the bottom up as the growth axis advances.
        val reveal = -0.60f + ((0.51f - y) / 0.42f).coerceIn(0f, 1f) * 3.9f
        if (reveal <= limit) {
            val cluster = GroveCluster(
                x = x,
                y = y,
                radius = 0.046f + (1f - distance) * 0.028f + random.nextFloat() * 0.010f,
                revealAt = reveal,
                sway = 0.002f + random.nextFloat() * 0.004f,
                swayPhase = random.nextFloat() * TAU,
                layer = when {
                    y > 0.34f -> 0
                    y > 0.22f -> 1
                    else -> 2
                },
            )
            when (cluster.layer) {
                0 -> backClusters += cluster
                1 -> midClusters += cluster
                else -> frontClusters += cluster
            }
        }
    }

    val blossoms = ArrayList<GroveBlossom>(10)
    repeat(10) { index ->
        val random = Random(0xB105A + index)
        val reveal = 2.0f + random.nextFloat() * 1.6f
        if (reveal <= limit) {
            val angle = random.nextFloat() * TAU
            val distance = 0.40f + random.nextFloat() * 0.60f
            blossoms += GroveBlossom(
                x = 0.5f + cos(angle) * distance * 0.31f,
                y = 0.27f + sin(angle) * distance * 0.18f,
                size = 0.026f + random.nextFloat() * 0.016f,
                revealAt = reveal,
                rotation = random.nextFloat() * 360f,
                swayPhase = random.nextFloat() * TAU,
            )
        }
    }

    val hills = if (hero) {
        listOf(
            GroveHill(path = groveHillPath(0.70f, 0.075f, 0f), colorIndex = 0, alpha = 0.85f),
            GroveHill(path = groveHillPath(0.79f, 0.058f, 1f), colorIndex = 1, alpha = 0.92f),
            GroveHill(path = groveHillPath(0.88f, 0.044f, 2f), colorIndex = 2, alpha = 1f),
        )
    } else {
        emptyList()
    }

    val fireflies = if (hero) {
        List(9) { index ->
            val random = Random(0xF1F1 + index)
            GroveFirefly(
                x = 0.06f + random.nextFloat() * 0.88f,
                y = 0.10f + random.nextFloat() * 0.58f,
                driftX = 0.012f + random.nextFloat() * 0.026f,
                driftY = 0.008f + random.nextFloat() * 0.018f,
                phase = random.nextFloat(),
                driftCycles = 1 + index % 2,
                twinkleCycles = 2 + index % 3,
                radius = 0.0035f + random.nextFloat() * 0.0045f,
            )
        }
    } else {
        emptyList()
    }

    val leaves = if (hero) {
        List(8) { index ->
            val random = Random(0x1EAF + index)
            GroveLeaf(
                x = random.nextFloat(),
                y = random.nextFloat(),
                wraps = 1 + index % 2,
                sway = 0.012f + random.nextFloat() * 0.028f,
                swayPhase = random.nextFloat() * TAU,
                size = 0.010f + random.nextFloat() * 0.010f,
                tone = index % 3,
            )
        }
    } else {
        emptyList()
    }

    return GroveScene(
        branches = branches,
        canopyLayers = listOf(backClusters, midClusters, frontClusters),
        blossoms = blossoms,
        hills = hills,
        fireflies = fireflies,
        leaves = leaves,
    )
}

/** A rolling hill silhouette in 0..1 space, cached and scaled at draw time. */
private fun groveHillPath(baseY: Float, amplitude: Float, phase: Float): Path = Path().apply {
    moveTo(0f, baseY)
    cubicTo(
        0.18f, baseY - amplitude * (1f + phase * 0.35f),
        0.36f, baseY + amplitude * (0.80f - phase * 0.18f),
        0.55f, baseY - amplitude * 0.50f,
    )
    cubicTo(
        0.72f, baseY - amplitude * (1.10f + phase * 0.25f),
        0.86f, baseY + amplitude * 0.60f,
        1f, baseY - amplitude * 0.20f,
    )
    lineTo(1f, 1f)
    lineTo(0f, 1f)
    close()
}

// ---------------------------------------------------------------------------
// Public art
// ---------------------------------------------------------------------------

/**
 * Forest's living hero: hills, light, a trunk/branch system and a layered
 * crown that grow with `fraction` and `stageIndex`.
 *
 * @param fraction progress from 0 to 1 **within** [stageIndex] — 0 at that
 * stage's threshold and 1 at the next unlock. It is not the level fraction:
 * this composable adds [stageIndex] itself to build the growth axis.
 * @param stageIndex current grove stage, 0..4.
 *
 * Decorative only. The caller owns the single ambient loop and passes it in;
 * under reduced motion or low-RAM the art stops reading the phase and stays
 * static without registering another transition.
 */
/** Full-bleed version of the grove for the living Progress hero. */
@Composable
internal fun LivingGroveCanvas(
    fraction: Float,
    stageIndex: Int,
    phase: State<Float>,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val scene = remember(stageIndex) { buildGroveScene(stageIndex, hero = true) }
    val colors = remember(palette) { GroveColors(palette) }
    Canvas(modifier = modifier) {
        scale(
            scaleX = 1.85f,
            scaleY = 1.85f,
            pivot = Offset(size.width / 2f, size.height * 0.82f),
        ) {
            drawGroveHero(
                scene = scene,
                colors = colors,
                fraction = fraction,
                stageIndex = stageIndex,
                phase = phase.value,
            )
        }
    }
}

@Composable
internal fun GroveHero(
    fraction: Float,
    stageIndex: Int,
    bobPhase: State<Float>,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val reduceMotion = rememberReduceMotion()
    val lowRam = LocalNudgeyLowRam.current
    val animate = !reduceMotion && !lowRam
    val scene = remember(stageIndex) { buildGroveScene(stageIndex, hero = true) }
    val colors = remember(palette) { GroveColors(palette) }

    // The hero is designed for a ~300dp slot; an outer fixed height still wins
    // because it constrains these layout modifiers.
    Canvas(modifier = modifier.fillMaxWidth().height(300.dp)) {
        // Read the snapshot inside the draw lambda: frames redraw the Canvas
        // instead of recomposing this composable.
        val phase = if (animate) bobPhase.value else 0.35f
        drawGroveHero(
            scene = scene,
            colors = colors,
            fraction = fraction,
            stageIndex = stageIndex,
            phase = phase,
        )
    }
}

/**
 * A stage portrait: glow ring, circular clip, the same tree at that stage and
 * a slow bob from the shared ambient phase. Reads at trail (52dp) and detail
 * (200dp) sizes.
 */
@Composable
internal fun GroveStageMedallion(
    stageIndex: Int,
    unlocked: Boolean,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val reduceMotion = rememberReduceMotion()
    val lowRam = LocalNudgeyLowRam.current
    val animate = !reduceMotion && !lowRam
    val bobPhase = LocalGroveBobPhase.current
    val stage = stageIndex.coerceIn(0, GROVE_STAGE_COUNT - 1)
    val scene = remember(stage) { buildGroveScene(stage, hero = false) }
    val colors = remember(palette) { GroveColors(palette) }
    val diameterPx = with(LocalDensity.current) { size.toPx() }
    val clip = remember(diameterPx) {
        Path().apply { addOval(Rect(Offset.Zero, Size(diameterPx, diameterPx))) }
    }

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                // Same clock as the hero and the trail pulse; translation only,
                // so the cached drawing is re-composited rather than redrawn.
                translationY = if (animate) {
                    sin((bobPhase.value + stage * 0.17f) * TAU) * 1.5.dp.toPx()
                } else {
                    0f
                }
                alpha = if (unlocked) 1f else 0.72f
            },
    ) {
        val diameter = this.size.minDimension
        val center = Offset(this.size.width / 2f, this.size.height / 2f)

        drawCircle(color = colors.medallionHaloFar, radius = diameter * 0.500f, center = center)
        drawCircle(color = colors.medallionHaloOuter, radius = diameter * 0.485f, center = center)
        drawCircle(color = colors.medallionHaloMid, radius = diameter * 0.468f, center = center)
        drawCircle(color = colors.medallionHaloInner, radius = diameter * 0.450f, center = center)
        drawCircle(color = colors.medallionDisc, radius = diameter * 0.43f, center = center)

        clipPath(clip) {
            val frame = GroveTreeFrame(
                left = center.x - diameter * 0.33f,
                top = center.y - diameter * 0.36f,
                width = diameter * 0.66f,
                height = diameter * 0.66f,
            )
            drawGroveTree(
                frame = frame,
                growth = stage + 1f,
                wave = 0f,
                colors = colors,
                scene = scene,
                silhouette = !unlocked,
            )
        }

        val ring = if (unlocked) colors.ringUnlocked else colors.ringLocked
        val ringWidth = maxOf(NudgeyRingWeight.Standard.toPx(), diameter * 0.012f)
        drawCircle(
            color = ring,
            radius = diameter * 0.435f,
            center = center,
            style = Stroke(width = ringWidth),
        )
        drawCircle(
            color = ring.copy(alpha = ring.alpha * 0.45f),
            radius = diameter * 0.470f,
            center = center,
            style = Stroke(width = maxOf(1.dp.toPx(), diameter * 0.006f)),
        )
        if (unlocked) {
            drawArc(
                color = colors.rimHighlight,
                startAngle = 200f,
                sweepAngle = 120f,
                useCenter = false,
                topLeft = Offset(center.x - diameter * 0.435f, center.y - diameter * 0.435f),
                size = Size(diameter * 0.87f, diameter * 0.87f),
                style = Stroke(width = ringWidth, cap = StrokeCap.Round),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Drawing
// ---------------------------------------------------------------------------

private fun DrawScope.drawGroveHero(
    scene: GroveScene,
    colors: GroveColors,
    fraction: Float,
    stageIndex: Int,
    phase: Float,
) {
    val stage = stageIndex.coerceIn(0, GROVE_STAGE_COUNT - 1)
    val growth = (stage + fraction.coerceIn(0f, 1f))
        .coerceIn(0f, GROVE_STAGE_COUNT.toFloat())
    val wave = phase * TAU

    drawRect(
        brush = colors.skyWash,
        topLeft = Offset.Zero,
        size = Size(size.width, size.height * 0.55f),
    )

    scene.hills.forEach { hill ->
        scale(size.width, size.height, pivot = Offset.Zero) {
            drawPath(hill.path, colors.hills[hill.colorIndex], alpha = hill.alpha)
        }
    }

    drawLightShafts(colors, wave)

    drawOval(
        color = colors.groundShadow,
        topLeft = Offset(size.width * 0.27f, size.height * 0.895f),
        size = Size(size.width * 0.46f, size.height * 0.055f),
    )

    val frame = GroveTreeFrame(
        left = size.width * 0.15f,
        top = size.height * 0.02f,
        width = size.width * 0.70f,
        height = size.height * 0.92f,
    )
    drawGroveTree(
        frame = frame,
        growth = growth,
        wave = wave,
        colors = colors,
        scene = scene,
        silhouette = false,
    )

    drawGroveFireflies(scene, colors, growth, wave)
    drawGroveLeaves(scene, colors, phase)
}

/**
 * The tree shared by the hero and the medallion. `frame` is the tree's outer
 * box; growth is applied inside so both call sites stay identical.
 */
private fun DrawScope.drawGroveTree(
    frame: GroveTreeFrame,
    growth: Float,
    wave: Float,
    colors: GroveColors,
    scene: GroveScene,
    silhouette: Boolean,
) {
    val g = growth.coerceIn(0f, GROVE_STAGE_COUNT.toFloat())
    val heightScale = (0.42f + 0.145f * g).coerceAtMost(1f)
    val widthScale = (0.46f + 0.135f * g).coerceAtMost(1f)
    val treeHeight = frame.height * heightScale
    val treeWidth = frame.width * widthScale
    val baseX = frame.left + frame.width / 2f
    val baseY = frame.top + frame.height
    val topY = baseY - treeHeight
    val left = baseX - treeWidth / 2f
    val treeMin = min(treeWidth, treeHeight)

    val trunkReveal = growthReveal(g, TRUNK_REVEAL)
    if (trunkReveal > 0.01f) {
        translate(baseX, baseY) {
            scale(treeWidth, treeHeight * trunkReveal, pivot = Offset.Zero) {
                drawPath(groveUnitTrunk, if (silhouette) colors.silhouetteSoft else colors.trunk)
                if (!silhouette) {
                    drawPath(groveUnitTrunkHighlight, colors.trunkHighlight)
                }
            }
        }
    }

    scene.branches.forEach { branch ->
        val reveal = growthReveal(g, branch.revealAt)
        if (reveal > 0.01f) {
            val startX = left + branch.startX * treeWidth
            val startY = topY + branch.startY * treeHeight
            val length = branch.length * treeHeight * reveal
            val width = branch.width * treeWidth * (0.45f + 0.55f * reveal)
            translate(startX, startY) {
                rotate(branch.angleDeg, pivot = Offset.Zero) {
                    scale(width, length, pivot = Offset.Zero) {
                        drawPath(
                            groveUnitBranch,
                            if (silhouette) colors.silhouetteSoft else colors.trunk,
                        )
                    }
                }
            }
        }
    }

    if (!silhouette) {
        val glowCenter = Offset(baseX, topY + treeHeight * 0.26f)
        val glowRadius = treeWidth * 0.74f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.canopyHaloInner,
                    colors.canopyHaloOuter,
                    colors.canopyHaloFar,
                    Color.Transparent,
                ),
                center = glowCenter,
                radius = glowRadius,
            ),
            radius = glowRadius,
            center = glowCenter,
        )
    }

    if (silhouette) {
        scene.canopyLayers.forEach { clusters ->
            clusters.forEach { cluster ->
                val reveal = growthReveal(g, cluster.revealAt)
                if (reveal > 0.01f) {
                    val x = left + cluster.x * treeWidth
                    val y = topY + cluster.y * treeHeight
                    val radius = treeMin * cluster.radius * reveal
                    drawCircle(colors.silhouette, radius, Offset(x, y))
                }
            }
        }
        return
    }

    // One silhouette pass behind every layer. Drawing the shadow per layer
    // left dark rings around each puff and made the crown read as bubbles.
    scene.canopyLayers.forEach { clusters ->
        clusters.forEach { cluster ->
            val reveal = growthReveal(g, cluster.revealAt)
            if (reveal > 0.01f) {
                val sway = sin(wave + cluster.swayPhase) * cluster.sway * treeWidth
                val x = left + cluster.x * treeWidth + sway
                val y = topY + cluster.y * treeHeight
                val radius = treeMin * cluster.radius * reveal
                drawCircle(
                    color = colors.canopyShadow,
                    radius = radius * 1.08f,
                    center = Offset(x, y + radius * 0.10f),
                )
            }
        }
    }

    scene.canopyLayers.forEachIndexed { layer, clusters ->
        val color = colors.canopyLayers[layer]
        val light = colors.canopyLightLayers[layer]
        val rim = colors.canopyRimLayers[layer]
        clusters.forEach { cluster ->
            val reveal = growthReveal(g, cluster.revealAt)
            if (reveal > 0.01f) {
                val sway = sin(wave + cluster.swayPhase) * cluster.sway * treeWidth
                val x = left + cluster.x * treeWidth + sway
                val y = topY + cluster.y * treeHeight
                val radius = treeMin * cluster.radius * reveal
                drawCircle(color = color, radius = radius, center = Offset(x, y))
                // Two offset lobes and a small rim catch read as one leafy
                // puff lit from the upper left, matching the light shafts.
                drawCircle(
                    color = light,
                    radius = radius * 0.68f,
                    center = Offset(x - radius * 0.28f, y - radius * 0.22f),
                )
                drawCircle(
                    color = rim,
                    radius = radius * 0.30f,
                    center = Offset(x - radius * 0.38f, y - radius * 0.38f),
                )
                // Leaf tips only on the outer clusters break the circular
                // silhouette; interior puffs stay smooth so the crown reads
                // as one mass rather than a cluster of sunflowers.
                val edgeX = cluster.x - 0.5f
                val edgeY = (cluster.y - 0.30f) * 1.4f
                if (sqrt(edgeX * edgeX + edgeY * edgeY) > 0.17f) {
                    repeat(3) { leafIndex ->
                        val angle = cluster.swayPhase + leafIndex * 2.094f
                        val leafX = x + cos(angle) * radius * 0.80f
                        val leafY = y + sin(angle) * radius * 0.58f
                        translate(leafX, leafY) {
                            rotate(angle * 57.2958f, pivot = Offset.Zero) {
                                scale(radius * 0.46f, radius * 0.46f, pivot = Offset.Zero) {
                                    drawPath(
                                        groveUnitLeaf,
                                        if (leafIndex % 2 == 0) color else light,
                                    )
                                }
                            }
                        }
                    }
                }
                if (layer == 2) {
                    repeat(3) { speck ->
                        val angle = cluster.swayPhase + speck * 2.094f
                        val sx = x + cos(angle) * radius * 0.68f
                        val sy = y + sin(angle) * radius * 0.50f
                        drawOval(
                            color = if (speck == 1) light else rim,
                            topLeft = Offset(sx - radius * 0.10f, sy - radius * 0.06f),
                            size = Size(radius * 0.20f, radius * 0.12f),
                        )
                    }
                }
            }
        }
    }

    if (!silhouette) {
        scene.blossoms.forEach { blossom ->
            val reveal = growthReveal(g, blossom.revealAt)
            if (reveal > 0.01f) {
                val swayX = sin(wave + blossom.swayPhase) * treeWidth * 0.004f
                val swayY = cos(wave + blossom.swayPhase) * treeHeight * 0.003f
                val x = left + blossom.x * treeWidth + swayX
                val y = topY + blossom.y * treeHeight + swayY
                val sizePx = treeMin * blossom.size * reveal
                translate(x, y) {
                    rotate(
                        degrees = blossom.rotation + sin(wave + blossom.swayPhase) * 4f,
                        pivot = Offset.Zero,
                    ) {
                        scale(sizePx, sizePx, pivot = Offset.Zero) {
                            drawPath(groveUnitBlossom, colors.blossomPetal)
                        }
                    }
                }
                drawCircle(
                    color = colors.blossomCore,
                    radius = sizePx * 0.22f,
                    center = Offset(x, y),
                )
            }
        }
    }
}

private fun DrawScope.drawLightShafts(colors: GroveColors, wave: Float) {
    val shift = sin(wave) * size.width * 0.015f
    repeat(3) { index ->
        val x = size.width * (0.22f + index * 0.23f) + shift
        val top = Offset(x, -size.height * 0.06f)
        val bottom = Offset(x + size.width * 0.18f, size.height * 0.74f)
        val width = size.width * (0.055f + index * 0.012f)
        drawLine(
            color = colors.lightShafts[0],
            start = top,
            end = bottom,
            strokeWidth = width,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = colors.lightShafts[1],
            start = top,
            end = bottom,
            strokeWidth = width * 0.52f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawGroveFireflies(
    scene: GroveScene,
    colors: GroveColors,
    growth: Float,
    wave: Float,
) {
    val visible = (3 + growth * 1.4f).toInt().coerceIn(0, scene.fireflies.size)
    for (index in 0 until visible) {
        val firefly = scene.fireflies[index]
        val x = size.width * (
            firefly.x + sin(wave * firefly.driftCycles + firefly.phase * TAU) * firefly.driftX
            )
        val y = size.height * (
            firefly.y +
                cos(wave * (firefly.driftCycles + 1) + firefly.phase * TAU) * firefly.driftY
            )
        val twinkle = 0.5f + 0.5f * sin(wave * firefly.twinkleCycles + firefly.phase * TAU)
        val radius = size.minDimension * firefly.radius
        drawCircle(
            color = colors.fireflyHalo.copy(alpha = 0.06f + 0.12f * twinkle),
            radius = radius * 3f,
            center = Offset(x, y),
        )
        drawCircle(
            color = colors.fireflyCore.copy(alpha = 0.40f + 0.45f * twinkle),
            radius = radius,
            center = Offset(x, y),
        )
    }
}

private fun DrawScope.drawGroveLeaves(scene: GroveScene, colors: GroveColors, phase: Float) {
    val wave = phase * TAU
    scene.leaves.forEach { leaf ->
        // Whole wraps per loop: the leaf is back at its start when the ambient
        // loop restarts, so there is no visible jump.
        val travel = (leaf.y + phase * leaf.wraps + leaf.swayPhase / TAU) % 1f
        val x = size.width * (
            leaf.x + sin(wave + leaf.swayPhase) * leaf.sway
            )
        val y = size.height * travel
        val leafSize = size.minDimension * leaf.size
        translate(x, y) {
            rotate(
                degrees = leaf.swayPhase * 57.2958f + sin(wave + leaf.swayPhase) * 30f,
                pivot = Offset.Zero,
            ) {
                scale(leafSize, leafSize, pivot = Offset.Zero) {
                    drawPath(groveUnitLeaf, colors.leafTones[leaf.tone])
                }
            }
        }
    }
}
