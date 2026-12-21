package com.littlebridge.nudgey.feature.settings

import com.littlebridge.nudgey.core.designsystem.theme.nudgeySemanticColors

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themeMotif
import com.littlebridge.nudgey.core.designsystem.theme.themePainter
import com.littlebridge.nudgey.core.domain.focus.FocusPreferences
import com.littlebridge.nudgey.core.domain.focus.FocusPreset
import com.littlebridge.nudgey.core.domain.focus.FocusSound
import com.littlebridge.nudgey.feature.settings.resources.Res as SettingsRes
import com.littlebridge.nudgey.feature.settings.resources.focus_settings_hero_leaves
import com.littlebridge.nudgey.localization.*
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.littlebridge.nudgey.core.designsystem.NudgeyArtSize
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

@Composable
fun FocusModeSettingsScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    viewModel: FocusSettingsViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = nudgeyTheme().palette
    val isOcean = nudgeyTheme().id.isOcean
    val minutesUnit = stringResource(Res.string.focus_settings_min)
    val sessionSingular = pluralStringResource(Res.plurals.focus_settings_sessions_label, 1)
    val sessionPlural = pluralStringResource(Res.plurals.focus_settings_sessions_label, 2)
    fun sessionUnit(count: Int): String = if (count == 1) sessionSingular else sessionPlural
    val customSessionTitle = stringResource(Res.string.focus_settings_custom_session_title)
    val customBreakTitle = stringResource(Res.string.focus_settings_custom_break_title)
    val customIntervalTitle = stringResource(Res.string.focus_settings_custom_interval_title)
    val minutesUnitFor: (Int) -> String = { minutesUnit }
    var customEditor by remember { mutableStateOf<CustomEditor?>(null) }
    var permissionDialog by remember { mutableStateOf<FocusSettingsPermission?>(null) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshPermissionState()
    }

    SettingsPage(modifier = modifier) {
        FocusSettingsHero(onBack = onBack)
        Column(modifier = Modifier.padding(horizontal = NudgeySpacing.XLarge)) {
            Spacer(modifier = Modifier.height(NudgeySpacing.XSmall))
            FocusPresetSettingsCard(
                selected = state.preset,
                onSelect = viewModel::setPreset,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
            if (isOcean) {
                DurationCard(
                    icon = Icons.Outlined.Timer,
                    title = stringResource(Res.string.focus_settings_default_duration),
                    subtitle = stringResource(Res.string.focus_settings_default_duration_desc),
                    value = state.defaultDurationMinutes,
                    options = listOf(15, 25, 45, 60),
                    unit = { stringResource(Res.string.focus_settings_min) },
                    onSelect = viewModel::setDefaultDuration,
                    onCustom = {
                        customEditor = CustomEditor(
                            title = customSessionTitle,
                            value = state.defaultDurationMinutes,
                            min = FocusPreferences.MIN_DURATION_MINUTES,
                            max = FocusPreferences.MAX_DURATION_MINUTES,
                            unit = minutesUnitFor,
                            onSave = viewModel::setDefaultDuration,
                        )
                    },
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                DurationCard(
                    icon = Icons.Outlined.LocalCafe,
                    title = stringResource(Res.string.focus_settings_short_break),
                    subtitle = stringResource(Res.string.focus_settings_short_break_desc),
                    value = state.shortBreakMinutes,
                    options = listOf(5, 10, 15),
                    unit = { stringResource(Res.string.focus_settings_min) },
                    onSelect = viewModel::setShortBreak,
                    onCustom = {
                        customEditor = CustomEditor(
                            title = customBreakTitle,
                            value = state.shortBreakMinutes,
                            min = FocusPreferences.MIN_SHORT_BREAK_MINUTES,
                            max = FocusPreferences.MAX_SHORT_BREAK_MINUTES,
                            unit = minutesUnitFor,
                            onSave = viewModel::setShortBreak,
                        )
                    },
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                DurationCard(
                    icon = Icons.Outlined.Layers,
                    title = stringResource(Res.string.focus_settings_long_break),
                    subtitle = stringResource(Res.string.focus_settings_long_break_desc),
                    value = state.longBreakIntervalSessions,
                    options = listOf(2, 3, 4),
                    unit = { count ->
                        pluralStringResource(Res.plurals.focus_settings_sessions_label, count)
                    },
                    onSelect = viewModel::setLongBreakInterval,
                    onCustom = {
                        customEditor = CustomEditor(
                            title = customIntervalTitle,
                            value = state.longBreakIntervalSessions,
                            min = FocusPreferences.MIN_LONG_BREAK_INTERVAL,
                            max = FocusPreferences.MAX_LONG_BREAK_INTERVAL,
                            unit = { count -> sessionUnit(count) },
                            onSave = viewModel::setLongBreakInterval,
                        )
                    },
                )
            } else {
                GlassSection {
                    DurationSelector(
                        title = stringResource(Res.string.focus_settings_default_duration),
                        subtitle = stringResource(Res.string.focus_settings_default_duration_desc),
                        value = state.defaultDurationMinutes,
                        options = listOf(15, 25, 45, 60),
                        unit = { stringResource(Res.string.focus_settings_min) },
                        onSelect = viewModel::setDefaultDuration,
                        onCustom = {
                            customEditor = CustomEditor(
                                title = customSessionTitle,
                                value = state.defaultDurationMinutes,
                                min = FocusPreferences.MIN_DURATION_MINUTES,
                                max = FocusPreferences.MAX_DURATION_MINUTES,
                                unit = minutesUnitFor,
                                onSave = viewModel::setDefaultDuration,
                            )
                        },
                    )
                    SettingsDivider(startPadding = 18.dp)
                    DurationSelector(
                        title = stringResource(Res.string.focus_settings_short_break),
                        subtitle = stringResource(Res.string.focus_settings_short_break_desc),
                        value = state.shortBreakMinutes,
                        options = listOf(5, 10, 15),
                        unit = { stringResource(Res.string.focus_settings_min) },
                        onSelect = viewModel::setShortBreak,
                        onCustom = {
                            customEditor = CustomEditor(
                                title = customBreakTitle,
                                value = state.shortBreakMinutes,
                                min = FocusPreferences.MIN_SHORT_BREAK_MINUTES,
                                max = FocusPreferences.MAX_SHORT_BREAK_MINUTES,
                                unit = minutesUnitFor,
                                onSave = viewModel::setShortBreak,
                            )
                        },
                    )
                    SettingsDivider(startPadding = 18.dp)
                    DurationSelector(
                        title = stringResource(Res.string.focus_settings_long_break),
                        subtitle = stringResource(Res.string.focus_settings_long_break_desc),
                        value = state.longBreakIntervalSessions,
                        options = listOf(2, 3, 4),
                        unit = { count ->
                            pluralStringResource(Res.plurals.focus_settings_sessions_label, count)
                        },
                        onSelect = viewModel::setLongBreakInterval,
                        onCustom = {
                            customEditor = CustomEditor(
                                title = customIntervalTitle,
                                value = state.longBreakIntervalSessions,
                                min = FocusPreferences.MIN_LONG_BREAK_INTERVAL,
                                max = FocusPreferences.MAX_LONG_BREAK_INTERVAL,
                                unit = { count -> sessionUnit(count) },
                                onSave = viewModel::setLongBreakInterval,
                            )
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(NudgeySpacing.Large))
            FocusSoundSection(
                sound = state.focusSound,
                volume = state.focusSoundVolume,
                onSelect = viewModel::setFocusSound,
                onVolumeChange = viewModel::setFocusSoundVolume,
            )

            Spacer(modifier = Modifier.height(NudgeySpacing.Large))
            GlassSection {
                SettingsToggleRow(
                    title = stringResource(Res.string.focus_block_notifications),
                    subtitle = stringResource(Res.string.focus_settings_block_notifications_desc),
                    checked = state.blockNotifications,
                    onCheckedChange = { enabled ->
                        if (enabled && !state.silenceAccessGranted) {
                            permissionDialog = FocusSettingsPermission.Silence
                        } else {
                            viewModel.setBlockNotifications(enabled)
                        }
                    },
                    leading = {
                        SettingsIconTile(
                            icon = Icons.Outlined.NotificationsActive,
                            tint = nudgeySemanticColors().lime,
                            container = palette.accent.copy(alpha = 0.14f),
                            size = 40.dp,
                            iconSize = 20.dp,
                        )
                    },
                    modifier = Modifier.testTag("focus_settings_block_notifications"),
                )
                SettingsDivider(startPadding = 70.dp)
                SettingsToggleRow(
                    title = stringResource(Res.string.focus_keep_in_focus),
                    subtitle = stringResource(Res.string.focus_settings_keep_in_focus_desc),
                    checked = state.keepMeInFocus,
                    onCheckedChange = { enabled ->
                        if (enabled && !state.notificationsPermissionGranted) {
                            permissionDialog = FocusSettingsPermission.Notifications
                        } else {
                            viewModel.setKeepMeInFocus(enabled)
                        }
                    },
                    leading = {
                        SettingsIconTile(
                            icon = Icons.Outlined.CenterFocusStrong,
                            tint = nudgeySemanticColors().gold,
                            container = palette.accent.copy(alpha = 0.14f),
                            size = 40.dp,
                            iconSize = 20.dp,
                        )
                    },
                    modifier = Modifier.testTag("focus_settings_keep_in_focus"),
                )
            }

            Spacer(modifier = Modifier.height(NudgeySpacing.Large))
            GlassSection {
                SettingsToggleRow(
                    title = stringResource(Res.string.focus_settings_auto_break),
                    subtitle = stringResource(Res.string.focus_settings_auto_break_desc),
                    checked = state.autoStartBreak,
                    onCheckedChange = viewModel::setAutoStartBreak,
                    leading = {
                        SettingsIconTile(
                            icon = Icons.Outlined.LocalCafe,
                            tint = nudgeySemanticColors().lime,
                            container = palette.accent.copy(alpha = 0.14f),
                            size = 40.dp,
                            iconSize = 20.dp,
                        )
                    },
                )
                SettingsDivider(startPadding = 70.dp)
                SettingsToggleRow(
                    title = stringResource(Res.string.focus_settings_ambient),
                    subtitle = stringResource(nudgeyTheme().copy.ambientDescription),
                    checked = state.ambientAnimation,
                    onCheckedChange = viewModel::setAmbientAnimation,
                    leading = {
                        SettingsIconTile(
                            icon = themeMotif(Icons.Outlined.Eco, Icons.Outlined.Waves),
                            tint = nudgeySemanticColors().lime,
                            container = palette.accent.copy(alpha = 0.14f),
                            size = 40.dp,
                            iconSize = 20.dp,
                        )
                    },
                )
                SettingsDivider(startPadding = 70.dp)
                SettingsToggleRow(
                    title = stringResource(Res.string.focus_settings_screen_awake),
                    subtitle = stringResource(Res.string.focus_settings_screen_awake_desc),
                    checked = state.screenStayAwake,
                    onCheckedChange = viewModel::setScreenStayAwake,
                    leading = {
                        SettingsIconTile(
                            icon = Icons.Outlined.WbSunny,
                            tint = nudgeySemanticColors().gold,
                            container = palette.accent.copy(alpha = 0.14f),
                            size = 40.dp,
                            iconSize = 20.dp,
                        )
                    },
                )
            }

            Spacer(modifier = Modifier.height(NudgeySpacing.Large))
            FocusAboutCard()

            Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
        }
    }

    customEditor?.let { editor ->
        CustomNumberDialog(
            editor = editor,
            onDismiss = { customEditor = null },
            onSave = { value ->
                editor.onSave(value)
                customEditor = null
            },
        )
    }

    permissionDialog?.let { prompt ->
        val titleRes = when (prompt) {
            FocusSettingsPermission.Silence -> Res.string.focus_silence_permission_title
            FocusSettingsPermission.Notifications -> Res.string.focus_notifications_permission_title
        }
        val bodyRes = when (prompt) {
            FocusSettingsPermission.Silence -> Res.string.focus_silence_permission_body
            FocusSettingsPermission.Notifications -> Res.string.focus_notifications_permission_body
        }
        NudgeySettingsDialog(
            title = stringResource(titleRes),
            onDismiss = { permissionDialog = null },
        ) {
            SettingsDialogBody(stringResource(bodyRes))
            Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
            SettingsDialogAction(
                label = stringResource(Res.string.focus_open_settings),
                onClick = {
                    when (prompt) {
                        FocusSettingsPermission.Silence -> viewModel.openNotificationSilenceSettings()
                        FocusSettingsPermission.Notifications -> viewModel.openNotificationSettings()
                    }
                    permissionDialog = null
                },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            SettingsDialogAction(
                label = stringResource(Res.string.focus_not_now),
                onClick = { permissionDialog = null },
                modifier = Modifier.fillMaxWidth(),
                primary = false,
            )
        }
    }

}

private enum class FocusSettingsPermission { Silence, Notifications }

@Composable
private fun FocusSoundSection(
    sound: FocusSound,
    volume: Int,
    onSelect: (FocusSound) -> Unit,
    onVolumeChange: (Int) -> Unit,
) {
    var showDialog by remember { mutableStateOf(false) }
    val palette = nudgeyTheme().palette
    val suggested = suggestedFocusSoundFor(nudgeyTheme().id)
    GlassSection {
        SettingsRow(
            title = stringResource(Res.string.focus_settings_sound),
            subtitle = stringResource(Res.string.focus_settings_sound_desc),
            onClick = { showDialog = true },
            modifier = Modifier.testTag("focus_sound_row"),
            leading = {
                SettingsIconTile(
                    icon = Icons.Outlined.MusicNote,
                    tint = palette.accentInk,
                    container = palette.accent.copy(alpha = 0.14f),
                    size = 40.dp,
                    iconSize = 20.dp,
                )
            },
            trailing = {
                Text(
                    text = focusSoundLabel(sound),
                    style = MaterialTheme.typography.bodySmall,
                    color = nudgeySemanticColors().textMuted,
                )
                SettingsChevron()
            },
        )
        if (sound.hasAudioTrack) {
            SettingsDivider(startPadding = 70.dp)
            Column(modifier = Modifier.padding(horizontal = NudgeySpacing.Large, vertical = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(Res.string.focus_settings_sound_volume),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = nudgeySemanticColors().text,
                    )
                    Text(
                        text = stringResource(Res.string.focus_settings_sound_percent, volume),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.accentInk,
                    )
                }
                Slider(
                    value = volume.toFloat() / 100f,
                    onValueChange = { onVolumeChange((it * 100f).roundToInt()) },
                    valueRange = 0f..1f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp)
                        .testTag("focus_sound_volume"),
                )
                Text(
                    text = stringResource(Res.string.focus_settings_sound_media_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = nudgeySemanticColors().textMuted,
                )
            }
        } else if (sound == FocusSound.VIBRATION) {
            SettingsDivider(startPadding = 70.dp)
            Text(
                text = stringResource(Res.string.focus_settings_sound_vibration_note),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("focus_sound_vibration_note")
                    .padding(horizontal = NudgeySpacing.Large, vertical = NudgeySpacing.Medium),
                style = MaterialTheme.typography.bodySmall,
                color = nudgeySemanticColors().textMuted,
            )
        }
    }
    if (showDialog) {
        NudgeySettingsDialog(
            title = stringResource(Res.string.focus_settings_sound_dialog_title),
            onDismiss = { showDialog = false },
        ) {
            FocusSound.entries.forEach { option ->
                FocusSoundOptionRow(
                    label = focusSoundLabel(option),
                    subtitle = when {
                        option == FocusSound.VIBRATION ->
                            stringResource(Res.string.focus_settings_sound_vibration_note)
                        option == suggested ->
                            stringResource(Res.string.focus_settings_sound_suggested)
                        else -> null
                    },
                    selected = option == sound,
                    modifier = Modifier.testTag("focus_sound_${option.name.lowercase()}"),
                    onClick = {
                        onSelect(option)
                        showDialog = false
                    },
                )
            }
        }
    }
}

@Composable
private fun FocusSoundOptionRow(
    label: String,
    subtitle: String? = null,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(NudgeyRadius.Medium))
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = NudgeySpacing.Medium, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = nudgeySemanticColors().text,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    modifier = Modifier.padding(top = 1.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = nudgeySemanticColors().textMuted,
                )
            }
        }
        if (selected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = palette.accentInk,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun focusSoundLabel(sound: FocusSound): String = when (sound) {
    FocusSound.FOREST -> stringResource(Res.string.focus_settings_sound_forest)
    FocusSound.RAIN -> stringResource(Res.string.focus_settings_sound_rain)
    FocusSound.OCEAN -> stringResource(Res.string.focus_settings_sound_ocean)
    FocusSound.EMBERS -> stringResource(Res.string.focus_settings_sound_embers)
    FocusSound.MUSIC -> stringResource(Res.string.focus_settings_sound_music)
    FocusSound.TICK_TOCK -> stringResource(Res.string.focus_settings_sound_tick_tock)
    FocusSound.WHITE_NOISE -> stringResource(Res.string.focus_settings_sound_white_noise)
    FocusSound.VIBRATION -> stringResource(Res.string.focus_settings_sound_vibration)
    FocusSound.NONE -> stringResource(Res.string.focus_settings_sound_none)
}

private data class CustomEditor(
    val title: String,
    val value: Int,
    val min: Int,
    val max: Int,
    val unit: (Int) -> String,
    val onSave: (Int) -> Unit,
)

/**
 * Softly feathers the edges of the Ocean turtle artwork so its rectangular
 * illustration bounds never show as a seam against the header gradient.
 */
private fun Modifier.featheredEdges(): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color.Black, Color.Black, Color.Transparent),
                center = Offset(size.width * 0.5f, size.height * 0.48f),
                radius = maxOf(size.width, size.height) * 0.62f,
            ),
            blendMode = BlendMode.DstIn,
        )
    }

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FocusPresetSettingsCard(
    selected: FocusPreset,
    onSelect: (FocusPreset) -> Unit,
) {
    val palette = nudgeyTheme().palette
    GlassSection {
        Column(modifier = Modifier.padding(NudgeySpacing.Large)) {
            Text(
                text = stringResource(Res.string.focus_preset_title),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = nudgeySemanticColors().text,
            )
            Text(
                text = stringResource(Res.string.focus_preset_subtitle),
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.bodySmall,
                color = nudgeySemanticColors().textMuted,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
                verticalArrangement = Arrangement.spacedBy(NudgeySpacing.XSmall),
            ) {
                FocusPreset.entries.forEach { preset ->
                    val active = preset == selected
                    val shape = NudgeyRadius.PillShape
                    Row(
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .clip(shape)
                            .background(
                                if (active) palette.accent.copy(alpha = 0.16f)
                                else nudgeySemanticColors().glassSoft.copy(alpha = 0.24f),
                            )
                            .border(
                                1.dp,
                                if (active) palette.accent.copy(alpha = 0.55f)
                                else nudgeySemanticColors().borderSoft,
                                shape,
                            )
                            .selectable(
                                selected = active,
                                role = Role.RadioButton,
                                onClick = { onSelect(preset) },
                            )
                            .testTag("focus_preset_${preset.name.lowercase()}")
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
                            color = if (active) nudgeySemanticColors().text else nudgeySemanticColors().textMuted,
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
                                color = nudgeySemanticColors().textFaint,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FocusSettingsHero(onBack: () -> Unit) {
    val theme = nudgeyTheme()
    val isOcean = theme.id.isOcean
    val palette = theme.palette
    val title = stringResource(Res.string.focus_settings_title)
    val split = title.lastIndexOf(' ')
    val titleFirst = if (split > 0) title.substring(0, split) else title
    val titleAccent = if (split > 0) title.substring(split) else ""
    val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
    val heroHeight = (202f + (fontScale.coerceIn(1f, 2f) - 1f) * 90f).dp
    Box(modifier = Modifier.fillMaxWidth().height(heroHeight)) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(250.dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            (if (isOcean) palette.accent else nudgeySemanticColors().lime).copy(alpha = 0.20f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
        Image(
            painter = themePainter(ThemeAssetSlot.FOCUS_HERO_LEAVES, SettingsRes.drawable.focus_settings_hero_leaves),
            contentDescription = null,
            contentScale = if (isOcean) ContentScale.Fit else ContentScale.Crop,
            alignment = Alignment.TopEnd,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .width(NudgeyArtSize.Hero)
                .height(196.dp)
                .then(if (isOcean) Modifier.featheredEdges() else Modifier),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            nudgeySemanticColors().background.copy(alpha = 0.72f),
                            nudgeySemanticColors().background.copy(alpha = 0.30f),
                            nudgeySemanticColors().background.copy(alpha = 0.96f),
                        ),
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to nudgeySemanticColors().background.copy(alpha = 0.50f),
                        0.65f to Color.Transparent,
                    ),
                ),
        )
        SettingsHeroBackButton(
            onClick = onBack,
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = NudgeySpacing.XLarge, top = 10.dp)
                .align(Alignment.TopStart),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = NudgeySpacing.XXLarge, end = NudgeySpacing.XXLarge, bottom = NudgeySpacing.XLarge),
        ) {
            if (isOcean) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(palette.accent.copy(alpha = 0.14f))
                            .border(1.dp, palette.accent.copy(alpha = 0.38f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.TrackChanges,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
                    Text(
                        text = buildAnnotatedString {
                            append(titleFirst)
                            withStyle(SpanStyle(color = palette.accent)) { append(titleAccent) }
                        },
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 34.sp,
                            lineHeight = 40.sp,
                        ),
                        color = nudgeySemanticColors().text,
                    )
                }
            } else {
                Text(
                    text = title,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 34.sp,
                        lineHeight = 40.sp,
                    ),
                    color = nudgeySemanticColors().text,
                )
            }
            Text(
                text = stringResource(Res.string.focus_settings_subtitle),
                modifier = Modifier.padding(top = NudgeySpacing.XSmall),
                style = MaterialTheme.typography.bodyMedium,
                color = nudgeySemanticColors().textMuted,
            )
        }
    }
}

@Composable
private fun DurationCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    value: Int,
    options: List<Int>,
    unit: @Composable (Int) -> String,
    onSelect: (Int) -> Unit,
    onCustom: () -> Unit,
) {
    GlassSection {
        DurationSelector(
            icon = icon,
            title = title,
            subtitle = subtitle,
            value = value,
            options = options,
            unit = unit,
            onSelect = onSelect,
            onCustom = onCustom,
        )
    }
}

@Composable
private fun DurationSelector(
    title: String,
    subtitle: String,
    value: Int,
    options: List<Int>,
    unit: @Composable (Int) -> String,
    onSelect: (Int) -> Unit,
    onCustom: () -> Unit,
    icon: ImageVector? = null,
) {
    val isCustom = value !in options
    val palette = nudgeyTheme().palette
    Column(modifier = Modifier.padding(horizontal = NudgeySpacing.Large, vertical = NudgeySpacing.Large)) {
        Row(verticalAlignment = Alignment.Top) {
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(palette.accent.copy(alpha = 0.14f))
                        .border(1.dp, palette.accent.copy(alpha = 0.32f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(21.dp),
                    )
                }
                Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 16.sp,
                        lineHeight = 21.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = nudgeySemanticColors().text,
                )
                Text(
                    text = subtitle,
                    modifier = Modifier.padding(top = 3.dp),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 17.sp),
                    color = nudgeySemanticColors().textMuted,
                )
            }
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
        SelectionPillRow {
            options.forEach { option ->
                SelectionPill(
                    value = option.toString(),
                    unit = unit(option),
                    selected = value == option,
                    onClick = { onSelect(option) },
                )
            }
            CustomPill(
                selected = isCustom,
                customValue = value,
                customUnit = unit(value),
                onClick = onCustom,
            )
        }
    }
}

@Composable
private fun CustomPill(
    selected: Boolean,
    customValue: Int,
    customUnit: String,
    onClick: () -> Unit,
) {
    val shape = SettingsPillShape
    val palette = nudgeyTheme().palette
    val backdrop = LocalSettingsGlassBackdrop.current
    val surfaceModifier = if (backdrop != null) {
        Modifier.settingsGlassPill(
            backdrop = backdrop,
            tintTop = if (selected) {
                palette.accent.copy(alpha = 0.18f)
            } else {
                palette.glassBorderTop.copy(alpha = 0.05f)
            },
            tintBottom = if (selected) {
                palette.accent.copy(alpha = 0.10f)
            } else {
                palette.glassBorderBottom.copy(alpha = 0.025f)
            },
            selected = selected,
        )
    } else {
        Modifier
            .clip(shape)
            .background(
                if (selected) palette.accent.copy(alpha = 0.10f) else palette.glassBorderTop.copy(alpha = 0.035f),
            )
    }
    Row(
        modifier = Modifier
            .height(56.dp)
            .widthIn(min = 82.dp)
            .then(surfaceModifier)
            .border(
                if (selected) 1.5.dp else 1.dp,
                if (selected) nudgeySemanticColors().lime else nudgeySemanticColors().teal.copy(alpha = 0.24f),
                shape,
            )
            .selectablePill(selected = selected, onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Column(verticalArrangement = Arrangement.Center) {
            Text(
                text = stringResource(Res.string.focus_settings_custom),
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                color = if (selected) nudgeySemanticColors().lime else nudgeySemanticColors().textMuted,
                maxLines = 1,
            )
            if (selected) {
                Text(
                    text = "$customValue $customUnit",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 12.sp),
                    color = nudgeySemanticColors().lime.copy(alpha = 0.85f),
                    maxLines = 1,
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = if (selected) nudgeySemanticColors().lime else nudgeySemanticColors().textFaint,
            modifier = Modifier.size(16.dp),
        )
    }
}

private fun Modifier.selectablePill(selected: Boolean, onClick: () -> Unit): Modifier =
    this.then(Modifier.selectable(selected = selected, role = Role.RadioButton, onClick = onClick))

@Composable
private fun FocusAboutCard() {
    val palette = nudgeyTheme().palette
    GlassSection {
        Row(
            modifier = Modifier.padding(NudgeySpacing.Large),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(palette.accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = nudgeySemanticColors().blue,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.padding(start = NudgeySpacing.Medium)) {
                Text(
                    text = stringResource(Res.string.focus_settings_about_title),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = nudgeySemanticColors().text,
                )
                Text(
                    text = stringResource(Res.string.focus_settings_about_body),
                    modifier = Modifier.padding(top = 3.dp),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 18.sp),
                    color = nudgeySemanticColors().textMuted,
                )
            }
        }
    }
}

@Composable
private fun CustomNumberDialog(
    editor: CustomEditor,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit,
) {
    var value by rememberSaveable(editor) { mutableStateOf(editor.value) }
    val decreaseLabel = stringResource(Res.string.focus_settings_decrease)
    val increaseLabel = stringResource(Res.string.focus_settings_increase)
    NudgeySettingsDialog(title = editor.title, onDismiss = onDismiss) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StepperButton(
                icon = Icons.Outlined.Remove,
                contentDescription = decreaseLabel,
                enabled = value > editor.min,
                onClick = { if (value > editor.min) value -= 1 },
            )
            Column(
                modifier = Modifier.width(116.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = value.toString(),
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 38.sp,
                    ),
                    color = nudgeySemanticColors().text,
                )
                Text(
                    text = editor.unit(value),
                    style = MaterialTheme.typography.labelMedium,
                    color = nudgeySemanticColors().textMuted,
                )
            }
            StepperButton(
                icon = Icons.Outlined.Add,
                contentDescription = increaseLabel,
                enabled = value < editor.max,
                onClick = { if (value < editor.max) value += 1 },
            )
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
        SettingsDialogAction(
            label = stringResource(Res.string.settings_save),
            onClick = { onSave(value) },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        SettingsDialogAction(
            label = stringResource(Res.string.settings_cancel),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
            primary = false,
        )
    }
}

@Composable
private fun StepperButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val backdrop = LocalSettingsGlassBackdrop.current
    val palette = nudgeyTheme().palette
    val surfaceModifier = if (backdrop != null) {
        Modifier.settingsGlassCircle(
            backdrop = backdrop,
            tintTop = palette.glassBorderTop.copy(alpha = if (enabled) 0.09f else 0.035f),
            tintBottom = palette.glassBorderBottom.copy(alpha = if (enabled) 0.045f else 0.02f),
        )
    } else {
        Modifier
            .clip(CircleShape)
            .background(palette.glassBorderTop.copy(alpha = if (enabled) 0.065f else 0.025f))
    }
    Box(
        modifier = Modifier
            .size(48.dp)
            .then(surfaceModifier)
            .clip(CircleShape)
            .border(1.dp, nudgeySemanticColors().borderSoft, CircleShape)
            .clickable(role = Role.Button, enabled = enabled, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) nudgeySemanticColors().text else nudgeySemanticColors().textFaint.copy(alpha = 0.4f),
            modifier = Modifier.size(22.dp),
        )
    }
}