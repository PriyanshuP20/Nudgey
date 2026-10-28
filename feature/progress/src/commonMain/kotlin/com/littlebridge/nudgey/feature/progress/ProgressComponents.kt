package com.littlebridge.nudgey.feature.progress

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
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
import com.littlebridge.nudgey.core.designsystem.theme.ForestNight
import com.littlebridge.nudgey.feature.progress.resources.Res as ProgressRes
import com.littlebridge.nudgey.feature.progress.resources.progress_forest_bg
import com.littlebridge.nudgey.feature.progress.resources.progress_sapling
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

internal object ProgressColors {
    val Background = Color(0xFF06130F)
    val BackgroundDeep = Color(0xFF040D0A)
    val GlassTop = Color(0xE60B211A)
    val GlassBottom = Color(0xD9061712)
    val GlassSoft = Color(0xCC0B211A)
    val Border = Color(0x4034D399)
    val BorderSoft = Color(0x1FFFFFFF)
    val Lime = Color(0xFFA3F75A)
    val Green = Color(0xFF22C55E)
    val Text = Color(0xFFF8FAF6)
    val TextMuted = Color(0xFFB7CDBE)
    val TextFaint = Color(0xFF82998B)
    val Teal = Color(0xFF34D399)
    val Gold = Color(0xFFFFD34D)
    val Coral = Color(0xFFFF8B7B)
    val Blue = Color(0xFF8FC7FF)
    val Purple = Color(0xFFC7A2FF)
}

internal val ProgressCardShape = RoundedCornerShape(22.dp)
internal val ProgressTileShape = RoundedCornerShape(13.dp)

@Composable
internal fun ProgressPage(
    bottomPadding: Dp,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier = modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize().background(ProgressColors.Background)) {
            Image(
                painter = painterResource(ProgressRes.drawable.progress_forest_bg),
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
                            0f to ProgressColors.Background.copy(alpha = 0.76f),
                            0.28f to ProgressColors.Background.copy(alpha = 0.36f),
                            0.70f to ProgressColors.Background.copy(alpha = 0.84f),
                            1f to ProgressColors.BackgroundDeep.copy(alpha = 0.98f),
                        ),
                    ),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth()
                .widthIn(max = 660.dp)
                .align(Alignment.TopCenter),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = bottomPadding + 26.dp),
                content = content,
            )
        }
    }
}

@Composable
internal fun ProgressHeader(
    rangeLabel: String,
    onRangeClick: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxWidth().height(286.dp)) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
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
            painter = painterResource(ProgressRes.drawable.progress_sapling),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            alignment = Alignment.TopEnd,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .width(226.dp)
                .height(258.dp),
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
                .padding(end = 18.dp, top = 8.dp)
                .align(Alignment.TopEnd),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 22.dp, end = 22.dp, bottom = 20.dp),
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
                modifier = Modifier.padding(top = 4.dp),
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
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(ProgressColors.GlassSoft)
            .border(1.dp, ProgressColors.Border, RoundedCornerShape(18.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 44.dp)
            .padding(horizontal = 12.dp, vertical = 9.dp),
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
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(ProgressColors.GlassSoft)
            .border(1.dp, ProgressColors.Border, RoundedCornerShape(20.dp))
            .padding(4.dp)
            .selectableGroup(),
    ) {
        labels.forEach { (tab, label) ->
            val isSelected = tab == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isSelected) ProgressColors.Lime else Color.Transparent)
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
                        fontSize = 11.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = if (isSelected) ForestNight else ProgressColors.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
internal fun ProgressGlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = ProgressCardShape
    val base = modifier
        .fillMaxWidth()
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
        .border(
            1.dp,
            Brush.verticalGradient(
                listOf(ProgressColors.Teal.copy(alpha = 0.40f), ProgressColors.BorderSoft),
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
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black.copy(alpha = 0.18f))
            .border(1.dp, ProgressColors.BorderSoft, RoundedCornerShape(16.dp))
            .padding(3.dp),
    ) {
        options.forEach { (key, label) ->
            val isSelected = key == selected
            Box(
                modifier = Modifier
                    .height(30.dp)
                    .clip(RoundedCornerShape(12.dp))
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
                    color = if (isSelected) ForestNight else ProgressColors.TextMuted,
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
) {
    val fontScale = LocalDensity.current.fontScale
    val columns = if (fontScale > 1.15f) 2 else 4
    val rows = metrics.chunked(columns)
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { rowMetrics ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rowMetrics.forEach { metric ->
                    ProgressMetricCard(
                        metric = metric,
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(columns - rowMetrics.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ProgressMetricCard(
    metric: ProgressMetricSpec,
    modifier: Modifier = Modifier,
) {
    val changeText = metric.change?.let { progressChangeText(it) }
    val noPrior = metric.change != null && changeText == null
    Column(
        modifier = modifier
            .height(154.dp)
            .clip(ProgressCardShape)
            .background(
                Brush.verticalGradient(listOf(ProgressColors.GlassTop, ProgressColors.GlassBottom)),
            )
            .border(1.dp, ProgressColors.Border.copy(alpha = 0.72f), ProgressCardShape)
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        ProgressIconTile(
            icon = metric.icon,
            tint = metric.tint,
            container = metric.container,
            size = 32.dp,
            iconSize = 16.dp,
        )
        Spacer(modifier = Modifier.height(8.dp))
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
                Text(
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
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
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
                fontSize = 8.sp,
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
            .background(Color.White.copy(alpha = 0.09f)),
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
            .clip(RoundedCornerShape(17.dp))
            .background(if (onClick != null) ProgressColors.GlassSoft else Color.Transparent)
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
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 108.dp)
            .clip(ProgressCardShape)
            .background(
                Brush.horizontalGradient(listOf(Color(0xFF10291F), Color(0xFF0B2119))),
            )
            .border(1.dp, ProgressColors.Border.copy(alpha = 0.75f), ProgressCardShape),
    ) {
        Image(
            painter = painterResource(ProgressRes.drawable.progress_sapling),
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
        Row(
            modifier = Modifier.padding(13.dp).fillMaxWidth(0.78f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF3B3214))
                    .border(1.dp, ProgressColors.Gold.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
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
    val closeLabel = stringResource(Res.string.settings_close)
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .widthIn(max = 420.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF0D2A21), Color(0xFF071A14))))
                .border(
                    1.dp,
                    Brush.verticalGradient(
                        listOf(ProgressColors.Teal.copy(alpha = 0.45f), ProgressColors.BorderSoft),
                    ),
                    RoundedCornerShape(26.dp),
                )
                .verticalScroll(rememberScrollState())
                .padding(22.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = ProgressColors.Text,
                )
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.06f))
                        .clickable(role = Role.Button, onClick = onDismiss)
                        .semantics { contentDescription = closeLabel },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = null,
                        tint = ProgressColors.TextMuted,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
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
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (enabled) {
                    Brush.horizontalGradient(listOf(ProgressColors.Lime, ProgressColors.Green))
                } else {
                    Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.04f)))
                },
            )
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = if (enabled) ForestNight else ProgressColors.TextFaint,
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
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) ProgressColors.Lime.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.025f))
            .border(
                1.dp,
                if (selected) ProgressColors.Lime.copy(alpha = 0.35f) else ProgressColors.BorderSoft,
                RoundedCornerShape(14.dp),
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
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
            CircularProgressIndicator(color = ProgressColors.Lime)
            Spacer(modifier = Modifier.height(14.dp))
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
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(ProgressColors.Lime.copy(alpha = 0.14f))
                    .border(1.dp, ProgressColors.Lime.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .clickable(role = Role.Button, onClick = onRetry)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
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
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.035f))
            .border(1.dp, ProgressColors.BorderSoft, RoundedCornerShape(16.dp))
            .padding(16.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = ProgressColors.TextMuted,
        )
    }
}
