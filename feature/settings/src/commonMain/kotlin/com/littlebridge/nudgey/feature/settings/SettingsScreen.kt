package com.littlebridge.nudgey.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.designsystem.theme.ThemeMode
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.localization.AppLanguage
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 0.dp,
    onSimulateDeepLink: (String) -> Unit = {},
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsContent(
        state = uiState,
        onSendTestNotification = viewModel::sendTestNotification,
        onSignOut = viewModel::signOut,
        onLogTestEvent = viewModel::logTestEvent,
        onRecordNonFatalError = viewModel::recordNonFatalError,
        onSetFeatureFlag = viewModel::setFeatureFlag,
        onClearFeatureOverrides = viewModel::clearFeatureOverrides,
        onSelectLanguage = viewModel::setLanguage,
        onSelectTheme = viewModel::setThemeMode,
        onSimulateDeepLink = onSimulateDeepLink,
        bottomContentPadding = bottomContentPadding,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsContent(
    state: SettingsUiState,
    onSendTestNotification: () -> Unit,
    onSignOut: () -> Unit,
    onLogTestEvent: () -> Unit,
    onRecordNonFatalError: () -> Unit,
    onSetFeatureFlag: (Feature, Boolean) -> Unit,
    onClearFeatureOverrides: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onSimulateDeepLink: (String) -> Unit,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets.safeDrawing.only(
            WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
        ),
        topBar = { TopAppBar(title = { Text(stringResource(Res.string.settings_title)) }) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(bottom = bottomContentPadding),
        ) {
            if (!state.authEnabled) {
                InfoBlock(
                    label = stringResource(Res.string.settings_open_access),
                    value = stringResource(Res.string.settings_open_access_desc),
                )
                HorizontalDivider()
            } else if (state.accountEmail != null) {
                InfoBlock(
                    label = stringResource(Res.string.settings_signed_in_as),
                    value = state.accountEmail,
                )
                HorizontalDivider()
            }

            // Appearance
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(Res.string.settings_appearance),
                    style = MaterialTheme.typography.labelMedium,
                )
                ThemeMode.entries.forEach { mode ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = when (mode) {
                                ThemeMode.SYSTEM -> stringResource(Res.string.theme_system)
                                ThemeMode.LIGHT -> stringResource(Res.string.theme_light)
                                ThemeMode.DARK -> stringResource(Res.string.theme_dark)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        RadioButton(
                            selected = state.themeMode == mode,
                            onClick = { onSelectTheme(mode) },
                        )
                    }
                }
            }
            HorizontalDivider()

            // Language
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(Res.string.settings_language),
                    style = MaterialTheme.typography.labelMedium,
                )
                state.languages.forEach { language ->
                    val label = if (language.tag == null) {
                        stringResource(Res.string.language_system)
                    } else {
                        language.displayName
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(label, style = MaterialTheme.typography.bodyMedium)
                        RadioButton(
                            selected = state.selectedLanguageTag == language.tag,
                            onClick = { onSelectLanguage(language) },
                        )
                    }
                }
            }
            HorizontalDivider()

            if (state.notificationsFeatureEnabled) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (state.notificationPermissionGranted) {
                            stringResource(Res.string.settings_notifications_granted)
                        } else {
                            stringResource(Res.string.settings_notifications_not_granted)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Button(
                        onClick = onSendTestNotification,
                        modifier = Modifier.padding(top = 12.dp),
                    ) {
                        Text(stringResource(Res.string.settings_send_test_notification))
                    }
                }
                HorizontalDivider()
            }

            // Deep links
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(Res.string.settings_deep_link_demo),
                    style = MaterialTheme.typography.labelMedium,
                )
                Button(
                    onClick = { onSimulateDeepLink("nudgey://home") },
                    modifier = Modifier.padding(top = 8.dp),
                ) {
                    Text(stringResource(Res.string.settings_deep_link_home))
                }
            }
            HorizontalDivider()

            // Configuration readout
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(Res.string.settings_about),
                    style = MaterialTheme.typography.labelMedium,
                )
                AboutRow(stringResource(Res.string.settings_about_auth), state.authModeName)
                AboutRow(stringResource(Res.string.settings_about_telemetry), state.telemetryModeName)
                AboutRow(stringResource(Res.string.settings_about_api), state.apiBaseUrl)
            }
            HorizontalDivider()

            if (state.debugTools) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(Res.string.settings_debug),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }

                if (state.telemetryFeatureEnabled) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text(
                            text = stringResource(Res.string.settings_telemetry),
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Button(
                            onClick = onLogTestEvent,
                            modifier = Modifier.padding(top = 8.dp),
                        ) {
                            Text(stringResource(Res.string.settings_log_event))
                        }
                        Button(
                            onClick = onRecordNonFatalError,
                            modifier = Modifier.padding(top = 8.dp),
                        ) {
                            Text(stringResource(Res.string.settings_record_non_fatal))
                        }
                    }
                }

                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(Res.string.settings_feature_flags),
                        style = MaterialTheme.typography.labelMedium,
                    )
                    state.featureFlags.forEach { row ->
                        FeatureFlagRowItem(row = row, onSetFeatureFlag = onSetFeatureFlag)
                    }
                    Button(
                        onClick = onClearFeatureOverrides,
                        modifier = Modifier.padding(top = 8.dp),
                    ) {
                        Text(stringResource(Res.string.settings_reset_flags))
                    }
                }
                HorizontalDivider()
            }

            if (state.authEnabled) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Button(
                        onClick = onSignOut,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError,
                        ),
                    ) {
                        Text(stringResource(Res.string.settings_sign_out))
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureFlagRowItem(
    row: FeatureFlagRow,
    onSetFeatureFlag: (Feature, Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(row.feature.key, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = if (row.overridden) {
                    stringResource(Res.string.settings_overridden)
                } else {
                    row.feature.description
                },
                style = MaterialTheme.typography.labelSmall,
            )
        }
        Switch(
            checked = row.enabled,
            onCheckedChange = { enabled -> onSetFeatureFlag(row.feature, enabled) },
        )
    }
}

@Composable
private fun AboutRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall)
        Text(value, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun InfoBlock(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}
