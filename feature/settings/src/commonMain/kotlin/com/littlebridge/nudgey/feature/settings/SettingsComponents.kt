package com.littlebridge.nudgey.feature.settings

import com.littlebridge.nudgey.core.designsystem.component.NudgeyTooltip
import com.littlebridge.nudgey.core.designsystem.component.nudgeyFocusRing
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.hoverable
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.kashif_e.backdrop.Backdrop
import com.kashif_e.backdrop.backdrops.layerBackdrop
import com.kashif_e.backdrop.backdrops.rememberLayerBackdrop
import com.littlebridge.nudgey.core.designsystem.NudgeyGlassLevel
import com.littlebridge.nudgey.core.designsystem.nudgeyTween
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.component.LocalWideContent
import com.littlebridge.nudgey.core.designsystem.component.WideContentMaxWidth
import com.littlebridge.nudgey.core.designsystem.component.WideContentMinWidth
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassSurface
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.BackdropSlot
import com.littlebridge.nudgey.core.designsystem.theme.ThemedBackdrop
import com.littlebridge.nudgey.core.designsystem.theme.ThemeId
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themedBackdrop
import com.littlebridge.nudgey.feature.settings.resources.Res as SettingsRes
import com.littlebridge.nudgey.feature.settings.resources.profile_avatar
import com.littlebridge.nudgey.feature.settings.resources.settings_forest_bg
import com.littlebridge.nudgey.localization.*
import kotlin.math.cos
import kotlin.math.sin
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

internal object SettingsColors {
    val Background: Color
        @Composable get() = nudgeyTheme().material.background
    val BackgroundDeep: Color
        @Composable get() = nudgeyTheme().palette.backdropGradient.last()
    val GlassTop: Color
        @Composable get() = nudgeyTheme().palette.glassTintTop
    val GlassBottom: Color
        @Composable get() = nudgeyTheme().palette.glassTintBottom
    val GlassSoft: Color
        @Composable get() = nudgeyTheme().palette.glassTintTop.copy(alpha = 0.80f)
    val Border: Color
        @Composable get() = nudgeyTheme().palette.glassBorderTop
    val BorderSoft: Color
        @Composable get() = nudgeyTheme().palette.glassBorderBottom
    val Lime: Color
        @Composable get() = nudgeyTheme().palette.accent
    /** Success hue: aqua in Ocean identities, brand green elsewhere. */
    val Green: Color
        @Composable get() {
            val theme = nudgeyTheme()
            return when {
                theme.id.isOcean || theme.id.isNeutral -> theme.palette.accent
                else -> Color(0xFF22C55E) // theme-allow: Forest semantic hue
            }
        }
    val Text: Color
        @Composable get() = nudgeyTheme().palette.textHigh
    val TextMuted: Color
        @Composable get() = nudgeyTheme().palette.textMid
    val TextFaint: Color
        @Composable get() = nudgeyTheme().palette.textLow
    /** Secondary accent: aqua in Ocean identities, mint elsewhere. */
    val Teal: Color
        @Composable get() {
            val theme = nudgeyTheme()
            return when {
                theme.id.isOcean || theme.id.isNeutral -> theme.palette.accent
                else -> Color(0xFF34D399) // theme-allow: Forest semantic hue
            }
        }
    /** Warm highlight: sand in Ocean Light, aqua in Ocean, gold in Forest. */
    val Gold: Color
        @Composable get() {
            val theme = nudgeyTheme()
            return when {
                theme.id.isNeutral -> theme.palette.accentTertiary
                !theme.id.isOcean -> ForestGold
                theme.isDark -> theme.palette.accentSecondary
                else -> theme.palette.accentTertiary
            }
        }
    /** Violet highlight for Forest; Ocean identities use their aqua token. */
    val Purple: Color
        @Composable get() {
            val theme = nudgeyTheme()
            return when {
                theme.id.isNeutral -> theme.palette.accentSecondary
                theme.id.isOcean -> theme.palette.accent
                else -> ForestPurple
            }
        }
    private val ForestGold = Color(0xFFFFD34D) // theme-allow: Forest semantic hue
    private val ForestPurple = Color(0xFFC7A2FF) // theme-allow: Forest semantic hue
    /** Cool highlight: ocean blue in Ocean identities, sky blue elsewhere. */
    val Blue: Color
        @Composable get() {
            val theme = nudgeyTheme()
            return when {
                theme.id.isOcean || theme.id.isNeutral -> theme.palette.accentSecondary
                else -> Color(0xFF8FC7FF) // theme-allow: Forest semantic hue
            }
        }
    val Coral: Color
        @Composable get() = nudgeyTheme().palette.danger
}

@Composable
internal fun ProfileAvatarImage(
    localPath: String?,
    photoUrl: String?,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    val fallback = painterResource(SettingsRes.drawable.profile_avatar)
    val model = localPath?.takeIf { it.isNotBlank() }?.let { "file://$it" }
        ?: photoUrl?.takeIf { it.isNotBlank() }
    if (model == null) {
        Image(
            painter = fallback,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
    } else {
        AsyncImage(
            model = model,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier,
            placeholder = fallback,
            error = fallback,
            fallback = fallback,
        )
    }
}

internal val SettingsCardShape = RoundedCornerShape(NudgeyRadius.XLarge)
internal val SettingsTileShape = RoundedCornerShape(NudgeyRadius.Medium)
internal val SettingsPillShape = RoundedCornerShape(NudgeyRadius.Medium)

internal val LocalSettingsGlassBackdrop = compositionLocalOf<Backdrop?> { null }

/** One shared rotation clock for every Ocean settings whirlpool. */
internal val LocalSettingsWhirlpoolPhase = compositionLocalOf<State<Float>> {
    mutableStateOf(0f)
}

@Composable
internal fun Modifier.settingsGlassSurface(
    backdrop: Backdrop,
    shape: Shape,
    tintTop: Color,
    tintBottom: Color,
    level: NudgeyGlassLevel = NudgeyGlassLevel.Card,
    blurRadius: Dp = level.blurRadius,
    lensHeight: Dp = level.lensHeight,
    lensAmount: Dp = level.lensAmount,
    shadowRadius: Dp = level.shadowRadius,
    shadowColor: Color = Color.Black.copy(alpha = 0.30f),
    highlightAlpha: Float = level.highlightAlpha,
): Modifier = nudgeyGlassSurface(
    backdrop = backdrop,
    shape = shape,
    tintTop = tintTop,
    tintBottom = tintBottom,
    level = level,
    blurRadius = blurRadius,
    lensHeight = lensHeight,
    lensAmount = lensAmount,
    shadowRadius = shadowRadius,
    shadowColor = shadowColor,
    highlightAlpha = highlightAlpha,
    sheenAlpha = nudgeyTheme().palette.glassSheen.alpha,
    veilAlpha = 0.02f,
)

@Composable
internal fun Modifier.settingsGlassCircle(
    backdrop: Backdrop,
    tintTop: Color = SettingsColors.GlassSoft.copy(alpha = 0.30f),
    tintBottom: Color = SettingsColors.Background.copy(alpha = 0.38f),
): Modifier = settingsGlassSurface(
    backdrop = backdrop,
    shape = CircleShape,
    tintTop = tintTop,
    tintBottom = tintBottom,
    level = NudgeyGlassLevel.Control,
    shadowColor = Color.Black.copy(alpha = 0.30f),
)

@Composable
internal fun Modifier.settingsGlassPill(
    backdrop: Backdrop,
    tintTop: Color,
    tintBottom: Color,
    selected: Boolean,
): Modifier = settingsGlassSurface(
    backdrop = backdrop,
    shape = SettingsPillShape,
    tintTop = tintTop,
    tintBottom = tintBottom,
    level = NudgeyGlassLevel.Pill,
    shadowRadius = if (selected) 12.dp else 8.dp,
    shadowColor = if (selected) {
        SettingsColors.Lime.copy(alpha = 0.34f)
    } else {
        Color.Black.copy(alpha = 0.24f)
    },
    highlightAlpha = if (selected) 1f else 0.85f,
)

@Composable
internal fun SettingsBackdrop(modifier: Modifier = Modifier) {
    val palette = nudgeyTheme().palette
    Box(modifier = modifier.fillMaxSize().background(SettingsColors.Background)) {
        when (
            val backdrop = themedBackdrop(
                BackdropSlot.SETTINGS,
                painterResource(SettingsRes.drawable.settings_forest_bg),
            )
        ) {
            is ThemedBackdrop.Artwork -> {
                Image(
                    painter = backdrop.painter,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    alpha = 0.58f,
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to palette.screenOverlayTop,
                                0.28f to palette.screenOverlayMid,
                                0.72f to palette.screenOverlayBottom,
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
internal fun SettingsPage(
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 0.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val glassBackdrop = rememberLayerBackdrop()
    val reduceMotion = rememberReduceMotion()
    val whirlpool = rememberInfiniteTransition(label = "settingsWhirlpool")
    val whirlpoolPhaseRaw = whirlpool.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = NudgeyMotion.Ambient.ShortLoop,
                easing = NudgeyMotion.Linear,
            ),
            repeatMode = RepeatMode.Restart,
        ),
        label = "settingsWhirlpoolRotation",
    )
    val whirlpoolPhase = remember(reduceMotion, whirlpoolPhaseRaw) {
        derivedStateOf { if (reduceMotion) 0f else whirlpoolPhaseRaw.value }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val wide = maxWidth >= WideContentMinWidth
        SettingsBackdrop(modifier = Modifier.layerBackdrop(glassBackdrop))
        CompositionLocalProvider(
            LocalSettingsGlassBackdrop provides glassBackdrop,
            LocalSettingsWhirlpoolPhase provides whirlpoolPhase,
            LocalWideContent provides wide,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth()
                    .widthIn(max = if (wide) WideContentMaxWidth else 660.dp)
                    .align(Alignment.TopCenter),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 32.dp + bottomContentPadding,
                        ),
                    content = content,
                )
            }
        }
    }
}

@Composable
internal fun SettingsHeroBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backLabel = stringResource(Res.string.settings_back)
    val backdrop = LocalSettingsGlassBackdrop.current
    val surfaceModifier = if (backdrop != null) {
        Modifier.settingsGlassCircle(backdrop)
    } else {
        Modifier
            .clip(CircleShape)
            .background(SettingsColors.GlassSoft)
    }
    NudgeyTooltip(text = backLabel) {
    Box(
        modifier = modifier
            .size(48.dp)
            .testTag("settings_back")
            .then(surfaceModifier)
            .clip(CircleShape)
            .border(1.dp, SettingsColors.BorderSoft, CircleShape)
            .nudgeyFocusRing(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = backLabel },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = null,
            tint = SettingsColors.Text,
            modifier = Modifier.size(22.dp),
        )
    }
    }
}

@Composable
internal fun SettingsSectionLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 26.sp,
        ),
        color = SettingsColors.Text,
    )
}

@Composable
internal fun GlassSection(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val backdrop = LocalSettingsGlassBackdrop.current
    val theme = nudgeyTheme()
    val isOcean = theme.id.isOcean
    val palette = theme.palette
    val surfaceModifier = if (backdrop != null) {
        Modifier.settingsGlassSurface(
            backdrop = backdrop,
            shape = SettingsCardShape,
            tintTop = if (isOcean) {
                palette.accent.copy(alpha = 0.18f)
            } else {
                SettingsColors.GlassTop.copy(alpha = 0.30f)
            },
            tintBottom = if (isOcean) {
                palette.glassTintBottom.copy(alpha = 0.90f)
            } else {
                SettingsColors.GlassBottom.copy(alpha = 0.38f)
            },
            blurRadius = 12.dp,
            lensHeight = 20.dp,
            lensAmount = 26.dp,
            shadowRadius = 16.dp,
            shadowColor = Color.Black.copy(alpha = 0.32f),
        )
    } else {
        Modifier
            .shadow(
                elevation = 18.dp,
                shape = SettingsCardShape,
                ambientColor = Color.Black.copy(alpha = 0.32f),
                spotColor = Color.Black.copy(alpha = 0.32f),
            )
            .clip(SettingsCardShape)
            .background(
                Brush.verticalGradient(
                    if (isOcean) {
                        listOf(
                            palette.glassTintTop.copy(alpha = 0.74f),
                            palette.glassTintBottom.copy(alpha = 0.88f),
                        )
                    } else {
                        listOf(SettingsColors.GlassTop, SettingsColors.GlassBottom)
                    },
                ),
            )
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(surfaceModifier)
            .clip(SettingsCardShape)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    if (isOcean) {
                        listOf(
                            palette.accent.copy(alpha = 0.44f),
                            palette.accent.copy(alpha = 0.16f),
                        )
                    } else {
                        listOf(
                            SettingsColors.Border,
                            SettingsColors.BorderSoft,
                        )
                    },
                ),
                shape = SettingsCardShape,
            ),
        content = content,
    )
}

@Composable
internal fun SettingsDivider(startPadding: Dp = 74.dp) {
    val palette = nudgeyTheme().palette
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = startPadding)
            .height(1.dp)
            .background(palette.glassBorderBottom),
    )
}

@Composable
internal fun SettingsIconTile(
    icon: ImageVector,
    tint: Color,
    container: Color,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp,
) {
    SettingsIconTileContainer(tint = tint, container = container, modifier = modifier, size = size) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
internal fun SettingsIconTileContainer(
    tint: Color,
    container: Color,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    content: @Composable () -> Unit,
) {
    val backdrop = LocalSettingsGlassBackdrop.current
    val surfaceModifier = if (backdrop != null) {
        Modifier.settingsGlassSurface(
            backdrop = backdrop,
            shape = SettingsTileShape,
            tintTop = container.copy(alpha = 0.32f),
            tintBottom = container.copy(alpha = 0.20f),
            blurRadius = 6.dp,
            lensHeight = 8.dp,
            lensAmount = 10.dp,
            shadowRadius = 6.dp,
            shadowColor = Color.Black.copy(alpha = 0.20f),
            highlightAlpha = 0.80f,
        )
    } else {
        Modifier
            .clip(SettingsTileShape)
            .background(
                Brush.linearGradient(
                    listOf(
                        container,
                        container.copy(alpha = 0.66f),
                    ),
                ),
            )
    }
    Box(
        modifier = modifier
            .size(size)
            .then(surfaceModifier)
            .clip(SettingsTileShape)
            .border(1.dp, tint.copy(alpha = 0.30f), SettingsTileShape),
        contentAlignment = Alignment.Center,
    ) {
        if (nudgeyTheme().id.isOcean) {
            SettingsWhirlpool(
                tint = tint,
                modifier = Modifier.matchParentSize(),
            )
        }
        content()
    }
}

/**
 * A small rotating vortex behind a Settings icon: one shared clock drives the
 * sweep and spiral arcs for every tile on the page. The icon itself stays
 * upright, so labels and symbols remain readable. Ocean only.
 */
@Composable
private fun SettingsWhirlpool(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    val phase = LocalSettingsWhirlpoolPhase.current
    val reduceMotion = rememberReduceMotion()
    Canvas(modifier = modifier) {
        val angle = if (reduceMotion) 24f else phase.value * 360f
        val radius = size.minDimension
        drawCircle(
            brush = Brush.sweepGradient(
                0f to Color.Transparent,
                0.22f to tint.copy(alpha = 0.16f),
                0.50f to Color.Transparent,
                0.76f to tint.copy(alpha = 0.12f),
                1f to Color.Transparent,
            ),
            radius = radius * 0.46f,
        )
        withTransform({ rotate(angle, pivot = center) }) {
            repeat(2) { index ->
                val ringRadius = radius * (0.24f + index * 0.14f)
                val startAngle = -28f + index * 150f
                val sweepAngle = 205f
                drawArc(
                    color = tint.copy(alpha = 0.45f - index * 0.12f),
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = Offset(center.x - ringRadius, center.y - ringRadius),
                    size = Size(ringRadius * 2f, ringRadius * 2f),
                    style = Stroke(
                        width = 1.3.dp.toPx(),
                        cap = StrokeCap.Round,
                    ),
                )
                // A glint at the leading edge makes the rotation unmistakable.
                val tip = Math.toRadians((startAngle + sweepAngle).toDouble())
                drawCircle(
                    color = tint.copy(alpha = 0.62f - index * 0.14f),
                    radius = (1.6f - index * 0.25f).dp.toPx(),
                    center = Offset(
                        x = center.x + cos(tip).toFloat() * ringRadius,
                        y = center.y + sin(tip).toFloat() * ringRadius,
                    ),
                )
            }
            val core = radius * 0.17f
            drawArc(
                color = tint.copy(alpha = 0.30f),
                startAngle = 95f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(center.x - core, center.y - core),
                size = Size(core * 2f, core * 2f),
                style = Stroke(
                    width = 1.1.dp.toPx(),
                    cap = StrokeCap.Round,
                ),
            )
        }
    }
}

@Composable
internal fun SettingsChevron(
    modifier: Modifier = Modifier,
    tint: Color = SettingsColors.TextMuted.copy(alpha = 0.72f),
) {
    Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = tint,
        modifier = modifier.size(21.dp),
    )
}

@Composable
internal fun SettingsRow(
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    leading: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    trailing: @Composable RowScope.() -> Unit = { SettingsChevron() },
) {
    val largeText = LocalDensity.current.fontScale > 1.15f
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val hoverBackground by animateColorAsState(
        targetValue = if (hovered) SettingsColors.GlassSoft.copy(alpha = 0.30f) else Color.Transparent,
        animationSpec = tween(120),
        label = "settingsRowHover",
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .background(hoverBackground)
            .nudgeyFocusRing(RoundedCornerShape(NudgeyRadius.Medium))
            .hoverable(interactionSource)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = NudgeySpacing.Large, vertical = NudgeySpacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading()
        Spacer(modifier = Modifier.width(NudgeySpacing.Large))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 15.5.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = SettingsColors.Text,
                maxLines = if (largeText) 3 else 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    modifier = Modifier.padding(top = 2.dp),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp,
                    ),
                    color = SettingsColors.TextMuted,
                    maxLines = if (largeText) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Row(
            modifier = Modifier.padding(start = NudgeySpacing.Small),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.XSmall),
            content = trailing,
        )
    }
}

@Composable
internal fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    leading: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val largeText = LocalDensity.current.fontScale > 1.15f
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val hoverBackground by animateColorAsState(
        targetValue = if (hovered) SettingsColors.GlassSoft.copy(alpha = 0.30f) else Color.Transparent,
        animationSpec = tween(120),
        label = "settingsToggleHover",
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .background(hoverBackground)
            .nudgeyFocusRing(RoundedCornerShape(NudgeyRadius.Medium))
            .hoverable(interactionSource)
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .padding(horizontal = NudgeySpacing.Large, vertical = NudgeySpacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading()
        Spacer(modifier = Modifier.width(NudgeySpacing.Large))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 15.5.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = SettingsColors.Text,
                maxLines = if (largeText) 3 else 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                modifier = Modifier.padding(top = 2.dp, end = 10.dp),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.5.sp,
                    lineHeight = 17.sp,
                ),
                color = SettingsColors.TextMuted,
                maxLines = if (largeText) Int.MAX_VALUE else 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
        SettingsSwitchIndicator(checked = checked)
    }
}

@Composable
internal fun SettingsSwitchIndicator(
    checked: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val track by animateColorAsState(
        targetValue = if (checked) palette.accent else palette.glassTintBottom,
        animationSpec = nudgeyTween(NudgeyMotion.Standard),
        label = "settingsSwitchTrack",
    )
    val border by animateColorAsState(
        targetValue = if (checked) palette.accent.copy(alpha = 0.75f) else palette.glassBorderTop,
        animationSpec = nudgeyTween(NudgeyMotion.Standard),
        label = "settingsSwitchBorder",
    )
    val offset by animateDpAsState(
        targetValue = if (checked) 24.dp else 3.dp,
        animationSpec = nudgeyTween(NudgeyMotion.Standard),
        label = "settingsSwitchThumb",
    )
    Box(
        modifier = modifier
            .width(52.dp)
            .height(30.dp)
            .clip(CircleShape)
            .background(track)
            .border(1.dp, border, CircleShape),
    ) {
        Box(
            modifier = Modifier
                .offset(x = offset, y = 3.dp)
                .size(24.dp)
                .shadow(
                    elevation = if (checked) 6.dp else 2.dp,
                    shape = CircleShape,
                    ambientColor = SettingsColors.Lime.copy(alpha = 0.35f),
                    spotColor = SettingsColors.Lime.copy(alpha = 0.35f),
                )
                .clip(CircleShape)
                .background(palette.textHigh),
        )
    }
}

@Composable
internal fun SelectionPill(
    value: String,
    unit: String?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = SettingsPillShape
    val palette = nudgeyTheme().palette
    val backdrop = LocalSettingsGlassBackdrop.current
    val background by animateColorAsState(
        targetValue = if (selected) {
            palette.accent.copy(alpha = 0.10f)
        } else {
            palette.glassBorderTop.copy(alpha = 0.035f)
        },
        animationSpec = nudgeyTween(NudgeyMotion.Fast),
        label = "pillBackground",
    )
    val glassTop by animateColorAsState(
        targetValue = if (selected) {
            palette.accent.copy(alpha = 0.18f)
        } else {
            palette.glassBorderTop.copy(alpha = 0.05f)
        },
        animationSpec = nudgeyTween(NudgeyMotion.Fast),
        label = "pillGlassTop",
    )
    val glassBottom by animateColorAsState(
        targetValue = if (selected) {
            palette.accent.copy(alpha = 0.10f)
        } else {
            palette.glassBorderBottom.copy(alpha = 0.025f)
        },
        animationSpec = nudgeyTween(NudgeyMotion.Fast),
        label = "pillGlassBottom",
    )
    val border by animateColorAsState(
        targetValue = if (selected) palette.accent.copy(alpha = 0.92f) else palette.glassBorderTop.copy(alpha = 0.24f),
        animationSpec = nudgeyTween(NudgeyMotion.Fast),
        label = "pillBorder",
    )
    val surfaceModifier = if (backdrop != null) {
        Modifier.settingsGlassPill(
            backdrop = backdrop,
            tintTop = glassTop,
            tintBottom = glassBottom,
            selected = selected,
        )
    } else {
        Modifier
            .then(
                if (selected) {
                    Modifier.shadow(
                        elevation = 12.dp,
                        shape = shape,
                        ambientColor = SettingsColors.Lime.copy(alpha = 0.42f),
                        spotColor = SettingsColors.Lime.copy(alpha = 0.25f),
                    )
                } else {
                    Modifier
                },
            )
            .clip(shape)
            .background(background)
    }
    Box(
        modifier = modifier
            .then(surfaceModifier)
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .heightIn(min = 56.dp)
            .widthIn(min = 52.dp)
            .clip(shape)
            .border(if (selected) 1.5.dp else 1.dp, border, shape)
            .padding(horizontal = NudgeySpacing.Small, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 16.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = if (selected) SettingsColors.Text else SettingsColors.TextMuted,
                maxLines = 1,
            )
            if (unit != null) {
                Text(
                    text = unit,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 12.sp),
                    color = if (selected) SettingsColors.Lime else SettingsColors.TextFaint,
                    maxLines = 1,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SelectionPillRow(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.FlowRowScope.() -> Unit,
) {
    androidx.compose.foundation.layout.FlowRow(
        modifier = modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
        content = content,
    )
}

@Composable
internal fun NudgeySettingsDialog(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val closeLabel = stringResource(Res.string.settings_close)
    val palette = nudgeyTheme().palette
    val backdrop = LocalSettingsGlassBackdrop.current
    val shape = RoundedCornerShape(NudgeyRadius.XXLarge)
    val surfaceModifier = if (backdrop != null) {
        Modifier.settingsGlassSurface(
            backdrop = backdrop,
            shape = shape,
            tintTop = palette.glassTintTop.copy(alpha = 0.20f),
            tintBottom = palette.glassTintBottom.copy(alpha = 0.28f),
            level = NudgeyGlassLevel.Page,
            shadowColor = Color.Black.copy(alpha = 0.45f),
        )
    } else {
        Modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(palette.glassOverlaySolid, palette.glassTintBottom),
                ),
            )
    }
    val closeSurfaceModifier = if (backdrop != null) {
        Modifier.settingsGlassCircle(
            backdrop = backdrop,
            tintTop = palette.textHigh.copy(alpha = 0.10f),
            tintBottom = palette.textHigh.copy(alpha = 0.04f),
        )
    } else {
        Modifier
            .clip(CircleShape)
            .background(palette.glassBorderTop.copy(alpha = 0.06f))
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth(0.9f)
                .widthIn(max = 420.dp)
                .then(surfaceModifier)
                .clip(shape)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(palette.glassBorderTop, palette.glassBorderBottom),
                    ),
                    shape = shape,
                ),
        ) {
            when (
                val art = themedBackdrop(
                    BackdropSlot.SETTINGS,
                    painterResource(SettingsRes.drawable.settings_forest_bg),
                )
            ) {
                is ThemedBackdrop.Artwork -> {
                    Image(
                        painter = art.painter,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alpha = 0.46f,
                        modifier = Modifier
                            .matchParentSize()
                            .blur(radius = 18.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded),
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        palette.glassTintTop.copy(alpha = 0.40f),
                                        palette.glassTintBottom.copy(alpha = 0.50f),
                                    ),
                                ),
                            ),
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        palette.glassSheen,
                                        Color.Transparent,
                                    ),
                                    center = Offset.Zero,
                                    radius = 500f,
                                ),
                            ),
                    )
                }
                is ThemedBackdrop.Gradient -> Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(palette.glassOverlaySolid),
                )
            }
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(NudgeySpacing.XXLarge),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = title,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp,
                        ),
                        color = SettingsColors.Text,
                    )
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("dialog_close")
                            .clickable(role = Role.Button, onClick = onDismiss)
                            .semantics { contentDescription = closeLabel },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .then(closeSurfaceModifier)
                                .clip(CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = null,
                                tint = SettingsColors.TextMuted,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                content()
            }
        }
    }
}

@Composable
internal fun SettingsDialogBody(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
        color = SettingsColors.TextMuted,
    )
}

@Composable
internal fun SettingsDialogAction(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
    enabled: Boolean = true,
    destructive: Boolean = false,
) {
    val shape = RoundedCornerShape(NudgeyRadius.Medium)
    val palette = nudgeyTheme().palette
    val backdrop = LocalSettingsGlassBackdrop.current
    val surfaceModifier = if (!primary && backdrop != null) {
        Modifier.settingsGlassSurface(
            backdrop = backdrop,
            shape = shape,
            tintTop = palette.glassBorderTop.copy(alpha = 0.08f),
            tintBottom = palette.glassBorderBottom.copy(alpha = 0.04f),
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
                if (primary && destructive) {
                    Brush.horizontalGradient(listOf(palette.danger, palette.danger))
                } else if (primary) {
                    Brush.horizontalGradient(listOf(palette.accent, palette.accent))
                } else {
                    Brush.horizontalGradient(
                        listOf(
                            palette.glassBorderTop.copy(alpha = 0.06f),
                            palette.glassBorderBottom.copy(alpha = 0.03f),
                        ),
                    )
                },
            )
    }
    Box(
        modifier = modifier
            .height(48.dp)
            .then(surfaceModifier)
            .border(
                1.dp,
                if (primary) Color.Transparent else palette.glassBorderBottom,
                shape,
            )
            .nudgeyFocusRing(shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .alpha(if (enabled) 1f else 0.45f)
            .padding(horizontal = NudgeySpacing.XLarge),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = when {
                primary && destructive -> palette.onDanger
                primary -> palette.onAccent
                destructive -> palette.danger
                else -> palette.textHigh
            },
            maxLines = 1,
        )
    }
}

@Composable
internal fun SettingsChoiceRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    leading: (@Composable () -> Unit)? = null,
) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (selected) {
                    Modifier.nudgeyStaticGlass(
                        shape = RoundedCornerShape(NudgeyRadius.Medium),
                        tintTop = palette.accent.copy(alpha = 0.10f),
                        tintBottom = palette.accent.copy(alpha = 0.05f),
                        borderBrush = Brush.verticalGradient(
                            listOf(
                                palette.accent.copy(alpha = 0.32f),
                                palette.glassBorderBottom,
                            ),
                        ),
                        shadowRadius = 6.dp,
                        sheenAlpha = palette.glassSheen.alpha,
                    )
                } else {
                    Modifier
                },
            )
            .clip(RoundedCornerShape(NudgeyRadius.Medium))
            .nudgeyFocusRing(RoundedCornerShape(NudgeyRadius.Medium))
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(horizontal = NudgeySpacing.Medium, vertical = NudgeySpacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading?.invoke()
        if (leading != null) Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = if (selected) SettingsColors.Text else SettingsColors.TextMuted,
            )
            if (supportingText != null) {
                Text(
                    text = supportingText,
                    style = MaterialTheme.typography.labelSmall,
                    color = SettingsColors.TextFaint,
                )
            }
        }
        if (selected) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(palette.accent),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = palette.onAccent,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}
