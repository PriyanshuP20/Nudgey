package com.littlebridge.nudgey.feature.appgate

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.NudgeyHaptic
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.component.NudgeyIconButton
import com.littlebridge.nudgey.core.designsystem.component.nudgeyFocusRing
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.nudgeyTween
import com.littlebridge.nudgey.core.designsystem.rememberNudgeyHaptics
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.localization.*
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

enum class AppGateOverlayKind { OPEN_PAUSE, NUDGE, HARD_GATE }

@Composable
fun AppGateOverlayScreen(
    appLabel: String,
    kind: AppGateOverlayKind,
    usageMinutes: Int,
    limitMinutes: Int,
    onStartFocus: () -> Unit,
    onSnooze: () -> Unit,
    onContinue: (() -> Unit)?,
    onDismiss: () -> Unit,
    snoozeAvailable: Boolean = true,
    openPauseSeconds: Int = 5,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val reduceMotion = rememberReduceMotion()
    val haptics = rememberNudgeyHaptics()
    var breathSeconds by remember(openPauseSeconds) {
        mutableIntStateOf(openPauseSeconds.coerceAtLeast(0))
    }
    LaunchedEffect(kind, openPauseSeconds) {
        if (kind == AppGateOverlayKind.OPEN_PAUSE) {
            while (breathSeconds > 0) {
                delay(1_000)
                breathSeconds -= 1
            }
        }
    }
    // Finite scale+fade entrance. nudgeyTween collapses to a snap when the user
    // asked for reduced motion, so there is no motion to perceive in that case.
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val entrance by animateFloatAsState(
        targetValue = if (entered || reduceMotion) 1f else 0.92f,
        animationSpec = nudgeyTween(NudgeyMotion.Fast, easing = NudgeyMotion.EnterEasing),
        label = "appGateEntrance",
    )
    // Reuse the break's halo rhythm instead of a generic pulsing timer. The
    // infinite transition is only registered when motion is allowed.
    val breath = rememberInfiniteTransition(label = "appGateBreath")
    val haloScale = if (!reduceMotion) {
        breath.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.06f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = NudgeyMotion.Ambient.FocusGlow / 2,
                    easing = NudgeyMotion.StandardEasing,
                ),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "appGateBreathScale",
        )
    } else {
        null
    }
    var inhaling by remember { mutableStateOf(true) }
    LaunchedEffect(reduceMotion, haptics) {
        if (reduceMotion) {
            inhaling = true
            return@LaunchedEffect
        }
        // Same paced cue as the focus break: BREATH_CUE on each phase change.
        while (true) {
            delay(NudgeyMotion.Ambient.FocusGlow / 2L)
            inhaling = !inhaling
            haptics.perform(NudgeyHaptic.BREATH_CUE)
        }
    }
    val breathCue = if (reduceMotion) {
        stringResource(Res.string.app_gate_breathe)
    } else {
        stringResource(if (inhaling) Res.string.app_gate_breath_in else Res.string.app_gate_breath_out)
    }
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        palette.screenOverlayTop,
                        palette.screenOverlayMid,
                        palette.screenOverlayBottom,
                    ),
                ),
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("app_gate_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        val verticalInset = NudgeySpacing.XLarge
        val cardMaxHeight = (maxHeight - verticalInset * 2).coerceAtLeast(0.dp)
        val cardShape = RoundedCornerShape(NudgeyRadius.XXLarge)
        Column(
            modifier = Modifier
                .testTag("app_gate_card")
                .padding(horizontal = NudgeySpacing.XLarge, vertical = verticalInset)
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .heightIn(max = cardMaxHeight)
                .graphicsLayer {
                    scaleX = entrance
                    scaleY = entrance
                    alpha = entrance
                }
                .nudgeyStaticGlass(
                    shape = cardShape,
                    tintTop = palette.glassTintTop.copy(alpha = 0.86f),
                    tintBottom = palette.glassTintBottom.copy(alpha = 0.92f),
                    borderBrush = Brush.verticalGradient(
                        listOf(palette.glassBorderTop, palette.glassBorderBottom),
                    ),
                    shadowRadius = 24.dp,
                    sheenAlpha = palette.glassSheen.alpha,
                )
                .verticalScroll(rememberScrollState())
                .padding(NudgeySpacing.XXLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .graphicsLayer {
                        val scale = haloScale?.value ?: 1f
                        scaleX = scale
                        scaleY = scale
                    }
                    .background(
                        Brush.radialGradient(
                            listOf(
                                palette.accent.copy(alpha = 0.22f),
                                palette.accent.copy(alpha = 0.07f),
                                Color.Transparent,
                            ),
                        ),
                        CircleShape,
                    )
                    .border(1.dp, palette.accent.copy(alpha = 0.26f), CircleShape)
                    .testTag("app_gate_breath_halo"),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(palette.accent.copy(alpha = 0.16f)),
                )
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            Text(
                text = breathCue,
                modifier = Modifier
                    .testTag("app_gate_breath_cue")
                    .semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = palette.accentInk,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
            Text(
                text = stringResource(Res.string.app_gate_pause_title, appLabel),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.textHigh,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            Text(
                text = stringResource(Res.string.app_gate_pause_body),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMid,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
            Text(
                text = stringResource(Res.string.app_gate_pause_choice),
                style = MaterialTheme.typography.labelMedium,
                color = palette.accentInk,
                textAlign = TextAlign.Center,
            )
            if (kind != AppGateOverlayKind.OPEN_PAUSE) {
                Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                Row(
                    modifier = Modifier
                        .clip(NudgeyRadius.PillShape)
                        .background(palette.accent.copy(alpha = 0.10f))
                        .padding(horizontal = NudgeySpacing.Large, vertical = NudgeySpacing.Small),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.app_gate_usage_heading),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textMid,
                    )
                    Spacer(modifier = Modifier.widthIn(min = NudgeySpacing.Small))
                    Text(
                        text = "$usageMinutes / $limitMinutes min",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (usageMinutes >= limitMinutes) palette.danger else palette.accentInk,
                    )
                }
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
            val waitingOnBreath = kind == AppGateOverlayKind.OPEN_PAUSE && breathSeconds > 0
            OverlayPrimaryAction(
                label = when {
                    waitingOnBreath -> stringResource(Res.string.app_gate_breathe_seconds, breathSeconds)
                    kind == AppGateOverlayKind.OPEN_PAUSE -> stringResource(Res.string.app_gate_pause_ready)
                    else -> stringResource(Res.string.app_gate_start_focus)
                },
                onClick = if (kind == AppGateOverlayKind.OPEN_PAUSE) {
                    onContinue ?: onDismiss
                } else {
                    onStartFocus
                },
                testTag = "app_gate_primary",
                enabled = !waitingOnBreath,
            )
            if (kind != AppGateOverlayKind.OPEN_PAUSE) {
                Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                if (snoozeAvailable) {
                    OverlaySecondaryAction(
                        label = stringResource(Res.string.app_gate_snooze),
                        onClick = onSnooze,
                        testTag = "app_gate_snooze",
                    )
                } else {
                    Text(
                        text = stringResource(Res.string.app_gate_no_snoozes),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = NudgeySpacing.Small)
                            .testTag("app_gate_no_snoozes"),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textMid,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            if (kind == AppGateOverlayKind.NUDGE && onContinue != null) {
                TextButton(
                    onClick = onContinue,
                    modifier = Modifier.testTag("app_gate_continue"),
                ) {
                    Text(
                        text = stringResource(Res.string.app_gate_continue),
                        color = palette.textMid,
                    )
                }
            }
            if (kind == AppGateOverlayKind.OPEN_PAUSE) {
                TextButton(onClick = onDismiss, modifier = Modifier.testTag("app_gate_skip")) {
                    Text(
                        text = stringResource(Res.string.app_gate_pause_skip),
                        color = palette.textMid,
                    )
                }
            }
        }
        if (kind != AppGateOverlayKind.HARD_GATE) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(NudgeySpacing.XLarge),
            ) {
                NudgeyIconButton(
                    icon = Icons.Outlined.Close,
                    contentDescription = stringResource(Res.string.app_gate_dismiss),
                    onClick = onDismiss,
                    tint = palette.textMid,
                )
            }
        }
    }
}

@Composable
private fun OverlayPrimaryAction(
    label: String,
    onClick: () -> Unit,
    testTag: String,
    enabled: Boolean = true,
) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .alpha(if (enabled) 1f else 0.6f)
            .clip(NudgeyRadius.PillShape)
            .background(Brush.horizontalGradient(listOf(palette.accent, palette.accentSecondary)))
            .nudgeyFocusRing(NudgeyRadius.PillShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .testTag(testTag),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = palette.onAccent,
        )
    }
}

@Composable
private fun OverlaySecondaryAction(label: String, onClick: () -> Unit, testTag: String) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(NudgeyRadius.PillShape)
            .border(1.dp, palette.glassBorderTop, NudgeyRadius.PillShape)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag(testTag),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = palette.textHigh,
        )
    }
}
