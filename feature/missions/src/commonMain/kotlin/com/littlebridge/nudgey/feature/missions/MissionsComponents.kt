package com.littlebridge.nudgey.feature.missions

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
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
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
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
import com.littlebridge.nudgey.core.designsystem.component.NudgeyGlassDialog
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassCircle
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassPill
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassSurface
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.theme.ForestNight
import com.littlebridge.nudgey.feature.missions.resources.Res as MissionsRes
import com.littlebridge.nudgey.feature.missions.resources.missions_forest_bg
import com.littlebridge.nudgey.feature.missions.resources.missions_sapling
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

internal object MissionColors {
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

internal val MissionCardShape = RoundedCornerShape(22.dp)
internal val MissionTileShape = RoundedCornerShape(14.dp)

internal val LocalMissionGlassBackdrop = compositionLocalOf<Backdrop?> { null }

@Composable
internal fun MissionsBackdrop(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize().background(MissionColors.Background)) {
        Image(
            painter = painterResource(MissionsRes.drawable.missions_forest_bg),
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
                        0f to MissionColors.Background.copy(alpha = 0.76f),
                        0.30f to MissionColors.Background.copy(alpha = 0.40f),
                        0.72f to MissionColors.Background.copy(alpha = 0.82f),
                        1f to MissionColors.BackgroundDeep.copy(alpha = 0.98f),
                    ),
                ),
        )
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
    Box(modifier = modifier.fillMaxSize()) {
        MissionsBackdrop(modifier = Modifier.layerBackdrop(glassBackdrop))
        CompositionLocalProvider(LocalMissionGlassBackdrop provides glassBackdrop) {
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
    val label = stringResource(Res.string.settings_back)
    val backdrop = LocalMissionGlassBackdrop.current
    val surface = if (backdrop != null) {
        Modifier.nudgeyGlassCircle(
            backdrop = backdrop,
            tintTop = MissionColors.GlassSoft.copy(alpha = 0.30f),
            tintBottom = MissionColors.Background.copy(alpha = 0.38f),
        )
    } else {
        Modifier
            .clip(CircleShape)
            .background(MissionColors.GlassSoft)
    }
    Box(
        modifier = modifier
            .size(44.dp)
            .then(surface)
            .clip(CircleShape)
            .border(1.dp, MissionColors.BorderSoft, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = null,
            tint = MissionColors.Text,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
internal fun MissionsHelpButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(Res.string.missions_help)
    val backdrop = LocalMissionGlassBackdrop.current
    val surface = if (backdrop != null) {
        Modifier.nudgeyGlassCircle(
            backdrop = backdrop,
            tintTop = MissionColors.GlassSoft.copy(alpha = 0.30f),
            tintBottom = MissionColors.Background.copy(alpha = 0.38f),
        )
    } else {
        Modifier
            .clip(CircleShape)
            .background(MissionColors.GlassSoft)
    }
    Box(
        modifier = modifier
            .size(44.dp)
            .then(surface)
            .clip(CircleShape)
            .border(1.dp, MissionColors.BorderSoft, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.HelpOutline,
            contentDescription = null,
            tint = MissionColors.Text,
            modifier = Modifier.size(21.dp),
        )
    }
}

@Composable
internal fun MissionGlassSection(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val backdrop = LocalMissionGlassBackdrop.current
    val surface = if (backdrop != null) {
        Modifier.nudgeyGlassSurface(
            backdrop = backdrop,
            shape = MissionCardShape,
            tintTop = MissionColors.GlassTop.copy(alpha = 0.30f),
            tintBottom = MissionColors.GlassBottom.copy(alpha = 0.38f),
            blurRadius = 12.dp,
            lensHeight = 20.dp,
            lensAmount = 26.dp,
            shadowRadius = 16.dp,
            shadowColor = Color.Black.copy(alpha = 0.32f),
            sheenAlpha = 0.10f,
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
                Brush.verticalGradient(listOf(MissionColors.GlassTop, MissionColors.GlassBottom)),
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
                    listOf(MissionColors.Teal.copy(alpha = 0.42f), MissionColors.BorderSoft),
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
    NudgeyGlassDialog(
        title = title,
        onDismiss = onDismiss,
        closeContentDescription = stringResource(Res.string.settings_close),
        closeIcon = Icons.Outlined.Close,
        backdrop = LocalMissionGlassBackdrop.current,
        texture = painterResource(MissionsRes.drawable.missions_forest_bg),
        tintTop = Color(0xFF0D2A21).copy(alpha = 0.20f),
        tintBottom = Color(0xFF071A14).copy(alpha = 0.28f),
        fallbackTop = Color(0xFF0D2A21),
        fallbackBottom = Color(0xFF071A14),
        borderBrush = Brush.verticalGradient(
            listOf(MissionColors.Teal.copy(alpha = 0.45f), MissionColors.BorderSoft),
        ),
        titleColor = MissionColors.Text,
        closeTint = MissionColors.TextMuted,
        content = content,
    )
}

@Composable
internal fun MissionDialogBody(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
        color = MissionColors.TextMuted,
    )
}

@Composable
internal fun MissionDialogButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
) {
    val shape = RoundedCornerShape(16.dp)
    val backdrop = LocalMissionGlassBackdrop.current
    val surface = if (!primary && backdrop != null) {
        Modifier.nudgeyGlassSurface(
            backdrop = backdrop,
            shape = shape,
            tintTop = Color.White.copy(alpha = 0.08f),
            tintBottom = Color.White.copy(alpha = 0.04f),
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
                    Brush.horizontalGradient(listOf(MissionColors.Lime, MissionColors.Green))
                } else {
                    Brush.horizontalGradient(
                        listOf(Color.White.copy(alpha = 0.06f), Color.White.copy(alpha = 0.03f)),
                    )
                },
            )
    }
    Box(
        modifier = modifier
            .height(48.dp)
            .then(surface)
            .border(1.dp, if (primary) Color.Transparent else MissionColors.BorderSoft, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = if (primary) ForestNight else MissionColors.Text,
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
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (enabled) {
                    Brush.horizontalGradient(listOf(MissionColors.Lime, MissionColors.Green))
                } else {
                    Brush.horizontalGradient(
                        listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.04f)),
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
            tint = if (enabled) ForestNight else MissionColors.TextFaint,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
            ),
            color = if (enabled) ForestNight else MissionColors.TextFaint,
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
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .nudgeyStaticGlass(
                shape = RoundedCornerShape(16.dp),
                tintTop = Color.White.copy(alpha = if (enabled) 0.10f else 0.035f),
                tintBottom = Color.White.copy(alpha = if (enabled) 0.045f else 0.02f),
                borderBrush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = if (enabled) 0.20f else 0.08f),
                        MissionColors.Teal.copy(alpha = if (enabled) 0.35f else 0.12f),
                    ),
                ),
                shadowRadius = if (enabled) 8.dp else 0.dp,
                sheenAlpha = if (enabled) 0.07f else 0f,
            )
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = if (enabled) MissionColors.Lime else MissionColors.TextFaint,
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
    trackColor: Color = Color.White.copy(alpha = 0.09f),
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(5.dp)
            .clip(CircleShape)
            .background(trackColor),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(listOf(MissionColors.Lime, MissionColors.Green)),
                ),
        )
    }
}

@Composable
internal fun MissionXpPill(
    xp: Int,
    modifier: Modifier = Modifier,
    completed: Boolean = false,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MissionColors.Lime.copy(alpha = if (completed) 0.16f else 0.06f))
            .border(
                1.dp,
                MissionColors.Lime.copy(alpha = if (completed) 0.45f else 0.28f),
                RoundedCornerShape(12.dp),
            )
            .padding(horizontal = 9.dp, vertical = 4.dp),
    ) {
        Text(
            text = stringResource(Res.string.missions_reward_xp, xp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = if (completed) MissionColors.Lime else MissionColors.Lime.copy(alpha = 0.82f),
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
            color = MissionColors.Text,
        )
        if (resetLabel != null) {
            Icon(
                imageVector = Icons.Outlined.Schedule,
                contentDescription = null,
                tint = MissionColors.TextMuted,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = resetLabel,
                modifier = Modifier.padding(start = 4.dp),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                color = MissionColors.TextMuted,
            )
        }
        if (trailingLabel != null) {
            Text(
                text = trailingLabel,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(
                        enabled = onTrailingClick != null,
                        role = Role.Button,
                        onClick = { onTrailingClick?.invoke() },
                    )
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = MissionColors.Lime,
            )
        }
    }
}

@Composable
internal fun MissionTabRow(
    selected: MissionTab,
    onSelect: (MissionTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val labels = listOf(
        MissionTab.DAILY to stringResource(Res.string.missions_tab_daily),
        MissionTab.WEEKLY to stringResource(Res.string.missions_tab_weekly),
        MissionTab.SPECIAL to stringResource(Res.string.missions_tab_special),
        MissionTab.COMPLETED to stringResource(Res.string.missions_tab_completed),
    )
    val backdrop = LocalMissionGlassBackdrop.current
    val shape = RoundedCornerShape(20.dp)
    val track = if (backdrop != null) {
        Modifier.nudgeyGlassPill(
            backdrop = backdrop,
            shape = shape,
            tintTop = MissionColors.GlassSoft.copy(alpha = 0.30f),
            tintBottom = MissionColors.Background.copy(alpha = 0.38f),
            shadowRadius = 10.dp,
        )
    } else {
        Modifier
            .clip(shape)
            .background(MissionColors.GlassSoft)
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(track)
            .clip(shape)
            .border(1.dp, MissionColors.Border, shape)
            .padding(4.dp)
            .selectableGroup(),
    ) {
        labels.forEach { (tab, label) ->
            val isSelected = tab == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isSelected) MissionColors.Lime else Color.Transparent)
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
                    color = if (isSelected) ForestNight else MissionColors.TextMuted,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
internal fun MissionLevelCard(
    level: Int,
    stageLabel: String,
    xp: Int,
    nextLevelXp: Int,
    fraction: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MissionGlassSection(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MissionIconTile(
                icon = Icons.Outlined.Eco,
                tint = MissionColors.Lime,
                container = Color(0xFF183D26),
                size = 42.dp,
                iconSize = 21.dp,
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp),
            ) {
                Text(
                    text = stringResource(Res.string.missions_level_format, level, stageLabel),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = MissionColors.Text,
                )
                Row(
                    modifier = Modifier.padding(top = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MissionProgressBar(
                        fraction = fraction,
                        modifier = Modifier.weight(1f).height(6.dp),
                    )
                    Text(
                        text = stringResource(Res.string.missions_xp_format, xp, nextLevelXp),
                        modifier = Modifier.padding(start = 10.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = MissionColors.TextMuted,
                        maxLines = 1,
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MissionColors.TextMuted.copy(alpha = 0.7f),
                modifier = Modifier.padding(start = 6.dp).size(20.dp),
            )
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
    Box(
        modifier = modifier
            .fillMaxWidth()
            .nudgeyStaticGlass(
                shape = MissionCardShape,
                tintTop = if (completed) Color(0xFF102D20) else MissionColors.GlassTop.copy(alpha = 0.72f),
                tintBottom = MissionColors.GlassBottom.copy(alpha = 0.68f),
                borderBrush = Brush.verticalGradient(
                    listOf(
                        if (completed) MissionColors.Lime.copy(alpha = 0.40f) else MissionColors.Border,
                        MissionColors.BorderSoft,
                    ),
                ),
                shadowRadius = 10.dp,
                sheenAlpha = 0.06f,
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(12.dp),
    ) {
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
                    .padding(start = 12.dp),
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
                        color = MissionColors.Text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = progressText,
                        modifier = Modifier.padding(start = 6.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = if (completed) MissionColors.Lime else MissionColors.TextMuted,
                    )
                    Icon(
                        imageVector = if (completed) Icons.Filled.Check else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = if (completed) MissionColors.Lime else MissionColors.TextMuted.copy(alpha = 0.7f),
                        modifier = Modifier.padding(start = 2.dp).size(18.dp),
                    )
                }
                Text(
                    text = description,
                    modifier = Modifier.padding(top = 3.dp),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        lineHeight = 16.5.sp,
                    ),
                    color = MissionColors.TextMuted,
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
                    Spacer(modifier = Modifier.width(8.dp))
                    MissionXpPill(xp = rewardXp, completed = completed)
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
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp)
            .clip(MissionCardShape)
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF0B2B20), Color(0xFF113B22), Color(0xFF0A1F16)),
                ),
            )
            .border(1.dp, MissionColors.Teal.copy(alpha = 0.38f), MissionCardShape)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Image(
            painter = painterResource(MissionsRes.drawable.missions_sapling),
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
                        0f to Color(0xFF082018).copy(alpha = 0.94f),
                        0.66f to Color(0xFF0A2A1E).copy(alpha = 0.48f),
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
                            Color.White.copy(alpha = 0.24f),
                            MissionColors.Teal.copy(alpha = 0.38f),
                        ),
                    ),
                    shadowRadius = 0.dp,
                    sheenAlpha = 0.10f,
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.72f)
                .padding(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MissionIconTile(
                    icon = Icons.Outlined.Star,
                    tint = MissionColors.Gold,
                    container = Color(0xFF382D12),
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
                    color = MissionColors.Text,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = description,
                modifier = Modifier.padding(top = 5.dp),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 15.5.sp),
                color = MissionColors.TextMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = progressText,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = MissionColors.TextMuted,
                )
                Spacer(modifier = Modifier.width(8.dp))
                MissionXpPill(xp = rewardXp, completed = completed)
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
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MissionCardShape)
            .background(MissionColors.GlassTop.copy(alpha = if (completed) 1f else 0.72f))
            .border(
                1.dp,
                if (completed) MissionColors.Lime.copy(alpha = 0.20f) else MissionColors.BorderSoft,
                MissionCardShape,
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MissionIconTile(
            icon = icon,
            tint = if (completed) tint else MissionColors.TextFaint,
            container = if (completed) container else Color.White.copy(alpha = 0.035f),
            size = 40.dp,
            iconSize = 20.dp,
        )
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (completed) MissionColors.Text else MissionColors.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = cycleLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                color = MissionColors.TextFaint,
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(
                    if (completed) MissionColors.Lime.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.03f),
                )
                .padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            Text(
                text = if (completed) {
                    stringResource(Res.string.missions_status_completed)
                } else {
                    stringResource(Res.string.missions_status_expired)
                },
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                color = if (completed) MissionColors.Lime else MissionColors.TextFaint,
            )
        }
        if (completed) {
            Text(
                text = stringResource(Res.string.missions_reward_xp, xp),
                modifier = Modifier.padding(start = 6.dp),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                color = MissionColors.Gold,
            )
        }
    }
}

@Composable
internal fun MissionPeriodPill(
    label: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MissionColors.Lime.copy(alpha = 0.10f))
            .border(1.dp, MissionColors.Lime.copy(alpha = 0.38f), RoundedCornerShape(14.dp))
            .padding(horizontal = 11.dp, vertical = 5.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = MissionColors.Lime,
        )
    }
}
