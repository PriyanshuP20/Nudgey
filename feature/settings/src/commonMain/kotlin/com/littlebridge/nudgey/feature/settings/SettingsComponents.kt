package com.littlebridge.nudgey.feature.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.ExperimentalLayoutApi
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.littlebridge.nudgey.core.designsystem.theme.ElectricLime
import com.littlebridge.nudgey.core.designsystem.theme.ForestNight
import com.littlebridge.nudgey.core.designsystem.theme.GrowthGreen
import com.littlebridge.nudgey.core.designsystem.theme.WarmCanvas
import com.littlebridge.nudgey.localization.*
import com.littlebridge.nudgey.feature.settings.resources.Res as SettingsRes
import com.littlebridge.nudgey.feature.settings.resources.settings_forest_bg
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

internal object SettingsColors {
    val Background = Color(0xFF06130F)
    val BackgroundDeep = Color(0xFF040D0A)
    val GlassTop = Color(0xE60B211A)
    val GlassBottom = Color(0xD9061712)
    val GlassSoft = Color(0xCC0B211A)
    val Border = Color(0x4034D399)
    val BorderSoft = Color(0x1FFFFFFF)
    val Lime = ElectricLime
    val Green = GrowthGreen
    val Text = WarmCanvas
    val TextMuted = Color(0xFFB7CDBE)
    val TextFaint = Color(0xFF82998B)
    val Teal = Color(0xFF34D399)
    val Gold = Color(0xFFFFD34D)
    val Purple = Color(0xFFC7A2FF)
    val Blue = Color(0xFF8FC7FF)
    val Coral = Color(0xFFFF8B7B)
}

internal val SettingsCardShape = RoundedCornerShape(22.dp)
internal val SettingsTileShape = RoundedCornerShape(14.dp)
internal val SettingsPillShape = RoundedCornerShape(16.dp)

@Composable
internal fun SettingsBackdrop(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize().background(SettingsColors.Background)) {
        Image(
            painter = painterResource(SettingsRes.drawable.settings_forest_bg),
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
                        0f to SettingsColors.Background.copy(alpha = 0.78f),
                        0.28f to SettingsColors.Background.copy(alpha = 0.46f),
                        0.72f to SettingsColors.Background.copy(alpha = 0.82f),
                        1f to SettingsColors.BackgroundDeep.copy(alpha = 0.98f),
                    ),
                ),
        )
    }
}

@Composable
internal fun SettingsPage(
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 0.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier = modifier.fillMaxSize()) {
        SettingsBackdrop()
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
                        bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 32.dp + bottomContentPadding,
                    ),
                content = content,
            )
        }
    }
}

@Composable
internal fun SettingsHeroBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backLabel = stringResource(Res.string.settings_back)
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(SettingsColors.GlassSoft)
            .border(1.dp, SettingsColors.BorderSoft, CircleShape)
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
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 18.dp,
                shape = SettingsCardShape,
                ambientColor = Color.Black.copy(alpha = 0.32f),
                spotColor = Color.Black.copy(alpha = 0.32f),
            )
            .clip(SettingsCardShape)
            .background(
                Brush.verticalGradient(
                    listOf(SettingsColors.GlassTop, SettingsColors.GlassBottom),
                ),
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        SettingsColors.Teal.copy(alpha = 0.42f),
                        SettingsColors.BorderSoft,
                    ),
                ),
                shape = SettingsCardShape,
            ),
        content = content,
    )
}

@Composable
internal fun SettingsDivider(startPadding: Dp = 74.dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = startPadding)
            .height(1.dp)
            .background(Color.White.copy(alpha = 0.075f)),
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
    Box(
        modifier = modifier
            .size(size)
            .clip(SettingsTileShape)
            .background(
                Brush.linearGradient(
                    listOf(
                        container,
                        container.copy(alpha = 0.66f),
                    ),
                ),
            )
            .border(1.dp, tint.copy(alpha = 0.30f), SettingsTileShape),
        contentAlignment = Alignment.Center,
    ) {
        content()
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
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading()
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 15.5.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = SettingsColors.Text,
                maxLines = 1,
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
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Row(
            modifier = Modifier.padding(start = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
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
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading()
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 15.5.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = SettingsColors.Text,
                maxLines = 1,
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
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        SettingsSwitchIndicator(checked = checked)
    }
}

@Composable
internal fun SettingsSwitchIndicator(
    checked: Boolean,
    modifier: Modifier = Modifier,
) {
    val track by animateColorAsState(
        targetValue = if (checked) SettingsColors.Lime else Color(0xFF2A3C34),
        animationSpec = tween(200),
        label = "settingsSwitchTrack",
    )
    val border by animateColorAsState(
        targetValue = if (checked) SettingsColors.Lime.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.10f),
        animationSpec = tween(200),
        label = "settingsSwitchBorder",
    )
    val offset by animateDpAsState(
        targetValue = if (checked) 24.dp else 3.dp,
        animationSpec = tween(220),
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
                .background(if (checked) SettingsColors.Text else Color(0xFFE7EFE9)),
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
    val background by animateColorAsState(
        targetValue = if (selected) {
            SettingsColors.Lime.copy(alpha = 0.10f)
        } else {
            Color.White.copy(alpha = 0.035f)
        },
        animationSpec = tween(180),
        label = "pillBackground",
    )
    val border by animateColorAsState(
        targetValue = if (selected) SettingsColors.Lime.copy(alpha = 0.92f) else SettingsColors.Teal.copy(alpha = 0.24f),
        animationSpec = tween(180),
        label = "pillBorder",
    )
    Box(
        modifier = modifier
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
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .height(56.dp)
            .widthIn(min = 52.dp)
            .clip(shape)
            .background(background)
            .border(if (selected) 1.5.dp else 1.dp, border, shape)
            .padding(horizontal = 8.dp, vertical = 6.dp),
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
        verticalArrangement = Arrangement.spacedBy(8.dp),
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
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth(0.9f)
                .widthIn(max = 420.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0D2A21), Color(0xFF071A14)),
                    ),
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(SettingsColors.Teal.copy(alpha = 0.45f), SettingsColors.BorderSoft),
                    ),
                    shape = RoundedCornerShape(26.dp),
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
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                    ),
                    color = SettingsColors.Text,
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
                        tint = SettingsColors.TextMuted,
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
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(shape)
            .background(
                if (primary) {
                    Brush.horizontalGradient(listOf(SettingsColors.Lime, SettingsColors.Green))
                } else {
                    Brush.horizontalGradient(
                        listOf(Color.White.copy(alpha = 0.06f), Color.White.copy(alpha = 0.03f)),
                    )
                },
            )
            .border(
                1.dp,
                if (primary) Color.Transparent else SettingsColors.BorderSoft,
                shape,
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = if (primary) ForestNight else SettingsColors.Text,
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
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .background(if (selected) SettingsColors.Lime.copy(alpha = 0.08f) else Color.Transparent)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading?.invoke()
        if (leading != null) Spacer(modifier = Modifier.width(12.dp))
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
                    .background(SettingsColors.Lime),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = ForestNight,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}
