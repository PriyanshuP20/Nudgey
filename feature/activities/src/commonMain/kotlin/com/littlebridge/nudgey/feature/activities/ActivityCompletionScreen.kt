package com.littlebridge.nudgey.feature.activities
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.common.AppLinks
import com.littlebridge.nudgey.core.designsystem.NudgeyHaptic
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.rememberNudgeyHaptics
import com.littlebridge.nudgey.core.designsystem.component.NudgeyCelebrationBloom
import com.littlebridge.nudgey.core.designsystem.component.NudgeyCelebrationEvent
import com.littlebridge.nudgey.core.designsystem.component.NudgeyCelebrationKind
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.motionDuration
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.component.NudgeyGlassSnackbarHost
import com.littlebridge.nudgey.core.designsystem.component.nudgeyCardGlass
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassSurface
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themeMotif
import com.littlebridge.nudgey.core.designsystem.theme.themePainter
import com.littlebridge.nudgey.feature.activities.resources.Res as ActivitiesRes
import com.littlebridge.nudgey.feature.activities.resources.activity_sapling_glow
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

/** Per-element progress for the staged completion reveal driven by one 0→1 animation. */
private fun completionStagger(progress: Float, index: Int, count: Int): Float {
    if (count <= 1) return progress.coerceIn(0f, 1f)
    val staggerWindow = 0.5f
    val step = staggerWindow / (count - 1)
    return ((progress - index * step) / (1f - staggerWindow)).coerceIn(0f, 1f)
}

@Composable
fun ActivityCompletionScreen(
    activityId: String?,
    sessionId: String?,
    onBack: () -> Unit,
    onDone: () -> Unit,
    onFindAnother: () -> Unit,
    onShare: (String, String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ActivityCompletionViewModel = koinViewModel(),
) {
    val palette = nudgeyTheme().palette
    val themeId = nudgeyTheme().id
    val livingWorld = themeId.isForest || themeId.isOcean
    val reduceMotion = rememberReduceMotion()
    val haptics = rememberNudgeyHaptics()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val favoriteError = stringResource(Res.string.activity_favorite_error)

    LaunchedEffect(activityId, sessionId) {
        if (activityId != null && sessionId != null) {
            viewModel.load(activityId, sessionId)
        }
    }

    LaunchedEffect(state.error) {
        if (state.error == ActivityUiError.FAVORITE_FAILED) {
            snackbar.showSnackbar(favoriteError)
            viewModel.dismissError()
        }
    }

    val activity = state.activity
    val session = state.session
    val showCompletion = state.loaded && !state.loadFailed && session != null
    val title = activity?.let { it.title.resolve() } ?: stringResource(Res.string.activity_completed_title)
    val shareText = if (activity != null) {
        stringResource(
            Res.string.activity_share_message,
            title,
            activity.shortDescription.resolve(),
            AppLinks.PLAY_STORE,
        )
    } else {
        title
    }
    val retryLoad: () -> Unit = {
        if (activityId != null && sessionId != null) {
            viewModel.load(activityId, sessionId)
        }
    }

    ActivityPage(modifier = modifier) {
        var animationPlayed by rememberSaveable(sessionId) { mutableStateOf(false) }
        var completionHapticPlayed by rememberSaveable(sessionId) { mutableStateOf(false) }
        // A single reveal drives the ring sweep and every staggered element.
        // Start settled when the reveal already played (e.g. after rotation) so
        // the first frame never flashes the beginning of the animation.
        val reveal = remember(sessionId) {
            Animatable(if (animationPlayed) 1f else 0f)
        }
        val revealState = reveal.asState()
        LaunchedEffect(sessionId, reduceMotion) {
            if (animationPlayed || reduceMotion) {
                reveal.snapTo(1f)
                animationPlayed = true
            } else {
                reveal.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        motionDuration(NudgeyMotion.Slow, reduceMotion),
                        easing = NudgeyMotion.EnterEasing,
                    ),
                )
                animationPlayed = true
            }
        }
        LaunchedEffect(sessionId, showCompletion) {
            if (showCompletion && !completionHapticPlayed) {
                completionHapticPlayed = true
                haptics.perform(NudgeyHaptic.COMPLETION)
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(360.dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            palette.accent.copy(alpha = 0.19f),
                            palette.accent.copy(alpha = 0.04f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
        if (showCompletion && sessionId != null) {
            // Shared celebration language: one bloom per completed session,
            // keyed by the persisted session id.
            NudgeyCelebrationBloom(
                event = NudgeyCelebrationEvent(
                    id = "activity-completed-$sessionId",
                    kind = NudgeyCelebrationKind.ACTIVITY_COMPLETED,
                ),
                modifier = Modifier.matchParentSize(),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = NudgeySpacing.XLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ActivityTopBar(
                onBack = onBack,
                favoriteSelected = activity?.takeIf { showCompletion }?.let { it.id in state.favoriteIds },
                onFavoriteClick = activity?.takeIf { showCompletion }?.let { { viewModel.toggleFavorite(it.id) } },
                onShareClick = if (showCompletion) ({ onShare(title, shareText) }) else null,
                modifier = Modifier.padding(top = 10.dp),
            )

            if (showCompletion) {
                val durationMinutes = ((session.durationMillis + 59_999L) / 60_000L).toInt()
                Spacer(modifier = Modifier.weight(0.25f))
                Box(
                    modifier = Modifier
                        .size(174.dp)
                        .graphicsLayer {
                            val settled = 0.85f + 0.15f * revealState.value
                            scaleX = settled
                            scaleY = settled
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = palette.accent.copy(alpha = 0.14f),
                            radius = size.minDimension * 0.52f,
                        )
                        val sweep = revealState.value
                        if (sweep > 0f) {
                            val radius = size.minDimension * 0.46f
                            drawArc(
                                color = palette.accent,
                                startAngle = -90f,
                                sweepAngle = 360f * sweep,
                                useCenter = false,
                                topLeft = Offset(size.width / 2f - radius, size.height / 2f - radius),
                                size = Size(radius * 2f, radius * 2f),
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .nudgeyStaticGlass(
                                shape = CircleShape,
                                tintTop = Color.Transparent,
                                tintBottom = Color.Transparent,
                                borderBrush = Brush.verticalGradient(
                                    listOf(
                                        palette.glassBorderTop.copy(alpha = 0.30f),
                                        palette.accent.copy(alpha = 0.35f),
                                    ),
                                ),
                                shadowRadius = 0.dp,
                                sheenAlpha = palette.glassSheen.alpha,
                            ),
                    )
                    // Wave 2 Foraging: trail crest — the glowing sapling inside
                    // the completion ring (living worlds only; FIRE/plain keep
                    // the plain ring). Decorative; the bloom + growth line
                    // above carry the celebration for every theme.
                    if (livingWorld) {
                        Image(
                            painter = themePainter(
                                ThemeAssetSlot.ACTIVITY_SAPLING_GLOW,
                                ActivitiesRes.drawable.activity_sapling_glow,
                            ),
                            contentDescription = null,
                            modifier = Modifier
                                .size(116.dp)
                                .alpha(0.9f)
                                .clip(CircleShape),
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = palette.accentInk,
                        modifier = Modifier.size(72.dp),
                    )
                }
                Spacer(modifier = Modifier.height(26.dp))
                Text(
                    text = stringResource(Res.string.activity_completed_title),
                    modifier = Modifier
                        .testTag("activity_completion")
                        .graphicsLayer {
                            val shown = completionStagger(revealState.value, 0, 4)
                            alpha = shown
                            translationY = (1f - shown) * 12f
                        },
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 42.sp,
                        lineHeight = 46.sp,
                    ),
                    color = palette.textHigh,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(Res.string.activity_completed_subtitle),
                    modifier = Modifier.graphicsLayer {
                        val shown = completionStagger(revealState.value, 1, 4)
                        alpha = shown
                        translationY = (1f - shown) * 12f
                    },
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                    ),
                    color = palette.accentInk,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                Text(
                    text = stringResource(Res.string.activity_completed_body),
                    modifier = Modifier
                        .padding(horizontal = NudgeySpacing.XLarge)
                        .graphicsLayer {
                            val shown = completionStagger(revealState.value, 2, 4)
                            alpha = shown
                            translationY = (1f - shown) * 12f
                        },
                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                    color = palette.textMid,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(
                        nudgeyTheme().copy.completionGrowthLine,
                        durationMinutes,
                    ),
                    modifier = Modifier
                        .padding(top = NudgeySpacing.Small)
                        .graphicsLayer {
                            val shown = completionStagger(revealState.value, 2, 4)
                            alpha = shown
                            translationY = (1f - shown) * 12f
                        },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.accentInk,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
                Box(
                    modifier = Modifier.graphicsLayer {
                        val shown = completionStagger(revealState.value, 3, 4)
                        alpha = shown
                        translationY = (1f - shown) * 12f
                    },
                ) {
                    CompletionMetrics(
                        durationMinutes = durationMinutes,
                        streakDays = state.stats.streakDays,
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(
                        onClick = onDone,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 56.dp)
                            .nudgeyStaticGlass(
                                shape = NudgeyRadius.PillShape,
                                tintTop = palette.glassTintTop.copy(alpha = 0.08f),
                                tintBottom = palette.glassTintBottom.copy(alpha = 0.04f),
                                borderBrush = Brush.verticalGradient(
                                    listOf(
                                        palette.glassBorderTop.copy(alpha = 0.18f),
                                        palette.accent.copy(alpha = 0.28f * 0.80f),
                                    ),
                                ),
                                shadowRadius = 6.dp,
                                sheenAlpha = palette.glassSheen.alpha,
                            )
                            .clip(NudgeyRadius.PillShape)
                            .border(1.dp, palette.accent.copy(alpha = 0.28f * 0.8f), NudgeyRadius.PillShape),
                    ) {
                        Text(
                            text = stringResource(Res.string.activity_done),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.textHigh,
                        )
                    }
                    Box(modifier = Modifier.weight(1.55f)) {
                        ActivityPrimaryButton(
                            label = stringResource(Res.string.activity_find_another),
                            onClick = onFindAnother,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
            }
        }

        if (state.loadFailed) {
            ActivityEmptyState(
                title = stringResource(Res.string.status_error_title),
                body = stringResource(Res.string.status_error_body),
                actionLabel = stringResource(Res.string.retry),
                onAction = retryLoad,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = NudgeySpacing.XXLarge),
            )
        } else if (state.loaded && session == null) {
            ActivityEmptyState(
                dormant = true,
                title = stringResource(Res.string.activity_completion_not_found),
                body = stringResource(Res.string.activity_completion_not_found_body),
                actionLabel = stringResource(Res.string.activity_find_another),
                onAction = onFindAnother,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = NudgeySpacing.XXLarge),
            )
        }

        NudgeyGlassSnackbarHost(
            hostState = snackbar,
            modifier = Modifier.align(Alignment.BottomCenter).padding(NudgeySpacing.Large),
        )
    }
}

@Composable
private fun CompletionMetrics(durationMinutes: Int, streakDays: Int) {
    val palette = nudgeyTheme().palette
    val backdrop = LocalActivityGlassBackdrop.current
    val shape = RoundedCornerShape(NudgeyRadius.XLarge)
    val surface = Modifier.nudgeyCardGlass(
        backdrop = backdrop,
        shape = shape,
        tintTop = palette.glassTintTop.copy(alpha = 0.30f),
        tintBottom = palette.glassTintBottom.copy(alpha = 0.38f),
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(surface)
            .clip(shape)
            .border(1.dp, palette.accent.copy(alpha = 0.28f * 0.55f), shape)
            .padding(vertical = NudgeySpacing.Large),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompletionMetric(
            icon = Icons.Outlined.Schedule,
            value = stringResource(Res.string.activity_minutes, durationMinutes),
            label = stringResource(Res.string.activity_completed_time_label),
        )
        CompletionDivider()
        CompletionMetric(
            icon = Icons.Outlined.CheckCircle,
            value = stringResource(Res.string.activity_completed_activity_label),
            label = stringResource(Res.string.activity_completed_activity),
        )
        CompletionDivider()
        CompletionMetric(
            icon = themeMotif(Icons.Outlined.Spa, Icons.Outlined.WaterDrop),
            value = pluralStringResource(Res.plurals.activity_streak_days, streakDays, streakDays),
            label = stringResource(Res.string.activity_completed_streak),
        )
    }
}

@Composable
private fun CompletionMetric(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
) {
    val palette = nudgeyTheme().palette
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.accentInk,
            modifier = Modifier.size(23.dp),
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = palette.textHigh,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.textLow,
        )
    }
}

@Composable
private fun CompletionDivider() {
    val palette = nudgeyTheme().palette
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(48.dp)
            .background(palette.accent.copy(alpha = 0.28f * 0.45f)),
    )
}
