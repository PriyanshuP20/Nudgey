package com.littlebridge.nudgey.feature.activities

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.localization.*
import com.littlebridge.nudgey.feature.activities.resources.Res as ActivitiesRes
import com.littlebridge.nudgey.feature.activities.resources.activity_sapling_bright
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale

@Composable
fun ActivitySessionScreen(
    activityId: String,
    onCompleted: (sessionId: String) -> Unit,
    onEnded: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ActivitySessionViewModel,
) {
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

    ActivityPage(modifier = modifier) {
        val activity = state.activity
        if (activity != null) {
            Image(
                painter = painterResource(ActivitiesRes.drawable.activity_sapling_bright),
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
                .padding(horizontal = 22.dp),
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
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = stringResource(Res.string.activity_session_eyebrow),
                    style = MaterialTheme.typography.labelMedium.copy(
                        letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = ActivityColors.Lime,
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
                                    ActivityColors.Lime.copy(alpha = 0.16f),
                                    ActivityColors.Surface.copy(alpha = 0.62f),
                                    Color.Transparent,
                                ),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    TimerRing(
                        progress = state.progress,
                        modifier = Modifier.fillMaxSize().padding(20.dp),
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = formatActivityTime(state.remainingMillis),
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 54.sp,
                                lineHeight = 60.sp,
                            ),
                            color = ActivityColors.Text,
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
                            color = if (state.paused) ActivityColors.Lime else ActivityColors.TextMuted,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))
                Text(
                    text = stringResource(activity.title),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    ),
                    color = ActivityColors.Text,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(activity.category.label),
                    style = MaterialTheme.typography.labelMedium,
                    color = ActivityColors.Lime,
                )
                Spacer(modifier = Modifier.height(22.dp))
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
                        modifier = Modifier.weight(1f),
                    )
                }
                TextButton(
                    onClick = viewModel::requestEnd,
                    modifier = Modifier.padding(top = 4.dp, bottom = 4.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.activity_session_end),
                        color = ActivityColors.TextMuted,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }

        if (state.showEndDialog) {
            AlertDialog(
                onDismissRequest = viewModel::dismissEndDialog,
                containerColor = ActivityColors.SurfaceElevated,
                titleContentColor = ActivityColors.Text,
                textContentColor = ActivityColors.TextMuted,
                title = {
                    Text(
                        text = stringResource(Res.string.activity_session_end_title),
                        fontWeight = FontWeight.Bold,
                    )
                },
                text = {
                    Text(stringResource(Res.string.activity_session_end_body))
                },
                confirmButton = {
                    TextButton(onClick = viewModel::confirmEnd) {
                        Text(
                            text = stringResource(Res.string.activity_session_end),
                            color = ActivityColors.Error,
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = viewModel::dismissEndDialog) {
                        Text(
                            text = stringResource(Res.string.activity_session_keep_going),
                            color = ActivityColors.Lime,
                        )
                    }
                },
            )
        }

        SnackbarHost(
            hostState = snackbar,
            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
        )
    }
}

@Composable
private fun SessionGuidance(activity: Activity) {
    val steps = activity.steps.take(2)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(ActivityColors.Surface.copy(alpha = 0.7f))
            .padding(16.dp),
    ) {
        Text(
            text = stringResource(Res.string.activity_session_guidance),
            style = MaterialTheme.typography.labelMedium,
            color = ActivityColors.TextFaint,
        )
        Spacer(modifier = Modifier.height(8.dp))
        steps.forEachIndexed { index, step ->
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = "${index + 1}",
                    style = MaterialTheme.typography.labelMedium,
                    color = ActivityColors.Lime,
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = stringResource(step.title),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ActivityColors.TextMuted,
                )
            }
            if (index < steps.lastIndex) Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun TimerRing(progress: Float, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 10.dp.toPx()
        val inset = stroke / 2
        drawArc(
            color = ActivityColors.Border.copy(alpha = 0.38f),
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = Size(size.width - stroke, size.height - stroke),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        drawArc(
            brush = Brush.sweepGradient(listOf(ActivityColors.Lime, ActivityColors.LimeBright)),
            startAngle = -90f,
            sweepAngle = 360f * progress.coerceIn(0f, 1f),
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = Size(size.width - stroke, size.height - stroke),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
    }
}

private fun formatActivityTime(remainingMillis: Long): String {
    val totalSeconds = ((remainingMillis.coerceAtLeast(0L) + 999L) / 1_000L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
}
