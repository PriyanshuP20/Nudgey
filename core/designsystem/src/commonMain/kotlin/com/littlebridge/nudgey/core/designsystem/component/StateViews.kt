package com.littlebridge.nudgey.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.motionDuration
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.component.loader.NudgeyCircularLoader
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.retry
import org.jetbrains.compose.resources.stringResource
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

private val StateCardShape = RoundedCornerShape(NudgeyRadius.XLarge)

/**
 * The world motif a shared state speaks: loading is mist, empty is a dormant
 * seed, error is frost, and a closed permission gate is a gate. Every motif is
 * drawn still under reduced motion (see [StateMotifGlyph]).
 */
enum class StateMotif { MIST, SEED, FROST, GATE }

/** The shared state surfaces rendered by this file. */
enum class StateViewKind { LOADING, EMPTY, ERROR, PERMISSION_DENIED }

/** Pure kind-to-motif mapping the restyled views render from. */
fun stateMotifFor(kind: StateViewKind): StateMotif = when (kind) {
    StateViewKind.LOADING -> StateMotif.MIST
    StateViewKind.EMPTY -> StateMotif.SEED
    StateViewKind.ERROR -> StateMotif.FROST
    StateViewKind.PERMISSION_DENIED -> StateMotif.GATE
}

/**
 * One-shot fade/lift for state surfaces (loading, empty, error, skeletons).
 *
 * The [Animatable] is remembered per [key], so an entrance plays once when the
 * state appears — not on every recomposition — and replays only when the keyed
 * state actually changes. Reduced motion and low-RAM devices are parked at the
 * final value from the first frame, and frames update the graphics layer rather
 * than composition.
 */
@Composable
fun Modifier.nudgeyStateEntrance(
    key: Any? = null,
    delayMillis: Int = 0,
): Modifier {
    val reduceMotion = rememberReduceMotion()
    val animate = !reduceMotion && !LocalNudgeyLowRam.current
    val progress = remember(key, animate, delayMillis) {
        Animatable(if (animate) 0f else 1f)
    }
    LaunchedEffect(progress, animate, delayMillis, reduceMotion) {
        if (!animate) return@LaunchedEffect
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = motionDuration(NudgeyMotion.Standard, reduceMotion),
                delayMillis = delayMillis,
                easing = NudgeyMotion.EnterEasing,
            ),
        )
    }
    return this.graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * NudgeyMotion.DistanceSmall.toPx()
    }
}

@Composable
private fun GlassStateCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .widthIn(max = 420.dp)
            .shadow(
                elevation = 16.dp,
                shape = StateCardShape,
                ambientColor = Color.Black.copy(alpha = 0.24f),
                spotColor = Color.Black.copy(alpha = 0.24f),
            )
            .clip(StateCardShape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f),
                    ),
                ),
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.34f),
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.16f),
                    ),
                ),
                shape = StateCardShape,
            )
            .padding(NudgeySpacing.XXLarge),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/**
 * Decorative world glyph for a [StateMotif], drawn from Material theme colors
 * only so plain themes render the same still twins. Mist bands drift slowly
 * when motion is allowed — the phase is held as a [State] and read in the draw
 * scope, so frames redraw instead of recomposing — and freeze to a still haze
 * under reduced motion or on low-RAM devices; seed, frost, and gate are
 * always still. The glyph carries no meaning of its own (the state's text
 * does), so it is cleared from semantics.
 */
@Composable
private fun StateMotifGlyph(motif: StateMotif, modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val reduceMotion = rememberReduceMotion()
    val animateMist = motif == StateMotif.MIST && !reduceMotion && !LocalNudgeyLowRam.current
    val mistPhase: State<Float> = if (animateMist) {
        rememberInfiniteTransition(label = "stateMistHaze").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = NudgeyMotion.Ambient.MediumLoop,
                    easing = NudgeyMotion.StandardEasing,
                ),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "mistPhase",
        )
    } else {
        rememberUpdatedState(0f)
    }
    Canvas(
        modifier = modifier
            .size(56.dp)
            .testTag("state_motif_${motif.name.lowercase()}")
            .clearAndSetSemantics {},
    ) {
        val w = size.width
        val h = size.height
        when (motif) {
            StateMotif.MIST -> {
                val phase = mistPhase.value
                // (width fraction, centre-y fraction) for the three haze bands.
                val bands = listOf(0.92f to 0.30f, 0.68f to 0.52f, 0.82f to 0.74f)
                bands.forEachIndexed { index, (widthFraction, yFraction) ->
                    val bandWidth = w * widthFraction
                    val bandHeight = h * 0.11f
                    val drift = (phase - 0.5f) * if (index % 2 == 0) 1f else -1f
                    drawRoundRect(
                        color = if (index == 1) secondary else primary,
                        alpha = 0.30f + 0.16f * (if (index % 2 == 0) phase else 1f - phase),
                        topLeft = Offset(
                            x = (w - bandWidth) / 2f + drift * w * 0.06f,
                            y = h * yFraction - bandHeight / 2f,
                        ),
                        size = Size(bandWidth, bandHeight),
                        cornerRadius = CornerRadius(bandHeight / 2f, bandHeight / 2f),
                    )
                }
                drawCircle(
                    color = tertiary.copy(alpha = 0.55f),
                    radius = w * 0.045f,
                    center = Offset(w * 0.30f, h * 0.14f),
                )
                drawCircle(
                    color = primary.copy(alpha = 0.45f),
                    radius = w * 0.035f,
                    center = Offset(w * 0.72f, h * 0.88f),
                )
            }

            StateMotif.SEED -> {
                // Soil mound the dormant seed rests in.
                drawArc(
                    color = secondary.copy(alpha = 0.42f),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(w * 0.18f, h * 0.60f),
                    size = Size(w * 0.64f, h * 0.32f),
                )
                val cx = w * 0.50f
                val seed = Path().apply {
                    moveTo(cx, h * 0.18f)
                    cubicTo(cx + w * 0.20f, h * 0.42f, cx + w * 0.17f, h * 0.62f, cx, h * 0.68f)
                    cubicTo(cx - w * 0.17f, h * 0.62f, cx - w * 0.20f, h * 0.42f, cx, h * 0.18f)
                    close()
                }
                drawPath(seed, color = primary)
                drawPath(
                    seed,
                    color = primary.copy(alpha = 0.55f),
                    style = Stroke(width = 1.5.dp.toPx()),
                )
                // Unopened bud tip: a short curved stem, no leaves yet.
                val bud = Path().apply {
                    moveTo(cx, h * 0.18f)
                    quadraticTo(cx + w * 0.02f, h * 0.08f, cx + w * 0.10f, h * 0.07f)
                }
                drawPath(
                    bud,
                    color = tertiary,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
                )
                drawCircle(
                    color = secondary.copy(alpha = 0.70f),
                    radius = w * 0.030f,
                    center = Offset(w * 0.24f, h * 0.76f),
                )
                drawCircle(
                    color = secondary.copy(alpha = 0.70f),
                    radius = w * 0.030f,
                    center = Offset(w * 0.76f, h * 0.76f),
                )
            }

            StateMotif.FROST -> {
                val center = Offset(w / 2f, h / 2f)
                val radius = w * 0.32f
                val strokeWidth = 2.dp.toPx()
                // Six spokes with a small V branch part-way out.
                for (index in 0 until 6) {
                    val angle = (PI / 3.0 * index).toFloat()
                    val dirX = cos(angle)
                    val dirY = sin(angle)
                    val tip = Offset(center.x + dirX * radius, center.y + dirY * radius)
                    val mid = Offset(
                        center.x + dirX * radius * 0.62f,
                        center.y + dirY * radius * 0.62f,
                    )
                    drawLine(
                        color = primary,
                        start = Offset(center.x + dirX * radius * 0.18f, center.y + dirY * radius * 0.18f),
                        end = tip,
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round,
                    )
                    for (side in listOf(-1f, 1f)) {
                        val branchAngle = angle + side * 0.65f
                        drawLine(
                            color = primary.copy(alpha = 0.75f),
                            start = mid,
                            end = Offset(
                                mid.x + cos(branchAngle) * radius * 0.30f,
                                mid.y + sin(branchAngle) * radius * 0.30f,
                            ),
                            strokeWidth = strokeWidth * 0.70f,
                            cap = StrokeCap.Round,
                        )
                    }
                }
                // Circled in frosted glass.
                drawCircle(
                    color = tertiary.copy(alpha = 0.65f),
                    radius = radius * 1.18f,
                    style = Stroke(width = 1.6.dp.toPx()),
                )
                drawCircle(color = tertiary, radius = w * 0.045f, center = center)
            }

            StateMotif.GATE -> {
                val postWidth = w * 0.07f
                val postTop = h * 0.24f
                val postBottom = h * 0.84f
                for (postX in listOf(w * 0.20f, w * 0.73f)) {
                    drawRoundRect(
                        color = secondary.copy(alpha = 0.85f),
                        topLeft = Offset(postX, postTop),
                        size = Size(postWidth, postBottom - postTop),
                        cornerRadius = CornerRadius(postWidth / 2f, postWidth / 2f),
                    )
                }
                // Arch joining the posts.
                drawArc(
                    color = primary,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.20f, h * 0.06f),
                    size = Size(w * 0.60f, h * 0.36f),
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
                )
                val strokeWidth = 2.dp.toPx()
                // Closed bars and crossbar.
                for (barX in listOf(w * 0.38f, w * 0.50f, w * 0.62f)) {
                    drawLine(
                        color = primary.copy(alpha = 0.80f),
                        start = Offset(barX, h * 0.36f),
                        end = Offset(barX, postBottom),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round,
                    )
                }
                drawLine(
                    color = primary,
                    start = Offset(w * 0.20f, h * 0.60f),
                    end = Offset(w * 0.80f, h * 0.60f),
                    strokeWidth = 2.5.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawCircle(
                    color = tertiary,
                    radius = w * 0.045f,
                    center = Offset(w * 0.50f, h * 0.70f),
                )
            }
        }
    }
}

/**
 * Centered loading indicator in a lightweight glass capsule: a mist-haze
 * motif (still under reduced motion) over the circular loader.
 */
@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        GlassStateCard(modifier = Modifier.nudgeyStateEntrance()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                StateMotifGlyph(motif = stateMotifFor(StateViewKind.LOADING))
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    NudgeyCircularLoader()
                }
            }
        }
    }
}

/**
 * Centered empty state message in a lightweight glass card, with a still
 * dormant-seed motif above the caller's message.
 */
@Composable
fun EmptyState(
    message: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(NudgeySpacing.XXLarge),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        GlassStateCard(
            modifier = Modifier.fillMaxWidth().nudgeyStateEntrance(key = message),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                StateMotifGlyph(motif = stateMotifFor(StateViewKind.EMPTY))
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/**
 * Centered error state message with an optional retry action: a frosted card
 * with a still frost motif. Retry semantics and target are unchanged.
 */
@Composable
fun ErrorState(
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(NudgeySpacing.XXLarge),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        GlassStateCard(
            modifier = Modifier.fillMaxWidth().nudgeyStateEntrance(key = message),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                StateMotifGlyph(motif = stateMotifFor(StateViewKind.ERROR))
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                if (onRetry != null) {
                    Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                    Button(
                        onClick = onRetry,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(Res.string.retry))
                    }
                }
            }
        }
    }
}

/**
 * Centered closed-gate presentation for a denied permission: a still gate
 * motif, the caller's message, and the existing Settings action (supplied by
 * the caller, with its label, so no new copy is introduced here).
 */
@Composable
fun PermissionDeniedState(
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onOpenSettings: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(NudgeySpacing.XXLarge),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        GlassStateCard(
            modifier = Modifier.fillMaxWidth().nudgeyStateEntrance(key = message),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                StateMotifGlyph(motif = stateMotifFor(StateViewKind.PERMISSION_DENIED))
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                if (actionLabel != null && onOpenSettings != null) {
                    Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                    Button(
                        onClick = onOpenSettings,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(actionLabel)
                    }
                }
            }
        }
    }
}
