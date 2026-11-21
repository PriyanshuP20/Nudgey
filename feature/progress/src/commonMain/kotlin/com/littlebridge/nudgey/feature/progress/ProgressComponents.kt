package com.littlebridge.nudgey.feature.progress

import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingFlat
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.kashif_e.backdrop.Backdrop
import com.kashif_e.backdrop.backdrops.layerBackdrop
import com.kashif_e.backdrop.backdrops.rememberLayerBackdrop
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.component.LocalWideContent
import com.littlebridge.nudgey.core.designsystem.component.NudgeyGlassDialog
import com.littlebridge.nudgey.core.designsystem.component.NudgeyPullToRefresh
import com.littlebridge.nudgey.core.designsystem.component.WideContentMaxWidth
import com.littlebridge.nudgey.core.designsystem.component.WideContentMinWidth
import com.littlebridge.nudgey.core.designsystem.component.loader.NudgeyCircularLoader
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassPill
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassSurface
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.theme.BackdropSlot
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.ThemedBackdrop
import com.littlebridge.nudgey.core.designsystem.theme.ThemeId
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themePainter
import com.littlebridge.nudgey.core.designsystem.theme.themedBackdrop
import com.littlebridge.nudgey.feature.progress.resources.Res as ProgressRes
import com.littlebridge.nudgey.feature.progress.resources.progress_forest_bg
import com.littlebridge.nudgey.feature.progress.resources.progress_sapling
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

internal object ProgressColors {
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
    /** Secondary progress stop: ocean blue in Ocean identities, green elsewhere. */
    val Green: Color
        @Composable get() {
            val theme = nudgeyTheme()
            return when {
                theme.id.isOcean || theme.id.isNeutral -> theme.palette.accentSecondary
                else -> Color(0xFF22C55E) // theme-allow: Forest semantic hue
            }
        }
    val Text: Color
        @Composable get() = nudgeyTheme().palette.textHigh
    val TextMuted: Color
        @Composable get() = nudgeyTheme().palette.textMid
    val TextFaint: Color
        @Composable get() = nudgeyTheme().palette.textLow
    /** Tertiary progress stop: aqua in Ocean identities, mint elsewhere. */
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
    val Coral: Color
        @Composable get() = nudgeyTheme().palette.danger
    /** Cool highlight: ocean blue in Ocean identities, sky blue elsewhere. */
    val Blue: Color
        @Composable get() {
            val theme = nudgeyTheme()
            return when {
                theme.id.isOcean || theme.id.isNeutral -> theme.palette.accentSecondary
                else -> Color(0xFF8FC7FF) // theme-allow: Forest semantic hue
            }
        }
    /** Violet highlight for Forest; Ocean uses its teal token. */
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
}

internal val ProgressCardShape = RoundedCornerShape(NudgeyRadius.XLarge)
internal val ProgressTileShape = RoundedCornerShape(NudgeyRadius.Small)

internal val LocalProgressGlassBackdrop = compositionLocalOf<Backdrop?> { null }

@Composable
internal fun ProgressPage(
    bottomPadding: Dp,
    scrollState: ScrollState,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val glassBackdrop = rememberLayerBackdrop()
    val palette = nudgeyTheme().palette
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val wide = maxWidth >= WideContentMinWidth
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ProgressColors.Background)
                .layerBackdrop(glassBackdrop),
        ) {
            when (
                val backdrop = themedBackdrop(
                    BackdropSlot.PROGRESS,
                    painterResource(ProgressRes.drawable.progress_forest_bg),
                )
            ) {
                is ThemedBackdrop.Artwork -> {
                    Image(
                        painter = backdrop.painter,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        alpha = 0.62f,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to palette.screenOverlayTop,
                                    0.28f to palette.screenOverlayMid,
                                    0.70f to palette.screenOverlayBottom,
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
        CompositionLocalProvider(
            LocalProgressGlassBackdrop provides glassBackdrop,
            LocalWideContent provides wide,
        ) {
            NudgeyPullToRefresh(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth()
                    .widthIn(max = if (wide) WideContentMaxWidth else 660.dp)
                    .align(Alignment.TopCenter),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("progress_scroll")
                        .verticalScroll(scrollState)
                        .padding(bottom = bottomPadding + 26.dp),
                    content = content,
                )
            }
        }
    }
}

@Composable
internal fun ProgressHeader(
    rangeLabel: String,
    onRangeClick: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxWidth().height(312.dp)) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = NudgeySpacing.XSmall)
                .width(250.dp)
                .height(250.dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            ProgressColors.Lime.copy(alpha = 0.19f),
                            ProgressColors.Green.copy(alpha = 0.05f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
        Image(
            painter = themePainter(ThemeAssetSlot.PROGRESS_SAPLING, ProgressRes.drawable.progress_sapling),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            alignment = Alignment.TopEnd,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = NudgeySpacing.XSmall)
                .width(226.dp)
                .height(258.dp)
                .testTag("progress_medallion"),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to ProgressColors.Background.copy(alpha = 0.82f),
                        0.55f to ProgressColors.Background.copy(alpha = 0.20f),
                        1f to Color.Transparent,
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(136.dp)
                .align(Alignment.BottomStart)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, ProgressColors.Background.copy(alpha = 0.94f)),
                    ),
                ),
        )
        ProgressDateChip(
            label = rangeLabel,
            onClick = onRangeClick,
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = NudgeySpacing.XLarge, top = NudgeySpacing.Large)
                .testTag("progress_date_chip")
                .align(Alignment.TopStart),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = NudgeySpacing.XXLarge, end = NudgeySpacing.XXLarge, bottom = NudgeySpacing.XLarge),
        ) {
            Text(
                text = stringResource(Res.string.progress_title),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 38.sp,
                    lineHeight = 44.sp,
                ),
                color = ProgressColors.Text,
            )
            Text(
                text = stringResource(Res.string.progress_subtitle),
                modifier = Modifier.padding(top = NudgeySpacing.XSmall),
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                color = ProgressColors.TextMuted,
            )
        }
    }
}

@Composable
private fun ProgressDateChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backdrop = LocalProgressGlassBackdrop.current
    val shape = RoundedCornerShape(NudgeyRadius.Large)
    val surface = if (backdrop != null) {
        Modifier.nudgeyGlassPill(
            backdrop = backdrop,
            shape = shape,
            tintTop = ProgressColors.GlassSoft.copy(alpha = 0.30f),
            tintBottom = ProgressColors.Background.copy(alpha = 0.38f),
            shadowRadius = 8.dp,
        )
    } else {
        Modifier
            .clip(shape)
            .background(ProgressColors.GlassSoft)
    }
    Row(
        modifier = modifier
            .then(surface)
            .clip(shape)
            .border(1.dp, ProgressColors.Border, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = NudgeySpacing.Medium, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Outlined.CalendarMonth,
            contentDescription = null,
            tint = ProgressColors.Text,
            modifier = Modifier.size(17.dp),
        )
        Text(
            text = label,
            modifier = Modifier.padding(start = 7.dp),
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            ),
            color = ProgressColors.Text,
            maxLines = 1,
        )
        Icon(
            imageVector = Icons.Filled.ExpandMore,
            contentDescription = null,
            tint = ProgressColors.TextMuted,
            modifier = Modifier.padding(start = 3.dp).size(17.dp),
        )
    }
}

@Composable
internal fun ProgressTabs(
    selected: ProgressTab,
    onSelect: (ProgressTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val labels = ProgressTab.entries.map { it to progressTabLabel(it) }
    val fontScale = LocalDensity.current.fontScale
    val tabHeight = if (fontScale > 1.15f) 56.dp else 44.dp
    val useGrid = fontScale > 1.4f
    val palette = nudgeyTheme().palette
    val backdrop = LocalProgressGlassBackdrop.current
    val shape = RoundedCornerShape(NudgeyRadius.Large)
    val track = if (backdrop != null) {
        Modifier.nudgeyGlassPill(
            backdrop = backdrop,
            shape = shape,
            tintTop = ProgressColors.GlassSoft.copy(alpha = 0.30f),
            tintBottom = ProgressColors.Background.copy(alpha = 0.38f),
            shadowRadius = 10.dp,
        )
    } else {
        Modifier
            .clip(shape)
            .background(ProgressColors.GlassSoft)
    }
    val container = modifier
        .fillMaxWidth()
        .then(track)
        .clip(shape)
        .border(1.dp, ProgressColors.Border, shape)
        .padding(NudgeySpacing.XSmall)
        .selectableGroup()
    if (useGrid) {
        // Two columns keep every label readable at 200% text on a phone.
        Column(modifier = container, verticalArrangement = Arrangement.spacedBy(NudgeySpacing.XSmall)) {
            labels.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.XSmall),
                ) {
                    row.forEach { (tab, label) ->
                        ProgressTabItem(
                            label = label,
                            selected = tab == selected,
                            onClick = { onSelect(tab) },
                            tabHeight = tabHeight,
                            palette = palette,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    } else {
        Row(modifier = container) {
            labels.forEach { (tab, label) ->
                ProgressTabItem(
                    label = label,
                    selected = tab == selected,
                    onClick = { onSelect(tab) },
                    tabHeight = tabHeight,
                    palette = palette,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ProgressTabItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tabHeight: Dp,
    palette: com.littlebridge.nudgey.core.designsystem.theme.NudgeyPalette,
    modifier: Modifier = Modifier,
) {
    val isSelected = selected
    Box(
        modifier = modifier
            .height(tabHeight)
            .clip(RoundedCornerShape(NudgeyRadius.Medium))
            .background(if (isSelected) ProgressColors.Lime else Color.Transparent)
            .selectable(
                selected = isSelected,
                role = Role.Tab,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 11.5.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (isSelected) palette.onAccent else ProgressColors.TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun ProgressGlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = ProgressCardShape
    val palette = nudgeyTheme().palette
    val backdrop = LocalProgressGlassBackdrop.current
    val surface = if (backdrop != null) {
        Modifier.nudgeyGlassSurface(
            backdrop = backdrop,
            shape = shape,
            tintTop = ProgressColors.GlassTop.copy(alpha = 0.30f),
            tintBottom = ProgressColors.GlassBottom.copy(alpha = 0.38f),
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
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.30f),
                spotColor = Color.Black.copy(alpha = 0.30f),
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(listOf(ProgressColors.GlassTop, ProgressColors.GlassBottom)),
            )
    }
    val base = modifier
        .fillMaxWidth()
        .then(surface)
        .clip(shape)
        .border(
            1.dp,
            Brush.verticalGradient(
                listOf(ProgressColors.Border, ProgressColors.BorderSoft),
            ),
            shape,
        )
    Column(
        modifier = if (onClick != null) {
            base.clickable(role = Role.Button, onClick = onClick)
        } else {
            base
        },
        content = content,
    )
}

@Composable
internal fun ProgressSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailingLabel: String? = null,
    onTrailingClick: (() -> Unit)? = null,
    trailingIcon: ImageVector? = Icons.AutoMirrored.Filled.KeyboardArrowRight,
) {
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
            color = ProgressColors.Text,
        )
        if (trailingLabel != null) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(
                        enabled = onTrailingClick != null,
                        role = Role.Button,
                        onClick = { onTrailingClick?.invoke() },
                    )
                    .padding(horizontal = 3.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = trailingLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    color = ProgressColors.TextMuted,
                )
                if (trailingIcon != null && onTrailingClick != null) {
                    Icon(
                        imageVector = trailingIcon,
                        contentDescription = null,
                        tint = ProgressColors.TextMuted,
                        modifier = Modifier.padding(start = 2.dp).size(15.dp),
                    )
                }
            }
        }
    }
}

@Composable
internal fun ProgressSegmentedControl(
    options: List<Pair<Any, String>>,
    selected: Any,
    onSelect: (Any) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val backdrop = LocalProgressGlassBackdrop.current
    val shape = RoundedCornerShape(NudgeyRadius.Medium)
    val track = if (backdrop != null) {
        Modifier.nudgeyGlassPill(
            backdrop = backdrop,
            shape = shape,
            tintTop = ProgressColors.GlassSoft.copy(alpha = 0.26f),
            tintBottom = ProgressColors.Background.copy(alpha = 0.34f),
            shadowRadius = 6.dp,
        )
    } else {
        Modifier
            .clip(shape)
            .background(palette.glassTintTop.copy(alpha = 0.18f))
    }
    Row(
        modifier = modifier
            .then(track)
            .clip(shape)
            .border(1.dp, ProgressColors.BorderSoft, shape)
            .padding(3.dp),
    ) {
        options.forEach { (key, label) ->
            val isSelected = key == selected
            Box(
                modifier = Modifier
                    .height(30.dp)
                    .clip(RoundedCornerShape(NudgeyRadius.Small))
                    .background(if (isSelected) ProgressColors.Lime else Color.Transparent)
                    .selectable(
                        selected = isSelected,
                        role = Role.Tab,
                        onClick = { onSelect(key) },
                    )
                    .padding(horizontal = 11.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = if (isSelected) palette.onAccent else ProgressColors.TextMuted,
                    maxLines = 1,
                )
            }
        }
    }
}

internal data class ProgressMetricSpec(
    val label: String,
    val value: String,
    val icon: ImageVector,
    val tint: Color,
    val container: Color,
    val change: MetricChange? = null,
    val accentText: String? = null,
    val footnote: String? = null,
)

@Composable
internal fun ProgressMetricGrid(
    metrics: List<ProgressMetricSpec>,
    modifier: Modifier = Modifier,
    columns: Int? = null,
    showChangeNote: Boolean = true,
) {
    val fontScale = LocalDensity.current.fontScale
    val resolvedColumns = columns ?: if (fontScale > 1.15f) 2 else 4
    val rows = metrics.chunked(resolvedColumns)
    val noPriorCount = metrics.count { it.change != null && progressChangeText(it.change) == null }
    val shareNoPriorNote = shouldShareNoPriorNote(noPriorCount)
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(NudgeySpacing.Small)) {
        rows.forEach { rowMetrics ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
            ) {
                rowMetrics.forEach { metric ->
                    ProgressMetricCard(
                        metric = metric,
                        showNoPrior = !shareNoPriorNote,
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(resolvedColumns - rowMetrics.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
        if (shareNoPriorNote && showChangeNote) {
            Text(
                text = stringResource(Res.string.progress_change_unavailable_note),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp)
                    .testTag("progress_no_prior_note"),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = ProgressColors.TextFaint,
            )
        }
    }
}

/** A single note replaces four repeated "No prior data" labels. */
internal fun shouldShareNoPriorNote(noPriorCount: Int): Boolean = noPriorCount >= 2

/**
 * Metric cards need extra vertical room when the user scales text. The grid
 * switches to two columns above 1.15x; these heights keep labels and trends
 * from clipping at the 130–200% accessibility range.
 */
internal fun progressMetricCardHeight(fontScale: Float): Dp {
    val scale = fontScale.coerceIn(1f, 2f)
    return (154f + (scale - 1f) * 130f).dp
}

@Composable
private fun ProgressMetricCard(
    metric: ProgressMetricSpec,
    showNoPrior: Boolean,
    modifier: Modifier = Modifier,
) {
    val changeText = metric.change?.let { progressChangeText(it) }
    val noPrior = metric.change != null && changeText == null
    val fontScale = LocalDensity.current.fontScale
    Column(
        modifier = modifier
            .height(progressMetricCardHeight(fontScale))
            .nudgeyStaticGlass(
                shape = ProgressCardShape,
                tintTop = ProgressColors.GlassTop.copy(alpha = 0.70f),
                tintBottom = ProgressColors.GlassBottom.copy(alpha = 0.64f),
                borderBrush = Brush.verticalGradient(
                    listOf(
                        ProgressColors.Border.copy(alpha = 0.72f),
                        ProgressColors.BorderSoft,
                    ),
                ),
                shadowRadius = 8.dp,
                sheenAlpha = nudgeyTheme().palette.glassSheen.alpha,
            )
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        ProgressIconTile(
            icon = metric.icon,
            tint = metric.tint,
            container = metric.container,
            size = 32.dp,
            iconSize = 16.dp,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        Text(
            text = metric.value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 17.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = ProgressColors.Text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = metric.label,
            modifier = Modifier.padding(top = 2.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 11.5.sp),
            color = ProgressColors.TextMuted,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.weight(1f))
        when {
            changeText != null -> {
                ProgressTrendChip(text = changeText, trend = metric.change?.trend ?: ProgressTrend.FLAT)
                Text(
                    text = stringResource(Res.string.progress_change_vs_previous),
                    modifier = Modifier.padding(top = 3.dp),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp),
                    color = ProgressColors.TextFaint,
                    maxLines = 1,
                )
            }
            noPrior -> {
                if (showNoPrior) Text(
                    text = stringResource(Res.string.progress_change_unavailable),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp),
                    color = ProgressColors.TextFaint,
                    maxLines = 1,
                )
            }
            metric.accentText != null -> {
                Text(
                    text = metric.accentText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = ProgressColors.Lime,
                    maxLines = 1,
                )
            }
            metric.footnote != null -> {
                Text(
                    text = metric.footnote,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = ProgressColors.TextFaint,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun ProgressTrendChip(
    text: String,
    trend: ProgressTrend,
) {
    val color = when (trend) {
        ProgressTrend.UP -> ProgressColors.Lime
        ProgressTrend.DOWN -> ProgressColors.Coral
        ProgressTrend.FLAT -> ProgressColors.TextMuted
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.13f))
            .padding(horizontal = 5.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = when (trend) {
                ProgressTrend.UP -> Icons.Filled.TrendingUp
                ProgressTrend.DOWN -> Icons.Filled.TrendingDown
                ProgressTrend.FLAT -> Icons.Filled.TrendingFlat
            },
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(11.dp),
        )
        Text(
            text = text,
            modifier = Modifier.padding(start = 2.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = color,
            maxLines = 1,
        )
    }
}

@Composable
internal fun ProgressIconTile(
    icon: ImageVector,
    tint: Color,
    container: Color,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(ProgressTileShape)
            .background(Brush.linearGradient(listOf(container, container.copy(alpha = 0.64f))))
            .border(1.dp, tint.copy(alpha = 0.28f), ProgressTileShape),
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
internal fun ProgressTrackBar(
    fraction: Float,
    modifier: Modifier = Modifier,
    height: Dp = 7.dp,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(ProgressColors.Border.copy(alpha = 0.09f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(CircleShape)
                .background(Brush.horizontalGradient(listOf(ProgressColors.Lime, ProgressColors.Green))),
        )
    }
}

@Composable
internal fun ProgressInsightRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    container: Color,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.nudgeyStaticGlass(
                        shape = RoundedCornerShape(17.dp),
                        tintTop = ProgressColors.GlassSoft.copy(alpha = 0.55f),
                        tintBottom = ProgressColors.GlassSoft.copy(alpha = 0.38f),
                        borderBrush = Brush.verticalGradient(
                            listOf(
                                ProgressColors.Border,
                                ProgressColors.BorderSoft,
                            ),
                        ),
                        shadowRadius = 6.dp,
                        sheenAlpha = nudgeyTheme().palette.glassSheen.alpha,
                    )
                } else {
                    Modifier
                },
            )
            .clip(RoundedCornerShape(17.dp))
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProgressIconTile(
            icon = icon,
            tint = tint,
            container = container,
            size = 40.dp,
            iconSize = 20.dp,
        )
        Column(modifier = Modifier.weight(1f).padding(start = 11.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = ProgressColors.Text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                modifier = Modifier.padding(top = 1.dp),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, lineHeight = 16.sp),
                color = ProgressColors.TextMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (onClick != null) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = ProgressColors.TextMuted,
                modifier = Modifier.padding(start = 6.dp).size(17.dp),
            )
        }
    }
}

@Composable
internal fun ProgressQuoteCard(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 108.dp)
            .clip(ProgressCardShape)
            .background(
                Brush.horizontalGradient(listOf(palette.glassTintTop, palette.glassTintBottom)),
            )
            .border(1.dp, palette.glassBorderTop, ProgressCardShape),
    ) {
        Image(
            painter = themePainter(ThemeAssetSlot.PROGRESS_SAPLING, ProgressRes.drawable.progress_sapling),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            alignment = Alignment.BottomEnd,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .width(130.dp)
                .height(112.dp)
                .clip(RoundedCornerShape(bottomEnd = 22.dp)),
            alpha = 0.72f,
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .nudgeyStaticGlass(
                    shape = ProgressCardShape,
                    tintTop = Color.Transparent,
                    tintBottom = Color.Transparent,
                    borderBrush = Brush.verticalGradient(
                        listOf(
                            palette.glassBorderTop,
                            palette.glassBorderTop,
                        ),
                    ),
                    shadowRadius = 0.dp,
                    sheenAlpha = palette.glassSheen.alpha,
                ),
        )
        Row(
            modifier = Modifier.padding(13.dp).fillMaxWidth(0.78f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(NudgeyRadius.Small))
                    .background(palette.accent.copy(alpha = 0.16f))
                    .border(1.dp, palette.accent.copy(alpha = 0.35f), RoundedCornerShape(NudgeyRadius.Small)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.FormatQuote,
                    contentDescription = null,
                    tint = ProgressColors.Gold,
                    modifier = Modifier.size(23.dp),
                )
            }
            Column(modifier = Modifier.padding(start = 11.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 14.5.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = ProgressColors.Text,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = body,
                    modifier = Modifier.padding(top = 3.dp),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp, lineHeight = 15.sp),
                    color = ProgressColors.TextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
internal fun ProgressDialog(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = nudgeyTheme().palette
    val art = themedBackdrop(
        BackdropSlot.PROGRESS,
        painterResource(ProgressRes.drawable.progress_forest_bg),
    )
    NudgeyGlassDialog(
        title = title,
        onDismiss = onDismiss,
        closeContentDescription = stringResource(Res.string.settings_close),
        closeIcon = Icons.Outlined.Close,
        backdrop = LocalProgressGlassBackdrop.current,
        texture = (art as? ThemedBackdrop.Artwork)?.painter,
        tintTop = palette.glassTintTop.copy(alpha = 0.20f),
        tintBottom = palette.glassTintBottom.copy(alpha = 0.28f),
        fallbackTop = palette.glassOverlaySolid,
        fallbackBottom = palette.glassTintBottom,
        borderBrush = Brush.verticalGradient(
            listOf(palette.glassBorderTop, palette.glassBorderBottom),
        ),
        titleColor = palette.textHigh,
        closeTint = palette.textMid,
        content = content,
    )
}

@Composable
internal fun ProgressDialogBody(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
        color = ProgressColors.TextMuted,
    )
}

@Composable
internal fun ProgressDialogAction(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val palette = nudgeyTheme().palette
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(NudgeyRadius.Medium))
            .background(
                if (enabled) {
                    Brush.horizontalGradient(listOf(palette.accent, palette.accent))
                } else {
                    Brush.horizontalGradient(
                        listOf(
                            palette.glassBorderTop.copy(alpha = 0.08f),
                            palette.glassBorderBottom.copy(alpha = 0.04f),
                        ),
                    )
                },
            )
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = NudgeySpacing.XLarge),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = if (enabled) palette.onAccent else palette.textLow,
            maxLines = 1,
        )
    }
}

@Composable
internal fun ProgressOptionRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(NudgeyRadius.Medium))
            .background(if (selected) ProgressColors.Lime.copy(alpha = 0.10f) else ProgressColors.GlassSoft.copy(alpha = 0.025f))
            .border(
                1.dp,
                if (selected) ProgressColors.Lime.copy(alpha = 0.35f) else ProgressColors.BorderSoft,
                RoundedCornerShape(NudgeyRadius.Medium),
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = NudgeySpacing.Large, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = if (selected) ProgressColors.Text else ProgressColors.TextMuted,
        )
        if (selected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = ProgressColors.Lime,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
internal fun ProgressLoading(bottomPadding: Dp) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ProgressColors.Background)
            .padding(bottom = bottomPadding),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            NudgeyCircularLoader(size = 40.dp, strokeWidth = 4.dp)
            Spacer(modifier = Modifier.height(NudgeySpacing.Large))
            Text(
                text = stringResource(Res.string.progress_loading),
                style = MaterialTheme.typography.bodyMedium,
                color = ProgressColors.TextMuted,
            )
        }
    }
}

@Composable
internal fun ProgressError(
    bottomPadding: Dp,
    onRetry: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ProgressColors.Background)
            .padding(bottom = bottomPadding),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(Res.string.progress_error),
                style = MaterialTheme.typography.bodyMedium,
                color = ProgressColors.TextMuted,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(NudgeyRadius.Medium))
                    .background(ProgressColors.Lime.copy(alpha = 0.14f))
                    .border(1.dp, ProgressColors.Lime.copy(alpha = 0.35f), RoundedCornerShape(NudgeyRadius.Medium))
                    .clickable(role = Role.Button, onClick = onRetry)
                    .padding(horizontal = NudgeySpacing.Large, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = null,
                    tint = ProgressColors.Lime,
                    modifier = Modifier.size(17.dp),
                )
                Text(
                    text = stringResource(Res.string.retry),
                    modifier = Modifier.padding(start = 6.dp),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = ProgressColors.Lime,
                )
            }
        }
    }
}

@Composable
internal fun ProgressEmptyMessage(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(NudgeyRadius.Medium))
            .background(ProgressColors.GlassSoft.copy(alpha = 0.035f))
            .border(1.dp, ProgressColors.BorderSoft, RoundedCornerShape(NudgeyRadius.Medium))
            .padding(NudgeySpacing.Large),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = ProgressColors.TextMuted,
        )
    }
}
