package com.littlebridge.nudgey.feature.appgate

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.designsystem.NudgeyHaptic
import com.littlebridge.nudgey.core.designsystem.component.NudgeyIconButton
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.component.NudgeyGlassDialog
import com.littlebridge.nudgey.core.designsystem.component.loader.NudgeyCircularLoader
import com.littlebridge.nudgey.core.designsystem.component.nudgeyFocusRing
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.rememberNudgeyHaptics
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.domain.appgate.AppLimitMode
import com.littlebridge.nudgey.core.domain.appgate.AppLimitRule
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AppLimitsScreen(
    onBack: () -> Unit = {},
    viewModel: AppLimitsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val appsByPackage = remember(state.installedApps) {
        state.installedApps.associateBy { it.packageName }
    }
    val palette = nudgeyTheme().palette
    val haptics = rememberNudgeyHaptics()
    var editing by remember { mutableStateOf<AppLimitRule?>(null) }
    var pickerOpen by rememberSaveable { mutableStateOf(false) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(palette.backdropGradient)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = NudgeySpacing.XLarge)
                .padding(top = NudgeySpacing.Small, bottom = NudgeySpacing.XXLarge),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                NudgeyIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(Res.string.app_limits_cancel),
                    onClick = onBack,
                    modifier = Modifier.testTag("app_limits_back"),
                    tint = palette.textHigh,
                )
                Spacer(modifier = Modifier.weight(1f))
                NudgeyIconButton(
                    icon = Icons.Outlined.Add,
                    contentDescription = stringResource(Res.string.app_limits_add),
                    onClick = { pickerOpen = true },
                    modifier = Modifier.testTag("app_limits_add"),
                    tint = palette.accentInk,
                )
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            Text(
                text = stringResource(Res.string.app_limits_title),
                style = MaterialTheme.typography.displaySmall,
                color = palette.textHigh,
            )
            Text(
                text = stringResource(Res.string.app_limits_subtitle),
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMid,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Large))

            if (!state.loaded) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = NudgeySpacing.XXLarge),
                    contentAlignment = Alignment.Center,
                ) {
                    NudgeyCircularLoader()
                }
            } else {
            if (!state.usageAccessGranted) {
                PermissionCard(
                    title = stringResource(Res.string.app_limits_permission_usage_title),
                    body = stringResource(Res.string.app_limits_permission_usage_body),
                    onClick = viewModel::openUsageAccessSettings,
                    testTag = "app_limits_usage_permission",
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            }
            if (!state.overlayGranted) {
                PermissionCard(
                    title = stringResource(Res.string.app_limits_permission_overlay_title),
                    body = stringResource(Res.string.app_limits_permission_overlay_body),
                    onClick = viewModel::openOverlaySettings,
                    testTag = "app_limits_overlay_permission",
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            }
            if (state.usageAccessGranted && state.overlayGranted && state.rules.any { it.enabled }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(palette.accent.copy(alpha = 0.10f))
                        .padding(horizontal = NudgeySpacing.Medium, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.Timer, null, tint = palette.accentInk, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = stringResource(Res.string.app_limits_monitoring),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.accentInk,
                    )
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            }

            if (state.rules.isEmpty()) {
                EmptyRules(onAdd = { pickerOpen = true })
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (state.rules.size == 1) {
                            stringResource(Res.string.app_limits_rules_count_one)
                        } else {
                            stringResource(Res.string.app_limits_rules_count, state.rules.size)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textMid,
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = stringResource(Res.string.app_limits_time_left, state.remainingMinutes),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.accentInk,
                    )
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                state.rules.forEach { rule ->
                    AppLimitRuleCard(
                        rule = rule,
                        icon = appsByPackage[rule.packageName]?.icon,
                        usageMinutes = state.usageFor(rule),
                        nowEpochMillis = state.nowEpochMillis,
                        onOpen = { editing = rule },
                        onToggle = {
                            haptics.perform(NudgeyHaptic.SELECTION)
                            viewModel.setEnabled(rule.packageName, it)
                        },
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                }
            }
            }
        }
    }

    if (pickerOpen) {
        AppPickerDialog(
            apps = state.installedApps.filter { app -> state.rules.none { it.packageName == app.packageName } },
            onPick = { app ->
                pickerOpen = false
                editing = AppLimitRule(
                    id = app.packageName,
                    packageName = app.packageName,
                    appLabel = app.label,
                    mode = AppLimitMode.NUDGE,
                    dailyLimitMinutes = AppLimitRule.DEFAULT_LIMIT_MINUTES,
                    createdAtEpochMillis = 0L,
                )
            },
            onDismiss = { pickerOpen = false },
        )
    }

    editing?.let { rule ->
        AppLimitEditorOverlay(
            rule = rule,
            icon = appsByPackage[rule.packageName]?.icon,
            hardModeEnabled = state.hardModeEnabled,
            onSave = {
                viewModel.save(it)
                editing = null
            },
            onDelete = {
                viewModel.delete(rule.packageName)
                editing = null
            },
            onDismiss = { editing = null },
        )
    }
}

@Composable
private fun EmptyRules(onAdd: () -> Unit) {
    val palette = nudgeyTheme().palette
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .nudgeyStaticGlass(
                shape = RoundedCornerShape(NudgeyRadius.XLarge),
                tintTop = palette.glassTintTop.copy(alpha = 0.55f),
                tintBottom = palette.glassTintBottom.copy(alpha = 0.65f),
                borderBrush = Brush.verticalGradient(
                    listOf(palette.glassBorderTop, palette.glassBorderBottom),
                ),
                shadowRadius = 12.dp,
                sheenAlpha = palette.glassSheen.alpha,
            )
            .padding(NudgeySpacing.XXLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Outlined.Apps,
            contentDescription = null,
            tint = palette.accentInk,
            modifier = Modifier.size(38.dp),
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
        Text(
            text = stringResource(Res.string.app_limits_empty_title),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = palette.textHigh,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(Res.string.app_limits_empty_body),
            modifier = Modifier.padding(top = 4.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textMid,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        PrimaryAction(
            label = stringResource(Res.string.app_limits_add),
            onClick = onAdd,
            testTag = "app_limits_empty_add",
        )
    }
}

@Composable
private fun PermissionCard(title: String, body: String, onClick: () -> Unit, testTag: String) {
    val palette = nudgeyTheme().palette
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .nudgeyStaticGlass(
                shape = RoundedCornerShape(NudgeyRadius.XLarge),
                tintTop = palette.danger.copy(alpha = 0.08f),
                tintBottom = palette.glassTintBottom.copy(alpha = 0.55f),
                borderBrush = Brush.verticalGradient(
                    listOf(palette.danger.copy(alpha = 0.30f), palette.glassBorderBottom),
                ),
                shadowRadius = 10.dp,
                sheenAlpha = 0f,
            )
            .padding(NudgeySpacing.Large)
            .testTag(testTag),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = palette.textHigh,
        )
        Text(
            text = body,
            modifier = Modifier.padding(top = 3.dp),
            style = MaterialTheme.typography.bodySmall,
            color = palette.textMid,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
        PrimaryAction(
            label = stringResource(Res.string.app_limits_permission_action),
            onClick = onClick,
            testTag = "${testTag}_action",
        )
    }
}

@Composable
private fun AppLimitRuleCard(
    rule: AppLimitRule,
    icon: ImageBitmap?,
    usageMinutes: Int,
    nowEpochMillis: Long,
    onOpen: () -> Unit,
    onToggle: (Boolean) -> Unit,
) {
    val palette = nudgeyTheme().palette
    val shape = RoundedCornerShape(NudgeyRadius.XLarge)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.glassTintTop.copy(alpha = 0.55f))
            .border(1.dp, palette.glassBorderTop.copy(alpha = 0.22f), shape)
            .clickable(role = Role.Button, onClick = onOpen)
            .padding(NudgeySpacing.Large)
            .testTag("app_limit_${rule.packageName}"),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppBadge(
                icon = icon,
                label = rule.appLabel,
                size = 40.dp,
                letterStyle = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = rule.appLabel,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.textHigh,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(
                        Res.string.app_limits_usage,
                        usageMinutes,
                        rule.dailyLimitMinutes,
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textMid,
                )
            }
            Switch(
                checked = rule.enabled,
                onCheckedChange = onToggle,
                modifier = Modifier.testTag("app_limit_enabled_${rule.packageName}"),
            )
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(palette.glassBorderBottom),
        ) {
            val fraction = if (rule.dailyLimitMinutes <= 0) 0f else {
                (usageMinutes.toFloat() / rule.dailyLimitMinutes).coerceIn(0f, 1f)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (fraction >= 1f) palette.danger else palette.accent),
            )
        }
        Spacer(modifier = Modifier.height(7.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(
                    if (rule.mode == AppLimitMode.PREVENT) {
                        Res.string.app_limits_mode_prevent
                    } else {
                        Res.string.app_limits_mode_nudge
                    },
                ),
                style = MaterialTheme.typography.labelSmall,
                color = palette.accentInk,
            )
            if (rule.openPauseSeconds > 0) {
                Text(
                    text = " · ${stringResource(Res.string.app_limits_pause_label)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textMid,
                )
            }
            if (rule.snoozeUntilEpochMillis > nowEpochMillis) {
                Text(
                    text = " · ${stringResource(Res.string.app_limits_snoozed)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accentSecondary,
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            val left = (rule.dailyLimitMinutes - usageMinutes).coerceAtLeast(0)
            Text(
                text = if (left == 0) {
                    stringResource(Res.string.app_limits_limit_reached)
                } else {
                    stringResource(Res.string.app_limits_time_left, left)
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (left == 0) palette.danger else palette.textMid,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppLimitEditorOverlay(
    rule: AppLimitRule,
    icon: ImageBitmap?,
    hardModeEnabled: Boolean,
    onSave: (AppLimitRule) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    var mode by remember(rule) { mutableStateOf(rule.mode) }
    var minutes by remember(rule) { mutableStateOf(rule.dailyLimitMinutes) }
    var openPause by remember(rule) { mutableStateOf(rule.openPauseSeconds > 0) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.screenOverlayBottom.copy(alpha = 0.72f))
            .clickable(role = Role.Button, onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
    Column(
        modifier = Modifier
            .fillMaxWidth(0.92f)
            .heightIn(max = 680.dp)
            .nudgeyStaticGlass(
                shape = RoundedCornerShape(NudgeyRadius.XXLarge),
                tintTop = palette.glassTintTop.copy(alpha = 0.92f),
                tintBottom = palette.glassTintBottom.copy(alpha = 0.96f),
                borderBrush = Brush.verticalGradient(
                    listOf(palette.glassBorderTop, palette.glassBorderBottom),
                ),
                shadowRadius = 18.dp,
                sheenAlpha = palette.glassSheen.alpha,
            )
            .pointerInput(Unit) {
                // Keep taps inside the card from reaching the scrim and closing it.
                detectTapGestures(onTap = {})
            }
            .verticalScroll(rememberScrollState())
            .padding(NudgeySpacing.XLarge),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(
                    if (rule.createdAtEpochMillis == 0L) {
                        Res.string.app_limits_new_title
                    } else {
                        Res.string.app_limits_edit_title
                    },
                ),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.textHigh,
            )
            NudgeyIconButton(
                icon = Icons.Outlined.Close,
                contentDescription = stringResource(Res.string.app_limits_cancel),
                onClick = onDismiss,
                tint = palette.textMid,
            )
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppBadge(
                icon = icon,
                label = rule.appLabel,
                size = 44.dp,
                letterStyle = MaterialTheme.typography.titleLarge,
            )
            Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
            Text(
                text = rule.appLabel,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = palette.textHigh,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
            verticalArrangement = Arrangement.spacedBy(NudgeySpacing.XSmall),
        ) {
            AppLimitMode.entries.filter { hardModeEnabled || it == AppLimitMode.NUDGE }
                .forEach { option ->
                val selected = mode == option
                Row(
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (selected) palette.accent.copy(alpha = 0.18f)
                            else palette.glassTintTop.copy(alpha = 0.35f),
                        )
                        .border(
                            1.dp,
                            if (selected) palette.accent.copy(alpha = 0.55f) else palette.glassBorderTop,
                            RoundedCornerShape(50),
                        )
                        .clickable(role = Role.RadioButton) { mode = option }
                        .padding(horizontal = NudgeySpacing.Medium, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(
                            if (option == AppLimitMode.PREVENT) {
                                Res.string.app_limits_mode_prevent
                            } else {
                                Res.string.app_limits_mode_nudge
                            },
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) palette.accentInk else palette.textHigh,
                    )
                }
            }
        }
        Text(
            text = stringResource(
                if (mode == AppLimitMode.PREVENT) {
                    Res.string.app_limits_mode_prevent_desc
                } else {
                    Res.string.app_limits_mode_nudge_desc
                },
            ),
            modifier = Modifier.padding(top = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = palette.textMid,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        Text(
            text = stringResource(Res.string.app_limits_limit_label),
            style = MaterialTheme.typography.labelMedium,
            color = palette.textMid,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = {
                    minutes = AppLimitRule.normalizeLimit(minutes - 5)
                },
                enabled = minutes > AppLimitRule.MIN_LIMIT_MINUTES,
            ) {
                Icon(Icons.Outlined.Remove, stringResource(Res.string.app_limits_minutes, 5))
            }
            Text(
                text = stringResource(Res.string.app_limits_minutes, minutes),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = palette.textHigh,
                textAlign = TextAlign.Center,
            )
            IconButton(
                onClick = {
                    minutes = AppLimitRule.normalizeLimit(minutes + 5)
                },
                enabled = minutes < AppLimitRule.MAX_LIMIT_MINUTES,
            ) {
                Icon(Icons.Outlined.Add, stringResource(Res.string.app_limits_minutes, 5))
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.app_limits_pause_label),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textHigh,
                )
                Text(
                    text = stringResource(Res.string.app_limits_pause_desc),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textMid,
                )
            }
            Switch(
                checked = openPause,
                onCheckedChange = { openPause = it },
                modifier = Modifier.testTag("app_limit_open_pause"),
            )
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
        PrimaryAction(
            label = stringResource(Res.string.app_limits_save),
            onClick = {
                onSave(
                    rule.copy(
                        mode = if (hardModeEnabled) mode else AppLimitMode.NUDGE,
                        dailyLimitMinutes = AppLimitRule.normalizeLimit(minutes),
                        openPauseSeconds = if (openPause) 5 else 0,
                        createdAtEpochMillis = if (rule.createdAtEpochMillis == 0L) {
                            System.currentTimeMillis()
                        } else {
                            rule.createdAtEpochMillis
                        },
                    ),
                )
            },
            testTag = "app_limit_save",
        )
        if (rule.createdAtEpochMillis != 0L) {
            TextButton(
                onClick = onDelete,
                modifier = Modifier.fillMaxWidth().testTag("app_limit_delete"),
            ) {
                Text(stringResource(Res.string.app_limits_delete), color = palette.danger)
            }
        }
        TextButton(
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(Res.string.app_limits_cancel), color = palette.textMid)
        }
    }
    }
}

@Composable
private fun AppPickerDialog(
    apps: List<InstalledApp>,
    onPick: (InstalledApp) -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = apps.filter {
        query.isBlank() || it.label.contains(query, ignoreCase = true) ||
            it.packageName.contains(query, ignoreCase = true)
    }
    NudgeyGlassDialog(
        title = stringResource(Res.string.app_limits_pick_title),
        onDismiss = onDismiss,
        closeContentDescription = stringResource(Res.string.app_limits_cancel),
        closeIcon = Icons.Outlined.Close,
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth().testTag("app_limit_search"),
            singleLine = true,
            leadingIcon = {
                Icon(Icons.Outlined.Search, null, tint = palette.textMid)
            },
            placeholder = {
                Text(
                    text = stringResource(Res.string.app_limits_pick_search),
                    color = palette.textFaint,
                )
            },
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
        if (filtered.isEmpty()) {
            Text(
                text = stringResource(Res.string.app_limits_pick_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMid,
            )
        } else {
            LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                items(filtered, key = { it.packageName }) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(NudgeyRadius.Medium))
                            .clickable(role = Role.Button) { onPick(app) }
                            .padding(vertical = 10.dp, horizontal = NudgeySpacing.Small)
                            .testTag("app_limit_pick_${app.packageName}"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AppBadge(
                            icon = app.icon,
                            label = app.label,
                            size = 32.dp,
                            letterStyle = MaterialTheme.typography.labelMedium,
                        )
                        Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textHigh,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppBadge(
    icon: ImageBitmap?,
    label: String,
    size: Dp,
    letterStyle: androidx.compose.ui.text.TextStyle,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(palette.accent.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
    ) {
        if (icon != null) {
            Image(
                bitmap = icon,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
            )
        } else {
            Text(
                text = label.take(1).uppercase(),
                style = letterStyle.copy(fontWeight = FontWeight.Bold),
                color = palette.accentInk,
            )
        }
    }
}

@Composable
private fun PrimaryAction(label: String, onClick: () -> Unit, testTag: String) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clip(RoundedCornerShape(50))
            .background(Brush.horizontalGradient(listOf(palette.accent, palette.accentSecondary)))
            .nudgeyFocusRing(RoundedCornerShape(50))
            .clickable(role = Role.Button, onClick = onClick)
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
