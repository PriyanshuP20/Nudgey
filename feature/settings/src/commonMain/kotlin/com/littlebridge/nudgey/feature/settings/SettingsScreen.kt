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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Login
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.theme.ThemeMode
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.localization.AppLanguage
import com.littlebridge.nudgey.feature.settings.resources.Res as SettingsRes
import com.littlebridge.nudgey.feature.settings.resources.profile_avatar
import com.littlebridge.nudgey.feature.settings.resources.settings_hero_bell
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 0.dp,
    onBack: () -> Unit = {},
    onFocusModeClick: () -> Unit = {},
    onOpenDndSettings: () -> Unit = {},
    onOpenSystemNotificationSettings: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onExportData: () -> Unit = {},
    onDeleteData: () -> Unit = {},
    onDeleteAccount: () -> Unit = {},
    onUpgradeGuest: () -> Unit = {},
    onSimulateDeepLink: (String) -> Unit = {},
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsContent(
        state = uiState,
        onBack = onBack,
        onFocusModeClick = onFocusModeClick,
        onOpenDndSettings = onOpenDndSettings,
        onOpenSystemNotificationSettings = onOpenSystemNotificationSettings,
        onProfileClick = onProfileClick,
        onExportData = onExportData,
        onDeleteData = onDeleteData,
        onDeleteAccount = onDeleteAccount,
        onUpgradeGuest = onUpgradeGuest,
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

@Composable
private fun SettingsContent(
    state: SettingsUiState,
    onBack: () -> Unit,
    onFocusModeClick: () -> Unit,
    onOpenDndSettings: () -> Unit,
    onOpenSystemNotificationSettings: () -> Unit,
    onProfileClick: () -> Unit,
    onExportData: () -> Unit,
    onDeleteData: () -> Unit,
    onDeleteAccount: () -> Unit,
    onUpgradeGuest: () -> Unit,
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
    var dialog by remember { mutableStateOf<SettingsDialog?>(null) }
    var showDeleteDataDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var showLogOutDialog by remember { mutableStateOf(false) }
    val accountName = state.accountName?.takeIf { it.isNotBlank() }
        ?: state.accountEmail?.substringBefore('@')?.takeIf { it.isNotBlank() }
        ?: stringResource(Res.string.profile_guest_name)

    SettingsPage(modifier = modifier, bottomContentPadding = bottomContentPadding) {
        SettingsHero(onBack = onBack)
        Column(modifier = Modifier.padding(horizontal = 18.dp)) {
            Spacer(modifier = Modifier.height(8.dp))

            SettingsSectionLabel(stringResource(Res.string.settings_account))
            Spacer(modifier = Modifier.height(10.dp))
            GlassSection {
                ProfilePreviewRow(
                    name = accountName,
                    email = state.accountEmail?.takeIf { it.isNotBlank() },
                    localAvatarPath = state.localAvatarPath,
                    photoUrl = state.accountPhotoUrl,
                    onClick = onProfileClick,
                )
                if (state.authEnabled && state.isGuest) {
                    SettingsDivider()
                    SettingsRow(
                        title = stringResource(Res.string.settings_sign_in),
                        subtitle = stringResource(Res.string.settings_sign_in_desc),
                        onClick = onUpgradeGuest,
                        leading = {
                            SettingsIconTile(
                                icon = Icons.Outlined.Login,
                                tint = SettingsColors.Lime,
                                container = Color(0xFF183D26),
                            )
                        },
                    )
                }
                if (state.authEnabled) {
                    SettingsDivider()
                    SettingsRow(
                        title = stringResource(Res.string.settings_log_out),
                        subtitle = stringResource(Res.string.settings_log_out_desc),
                        onClick = { showLogOutDialog = true },
                        leading = {
                            SettingsIconTile(
                                icon = Icons.Outlined.Logout,
                                tint = SettingsColors.Coral,
                                container = Color(0xFF3C241D),
                            )
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            SettingsSectionLabel(stringResource(Res.string.settings_focus_experience))
            Spacer(modifier = Modifier.height(10.dp))
            GlassSection {
                SettingsRow(
                    title = stringResource(Res.string.settings_focus_mode),
                    subtitle = stringResource(Res.string.settings_focus_mode_subtitle),
                    onClick = onFocusModeClick,
                    leading = {
                        SettingsIconTile(
                            icon = Icons.Outlined.Eco,
                            tint = SettingsColors.Lime,
                            container = Color(0xFF183D26),
                        )
                    },
                )
                SettingsDivider()
                SettingsRow(
                    title = stringResource(Res.string.settings_notifications_title),
                    subtitle = stringResource(Res.string.settings_notifications_subtitle),
                    onClick = { dialog = SettingsDialog.Notifications },
                    leading = {
                        SettingsIconTile(
                            icon = Icons.Outlined.NotificationsActive,
                            tint = SettingsColors.Gold,
                            container = Color(0xFF3A3015),
                        )
                    },
                )
                SettingsDivider()
                SettingsRow(
                    title = stringResource(Res.string.settings_dnd_title),
                    subtitle = stringResource(Res.string.settings_dnd_subtitle),
                    onClick = { dialog = SettingsDialog.Dnd },
                    leading = {
                        SettingsIconTile(
                            icon = Icons.Outlined.DarkMode,
                            tint = SettingsColors.Purple,
                            container = Color(0xFF282146),
                        )
                    },
                )
                SettingsDivider()
                SettingsRow(
                    title = stringResource(Res.string.settings_keep_focus_title),
                    subtitle = stringResource(Res.string.settings_keep_focus_subtitle),
                    onClick = { dialog = SettingsDialog.KeepFocus },
                    leading = {
                        SettingsIconTile(
                            icon = Icons.Outlined.PhoneAndroid,
                            tint = SettingsColors.Green,
                            container = Color(0xFF123B2B),
                        )
                    },
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            SettingsSectionLabel(stringResource(Res.string.settings_your_journey))
            Spacer(modifier = Modifier.height(10.dp))
            GlassSection {
                SettingsRow(
                    title = stringResource(Res.string.profile_achievements),
                    subtitle = stringResource(Res.string.profile_achievements_desc),
                    onClick = onProfileClick,
                    leading = {
                        SettingsIconTile(
                            icon = Icons.Outlined.EmojiEvents,
                            tint = SettingsColors.Gold,
                            container = Color(0xFF382D12),
                        )
                    },
                )
                SettingsDivider()
                SettingsRow(
                    title = stringResource(Res.string.profile_statistics),
                    subtitle = stringResource(Res.string.profile_statistics_desc),
                    onClick = onProfileClick,
                    leading = {
                        SettingsIconTile(
                            icon = Icons.Outlined.BarChart,
                            tint = SettingsColors.Lime,
                            container = Color(0xFF183D26),
                        )
                    },
                )
                SettingsDivider()
                SettingsRow(
                    title = stringResource(Res.string.profile_history),
                    subtitle = stringResource(Res.string.profile_history_desc),
                    onClick = onProfileClick,
                    leading = {
                        SettingsIconTile(
                            icon = Icons.Outlined.History,
                            tint = SettingsColors.Blue,
                            container = Color(0xFF1A2D45),
                        )
                    },
                )
                SettingsDivider()
                SettingsRow(
                    title = stringResource(Res.string.profile_goals),
                    subtitle = stringResource(Res.string.profile_goals_desc),
                    onClick = onProfileClick,
                    leading = {
                        SettingsIconTile(
                            icon = Icons.Outlined.TrackChanges,
                            tint = SettingsColors.Purple,
                            container = Color(0xFF2C1D43),
                        )
                    },
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            SettingsSectionLabel(stringResource(Res.string.settings_personalization))
            Spacer(modifier = Modifier.height(10.dp))
            GlassSection {
                SettingsRow(
                    title = stringResource(Res.string.settings_appearance),
                    subtitle = stringResource(Res.string.settings_appearance_subtitle),
                    onClick = { dialog = SettingsDialog.Appearance },
                    leading = {
                        SettingsIconTile(
                            icon = Icons.Outlined.Palette,
                            tint = SettingsColors.Purple,
                            container = Color(0xFF2E1D43),
                        )
                    },
                )
                SettingsDivider()
                SettingsRow(
                    title = stringResource(Res.string.settings_language),
                    subtitle = stringResource(Res.string.settings_language_subtitle),
                    onClick = { dialog = SettingsDialog.Language },
                    leading = {
                        SettingsIconTileContainer(
                            tint = SettingsColors.Lime,
                            container = Color(0xFF293E18),
                        ) {
                            Text(
                                text = stringResource(Res.string.settings_language_short),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = SettingsColors.Lime,
                            )
                        }
                    },
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            SettingsSectionLabel(stringResource(Res.string.settings_data_privacy))
            Spacer(modifier = Modifier.height(10.dp))
            GlassSection {
                SettingsRow(
                    title = stringResource(Res.string.settings_export_data),
                    subtitle = stringResource(Res.string.settings_export_data_desc),
                    onClick = onExportData,
                    leading = {
                        SettingsIconTile(
                            icon = Icons.Outlined.FileDownload,
                            tint = SettingsColors.Blue,
                            container = Color(0xFF1A2D45),
                        )
                    },
                )
                SettingsDivider()
                SettingsRow(
                    title = stringResource(Res.string.settings_delete_data),
                    subtitle = stringResource(Res.string.settings_delete_data_desc),
                    onClick = { showDeleteDataDialog = true },
                    leading = {
                        SettingsIconTile(
                            icon = Icons.Outlined.DeleteForever,
                            tint = SettingsColors.Coral,
                            container = Color(0xFF3C241D),
                        )
                    },
                )
                SettingsDivider()
                SettingsRow(
                    title = stringResource(Res.string.settings_delete_account),
                    subtitle = stringResource(Res.string.settings_delete_account_desc),
                    onClick = { showDeleteAccountDialog = true },
                    leading = {
                        SettingsIconTile(
                            icon = Icons.Outlined.DeleteForever,
                            tint = SettingsColors.Coral,
                            container = Color(0xFF3C241D),
                        )
                    },
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            GlassSection {
                SettingsRow(
                    title = stringResource(Res.string.settings_about_row),
                    subtitle = stringResource(Res.string.settings_about_subtitle),
                    onClick = { dialog = SettingsDialog.About },
                    leading = {
                        SettingsIconTile(
                            icon = Icons.Outlined.Info,
                            tint = SettingsColors.Blue,
                            container = Color(0xFF192C43),
                        )
                    },
                )
                if (state.debugTools) {
                    SettingsDivider()
                    SettingsRow(
                        title = stringResource(Res.string.settings_developer),
                        subtitle = stringResource(Res.string.settings_developer_subtitle),
                        onClick = { dialog = SettingsDialog.Developer },
                        leading = {
                            SettingsIconTile(
                                icon = Icons.Outlined.BugReport,
                                tint = SettingsColors.Gold,
                                container = Color(0xFF382D12),
                            )
                        },
                    )
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = stringResource(Res.string.brand_name),
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.labelSmall,
                color = SettingsColors.TextFaint.copy(alpha = 0.7f),
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showDeleteDataDialog) {
        NudgeySettingsDialog(
            title = stringResource(Res.string.settings_delete_data_title),
            onDismiss = { showDeleteDataDialog = false },
        ) {
            SettingsDialogBody(stringResource(Res.string.settings_delete_data_body))
            Spacer(modifier = Modifier.height(20.dp))
            SettingsDialogAction(
                label = stringResource(Res.string.settings_delete_data_confirm),
                onClick = {
                    showDeleteDataDialog = false
                    onDeleteData()
                },
                modifier = Modifier.fillMaxWidth(),
                primary = false,
            )
            Spacer(modifier = Modifier.height(8.dp))
            SettingsDialogAction(
                label = stringResource(Res.string.settings_cancel),
                onClick = { showDeleteDataDialog = false },
                modifier = Modifier.fillMaxWidth(),
                primary = false,
            )
        }
    }

    if (showLogOutDialog) {
        NudgeySettingsDialog(
            title = stringResource(
                if (state.isGuest) {
                    Res.string.settings_guest_logout_title
                } else {
                    Res.string.settings_log_out_title
                },
            ),
            onDismiss = { showLogOutDialog = false },
        ) {
            SettingsDialogBody(
                stringResource(
                    if (state.isGuest) {
                        Res.string.settings_guest_logout_body
                    } else {
                        Res.string.settings_log_out_body
                    },
                ),
            )
            Spacer(modifier = Modifier.height(20.dp))
            if (state.isGuest) {
                SettingsDialogAction(
                    label = stringResource(Res.string.settings_guest_logout_create),
                    onClick = {
                        showLogOutDialog = false
                        onUpgradeGuest()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    primary = true,
                )
                Spacer(modifier = Modifier.height(8.dp))
                SettingsDialogAction(
                    label = stringResource(Res.string.settings_guest_logout_confirm),
                    onClick = {
                        showLogOutDialog = false
                        onSignOut()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    primary = false,
                )
            } else {
                SettingsDialogAction(
                    label = stringResource(Res.string.settings_log_out_confirm),
                    onClick = {
                        showLogOutDialog = false
                        onSignOut()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    primary = true,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            SettingsDialogAction(
                label = stringResource(Res.string.settings_cancel),
                onClick = { showLogOutDialog = false },
                modifier = Modifier.fillMaxWidth(),
                primary = false,
            )
        }
    }

    if (showDeleteAccountDialog) {
        NudgeySettingsDialog(
            title = stringResource(Res.string.settings_delete_account_title),
            onDismiss = { showDeleteAccountDialog = false },
        ) {
            SettingsDialogBody(stringResource(Res.string.settings_delete_account_body))
            Spacer(modifier = Modifier.height(20.dp))
            SettingsDialogAction(
                label = stringResource(Res.string.settings_delete_account_confirm),
                onClick = {
                    showDeleteAccountDialog = false
                    onDeleteAccount()
                },
                modifier = Modifier.fillMaxWidth(),
                primary = false,
            )
            Spacer(modifier = Modifier.height(8.dp))
            SettingsDialogAction(
                label = stringResource(Res.string.settings_cancel),
                onClick = { showDeleteAccountDialog = false },
                modifier = Modifier.fillMaxWidth(),
                primary = false,
            )
        }
    }

    when (dialog) {
        SettingsDialog.Premium -> SettingsPremiumDialog(onDismiss = { dialog = null })
        SettingsDialog.Notifications -> SettingsNotificationsDialog(
            granted = state.notificationPermissionGranted,
            onSendTest = onSendTestNotification,
            onOpenSystemSettings = {
                onOpenSystemNotificationSettings()
                dialog = null
            },
            onDismiss = { dialog = null },
        )
        SettingsDialog.Dnd -> SettingsActionInfoDialog(
            title = stringResource(Res.string.settings_dnd_dialog_title),
            body = stringResource(Res.string.settings_dnd_dialog_body),
            actionLabel = stringResource(Res.string.settings_dnd_open),
            onAction = {
                onOpenDndSettings()
                dialog = null
            },
            onDismiss = { dialog = null },
        )
        SettingsDialog.KeepFocus -> SettingsActionInfoDialog(
            title = stringResource(Res.string.settings_keep_dialog_title),
            body = stringResource(Res.string.settings_keep_dialog_body),
            actionLabel = stringResource(Res.string.settings_focus_mode),
            onAction = {
                onFocusModeClick()
                dialog = null
            },
            onDismiss = { dialog = null },
        )
        SettingsDialog.Appearance -> SettingsThemeDialog(
            selected = state.themeMode,
            onSelect = {
                onSelectTheme(it)
                dialog = null
            },
            onDismiss = { dialog = null },
        )
        SettingsDialog.Language -> SettingsLanguageDialog(
            languages = state.languages,
            selectedTag = state.selectedLanguageTag,
            onSelect = {
                onSelectLanguage(it)
                dialog = null
            },
            onDismiss = { dialog = null },
        )
        SettingsDialog.Backgrounds -> SettingsInfoDialog(
            title = stringResource(Res.string.settings_backgrounds_dialog_title),
            body = stringResource(Res.string.settings_backgrounds_dialog_body),
            onDismiss = { dialog = null },
        )
        SettingsDialog.Widgets -> SettingsInfoDialog(
            title = stringResource(Res.string.settings_widgets_dialog_title),
            body = stringResource(Res.string.settings_widgets_dialog_body),
            onDismiss = { dialog = null },
        )
        SettingsDialog.Privacy -> SettingsInfoDialog(
            title = stringResource(Res.string.settings_privacy_dialog_title),
            body = stringResource(Res.string.settings_privacy_dialog_body),
            onDismiss = { dialog = null },
        )
        SettingsDialog.Backup -> SettingsInfoDialog(
            title = stringResource(Res.string.settings_backup_dialog_title),
            body = stringResource(Res.string.settings_backup_dialog_body),
            onDismiss = { dialog = null },
        )
        SettingsDialog.About -> SettingsAboutDialog(
            state = state,
            onDismiss = { dialog = null },
        )
        SettingsDialog.Developer -> SettingsDeveloperDialog(
            state = state,
            onSetFeatureFlag = onSetFeatureFlag,
            onClearOverrides = onClearFeatureOverrides,
            onLogTestEvent = onLogTestEvent,
            onRecordNonFatalError = onRecordNonFatalError,
            onSimulateDeepLink = onSimulateDeepLink,
            onDismiss = { dialog = null },
        )
        null -> Unit
    }
}

private enum class SettingsDialog {
    Premium,
    Notifications,
    Dnd,
    KeepFocus,
    Appearance,
    Language,
    Backgrounds,
    Widgets,
    Privacy,
    Backup,
    About,
    Developer,
}

@Composable
private fun SettingsHero(onBack: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth().height(292.dp)) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(226.dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            SettingsColors.Lime.copy(alpha = 0.22f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
        Image(
            painter = painterResource(SettingsRes.drawable.settings_hero_bell),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopEnd,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .width(188.dp)
                .height(286.dp),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to SettingsColors.Background.copy(alpha = 0.82f),
                        0.46f to SettingsColors.Background.copy(alpha = 0.24f),
                        1f to Color.Transparent,
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .align(Alignment.BottomStart)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, SettingsColors.Background.copy(alpha = 0.96f)),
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
                .padding(start = 22.dp, end = 22.dp, bottom = 24.dp),
        ) {
            Text(
                text = stringResource(Res.string.settings_title),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    lineHeight = 42.sp,
                ),
                color = SettingsColors.Text,
            )
            Text(
                text = stringResource(Res.string.settings_hero_subtitle),
                modifier = Modifier.padding(top = 6.dp).width(250.dp),
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                color = SettingsColors.TextMuted,
            )
        }
    }
}

@Composable
private fun ProfilePreviewRow(
    name: String,
    email: String?,
    localAvatarPath: String?,
    photoUrl: String?,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(104.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(70.dp)
                .shadow(
                    elevation = 14.dp,
                    shape = CircleShape,
                    ambientColor = SettingsColors.Lime.copy(alpha = 0.28f),
                    spotColor = SettingsColors.Lime.copy(alpha = 0.22f),
                )
                .clip(CircleShape)
                .background(SettingsColors.Lime.copy(alpha = 0.08f))
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(
                        listOf(SettingsColors.Lime.copy(alpha = 0.85f), SettingsColors.Teal.copy(alpha = 0.45f)),
                    ),
                    shape = CircleShape,
                )
                .padding(3.dp)
                .clip(CircleShape),
        ) {
            ProfileAvatarImage(
                localPath = localAvatarPath,
                photoUrl = photoUrl,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 14.dp),
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 18.sp,
                    lineHeight = 23.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = SettingsColors.Text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = email ?: stringResource(Res.string.profile_tagline),
                modifier = Modifier.padding(top = 3.dp),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                color = SettingsColors.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(Res.string.profile_view),
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = SettingsColors.Lime,
            )
        }
        SettingsChevron()
    }
}

@Composable
private fun SettingsInfoDialog(
    title: String,
    body: String,
    onDismiss: () -> Unit,
) {
    NudgeySettingsDialog(title = title, onDismiss = onDismiss) {
        SettingsDialogBody(body)
        Spacer(modifier = Modifier.height(20.dp))
        SettingsDialogAction(
            label = stringResource(Res.string.settings_close),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun SettingsActionInfoDialog(
    title: String,
    body: String,
    actionLabel: String,
    onAction: () -> Unit,
    onDismiss: () -> Unit,
) {
    NudgeySettingsDialog(title = title, onDismiss = onDismiss) {
        SettingsDialogBody(body)
        Spacer(modifier = Modifier.height(20.dp))
        SettingsDialogAction(
            label = actionLabel,
            onClick = onAction,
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
private fun SettingsPremiumDialog(onDismiss: () -> Unit) {
    NudgeySettingsDialog(title = stringResource(Res.string.settings_premium_title), onDismiss = onDismiss) {
        SettingsDialogBody(stringResource(Res.string.settings_premium_dialog_body))
        Spacer(modifier = Modifier.height(16.dp))
        listOf(
            Res.string.settings_premium_benefit_1,
            Res.string.settings_premium_benefit_2,
            Res.string.settings_premium_benefit_3,
        ).forEach { res ->
            Row(
                modifier = Modifier.padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(SettingsColors.Lime.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = SettingsColors.Lime,
                        modifier = Modifier.size(14.dp),
                    )
                }
                Text(
                    text = stringResource(res),
                    modifier = Modifier.padding(start = 10.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SettingsColors.Text,
                )
            }
        }
        Spacer(modifier = Modifier.height(18.dp))
        SettingsDialogAction(
            label = stringResource(Res.string.settings_close),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun SettingsNotificationsDialog(
    granted: Boolean,
    onSendTest: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    NudgeySettingsDialog(title = stringResource(Res.string.settings_notifications_dialog_title), onDismiss = onDismiss) {
        SettingsDialogBody(stringResource(Res.string.settings_notifications_dialog_body))
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .nudgeyStaticGlass(
                    shape = RoundedCornerShape(14.dp),
                    tintTop = Color.White.copy(alpha = 0.08f),
                    tintBottom = Color.White.copy(alpha = 0.04f),
                    borderBrush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.16f),
                            SettingsColors.BorderSoft,
                        ),
                    ),
                    shadowRadius = 6.dp,
                    sheenAlpha = 0.06f,
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.settings_notifications_permission_label),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                color = SettingsColors.TextMuted,
            )
            Text(
                text = if (granted) {
                    stringResource(Res.string.settings_notifications_granted)
                } else {
                    stringResource(Res.string.settings_notifications_not_granted)
                },
                style = MaterialTheme.typography.labelMedium,
                color = if (granted) SettingsColors.Lime else SettingsColors.Coral,
            )
        }
        Spacer(modifier = Modifier.height(18.dp))
        SettingsDialogAction(
            label = stringResource(Res.string.settings_send_test_notification),
            onClick = onSendTest,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(8.dp))
        SettingsDialogAction(
            label = stringResource(Res.string.settings_open_system_settings),
            onClick = onOpenSystemSettings,
            modifier = Modifier.fillMaxWidth(),
            primary = false,
        )
        Spacer(modifier = Modifier.height(8.dp))
        SettingsDialogAction(
            label = stringResource(Res.string.settings_close),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
            primary = false,
        )
    }
}

@Composable
private fun SettingsThemeDialog(
    selected: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
    onDismiss: () -> Unit,
) {
    NudgeySettingsDialog(title = stringResource(Res.string.settings_theme_dialog_title), onDismiss = onDismiss) {
        ThemeMode.entries.forEach { mode ->
            SettingsChoiceRow(
                label = when (mode) {
                    ThemeMode.SYSTEM -> stringResource(Res.string.theme_system)
                    ThemeMode.LIGHT -> stringResource(Res.string.theme_light)
                    ThemeMode.DARK -> stringResource(Res.string.theme_dark)
                },
                selected = selected == mode,
                onClick = { onSelect(mode) },
            )
        }
    }
}

@Composable
private fun SettingsLanguageDialog(
    languages: List<AppLanguage>,
    selectedTag: String?,
    onSelect: (AppLanguage) -> Unit,
    onDismiss: () -> Unit,
) {
    NudgeySettingsDialog(title = stringResource(Res.string.settings_language_dialog_title), onDismiss = onDismiss) {
        languages.forEach { language ->
            SettingsChoiceRow(
                label = if (language.tag == null) {
                    stringResource(Res.string.language_system)
                } else {
                    language.displayName
                },
                supportingText = language.tag?.uppercase(),
                selected = selectedTag == language.tag,
                onClick = { onSelect(language) },
            )
        }
    }
}

@Composable
private fun SettingsAboutDialog(
    state: SettingsUiState,
    onDismiss: () -> Unit,
) {
    NudgeySettingsDialog(title = stringResource(Res.string.settings_about_dialog_title), onDismiss = onDismiss) {
        SettingsDialogBody(stringResource(Res.string.settings_about_dialog_body))
        Spacer(modifier = Modifier.height(16.dp))
        AboutLine(stringResource(Res.string.settings_about_auth), state.authModeName)
        AboutLine(stringResource(Res.string.settings_about_telemetry), state.telemetryModeName)
        AboutLine(stringResource(Res.string.settings_about_api), state.apiBaseUrl)
        Spacer(modifier = Modifier.height(18.dp))
        SettingsDialogAction(
            label = stringResource(Res.string.settings_close),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun AboutLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = SettingsColors.TextFaint)
        Text(
            value,
            modifier = Modifier.padding(start = 12.dp),
            style = MaterialTheme.typography.bodySmall,
            color = SettingsColors.TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SettingsDeveloperDialog(
    state: SettingsUiState,
    onSetFeatureFlag: (Feature, Boolean) -> Unit,
    onClearOverrides: () -> Unit,
    onLogTestEvent: () -> Unit,
    onRecordNonFatalError: () -> Unit,
    onSimulateDeepLink: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    NudgeySettingsDialog(title = stringResource(Res.string.settings_developer_dialog_title), onDismiss = onDismiss) {
        Text(
            text = stringResource(Res.string.settings_feature_flags),
            style = MaterialTheme.typography.labelMedium,
            color = SettingsColors.TextFaint,
        )
        state.featureFlags.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = row.enabled,
                        role = Role.Switch,
                        onValueChange = { onSetFeatureFlag(row.feature, it) },
                    )
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = row.feature.key,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SettingsColors.Text,
                    )
                    Text(
                        text = if (row.overridden) {
                            stringResource(Res.string.settings_overridden)
                        } else {
                            row.feature.description
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = SettingsColors.TextMuted,
                    )
                }
                SettingsSwitchIndicator(checked = row.enabled)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        SettingsDialogAction(
            label = stringResource(Res.string.settings_reset_flags),
            onClick = onClearOverrides,
            modifier = Modifier.fillMaxWidth(),
            primary = false,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(Res.string.settings_telemetry),
            style = MaterialTheme.typography.labelMedium,
            color = SettingsColors.TextFaint,
        )
        Spacer(modifier = Modifier.height(8.dp))
        SettingsDialogAction(
            label = stringResource(Res.string.settings_log_event),
            onClick = onLogTestEvent,
            modifier = Modifier.fillMaxWidth(),
            primary = false,
        )
        Spacer(modifier = Modifier.height(8.dp))
        SettingsDialogAction(
            label = stringResource(Res.string.settings_record_non_fatal),
            onClick = onRecordNonFatalError,
            modifier = Modifier.fillMaxWidth(),
            primary = false,
        )
        Spacer(modifier = Modifier.height(8.dp))
        SettingsDialogAction(
            label = stringResource(Res.string.settings_deep_link_home),
            onClick = { onSimulateDeepLink("nudgey://home") },
            modifier = Modifier.fillMaxWidth(),
            primary = false,
        )
        Spacer(modifier = Modifier.height(18.dp))
        SettingsDialogAction(
            label = stringResource(Res.string.settings_close),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
