package com.littlebridge.nudgey.feature.activities

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.component.NudgeyGlassDialog
import com.littlebridge.nudgey.core.designsystem.component.NudgeyGlassSnackbarHost
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassSurface
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themePainter
import com.littlebridge.nudgey.feature.activities.resources.Res as ActivitiesRes
import com.littlebridge.nudgey.feature.activities.resources.activity_sapling_bright
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

@Composable
fun ActivitySessionScreen(
    activityId: String,
    onCompleted: (sessionId: String) -> Unit,
    onEnded: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ActivitySessionViewModel,
) {
    val palette = nudgeyTheme().palette
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val errorMessage = stringResource(Res.string.activity_error_body)

    LaunchedEffect(activityId) { viewModel.start(activityId) }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is ActivitySessionEvent.Completed -> onCompleted(event.sessionId)
                ActivitySessionEvent.Ended -> onEnded()
            }
        }
    }

    LaunchedEffect(state.error) {
        if (state.error != null) {
            snackbar.showSnackbar(errorMessage)
            viewModel.dismissError()
        }
    }

    ActivityPage(modifier = modifier.testTag("activity_session")) {
        val activity = state.activity
        if (activity != null) {
            Image(
                painter = themePainter(ThemeAssetSlot.ACTIVITY_SAPLING_BRIGHT, ActivitiesRes.drawable.activity_sapling_bright),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                alpha = 0.08f,
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = NudgeySpacing.XXLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ActivityCircleButton(
                    icon = Icons.Outlined.Close,
                    contentDescription = stringResource(Res.string.activity_close),
                    onClick = viewModel::requestEnd,
                    modifier = Modifier.testTag("activity_session_close"),
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = stringResource(Res.string.activity_session_eyebrow),
                    style = MaterialTheme.typography.labelMedium.copy(
                        letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = palette.accentInk,
                )
                Spacer(modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.size(48.dp))
            }

            Spacer(modifier = Modifier.weight(0.7f))

            if (activity != null) {
                Box(
                    modifier = Modifier
                        .size(280.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    palette.accent.copy(alpha = 0.16f),
                                    palette.glassTintTop.copy(alpha = 0.62f),
                                    Color.Transparent,
                                ),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .nudgeyStaticGlass(
                                shape = CircleShape,
                                tintTop = Color.Transparent,
                                tintBottom = Color.Transparent,
                                borderBrush = Brush.verticalGradient(
                                    listOf(
                                        palette.glassBorderTop.copy(alpha = 0.22f),
                                        palette.accent.copy(alpha = 0.30f),
                                    ),
                                ),
                                shadowRadius = 0.dp,
                                sheenAlpha = palette.glassSheen.alpha,
                            ),
                    )
                    TimerRing(
                        progress = state.progress,
                        modifier = Modifier.fillMaxSize().padding(NudgeySpacing.XLarge),
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val (minutes, seconds) = activityTimeParts(state.remainingMillis)
                        val timeStateLabel = stringResource(
                            if (state.paused) {
                                Res.string.activity_session_paused
                            } else {
                                Res.string.activity_session_remaining
                            },
                        )
                        val timeDescription = stringResource(
                            Res.string.activity_minutes,
                            minutes.toInt(),
                        ) + " " + seconds.toString().padStart(2, '0') + " " + timeStateLabel
                        Text(
                            text = formatActivityTime(state.remainingMillis),
                            modifier = Modifier
                                .testTag("activity_session_time")
                                .semantics {
                                    contentDescription = timeDescription
                                    progressBarRangeInfo = ProgressBarRangeInfo(
                                        state.progress.coerceIn(0f, 1f),
                                        0f..1f,
                                    )
                                },
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 54.sp,
                                lineHeight = 60.sp,
                            ),
                            color = palette.textHigh,
                        )
                        Text(
                            text = stringResource(
                                if (state.paused) {
                                    Res.string.activity_session_paused
                                } else {
                                    Res.string.activity_session_remaining
                                },
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (state.paused) palette.accentInk else palette.textMid,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
                Text(
                    text = activity.title.resolve(),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    ),
                    color = palette.textHigh,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(activity.category.label),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.accentInk,
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
                SessionGuidance(activity)
            }

            Spacer(modifier = Modifier.weight(1f))

            if (activity != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ActivityPrimaryButton(
                        label = stringResource(
                            if (state.paused) {
                                Res.string.activity_session_resume
                            } else {
                                Res.string.activity_session_pause
                            },
                        ),
                        icon = if (state.paused) Icons.Outlined.PlayArrow else Icons.Outlined.Pause,
                        onClick = viewModel::pauseOrResume,
                        modifier = Modifier
                            .weight(1f)
                            .testTag(if (state.paused) "activity_session_resume" else "activity_session_pause"),
                    )
                }
                TextButton(
                    onClick = viewModel::requestEnd,
                    modifier = Modifier
                        .testTag("activity_session_end")
                        .padding(top = NudgeySpacing.XSmall, bottom = NudgeySpacing.XSmall),
                ) {
                    Text(
                        text = stringResource(Res.string.activity_session_end),
                        color = palette.textMid,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }

        if (state.showEndDialog) {
            NudgeyGlassDialog(
                title = stringResource(Res.string.activity_session_end_title),
                onDismiss = viewModel::dismissEndDialog,
                closeContentDescription = stringResource(Res.string.activity_back),
                closeIcon = Icons.Outlined.Close,
                backdrop = LocalActivityGlassBackdrop.current,
                tintTop = palette.glassTintTop.copy(alpha = 0.97f),
                tintBottom = palette.glassTintBottom.copy(alpha = 0.99f),
                fallbackTop = palette.glassOverlaySolid,
                fallbackBottom = palette.glassTintBottom,
                borderBrush = Brush.verticalGradient(
                    listOf(
                        palette.accent.copy(alpha = 0.28f * 0.60f),
                        palette.glassBorderTop.copy(alpha = 0.16f),
                    ),
                ),
                titleColor = palette.textHigh,
                closeTint = palette.textMid,
            ) {
                Text(
                    text = stringResource(Res.string.activity_session_end_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textMid,
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(
                        onClick = viewModel::dismissEndDialog,
                        modifier = Modifier.testTag("activity_end_dismiss"),
                    ) {
                        Text(
                            text = stringResource(Res.string.activity_session_keep_going),
                            color = palette.accentInk,
                        )
                    }
                    Spacer(modifier = Modifier.width(NudgeySpacing.Small))
                    TextButton(
                        onClick = viewModel::confirmEnd,
                        modifier = Modifier.testTag("activity_end_confirm"),
                    ) {
                        Text(
                            text = stringResource(Res.string.activity_session_end),
                            color = palette.danger,
                        )
                    }
                }
            }
        }

        NudgeyGlassSnackbarHost(
            hostState = snackbar,
            modifier = Modifier.align(Alignment.BottomCenter).padding(NudgeySpacing.Large),
        )
    }
}

@Composable
private fun SessionGuidance(activity: Activity) {
    val palette = nudgeyTheme().palette
    val steps = activity.steps.take(2)
    val backdrop = LocalActivityGlassBackdrop.current
    val shape = RoundedCornerShape(NudgeyRadius.Large)
    val surface = if (backdrop != null) {
        Modifier.nudgeyGlassSurface(
            backdrop = backdrop,
            shape = shape,
            tintTop = palette.glassTintTop.copy(alpha = 0.28f),
            tintBottom = palette.glassTintBottom.copy(alpha = 0.36f),
            blurRadius = 10.dp,
            lensHeight = 12.dp,
            lensAmount = 18.dp,
            shadowRadius = 12.dp,
            shadowColor = Color.Black.copy(alpha = 0.26f),
        )
    } else {
        Modifier
            .clip(shape)
            .background(palette.glassTintTop.copy(alpha = 0.7f))
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(surface)
            .clip(shape)
            .padding(NudgeySpacing.Large),
    ) {
        Text(
            text = stringResource(Res.string.activity_session_guidance),
            style = MaterialTheme.typography.labelMedium,
            color = palette.textLow,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        steps.forEachIndexed { index, step ->
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = "${index + 1}",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.accentInk,
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = step.title.resolve(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textMid,
                )
            }
            if (index < steps.lastIndex) Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun TimerRing(progress: Float, modifier: Modifier = Modifier) {
    val palette = nudgeyTheme().palette
    Canvas(
        modifier = modifier
            .testTag("activity_timer_ring")
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(progress.coerceIn(0f, 1f), 0f..1f)
            },
    ) {
        val stroke = 10.dp.toPx()
        val inset = stroke / 2
        drawArc(
            color = palette.glassBorderTop.copy(alpha = 0.38f),
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = Size(size.width - stroke, size.height - stroke),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        drawArc(
            brush = Brush.sweepGradient(listOf(palette.accent, palette.accentSecondary)),
            startAngle = -90f,
            sweepAngle = 360f * progress.coerceIn(0f, 1f),
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = Size(size.width - stroke, size.height - stroke),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
    }
}

private fun activityTimeParts(remainingMillis: Long): Pair<Long, Long> {
    val totalSeconds = ((remainingMillis.coerceAtLeast(0L) + 999L) / 1_000L)
    return totalSeconds / 60L to totalSeconds % 60L
}

private fun formatActivityTime(remainingMillis: Long): String {
    val (minutes, seconds) = activityTimeParts(remainingMillis)
    return "${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
}
