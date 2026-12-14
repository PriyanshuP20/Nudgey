package com.littlebridge.nudgey.feature.focus

import com.littlebridge.nudgey.core.designsystem.component.NudgeyAmbientField
import com.littlebridge.nudgey.core.designsystem.component.NudgeyCelebrationEvent
import com.littlebridge.nudgey.core.designsystem.component.NudgeyCelebrationHost
import com.littlebridge.nudgey.core.designsystem.component.NudgeyCelebrationKind
import com.littlebridge.nudgey.core.designsystem.component.rememberNudgeyCelebrationState
import com.littlebridge.nudgey.core.designsystem.motion.LocalNudgeyAmbientClock
import com.littlebridge.nudgey.core.designsystem.motion.ambientPhase
import com.littlebridge.nudgey.core.designsystem.component.WideNavigationMinWidth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Waves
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kashif_e.backdrop.Backdrop
import com.kashif_e.backdrop.backdrops.layerBackdrop
import com.kashif_e.backdrop.backdrops.rememberLayerBackdrop
import com.littlebridge.nudgey.core.designsystem.LocalNudgeyPosture
import com.littlebridge.nudgey.core.designsystem.NudgeyHaptic
import com.littlebridge.nudgey.core.designsystem.rememberNudgeyHaptics
import com.littlebridge.nudgey.core.designsystem.motionDuration
import com.littlebridge.nudgey.core.designsystem.nudgeyTween
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.component.LocalGlassSimplified
import com.littlebridge.nudgey.core.designsystem.component.LocalNudgeyLowRam
import com.littlebridge.nudgey.core.designsystem.component.emberlands.EmberlandsScene
import com.littlebridge.nudgey.core.designsystem.component.emberlands.EmberlandsSceneVariant
import com.littlebridge.nudgey.core.designsystem.component.emberlands.PhoenixCompanion
import com.littlebridge.nudgey.core.designsystem.component.emberlands.PhoenixStage
import com.littlebridge.nudgey.core.designsystem.component.NudgeyDeferredArt
import com.littlebridge.nudgey.core.designsystem.component.NudgeyLogo
import com.littlebridge.nudgey.core.designsystem.withScope
import com.littlebridge.nudgey.core.designsystem.nudgeySharedElement
import com.littlebridge.nudgey.core.designsystem.NudgeySharedTransition
import com.littlebridge.nudgey.core.designsystem.NudgeySharedKeys
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.component.NudgeyGlassDialog
import com.littlebridge.nudgey.core.designsystem.component.drawForestLeaf
import com.littlebridge.nudgey.core.designsystem.component.drawOceanFish
import com.littlebridge.nudgey.core.designsystem.component.NudgeyTooltip
import com.littlebridge.nudgey.core.designsystem.component.nudgeyFocusRing
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassCircle
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassSurface
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.BackdropSlot
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.ThemedBackdrop
import com.littlebridge.nudgey.core.designsystem.theme.WarmAmber
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themeMotif
import com.littlebridge.nudgey.core.designsystem.theme.themePainter
import com.littlebridge.nudgey.core.designsystem.theme.themedBackdrop
import com.littlebridge.nudgey.core.domain.content.RemoteQuote
import com.littlebridge.nudgey.core.domain.content.StaticContentRepository
import com.littlebridge.nudgey.core.domain.focus.FocusPreset
import com.littlebridge.nudgey.core.domain.focus.FocusReflectionMood
import com.littlebridge.nudgey.core.domain.progress.PendingGrowthStore
import com.littlebridge.nudgey.core.localization.LocaleController
import com.littlebridge.nudgey.feature.focus.resources.Res as FocusRes
import com.littlebridge.nudgey.feature.focus.resources.focus_forest_bg
import com.littlebridge.nudgey.feature.focus.resources.focus_sapling
import com.littlebridge.nudgey.feature.focus.session.FocusSessionClock
import com.littlebridge.nudgey.localization.*
import kotlin.math.cos
import kotlin.math.sin
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

/** Per-element progress for the focus completion reveal driven by one 0→1 value. */
private fun focusCompletionStagger(progress: Float, index: Int, count: Int): Float {
    if (count <= 1) return progress.coerceIn(0f, 1f)
    val staggerWindow = 0.45f
    val step = staggerWindow / (count - 1)
    return ((progress - index * step) / (1f - staggerWindow)).coerceIn(0f, 1f)
}

@Composable
fun FocusRoute(
    viewModel: FocusViewModel,
    bottomContentPadding: Dp = 0.dp,
    sharedTransition: NudgeySharedTransition? = null,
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
        sharedTransition = sharedTransition,
        onClose = viewModel::requestClose,
        onPauseResume = viewModel::pauseOrResume,
        onPauseBreak = viewModel::pauseOrResumeBreak,
        onSkipBreak = viewModel::skipBreak,
        onContinue = viewModel::continueAfterCompletion,
        onSelectPreset = viewModel::selectPreset,
        onToggleNotifications = viewModel::toggleNotificationSilencing,
        onToggleKeepMeInFocus = viewModel::toggleKeepMeInFocus,
        onDismissEndDialog = viewModel::dismissEndSessionDialog,
        onConfirmEnd = viewModel::confirmEndSession,
        onDismissPermissionDialog = viewModel::dismissPermissionDialog,
        onOpenPermissionSettings = viewModel::openPermissionSettings,
        onDismissError = viewModel::dismissError,
        onRetry = viewModel::retry,
        onReflect = viewModel::saveReflection,
        onReflectTag = viewModel::saveReflectionTag,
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
    onSelectPreset: (com.littlebridge.nudgey.core.domain.focus.FocusPreset) -> Unit = {},
    onToggleNotifications: () -> Unit,
    onToggleKeepMeInFocus: () -> Unit,
    onDismissEndDialog: () -> Unit,
    onConfirmEnd: () -> Unit,
    onDismissPermissionDialog: () -> Unit,
    onOpenPermissionSettings: () -> Unit,
    onDismissError: () -> Unit,
    onRetry: () -> Unit,
    onReflect: (FocusReflectionMood) -> Unit,
    onReflectTag: (String?) -> Unit = {},
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 0.dp,
    sharedTransition: NudgeySharedTransition? = null,
) {
    val theme = nudgeyTheme()
    val haptics = rememberNudgeyHaptics()
    val palette = theme.palette
    val glassBackdrop = rememberLayerBackdrop()
    val reduceMotion = rememberReduceMotion()
    Box(modifier = modifier.fillMaxSize().testTag("focus_screen").background(theme.material.background)) {
        Box(modifier = Modifier.fillMaxSize().layerBackdrop(glassBackdrop)) {
            if (theme.id.isFire) {
                // Emberlands sanctuary replaces the Fire gradient plate. It is
                // inside the layer backdrop, so the ring and cards keep sampling
                // the volcanic scene through their glass.
                EmberlandsScene(
                    variant = EmberlandsSceneVariant.FOCUS,
                    modifier = Modifier.fillMaxSize(),
                )
                // Keep the sanctuary calm and the timer legible: the scene is
                // atmosphere, not the foreground. Ocean/Forest keep their own
                // baked scrims below.
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    palette.screenOverlayTop,
                                    palette.screenOverlayMid,
                                    palette.screenOverlayBottom,
                                ),
                            ),
                        ),
                )
            } else {
                when (
                    val backdrop = themedBackdrop(
                        BackdropSlot.FOCUS,
                        painterResource(FocusRes.drawable.focus_forest_bg),
                    )
                ) {
                    is ThemedBackdrop.Artwork -> {
                        Image(
                            painter = backdrop.painter,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0f to palette.screenOverlayTop,
                                        0.5f to palette.screenOverlayMid,
                                        1f to palette.screenOverlayBottom,
                                    ),
                                ),
                        )
                    }
                    is ThemedBackdrop.Gradient -> Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(backdrop.colors)),
                    )
                }
            }
        }
        NudgeyDeferredArt(modifier = Modifier.fillMaxSize()) {
            FocusAmbientLayer(active = state.ambientAnimation)
        }

        if (!theme.id.isFire) {
            // EmberlandsScene already owns the volcanic ember field.
            NudgeyAmbientField(
                modifier = Modifier.matchParentSize(),
                // The Focus session's own state sets how alive the room is:
                // inviting before starting, steady while running, settled on pause.
                alphaScale = 0.78f * focusRingMotion(state.phase).ambientProfile.intensity,
            )
        }

        // Hold the animation as State: a glow tick invalidates the layer rather
        // than recomposing the whole screen. The gate reads only the threshold
        // crossing, while the layer reads the live value.
        val glow = animateFloatAsState(
            targetValue = if (state.phase == FocusPhase.COMPLETING) 1f else 0f,
            animationSpec = nudgeyTween(NudgeyMotion.Slow, easing = NudgeyMotion.EnterEasing),
            label = "completionGlow",
        )
        val showGlow by remember(glow) { derivedStateOf { glow.value > 0.01f } }
        if (showGlow) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = glow.value }
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                palette.accent.copy(alpha = 0.30f),
                                palette.accentSecondary.copy(alpha = 0.12f),
                                Color.Transparent,
                            ),
                            center = Offset.Unspecified,
                            radius = 900f,
                        ),
                    ),
            )
        }

        AnimatedContent(
            targetState = state.phase == FocusPhase.BREAK,
            transitionSpec = {
                fadeIn(tween(motionDuration(NudgeyMotion.Standard, reduceMotion))) togetherWith
                    fadeOut(tween(motionDuration(NudgeyMotion.Fast, reduceMotion)))
            },
            label = "focusBreakMorph",
        ) { isBreak ->
        if (isBreak) {
            FocusBreakContent(
                state = state,
                onClose = onClose,
                onPauseResume = {
                    haptics.perform(
                        if (state.breakPaused) NudgeyHaptic.TIMER_RESUME else NudgeyHaptic.TIMER_PAUSE,
                    )
                    onPauseBreak()
                },
                onSkipBreak = onSkipBreak,
                bottomContentPadding = bottomContentPadding,
                backdrop = glassBackdrop,
                sharedTransition = sharedTransition,
            )
        } else {
            AnimatedContent(
                targetState = state.isCompleted,
                transitionSpec = {
                    fadeIn(
                        tween(
                            motionDuration(NudgeyMotion.Slow, reduceMotion),
                            easing = NudgeyMotion.EnterEasing,
                        ),
                    ) togetherWith
                        fadeOut(tween(motionDuration(NudgeyMotion.Standard, reduceMotion)))
                },
                label = "focusContent",
            ) { completed ->
                val contentTransition = sharedTransition?.withScope(this)
                if (completed) {
                    FocusCompletedContent(
                        state = state,
                        onClose = onClose,
                        onContinue = onContinue,
                        onReflect = onReflect,
                        onReflectTag = onReflectTag,
                        bottomContentPadding = bottomContentPadding,
                        backdrop = glassBackdrop,
                        sharedTransition = contentTransition,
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
                        onPauseResume = {
                            haptics.perform(
                                when (state.phase) {
                                    FocusPhase.READY -> NudgeyHaptic.TIMER_START
                                    FocusPhase.PAUSED -> NudgeyHaptic.TIMER_RESUME
                                    else -> NudgeyHaptic.TIMER_PAUSE
                                },
                            )
                            onPauseResume()
                        },
                        onSelectPreset = onSelectPreset,
                        onToggleNotifications = onToggleNotifications,
                        onToggleKeepMeInFocus = onToggleKeepMeInFocus,
                        bottomContentPadding = bottomContentPadding,
                        backdrop = glassBackdrop,
                        sharedTransition = contentTransition,
                    )
                }
            }
        }
        }
    }

    // One celebration per completed session. The event id includes the session
    // id and consumed ids survive recreation, so rotation, reopening the screen
    // or returning from the background never replays the bloom or its haptic.
    val celebration = rememberNudgeyCelebrationState()
    val pendingGrowthStore = koinInject<PendingGrowthStore>()
    LaunchedEffect(state.phase, state.completedSession?.id) {
        val sessionId = state.completedSession?.id ?: return@LaunchedEffect
        if (state.phase == FocusPhase.COMPLETED) {
            // Plant this completed session for the next Progress visit. This
            // only records a local pending flag — it must never navigate.
            pendingGrowthStore.markPending(sessionId)
            celebration.trigger(
                NudgeyCelebrationEvent(
                    id = "focus-completed-$sessionId",
                    kind = NudgeyCelebrationKind.FOCUS_COMPLETED,
                ),
            )
        }
    }
    NudgeyCelebrationHost(state = celebration, modifier = Modifier.fillMaxSize())

    if (state.endSessionDialogVisible) {
        FocusDialog(
            backdrop = glassBackdrop,
            title = stringResource(Res.string.focus_end_session_title),
            body = stringResource(Res.string.focus_end_session_body),
            confirmLabel = stringResource(Res.string.focus_end_session),
            dismissLabel = stringResource(Res.string.focus_keep_focusing),
            onConfirm = {
                haptics.perform(NudgeyHaptic.DESTRUCTIVE_CONFIRM)
                onConfirmEnd()
            },
            onDismiss = onDismissEndDialog,
            destructive = true,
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

    // A failed start is already rendered as the full-screen ERROR state; the
    // dialog is reserved for errors that occur while a session is on screen.
    val dialogError = state.error
    if (dialogError != null && state.phase != FocusPhase.ERROR) {
        FocusDialog(
            backdrop = glassBackdrop,
            title = stringResource(Res.string.focus_error_title),
            body = stringResource(dialogError.messageRes()),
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
    val palette = nudgeyTheme().palette
    // One shared environmental rhythm: the glow breathes on the ambient clock
    // and is read only in graphicsLayer, so it never recomposes the screen.
    val clock = LocalNudgeyAmbientClock.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                val phase = ambientPhase(
                    clock.seconds.value,
                    NudgeyMotion.Ambient.Focus / 1000f,
                )
                alpha = 0.04f + 0.08f * (0.5f + 0.5f * sin(phase * 6.2832f))
            }
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        palette.accent.copy(alpha = 0.22f),
                        palette.accentSecondary.copy(alpha = 0.06f),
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
    onSelectPreset: (com.littlebridge.nudgey.core.domain.focus.FocusPreset) -> Unit,
    onToggleNotifications: () -> Unit,
    onToggleKeepMeInFocus: () -> Unit,
    bottomContentPadding: Dp,
    backdrop: Backdrop?,
    sharedTransition: NudgeySharedTransition?,
) {
    val palette = nudgeyTheme().palette
    val controlsScroll = rememberScrollState()
    val mainScroll = rememberScrollState()
    val simplifyGlass = LocalNudgeyLowRam.current
    CompositionLocalProvider(LocalGlassSimplified provides simplifyGlass) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val compact = maxHeight < 690.dp
        val landscape = maxWidth > maxHeight && maxWidth >= WideNavigationMinWidth
        val ringSize = (maxWidth - 40.dp)
            .coerceAtMost(maxHeight * 0.385f)
            .coerceIn(216.dp, 350.dp)
        val horizontalPadding = if (compact) 18.dp else 24.dp

        val posture = LocalNudgeyPosture.current
        val landscapeRing = (maxHeight * 0.52f).coerceIn(240.dp, 380.dp)
        val tabletopRing = (maxHeight * 0.30f).coerceIn(150.dp, 280.dp)

        val timerPane: @Composable (Modifier, Dp) -> Unit = { paneModifier, ring ->
            Box(
                modifier = paneModifier.testTag("focus_timer_pane"),
                contentAlignment = Alignment.Center,
            ) {
                FocusTimerRing(
                    remainingMillis = state.remainingMillis,
                    progress = state.progress,
                    paused = state.isPaused,
                    phase = state.phase,
                    timeLabel = stringResource(Res.string.focus_time_label),
                    pausedLabel = stringResource(Res.string.focus_paused_label),
                    ringSize = ring,
                    backdrop = backdrop,
                    sharedTransition = sharedTransition,
                )
            }
        }
        val controlsPane: @Composable (Modifier) -> Unit = { paneModifier ->
            Column(
                modifier = paneModifier
                    .verticalScroll(controlsScroll)
                    .padding(vertical = NudgeySpacing.Large)
                    .testTag("focus_controls_pane"),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (state.phase == FocusPhase.READY) {
                    FocusPresetSelector(
                        selected = state.focusPreset,
                        onSelect = onSelectPreset,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                }
                if (state.intention.isNotBlank()) {
                    FocusIntentionPill(
                        text = stringResource(
                            Res.string.focus_intention_pill,
                            state.intention,
                        ),
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                }
                FocusControlPanel(
                    state = state,
                    onPauseResume = onPauseResume,
                    onToggleNotifications = onToggleNotifications,
                    onToggleKeepMeInFocus = onToggleKeepMeInFocus,
                    backdrop = backdrop,
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                Text(
                    text = stringResource(Res.string.focus_controls_note),
                    modifier = Modifier.padding(horizontal = 6.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMid,
                    textAlign = TextAlign.Center,
                )
                if (state.showMotivationalQuotes) {
                    Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                    FocusQuoteCard(backdrop = backdrop)
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.XLarge + bottomContentPadding))
            }
        }

        when {
            posture.isTabletop -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                ) {
                    Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        FocusHeader(
                            onClose = onClose,
                            compact = true,
                            backdrop = backdrop,
                            sharedTransition = sharedTransition,
                        )
                        timerPane(
                            Modifier.weight(1f).fillMaxWidth(),
                            tabletopRing,
                        )
                    }
                    if (posture.hasHinge) {
                        Spacer(modifier = Modifier.height(posture.hingeThickness))
                    }
                    controlsPane(Modifier.weight(1f).fillMaxWidth())
                }
            }
            posture.isBook || landscape -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    FocusHeader(
                        onClose = onClose,
                        compact = true,
                        backdrop = backdrop,
                        sharedTransition = sharedTransition,
                    )
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = if (posture.isBook) 16.dp else 32.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        timerPane(
                            Modifier.weight(1.1f).fillMaxHeight(),
                            landscapeRing,
                        )
                        if (posture.isBook && posture.hasHinge) {
                            Spacer(modifier = Modifier.width(posture.hingeThickness))
                        }
                        controlsPane(Modifier.weight(0.9f).fillMaxHeight())
                    }
                }
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(mainScroll)
                            .padding(horizontal = horizontalPadding)
                            .padding(bottom = 168.dp + bottomContentPadding),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        FocusHeader(
                            onClose = onClose,
                            compact = compact,
                            backdrop = backdrop,
                            sharedTransition = sharedTransition,
                        )
                        Spacer(modifier = Modifier.height(if (compact) 10.dp else 24.dp))
                        if (state.phase == FocusPhase.READY) {
                            FocusPresetSelector(
                                selected = state.focusPreset,
                                onSelect = onSelectPreset,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(modifier = Modifier.height(if (compact) 8.dp else 12.dp))
                        }
                        if (state.intention.isNotBlank()) {
                            FocusIntentionPill(
                                text = stringResource(Res.string.focus_intention_pill, state.intention),
                            )
                            Spacer(modifier = Modifier.height(if (compact) 8.dp else 12.dp))
                        }
                        FocusTimerRing(
                            remainingMillis = state.remainingMillis,
                            progress = state.progress,
                            paused = state.isPaused,
                            phase = state.phase,
                            timeLabel = stringResource(Res.string.focus_time_label),
                            pausedLabel = stringResource(Res.string.focus_paused_label),
                            ringSize = ringSize,
                            backdrop = backdrop,
                            sharedTransition = sharedTransition,
                        )
                        Spacer(modifier = Modifier.height(if (compact) 14.dp else 24.dp))
                        Text(
                            text = stringResource(Res.string.focus_controls_note),
                            modifier = Modifier.padding(horizontal = 6.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMid,
                            textAlign = TextAlign.Center,
                        )
                        if (state.showMotivationalQuotes) {
                            Spacer(modifier = Modifier.height(if (compact) 10.dp else 24.dp))
                            FocusQuoteCard(backdrop = backdrop)
                        }
                        Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
                    }
                    FocusBottomDock(
                        state = state,
                        onPauseResume = onPauseResume,
                        onToggleNotifications = onToggleNotifications,
                        onToggleKeepMeInFocus = onToggleKeepMeInFocus,
                        onEnd = onClose,
                        backdrop = backdrop,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = horizontalPadding, vertical = NudgeySpacing.Small),
                    )
                }
            }
        }
    }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FocusPresetSelector(
    selected: FocusPreset,
    onSelect: (FocusPreset) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    Column(modifier = modifier.testTag("focus_presets")) {
        Text(
            text = stringResource(Res.string.focus_preset_title),
            style = MaterialTheme.typography.labelMedium,
            color = palette.textMid,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.XSmall))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
            verticalArrangement = Arrangement.spacedBy(NudgeySpacing.XSmall),
        ) {
            FocusPreset.entries.forEach { preset ->
                val active = preset == selected
                val shape = NudgeyRadius.PillShape
                Row(
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .clip(shape)
                        .background(
                            if (active) palette.accent.copy(alpha = 0.16f)
                            else palette.glassTintTop.copy(alpha = 0.34f),
                        )
                        .border(
                            1.dp,
                            if (active) palette.accent.copy(alpha = 0.55f)
                            else palette.glassBorderTop.copy(alpha = 0.22f),
                            shape,
                        )
                        .selectable(
                            selected = active,
                            role = Role.RadioButton,
                            onClick = { onSelect(preset) },
                        )
                        .padding(horizontal = NudgeySpacing.Medium, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = when (preset) {
                            FocusPreset.CLASSIC -> stringResource(Res.string.focus_preset_classic)
                            FocusPreset.DEEP -> stringResource(Res.string.focus_preset_deep)
                            FocusPreset.SPRINT -> stringResource(Res.string.focus_preset_sprint)
                            FocusPreset.CUSTOM -> stringResource(Res.string.focus_preset_custom)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) palette.accentInk else palette.textHigh,
                        maxLines = 1,
                    )
                    val presetDuration = preset.durationMinutes
                    val presetBreak = preset.breakMinutes
                    if (presetDuration != null && presetBreak != null) {
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = stringResource(
                                Res.string.focus_preset_value,
                                presetDuration,
                                presetBreak,
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textMid,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FocusIntentionPill(
    text: String,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val shape = NudgeyRadius.PillShape
    Row(
        modifier = modifier
            .widthIn(max = 440.dp)
            .clip(shape)
            .background(palette.glassTintTop.copy(alpha = 0.34f))
            .border(1.dp, palette.glassBorderTop.copy(alpha = 0.22f), shape)
            .padding(horizontal = NudgeySpacing.Large, vertical = NudgeySpacing.Small)
            .testTag("focus_intention_pill"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Outlined.CenterFocusStrong,
            contentDescription = null,
            tint = palette.accentInk,
            modifier = Modifier.size(15.dp),
        )
        Spacer(modifier = Modifier.width(NudgeySpacing.Small))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = palette.textHigh,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FocusReflectionCard(
    mood: FocusReflectionMood?,
    tag: String?,
    onReflect: (FocusReflectionMood) -> Unit,
    onTag: (String?) -> Unit,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val shape = RoundedCornerShape(NudgeyRadius.XLarge)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(focusGlassCard(backdrop, shape))
            .padding(NudgeySpacing.Large)
            .testTag("focus_reflection_card"),
    ) {
        Text(
            text = stringResource(Res.string.focus_reflection_title),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = palette.textHigh,
        )
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
            verticalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
        ) {
            FocusChoiceChip(
                label = stringResource(Res.string.focus_reflection_distracted),
                selected = mood == FocusReflectionMood.DISTRACTED,
                tag = "focus_reflection_distracted",
            ) { onReflect(FocusReflectionMood.DISTRACTED) }
            FocusChoiceChip(
                label = stringResource(Res.string.focus_reflection_okay),
                selected = mood == FocusReflectionMood.OKAY,
                tag = "focus_reflection_okay",
            ) { onReflect(FocusReflectionMood.OKAY) }
            FocusChoiceChip(
                label = stringResource(Res.string.focus_reflection_focused),
                selected = mood == FocusReflectionMood.FOCUSED,
                tag = "focus_reflection_focused",
            ) { onReflect(FocusReflectionMood.FOCUSED) }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(Res.string.focus_tag_title),
            style = MaterialTheme.typography.labelMedium,
            color = palette.textMid,
        )
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
            verticalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
        ) {
            listOf<Pair<String, org.jetbrains.compose.resources.StringResource>>(
                "study" to Res.string.focus_tag_study,
                "work" to Res.string.focus_tag_work,
                "creative" to Res.string.focus_tag_creative,
                "reading" to Res.string.focus_tag_reading,
            ).forEach { (key, label) ->
                FocusChoiceChip(
                    label = stringResource(label),
                    selected = tag == key,
                    tag = "focus_tag_$key",
                ) { onTag(if (tag == key) null else key) }
            }
        }
    }
}

@Composable
private fun FocusChoiceChip(
    label: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val shape = NudgeyRadius.PillShape
    Box(
        modifier = Modifier
            .testTag(tag)
            .clip(shape)
            .background(
                if (selected) palette.accent else palette.glassTintTop.copy(alpha = 0.45f),
            )
            .border(
                width = 1.dp,
                color = if (selected) {
                    palette.accent
                } else {
                    palette.glassBorderTop.copy(alpha = 0.24f)
                },
                shape = shape,
            )
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(horizontal = 13.dp, vertical = NudgeySpacing.Small),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = if (selected) palette.onAccent else palette.textHigh,
            maxLines = 1,
        )
    }
}

@Composable
private fun focusGlassCard(backdrop: Backdrop?, shape: Shape): Modifier {
    val palette = nudgeyTheme().palette
    return if (backdrop != null) {
        Modifier.nudgeyGlassSurface(
            backdrop = backdrop,
            shape = shape,
            tintTop = palette.glassTintTop.copy(alpha = 0.34f),
            tintBottom = MaterialTheme.colorScheme.background.copy(alpha = 0.46f),
            blurRadius = 10.dp,
            lensHeight = 14.dp,
            lensAmount = 18.dp,
            shadowRadius = 12.dp,
            shadowColor = Color.Black.copy(alpha = 0.28f),
            sheenAlpha = palette.glassSheen.alpha,
        )
    } else {
        Modifier
            .clip(shape)
            .background(palette.glassTintTop.copy(alpha = 0.66f))
            .border(1.dp, palette.glassBorderTop.copy(alpha = 0.22f), shape)
    }
}

@Composable
private fun FocusHeader(
    onClose: () -> Unit,
    compact: Boolean,
    backdrop: Backdrop?,
    sharedTransition: NudgeySharedTransition?,
) {
    val palette = nudgeyTheme().palette
    val closeGlass = if (backdrop != null) {
        Modifier.nudgeyGlassCircle(
            backdrop = backdrop,
            tintTop = palette.textHigh.copy(alpha = 0.10f),
            tintBottom = palette.textHigh.copy(alpha = 0.04f),
        )
    } else {
        Modifier
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(48.dp)) {
            val closeLabel = stringResource(Res.string.focus_close)
            NudgeyTooltip(text = closeLabel) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(48.dp)
                    .then(closeGlass)
                    .clip(CircleShape)
                    .nudgeyFocusRing(CircleShape)
                    .testTag("focus_close")
                    .clickable(
                        onClickLabel = closeLabel,
                        onClick = onClose,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = closeLabel,
                    tint = palette.textHigh,
                    modifier = Modifier.size(28.dp),
                )
            }
            }
            NudgeyLogo(
                size = 40.dp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .nudgeySharedElement(sharedTransition, NudgeySharedKeys.FocusMark),
            )
        }
        Text(
            text = stringResource(Res.string.focus_mode),
            style = MaterialTheme.typography.labelMedium.copy(
                letterSpacing = 2.4.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = palette.accentInk,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(if (compact) 4.dp else 8.dp))
        Text(
            text = stringResource(Res.string.focus_title),
            modifier = Modifier.nudgeySharedElement(sharedTransition, NudgeySharedKeys.FocusTitle),
            style = if (compact) {
                MaterialTheme.typography.headlineLarge
            } else {
                MaterialTheme.typography.displaySmall
            },
            color = palette.textHigh,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(if (compact) 2.dp else 6.dp))
        Text(
            text = stringResource(Res.string.focus_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = palette.textMid,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * The focus and break tickers publish progress every 500 ms. Keeping the ring
 * tween shorter than that cadence lets it settle between ticks instead of
 * re-arming a 60 fps animation on every update.
 */
private const val FOCUS_PROGRESS_TWEEN_MILLIS = NudgeyMotion.Fast

/** Embers trailing the active Fire arc; one phase, reused inside the draw pass. */
private const val FOCUS_EMBER_TRAIL_COUNT = 7

@Composable
private fun FocusTimerRing(
    remainingMillis: Long,
    progress: Float,
    paused: Boolean,
    phase: FocusPhase,
    timeLabel: String,
    pausedLabel: String,
    ringSize: Dp,
    backdrop: Backdrop?,
    sharedTransition: NudgeySharedTransition?,
) {
    val palette = nudgeyTheme().palette
    val isOcean = nudgeyTheme().id.isOcean
    val isForest = nudgeyTheme().id.isForest
    val isFire = nudgeyTheme().id.isFire
    val reduceMotion = rememberReduceMotion()
    val animatedProgress = animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(
            durationMillis = motionDuration(FOCUS_PROGRESS_TWEEN_MILLIS, reduceMotion),
            easing = NudgeyMotion.StandardEasing,
        ),
        label = "focusProgress",
    )
    val ringMotion = focusRingMotion(if (paused) FocusPhase.PAUSED else phase)
    val ambientClock = LocalNudgeyAmbientClock.current
    val timerDescription = stringResource(Res.string.focus_timer_description)

    Box(
        modifier = Modifier
            .size(ringSize)
            .nudgeySharedElement(sharedTransition, NudgeySharedKeys.FocusOrb)
            .testTag("focus_timer_ring")
            .semantics {
                contentDescription = timerDescription
                progressBarRangeInfo = ProgressBarRangeInfo(progress.coerceIn(0f, 1f), 0f..1f)
            },
        contentAlignment = Alignment.Center,
    ) {
        if (backdrop != null) {
            Box(
                modifier = Modifier
                    .size(ringSize * 0.84f)
                    .nudgeyGlassCircle(
                        backdrop = backdrop,
                        tintTop = palette.glassTintTop.copy(alpha = 0.20f),
                        tintBottom = MaterialTheme.colorScheme.background.copy(alpha = 0.34f),
                        blurRadius = 16.dp,
                        lensHeight = 18.dp,
                        lensAmount = 24.dp,
                        shadowRadius = 18.dp,
                        shadowColor = Color.Black.copy(alpha = 0.30f),
                    ),
            )
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            val progress = animatedProgress.value
            val seconds = ambientClock.seconds.value
            val tail = ambientPhase(seconds, NudgeyMotion.Ambient.FishTail / 1000f) * 6.2832f
            val breath = if (ringMotion.breathing && !reduceMotion) {
                sin(seconds / ringMotion.breathPeriodSeconds * 6.2832f)
            } else {
                0f
            }
            val breathScale = 1f + breath * ringMotion.breathAmplitude
            val stroke = size.minDimension * 0.047f
            val radius = (size.minDimension - stroke) / 2f
            // State-driven halo: invitational before a session, steady while
            // running, visibly dimmer and slower when paused.
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.accent.copy(
                            alpha = ringMotion.glowAlpha * (0.85f + 0.15f * breath),
                        ),
                        Color.Transparent,
                    ),
                ),
                radius = radius * 1.18f * (1f + breath * ringMotion.breathAmplitude * 0.5f),
            )
            drawCircle(
                color = palette.accent.copy(alpha = 0.18f),
                radius = radius * breathScale,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawCircle(
                color = palette.glassBorderTop.copy(alpha = 0.55f),
                radius = radius - stroke * 1.55f,
                style = Stroke(width = 1.2.dp.toPx()),
            )
            if (progress > 0.01f) {
                val sweep = 360f * progress
                val arcAlpha = (ringMotion.arcAlpha * (0.9f + 0.1f * breath)).coerceIn(0f, 1f)
                val gradient = Brush.sweepGradient(
                    0.01f to palette.accent.copy(alpha = arcAlpha),
                    0.42f to palette.accent.copy(alpha = arcAlpha),
                    0.74f to palette.accentSecondary.copy(alpha = arcAlpha),
                    0.99f to palette.accentTertiary.copy(alpha = arcAlpha),
                )
                rotate(degrees = -90f) {
                    if (progress > 0.04f) {
                        drawArc(
                            color = palette.accent.copy(alpha = 0.15f),
                            startAngle = 0f,
                            sweepAngle = sweep,
                            useCenter = false,
                            style = Stroke(width = stroke * 2.15f, cap = StrokeCap.Round),
                        )
                        drawArc(
                            color = palette.accentSecondary.copy(alpha = 0.10f),
                            startAngle = 0f,
                            sweepAngle = sweep,
                            useCenter = false,
                            style = Stroke(width = stroke * 3.05f, cap = StrokeCap.Round),
                        )
                    }
                    drawArc(
                        brush = gradient,
                        startAngle = 0f,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                    )
                }
            }
            val trailRadius = (size.minDimension - stroke) / 2f
            if (isOcean) {
                focusFishSchool(progress).forEach { fish ->
                    val fishAngle = -90f + 360f * fish.progress
                    val fishRadians = Math.toRadians(fishAngle.toDouble())
                    val body = when (fish.color) {
                        FocusFishColor.CORAL -> palette.danger
                        FocusFishColor.AQUA -> lerp(
                            palette.accentSecondary,
                            palette.backdropGradient.first(),
                            0.30f,
                        )
                        FocusFishColor.GOLD -> lerp(
                            palette.accentTertiary,
                            palette.danger,
                            0.25f,
                        )
                        FocusFishColor.TEAL -> lerp(
                            palette.accent,
                            palette.backdropGradient.first(),
                            0.22f,
                        )
                    }
                    val fin = lerp(body, palette.textHigh, 0.15f)
                    val stripe = when (fish.color) {
                        FocusFishColor.CORAL, FocusFishColor.GOLD -> palette.textHigh
                        FocusFishColor.AQUA, FocusFishColor.TEAL -> palette.backdropGradient.last()
                    }
                    drawOceanFish(
                        center = Offset(
                            x = size.width / 2f + cos(fishRadians).toFloat() * trailRadius,
                            y = size.height / 2f + sin(fishRadians).toFloat() * trailRadius,
                        ),
                        length = size.minDimension * fish.lengthFraction,
                        bodyColor = body.copy(alpha = body.alpha * fish.alpha),
                        finColor = fin.copy(alpha = fin.alpha * fish.alpha),
                        stripeColor = stripe.copy(alpha = stripe.alpha * fish.alpha * 0.85f),
                        eyeColor = palette.textHigh.copy(
                            alpha = palette.textHigh.alpha * fish.alpha,
                        ),
                        pupilColor = palette.backdropGradient.first().copy(alpha = fish.alpha),
                        rotationDegrees = fishAngle + 90f,
                        tailPhase = if (reduceMotion) {
                            0.9f + fish.tailPhaseOffset
                        } else {
                            tail + fish.tailPhaseOffset
                        },
                    )
                }
            } else if (isForest) {
                val leafColors = listOf(
                    palette.accent,
                    palette.accentSecondary,
                    palette.accentTertiary,
                )
                focusLeafTrail(progress).forEachIndexed { index, leaf ->
                    val leafAngle = -90f + 360f * leaf.progress
                    val leafRadians = Math.toRadians(leafAngle.toDouble())
                    val leafColor = leafColors[index % leafColors.size]
                    drawForestLeaf(
                        center = Offset(
                            x = size.width / 2f + cos(leafRadians).toFloat() * trailRadius,
                            y = size.height / 2f + sin(leafRadians).toFloat() * trailRadius,
                        ),
                        size = size.minDimension * leaf.sizeFraction,
                        color = leafColor.copy(alpha = leafColor.alpha * leaf.alpha),
                        rotationDegrees = leafAngle + 90f,
                        swayPhase = if (reduceMotion) {
                            0.9f + leaf.swayPhaseOffset
                        } else {
                            tail + leaf.swayPhaseOffset
                        },
                    )
                }
            }
        }

        if (isFire && !LocalNudgeyLowRam.current) {
            // Ember trail behind the active arc. It reuses the ring's existing
            // ambient phase (tail) instead of starting a second infinite loop,
            // and freezes to a stable frame under reduced motion/low-RAM.
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .testTag("focus_identity_ornament"),
            ) {
                val sweep = 360f * animatedProgress.value
                val seconds = ambientClock.seconds.value
                val tail = ambientPhase(seconds, NudgeyMotion.Ambient.FishTail / 1000f) * 6.2832f
                val stroke = size.minDimension * 0.047f
                val orbit = (size.minDimension - stroke) / 2f
                val phase = if (reduceMotion) 0.9f else tail
                repeat(FOCUS_EMBER_TRAIL_COUNT) { index ->
                    val emberAngle = -90f + sweep - index * 9f
                    if (emberAngle < -90f) return@repeat
                    val radians = Math.toRadians(emberAngle.toDouble())
                    val twinkle = 0.55f + 0.45f * sin(phase + index * 1.7f)
                    val drift = orbit + stroke * 0.55f +
                        stroke * 0.35f * sin(phase * 0.7f + index)
                    val emberColor = when (index % 3) {
                        0 -> palette.accentTertiary
                        1 -> palette.accent
                        else -> palette.accentSecondary
                    }
                    val head = (1f - index / FOCUS_EMBER_TRAIL_COUNT.toFloat())
                    drawCircle(
                        color = emberColor.copy(
                            alpha = (emberColor.alpha * twinkle * head).coerceIn(0f, 1f),
                        ),
                        radius = stroke * (0.34f - index * 0.02f).coerceAtLeast(0.12f),
                        center = Offset(
                            x = size.width / 2f + cos(radians).toFloat() * drift,
                            y = size.height / 2f + sin(radians).toFloat() * drift,
                        ),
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
                color = palette.textHigh,
                textAlign = TextAlign.Center,
            )
            Text(
                text = if (paused) pausedLabel else timeLabel,
                modifier = Modifier.testTag("focus_state_label").semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.labelMedium.copy(
                    letterSpacing = 2.2.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = if (paused) palette.accentInk else palette.textMid,
            )
        }
    }
}

@Composable
private fun FocusBottomDock(
    state: FocusUiState,
    onPauseResume: () -> Unit,
    onToggleNotifications: () -> Unit,
    onToggleKeepMeInFocus: () -> Unit,
    onEnd: () -> Unit,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    Column(
        modifier = modifier.testTag("focus_bottom_dock"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        FocusControlPanel(
            state = state,
            onPauseResume = onPauseResume,
            onToggleNotifications = onToggleNotifications,
            onToggleKeepMeInFocus = onToggleKeepMeInFocus,
            backdrop = backdrop,
        )
        TextButton(
            onClick = onEnd,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("focus_end_session"),
        ) {
            Text(
                text = stringResource(Res.string.focus_end_session),
                style = MaterialTheme.typography.labelLarge,
                color = palette.textMid,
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
    val palette = nudgeyTheme().palette
    val reduceMotion = rememberReduceMotion()
    val centralActionLabel = when {
        state.phase == FocusPhase.READY -> stringResource(Res.string.focus_start)
        state.isPaused -> stringResource(Res.string.focus_resume)
        else -> stringResource(Res.string.focus_pause)
    }
    val shape = RoundedCornerShape(NudgeyRadius.XXLarge)
    val panel = if (backdrop != null) {
        Modifier
            .fillMaxWidth()
            .nudgeyGlassSurface(
                backdrop = backdrop,
                shape = shape,
                tintTop = palette.glassTintTop.copy(alpha = 0.34f),
                tintBottom = MaterialTheme.colorScheme.background.copy(alpha = 0.46f),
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
            .background(palette.glassTintTop.copy(alpha = 0.66f))
            .border(1.dp, palette.textHigh.copy(alpha = 0.13f), shape)
    }
    Box(modifier = panel) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = NudgeySpacing.Medium, vertical = NudgeySpacing.XLarge),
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
            Spacer(modifier = Modifier.width(NudgeySpacing.Small))
            Box(
                modifier = Modifier
                    .size(94.dp)
                    .nudgeyStaticGlass(
                        shape = CircleShape,
                        tintTop = Color.Transparent,
                        tintBottom = Color.Transparent,
                        borderBrush = Brush.verticalGradient(
                            listOf(
                                palette.textHigh.copy(alpha = 0.38f),
                                palette.accent.copy(alpha = 0.30f),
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
                                colors = listOf(palette.accent, palette.accent, palette.accentSecondary),
                            ),
                        )
                        .testTag("focus_pause_resume")
                        .clickable(
                            onClickLabel = centralActionLabel,
                            onClick = onPauseResume,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    AnimatedContent(
                        targetState = state.isPaused || state.phase == FocusPhase.READY,
                        transitionSpec = {
                            (fadeIn(tween(motionDuration(NudgeyMotion.Fast, reduceMotion))) +
                                scaleIn(
                                    tween(motionDuration(NudgeyMotion.Fast, reduceMotion)),
                                    initialScale = 0.78f,
                                )) togetherWith
                                (fadeOut(tween(motionDuration(NudgeyMotion.Fast, reduceMotion))) +
                                    scaleOut(
                                        tween(motionDuration(NudgeyMotion.Fast, reduceMotion)),
                                        targetScale = 0.78f,
                                    ))
                        },
                        label = "panelPauseResumeIcon",
                    ) { paused ->
                        Icon(
                            imageVector = if (paused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                            contentDescription = centralActionLabel,
                            tint = palette.onAccent,
                            modifier = Modifier.size(if (paused) 42.dp else 46.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(NudgeySpacing.Small))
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
    val palette = nudgeyTheme().palette
    val active = toggle == FocusToggleState.ON
    val permission = toggle == FocusToggleState.PERMISSION_REQUIRED
    val status = when (toggle) {
        FocusToggleState.ON -> stringResource(Res.string.focus_state_on)
        FocusToggleState.OFF -> stringResource(Res.string.focus_state_off)
        FocusToggleState.PERMISSION_REQUIRED -> stringResource(Res.string.focus_state_permission)
        FocusToggleState.ENABLING -> stringResource(Res.string.focus_state_enabling)
    }
    val tint = when {
        active -> palette.accent
        permission -> WarmAmber
        else -> palette.textMid
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(NudgeyRadius.Large))
            .nudgeyFocusRing(RoundedCornerShape(NudgeyRadius.Large))
            .clickable(
                enabled = toggle != FocusToggleState.ENABLING,
                onClickLabel = label,
                onClick = onClick,
            )
            .padding(vertical = NudgeySpacing.XSmall),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .nudgeyStaticGlass(
                    shape = CircleShape,
                    tintTop = if (active) palette.accent.copy(alpha = 0.20f) else palette.textHigh.copy(alpha = 0.09f),
                    tintBottom = if (active) palette.accent.copy(alpha = 0.08f) else palette.textHigh.copy(alpha = 0.04f),
                    borderBrush = Brush.verticalGradient(
                        listOf(
                            palette.textHigh.copy(alpha = 0.18f),
                            if (active) palette.accent.copy(alpha = 0.55f) else palette.textHigh.copy(alpha = 0.08f),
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
            color = palette.textHigh,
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
    val palette = nudgeyTheme().palette
    val contentRepository = koinInject<StaticContentRepository>()
    val content by contentRepository.snapshot.collectAsStateWithLifecycle()
    val language by koinInject<LocaleController>().current.collectAsStateWithLifecycle()
    val clock = koinInject<FocusSessionClock>()
    // Include the local epoch day so the quote can rotate at midnight while
    // the app stays open (B-06).
    val epochDay = clock.localEpochDay()
    val remoteQuote: Pair<RemoteQuote, String>? = remember(content.quotes, language.tag, epochDay) {
        if (content.quotes.isEmpty()) null else {
            val ordered = content.quotes.sortedBy { it.weight }
            val quote = ordered[((epochDay % ordered.size) + ordered.size).toInt() % ordered.size]
            val tag = language.tag?.substringBefore('-')?.lowercase()
            val localized = tag?.let { quote.copy[it] }
            val text = when {
                localized != null -> localized
                // Server copy is English-first; for other locales keep the
                // bundled localized quote instead of regressing to English (B-03).
                tag == null || tag == "en" -> quote.copy["en"] ?: quote.copy.values.firstOrNull()
                else -> null
            }
            if (text.isNullOrBlank()) null else quote to text
        }
    }
    val fallbackQuote = stringResource(Res.string.focus_quote)
    val quoteText = remoteQuote?.second ?: fallbackQuote
    val quoteAuthor = remoteQuote?.first?.author
    val shape = RoundedCornerShape(NudgeyRadius.XLarge)
    val surface = if (backdrop != null) {
        Modifier
            .fillMaxWidth()
            .nudgeyGlassSurface(
                backdrop = backdrop,
                shape = shape,
                tintTop = palette.glassTintTop.copy(alpha = 0.30f),
                tintBottom = MaterialTheme.colorScheme.background.copy(alpha = 0.40f),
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
            .background(palette.glassTintTop.copy(alpha = 0.54f))
            .border(1.dp, palette.textHigh.copy(alpha = 0.10f), shape)
    }
    Box(modifier = surface) {
        Row(
            modifier = Modifier.padding(horizontal = NudgeySpacing.XLarge, vertical = NudgeySpacing.Large),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(palette.accent.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = themeMotif(Icons.Outlined.Eco, Icons.Outlined.Waves),
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(28.dp),
                )
            }
            Spacer(modifier = Modifier.width(NudgeySpacing.Large))
            Column {
                Text(
                    text = quoteText,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium,
                        lineHeight = 25.sp,
                    ),
                    color = palette.textHigh,
                )
                if (quoteAuthor != null) {
                    Spacer(modifier = Modifier.height(NudgeySpacing.XSmall))
                    Text(
                        text = "— $quoteAuthor",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textMid,
                    )
                }
            }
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
    sharedTransition: NudgeySharedTransition?,
) {
    val palette = nudgeyTheme().palette
    val themeCopy = nudgeyTheme().copy
    val reduceMotion = rememberReduceMotion()
    val haptics = rememberNudgeyHaptics()
    val breathScale = remember { mutableFloatStateOf(1f) }
    var breathPhase by remember { mutableStateOf(BreathPhase.INHALE) }

    LaunchedEffect(state.breakPaused, reduceMotion) {
        breathScale.floatValue = 1f
        if (state.breakPaused || reduceMotion) {
            breathPhase = BreathPhase.INHALE
            return@LaunchedEffect
        }
        var startedAtNanos = 0L
        withFrameNanos { startedAtNanos = it }
        while (true) {
            withFrameNanos { frameNanos ->
                val breath = breathState((frameNanos - startedAtNanos) / 1_000_000L)
                breathScale.floatValue = breathRingScale(breath)
                breathPhase = breath.phase
            }
        }
    }
    LaunchedEffect(breathPhase, state.breakPaused, reduceMotion, haptics) {
        if (!state.breakPaused && !reduceMotion && breathPhase != BreathPhase.HOLD) {
            haptics.perform(NudgeyHaptic.BREATH_CUE)
        }
    }
    val breathCue = when {
        state.breakPaused -> Res.string.focus_breath_paused
        breathPhase == BreathPhase.INHALE -> Res.string.focus_breath_in
        breathPhase == BreathPhase.HOLD -> Res.string.focus_breath_hold
        else -> Res.string.focus_breath_out
    }
    val closeGlass = if (backdrop != null) {
        Modifier.nudgeyGlassCircle(
            backdrop = backdrop,
            tintTop = palette.textHigh.copy(alpha = 0.10f),
            tintBottom = palette.textHigh.copy(alpha = 0.04f),
        )
    } else {
        Modifier
    }
    val breakScroll = rememberScrollState()
    val simplifyGlass = LocalNudgeyLowRam.current
    CompositionLocalProvider(LocalGlassSimplified provides simplifyGlass) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val compact = maxHeight < 690.dp
        val ringSize = (maxWidth - 40.dp)
            .coerceAtMost(maxHeight * 0.385f)
            .coerceIn(216.dp, 350.dp)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(breakScroll)
                .padding(horizontal = if (compact) 18.dp else 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(modifier = Modifier.fillMaxWidth().height(48.dp)) {
                val closeLabel = stringResource(Res.string.focus_close)
                NudgeyTooltip(text = closeLabel) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(48.dp)
                        .then(closeGlass)
                        .clip(CircleShape)
                        .nudgeyFocusRing(CircleShape)
                        .clickable(
                            onClickLabel = closeLabel,
                            onClick = onClose,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = closeLabel,
                        tint = palette.textHigh,
                        modifier = Modifier.size(28.dp),
                    )
                }
                }
            }
            Text(
                text = stringResource(themeCopy.breakEyebrow),
                style = MaterialTheme.typography.labelMedium.copy(
                    letterSpacing = 2.4.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = palette.accentInk,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(if (compact) 4.dp else 8.dp))
            Text(
                text = stringResource(
                    if (state.breakIsLong) themeCopy.breakTitleLong else themeCopy.breakTitleShort,
                ),
                style = if (compact) {
                    MaterialTheme.typography.headlineLarge
                } else {
                    MaterialTheme.typography.displaySmall
                },
                color = palette.textHigh,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(if (compact) 2.dp else 6.dp))
            Text(
                text = stringResource(themeCopy.breakBody),
                style = MaterialTheme.typography.bodyLarge,
                color = palette.textMid,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(if (compact) 18.dp else 28.dp))
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(ringSize + 26.dp)
                        .graphicsLayer {
                            val scale = if (reduceMotion || state.breakPaused) {
                                1f
                            } else {
                                breathScale.floatValue
                            }
                            scaleX = scale
                            scaleY = scale
                            alpha = if (state.breakPaused) 0.55f else 1f
                        }
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    palette.accent.copy(alpha = 0.12f),
                                    palette.accent.copy(alpha = 0.03f),
                                    Color.Transparent,
                                ),
                            ),
                            shape = CircleShape,
                        )
                        .border(
                            width = 1.dp,
                            color = palette.accent.copy(alpha = 0.24f),
                            shape = CircleShape,
                        )
                        .testTag("break_breath_halo"),
                )
                FocusTimerRing(
                    remainingMillis = state.breakRemainingMillis,
                    progress = state.breakProgress,
                    paused = state.breakPaused,
                    phase = FocusPhase.BREAK,
                    timeLabel = stringResource(Res.string.focus_break_time_label),
                    pausedLabel = stringResource(Res.string.focus_break_paused_label),
                    ringSize = ringSize,
                    backdrop = backdrop,
                    sharedTransition = sharedTransition,
                )
            }
            Spacer(modifier = Modifier.height(if (compact) 10.dp else 14.dp))
            Text(
                text = stringResource(breathCue),
                modifier = Modifier
                    .heightIn(min = 20.dp)
                    .testTag("break_breath_cue")
                    .semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.4.sp,
                ),
                color = if (state.breakPaused) palette.textMid else palette.accentInk,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(if (compact) 10.dp else 16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(NudgeyRadius.PillShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(palette.accent, palette.accent, palette.accentSecondary),
                        ),
                    )
                    .clickable(onClick = onPauseResume),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .nudgeyStaticGlass(
                            shape = NudgeyRadius.PillShape,
                            tintTop = Color.Transparent,
                            tintBottom = Color.Transparent,
                            borderBrush = Brush.verticalGradient(
                                listOf(
                                    palette.textHigh.copy(alpha = 0.40f),
                                    palette.accent.copy(alpha = 0.30f),
                                ),
                            ),
                            shadowRadius = 0.dp,
                            sheenAlpha = 0.10f,
                        ),
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = NudgeySpacing.XXLarge),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = if (state.breakPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                        contentDescription = null,
                        tint = palette.onAccent,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(
                            if (state.breakPaused) Res.string.focus_break_resume else Res.string.focus_break_pause,
                        ),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = palette.onAccent,
                    )
                }
            }
            TextButton(onClick = onSkipBreak) {
                Text(
                    text = stringResource(Res.string.focus_break_skip),
                    color = palette.textMid,
                )
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.XLarge + bottomContentPadding))
        }
    }
    }
}

@Composable
private fun FocusCompletedContent(
    state: FocusUiState,
    onClose: () -> Unit,
    onContinue: () -> Unit,
    onReflect: (FocusReflectionMood) -> Unit,
    onReflectTag: (String?) -> Unit,
    bottomContentPadding: Dp,
    backdrop: Backdrop?,
    sharedTransition: NudgeySharedTransition?,
) {
    val palette = nudgeyTheme().palette
    val closeGlass = if (backdrop != null) {
        Modifier.nudgeyGlassCircle(
            backdrop = backdrop,
            tintTop = palette.textHigh.copy(alpha = 0.10f),
            tintBottom = palette.textHigh.copy(alpha = 0.04f),
        )
    } else {
        Modifier
    }
    val completedScroll = rememberScrollState()
    val simplifyGlass = LocalNudgeyLowRam.current
    CompositionLocalProvider(LocalGlassSimplified provides simplifyGlass) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val compact = maxHeight < 720.dp
        val artHeight = (maxHeight * if (compact) 0.33f else 0.41f).coerceIn(210.dp, 390.dp)
        val durationMinutes = state.completedSession?.let { (it.durationMillis / 60_000L).toInt() }
            ?: state.durationMinutes
        val stats = state.stats
        val reduceMotion = rememberReduceMotion()
        val reveal = remember { Animatable(if (reduceMotion) 1f else 0f) }
        val revealState = reveal.asState()
        LaunchedEffect(reduceMotion) {
            if (reduceMotion) {
                reveal.snapTo(1f)
            } else {
                reveal.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        NudgeyMotion.Slow,
                        easing = NudgeyMotion.EnterEasing,
                    ),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(completedScroll)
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
                        tint = palette.textHigh,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(artHeight)
                    .nudgeySharedElement(sharedTransition, NudgeySharedKeys.FocusOrb),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(artHeight * 0.9f)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    palette.accent.copy(alpha = 0.20f),
                                    Color.Transparent,
                                ),
                            ),
                        ),
                )
                if (nudgeyTheme().id.isFire) {
                    // Fire's reward art is the hatched phoenix. The wrapper
                    // keeps the established fire_completion_glow tag used by
                    // FocusCompletionTest and adds the Emberlands reward tag.
                    Box(
                        modifier = Modifier
                            .size(artHeight * 0.9f)
                            .testTag("emberlands_focus_reward"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("fire_completion_glow"),
                            contentAlignment = Alignment.Center,
                        ) {
                            PhoenixCompanion(
                                stage = PhoenixStage.YOUNG,
                                size = artHeight * 0.72f,
                                celebrate = true,
                            )
                        }
                    }
                } else if (nudgeyTheme().id.isOcean) {
                    Box(
                        modifier = Modifier.height(artHeight),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(artHeight * 0.48f)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            palette.accent.copy(alpha = 0.30f),
                                            palette.glassTintTop.copy(alpha = 0.88f),
                                        ),
                                    ),
                                )
                                .border(
                                    width = 1.dp,
                                    color = palette.accent.copy(alpha = 0.55f),
                                    shape = CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = null,
                                tint = palette.accentInk,
                                modifier = Modifier.size(artHeight * 0.22f),
                            )
                        }
                    }
                } else {
                    Image(
                        painter = themePainter(ThemeAssetSlot.FOCUS_SAPLING, FocusRes.drawable.focus_sapling),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth().height(artHeight),
                    )
                }
                if (!nudgeyTheme().id.isOcean) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(artHeight * 0.22f)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.55f),
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
                                    ),
                                ),
                            ),
                    )
                }
            }
            Spacer(modifier = Modifier.height(if (compact) 2.dp else 8.dp))
            NudgeyLogo(
                size = 44.dp,
                modifier = Modifier.nudgeySharedElement(
                    sharedTransition,
                    NudgeySharedKeys.FocusMark,
                ),
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            Text(
                text = stringResource(Res.string.focus_completed_title),
                modifier = Modifier
                    .nudgeySharedElement(sharedTransition, NudgeySharedKeys.FocusTitle)
                    .testTag("focus_completion")
                    .graphicsLayer {
                        val shown = focusCompletionStagger(revealState.value, 0, 4)
                        alpha = shown
                        translationY = (1f - shown) * 12f
                    }
                    .semantics { liveRegion = LiveRegionMode.Polite },
                style = if (compact) {
                    MaterialTheme.typography.displaySmall
                } else {
                    MaterialTheme.typography.displayMedium
                },
                color = palette.textHigh,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            Text(
                text = stringResource(Res.string.focus_completed_body, durationMinutes),
                modifier = Modifier.graphicsLayer {
                    val shown = focusCompletionStagger(revealState.value, 1, 4)
                    alpha = shown
                    translationY = (1f - shown) * 12f
                },
                style = MaterialTheme.typography.bodyLarge,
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
                        val shown = focusCompletionStagger(revealState.value, 2, 4)
                        alpha = shown
                        translationY = (1f - shown) * 12f
                    },
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.accentInk,
                textAlign = TextAlign.Center,
            )
            if (state.intention.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(
                        Res.string.focus_intention_completed,
                        state.intention,
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.accentInk,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.height(if (compact) 16.dp else 24.dp))
            Box(
                modifier = Modifier.graphicsLayer {
                    val shown = focusCompletionStagger(revealState.value, 3, 4)
                    alpha = shown
                    translationY = (1f - shown) * 12f
                },
            ) {
                CompletionStatsCard(
                    durationMinutes = durationMinutes,
                    sessionsToday = stats.sessionsToday,
                    streakDays = stats.streakDays,
                    backdrop = backdrop,
                )
            }
            Spacer(modifier = Modifier.height(if (compact) 14.dp else 18.dp))
            FocusReflectionCard(
                mood = state.reflectionMood,
                tag = state.reflectionTag,
                onReflect = onReflect,
                onTag = onReflectTag,
                backdrop = backdrop,
            )
            Spacer(modifier = Modifier.height(if (compact) 14.dp else 20.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(NudgeyRadius.PillShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(palette.accent, palette.accent, palette.accentSecondary),
                        ),
                    )
                    .clickable(onClick = onContinue),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .nudgeyStaticGlass(
                            shape = NudgeyRadius.PillShape,
                            tintTop = Color.Transparent,
                            tintBottom = Color.Transparent,
                            borderBrush = Brush.verticalGradient(
                                listOf(
                                    palette.textHigh.copy(alpha = 0.40f),
                                    palette.accent.copy(alpha = 0.30f),
                                ),
                            ),
                            shadowRadius = 0.dp,
                            sheenAlpha = 0.10f,
                        ),
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = NudgeySpacing.XXLarge),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Spacer(modifier = Modifier.width(NudgeySpacing.XXLarge))
                    Text(
                        text = stringResource(Res.string.focus_continue),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                        ),
                        color = palette.onAccent,
                        textAlign = TextAlign.Center,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = palette.onAccent,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.XLarge + bottomContentPadding))
        }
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
    val palette = nudgeyTheme().palette
    val shape = RoundedCornerShape(NudgeyRadius.XLarge)
    val surface = if (backdrop != null) {
        Modifier
            .fillMaxWidth()
            .nudgeyGlassSurface(
                backdrop = backdrop,
                shape = shape,
                tintTop = palette.glassTintTop.copy(alpha = 0.34f),
                tintBottom = MaterialTheme.colorScheme.background.copy(alpha = 0.44f),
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
            .background(palette.glassTintTop.copy(alpha = 0.70f))
            .border(1.dp, palette.textHigh.copy(alpha = 0.12f), shape)
    }
    Box(modifier = surface) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = NudgeySpacing.XLarge),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CompletionStat(
                icon = Icons.Outlined.Schedule,
                tint = palette.accent,
                value = stringResource(Res.string.focus_minutes_value, durationMinutes),
                label = stringResource(Res.string.focus_stat_focus_time),
                modifier = Modifier.weight(1f),
            )
            CompletionDivider()
            CompletionStat(
                icon = Icons.Outlined.BarChart,
                tint = palette.accentSecondary,
                value = sessionsToday.toString(),
                label = stringResource(Res.string.focus_stat_total_today),
                modifier = Modifier.weight(1f),
            )
            CompletionDivider()
            CompletionStat(
                icon = Icons.Outlined.LocalFireDepartment,
                tint = WarmAmber,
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
    val palette = nudgeyTheme().palette
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(palette.textHigh.copy(alpha = 0.06f)),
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
            color = palette.textHigh,
            maxLines = 1,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = palette.textMid,
            maxLines = 1,
        )
    }
}

@Composable
private fun CompletionDivider() {
    val palette = nudgeyTheme().palette
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(52.dp)
            .background(palette.textHigh.copy(alpha = 0.12f)),
    )
}

@Composable
private fun FocusErrorContent(
    state: FocusUiState,
    onClose: () -> Unit,
    onRetry: () -> Unit,
    backdrop: Backdrop?,
) {
    val palette = nudgeyTheme().palette
    val shape = RoundedCornerShape(NudgeyRadius.XLarge)
    val surface = if (backdrop != null) {
        Modifier.nudgeyGlassSurface(
            backdrop = backdrop,
            shape = shape,
            tintTop = palette.glassTintTop.copy(alpha = 0.38f),
            tintBottom = MaterialTheme.colorScheme.background.copy(alpha = 0.50f),
            blurRadius = 12.dp,
            lensHeight = 14.dp,
            lensAmount = 20.dp,
            shadowRadius = 16.dp,
            shadowColor = Color.Black.copy(alpha = 0.32f),
        )
    } else {
        Modifier
            .clip(shape)
            .background(palette.glassTintTop.copy(alpha = 0.55f))
            .border(1.dp, palette.textHigh.copy(alpha = 0.12f), shape)
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(NudgeySpacing.XXLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .then(surface)
                .padding(NudgeySpacing.XXLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(palette.accent.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Schedule,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(42.dp),
            )
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
        Text(
            text = stringResource(Res.string.focus_error_title),
            style = MaterialTheme.typography.headlineSmall,
            color = palette.textHigh,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        Text(
            text = stringResource(state.error?.messageRes() ?: Res.string.focus_error_start),
            style = MaterialTheme.typography.bodyLarge,
            color = palette.textMid,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .fillMaxWidth()
                .height(52.dp)
                .clip(NudgeyRadius.PillShape)
                .background(Brush.horizontalGradient(listOf(palette.accent, palette.accentSecondary)))
                .clickable(onClick = onRetry),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(Res.string.focus_try_again),
                style = MaterialTheme.typography.labelLarge,
                color = palette.onAccent,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        TextButton(onClick = onClose) {
            Text(stringResource(Res.string.focus_close), color = palette.textMid)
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
    destructive: Boolean = false,
) {
    val palette = nudgeyTheme().palette
    val dialogBackdrop = themedBackdrop(
        BackdropSlot.FOCUS,
        painterResource(FocusRes.drawable.focus_forest_bg),
    )
    NudgeyGlassDialog(
        title = title,
        onDismiss = onDismiss,
        closeContentDescription = stringResource(Res.string.focus_close),
        closeIcon = Icons.Outlined.Close,
        backdrop = backdrop,
        texture = (dialogBackdrop as? ThemedBackdrop.Artwork)?.painter,
        tintTop = palette.glassTintTop.copy(alpha = 0.20f),
        tintBottom = palette.glassTintBottom.copy(alpha = 0.28f),
        fallbackTop = palette.glassOverlaySolid,
        fallbackBottom = MaterialTheme.colorScheme.background,
        borderBrush = Brush.verticalGradient(
            listOf(palette.accent.copy(alpha = 0.35f), palette.textHigh.copy(alpha = 0.10f)),
        ),
        titleColor = palette.textHigh,
        closeTint = palette.textMid,
    ) {
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textMid,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("focus_dialog_dismiss")) {
                Text(dismissLabel, color = palette.accentInk)
            }
            Spacer(modifier = Modifier.width(NudgeySpacing.Small))
            TextButton(onClick = onConfirm, modifier = Modifier.testTag("focus_dialog_confirm")) {
                Text(confirmLabel, color = if (destructive) palette.danger else palette.accentInk)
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