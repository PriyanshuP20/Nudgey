package com.littlebridge.nudgey.feature.missions

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kashif_e.backdrop.Backdrop
import com.kashif_e.backdrop.backdrops.layerBackdrop
import com.kashif_e.backdrop.backdrops.rememberLayerBackdrop
import com.littlebridge.nudgey.core.designsystem.NudgeyHaptic
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.nudgeySpring
import com.littlebridge.nudgey.core.designsystem.nudgeyTween
import com.littlebridge.nudgey.core.designsystem.rememberNudgeyHaptics
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.component.LocalNudgeyLowRam
import com.littlebridge.nudgey.core.designsystem.component.NudgeyAmbientField
import com.littlebridge.nudgey.core.designsystem.component.LocalWideContent
import com.littlebridge.nudgey.core.designsystem.component.NudgeyGlassDialog
import com.littlebridge.nudgey.core.designsystem.component.WideContentMaxWidth
import com.littlebridge.nudgey.core.designsystem.component.WideContentMinWidth
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassCircle
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassPill
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassSurface
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.theme.BackdropSlot
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.ThemedBackdrop
import com.littlebridge.nudgey.core.designsystem.theme.WarmAmber
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themeMotif
import com.littlebridge.nudgey.core.designsystem.theme.themePainter
import com.littlebridge.nudgey.core.designsystem.theme.themedBackdrop
import com.littlebridge.nudgey.feature.missions.resources.Res as MissionsRes
import com.littlebridge.nudgey.feature.missions.resources.missions_forest_bg
import com.littlebridge.nudgey.feature.missions.resources.missions_sapling
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import kotlin.math.abs

internal val MissionCardShape = RoundedCornerShape(NudgeyRadius.XLarge)
internal val MissionTileShape = RoundedCornerShape(NudgeyRadius.Medium)

internal val LocalMissionGlassBackdrop = compositionLocalOf<Backdrop?> { null }

@Composable
internal fun MissionsBackdrop(modifier: Modifier = Modifier) {
    val palette = nudgeyTheme().palette
    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        when (
            val backdrop = themedBackdrop(
                BackdropSlot.MISSIONS,
                painterResource(MissionsRes.drawable.missions_forest_bg),
            )
        ) {
            is ThemedBackdrop.Artwork -> {
                Image(
                    painter = backdrop.painter,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    alpha = 0.60f,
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

@Composable
internal fun MissionsPage(
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 0.dp,
    bottomBar: (@Composable BoxScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val glassBackdrop = rememberLayerBackdrop()
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            // The app draws edge-to-edge; without the horizontal safe inset the
            // centred content (and its end padding) lands under the side nav bar
            // in landscape.
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
            ),
    ) {
        val wide = maxWidth >= WideContentMinWidth
        MissionsBackdrop(modifier = Modifier.layerBackdrop(glassBackdrop))
        if (!nudgeyTheme().id.isFire) {
            // EmberlandsScene already owns the volcanic ember field.
            NudgeyAmbientField(modifier = Modifier.matchParentSize())
        }
        CompositionLocalProvider(
            LocalMissionGlassBackdrop provides glassBackdrop,
            LocalWideContent provides wide,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    // widthIn must precede fillMaxWidth: the other order pins
                    // the minimum width first, so the max is ignored and the
                    // content overflows the right edge (losing its end padding).
                    .widthIn(max = if (wide) WideContentMaxWidth else 660.dp)
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 28.dp + bottomContentPadding,
                        ),
                    content = content,
                )
                if (bottomBar != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth(),
                    ) {
                        bottomBar()
                    }
                }
            }
        }
    }
}

@Composable
internal fun MissionsBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val label = stringResource(Res.string.settings_back)
    val backdrop = LocalMissionGlassBackdrop.current
    val surface = if (backdrop != null) {
        Modifier.nudgeyGlassCircle(
            backdrop = backdrop,
            tintTop = palette.glassTintTop.copy(alpha = 0.30f),
            tintBottom = palette.glassTintBottom.copy(alpha = 0.38f),
        )
    } else {
        Modifier
            .clip(CircleShape)
            .background(palette.glassTintTop)
    }
    Box(
        modifier = modifier
            .size(48.dp)
            .testTag("missions_back")
            .then(surface)
            .clip(CircleShape)
            .border(1.dp, palette.glassBorderTop.copy(alpha = 0.12f), CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = null,
            tint = palette.textHigh,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
internal fun MissionsHelpButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val label = stringResource(Res.string.missions_help)
    val backdrop = LocalMissionGlassBackdrop.current
    val surface = if (backdrop != null) {
        Modifier.nudgeyGlassCircle(
            backdrop = backdrop,
            tintTop = palette.glassTintTop.copy(alpha = 0.30f),
            tintBottom = palette.glassTintBottom.copy(alpha = 0.38f),
        )
    } else {
        Modifier
            .clip(CircleShape)
            .background(palette.glassTintTop)
    }
    Box(
        modifier = modifier
            .size(48.dp)
            .then(surface)
            .clip(CircleShape)
            .border(1.dp, palette.glassBorderTop.copy(alpha = 0.12f), CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.HelpOutline,
            contentDescription = null,
            tint = palette.textHigh,
            modifier = Modifier.size(21.dp),
        )
    }
}

@Composable
internal fun MissionGlassSection(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = nudgeyTheme().palette
    val backdrop = LocalMissionGlassBackdrop.current
    val surface = if (backdrop != null) {
        Modifier.nudgeyGlassSurface(
            backdrop = backdrop,
            shape = MissionCardShape,
            tintTop = palette.glassTintTop.copy(alpha = 0.30f),
            tintBottom = palette.glassTintBottom.copy(alpha = 0.38f),
            blurRadius = 12.dp,
            lensHeight = 20.dp,
            lensAmount = 26.dp,
            shadowRadius = 16.dp,
            shadowColor = Color.Black.copy(alpha = 0.32f),
            sheenAlpha = palette.glassSheen.alpha,
            veilAlpha = 0.02f,
        )
    } else {
        Modifier
            .shadow(
                elevation = 16.dp,
                shape = MissionCardShape,
                ambientColor = Color.Black.copy(alpha = 0.30f),
                spotColor = Color.Black.copy(alpha = 0.30f),
            )
            .clip(MissionCardShape)
            .background(
                Brush.verticalGradient(listOf(palette.glassTintTop, palette.glassTintBottom)),
            )
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(surface)
            .clip(MissionCardShape)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(palette.accent.copy(alpha = 0.42f), palette.glassBorderTop.copy(alpha = 0.12f)),
                ),
                shape = MissionCardShape,
            ),
        content = content,
    )
}

@Composable
internal fun MissionDialog(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = nudgeyTheme().palette
    val texture = when (
        val backdrop = themedBackdrop(
            BackdropSlot.MISSIONS,
            painterResource(MissionsRes.drawable.missions_forest_bg),
        )
    ) {
        is ThemedBackdrop.Artwork -> backdrop.painter
        is ThemedBackdrop.Gradient -> null
    }
    NudgeyGlassDialog(
        title = title,
        onDismiss = onDismiss,
        closeContentDescription = stringResource(Res.string.settings_close),
        closeIcon = Icons.Outlined.Close,
        backdrop = LocalMissionGlassBackdrop.current,
        texture = texture,
        tintTop = palette.glassTintTop.copy(alpha = 0.20f),
        tintBottom = palette.glassTintBottom.copy(alpha = 0.28f),
        fallbackTop = palette.glassOverlaySolid,
        fallbackBottom = palette.glassTintBottom,
        borderBrush = Brush.verticalGradient(
            listOf(palette.accent.copy(alpha = 0.45f), palette.glassBorderTop.copy(alpha = 0.12f)),
        ),
        titleColor = palette.textHigh,
        closeTint = palette.textMid,
        content = content,
    )
}

@Composable
internal fun MissionDialogBody(text: String) {
    val palette = nudgeyTheme().palette
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
        color = palette.textMid,
    )
}

@Composable
internal fun MissionDialogButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
) {
    val palette = nudgeyTheme().palette
    val shape = RoundedCornerShape(NudgeyRadius.Medium)
    val backdrop = LocalMissionGlassBackdrop.current
    val surface = if (!primary && backdrop != null) {
        Modifier.nudgeyGlassSurface(
            backdrop = backdrop,
            shape = shape,
            tintTop = palette.glassTintTop.copy(alpha = 0.08f),
            tintBottom = palette.glassTintBottom.copy(alpha = 0.04f),
            blurRadius = 8.dp,
            lensHeight = 10.dp,
            lensAmount = 14.dp,
            shadowRadius = 8.dp,
            shadowColor = Color.Black.copy(alpha = 0.24f),
            highlightAlpha = 0.85f,
        )
    } else {
        Modifier
            .clip(shape)
            .background(
                if (primary) {
                    Brush.horizontalGradient(listOf(palette.accent, palette.accentSecondary))
                } else {
                    Brush.horizontalGradient(
                        listOf(palette.glassTintTop.copy(alpha = 0.06f), palette.glassTintBottom.copy(alpha = 0.03f)),
                    )
                },
            )
    }
    Box(
        modifier = modifier
            .height(48.dp)
            .then(surface)
            .border(1.dp, if (primary) Color.Transparent else palette.glassBorderTop.copy(alpha = 0.12f), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = NudgeySpacing.XLarge),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = if (primary) palette.onAccent else palette.textHigh,
            maxLines = 1,
        )
    }
}

@Composable
internal fun MissionPrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(NudgeyRadius.Large))
            .background(
                if (enabled) {
                    Brush.horizontalGradient(listOf(palette.accent, palette.accentSecondary))
                } else {
                    Brush.horizontalGradient(
                        listOf(palette.glassTintTop.copy(alpha = 0.08f), palette.glassTintBottom.copy(alpha = 0.04f)),
                    )
                },
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = null,
            tint = if (enabled) palette.onAccent else palette.textLow,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(NudgeySpacing.Small))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
            ),
            color = if (enabled) palette.onAccent else palette.textLow,
        )
    }
}

@Composable
internal fun MissionSecondaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val palette = nudgeyTheme().palette
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .nudgeyStaticGlass(
                shape = RoundedCornerShape(NudgeyRadius.Medium),
                tintTop = palette.glassTintTop.copy(alpha = if (enabled) 0.10f else 0.035f),
                tintBottom = palette.glassTintBottom.copy(alpha = if (enabled) 0.045f else 0.02f),
                borderBrush = Brush.verticalGradient(
                    listOf(
                        palette.glassBorderTop.copy(alpha = if (enabled) 0.20f else 0.08f),
                        palette.accent.copy(alpha = if (enabled) 0.35f else 0.12f),
                    ),
                ),
                shadowRadius = if (enabled) 8.dp else 0.dp,
                sheenAlpha = if (enabled) palette.glassSheen.alpha else 0f,
            )
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = if (enabled) palette.accentInk else palette.textLow,
        )
    }
}

@Composable
internal fun MissionIconTile(
    icon: ImageVector,
    tint: Color,
    container: Color,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 42.dp,
    iconSize: androidx.compose.ui.unit.Dp = 21.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(MissionTileShape)
            .background(
                Brush.linearGradient(listOf(container, container.copy(alpha = 0.66f))),
            )
            .border(1.dp, tint.copy(alpha = 0.30f), MissionTileShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
internal fun MissionProgressBar(
    fraction: Float,
    modifier: Modifier = Modifier,
    trackColor: Color = Color.Transparent,
) {
    val palette = nudgeyTheme().palette
    val track = if (trackColor == Color.Transparent) {
        palette.glassBorderTop.copy(alpha = 0.50f)
    } else {
        trackColor
    }
    val reduceMotion = rememberReduceMotion()
    val animatedFraction by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = if (reduceMotion) snap() else nudgeyTween(NudgeyMotion.Standard),
        label = "missionProgressFraction",
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(5.dp)
            .clip(CircleShape)
            .background(track)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(fraction.coerceIn(0f, 1f), 0f..1f)
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedFraction)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(listOf(palette.accent, palette.accentSecondary)),
                ),
        )
    }
}

/**
 * One-shot completion choreography for a mission card leaf. The saved guards keep
 * the pop and haptic from replaying after rotation or unrelated recomposition;
 * the returned pop value is read inside graphicsLayer/draw lambdas so animation
 * ticks do not recompose the card.
 *
 * [active] is true only while the one-shot is actually playing, so identity
 * glows can ride the same animatable without lingering after it settles.
 * Reduced motion snaps instead of animating, so [active] stays false.
 */
private class MissionCompletionCelebration(
    val pop: State<Float>,
    val active: Boolean,
)

@Composable
private fun rememberMissionCompletionCelebration(
    key: Any,
    completed: Boolean,
): MissionCompletionCelebration {
    val reduceMotion = rememberReduceMotion()
    val haptics = rememberNudgeyHaptics()
    var wasCompleted by rememberSaveable(key) { mutableStateOf(completed) }
    var played by rememberSaveable(key) { mutableStateOf(false) }
    // Not saveable: a rotation mid-celebration must not replay the glow.
    var active by remember(key) { mutableStateOf(false) }
    val pop = remember(key) {
        Animatable(if (completed || played) 1f else 0f)
    }
    LaunchedEffect(completed) {
        val crossed = completed && !wasCompleted && !played
        wasCompleted = completed
        if (!crossed) {
            pop.snapTo(1f)
            return@LaunchedEffect
        }
        played = true
        haptics.perform(NudgeyHaptic.MISSION_CLAIM)
        if (reduceMotion) {
            pop.snapTo(1f)
        } else {
            active = true
            try {
                pop.animateTo(
                    targetValue = 1f,
                    animationSpec = keyframes {
                        durationMillis = NudgeyMotion.Emphasized
                        0.55f at 0
                        1.14f at (NudgeyMotion.Emphasized * 0.62f).toInt()
                        1f at NudgeyMotion.Emphasized
                    },
                )
            } finally {
                active = false
            }
        }
    }
    return MissionCompletionCelebration(pop = pop.asState(), active = active)
}

/**
 * Short warm bloom behind Fire's completion content. It rides the existing
 * completion animatable, and the phase is read inside the draw lambda so frames
 * redraw without recomposing the card. Never composed for other identities.
 */
@Composable
private fun MissionFireGlow(
    active: Boolean,
    pop: State<Float>,
    modifier: Modifier = Modifier,
) {
    if (!active || LocalNudgeyLowRam.current) return
    val palette = nudgeyTheme().palette
    Canvas(modifier = modifier.testTag("mission_fire_glow")) {
        // The pop settles at 1f, so its distance from rest is the bloom energy:
        // brightest as the claim fires, gone exactly when the one-shot ends.
        val energy = (abs(pop.value - 1f) * 2.5f).coerceIn(0f, 1f)
        if (energy > 0f) {
            val center = Offset(size.width * 0.72f, size.height * 0.58f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.accentGlow.copy(alpha = 0.34f * energy),
                        palette.accent.copy(alpha = 0.14f * energy),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = size.minDimension * 1.05f,
                ),
                radius = size.minDimension * 1.05f,
                center = center,
            )
        }
    }
}

@Composable
internal fun MissionXpPill(
    xp: Int,
    modifier: Modifier = Modifier,
    completed: Boolean = false,
) {
    if (xp <= 0) return
    val palette = nudgeyTheme().palette
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(NudgeyRadius.Small))
            .background(palette.accent.copy(alpha = if (completed) 0.16f else 0.06f))
            .border(
                1.dp,
                palette.accent.copy(alpha = if (completed) 0.45f else 0.28f),
                RoundedCornerShape(NudgeyRadius.Small),
            )
            .padding(horizontal = 9.dp, vertical = NudgeySpacing.XSmall),
    ) {
        Text(
            text = stringResource(Res.string.missions_reward_xp, xp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = if (completed) palette.accentInk else palette.accentInk.copy(alpha = 0.82f),
            maxLines = 1,
        )
    }
}

@Composable
internal fun MissionSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    resetLabel: String? = null,
    trailingLabel: String? = null,
    onTrailingClick: (() -> Unit)? = null,
) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = palette.textHigh,
        )
        if (resetLabel != null) {
            Icon(
                imageVector = Icons.Outlined.Schedule,
                contentDescription = null,
                tint = palette.textMid,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = resetLabel,
                modifier = Modifier.padding(start = NudgeySpacing.XSmall),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                color = palette.textMid,
            )
        }
        if (trailingLabel != null) {
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(
                        enabled = onTrailingClick != null,
                        role = Role.Button,
                        onClick = { onTrailingClick?.invoke() },
                    )
                    .padding(horizontal = NudgeySpacing.XSmall),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = trailingLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = palette.accentInk,
                )
            }
        }
    }
}

@Composable
internal fun MissionTabRow(
    selected: MissionTab,
    onSelect: (MissionTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val fontScale = LocalDensity.current.fontScale
    val tabHeight = if (fontScale > 1.15f) 56.dp else 42.dp
    val labels = listOf(
        MissionTab.DAILY to stringResource(Res.string.missions_tab_daily),
        MissionTab.WEEKLY to stringResource(Res.string.missions_tab_weekly),
        MissionTab.SPECIAL to stringResource(Res.string.missions_tab_special),
        MissionTab.COMPLETED to stringResource(Res.string.missions_tab_completed),
    )
    val backdrop = LocalMissionGlassBackdrop.current
    val shape = RoundedCornerShape(NudgeyRadius.Large)
    val track = if (backdrop != null) {
        Modifier.nudgeyGlassPill(
            backdrop = backdrop,
            shape = shape,
            tintTop = palette.glassTintTop.copy(alpha = 0.30f),
            tintBottom = palette.glassTintBottom.copy(alpha = 0.38f),
            shadowRadius = 10.dp,
        )
    } else {
        Modifier
            .clip(shape)
            .background(palette.glassTintTop)
    }
    val gap = NudgeySpacing.XSmall
    val layoutDirection = LocalLayoutDirection.current
    // A single spring-driven pill follows the measured slot of the selected tab;
    // RTL reverses the slot order and font scale widens it automatically.
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(tabHeight + gap * 2)
            .then(track)
            .clip(shape)
            .border(1.dp, palette.accent.copy(alpha = 0.25f), shape)
            .padding(gap)
            .selectableGroup(),
    ) {
        if (labels.isEmpty()) return@BoxWithConstraints
        val slotWidth = ((maxWidth - gap * (labels.size - 1)) / labels.size).coerceAtLeast(0.dp)
        val slotHeight = (maxHeight - gap * 2).coerceAtLeast(0.dp)
        val selectedIndex = labels.indexOfFirst { it.first == selected }.coerceAtLeast(0)
        val slotOffset = if (layoutDirection == LayoutDirection.Rtl) {
            (slotWidth + gap) * (labels.size - 1 - selectedIndex)
        } else {
            (slotWidth + gap) * selectedIndex
        }
        // These values are Dp. Animating them as Float pixels and converting
        // px→dp shrank the pill by the display density and misplaced it
        // (a ~85 dp slot rendered as a ~32 dp circle over the first label).
        val spring = nudgeySpring<Dp>()
        val pillX by animateDpAsState(
            targetValue = gap + slotOffset,
            animationSpec = spring,
            label = "missionTabPillX",
        )
        val pillWidth by animateDpAsState(
            targetValue = slotWidth,
            animationSpec = spring,
            label = "missionTabPillWidth",
        )
        Box(
            modifier = Modifier
                .absoluteOffset(x = pillX, y = gap)
                .width(pillWidth)
                .height(slotHeight)
                .clip(RoundedCornerShape(NudgeyRadius.Medium))
                .background(palette.accent),
        )
        Row(modifier = Modifier.matchParentSize()) {
            labels.forEach { (tab, label) ->
                val isSelected = tab == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(tabHeight)
                        .clip(RoundedCornerShape(NudgeyRadius.Medium))
                        .selectable(
                            selected = isSelected,
                            role = Role.Tab,
                            onClick = { onSelect(tab) },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (isSelected) palette.onAccent else palette.textMid,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
internal fun MissionCard(
    title: String,
    description: String,
    progressText: String,
    rewardXp: Int,
    progressFraction: Float,
    icon: ImageVector,
    tint: Color,
    container: Color,
    completed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = nudgeyTheme()
    val palette = theme.palette
    val isFire = theme.id.isFire
    val celebration = rememberMissionCompletionCelebration(key = title, completed = completed)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .nudgeyStaticGlass(
                shape = MissionCardShape,
                tintTop = if (completed) palette.glassTintTop else palette.glassTintTop.copy(alpha = 0.72f),
                tintBottom = palette.glassTintBottom.copy(alpha = 0.68f),
                borderBrush = Brush.verticalGradient(
                    listOf(
                        if (completed) palette.accent.copy(alpha = 0.40f) else palette.accent.copy(alpha = 0.25f),
                        palette.glassBorderTop.copy(alpha = 0.12f),
                    ),
                ),
                shadowRadius = 10.dp,
                sheenAlpha = palette.glassSheen.alpha,
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(NudgeySpacing.Medium),
    ) {
        if (isFire) {
            MissionFireGlow(
                active = celebration.active,
                pop = celebration.pop,
                modifier = Modifier.matchParentSize().clip(MissionCardShape),
            )
        }
        Row(verticalAlignment = Alignment.Top) {
            MissionIconTile(
                icon = icon,
                tint = tint,
                container = container,
                size = 44.dp,
                iconSize = 22.dp,
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = NudgeySpacing.Medium),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 15.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = palette.textHigh,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = progressText,
                        modifier = Modifier.padding(start = 6.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = if (completed) palette.accentInk else palette.textMid,
                    )
                    Icon(
                        imageVector = if (completed) Icons.Filled.Check else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = if (completed) palette.accentInk else palette.textMid.copy(alpha = 0.7f),
                        modifier = Modifier
                            .padding(start = 2.dp)
                            .size(18.dp)
                            .graphicsLayer {
                                val scale = celebration.pop.value
                                scaleX = scale
                                scaleY = scale
                            },
                    )
                }
                Text(
                    text = description,
                    modifier = Modifier.padding(top = 3.dp),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        lineHeight = 16.5.sp,
                    ),
                    color = palette.textMid,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    modifier = Modifier.padding(top = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MissionProgressBar(
                        fraction = progressFraction,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(NudgeySpacing.Small))
                    MissionXpPill(
                        xp = rewardXp,
                        completed = completed,
                        modifier = Modifier.graphicsLayer {
                            val emphasis = 1f + (celebration.pop.value - 1f).coerceAtLeast(0f) * 0.6f
                            scaleX = emphasis
                            scaleY = emphasis
                        },
                    )
                }
            }
        }
    }
}

@Composable
internal fun SpecialMissionCard(
    title: String,
    description: String,
    progressText: String,
    rewardXp: Int,
    progressFraction: Float,
    completed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = nudgeyTheme()
    val palette = theme.palette
    val isFire = theme.id.isFire
    val celebration = rememberMissionCompletionCelebration(key = title, completed = completed)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp)
            .clip(MissionCardShape)
            .background(
                Brush.horizontalGradient(
                    listOf(palette.glassTintTop, palette.glassTintBottom, palette.glassTintTop),
                ),
            )
            .border(1.dp, palette.accent.copy(alpha = 0.38f), MissionCardShape)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        if (isFire) {
            MissionFireGlow(
                active = celebration.active,
                pop = celebration.pop,
                modifier = Modifier.matchParentSize().clip(MissionCardShape),
            )
        }
        Image(
            painter = themePainter(ThemeAssetSlot.MISSIONS_SAPLING, MissionsRes.drawable.missions_sapling),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            alignment = Alignment.BottomEnd,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .width(170.dp)
                .height(150.dp),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to palette.glassOverlaySolid.copy(alpha = 0.94f),
                        0.66f to palette.glassOverlaySolid.copy(alpha = 0.48f),
                        1f to Color.Transparent,
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .nudgeyStaticGlass(
                    shape = MissionCardShape,
                    tintTop = Color.Transparent,
                    tintBottom = Color.Transparent,
                    borderBrush = Brush.verticalGradient(
                        listOf(
                            palette.glassBorderTop.copy(alpha = 0.24f),
                            palette.accent.copy(alpha = 0.38f),
                        ),
                    ),
                    shadowRadius = 0.dp,
                    sheenAlpha = palette.glassSheen.alpha,
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.72f)
                .padding(NudgeySpacing.Large),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MissionIconTile(
                    icon = Icons.Outlined.Star,
                    tint = WarmAmber,
                    container = WarmAmber.copy(alpha = 0.18f),
                    size = 38.dp,
                    iconSize = 19.dp,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = palette.textHigh,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = description,
                modifier = Modifier.padding(top = 5.dp),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 15.5.sp),
                color = palette.textMid,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = progressText,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = palette.textMid,
                )
                Spacer(modifier = Modifier.width(NudgeySpacing.Small))
                MissionXpPill(
                    xp = rewardXp,
                    completed = completed,
                    modifier = Modifier.graphicsLayer {
                        val emphasis = 1f + (celebration.pop.value - 1f).coerceAtLeast(0f) * 0.6f
                        scaleX = emphasis
                        scaleY = emphasis
                    },
                )
            }
            MissionProgressBar(
                fraction = progressFraction,
                modifier = Modifier.padding(top = 7.dp),
            )
        }
    }
}

@Composable
internal fun MissionHistoryCard(
    title: String,
    cycleLabel: String,
    completed: Boolean,
    xp: Int,
    icon: ImageVector,
    tint: Color,
    container: Color,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MissionCardShape)
            .background(palette.glassTintTop.copy(alpha = if (completed) 1f else 0.72f))
            .border(
                1.dp,
                if (completed) palette.accent.copy(alpha = 0.20f) else palette.glassBorderTop.copy(alpha = 0.12f),
                MissionCardShape,
            )
            .padding(NudgeySpacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MissionIconTile(
            icon = icon,
            tint = if (completed) tint else palette.textLow,
            container = if (completed) container else palette.glassTintTop.copy(alpha = 0.035f),
            size = 40.dp,
            iconSize = 20.dp,
        )
        Column(modifier = Modifier.weight(1f).padding(start = NudgeySpacing.Medium)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (completed) palette.textHigh else palette.textMid,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = cycleLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                color = palette.textLow,
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(
                    if (completed) palette.accent.copy(alpha = 0.12f) else palette.glassTintTop.copy(alpha = 0.03f),
                )
                .padding(horizontal = NudgeySpacing.Small, vertical = NudgeySpacing.XSmall),
        ) {
            Text(
                text = if (completed) {
                    stringResource(Res.string.missions_status_completed)
                } else {
                    stringResource(Res.string.missions_status_expired)
                },
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                color = if (completed) palette.accentInk else palette.textLow,
            )
        }
        if (completed) {
            Text(
                text = stringResource(Res.string.missions_reward_xp, xp),
                modifier = Modifier.padding(start = 6.dp),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                color = WarmAmber,
            )
        }
    }
}

@Composable
internal fun MissionPeriodPill(
    label: String,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(NudgeyRadius.Medium))
            .background(palette.accent.copy(alpha = 0.10f))
            .border(1.dp, palette.accent.copy(alpha = 0.38f), RoundedCornerShape(NudgeyRadius.Medium))
            .padding(horizontal = 11.dp, vertical = 5.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = palette.accentInk,
        )
    }
}
