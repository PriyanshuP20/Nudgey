package com.littlebridge.nudgey.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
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

/** Centered loading indicator in a lightweight glass capsule. */
@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        GlassStateCard(modifier = Modifier.nudgeyStateEntrance()) {
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center,
            ) {
                NudgeyCircularLoader()
            }
        }
    }
}

/** Centered empty state message in a lightweight glass card. */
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
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Centered error state message with an optional retry action. */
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
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                if (onRetry != null) {
                    Button(
                        onClick = onRetry,
                        modifier = Modifier.padding(top = NudgeySpacing.Large),
                    ) {
                        Text(stringResource(Res.string.retry))
                    }
                }
            }
        }
    }
}
