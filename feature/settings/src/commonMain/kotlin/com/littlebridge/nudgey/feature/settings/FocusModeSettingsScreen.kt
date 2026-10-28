package com.littlebridge.nudgey.feature.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.HourglassBottom
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.designsystem.theme.ForestNight
import com.littlebridge.nudgey.core.domain.focus.FocusPreferences
import com.littlebridge.nudgey.core.domain.focus.FocusSchedule
import com.littlebridge.nudgey.core.domain.focus.FocusSound
import com.littlebridge.nudgey.feature.settings.resources.Res as SettingsRes
import com.littlebridge.nudgey.feature.settings.resources.focus_settings_hero_leaves
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun FocusModeSettingsScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    viewModel: FocusSettingsViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val minutesUnit = stringResource(Res.string.focus_settings_min)
    val sessionSingular = pluralStringResource(Res.plurals.focus_settings_sessions_label, 1)
    val sessionPlural = pluralStringResource(Res.plurals.focus_settings_sessions_label, 2)
    fun sessionUnit(count: Int): String = if (count == 1) sessionSingular else sessionPlural
    val customSessionTitle = stringResource(Res.string.focus_settings_custom_session_title)
    val customBreakTitle = stringResource(Res.string.focus_settings_custom_break_title)
    val customIntervalTitle = stringResource(Res.string.focus_settings_custom_interval_title)
    val minutesUnitFor: (Int) -> String = { minutesUnit }
    var customEditor by remember { mutableStateOf<CustomEditor?>(null) }
    var showSoundDialog by remember { mutableStateOf(false) }
    var showScheduleDialog by remember { mutableStateOf(false) }

    SettingsPage(modifier = modifier) {
        FocusSettingsHero(onBack = onBack)
        Column(modifier = Modifier.padding(horizontal = 18.dp)) {
            Spacer(modifier = Modifier.height(4.dp))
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

            Spacer(modifier = Modifier.height(16.dp))
            GlassSection {
                SettingsToggleRow(
                    title = stringResource(Res.string.focus_settings_auto_break),
                    subtitle = stringResource(Res.string.focus_settings_auto_break_desc),
                    checked = state.autoStartBreak,
                    onCheckedChange = viewModel::setAutoStartBreak,
                    leading = {
                        SettingsIconTile(
                            icon = Icons.Outlined.LocalCafe,
                            tint = SettingsColors.Lime,
                            container = Color(0xFF203A1A),
                            size = 40.dp,
                            iconSize = 20.dp,
                        )
                    },
                )
                SettingsDivider(startPadding = 70.dp)
                SettingsRow(
                    title = stringResource(Res.string.focus_settings_sound),
                    subtitle = stringResource(Res.string.focus_settings_sound_desc),
                    onClick = { showSoundDialog = true },
                    leading = {
                        SettingsIconTile(
                            icon = Icons.Outlined.MusicNote,
                            tint = SettingsColors.Purple,
                            container = Color(0xFF2D2044),
                            size = 40.dp,
                            iconSize = 20.dp,
                        )
                    },
                    trailing = {
                        Text(
                            text = soundLabel(state.focusSound),
                            style = MaterialTheme.typography.labelMedium,
                            color = SettingsColors.TextMuted,
                        )
                        SettingsChevron()
                    },
                )
                SettingsDivider(startPadding = 70.dp)
                SettingsToggleRow(
                    title = stringResource(Res.string.focus_settings_quotes),
                    subtitle = stringResource(Res.string.focus_settings_quotes_desc),
                    checked = state.showMotivationalQuotes,
                    onCheckedChange = viewModel::setShowMotivationalQuotes,
                    leading = {
                        SettingsIconTile(
                            icon = Icons.Outlined.FormatQuote,
                            tint = SettingsColors.Gold,
                            container = Color(0xFF3B3114),
                            size = 40.dp,
                            iconSize = 20.dp,
                        )
                    },
                )
                SettingsDivider(startPadding = 70.dp)
                SettingsToggleRow(
                    title = stringResource(Res.string.focus_settings_ambient),
                    subtitle = stringResource(Res.string.focus_settings_ambient_desc),
                    checked = state.ambientAnimation,
                    onCheckedChange = viewModel::setAmbientAnimation,
                    leading = {
                        SettingsIconTile(
                            icon = Icons.Outlined.Eco,
                            tint = SettingsColors.Lime,
                            container = Color(0xFF1D3B22),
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
                            tint = SettingsColors.Gold,
                            container = Color(0xFF3A3215),
                            size = 40.dp,
                            iconSize = 20.dp,
                        )
                    },
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            SettingsSectionLabel(stringResource(Res.string.focus_settings_advanced))
            Spacer(modifier = Modifier.height(10.dp))
            GlassSection {
                SettingsToggleRow(
                    title = stringResource(Res.string.focus_settings_auto_schedule),
                    subtitle = stringResource(Res.string.focus_settings_auto_schedule_desc),
                    checked = state.autoStartScheduledSession,
                    onCheckedChange = viewModel::setAutoStartScheduledSession,
                    leading = {
                        SettingsIconTile(
                            icon = Icons.Outlined.Schedule,
                            tint = SettingsColors.Teal,
                            container = Color(0xFF14352F),
                            size = 40.dp,
                            iconSize = 20.dp,
                        )
                    },
                )
                SettingsDivider(startPadding = 70.dp)
                SettingsRow(
                    title = stringResource(Res.string.focus_settings_schedule),
                    subtitle = stringResource(Res.string.focus_settings_schedule_desc),
                    onClick = { showScheduleDialog = true },
                    leading = {
                        SettingsIconTile(
                            icon = Icons.Outlined.CalendarMonth,
                            tint = SettingsColors.Green,
                            container = Color(0xFF173A25),
                            size = 40.dp,
                            iconSize = 20.dp,
                        )
                    },
                    trailing = {
                        Text(
                            text = scheduleSummary(state.schedule),
                            style = MaterialTheme.typography.labelSmall,
                            color = SettingsColors.TextMuted,
                            maxLines = 1,
                        )
                        SettingsChevron()
                    },
                )
                SettingsDivider(startPadding = 70.dp)
                SettingsToggleRow(
                    title = stringResource(Res.string.focus_settings_end_exit),
                    subtitle = stringResource(Res.string.focus_settings_end_exit_desc),
                    checked = state.endSessionOnAppExit,
                    onCheckedChange = viewModel::setEndSessionOnAppExit,
                    leading = {
                        SettingsIconTile(
                            icon = Icons.Outlined.HourglassBottom,
                            tint = SettingsColors.Coral,
                            container = Color(0xFF3C241D),
                            size = 40.dp,
                            iconSize = 20.dp,
                        )
                    },
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            FocusAboutCard()

            Spacer(modifier = Modifier.height(20.dp))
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

    if (showSoundDialog) {
        SoundDialog(
            selected = state.focusSound,
            onSelect = {
                viewModel.setFocusSound(it)
                showSoundDialog = false
            },
            onDismiss = { showSoundDialog = false },
        )
    }

    if (showScheduleDialog) {
        ScheduleDialog(
            selected = state.schedule,
            onSelect = {
                viewModel.setSchedule(it)
                showScheduleDialog = false
            },
            onDismiss = { showScheduleDialog = false },
        )
    }
}

private data class CustomEditor(
    val title: String,
    val value: Int,
    val min: Int,
    val max: Int,
    val unit: (Int) -> String,
    val onSave: (Int) -> Unit,
)

@Composable
private fun FocusSettingsHero(onBack: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth().height(202.dp)) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(250.dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            SettingsColors.Lime.copy(alpha = 0.20f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
        Image(
            painter = painterResource(SettingsRes.drawable.focus_settings_hero_leaves),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopEnd,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .width(220.dp)
                .height(196.dp),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            SettingsColors.Background.copy(alpha = 0.72f),
                            SettingsColors.Background.copy(alpha = 0.30f),
                            SettingsColors.Background.copy(alpha = 0.96f),
                        ),
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to SettingsColors.Background.copy(alpha = 0.50f),
                        0.65f to Color.Transparent,
                    ),
                ),
        )
        SettingsHeroBackButton(
            onClick = onBack,
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = 18.dp, top = 10.dp)
                .align(Alignment.TopStart),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 22.dp, end = 22.dp, bottom = 20.dp),
        ) {
            Text(
                text = stringResource(Res.string.focus_settings_title),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp,
                    lineHeight = 40.sp,
                ),
                color = SettingsColors.Text,
            )
            Text(
                text = stringResource(Res.string.focus_settings_subtitle),
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = SettingsColors.TextMuted,
            )
        }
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
) {
    val isCustom = value !in options
    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 16.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 16.sp,
                lineHeight = 21.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = SettingsColors.Text,
        )
        Text(
            text = subtitle,
            modifier = Modifier.padding(top = 3.dp),
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 17.sp),
            color = SettingsColors.TextMuted,
        )
        Spacer(modifier = Modifier.height(12.dp))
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
    Row(
        modifier = Modifier
            .height(56.dp)
            .widthIn(min = 82.dp)
            .clip(shape)
            .background(
                if (selected) SettingsColors.Lime.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.035f),
            )
            .border(
                if (selected) 1.5.dp else 1.dp,
                if (selected) SettingsColors.Lime else SettingsColors.Teal.copy(alpha = 0.24f),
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
                color = if (selected) SettingsColors.Lime else SettingsColors.TextMuted,
                maxLines = 1,
            )
            if (selected) {
                Text(
                    text = "$customValue $customUnit",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 12.sp),
                    color = SettingsColors.Lime.copy(alpha = 0.85f),
                    maxLines = 1,
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = if (selected) SettingsColors.Lime else SettingsColors.TextFaint,
            modifier = Modifier.size(16.dp),
        )
    }
}

private fun Modifier.selectablePill(selected: Boolean, onClick: () -> Unit): Modifier =
    this.then(Modifier.selectable(selected = selected, role = Role.RadioButton, onClick = onClick))

@Composable
private fun FocusAboutCard() {
    GlassSection {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1B3049)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = SettingsColors.Blue,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(
                    text = stringResource(Res.string.focus_settings_about_title),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = SettingsColors.Text,
                )
                Text(
                    text = stringResource(Res.string.focus_settings_about_body),
                    modifier = Modifier.padding(top = 3.dp),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 18.sp),
                    color = SettingsColors.TextMuted,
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
                    color = SettingsColors.Text,
                )
                Text(
                    text = editor.unit(value),
                    style = MaterialTheme.typography.labelMedium,
                    color = SettingsColors.TextMuted,
                )
            }
            StepperButton(
                icon = Icons.Outlined.Add,
                contentDescription = increaseLabel,
                enabled = value < editor.max,
                onClick = { if (value < editor.max) value += 1 },
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        SettingsDialogAction(
            label = stringResource(Res.string.settings_save),
            onClick = { onSave(value) },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(8.dp))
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
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = if (enabled) 0.065f else 0.025f))
            .border(1.dp, SettingsColors.BorderSoft, CircleShape)
            .clickable(role = Role.Button, enabled = enabled, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) SettingsColors.Text else SettingsColors.TextFaint.copy(alpha = 0.4f),
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun SoundDialog(
    selected: FocusSound,
    onSelect: (FocusSound) -> Unit,
    onDismiss: () -> Unit,
) {
    NudgeySettingsDialog(title = stringResource(Res.string.focus_settings_sound_dialog_title), onDismiss = onDismiss) {
        FocusSound.entries.forEach { sound ->
            SettingsChoiceRow(
                label = soundLabel(sound),
                selected = selected == sound,
                onClick = { onSelect(sound) },
            )
        }
    }
}

@Composable
private fun ScheduleDialog(
    selected: FocusSchedule,
    onSelect: (FocusSchedule) -> Unit,
    onDismiss: () -> Unit,
) {
    NudgeySettingsDialog(title = stringResource(Res.string.focus_settings_schedule_dialog_title), onDismiss = onDismiss) {
        FocusSchedule.entries.forEach { schedule ->
            SettingsChoiceRow(
                label = scheduleLabel(schedule),
                supportingText = scheduleSupportingText(schedule),
                selected = selected == schedule,
                onClick = { onSelect(schedule) },
            )
        }
    }
}

@Composable
private fun soundLabel(sound: FocusSound): String = when (sound) {
    FocusSound.FOREST -> stringResource(Res.string.focus_settings_sound_forest)
    FocusSound.RAIN -> stringResource(Res.string.focus_settings_sound_rain)
    FocusSound.OCEAN -> stringResource(Res.string.focus_settings_sound_ocean)
    FocusSound.NONE -> stringResource(Res.string.focus_settings_sound_none)
}

@Composable
private fun scheduleLabel(schedule: FocusSchedule): String = when (schedule) {
    FocusSchedule.OFF -> stringResource(Res.string.focus_settings_schedule_off)
    FocusSchedule.DAILY -> stringResource(Res.string.focus_settings_schedule_daily)
    FocusSchedule.WEEKDAYS -> stringResource(Res.string.focus_settings_schedule_weekdays)
}

@Composable
private fun scheduleSupportingText(schedule: FocusSchedule): String? = when (schedule) {
    FocusSchedule.OFF -> null
    FocusSchedule.DAILY -> stringResource(Res.string.focus_settings_schedule_summary_daily)
    FocusSchedule.WEEKDAYS -> stringResource(Res.string.focus_settings_schedule_summary_weekdays)
}

@Composable
private fun scheduleSummary(schedule: FocusSchedule): String = when (schedule) {
    FocusSchedule.OFF -> stringResource(Res.string.focus_settings_schedule_summary_off)
    FocusSchedule.DAILY -> stringResource(Res.string.focus_settings_schedule_summary_daily)
    FocusSchedule.WEEKDAYS -> stringResource(Res.string.focus_settings_schedule_summary_weekdays)
}
