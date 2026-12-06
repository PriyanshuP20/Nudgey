package com.littlebridge.nudgey.feature.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.MarkEmailUnread
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.component.NudgeyAmbientField
import com.littlebridge.nudgey.core.designsystem.component.WideContentMaxWidth
import com.littlebridge.nudgey.core.designsystem.component.nudgeyFocusRing
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.theme.WarmAmber
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.domain.notification.NotificationDigestFrequency
import com.littlebridge.nudgey.core.notification.NotificationChannelStatus
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun NotificationPreferencesScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 0.dp,
    viewModel: NotificationPreferencesViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refresh()
    }
    val palette = nudgeyTheme().palette

    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(palette.backdropGradient)),
        )
        NudgeyAmbientField(modifier = Modifier.matchParentSize())
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = WideContentMaxWidth)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            NotificationPreferencesHeader(onBack = onBack)
            if (!state.loaded) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    com.littlebridge.nudgey.core.designsystem.component.loader.NudgeyCircularLoader(size = 36.dp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("notification_preferences_screen"),
                    contentPadding = PaddingValues(
                        start = NudgeySpacing.XLarge,
                        end = NudgeySpacing.XLarge,
                        top = NudgeySpacing.Small,
                        bottom = bottomContentPadding + NudgeySpacing.XXLarge,
                    ),
                    verticalArrangement = Arrangement.spacedBy(NudgeySpacing.Medium),
                ) {
                    item(key = "permission") {
                        PermissionCard(
                            state = state,
                            onRequest = viewModel::requestPermission,
                            onOpenSettings = viewModel::openSystemSettings,
                        )
                    }
                    item(key = "summaries-header") {
                        PreferencesSectionHeader(
                            title = stringResource(Res.string.notification_settings_summaries_title),
                            body = stringResource(Res.string.notification_settings_summaries_body),
                        )
                    }
                    item(key = "summaries") {
                        SummaryPreferencesCard(
                            state = state,
                            onDigestEnabledChange = viewModel::setDigestEnabled,
                            onFrequencyChange = viewModel::setDigestFrequency,
                            onIncludeRemindersChange = viewModel::setIncludeReminders,
                            onIncludeUpdatesChange = viewModel::setIncludeUpdates,
                            onIncludeTipsChange = viewModel::setIncludeTips,
                            onQuietHoursChange = viewModel::setQuietHoursEnabled,
                        )
                    }
                    item(key = "channels-header") {
                        PreferencesSectionHeader(
                            title = stringResource(Res.string.notification_settings_channels_title),
                            body = stringResource(Res.string.notification_settings_channels_body),
                        )
                    }
                    item(key = "channels") {
                        ChannelsCard(
                            channels = state.channels,
                            failed = state.channelsFailed,
                            onOpenChannel = viewModel::openChannelSettings,
                            onRetry = viewModel::refresh,
                        )
                    }
                    item(key = "preview-header") {
                        PreferencesSectionHeader(
                            title = stringResource(Res.string.notification_settings_preview_title),
                        )
                    }
                    item(key = "preview") {
                        NotificationPreviewCard(state = state)
                    }
                    item(key = "footnotes") {
                        Column(
                            modifier = Modifier.padding(top = NudgeySpacing.Small),
                            verticalArrangement = Arrangement.spacedBy(NudgeySpacing.XSmall),
                        ) {
                            Text(
                                text = stringResource(Res.string.notification_settings_focus_note),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textLow,
                            )
                            Text(
                                text = stringResource(Res.string.notification_settings_footnote),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textLow,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationPreferencesHeader(onBack: () -> Unit) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = NudgeySpacing.XLarge, vertical = NudgeySpacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(palette.glassTintTop.copy(alpha = 0.32f))
                .border(1.dp, palette.accent.copy(alpha = 0.24f), CircleShape)
                .nudgeyFocusRing(CircleShape)
                .clickable(role = Role.Button, onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = stringResource(Res.string.notification_settings_back),
                tint = palette.textHigh,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
        Text(
            text = stringResource(Res.string.notification_settings_title),
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = palette.textHigh,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PermissionCard(
    state: NotificationPreferencesUiState,
    onRequest: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val granted = state.permissionGranted
    val blocked = !granted && !state.canRequestPermission
    val title = when {
        granted -> stringResource(Res.string.notification_settings_permission_on)
        blocked -> stringResource(Res.string.notification_settings_permission_blocked)
        else -> stringResource(Res.string.notification_settings_permission_off)
    }
    val body = when {
        granted -> stringResource(Res.string.notification_settings_permission_on_body)
        blocked -> stringResource(Res.string.notification_settings_permission_blocked_body)
        else -> stringResource(Res.string.notification_settings_permission_off_body)
    }
    GlassCard(modifier = Modifier.testTag("notification_preferences_permission")) {
        Row(verticalAlignment = Alignment.Top) {
            IconTile(
                icon = if (granted) Icons.Outlined.NotificationsActive else Icons.Outlined.NotificationsOff,
                tint = if (granted) palette.success else palette.danger,
            )
            Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.notification_settings_permission_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textLow,
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textHigh,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMid,
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                PreferencesPillButton(
                    label = when {
                        granted -> stringResource(Res.string.notification_settings_open_system)
                        blocked -> stringResource(Res.string.notification_settings_open_system)
                        else -> stringResource(Res.string.notification_settings_enable)
                    },
                    onClick = if (granted || blocked) onOpenSettings else onRequest,
                    modifier = Modifier.testTag("notification_preferences_permission_action"),
                )
            }
        }
    }
}

@Composable
private fun SummaryPreferencesCard(
    state: NotificationPreferencesUiState,
    onDigestEnabledChange: (Boolean) -> Unit,
    onFrequencyChange: (NotificationDigestFrequency) -> Unit,
    onIncludeRemindersChange: (Boolean) -> Unit,
    onIncludeUpdatesChange: (Boolean) -> Unit,
    onIncludeTipsChange: (Boolean) -> Unit,
    onQuietHoursChange: (Boolean) -> Unit,
) {
    val palette = nudgeyTheme().palette
    val digest = state.digest
    GlassCard {
        PreferencesToggleRow(
            title = stringResource(Res.string.notification_settings_digest_toggle),
            body = stringResource(Res.string.notification_settings_digest_toggle_body),
            checked = digest.enabled,
            onCheckedChange = onDigestEnabledChange,
            modifier = Modifier.testTag("notification_preferences_digest"),
        )
        if (!digest.enabled) {
            Spacer(modifier = Modifier.height(NudgeySpacing.XSmall))
            Text(
                text = stringResource(Res.string.notification_settings_digest_off_hint),
                style = MaterialTheme.typography.labelSmall,
                color = palette.textLow,
            )
        }
        if (digest.enabled) {
            PreferencesDivider()
            Text(
                text = stringResource(Res.string.notification_settings_frequency),
                modifier = Modifier.padding(top = NudgeySpacing.Medium),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = palette.textMid,
            )
            Row(
                modifier = Modifier
                    .padding(top = NudgeySpacing.XSmall)
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
            ) {
                FrequencyPill(
                    label = stringResource(Res.string.notification_settings_frequency_daily),
                    selected = digest.frequency == NotificationDigestFrequency.DAILY,
                    onClick = { onFrequencyChange(NotificationDigestFrequency.DAILY) },
                    testTag = "notification_preferences_frequency_daily",
                )
                FrequencyPill(
                    label = stringResource(Res.string.notification_settings_frequency_weekly),
                    selected = digest.frequency == NotificationDigestFrequency.WEEKLY,
                    onClick = { onFrequencyChange(NotificationDigestFrequency.WEEKLY) },
                    testTag = "notification_preferences_frequency_weekly",
                )
            }
            PreferencesDivider()
            Text(
                text = stringResource(Res.string.notification_settings_include_title),
                modifier = Modifier.padding(top = NudgeySpacing.Medium),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = palette.textMid,
            )
            PreferencesToggleRow(
                title = stringResource(Res.string.notification_settings_include_reminders),
                body = stringResource(Res.string.notification_settings_include_reminders_body),
                checked = digest.includeReminders,
                onCheckedChange = onIncludeRemindersChange,
                leading = { IconTile(Icons.Outlined.NotificationsActive, palette.accentInk) },
                modifier = Modifier.testTag("notification_preferences_include_reminders"),
            )
            PreferencesToggleRow(
                title = stringResource(Res.string.notification_settings_include_updates),
                body = stringResource(Res.string.notification_settings_include_updates_body),
                checked = digest.includeUpdates,
                onCheckedChange = onIncludeUpdatesChange,
                leading = { IconTile(Icons.Outlined.BarChart, WarmAmber) },
                modifier = Modifier.testTag("notification_preferences_include_updates"),
            )
            PreferencesToggleRow(
                title = stringResource(Res.string.notification_settings_include_tips),
                body = stringResource(Res.string.notification_settings_include_tips_body),
                checked = digest.includeTips,
                onCheckedChange = onIncludeTipsChange,
                leading = { IconTile(Icons.Outlined.Lightbulb, palette.success) },
                modifier = Modifier.testTag("notification_preferences_include_tips"),
            )
            PreferencesDivider()
            PreferencesToggleRow(
                title = stringResource(Res.string.notification_settings_quiet_hours),
                body = stringResource(Res.string.notification_settings_quiet_hours_body),
                checked = state.quietHoursEnabled,
                onCheckedChange = onQuietHoursChange,
                leading = { IconTile(Icons.Outlined.Schedule, palette.accentInk) },
                modifier = Modifier.testTag("notification_preferences_quiet_hours"),
            )
        }
    }
}

@Composable
private fun ChannelsCard(
    channels: List<NotificationChannelStatus>,
    failed: Boolean,
    onOpenChannel: (String) -> Unit,
    onRetry: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    GlassCard {
        if (failed) {
            Text(
                text = stringResource(Res.string.notification_settings_channels_error),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMid,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
            PreferencesPillButton(
                label = stringResource(Res.string.notification_settings_retry),
                onClick = onRetry,
            )
            return@GlassCard
        }
        if (channels.isEmpty()) {
            Text(
                text = stringResource(Res.string.notification_settings_channels_empty),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMid,
            )
            return@GlassCard
        }
        channels.forEachIndexed { index, channel ->
            if (index > 0) PreferencesDivider()
            val openLabel = stringResource(
                Res.string.notification_settings_open_channel,
                channel.name,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .nudgeyFocusRing(RoundedCornerShape(NudgeyRadius.Medium))
                    .clickable(
                        role = Role.Button,
                        onClickLabel = openLabel,
                    ) { onOpenChannel(channel.id) }
                    .testTag("notification_preferences_channel_${channel.id}")
                    .padding(vertical = NudgeySpacing.XSmall),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = channel.name,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.textHigh,
                    )
                    Text(
                        text = stringResource(
                            if (channel.enabled) {
                                Res.string.notification_settings_channel_on
                            } else {
                                Res.string.notification_settings_channel_off
                            },
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (channel.enabled) palette.success else palette.danger,
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = palette.textLow,
                )
            }
        }
    }
}

@Composable
private fun NotificationPreviewCard(state: NotificationPreferencesUiState) {
    val palette = nudgeyTheme().palette
    val digest = state.digest
    val body = when {
        !digest.enabled -> stringResource(Res.string.notification_settings_preview_paused)
        state.includedCategoryCount == 0 -> stringResource(Res.string.notification_settings_preview_empty)
        else -> {
            val includes = buildList {
                if (digest.includeReminders) {
                    add(stringResource(Res.string.notification_settings_include_reminders))
                }
                if (digest.includeUpdates) {
                    add(stringResource(Res.string.notification_settings_include_updates))
                }
                if (digest.includeTips) {
                    add(stringResource(Res.string.notification_settings_include_tips))
                }
            }.joinToString(" • ")
            stringResource(Res.string.notification_settings_preview_includes, includes)
        }
    }
    GlassCard(modifier = Modifier.testTag("notification_preferences_preview")) {
        Row(verticalAlignment = Alignment.Top) {
            IconTile(icon = Icons.Outlined.MarkEmailUnread, tint = palette.accentInk)
            Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(Res.string.notification_settings_preview_notification_title),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.textHigh,
                    )
                    Text(
                        text = stringResource(Res.string.notifications_just_now),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textLow,
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMid,
                )
            }
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
        Text(
            text = stringResource(Res.string.notification_settings_preview_note),
            style = MaterialTheme.typography.labelSmall,
            color = palette.textLow,
        )
    }
}

@Composable
private fun PreferencesSectionHeader(title: String, body: String? = null) {
    val palette = nudgeyTheme().palette
    Column(modifier = Modifier.padding(top = NudgeySpacing.Small)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = palette.textHigh,
        )
        if (body != null) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMid,
            )
        }
    }
}

@Composable
private fun PreferencesToggleRow(
    title: String,
    body: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .nudgeyFocusRing(RoundedCornerShape(NudgeyRadius.Medium))
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .padding(vertical = NudgeySpacing.XSmall),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading?.let {
            it()
            Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = palette.textHigh,
            )
            Text(
                text = body,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textMid,
            )
        }
        Spacer(modifier = Modifier.width(NudgeySpacing.Small))
        Switch(
            checked = checked,
            onCheckedChange = null,
        )
    }
}

@Composable
private fun FrequencyPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val palette = nudgeyTheme().palette
    val shape = NudgeyRadius.PillShape
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(if (selected) palette.accent else palette.glassTintTop.copy(alpha = 0.42f), shape)
            .border(
                1.dp,
                if (selected) palette.accent else palette.accent.copy(alpha = 0.24f),
                shape,
            )
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .nudgeyFocusRing(shape)
            .testTag(testTag)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = if (selected) palette.onAccent else palette.textMid,
        )
    }
}

@Composable
private fun PreferencesPillButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(NudgeyRadius.PillShape)
            .background(palette.accent)
            .clickable(role = Role.Button, onClick = onClick)
            .nudgeyFocusRing(NudgeyRadius.PillShape)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = palette.onAccent,
        )
    }
}

@Composable
private fun PreferencesDivider() {
    val palette = nudgeyTheme().palette
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = NudgeySpacing.Small)
            .height(1.dp)
            .background(palette.glassBorderTop.copy(alpha = 0.18f)),
    )
}

@Composable
private fun IconTile(icon: ImageVector, tint: Color) {
    val palette = nudgeyTheme().palette
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(palette.accent.copy(alpha = 0.11f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val palette = nudgeyTheme().palette
    Column(
        modifier = modifier
            .fillMaxWidth()
            .nudgeyStaticGlass(
                shape = RoundedCornerShape(NudgeyRadius.Large),
                tintTop = palette.glassTintTop.copy(alpha = 0.82f),
                tintBottom = palette.glassTintBottom.copy(alpha = 0.78f),
                borderBrush = Brush.verticalGradient(
                    listOf(
                        palette.glassBorderTop.copy(alpha = 0.16f),
                        palette.accent.copy(alpha = 0.22f),
                    ),
                ),
                shadowRadius = 10.dp,
                sheenAlpha = palette.glassSheen.alpha,
            )
            .padding(NudgeySpacing.Large),
    ) {
        content()
    }
}
