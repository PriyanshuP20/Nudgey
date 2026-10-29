package com.littlebridge.nudgey.feature.focus

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kashif_e.backdrop.Backdrop
import com.kashif_e.backdrop.backdrops.layerBackdrop
import com.kashif_e.backdrop.backdrops.rememberLayerBackdrop
import com.littlebridge.nudgey.core.designsystem.component.NudgeyGlassDialog
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassCircle
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassSurface
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.theme.DeepSurface
import com.littlebridge.nudgey.core.designsystem.theme.ElectricLime
import com.littlebridge.nudgey.core.designsystem.theme.ForestNight
import com.littlebridge.nudgey.core.designsystem.theme.GrowthGreen
import com.littlebridge.nudgey.core.designsystem.theme.NudgeyEmerald
import com.littlebridge.nudgey.core.designsystem.theme.SoftCoral
import com.littlebridge.nudgey.core.designsystem.theme.WarmAmber
import com.littlebridge.nudgey.core.designsystem.theme.WarmCanvas
import com.littlebridge.nudgey.feature.focus.resources.Res as FocusRes
import com.littlebridge.nudgey.feature.focus.resources.focus_forest_bg
import com.littlebridge.nudgey.feature.focus.resources.focus_sapling
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val FocusSecondary = Color(0xFFC5D6CD)
private val FocusPanel = Color(0xFF102A22)
private val FocusTrack = Color(0xFF14382A)
private val FocusRingInner = Color(0xFF2A5A43)

@Composable
fun FocusRoute(
    viewModel: FocusViewModel,
    bottomContentPadding: Dp = 0.dp,
    onExit: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.refreshSystemState()
        viewModel.exitEvents.collect { onExit() }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshSystemState()
        viewModel.setFocusScreenActive(true)
    }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        viewModel.setFocusScreenActive(false)
    }
    androidx.compose.runtime.DisposableEffect(viewModel) {
        onDispose { viewModel.setFocusScreenActive(false) }
    }

    FocusScreen(
        state = state,
        bottomContentPadding = bottomContentPadding,
        onClose = viewModel::requestClose,
        onPauseResume = viewModel::pauseOrResume,
        onPauseBreak = viewModel::pauseOrResumeBreak,
        onSkipBreak = viewModel::skipBreak,
        onContinue = viewModel::continueAfterCompletion,
        onToggleNotifications = viewModel::toggleNotificationSilencing,
        onToggleKeepMeInFocus = viewModel::toggleKeepMeInFocus,
        onDismissEndDialog = viewModel::dismissEndSessionDialog,
        onConfirmEnd = viewModel::confirmEndSession,
        onDismissPermissionDialog = viewModel::dismissPermissionDialog,
        onOpenPermissionSettings = viewModel::openPermissionSettings,
        onDismissError = viewModel::dismissError,
        onRetry = viewModel::retry,
    )
}

@Composable
fun FocusScreen(
    state: FocusUiState,
    onClose: () -> Unit,
    onPauseResume: () -> Unit,
    onPauseBreak: () -> Unit,
    onSkipBreak: () -> Unit,
    onContinue: () -> Unit,
    onToggleNotifications: () -> Unit,
    onToggleKeepMeInFocus: () -> Unit,
    onDismissEndDialog: () -> Unit,
    onConfirmEnd: () -> Unit,
    onDismissPermissionDialog: () -> Unit,
    onOpenPermissionSettings: () -> Unit,
    onDismissError: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 0.dp,
) {
    val glassBackdrop = rememberLayerBackdrop()
    Box(modifier = modifier.fillMaxSize().background(ForestNight)) {
        Box(modifier = Modifier.fillMaxSize().layerBackdrop(glassBackdrop)) {
            Image(
                painter = painterResource(FocusRes.drawable.focus_forest_bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to ForestNight.copy(alpha = 0.50f),
                            0.32f to ForestNight.copy(alpha = 0.30f),
                            0.68f to ForestNight.copy(alpha = 0.62f),
                            1f to ForestNight.copy(alpha = 0.94f),
                        ),
                    ),
            )
        }
        FocusAmbientLayer(active = state.ambientAnimation)

        val glow by animateFloatAsState(
            targetValue = if (state.phase == FocusPhase.COMPLETING) 1f else 0f,
            animationSpec = tween(500, easing = LinearOutSlowInEasing),
            label = "completionGlow",
        )
        if (glow > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                ElectricLime.copy(alpha = 0.30f * glow),
                                GrowthGreen.copy(alpha = 0.12f * glow),
                                Color.Transparent,
                            ),
                            center = Offset.Unspecified,
                            radius = 900f,
                        ),
                    ),
            )
        }

        if (state.phase == FocusPhase.BREAK) {
            FocusBreakContent(
                state = state,
                onClose = onClose,
                onPauseResume = onPauseBreak,
                onSkipBreak = onSkipBreak,
                bottomContentPadding = bottomContentPadding,
                backdrop = glassBackdrop,
            )
        } else {
            AnimatedContent(
                targetState = state.isCompleted,
                transitionSpec = {
                    fadeIn(tween(450, easing = FastOutSlowInEasing)) togetherWith
                        fadeOut(tween(220))
                },
                label = "focusContent",
            ) { completed ->
                if (completed) {
                    FocusCompletedContent(
                        state = state,
                        onClose = onClose,
                        onContinue = onContinue,
                        bottomContentPadding = bottomContentPadding,
                        backdrop = glassBackdrop,
                    )
                } else if (state.phase == FocusPhase.ERROR) {
                    FocusErrorContent(
                        state = state,
                        onClose = onClose,
                        onRetry = onRetry,
                        backdrop = glassBackdrop,
                    )
                } else {
                    FocusInProgressContent(
                        state = state,
                        onClose = onClose,
                        onPauseResume = onPauseResume,
                        onToggleNotifications = onToggleNotifications,
                        onToggleKeepMeInFocus = onToggleKeepMeInFocus,
                        bottomContentPadding = bottomContentPadding,
                        backdrop = glassBackdrop,
                    )
                }
            }
        }
    }

    if (state.endSessionDialogVisible) {
        FocusDialog(
            backdrop = glassBackdrop,
            title = stringResource(Res.string.focus_end_session_title),
            body = stringResource(Res.string.focus_end_session_body),
            confirmLabel = stringResource(Res.string.focus_end_session),
            dismissLabel = stringResource(Res.string.focus_keep_focusing),
            onConfirm = onConfirmEnd,
            onDismiss = onDismissEndDialog,
        )
    }

    when (state.permissionDialog) {
        FocusPermissionDialog.NOTIFICATION_SILENCE -> FocusDialog(
            backdrop = glassBackdrop,
            title = stringResource(Res.string.focus_silence_permission_title),
            body = stringResource(Res.string.focus_silence_permission_body),
            confirmLabel = stringResource(Res.string.focus_open_settings),
            dismissLabel = stringResource(Res.string.focus_not_now),
            onConfirm = onOpenPermissionSettings,
            onDismiss = onDismissPermissionDialog,
        )
        FocusPermissionDialog.NOTIFICATIONS -> FocusDialog(
            backdrop = glassBackdrop,
            title = stringResource(Res.string.focus_notifications_permission_title),
            body = stringResource(Res.string.focus_notifications_permission_body),
            confirmLabel = stringResource(Res.string.focus_open_settings),
            dismissLabel = stringResource(Res.string.focus_not_now),
            onConfirm = onOpenPermissionSettings,
            onDismiss = onDismissPermissionDialog,
        )
        null -> Unit
    }

    state.error?.let { error ->
        FocusDialog(
            backdrop = glassBackdrop,
            title = stringResource(Res.string.focus_error_title),
            body = stringResource(error.messageRes()),
            confirmLabel = stringResource(Res.string.focus_try_again),
            dismissLabel = stringResource(Res.string.focus_not_now),
            onConfirm = {
                onDismissError()
                onRetry()
            },
            onDismiss = onDismissError,
        )
    }
}

@Composable
private fun FocusAmbientLayer(active: Boolean) {
    if (!active) return
    val transition = androidx.compose.animation.core.rememberInfiniteTransition(label = "focusAmbient")
    val alpha by transition.animateFloat(
        initialValue = 0.04f,
        targetValue = 0.12f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(
                durationMillis = 6_500,
                easing = LinearOutSlowInEasing,
            ),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse,
        ),
        label = "focusAmbientAlpha",
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { this.alpha = alpha }
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        ElectricLime.copy(alpha = 0.22f),
                        GrowthGreen.copy(alpha = 0.06f),
                        Color.Transparent,
                    ),
                    radius = 700f,
                ),
            ),
    )
}

@Composable
private fun FocusInProgressContent(
    state: FocusUiState,
    onClose: () -> Unit,
    onPauseResume: () -> Unit,
    onToggleNotifications: () -> Unit,
    onToggleKeepMeInFocus: () -> Unit,
    bottomContentPadding: Dp,
    backdrop: Backdrop?,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val compact = maxHeight < 690.dp
        val ringSize = (maxWidth - 40.dp)
            .coerceAtMost(maxHeight * 0.385f)
            .coerceIn(216.dp, 350.dp)
        val horizontalPadding = if (compact) 18.dp else 24.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = horizontalPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            FocusHeader(
                onClose = onClose,
                compact = compact,
                backdrop = backdrop,
            )
            Spacer(modifier = Modifier.height(if (compact) 10.dp else 24.dp))
            FocusTimerRing(
                remainingMillis = state.remainingMillis,
                progress = state.progress,
                paused = state.isPaused,
                timeLabel = stringResource(Res.string.focus_time_label),
                pausedLabel = stringResource(Res.string.focus_paused_label),
                ringSize = ringSize,
                backdrop = backdrop,
            )
            Spacer(modifier = Modifier.height(if (compact) 14.dp else 30.dp))
            FocusControlPanel(
                state = state,
                onPauseResume = onPauseResume,
                onToggleNotifications = onToggleNotifications,
                onToggleKeepMeInFocus = onToggleKeepMeInFocus,
                backdrop = backdrop,
            )
            Spacer(modifier = Modifier.height(if (compact) 8.dp else 12.dp))
            Text(
                text = stringResource(Res.string.focus_controls_note),
                modifier = Modifier.padding(horizontal = 6.dp),
                style = MaterialTheme.typography.labelSmall,
                color = FocusSecondary.copy(alpha = 0.78f),
                textAlign = TextAlign.Center,
            )
            if (state.showMotivationalQuotes) {
                Spacer(modifier = Modifier.height(if (compact) 10.dp else 24.dp))
                FocusQuoteCard(backdrop = backdrop)
            }
            Spacer(modifier = Modifier.height(18.dp + bottomContentPadding))
        }
    }
}

@Composable
private fun FocusHeader(
    onClose: () -> Unit,
    compact: Boolean,
    backdrop: Backdrop?,
) {
    val closeGlass = if (backdrop != null) {
        Modifier.nudgeyGlassCircle(
            backdrop = backdrop,
            tintTop = Color.White.copy(alpha = 0.10f),
            tintBottom = Color.White.copy(alpha = 0.04f),
        )
    } else {
        Modifier
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(48.dp)
                    .then(closeGlass)
                    .clip(CircleShape)
                    .clickable(
                        onClickLabel = stringResource(Res.string.focus_close),
                        onClick = onClose,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = stringResource(Res.string.focus_close),
                    tint = WarmCanvas,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
        Text(
            text = stringResource(Res.string.focus_mode),
            style = MaterialTheme.typography.labelMedium.copy(
                letterSpacing = 2.4.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = ElectricLime,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(if (compact) 4.dp else 8.dp))
        Text(
            text = stringResource(Res.string.focus_title),
            style = if (compact) {
                MaterialTheme.typography.headlineLarge
            } else {
                MaterialTheme.typography.displaySmall
            },
            color = WarmCanvas,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(if (compact) 2.dp else 6.dp))
        Text(
            text = stringResource(Res.string.focus_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = FocusSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun FocusTimerRing(
    remainingMillis: Long,
    progress: Float,
    paused: Boolean,
    timeLabel: String,
    pausedLabel: String,
    ringSize: Dp,
    backdrop: Backdrop?,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 700, easing = LinearOutSlowInEasing),
        label = "focusProgress",
    )
    val timerDescription = stringResource(Res.string.focus_timer_description)

    Box(
        modifier = Modifier
            .size(ringSize)
            .semantics { contentDescription = timerDescription },
        contentAlignment = Alignment.Center,
    ) {
        if (backdrop != null) {
            Box(
                modifier = Modifier
                    .size(ringSize * 0.84f)
                    .nudgeyGlassCircle(
                        backdrop = backdrop,
                        tintTop = FocusPanel.copy(alpha = 0.20f),
                        tintBottom = ForestNight.copy(alpha = 0.34f),
                        blurRadius = 16.dp,
                        lensHeight = 18.dp,
                        lensAmount = 24.dp,
                        shadowRadius = 18.dp,
                        shadowColor = Color.Black.copy(alpha = 0.30f),
                    ),
            )
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = size.minDimension * 0.047f
            val radius = (size.minDimension - stroke) / 2f
            drawCircle(
                color = FocusTrack.copy(alpha = 0.94f),
                radius = radius,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawCircle(
                color = FocusRingInner.copy(alpha = 0.55f),
                radius = radius - stroke * 1.55f,
                style = Stroke(width = 1.2.dp.toPx()),
            )
            if (animatedProgress > 0f) {
                val sweep = 360f * animatedProgress
                val gradient = Brush.sweepGradient(
                    0.01f to Color(0xFFD9FF70),
                    0.42f to ElectricLime,
                    0.74f to Color(0xFF22E66B),
                    0.99f to NudgeyEmerald,
                )
                rotate(degrees = -90f) {
                    drawArc(
                        color = ElectricLime.copy(alpha = 0.15f),
                        startAngle = 0f,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = Stroke(width = stroke * 2.15f, cap = StrokeCap.Round),
                    )
                    drawArc(
                        color = GrowthGreen.copy(alpha = 0.10f),
                        startAngle = 0f,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = Stroke(width = stroke * 3.05f, cap = StrokeCap.Round),
                    )
                    drawArc(
                        brush = gradient,
                        startAngle = 0f,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                    )
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = formatFocusTime(remainingMillis),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = if (ringSize < 260.dp) 54.sp else 68.sp,
                    lineHeight = if (ringSize < 260.dp) 60.sp else 74.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = WarmCanvas,
                textAlign = TextAlign.Center,
            )
            Text(
                text = if (paused) pausedLabel else timeLabel,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.labelMedium.copy(
                    letterSpacing = 2.2.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = if (paused) ElectricLime else FocusSecondary,
            )
        }
    }
}

@Composable
private fun FocusControlPanel(
    state: FocusUiState,
    onPauseResume: () -> Unit,
    onToggleNotifications: () -> Unit,
    onToggleKeepMeInFocus: () -> Unit,
    backdrop: Backdrop?,
) {
    val centralActionLabel = when {
        state.phase == FocusPhase.READY -> stringResource(Res.string.focus_start)
        state.isPaused -> stringResource(Res.string.focus_resume)
        else -> stringResource(Res.string.focus_pause)
    }
    val shape = RoundedCornerShape(28.dp)
    val panel = if (backdrop != null) {
        Modifier
            .fillMaxWidth()
            .nudgeyGlassSurface(
                backdrop = backdrop,
                shape = shape,
                tintTop = FocusPanel.copy(alpha = 0.34f),
                tintBottom = ForestNight.copy(alpha = 0.46f),
                blurRadius = 12.dp,
                lensHeight = 16.dp,
                lensAmount = 22.dp,
                shadowRadius = 16.dp,
                shadowColor = Color.Black.copy(alpha = 0.34f),
            )
    } else {
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(FocusPanel.copy(alpha = 0.66f))
            .border(1.dp, Color.White.copy(alpha = 0.13f), shape)
    }
    Box(modifier = panel) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FocusControlItem(
                icon = if (state.notificationToggle == FocusToggleState.ON) {
                    Icons.Outlined.NotificationsOff
                } else {
                    Icons.Outlined.NotificationsActive
                },
                label = stringResource(Res.string.focus_block_notifications),
                toggle = state.notificationToggle,
                onClick = onToggleNotifications,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(94.dp)
                    .nudgeyStaticGlass(
                        shape = CircleShape,
                        tintTop = Color.Transparent,
                        tintBottom = Color.Transparent,
                        borderBrush = Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.38f),
                                ElectricLime.copy(alpha = 0.30f),
                            ),
                        ),
                        shadowRadius = 10.dp,
                        sheenAlpha = 0.12f,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFFD9FF70), ElectricLime, GrowthGreen),
                            ),
                        )
                        .clickable(
                            onClickLabel = centralActionLabel,
                            onClick = onPauseResume,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    AnimatedContent(
                        targetState = state.isPaused || state.phase == FocusPhase.READY,
                        transitionSpec = {
                            (fadeIn(tween(180)) + scaleIn(tween(180), initialScale = 0.78f)) togetherWith
                                (fadeOut(tween(180)) + scaleOut(tween(180), targetScale = 0.78f))
                        },
                        label = "panelPauseResumeIcon",
                    ) { paused ->
                        Icon(
                            imageVector = if (paused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                            contentDescription = centralActionLabel,
                            tint = ForestNight,
                            modifier = Modifier.size(if (paused) 42.dp else 46.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            FocusControlItem(
                icon = Icons.Outlined.CenterFocusStrong,
                label = stringResource(Res.string.focus_keep_in_focus),
                toggle = state.keepMeInFocusToggle,
                onClick = onToggleKeepMeInFocus,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun FocusControlItem(
    icon: ImageVector,
    label: String,
    toggle: FocusToggleState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val active = toggle == FocusToggleState.ON
    val permission = toggle == FocusToggleState.PERMISSION_REQUIRED
    val status = when (toggle) {
        FocusToggleState.ON -> stringResource(Res.string.focus_state_on)
        FocusToggleState.OFF -> stringResource(Res.string.focus_state_off)
        FocusToggleState.PERMISSION_REQUIRED -> stringResource(Res.string.focus_state_permission)
        FocusToggleState.ENABLING -> stringResource(Res.string.focus_state_enabling)
    }
    val tint = when {
        active -> ElectricLime
        permission -> WarmAmber
        else -> FocusSecondary
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                enabled = toggle != FocusToggleState.ENABLING,
                onClickLabel = label,
                onClick = onClick,
            )
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .nudgeyStaticGlass(
                    shape = CircleShape,
                    tintTop = if (active) ElectricLime.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.09f),
                    tintBottom = if (active) ElectricLime.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.04f),
                    borderBrush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.18f),
                            if (active) ElectricLime.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.08f),
                        ),
                    ),
                    shadowRadius = 6.dp,
                    sheenAlpha = 0.05f,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(25.dp),
            )
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = WarmCanvas.copy(alpha = 0.92f),
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = status,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

@Composable
private fun FocusQuoteCard(backdrop: Backdrop?) {
    val shape = RoundedCornerShape(24.dp)
    val surface = if (backdrop != null) {
        Modifier
            .fillMaxWidth()
            .nudgeyGlassSurface(
                backdrop = backdrop,
                shape = shape,
                tintTop = FocusPanel.copy(alpha = 0.30f),
                tintBottom = ForestNight.copy(alpha = 0.40f),
                blurRadius = 10.dp,
                lensHeight = 12.dp,
                lensAmount = 18.dp,
                shadowRadius = 12.dp,
                shadowColor = Color.Black.copy(alpha = 0.26f),
            )
    } else {
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(FocusPanel.copy(alpha = 0.54f))
            .border(1.dp, Color.White.copy(alpha = 0.10f), shape)
    }
    Box(modifier = surface) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(ElectricLime.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Eco,
                    contentDescription = null,
                    tint = ElectricLime,
                    modifier = Modifier.size(28.dp),
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = stringResource(Res.string.focus_quote),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium,
                    lineHeight = 25.sp,
                ),
                color = WarmCanvas,
            )
        }
    }
}

@Composable
private fun FocusBreakContent(
    state: FocusUiState,
    onClose: () -> Unit,
    onPauseResume: () -> Unit,
    onSkipBreak: () -> Unit,
    bottomContentPadding: Dp,
    backdrop: Backdrop?,
) {
    val closeGlass = if (backdrop != null) {
        Modifier.nudgeyGlassCircle(
            backdrop = backdrop,
            tintTop = Color.White.copy(alpha = 0.10f),
            tintBottom = Color.White.copy(alpha = 0.04f),
        )
    } else {
        Modifier
    }
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val compact = maxHeight < 690.dp
        val ringSize = (maxWidth - 40.dp)
            .coerceAtMost(maxHeight * 0.385f)
            .coerceIn(216.dp, 350.dp)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (compact) 18.dp else 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(modifier = Modifier.fillMaxWidth().height(48.dp)) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(48.dp)
                        .then(closeGlass)
                        .clip(CircleShape)
                        .clickable(
                            onClickLabel = stringResource(Res.string.focus_close),
                            onClick = onClose,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(Res.string.focus_close),
                        tint = WarmCanvas,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
            Text(
                text = stringResource(Res.string.focus_break_eyebrow),
                style = MaterialTheme.typography.labelMedium.copy(
                    letterSpacing = 2.4.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = ElectricLime,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(if (compact) 4.dp else 8.dp))
            Text(
                text = stringResource(
                    if (state.breakIsLong) {
                        Res.string.focus_break_title_long
                    } else {
                        Res.string.focus_break_title_short
                    },
                ),
                style = if (compact) {
                    MaterialTheme.typography.headlineLarge
                } else {
                    MaterialTheme.typography.displaySmall
                },
                color = WarmCanvas,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(if (compact) 2.dp else 6.dp))
            Text(
                text = stringResource(Res.string.focus_break_body),
                style = MaterialTheme.typography.bodyLarge,
                color = FocusSecondary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(if (compact) 18.dp else 28.dp))
            FocusTimerRing(
                remainingMillis = state.breakRemainingMillis,
                progress = state.breakProgress,
                paused = state.breakPaused,
                timeLabel = stringResource(Res.string.focus_break_time_label),
                pausedLabel = stringResource(Res.string.focus_break_paused_label),
                ringSize = ringSize,
                backdrop = backdrop,
            )
            Spacer(modifier = Modifier.height(if (compact) 20.dp else 30.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFFD9FF70), ElectricLime, GrowthGreen),
                        ),
                    )
                    .clickable(onClick = onPauseResume),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .nudgeyStaticGlass(
                            shape = RoundedCornerShape(50),
                            tintTop = Color.Transparent,
                            tintBottom = Color.Transparent,
                            borderBrush = Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.40f),
                                    ElectricLime.copy(alpha = 0.30f),
                                ),
                            ),
                            shadowRadius = 0.dp,
                            sheenAlpha = 0.10f,
                        ),
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = if (state.breakPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                        contentDescription = null,
                        tint = ForestNight,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(
                            if (state.breakPaused) Res.string.focus_break_resume else Res.string.focus_break_pause,
                        ),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = ForestNight,
                    )
                }
            }
            TextButton(onClick = onSkipBreak) {
                Text(
                    text = stringResource(Res.string.focus_break_skip),
                    color = FocusSecondary,
                )
            }
            Spacer(modifier = Modifier.height(18.dp + bottomContentPadding))
        }
    }
}

@Composable
private fun FocusCompletedContent(
    state: FocusUiState,
    onClose: () -> Unit,
    onContinue: () -> Unit,
    bottomContentPadding: Dp,
    backdrop: Backdrop?,
) {
    val closeGlass = if (backdrop != null) {
        Modifier.nudgeyGlassCircle(
            backdrop = backdrop,
            tintTop = Color.White.copy(alpha = 0.10f),
            tintBottom = Color.White.copy(alpha = 0.04f),
        )
    } else {
        Modifier
    }
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val compact = maxHeight < 720.dp
        val artHeight = (maxHeight * if (compact) 0.33f else 0.41f).coerceIn(210.dp, 390.dp)
        val durationMinutes = state.completedSession?.let { (it.durationMillis / 60_000L).toInt() }
            ?: state.durationMinutes
        val stats = state.stats

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (compact) 18.dp else 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(modifier = Modifier.fillMaxWidth().height(48.dp)) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(48.dp)
                        .then(closeGlass)
                        .clip(CircleShape)
                        .clickable(
                            onClickLabel = stringResource(Res.string.focus_close),
                            onClick = onClose,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(Res.string.focus_close),
                        tint = WarmCanvas,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(artHeight),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(artHeight * 0.9f)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    ElectricLime.copy(alpha = 0.20f),
                                    Color.Transparent,
                                ),
                            ),
                        ),
                )
                Image(
                    painter = painterResource(FocusRes.drawable.focus_sapling),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().height(artHeight),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(artHeight * 0.22f)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    ForestNight.copy(alpha = 0.55f),
                                    ForestNight.copy(alpha = 0.96f),
                                ),
                            ),
                        ),
                )
            }
            Spacer(modifier = Modifier.height(if (compact) 2.dp else 8.dp))
            Text(
                text = stringResource(Res.string.focus_completed_title),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = if (compact) {
                    MaterialTheme.typography.displaySmall
                } else {
                    MaterialTheme.typography.displayMedium
                },
                color = WarmCanvas,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(Res.string.focus_completed_body, durationMinutes),
                style = MaterialTheme.typography.bodyLarge,
                color = FocusSecondary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(if (compact) 16.dp else 24.dp))
            CompletionStatsCard(
                durationMinutes = durationMinutes,
                sessionsToday = stats.sessionsToday,
                streakDays = stats.streakDays,
                backdrop = backdrop,
            )
            Spacer(modifier = Modifier.height(if (compact) 14.dp else 20.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFFD9FF70), ElectricLime, GrowthGreen),
                        ),
                    )
                    .clickable(onClick = onContinue),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .nudgeyStaticGlass(
                            shape = RoundedCornerShape(50),
                            tintTop = Color.Transparent,
                            tintBottom = Color.Transparent,
                            borderBrush = Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.40f),
                                    ElectricLime.copy(alpha = 0.30f),
                                ),
                            ),
                            shadowRadius = 0.dp,
                            sheenAlpha = 0.10f,
                        ),
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Spacer(modifier = Modifier.width(24.dp))
                    Text(
                        text = stringResource(Res.string.focus_continue),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                        ),
                        color = ForestNight,
                        textAlign = TextAlign.Center,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = ForestNight,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(18.dp + bottomContentPadding))
        }
    }
}

@Composable
private fun CompletionStatsCard(
    durationMinutes: Int,
    sessionsToday: Int,
    streakDays: Int,
    backdrop: Backdrop?,
) {
    val shape = RoundedCornerShape(24.dp)
    val surface = if (backdrop != null) {
        Modifier
            .fillMaxWidth()
            .nudgeyGlassSurface(
                backdrop = backdrop,
                shape = shape,
                tintTop = FocusPanel.copy(alpha = 0.34f),
                tintBottom = ForestNight.copy(alpha = 0.44f),
                blurRadius = 10.dp,
                lensHeight = 12.dp,
                lensAmount = 18.dp,
                shadowRadius = 12.dp,
                shadowColor = Color.Black.copy(alpha = 0.28f),
            )
    } else {
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(FocusPanel.copy(alpha = 0.70f))
            .border(1.dp, Color.White.copy(alpha = 0.12f), shape)
    }
    Box(modifier = surface) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CompletionStat(
                icon = Icons.Outlined.Schedule,
                tint = ElectricLime,
                value = stringResource(Res.string.focus_minutes_value, durationMinutes),
                label = stringResource(Res.string.focus_stat_focus_time),
                modifier = Modifier.weight(1f),
            )
            CompletionDivider()
            CompletionStat(
                icon = Icons.Outlined.BarChart,
                tint = Color(0xFF7FE39A),
                value = sessionsToday.toString(),
                label = stringResource(Res.string.focus_stat_total_today),
                modifier = Modifier.weight(1f),
            )
            CompletionDivider()
            CompletionStat(
                icon = Icons.Outlined.LocalFireDepartment,
                tint = Color(0xFFFFB84D),
                value = pluralStringResource(Res.plurals.focus_streak_value, streakDays, streakDays),
                label = stringResource(Res.string.focus_stat_streak),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun CompletionStat(
    icon: ImageVector,
    tint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.06f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = WarmCanvas,
            maxLines = 1,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = FocusSecondary,
            maxLines = 1,
        )
    }
}

@Composable
private fun CompletionDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(52.dp)
            .background(Color.White.copy(alpha = 0.12f)),
    )
}

@Composable
private fun FocusErrorContent(
    state: FocusUiState,
    onClose: () -> Unit,
    onRetry: () -> Unit,
    backdrop: Backdrop?,
) {
    val shape = RoundedCornerShape(24.dp)
    val surface = if (backdrop != null) {
        Modifier.nudgeyGlassSurface(
            backdrop = backdrop,
            shape = shape,
            tintTop = FocusPanel.copy(alpha = 0.38f),
            tintBottom = ForestNight.copy(alpha = 0.50f),
            blurRadius = 12.dp,
            lensHeight = 14.dp,
            lensAmount = 20.dp,
            shadowRadius = 16.dp,
            shadowColor = Color.Black.copy(alpha = 0.32f),
        )
    } else {
        Modifier
            .clip(shape)
            .background(FocusPanel.copy(alpha = 0.55f))
            .border(1.dp, Color.White.copy(alpha = 0.12f), shape)
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .then(surface)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(ElectricLime.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Schedule,
                contentDescription = null,
                tint = ElectricLime,
                modifier = Modifier.size(42.dp),
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = stringResource(Res.string.focus_error_title),
            style = MaterialTheme.typography.headlineSmall,
            color = WarmCanvas,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(state.error?.messageRes() ?: Res.string.focus_error_start),
            style = MaterialTheme.typography.bodyLarge,
            color = FocusSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(24.dp))
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(ElectricLime, GrowthGreen)))
                .clickable(onClick = onRetry),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(Res.string.focus_try_again),
                style = MaterialTheme.typography.labelLarge,
                color = ForestNight,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        TextButton(onClick = onClose) {
            Text(stringResource(Res.string.focus_close), color = FocusSecondary)
        }
        }
    }
}

@Composable
private fun FocusDialog(
    title: String,
    body: String,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    backdrop: Backdrop?,
) {
    NudgeyGlassDialog(
        title = title,
        onDismiss = onDismiss,
        closeContentDescription = stringResource(Res.string.focus_close),
        closeIcon = Icons.Outlined.Close,
        backdrop = backdrop,
        texture = painterResource(FocusRes.drawable.focus_forest_bg),
        tintTop = Color(0xFF0D2A21).copy(alpha = 0.20f),
        tintBottom = Color(0xFF071A14).copy(alpha = 0.28f),
        fallbackTop = DeepSurface,
        fallbackBottom = ForestNight,
        borderBrush = Brush.verticalGradient(
            listOf(ElectricLime.copy(alpha = 0.35f), Color.White.copy(alpha = 0.10f)),
        ),
        titleColor = WarmCanvas,
        closeTint = FocusSecondary,
    ) {
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = FocusSecondary,
        )
        Spacer(modifier = Modifier.height(18.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            TextButton(onClick = onDismiss) {
                Text(dismissLabel, color = ElectricLime)
            }
            Spacer(modifier = Modifier.width(8.dp))
            TextButton(onClick = onConfirm) {
                Text(confirmLabel, color = SoftCoral)
            }
        }
    }
}

private fun FocusError.messageRes(): org.jetbrains.compose.resources.StringResource =
    when (this) {
        FocusError.START_FAILED -> Res.string.focus_error_start
        FocusError.PAUSE_FAILED -> Res.string.focus_error_pause
        FocusError.RESUME_FAILED -> Res.string.focus_error_resume
        FocusError.COMPLETE_FAILED -> Res.string.focus_error_complete
        FocusError.SYSTEM_FAILED -> Res.string.focus_error_system
    }
