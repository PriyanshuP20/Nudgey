package com.littlebridge.nudgey.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import com.littlebridge.nudgey.core.designsystem.NudgeyHaptic
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.motion.NudgeyAmbientProfile
import com.littlebridge.nudgey.core.designsystem.rememberNudgeyHaptics
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

/**
 * The meaningful moments the shared celebration system knows how to present.
 * Each kind has its own choreography; none of them awards anything.
 */
enum class NudgeyCelebrationKind {
    FOCUS_COMPLETED,
    ACTIVITY_COMPLETED,
    MISSION_REWARD,
    STREAK_MILESTONE,
    STAGE_EVOLVED,
}

/**
 * One celebration request. [id] is the event identity used for exactly-once
 * delivery: the same id is never celebrated twice, even across recreation.
 */
@Immutable
data class NudgeyCelebrationEvent(
    val id: String,
    val kind: NudgeyCelebrationKind,
    val intensity: Float = 1f,
)

/** Presentation parameters for one kind; deliberately data, never business logic. */
@Immutable
data class NudgeyCelebrationChoreography(
    val durationMillis: Int,
    val bloomFraction: Float,
    val emberCount: Int,
    val ringGrowth: Float,
    val haptic: NudgeyHaptic?,
    val ambientProfile: NudgeyAmbientProfile,
)

/** Pure choreography table so event personalities are testable. */
fun choreographyFor(kind: NudgeyCelebrationKind): NudgeyCelebrationChoreography = when (kind) {
    NudgeyCelebrationKind.FOCUS_COMPLETED -> NudgeyCelebrationChoreography(
        durationMillis = 900,
        bloomFraction = 0.42f,
        emberCount = 10,
        ringGrowth = 0.22f,
        haptic = NudgeyHaptic.COMPLETION,
        ambientProfile = NudgeyAmbientProfile.Reveal,
    )
    NudgeyCelebrationKind.ACTIVITY_COMPLETED -> NudgeyCelebrationChoreography(
        durationMillis = 650,
        bloomFraction = 0.26f,
        emberCount = 5,
        ringGrowth = 0.10f,
        haptic = NudgeyHaptic.COMPLETION,
        ambientProfile = NudgeyAmbientProfile.Reveal,
    )
    NudgeyCelebrationKind.MISSION_REWARD -> NudgeyCelebrationChoreography(
        durationMillis = 700,
        bloomFraction = 0.30f,
        emberCount = 6,
        ringGrowth = 0.14f,
        haptic = NudgeyHaptic.MISSION_CLAIM,
        ambientProfile = NudgeyAmbientProfile.Reveal,
    )
    NudgeyCelebrationKind.STREAK_MILESTONE -> NudgeyCelebrationChoreography(
        durationMillis = 1_100,
        bloomFraction = 0.50f,
        emberCount = 12,
        ringGrowth = 0.30f,
        haptic = NudgeyHaptic.STREAK_MILESTONE,
        ambientProfile = NudgeyAmbientProfile.Reveal,
    )
    NudgeyCelebrationKind.STAGE_EVOLVED -> NudgeyCelebrationChoreography(
        durationMillis = 1_200,
        bloomFraction = 0.48f,
        emberCount = 10,
        ringGrowth = 0.28f,
        haptic = NudgeyHaptic.COMPLETION,
        ambientProfile = NudgeyAmbientProfile.Reveal,
    )
}

/**
 * Exactly-once celebration queue for one screen.
 *
 * Consumed ids are saved across configuration changes, so a completion that
 * already played never replays after rotation, process recreation or coming
 * back from the background. Triggering is presentation-only: it never mutates
 * rewards, XP, streaks or progression.
 */
@Stable
class NudgeyCelebrationState internal constructor(
    private val active: MutableState<NudgeyCelebrationEvent?>,
    private val consumed: SnapshotStateList<String>,
) {
    val current: NudgeyCelebrationEvent? get() = active.value

    fun trigger(event: NudgeyCelebrationEvent) {
        if (event.id in consumed) return
        consumed.add(event.id)
        active.value = event
    }

    fun consume(id: String) {
        if (active.value?.id == id) active.value = null
    }

    fun hasConsumed(id: String): Boolean = id in consumed
}

@Composable
fun rememberNudgeyCelebrationState(): NudgeyCelebrationState {
    val active = remember { mutableStateOf<NudgeyCelebrationEvent?>(null) }
    val consumed = rememberSaveable(
        saver = listSaver(
            save = { it.toList() },
            restore = { it.toMutableStateList() },
        ),
    ) { mutableStateListOf<String>() }
    return remember(active, consumed) { NudgeyCelebrationState(active, consumed) }
}

/**
 * Renders the active celebration above screen content and retires it after its
 * choreography. The overlay is decorative and never consumes input.
 */
@Composable
fun NudgeyCelebrationHost(
    state: NudgeyCelebrationState,
    modifier: Modifier = Modifier,
) {
    val event = state.current ?: return
    val choreography = choreographyFor(event.kind)
    val haptics = rememberNudgeyHaptics()
    LaunchedEffect(event.id, choreography, haptics) {
        choreography.haptic?.let(haptics::perform)
        delay(choreography.durationMillis.toLong())
        state.consume(event.id)
    }
    NudgeyCelebrationBloom(
        event = event,
        choreography = choreography,
        modifier = modifier.testTag("nudgey_celebration_${event.kind.name.lowercase()}"),
    )
}

/** Frozen frame used by reduced motion and low-RAM devices. */
private const val CelebrationStaticProgress = 0.62f

private data class CelebrationEmberSpec(
    val angleDegrees: Float,
    val distanceFraction: Float,
    val radiusFraction: Float,
    val phase: Float,
)

/**
 * Deliberately uneven angles so the ring reads organic rather than as a
 * mechanical starburst. The extra slots are ignored by smaller celebrations.
 */
private val celebrationEmbers = listOf(
    CelebrationEmberSpec(18f, 0.34f, 0.030f, 0.0f),
    CelebrationEmberSpec(74f, 0.42f, 0.022f, 1.3f),
    CelebrationEmberSpec(128f, 0.30f, 0.026f, 2.6f),
    CelebrationEmberSpec(171f, 0.44f, 0.018f, 3.9f),
    CelebrationEmberSpec(219f, 0.36f, 0.028f, 5.2f),
    CelebrationEmberSpec(263f, 0.40f, 0.020f, 0.7f),
    CelebrationEmberSpec(312f, 0.32f, 0.025f, 2.0f),
    CelebrationEmberSpec(347f, 0.43f, 0.017f, 4.4f),
    CelebrationEmberSpec(41f, 0.38f, 0.021f, 5.9f),
    CelebrationEmberSpec(96f, 0.35f, 0.024f, 3.1f),
    CelebrationEmberSpec(201f, 0.41f, 0.019f, 1.8f),
    CelebrationEmberSpec(288f, 0.37f, 0.027f, 4.9f),
)

/**
 * One-shot bloom for a celebration event.
 *
 * The reveal is a single [Animatable] keyed by the event id, driven once. It
 * never loops and never restarts on recomposition. Reduced motion and low-RAM
 * devices get the same artwork frozen at a stable frame.
 */
@Composable
fun NudgeyCelebrationBloom(
    event: NudgeyCelebrationEvent,
    modifier: Modifier = Modifier,
    choreography: NudgeyCelebrationChoreography = choreographyFor(event.kind),
) {
    val palette = nudgeyTheme().palette
    val reduceMotion = rememberReduceMotion()
    val animate = !reduceMotion && !LocalNudgeyLowRam.current
    val reveal = remember(event.id) {
        Animatable(if (animate) 0f else CelebrationStaticProgress)
    }
    LaunchedEffect(event.id, animate) {
        if (animate) {
            reveal.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = choreography.durationMillis,
                    easing = NudgeyMotion.EnterEasing,
                ),
            )
        } else {
            // A motion change mid-celebration snaps rather than restarting.
            reveal.snapTo(CelebrationStaticProgress)
        }
    }

    val intensity = event.intensity.coerceIn(0f, 1f)
    Canvas(modifier) {
        val progress = reveal.value
        val center = Offset(size.width / 2f, size.height / 2f)
        val minDimension = size.minDimension
        val bloomRadius = minDimension *
            (0.14f + choreography.bloomFraction * progress) * intensity
        val bloomAlpha = 0.46f * (1f - progress * 0.55f) * intensity
        if (bloomRadius > 0f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.accentTertiary.copy(alpha = bloomAlpha),
                        palette.accent.copy(alpha = bloomAlpha * 0.65f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = bloomRadius,
                ),
                radius = bloomRadius,
                center = center,
            )
        }

        val ringRadius = minDimension * (0.16f + choreography.ringGrowth * progress) * intensity
        drawCircle(
            color = palette.accent.copy(alpha = 0.35f * (1f - progress) * intensity),
            radius = ringRadius,
            center = center,
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = (minDimension * 0.012f).coerceAtLeast(1f),
            ),
        )

        val travel = minDimension * (0.04f + 0.20f * progress)
        val emberAlpha = (1f - progress).coerceIn(0f, 1f) * intensity
        val count = choreography.emberCount.coerceIn(0, celebrationEmbers.size)
        repeat(count) { index ->
            val ember = celebrationEmbers[index]
            val angle = Math.toRadians((ember.angleDegrees + progress * 12f).toDouble())
            val distance = minDimension * ember.distanceFraction + travel
            val twinkle = 0.70f + 0.30f * sin(progress * 6.2832f + ember.phase).toFloat()
            val color = when (index % 3) {
                0 -> palette.accentTertiary
                1 -> palette.accent
                else -> palette.accentSecondary
            }
            drawCircle(
                color = color.copy(alpha = (color.alpha * emberAlpha * twinkle).coerceIn(0f, 1f)),
                radius = minDimension * ember.radiusFraction,
                center = Offset(
                    x = center.x + cos(angle).toFloat() * distance,
                    y = center.y + sin(angle).toFloat() * distance,
                ),
            )
        }
    }
}
