package com.littlebridge.nudgey.feature.settings

import com.littlebridge.nudgey.core.designsystem.theme.nudgeySemanticColors

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Fence
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.MarkEmailUnread
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Login
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.common.AppLinks
import com.littlebridge.nudgey.core.common.LauncherIcon
import com.littlebridge.nudgey.core.common.LauncherIconController
import com.littlebridge.nudgey.core.common.UrlOpener
import com.littlebridge.nudgey.core.common.DeviceInfoProvider
import com.littlebridge.nudgey.core.domain.profile.OnboardingGoal
import com.littlebridge.nudgey.core.domain.backup.CsvImportPreview
import com.littlebridge.nudgey.core.designsystem.component.loader.NudgeyCircularLoader
import com.littlebridge.nudgey.core.designsystem.IntensityMode
import com.littlebridge.nudgey.core.designsystem.NudgeyHaptic
import com.littlebridge.nudgey.core.designsystem.rememberNudgeyHaptics
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.component.LocalNudgeyLowRam
import com.littlebridge.nudgey.core.designsystem.component.LocalWideContent
import com.littlebridge.nudgey.core.designsystem.component.NudgeyAmbientField
import com.littlebridge.nudgey.core.designsystem.component.nudgeyFocusRing
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStateEntrance
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.LocalNudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.NudgeyThemeBundles
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import com.littlebridge.nudgey.core.designsystem.theme.ThemeId
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themeMotif
import com.littlebridge.nudgey.core.designsystem.theme.themePainter
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.localization.AppLanguage
import com.littlebridge.nudgey.feature.settings.resources.Res as SettingsRes
import com.littlebridge.nudgey.feature.settings.resources.app_icon_classic
import com.littlebridge.nudgey.feature.settings.resources.app_icon_ocean
import com.littlebridge.nudgey.feature.settings.resources.settings_hero_bell
import com.littlebridge.nudgey.localization.*
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 0.dp,
    onFocusModeClick: () -> Unit = {},
    onOpenDndSettings: () -> Unit = {},
    initialRow: String? = null,
    onRowHandled: () -> Unit = {},
    dndAccessGranted: Boolean = false,
    onRefreshDndAccess: () -> Unit = {},
    onOpenSystemNotificationSettings: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onHelpClick: () -> Unit = {},
    onAppLimitsClick: () -> Unit = {},
    appLimitsEnabled: Boolean = false,
    appLimitsCount: Int = 0,
    onExportData: () -> Unit = {},
    onExportCsv: () -> Unit = {},
    onImportData: () -> Unit = {},
    importPreview: CsvImportPreview? = null,
    importing: Boolean = false,
    onConfirmImport: () -> Unit = {},
    onCancelImport: () -> Unit = {},
    onDeleteData: () -> Unit = {},
    onDeleteAccount: () -> Unit = {},
    onUpgradeGuest: () -> Unit = {},
    onSimulateDeepLink: (String) -> Unit = {},
    onTelemetryConsentChange: (Boolean) -> Unit = {},
    onboardingGoal: OnboardingGoal? = null,
    onGoalChange: (OnboardingGoal) -> Unit = {},
    streakDays: Int = 0,
    sessionsToday: Int = 0,
    bestStreakDays: Int = 0,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshNotificationPermission()
        viewModel.refreshNotificationDigest()
        onRefreshDndAccess()
    }
    SettingsContent(
        state = uiState,
        onFocusModeClick = onFocusModeClick,
        onOpenDndSettings = onOpenDndSettings,
        initialRow = initialRow,
        onRowHandled = onRowHandled,
        dndAccessGranted = dndAccessGranted,
        onOpenSystemNotificationSettings = onOpenSystemNotificationSettings,
        onRequestNotificationPermission = viewModel::requestNotificationPermission,
        onDigestEnabledChange = viewModel::setDigestEnabled,
        onDigestFrequencyChange = viewModel::setDigestFrequency,
        onDigestRemindersChange = viewModel::setDigestReminders,
        onDigestUpdatesChange = viewModel::setDigestUpdates,
        onDigestTipsChange = viewModel::setDigestTips,
        onProfileClick = onProfileClick,
        onHelpClick = onHelpClick,
        onAppLimitsClick = onAppLimitsClick,
        appLimitsEnabled = appLimitsEnabled,
        appLimitsCount = appLimitsCount,
        onExportData = onExportData,
        onExportCsv = onExportCsv,
        onImportData = onImportData,
        importPreview = importPreview,
        importing = importing,
        onConfirmImport = onConfirmImport,
        onCancelImport = onCancelImport,
        onDeleteData = onDeleteData,
        onDeleteAccount = onDeleteAccount,
        onUpgradeGuest = onUpgradeGuest,
        onSignOut = viewModel::signOut,
        onLogTestEvent = viewModel::logTestEvent,
        onRecordNonFatalError = viewModel::recordNonFatalError,
        onSetFeatureFlag = viewModel::setFeatureFlag,
        onClearFeatureOverrides = viewModel::clearFeatureOverrides,
        onSelectLanguage = viewModel::setLanguage,
        onSelectTheme = viewModel::setThemeChoice,
        onboardingGoal = onboardingGoal,
        onGoalChange = onGoalChange,
        streakDays = streakDays,
        sessionsToday = sessionsToday,
        bestStreakDays = bestStreakDays,
        onReduceMotionChange = viewModel::setReduceMotion,
        onHapticsChange = viewModel::setHapticsEnabled,
        onIntensityModeChange = viewModel::setIntensityMode,
        onSimulateDeepLink = onSimulateDeepLink,
        onTelemetryConsentChange = viewModel::setTelemetryConsent,
        bottomContentPadding = bottomContentPadding,
        modifier = modifier,
    )
}

@Composable
private fun SettingsContent(
    state: SettingsUiState,
    onFocusModeClick: () -> Unit,
    onOpenDndSettings: () -> Unit,
    initialRow: String?,
    onRowHandled: () -> Unit,
    dndAccessGranted: Boolean,
    onOpenSystemNotificationSettings: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onDigestEnabledChange: (Boolean) -> Unit,
    onDigestFrequencyChange: (com.littlebridge.nudgey.core.domain.notification.NotificationDigestFrequency) -> Unit,
    onDigestRemindersChange: (Boolean) -> Unit,
    onDigestUpdatesChange: (Boolean) -> Unit,
    onDigestTipsChange: (Boolean) -> Unit,
    onProfileClick: () -> Unit,
    onHelpClick: () -> Unit,
    onAppLimitsClick: () -> Unit,
    appLimitsEnabled: Boolean,
    appLimitsCount: Int,
    onExportData: () -> Unit,
    onExportCsv: () -> Unit,
    onImportData: () -> Unit,
    importPreview: CsvImportPreview?,
    importing: Boolean,
    onConfirmImport: () -> Unit,
    onCancelImport: () -> Unit,
    onDeleteData: () -> Unit,
    onDeleteAccount: () -> Unit,
    onUpgradeGuest: () -> Unit,
    onSignOut: () -> Unit,
    onLogTestEvent: () -> Unit,
    onRecordNonFatalError: () -> Unit,
    onSetFeatureFlag: (Feature, Boolean) -> Unit,
    onClearFeatureOverrides: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTheme: (ThemeChoice) -> Unit,
    onboardingGoal: OnboardingGoal?,
    onGoalChange: (OnboardingGoal) -> Unit,
    streakDays: Int,
    sessionsToday: Int,
    bestStreakDays: Int,
    onReduceMotionChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onIntensityModeChange: (IntensityMode) -> Unit,
    onSimulateDeepLink: (String) -> Unit,
    onTelemetryConsentChange: (Boolean) -> Unit,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier,
) {
    val urlOpener = koinInject<UrlOpener>()
    val deviceInfo = koinInject<DeviceInfoProvider>()

    var dialog by remember { mutableStateOf<SettingsDialog?>(null) }
    var showDeleteDataDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var showLogOutDialog by remember { mutableStateOf(false) }
    val palette = nudgeyTheme().palette
    val haptics = rememberNudgeyHaptics()
    val accountName = state.accountName?.takeIf { it.isNotBlank() }
        ?: state.accountEmail?.substringBefore('@')?.takeIf { it.isNotBlank() }
        ?: stringResource(Res.string.profile_guest_name)
    var query by rememberSaveable { mutableStateOf("") }
    var recentIds by rememberSaveable { mutableStateOf(emptyList<String>()) }

    val openRow: (String) -> Unit = { id ->
        recentIds = (listOf(id) + recentIds).distinct().take(3)
        when (id) {
            "appearance" -> dialog = SettingsDialog.Appearance
            "goal" -> dialog = SettingsDialog.Goal
            "language" -> dialog = SettingsDialog.Language
            "notifications" -> dialog = SettingsDialog.Notifications
            "dnd" -> dialog = SettingsDialog.Dnd
            "about", "licences", "privacy", "terms", "support" -> dialog = SettingsDialog.About
            "accessibility" -> dialog = SettingsDialog.Accessibility
            "dataPrivacy" -> dialog = SettingsDialog.DataPrivacy
            "developer" -> if (state.debugTools) dialog = SettingsDialog.Developer
            "profile" -> onProfileClick()
            "help" -> onHelpClick()
            "appLimits" -> onAppLimitsClick()
            "focus" -> onFocusModeClick()
            "export" -> onExportData()
            "exportCsv" -> onExportCsv()
            "import" -> onImportData()
            "deleteData" -> showDeleteDataDialog = true
            "deleteAccount" -> showDeleteAccountDialog = true
            "logout" -> showLogOutDialog = true
        }
    }
    // The static entry graph is rebuilt only when a dynamic flag changes;
    // query filtering still runs on each query change.
    val openRowRef = rememberUpdatedState(openRow)
    val searchEntries = remember(state.isGuest) { listOf(
        SettingsSearchEntry(
            id = "appearance",
            titleRes = Res.string.settings_appearance,
            synonyms = "theme dark mode light mode colours colors color icon launcher",
            action = { openRowRef.value("appearance") },
        ),
        SettingsSearchEntry(
            id = "language",
            titleRes = Res.string.settings_language,
            synonyms = "language locale English Hindi Spanish translation",
            action = { openRowRef.value("language") },
        ),
        SettingsSearchEntry(
            id = "notifications",
            titleRes = Res.string.settings_notifications_title,
            synonyms = "notifications alerts reminders permission digest quiet hours",
            action = { openRowRef.value("notifications") },
        ),
        SettingsSearchEntry(
            id = "dnd",
            titleRes = Res.string.settings_dnd_title,
            synonyms = "do not disturb silence focus interruptions",
            action = { openRowRef.value("dnd") },
        ),
        SettingsSearchEntry(
            id = "focus",
            titleRes = Res.string.settings_focus_mode,
            synonyms = "focus mode timer session goals",
            action = { openRowRef.value("focus") },
        ),
        SettingsSearchEntry(
            id = "goal",
            titleRes = Res.string.onboarding_goal_title,
            synonyms = "intention personal plan daily focus goal onboarding",
            action = { openRowRef.value("goal") },
        ),
        SettingsSearchEntry(
            id = "profile",
            titleRes = Res.string.profile_details_title,
            synonyms = "profile account name avatar photo email",
            action = { openRowRef.value("profile") },
        ),
        SettingsSearchEntry(
            id = "accessibility",
            titleRes = Res.string.settings_accessibility,
            synonyms = "reduce motion animation haptics vibration accessibility calm intensity streak numbers",
            action = { openRowRef.value("accessibility") },
        ),
        SettingsSearchEntry(
            id = "dataPrivacy",
            titleRes = Res.string.settings_data_privacy,
            synonyms = "data privacy telemetry analytics export backup import restore delete data account csv json",
            action = { openRowRef.value("dataPrivacy") },
        ),
        SettingsSearchEntry(
            id = "export",
            titleRes = Res.string.settings_export_data,
            synonyms = "export backup download data json",
            action = { openRowRef.value("export") },
        ),
        SettingsSearchEntry(
            id = "exportCsv",
            titleRes = Res.string.settings_export_csv,
            synonyms = "csv spreadsheet sessions journal export backup",
            action = { openRowRef.value("exportCsv") },
        ),
        SettingsSearchEntry(
            id = "import",
            titleRes = Res.string.settings_import_data,
            synonyms = "import restore csv json backup upload",
            action = { openRowRef.value("import") },
        ),
        SettingsSearchEntry(
            id = "deleteData",
            titleRes = Res.string.settings_delete_data_title,
            synonyms = "delete data erase clear remove all",
            action = { openRowRef.value("deleteData") },
        ),
        SettingsSearchEntry(
            id = "deleteAccount",
            titleRes = Res.string.settings_delete_account_title,
            synonyms = "delete account close remove",
            action = { openRowRef.value("deleteAccount") },
        ),
        SettingsSearchEntry(
            id = "logout",
            titleRes = if (state.isGuest) Res.string.settings_guest_delete_local
            else Res.string.settings_log_out,
            synonyms = if (state.isGuest) {
                "delete local data remove guest progress erase device log out sign out"
            } else {
                "log out sign out leave account"
            },
            action = { openRowRef.value("logout") },
        ),
        SettingsSearchEntry(
            id = "help",
            titleRes = Res.string.help_title,
            synonyms = "help faq support article how to sync privacy",
            action = { openRowRef.value("help") },
        ),
        SettingsSearchEntry(
            id = "about",
            titleRes = Res.string.settings_about_row,
            synonyms = "about version build licences legal privacy terms support diagnostics",
            action = { openRowRef.value("about") },
        ),
    ) }
    val allEntries = remember(searchEntries, appLimitsEnabled, state.debugTools) {
        searchEntries + if (appLimitsEnabled) {
            listOf(
                SettingsSearchEntry(
                    id = "appLimits",
                    titleRes = Res.string.app_limits_title,
                    synonyms = "screen time doomscroll block instagram tiktok limits",
                    action = { openRowRef.value("appLimits") },
                ),
            )
        } else {
            emptyList()
        } + if (state.debugTools) {
            listOf(
                SettingsSearchEntry(
                    id = "developer",
                    titleRes = Res.string.settings_developer,
                    synonyms = "developer debug feature flags diagnostics test events",
                    action = { openRowRef.value("developer") },
                ),
            )
        } else {
            emptyList()
        }
    }
    val filteredEntries = if (query.isBlank()) {
        emptyList()
    } else {
        allEntries.filter { entry ->
            entry.matches(query, stringResource(entry.titleRes))
        }
    }
    val recentEntries = recentIds.mapNotNull { id -> allEntries.firstOrNull { it.id == id } }
    LaunchedEffect(initialRow) {
        val row = initialRow ?: return@LaunchedEffect
        openRow(row)
        onRowHandled()
    }
    val tune = settingsTuneFor(
        limitsAvailable = appLimitsEnabled,
        limitsConfigured = appLimitsCount > 0,
        notificationGranted = state.notificationPermissionGranted,
        dndGranted = dndAccessGranted,
        hasGoal = onboardingGoal != null,
    )

    SettingsPage(modifier = modifier, bottomContentPadding = bottomContentPadding) {
        SettingsHero(
            tuned = tune.tunedCount,
            total = tune.total,
        )
        val wide = LocalWideContent.current
        Column(modifier = Modifier.padding(horizontal = NudgeySpacing.XLarge)) {
            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
            if (!tune.isComplete) {
                SettingsTuneTrack(
                    tune = tune,
                    onLimits = onAppLimitsClick,
                    onNotifications = { dialog = SettingsDialog.Notifications },
                    onDnd = { dialog = SettingsDialog.Dnd },
                    onGoal = { dialog = SettingsDialog.Goal },
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
            }
            SettingsSearchField(
                query = query,
                onQueryChange = { query = it },
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
            if (query.isNotBlank()) {
                SettingsSearchResults(
                    entries = filteredEntries,
                    query = query,
                )
            } else {
                if (recentEntries.isNotEmpty()) {
                    SettingsSectionLabel(
                        text = stringResource(Res.string.settings_recent),
                        modifier = Modifier.semantics { heading() },
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                    GlassSection(modifier = Modifier.fillMaxWidth()) {
                        recentEntries.forEachIndexed { index, entry ->
                            SettingsRow(
                                title = stringResource(entry.titleRes),
                                onClick = entry.action,
                                leading = {
                                    Icon(
                                        imageVector = Icons.Outlined.Search,
                                        contentDescription = null,
                                        tint = nudgeySemanticColors().textMuted,
                                        modifier = Modifier.size(20.dp),
                                    )
                                },
                                modifier = Modifier.testTag("settings_recent_${entry.id}"),
                            )
                            if (index != recentEntries.lastIndex) SettingsDivider()
                        }
                    }
                    Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                }
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (wide) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_wide"),
                    horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.XXLarge),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_left_column"),
                    ) {
                        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                        SettingsAccountSection(
                            state = state,
                            accountName = accountName,
                            streakDays = streakDays,
                            sessionsToday = sessionsToday,
                            bestStreakDays = bestStreakDays,
                            onProfileClick = onProfileClick,
                            onUpgradeGuest = onUpgradeGuest,
                            onLogOutRequest = { showLogOutDialog = true },
                        )
                        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                        SettingsFocusExperienceSection(
                            onFocusModeClick = onFocusModeClick,
                            onNotificationsClick = { dialog = SettingsDialog.Notifications },
                            onDndClick = { dialog = SettingsDialog.Dnd },
                            dndAccessGranted = dndAccessGranted,
                            notificationGranted = state.notificationPermissionGranted,
                            appLimitsEnabled = appLimitsEnabled,
                            onAppLimitsClick = onAppLimitsClick,
                        )
                        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                        SettingsPersonalizationSection(
                            themesFeatureEnabled = state.themesFeatureEnabled,
                            themeChoice = state.themeChoice,
                            onAppearanceClick = { dialog = SettingsDialog.Appearance },
                            goalLabel = goalLabel(onboardingGoal),
                            onGoalClick = { dialog = SettingsDialog.Goal },
                            onLanguageClick = { dialog = SettingsDialog.Language },
                        )
                        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                        SettingsAccessibilitySection(
                            onClick = { dialog = SettingsDialog.Accessibility },
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_right_column"),
                    ) {
                        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                        SettingsDataPrivacySection(
                            onClick = { dialog = SettingsDialog.DataPrivacy },
                        )
                        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                        SettingsAboutSection(
                            debugTools = state.debugTools,
                            onHelpClick = onHelpClick,
                            onAboutClick = { dialog = SettingsDialog.About },
                            onDeveloperClick = { dialog = SettingsDialog.Developer },
                        )
                        Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
                        SettingsBrandFooter()
                        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                    SettingsAccountSection(
                        state = state,
                        accountName = accountName,
                        streakDays = streakDays,
                        sessionsToday = sessionsToday,
                        bestStreakDays = bestStreakDays,
                        onProfileClick = onProfileClick,
                        onUpgradeGuest = onUpgradeGuest,
                        onLogOutRequest = { showLogOutDialog = true },
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                    SettingsFocusExperienceSection(
                        onFocusModeClick = onFocusModeClick,
                        onNotificationsClick = { dialog = SettingsDialog.Notifications },
                        onDndClick = { dialog = SettingsDialog.Dnd },
                        dndAccessGranted = dndAccessGranted,
                        notificationGranted = state.notificationPermissionGranted,
                        appLimitsEnabled = appLimitsEnabled,
                        onAppLimitsClick = onAppLimitsClick,
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                    SettingsPersonalizationSection(
                        themesFeatureEnabled = state.themesFeatureEnabled,
                        themeChoice = state.themeChoice,
                        onAppearanceClick = { dialog = SettingsDialog.Appearance },
                        goalLabel = goalLabel(onboardingGoal),
                        onGoalClick = { dialog = SettingsDialog.Goal },
                        onLanguageClick = { dialog = SettingsDialog.Language },
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                    SettingsAccessibilitySection(
                        onClick = { dialog = SettingsDialog.Accessibility },
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                    SettingsDataPrivacySection(
                        onClick = { dialog = SettingsDialog.DataPrivacy },
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                    SettingsAboutSection(
                        debugTools = state.debugTools,
                        onHelpClick = onHelpClick,
                        onAboutClick = { dialog = SettingsDialog.About },
                        onDeveloperClick = { dialog = SettingsDialog.Developer },
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
                    SettingsBrandFooter()
                    Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                }
            }
        }
                }
            }
        }

    if (importPreview != null) {
        NudgeySettingsDialog(
            title = stringResource(Res.string.settings_import_preview_title),
            onDismiss = onCancelImport,
        ) {
            SettingsDialogBody(
                stringResource(
                    Res.string.settings_import_preview_body,
                    importPreview.format,
                    importPreview.sessions,
                    importPreview.reflections,
                    importPreview.duplicates,
                    importPreview.invalid,
                ),
            )
            if (importPreview.issues.isNotEmpty()) {
                Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                importPreview.issues.take(3).forEach { issue ->
                    Text(
                        text = stringResource(
                            Res.string.settings_import_issue,
                            issue.row,
                            issue.message,
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = nudgeySemanticColors().coral,
                    )
                }
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
            if (importing) {
                NudgeyCircularLoader(
                    modifier = Modifier
                        .padding(bottom = NudgeySpacing.Small)
                        .nudgeyStateEntrance(),
                )
            }
            SettingsDialogAction(
                label = stringResource(Res.string.settings_cancel),
                onClick = onCancelImport,
                modifier = Modifier.fillMaxWidth(),
                primary = false,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            SettingsDialogAction(
                label = stringResource(Res.string.settings_import_confirm),
                onClick = onConfirmImport,
                modifier = Modifier.fillMaxWidth(),
                primary = true,
                enabled = importPreview.canImport,
            )
        }
    }

    if (showDeleteDataDialog) {
        NudgeySettingsDialog(
            title = stringResource(Res.string.settings_delete_data_title),
            onDismiss = { showDeleteDataDialog = false },
        ) {
            SettingsDialogBody(stringResource(Res.string.settings_delete_data_body))
            Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
            SettingsDialogAction(
                label = stringResource(Res.string.settings_cancel),
                onClick = { showDeleteDataDialog = false },
                modifier = Modifier.fillMaxWidth(),
                primary = false,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            SettingsDialogAction(
                label = stringResource(Res.string.settings_delete_data_confirm),
                onClick = {
                    haptics.perform(NudgeyHaptic.DESTRUCTIVE_CONFIRM)
                    showDeleteDataDialog = false
                    onDeleteData()
                },
                modifier = Modifier.fillMaxWidth(),
                primary = true,
                destructive = true,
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
            Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
            SettingsDialogAction(
                label = stringResource(Res.string.settings_cancel),
                onClick = { showLogOutDialog = false },
                modifier = Modifier.fillMaxWidth(),
                primary = false,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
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
                Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                SettingsDialogAction(
                    label = stringResource(Res.string.settings_guest_logout_confirm),
                    onClick = {
                        showLogOutDialog = false
                        onSignOut()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    primary = false,
                    destructive = true,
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
        }
    }

    if (showDeleteAccountDialog) {
        NudgeySettingsDialog(
            title = stringResource(Res.string.settings_delete_account_title),
            onDismiss = { showDeleteAccountDialog = false },
        ) {
            SettingsDialogBody(stringResource(Res.string.settings_delete_account_body))
            Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
            SettingsDialogAction(
                label = stringResource(Res.string.settings_cancel),
                onClick = { showDeleteAccountDialog = false },
                modifier = Modifier.fillMaxWidth(),
                primary = false,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            SettingsDialogAction(
                label = stringResource(Res.string.settings_delete_account_confirm),
                onClick = {
                    haptics.perform(NudgeyHaptic.DESTRUCTIVE_CONFIRM)
                    showDeleteAccountDialog = false
                    onDeleteAccount()
                },
                modifier = Modifier.fillMaxWidth(),
                primary = true,
                destructive = true,
            )
        }
    }

    when (dialog) {
        SettingsDialog.Notifications -> SettingsNotificationsDialog(
            granted = state.notificationPermissionGranted,
            requestable = state.notificationPermissionRequestable,
            onRequestPermission = onRequestNotificationPermission,
            onOpenSystemSettings = onOpenSystemNotificationSettings,
            digest = state.notificationDigest,
            onDigestEnabledChange = onDigestEnabledChange,
            onDigestFrequencyChange = onDigestFrequencyChange,
            onDigestRemindersChange = onDigestRemindersChange,
            onDigestUpdatesChange = onDigestUpdatesChange,
            onDigestTipsChange = onDigestTipsChange,
            onDismiss = { dialog = null },
        )
        SettingsDialog.Dnd -> SettingsActionInfoDialog(
            title = stringResource(Res.string.settings_dnd_dialog_title),
            body = stringResource(
                if (dndAccessGranted) Res.string.settings_dnd_dialog_granted
                else Res.string.settings_dnd_dialog_body,
            ),
            actionLabel = stringResource(
                if (dndAccessGranted) Res.string.settings_dnd_open
                else Res.string.settings_dnd_open_denied,
            ),
            onAction = {
                onOpenDndSettings()
                dialog = null
            },
            onDismiss = { dialog = null },
        )
        SettingsDialog.Appearance -> SettingsThemeDialog(
            selected = state.themeChoice,
            onCommit = onSelectTheme,
            onDismiss = { dialog = null },
        )
        SettingsDialog.Goal -> SettingsGoalDialog(
            selected = onboardingGoal,
            onSelect = {
                onGoalChange(it)
                dialog = null
            },
            onDismiss = { dialog = null },
        )
        SettingsDialog.Accessibility -> SettingsAccessibilityDialog(
            reduceMotion = state.reduceMotion,
            hapticsEnabled = state.hapticsEnabled,
            intensityMode = state.intensityMode,
            onReduceMotionChange = onReduceMotionChange,
            onHapticsChange = onHapticsChange,
            onIntensityModeChange = onIntensityModeChange,
            onDismiss = { dialog = null },
        )
        SettingsDialog.DataPrivacy -> SettingsDataPrivacyDialog(
            telemetryConsentGranted = state.telemetryConsentGranted,
            onTelemetryConsentChange = onTelemetryConsentChange,
            onExportData = onExportData,
            onExportCsv = onExportCsv,
            onImportData = onImportData,
            onDeleteDataRequest = { showDeleteDataDialog = true },
            onDeleteAccountRequest = { showDeleteAccountDialog = true },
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
        SettingsDialog.About -> SettingsAboutDialog(
            versionName = deviceInfo.appVersionName,
            versionCode = deviceInfo.appVersionCode,
            platform = deviceInfo.platform,
            locale = deviceInfo.locale,
            theme = themeChoiceLabel(state.themeChoice),
            onPrivacy = { urlOpener.open(AppLinks.PRIVACY) },
            onTerms = { urlOpener.open(AppLinks.TERMS) },
            onSupport = { urlOpener.open(AppLinks.supportMailto()) },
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
    Notifications,
    Dnd,
    Appearance,
    Goal,
    Accessibility,
    DataPrivacy,
    Language,
    About,
    Developer,
}

private data class SettingsSearchEntry(
    val id: String,
    // Resource ID instead of a resolved String so the cached graph stays
    // locale-correct and can be built without composable calls.
    val titleRes: StringResource,
    val synonyms: String,
    val action: () -> Unit,
) {
    fun matches(query: String, title: String): Boolean {
        val q = query.trim()
        return q.isNotBlank() &&
            (title.contains(q, ignoreCase = true) || synonyms.contains(q, ignoreCase = true))
    }
}

@Composable
private fun SettingsSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    val searchHint = stringResource(Res.string.settings_search_hint)
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_search")
            // Placeholder-only fields lose their name once text is entered; a
            // persistent content description keeps the field identifiable.
            .semantics { contentDescription = searchHint },
        singleLine = true,
        shape = RoundedCornerShape(NudgeyRadius.Medium),
        placeholder = {
            Text(
                text = stringResource(Res.string.settings_search_hint),
                color = nudgeySemanticColors().textFaint,
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = nudgeySemanticColors().textMuted,
            )
        },
        trailingIcon = if (query.isNotEmpty()) {
            {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(Res.string.settings_search_clear),
                        tint = nudgeySemanticColors().textMuted,
                    )
                }
            }
        } else {
            null
        },
    )
}

@Composable
private fun SettingsSearchResults(
    entries: List<SettingsSearchEntry>,
    query: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_search_results"),
    ) {
        if (entries.isEmpty()) {
            Box(modifier = Modifier.nudgeyStateEntrance()) {
                SettingsDialogBody(stringResource(Res.string.settings_search_empty))
            }
        } else {
            GlassSection(modifier = Modifier.fillMaxWidth()) {
                entries.forEachIndexed { index, entry ->
                    SettingsRow(
                        title = stringResource(entry.titleRes),
                        onClick = entry.action,
                        leading = {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = null,
                                tint = nudgeySemanticColors().textMuted,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                        modifier = Modifier.testTag("settings_search_result_${entry.id}"),
                    )
                    if (index != entries.lastIndex) SettingsDivider()
                }
            }
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
    }
}

@Composable
private fun SettingsAccessibilityDialog(
    reduceMotion: Boolean,
    hapticsEnabled: Boolean,
    intensityMode: IntensityMode,
    onReduceMotionChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onIntensityModeChange: (IntensityMode) -> Unit,
    onDismiss: () -> Unit,
) {
    NudgeySettingsDialog(
        title = stringResource(Res.string.settings_accessibility),
        onDismiss = onDismiss,
    ) {
        SettingsToggleRow(
            title = stringResource(Res.string.settings_reduce_motion),
            subtitle = stringResource(Res.string.settings_reduce_motion_desc),
            checked = reduceMotion,
            onCheckedChange = onReduceMotionChange,
            modifier = Modifier.testTag("settings_reduce_motion"),
            leading = {
                Icon(
                    imageVector = Icons.Outlined.AccessibilityNew,
                    contentDescription = null,
                    tint = nudgeySemanticColors().teal,
                    modifier = Modifier.size(20.dp),
                )
            },
        )
        SettingsDivider()
        SettingsToggleRow(
            title = stringResource(Res.string.settings_intensity_mode),
            subtitle = stringResource(Res.string.settings_intensity_mode_desc),
            checked = intensityMode == IntensityMode.CALM,
            onCheckedChange = { calm ->
                onIntensityModeChange(if (calm) IntensityMode.CALM else IntensityMode.INTENSE)
            },
            modifier = Modifier.testTag("settings_intensity_mode"),
            leading = {
                Icon(
                    imageVector = Icons.Outlined.Eco,
                    contentDescription = null,
                    tint = nudgeySemanticColors().lime,
                    modifier = Modifier.size(20.dp),
                )
            },
        )
        SettingsDivider()
        SettingsToggleRow(
            title = stringResource(Res.string.settings_haptics),
            subtitle = stringResource(Res.string.settings_haptics_desc),
            checked = hapticsEnabled,
            onCheckedChange = onHapticsChange,
            modifier = Modifier.testTag("settings_haptics"),
            leading = {
                Icon(
                    imageVector = Icons.Outlined.TouchApp,
                    contentDescription = null,
                    tint = nudgeySemanticColors().lime,
                    modifier = Modifier.size(20.dp),
                )
            },
        )
        SettingsDivider()
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        SettingsAccessibilityPreviewStrip(reduceMotion = reduceMotion)
    }
}

@Composable
private fun SettingsHero(
    tuned: Int,
    total: Int,
) {
    val theme = nudgeyTheme()
    val isOcean = theme.id.isOcean
    val usesGear = isOcean || theme.id == ThemeId.FOREST || theme.id.isFire
    val palette = theme.palette
    val fontScale = LocalDensity.current.fontScale
    val hideArt = fontScale > 1.5f
    val heroHeight = if (hideArt) {
        196.dp + 132.dp * (fontScale - 1.5f)
    } else {
        152.dp + 48.dp * (fontScale - 1f).coerceAtLeast(0f)
    }
    Box(modifier = Modifier.fillMaxWidth().height(heroHeight)) {
        if (!hideArt) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(138.dp)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                (if (usesGear) palette.accent else nudgeySemanticColors().lime).copy(alpha = 0.20f),
                                Color.Transparent,
                            ),
                        ),
                    ),
            )
            if (usesGear) {
                SettingsHeroGear(
                    isOcean = isOcean,
                    tuned = tuned,
                    total = total,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 8.dp, end = 2.dp)
                        .size(132.dp),
                )
            } else {
                Image(
                    painter = themePainter(ThemeAssetSlot.SETTINGS_HERO_BELL, SettingsRes.drawable.settings_hero_bell),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopEnd,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .width(112.dp)
                        .height(150.dp),
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to nudgeySemanticColors().background.copy(alpha = 0.86f),
                        0.55f to nudgeySemanticColors().background.copy(alpha = 0.30f),
                        1f to Color.Transparent,
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .align(Alignment.BottomStart)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, nudgeySemanticColors().background.copy(alpha = 0.96f)),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(
                    start = NudgeySpacing.XXLarge,
                    end = if (hideArt) NudgeySpacing.XXLarge else 106.dp,
                    bottom = NudgeySpacing.Medium,
                ),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (usesGear) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(palette.accent.copy(alpha = 0.14f))
                            .border(1.dp, palette.accent.copy(alpha = 0.38f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(NudgeySpacing.Small))
                }
                Text(
                    text = stringResource(Res.string.settings_title),
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        lineHeight = 32.sp,
                    ),
                    color = nudgeySemanticColors().text,
                    maxLines = if (fontScale > 1.2f) 2 else 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = stringResource(Res.string.settings_hero_subtitle),
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                color = nudgeySemanticColors().textMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            SettingsHarmonyChip(
                tuned = tuned,
                total = total,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}

/**
 * The large Settings hero orrery. The gear turns slowly in Forest and Ocean;
 * Forest gets a ring of orbiting leaf glyphs, Ocean keeps its water whirlpool.
 * A four-tick harmony arc wraps the gear, filled by the tuned capability count.
 * Reduced motion or low-RAM freezes every turn, and the arc stays readable.
 */
@Composable
private fun SettingsHeroGear(
    isOcean: Boolean,
    tuned: Int,
    total: Int,
    modifier: Modifier = Modifier,
) {
    val theme = nudgeyTheme()
    val palette = theme.palette
    val isFire = theme.id.isFire
    val reduceMotion = rememberReduceMotion()
    val lowRam = LocalNudgeyLowRam.current
    val animate = !reduceMotion && !lowRam
    val transition = rememberInfiniteTransition(label = "settingsHeroGear")
    // Hold the animation State rather than delegating it: reading `.value` only
    // inside graphicsLayer/Canvas keeps each tick off the composition path.
    val gearRotation = if (animate) {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = NudgeyMotion.Ambient.Drift,
                    easing = NudgeyMotion.Linear,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "settingsHeroGearRotation",
        )
    } else {
        null
    }
    val orbitRotation = if (animate) {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = NudgeyMotion.Ambient.MediumLoop,
                    easing = NudgeyMotion.Linear,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "settingsHeroOrbit",
        )
    } else {
        null
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Image(
            painter = themePainter(
                ThemeAssetSlot.SETTINGS_HERO_GEAR,
                SettingsRes.drawable.settings_hero_bell,
            ),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { rotationZ = gearRotation?.value ?: 0f },
        )
        if (isOcean) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = size.minDimension
                withTransform({ rotate(orbitRotation?.value ?: 20f, pivot = center) }) {
                    repeat(3) { index ->
                        val ringRadius = radius * (0.35f + index * 0.05f)
                        val start = -24f + index * 125f
                        val sweep = 205f
                        drawArc(
                            color = palette.textHigh.copy(alpha = 0.23f - index * 0.05f),
                            startAngle = start,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = Offset(center.x - ringRadius, center.y - ringRadius),
                            size = Size(ringRadius * 2f, ringRadius * 2f),
                            style = Stroke(
                                width = 1.5.dp.toPx(),
                                cap = StrokeCap.Round,
                            ),
                        )
                        val tip = Math.toRadians((start + sweep).toDouble())
                        drawCircle(
                            color = palette.accentInk.copy(alpha = 0.55f - index * 0.10f),
                            radius = (2.8f - index * 0.45f).dp.toPx(),
                            center = Offset(
                                x = center.x + cos(tip).toFloat() * ringRadius,
                                y = center.y + sin(tip).toFloat() * ringRadius,
                            ),
                        )
                    }
                }
            }
        } else if (isFire) {
            // Ember: a quiet ring of sparks orbiting the gear, not leaves.
            Canvas(modifier = Modifier.fillMaxSize()) {
                val orbitRadius = size.minDimension * 0.40f
                withTransform({ rotate(orbitRotation?.value ?: 0f, pivot = center) }) {
                    drawCircle(
                        color = palette.accent.copy(alpha = 0.14f),
                        radius = orbitRadius,
                        center = center,
                        style = Stroke(width = 1.dp.toPx()),
                    )
                    repeat(6) { index ->
                        val radians = Math.toRadians((index * 60f).toDouble())
                        drawCircle(
                            color = if (index % 2 == 0) {
                                palette.accentTertiary
                            } else {
                                palette.accent
                            }.copy(alpha = 0.44f + (index % 2) * 0.22f),
                            radius = (2.4f + (index % 3) * 0.6f).dp.toPx(),
                            center = Offset(
                                x = center.x + cos(radians).toFloat() * orbitRadius,
                                y = center.y + sin(radians).toFloat() * orbitRadius,
                            ),
                        )
                    }
                }
            }
        } else {
            // Forest: a quiet ring of leaf glyphs orbiting the gear.
            Canvas(modifier = Modifier.fillMaxSize()) {
                val orbitRadius = size.minDimension * 0.40f
                withTransform({ rotate(orbitRotation?.value ?: 0f, pivot = center) }) {
                    drawCircle(
                        color = palette.accent.copy(alpha = 0.12f),
                        radius = orbitRadius,
                        center = center,
                        style = Stroke(width = 1.dp.toPx()),
                    )
                    val leafWidth = 7.dp.toPx()
                    val leafHeight = 13.dp.toPx()
                    repeat(6) { index ->
                        val angle = index * 60f
                        val radians = Math.toRadians(angle.toDouble())
                        val leafCenter = Offset(
                            x = center.x + cos(radians).toFloat() * orbitRadius,
                            y = center.y + sin(radians).toFloat() * orbitRadius,
                        )
                        withTransform({ rotate(angle + 90f, pivot = leafCenter) }) {
                            drawOval(
                                color = palette.accent.copy(alpha = 0.42f + (index % 2) * 0.20f),
                                topLeft = Offset(
                                    leafCenter.x - leafWidth / 2f,
                                    leafCenter.y - leafHeight / 2f,
                                ),
                                size = Size(leafWidth, leafHeight),
                            )
                        }
                    }
                }
            }
        }
        // Harmony arc: one segment per capability, filled from the left.
        Canvas(modifier = Modifier.fillMaxSize()) {
            val safeTotal = total.coerceAtLeast(0)
            if (safeTotal == 0) return@Canvas
            val safeTuned = tuned.coerceIn(0, safeTotal)
            val arcRadius = size.minDimension * 0.44f
            val topLeft = Offset(center.x - arcRadius, center.y - arcRadius)
            val arcSize = Size(arcRadius * 2f, arcRadius * 2f)
            val gap = 12f
            val segment = 360f / safeTotal
            repeat(safeTotal) { index ->
                val start = -90f + index * segment + gap / 2f
                val sweep = segment - gap
                drawArc(
                    color = palette.glassBorderTop.copy(alpha = 0.55f),
                    startAngle = start,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                )
                if (index < safeTuned) {
                    drawArc(
                        color = palette.accent.copy(alpha = 0.22f),
                        startAngle = start,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round),
                    )
                    drawArc(
                        color = palette.accent,
                        startAngle = start,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfilePreviewRow(
    name: String,
    email: String?,
    localAvatarPath: String?,
    photoUrl: String?,
    streakDays: Int,
    sessionsToday: Int,
    bestStreakDays: Int,
    onClick: () -> Unit,
) {
    val largeText = LocalDensity.current.fontScale > 1.15f
    // Passport ring colors are captured for the draw scope below; the ring
    // itself is computed from the values passed in, never from a clock.
    val ringAccent = nudgeySemanticColors().lime
    val ringTrack = nudgeySemanticColors().teal
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = NudgeySpacing.Large, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(NudgeyRadius.Medium))
                .testTag("settings_profile_preview")
                .clickable(role = Role.Button, onClick = onClick),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Habitat passport: the avatar sits inside a living ring. The arc
            // fills from current streak over best streak, and each session
            // today adds one stud around the ring (at most twelve studs fit
            // the circle). Exact values stay in the labelled stats below.
            Box(
                modifier = Modifier.size(60.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("settings_passport_ring"),
                ) {
                    val strokeWidth = 3.dp.toPx()
                    val inset = strokeWidth / 2f + 1.dp.toPx()
                    val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                    drawArc(
                        color = ringTrack.copy(alpha = 0.28f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                    val fraction = passportRingFraction(streakDays, bestStreakDays)
                    if (fraction > 0f) {
                        drawArc(
                            color = ringAccent,
                            startAngle = -90f,
                            sweepAngle = 360f * fraction,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                        )
                    }
                    val studs = sessionsToday.coerceIn(0, 12)
                    if (studs > 0) {
                        val radius = size.minDimension / 2f - inset
                        repeat(studs) { index ->
                            val angle = Math.toRadians((-90f + index * 30f).toDouble())
                            drawCircle(
                                color = ringTrack.copy(alpha = 0.95f),
                                radius = 2.dp.toPx(),
                                center = Offset(
                                    x = center.x + cos(angle).toFloat() * radius,
                                    y = center.y + sin(angle).toFloat() * radius,
                                ),
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .shadow(
                            elevation = 14.dp,
                            shape = CircleShape,
                            ambientColor = nudgeySemanticColors().lime.copy(alpha = 0.28f),
                            spotColor = nudgeySemanticColors().lime.copy(alpha = 0.22f),
                        )
                        .clip(CircleShape)
                        .background(nudgeySemanticColors().lime.copy(alpha = 0.08f))
                        .border(
                            width = 1.5.dp,
                            brush = Brush.linearGradient(
                                listOf(nudgeySemanticColors().lime.copy(alpha = 0.85f), nudgeySemanticColors().teal.copy(alpha = 0.45f)),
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
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = NudgeySpacing.Large),
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 18.sp,
                        lineHeight = 23.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = nudgeySemanticColors().text,
                    maxLines = if (largeText) 2 else 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = email ?: stringResource(Res.string.profile_tagline),
                    modifier = Modifier.padding(top = 3.dp),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    color = nudgeySemanticColors().textMuted,
                    maxLines = if (largeText) 2 else 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            SettingsChevron()
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        // Stats are siblings of the clickable crest row, each with its own
        // label-first announcement, so TalkBack does not merge all four values
        // into one "View profile" button.
        SettingsKeeperStats(
            streakDays = streakDays,
            sessionsToday = sessionsToday,
            bestStreakDays = bestStreakDays,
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
        Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
        SettingsDialogAction(
            label = actionLabel,
            onClick = onAction,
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
private fun SettingsNotificationsDialog(
    granted: Boolean,
    requestable: Boolean,
    onRequestPermission: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    digest: com.littlebridge.nudgey.core.domain.notification.NotificationDigestPreferences,
    onDigestEnabledChange: (Boolean) -> Unit,
    onDigestFrequencyChange: (com.littlebridge.nudgey.core.domain.notification.NotificationDigestFrequency) -> Unit,
    onDigestRemindersChange: (Boolean) -> Unit,
    onDigestUpdatesChange: (Boolean) -> Unit,
    onDigestTipsChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    NudgeySettingsDialog(title = stringResource(Res.string.settings_notifications_dialog_title), onDismiss = onDismiss) {
        SettingsDialogBody(
            stringResource(
                when {
                    granted -> Res.string.settings_notifications_dialog_body
                    requestable -> Res.string.settings_notifications_dialog_body
                    else -> Res.string.settings_notifications_blocked_hint
                },
            ),
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .nudgeyStaticGlass(
                    shape = RoundedCornerShape(NudgeyRadius.Medium),
                    tintTop = palette.glassBorderTop.copy(alpha = 0.08f),
                    tintBottom = palette.glassBorderBottom.copy(alpha = 0.04f),
                    borderBrush = Brush.verticalGradient(
                        listOf(
                            palette.glassBorderTop.copy(alpha = 0.16f),
                            palette.glassBorderBottom,
                        ),
                    ),
                    shadowRadius = 6.dp,
                    sheenAlpha = palette.glassSheen.alpha,
                )
                .padding(horizontal = NudgeySpacing.Large, vertical = NudgeySpacing.Medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.settings_notifications_permission_label),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                color = nudgeySemanticColors().textMuted,
            )
            Text(
                text = if (granted) {
                    stringResource(Res.string.settings_notifications_granted)
                } else {
                    stringResource(Res.string.settings_notifications_not_granted)
                },
                style = MaterialTheme.typography.labelMedium,
                color = if (granted) nudgeySemanticColors().lime else nudgeySemanticColors().coral,
            )
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        SettingsDivider()
        SettingsToggleRow(
            title = stringResource(Res.string.settings_digest_title),
            subtitle = stringResource(Res.string.settings_digest_desc),
            checked = digest.enabled,
            onCheckedChange = onDigestEnabledChange,
            leading = {
                SettingsIconTile(
                    icon = Icons.Outlined.MarkEmailUnread,
                    tint = nudgeySemanticColors().gold,
                    container = palette.accent.copy(alpha = 0.14f),
                )
            },
        )
        if (digest.enabled) {
            SettingsDivider()
            SettingsChoiceRow(
                label = stringResource(Res.string.settings_digest_daily),
                selected = digest.frequency == com.littlebridge.nudgey.core.domain.notification.NotificationDigestFrequency.DAILY,
                onClick = {
                    onDigestFrequencyChange(
                        com.littlebridge.nudgey.core.domain.notification.NotificationDigestFrequency.DAILY,
                    )
                },
            )
            SettingsChoiceRow(
                label = stringResource(Res.string.settings_digest_weekly),
                selected = digest.frequency == com.littlebridge.nudgey.core.domain.notification.NotificationDigestFrequency.WEEKLY,
                onClick = {
                    onDigestFrequencyChange(
                        com.littlebridge.nudgey.core.domain.notification.NotificationDigestFrequency.WEEKLY,
                    )
                },
            )
            SettingsDivider()
            SettingsToggleRow(
                title = stringResource(Res.string.settings_digest_reminders),
                subtitle = stringResource(Res.string.settings_digest_reminders_desc),
                checked = digest.includeReminders,
                onCheckedChange = onDigestRemindersChange,
                leading = {
                    SettingsIconTile(
                        icon = Icons.Outlined.NotificationsActive,
                        tint = nudgeySemanticColors().gold,
                        container = palette.accent.copy(alpha = 0.12f),
                    )
                },
            )
            SettingsDivider()
            SettingsToggleRow(
                title = stringResource(Res.string.settings_digest_updates),
                subtitle = stringResource(Res.string.settings_digest_updates_desc),
                checked = digest.includeUpdates,
                onCheckedChange = onDigestUpdatesChange,
                leading = {
                    SettingsIconTile(
                        icon = Icons.Outlined.BarChart,
                        tint = nudgeySemanticColors().blue,
                        container = palette.accent.copy(alpha = 0.12f),
                    )
                },
            )
            SettingsDivider()
            SettingsToggleRow(
                title = stringResource(Res.string.settings_digest_tips),
                subtitle = stringResource(Res.string.settings_digest_tips_desc),
                checked = digest.includeTips,
                onCheckedChange = onDigestTipsChange,
                leading = {
                    SettingsIconTile(
                        icon = Icons.Outlined.Lightbulb,
                        tint = nudgeySemanticColors().green,
                        container = palette.accent.copy(alpha = 0.12f),
                    )
                },
            )
            Text(
                text = stringResource(Res.string.settings_digest_quiet_hours),
                modifier = Modifier.padding(top = NudgeySpacing.Small),
                style = MaterialTheme.typography.labelSmall,
                color = nudgeySemanticColors().textMuted,
            )
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
        SettingsDialogAction(
            label = stringResource(
                if (granted || !requestable) {
                    Res.string.settings_open_system_settings
                } else {
                    Res.string.settings_notifications_enable
                },
            ),
            onClick = if (granted || !requestable) onOpenSystemSettings else onRequestPermission,
            modifier = Modifier.fillMaxWidth(),
            primary = true,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        SettingsDialogAction(
            label = stringResource(Res.string.settings_close),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
            primary = false,
        )
    }
}

/** Wash is capped so a slow identity change can never hold the dialog open. */
private const val ThemeResolutionTimeoutMs = 120L

internal fun themeWashDurationMs(reduceMotion: Boolean, lowRam: Boolean): Int =
    if (reduceMotion || lowRam) {
        NudgeyMotion.Instant
    } else {
        NudgeyMotion.Standard.coerceAtMost(NudgeyMotion.Slow)
    }

/**
 * Homeland pager order: the living worlds lead (Forest, Ocean, Emberlands),
 * then the neutral themes (Light, Dark) in their established picker order.
 * Ocean Light and Charcoal are retired from the picker. No duplicates; each
 * page appears exactly once.
 */
internal fun homelandPages(): List<ThemeId> {
    val livingWorlds = listOf(ThemeId.FOREST, ThemeId.OCEAN, ThemeId.FIRE)
    val retired = setOf(ThemeId.OCEAN_LIGHT, ThemeId.DARK)
    return livingWorlds + ThemeId.entries.filterNot { it in livingWorlds || it in retired }
}

/** The explicit choice that applies [page]'s world through the existing picker path. */
private fun themeChoiceFor(page: ThemeId): ThemeChoice = when (page) {
    ThemeId.FOREST -> ThemeChoice.FOREST
    ThemeId.FIRE -> ThemeChoice.FIRE
    ThemeId.OCEAN -> ThemeChoice.OCEAN
    ThemeId.OCEAN_LIGHT -> ThemeChoice.OCEAN_LIGHT
    ThemeId.LIGHT -> ThemeChoice.LIGHT
    ThemeId.DARK -> ThemeChoice.DARK
    ThemeId.DARK_PLAIN -> ThemeChoice.DARK_PLAIN
}

/**
 * Pager destinations: every homeland page, with System kept as the final
 * destination so existing System followers never lose their choice.
 */
private fun homelandPagerChoices(): List<ThemeChoice> =
    homelandPages().map(::themeChoiceFor) + ThemeChoice.SYSTEM

/**
 * Passport ring fill: current streak measured against the best streak, so a
 * ring reaching full means "back at your best", with no new data needed.
 */
internal fun passportRingFraction(streakDays: Int, bestStreakDays: Int): Float {
    if (bestStreakDays <= 0 || streakDays <= 0) return 0f
    return (streakDays.toFloat() / bestStreakDays.toFloat()).coerceIn(0f, 1f)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsThemeDialog(
    selected: ThemeChoice,
    onCommit: (ThemeChoice) -> Unit,
    onDismiss: () -> Unit,
) {
    val iconController = koinInject<LauncherIconController>()
    val palette = nudgeyTheme().palette
    var launcherIcon by remember { mutableStateOf(iconController.current()) }
    var iconUpdateSucceeded by remember { mutableStateOf<Boolean?>(null) }

    // Swiping the homeland pager only previews a world. Tapping Apply sets
    // pending, and the theme is committed only after the short accent wash.
    // That avoids the hard cut while keeping the interaction
    // single-source-of-truth: state.themeChoice stays authoritative.
    var pending by remember { mutableStateOf<ThemeChoice?>(null) }
    val reduceMotion = rememberReduceMotion()
    val washDuration = themeWashDurationMs(reduceMotion, LocalNudgeyLowRam.current)
    val wash = remember { Animatable(0f) }
    val latestSelected by rememberUpdatedState(selected)
    val latestCommit by rememberUpdatedState(onCommit)
    val latestDismiss by rememberUpdatedState(onDismiss)

    LaunchedEffect(pending, washDuration) {
        if (pending == null) {
            wash.snapTo(0f)
            return@LaunchedEffect
        }
        if (washDuration == NudgeyMotion.Instant) {
            wash.snapTo(1f)
        } else {
            wash.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = washDuration,
                    easing = NudgeyMotion.StandardEasing,
                ),
            )
        }
    }

    LaunchedEffect(pending, washDuration) {
        val target = pending ?: return@LaunchedEffect
        if (washDuration > NudgeyMotion.Instant) delay(washDuration.toLong())
        latestCommit(target)
        // Hold briefly for the resolved identity, with an unconditional cap so
        // a slow repository never strands the dialog on screen.
        withTimeoutOrNull(ThemeResolutionTimeoutMs) {
            snapshotFlow { latestSelected }.first { it == target }
        }
        latestDismiss()
    }

    val washRadius = with(LocalDensity.current) { 320.dp.toPx() }
    NudgeySettingsDialog(
        title = stringResource(Res.string.settings_theme_dialog_title),
        onDismiss = onDismiss,
        overlay = {
            val target = pending
            if (target != null) {
                val targetPalette = NudgeyThemeBundles.of(target.resolve(isSystemInDarkTheme())).palette
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer { alpha = wash.value * 0.5f }
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    targetPalette.accentGlow,
                                    targetPalette.accent.copy(alpha = 0.22f),
                                    Color.Transparent,
                                ),
                                radius = washRadius,
                            ),
                        ),
                )
            }
        },
    ) {
        // Visit Your Homeland: swiping (or tapping a dot) changes only the
        // preview below; nothing is applied until Apply commits through the
        // pending wash above. Under reduced motion every programmatic page
        // change snaps instead of animating, and page previews are static.
        val pagerChoices = remember { homelandPagerChoices() }
        val initialPage = pagerChoices.indexOf(selected).coerceAtLeast(0)
        val pagerState = rememberPagerState(
            initialPage = initialPage,
            pageCount = { pagerChoices.size },
        )
        // Synchronous preview page: goToPage sets this before the async pager
        // animation starts, so Apply, the dots and the page border always
        // refer to the world the user tapped — even when Apply is tapped
        // while that animation is still in flight. Manual swipes sync it
        // back once the pager settles (never mid-scroll, so an in-flight
        // tap target cannot be overwritten by an intermediate page).
        var previewPage by remember { mutableStateOf(initialPage) }
        LaunchedEffect(pagerState.settledPage, pagerState.isScrollInProgress) {
            if (!pagerState.isScrollInProgress) {
                previewPage = pagerState.settledPage.coerceIn(pagerChoices.indices)
            }
        }
        val pagerScope = rememberCoroutineScope()
        val goToPage: (Int) -> Unit = { page ->
            val target = page.coerceIn(pagerChoices.indices)
            previewPage = target
            pagerScope.launch {
                if (reduceMotion) {
                    pagerState.scrollToPage(target)
                } else {
                    pagerState.animateScrollToPage(target)
                }
            }
        }
        val previousPageLabel = stringResource(Res.string.value_prop_previous_page)
        val nextPageLabel = stringResource(Res.string.value_prop_next_page)
        val currentLabel = stringResource(Res.string.settings_homeland_current)
        Text(
            text = stringResource(Res.string.settings_homeland_hint),
            style = MaterialTheme.typography.bodySmall,
            color = nudgeySemanticColors().textMuted,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(156.dp)
                .testTag("settings_homeland_pager")
                .semantics {
                    customActions = buildList {
                        if (previewPage > 0) {
                            add(
                                CustomAccessibilityAction(previousPageLabel) {
                                    goToPage(previewPage - 1)
                                    true
                                },
                            )
                        }
                        if (previewPage < pagerChoices.lastIndex) {
                            add(
                                CustomAccessibilityAction(nextPageLabel) {
                                    goToPage(previewPage + 1)
                                    true
                                },
                            )
                        }
                    }
                },
        ) { page ->
            val choice = pagerChoices[page]
            HomelandPagePreview(
                choice = choice,
                applied = choice == selected,
                previewed = page == previewPage,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 2.dp, vertical = 2.dp),
                onTap = { goToPage(page) },
            )
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        // Named swatches replace the old unlabeled dot rows: every world is
        // visible at once, the previewed chip gets the accent border, and the
        // applied world carries a check mark inside its swatch.
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            pagerChoices.forEachIndexed { index, choice ->
                ThemeChoiceChip(
                    choice = choice,
                    previewed = index == previewPage,
                    applied = choice == selected,
                    currentLabel = currentLabel,
                    onClick = { goToPage(index) },
                )
            }
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
        val previewChoice = pagerChoices[previewPage.coerceIn(pagerChoices.indices)]
        val alreadyApplied = previewChoice == selected
        SettingsDialogAction(
            label = stringResource(
                if (alreadyApplied) Res.string.settings_homeland_done
                else Res.string.settings_homeland_apply,
            ),
            onClick = {
                if (alreadyApplied) {
                    onDismiss()
                } else {
                    pending = previewChoice
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_homeland_apply"),
            primary = true,
            enabled = pending == null,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        Text(
            text = stringResource(Res.string.settings_app_icon),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = nudgeySemanticColors().text,
        )
        Text(
            text = stringResource(Res.string.settings_app_icon_hint),
            modifier = Modifier.padding(top = 2.dp),
            style = MaterialTheme.typography.bodySmall,
            color = nudgeySemanticColors().textMuted,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
        Row(
            modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.XLarge),
        ) {
            LauncherIconOption(
                label = stringResource(Res.string.settings_app_icon_classic),
                drawable = SettingsRes.drawable.app_icon_classic,
                selected = launcherIcon == LauncherIcon.CLASSIC,
                onClick = {
                    iconUpdateSucceeded = iconController.set(LauncherIcon.CLASSIC)
                    launcherIcon = iconController.current()
                },
                modifier = Modifier.testTag("launcher_icon_classic"),
            )
            LauncherIconOption(
                label = stringResource(Res.string.settings_app_icon_ocean),
                drawable = SettingsRes.drawable.app_icon_ocean,
                selected = launcherIcon == LauncherIcon.OCEAN,
                onClick = {
                    iconUpdateSucceeded = iconController.set(LauncherIcon.OCEAN)
                    launcherIcon = iconController.current()
                },
                modifier = Modifier.testTag("launcher_icon_ocean"),
            )
        }
        iconUpdateSucceeded?.let { succeeded ->
            Text(
                text = stringResource(
                    if (succeeded) {
                        Res.string.settings_app_icon_updated
                    } else {
                        Res.string.settings_app_icon_failed
                    },
                ),
                modifier = Modifier
                    .padding(top = 10.dp)
                    .testTag("app_icon_status")
                    .semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.bodySmall,
                color = if (succeeded) palette.accentInk else palette.danger,
            )
        }
    }
}

@Composable
private fun themeChoiceLabel(choice: ThemeChoice): String = when (choice) {
    ThemeChoice.SYSTEM -> stringResource(Res.string.theme_system)
    ThemeChoice.FOREST -> stringResource(Res.string.theme_forest)
    ThemeChoice.FIRE -> stringResource(Res.string.theme_fire)
    ThemeChoice.OCEAN -> stringResource(Res.string.theme_ocean)
    ThemeChoice.OCEAN_LIGHT -> stringResource(Res.string.theme_ocean_light)
    ThemeChoice.LIGHT -> stringResource(Res.string.theme_light)
    ThemeChoice.DARK -> stringResource(Res.string.theme_dark)
    ThemeChoice.DARK_PLAIN -> stringResource(Res.string.theme_dark_plain)
}

@Composable
private fun ThemeChoiceChip(
    choice: ThemeChoice,
    previewed: Boolean,
    applied: Boolean,
    currentLabel: String,
    onClick: () -> Unit,
) {
    val preview = NudgeyThemeBundles.of(choice.resolve(isSystemInDarkTheme()))
    val palette = preview.palette
    val shape = RoundedCornerShape(NudgeyRadius.Medium)
    val label = themeChoiceLabel(choice)
    val haptics = rememberNudgeyHaptics()
    Row(
        modifier = Modifier
            .testTag("settings_homeland_dot_${choice.name.lowercase()}")
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(
                if (previewed) {
                    palette.accent.copy(alpha = 0.14f)
                } else {
                    palette.glassTintTop.copy(alpha = 0.06f)
                },
            )
            .border(
                width = if (previewed) 1.5.dp else 1.dp,
                color = if (previewed) {
                    palette.accent.copy(alpha = 0.78f)
                } else {
                    palette.textMid.copy(alpha = 0.42f)
                },
                shape = shape,
            )
            .nudgeyFocusRing(shape)
            .selectable(
                selected = previewed,
                role = Role.RadioButton,
                onClick = {
                    haptics.perform(NudgeyHaptic.SELECTION)
                    onClick()
                },
            )
            .semantics {
                if (applied) stateDescription = currentLabel
            }
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            palette.accent,
                            palette.accentSecondary,
                            palette.backdropGradient.lastOrNull() ?: palette.accentTertiary,
                        ),
                    ),
                )
                .border(1.dp, palette.glassBorderTop.copy(alpha = 0.65f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (applied) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = palette.onAccent,
                    modifier = Modifier.size(12.dp),
                )
            }
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 12.5.sp,
                lineHeight = 16.sp,
            ),
            color = if (previewed) palette.textHigh else nudgeySemanticColors().text,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * One living homeland page: the themed backdrop gradient, the world's own
 * ambient field (provided this page's theme so fireflies, bubbles or embers
 * belong to the preview, not the currently applied theme) and the existing
 * mini-world drawing. The ambient clock is read only inside its draw scopes,
 * and it freezes under reduced motion, so previews stay static there.
 * [applied] marks the homeland actually in force; [previewed] is the page
 * currently being visited, which is what Apply would commit.
 */
@Composable
private fun HomelandPagePreview(
    choice: ThemeChoice,
    applied: Boolean,
    previewed: Boolean,
    modifier: Modifier = Modifier,
    onTap: () -> Unit,
) {
    val preview = NudgeyThemeBundles.of(choice.resolve(isSystemInDarkTheme()))
    val palette = preview.palette
    val largeText = LocalDensity.current.fontScale > 1.15f
    val haptics = rememberNudgeyHaptics()
    val currentLabel = stringResource(Res.string.settings_homeland_current)
    val shape = RoundedCornerShape(NudgeyRadius.Medium)
    Column(
        modifier = modifier
            .testTag("theme_${choice.name.lowercase()}")
            .clip(shape)
            .background(palette.glassTintTop)
            .border(
                width = if (previewed) 2.dp else 1.dp,
                color = if (previewed) palette.accent else palette.glassBorderTop,
                shape = shape,
            )
            .nudgeyFocusRing(shape)
            // Radio selected tracks the previewed page (the same source as
            // the dots); the applied homeland is conveyed by the check badge
            // plus this state description, never by the selected state.
            .selectable(
                selected = previewed,
                role = Role.RadioButton,
                onClick = {
                    haptics.perform(NudgeyHaptic.SELECTION)
                    onTap()
                },
            )
            .semantics {
                if (applied) {
                    stateDescription = currentLabel
                }
            }
            .padding(8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(11.dp))
                .background(Brush.verticalGradient(palette.backdropGradient)),
        ) {
            CompositionLocalProvider(LocalNudgeyTheme provides preview) {
                NudgeyAmbientField(modifier = Modifier.fillMaxSize())
            }
            ThemeMiniPreview(
                palette = palette,
                themeId = preview.id,
                modifier = Modifier.fillMaxSize().padding(10.dp),
            )
            if (applied) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(palette.accent),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = palette.onAccent,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp, start = 2.dp, end = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = themeChoiceLabel(choice),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                color = palette.textHigh,
                maxLines = if (largeText) 2 else 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (applied) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(palette.accent.copy(alpha = 0.16f))
                        .border(
                            1.dp,
                            palette.accent.copy(alpha = 0.42f),
                            RoundedCornerShape(50),
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.settings_homeland_applied),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.accentInk,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeMiniPreview(
    palette: com.littlebridge.nudgey.core.designsystem.theme.NudgeyPalette,
    themeId: ThemeId,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (themeId.isFire) {
            // Fire-only molten wash behind the mini UI; other tiles untouched.
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.accent.copy(alpha = 0.28f),
                        palette.accentSecondary.copy(alpha = 0.10f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.78f, h * 0.34f),
                    radius = w * 0.78f,
                ),
                size = size,
            )
        }
        // A single floating mini home card: no logo or timer/sun glyph, just
        // the theme's glass, typography skeleton and one accented action.
        val cardLeft = w * 0.14f
        val cardTop = h * 0.15f
        val cardWidth = w * 0.72f
        val cardHeight = h * 0.70f
        val corner = CornerRadius(9.dp.toPx())
        drawRoundRect(
            color = palette.glassTintTop.copy(alpha = 0.86f),
            topLeft = Offset(cardLeft, cardTop),
            size = Size(cardWidth, cardHeight),
            cornerRadius = corner,
        )
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    palette.glassSheen.copy(alpha = 0.55f),
                    Color.Transparent,
                ),
                startY = cardTop,
                endY = cardTop + cardHeight * 0.62f,
            ),
            topLeft = Offset(cardLeft, cardTop),
            size = Size(cardWidth, cardHeight),
            cornerRadius = corner,
        )
        drawRoundRect(
            color = palette.glassBorderTop.copy(alpha = 0.50f),
            topLeft = Offset(cardLeft, cardTop),
            size = Size(cardWidth, cardHeight),
            cornerRadius = corner,
            style = Stroke(width = 1.dp.toPx()),
        )
        val inset = cardWidth * 0.12f
        drawRoundRect(
            color = palette.textHigh.copy(alpha = 0.86f),
            topLeft = Offset(cardLeft + inset, cardTop + cardHeight * 0.22f),
            size = Size(cardWidth * 0.54f, 4.dp.toPx()),
            cornerRadius = CornerRadius(2.dp.toPx()),
        )
        drawRoundRect(
            color = palette.textMid.copy(alpha = 0.58f),
            topLeft = Offset(cardLeft + inset, cardTop + cardHeight * 0.36f),
            size = Size(cardWidth * 0.36f, 2.5.dp.toPx()),
            cornerRadius = CornerRadius(1.25.dp.toPx()),
        )
        drawRoundRect(
            color = palette.accent,
            topLeft = Offset(cardLeft + inset, cardTop + cardHeight * 0.56f),
            size = Size(cardWidth * 0.44f, 6.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx()),
        )
        // Three small growth bars echo the weekly seeds without extra glyphs.
        val barBase = cardTop + cardHeight * 0.72f
        listOf(0.45f, 0.72f, 0.58f).forEachIndexed { index, heightRatio ->
            val barHeight = cardHeight * 0.18f * heightRatio
            drawRoundRect(
                color = if (index == 1) palette.accent else palette.accentTertiary.copy(alpha = 0.52f),
                topLeft = Offset(
                    cardLeft + cardWidth * (0.66f + index * 0.085f),
                    barBase - barHeight,
                ),
                size = Size(cardWidth * 0.055f, barHeight),
                cornerRadius = CornerRadius(2.dp.toPx()),
            )
        }
    }
}

@Composable
private fun LauncherIconOption(
    label: String,
    drawable: org.jetbrains.compose.resources.DrawableResource,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val haptics = rememberNudgeyHaptics()
    val shape = RoundedCornerShape(NudgeyRadius.Large)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = modifier
                .size(66.dp)
                .clip(shape)
                .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) palette.accent else nudgeySemanticColors().border,
                    shape = shape,
                )
                .padding(NudgeySpacing.XSmall)
                .clip(RoundedCornerShape(NudgeyRadius.Medium))
                .nudgeyFocusRing(RoundedCornerShape(NudgeyRadius.Medium))
                .selectable(
                    selected = selected,
                    role = Role.RadioButton,
                ) {
                    haptics.perform(NudgeyHaptic.SELECTION)
                    onClick()
                },
        ) {
            Image(
                painter = painterResource(drawable),
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(NudgeySpacing.XSmall)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(palette.accent),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = palette.onAccent,
                        modifier = Modifier.size(12.dp),
                    )
                }
            }
        }
        Row(
            modifier = Modifier.padding(top = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            listOf(
                CircleShape to "circle",
                RoundedCornerShape(percent = 30) to "squircle",
                RoundedCornerShape(percent = 18) to "rounded_square",
            ).forEach { (mask, name) ->
                Image(
                    painter = painterResource(drawable),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(18.dp)
                        .clip(mask)
                        .border(1.dp, nudgeySemanticColors().border, mask)
                        .testTag("launcher_mask_$name"),
                )
            }
        }
        Text(
            text = label,
            modifier = Modifier.padding(top = 5.dp),
            style = MaterialTheme.typography.labelSmall,
            color = nudgeySemanticColors().textMuted,
        )
    }
}

@Composable
private fun goalLabel(goal: OnboardingGoal?): String = when (goal) {
    OnboardingGoal.LESS_FOCUS -> stringResource(Res.string.onboarding_goal_less_focus)
    OnboardingGoal.BUILD_HABIT -> stringResource(Res.string.onboarding_goal_build_habit)
    OnboardingGoal.SLEEP_BETTER -> stringResource(Res.string.onboarding_goal_sleep_better)
    OnboardingGoal.REDUCE_SCROLLING -> stringResource(Res.string.onboarding_goal_reduce_scrolling)
    null -> stringResource(Res.string.settings_goal_not_set)
}

@Composable
private fun SettingsGoalDialog(
    selected: OnboardingGoal?,
    onSelect: (OnboardingGoal) -> Unit,
    onDismiss: () -> Unit,
) {
    NudgeySettingsDialog(
        title = stringResource(Res.string.onboarding_goal_title),
        onDismiss = onDismiss,
    ) {
        SettingsDialogBody(stringResource(Res.string.onboarding_goal_subtitle))
        Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
        OnboardingGoal.entries.forEach { goal ->
            val title = when (goal) {
                OnboardingGoal.LESS_FOCUS -> Res.string.onboarding_goal_less_focus
                OnboardingGoal.BUILD_HABIT -> Res.string.onboarding_goal_build_habit
                OnboardingGoal.SLEEP_BETTER -> Res.string.onboarding_goal_sleep_better
                OnboardingGoal.REDUCE_SCROLLING -> Res.string.onboarding_goal_reduce_scrolling
            }
            val body = when (goal) {
                OnboardingGoal.LESS_FOCUS -> Res.string.onboarding_goal_less_focus_desc
                OnboardingGoal.BUILD_HABIT -> Res.string.onboarding_goal_build_habit_desc
                OnboardingGoal.SLEEP_BETTER -> Res.string.onboarding_goal_sleep_better_desc
                OnboardingGoal.REDUCE_SCROLLING -> Res.string.onboarding_goal_reduce_scrolling_desc
            }
            SettingsChoiceRow(
                label = stringResource(title),
                supportingText = stringResource(body),
                selected = selected == goal,
                onClick = { onSelect(goal) },
                modifier = Modifier.testTag("settings_goal_${goal.name.lowercase()}"),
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
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = languages.filter { it.matches(query) }
    NudgeySettingsDialog(title = stringResource(Res.string.settings_language_dialog_title), onDismiss = onDismiss) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("language_search"),
            singleLine = true,
            placeholder = {
                Text(
                    text = stringResource(Res.string.settings_language_search),
                    color = nudgeySemanticColors().textFaint,
                )
            },
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
        if (filtered.isEmpty()) {
            SettingsDialogBody(stringResource(Res.string.settings_language_search))
        } else {
            filtered.forEach { language ->
                SettingsChoiceRow(
                    label = if (language.tag == null) {
                        stringResource(Res.string.language_system)
                    } else {
                        language.displayName
                    },
                    supportingText = buildString {
                        append(language.englishName)
                        if (language.isRtl) append(" · RTL")
                        if (language.sample.isNotBlank()) append(" · ${language.sample}")
                    },
                    selected = selectedTag == language.tag,
                    onClick = { onSelect(language) },
                    modifier = Modifier.testTag("language_${language.tag ?: "system"}"),
                )
            }
        }
    }
}

@Composable
private fun SettingsAboutDialog(
    versionName: String,
    versionCode: Long,
    platform: String,
    locale: String,
    theme: String,
    onPrivacy: () -> Unit,
    onTerms: () -> Unit,
    onSupport: () -> Unit,
    onDismiss: () -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    val diagnostics = "Nudgey $versionName ($versionCode)\nplatform=$platform\nlocale=$locale\ntheme=$theme"
    NudgeySettingsDialog(title = stringResource(Res.string.settings_about_dialog_title), onDismiss = onDismiss) {
        SettingsDialogBody(stringResource(Res.string.settings_about_dialog_body))
        Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
        Text(
            text = stringResource(Res.string.settings_about_version, versionName, versionCode.toString()),
            style = MaterialTheme.typography.labelLarge,
            color = nudgeySemanticColors().text,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
        Text(
            text = stringResource(Res.string.settings_about_licences),
            style = MaterialTheme.typography.labelMedium,
            color = nudgeySemanticColors().textMuted,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.XSmall))
        Text(
            text = stringResource(Res.string.settings_about_licences_body),
            style = MaterialTheme.typography.bodySmall,
            color = nudgeySemanticColors().textMuted,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
        listOf(
            stringResource(Res.string.settings_legal_privacy_title) to onPrivacy,
            stringResource(Res.string.settings_terms_title) to onTerms,
            stringResource(Res.string.settings_support_title) to onSupport,
        ).forEach { (label, action) ->
            SettingsDialogAction(
                label = label,
                onClick = action,
                modifier = Modifier.fillMaxWidth(),
                primary = false,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.XSmall))
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        SettingsDialogAction(
            label = stringResource(
                if (copied) Res.string.settings_diagnostics_copied
                else Res.string.settings_copy_diagnostics,
            ),
            onClick = {
                clipboard.setText(AnnotatedString(diagnostics))
                copied = true
            },
            modifier = Modifier.fillMaxWidth(),
            primary = false,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        SettingsDialogAction(
            label = stringResource(Res.string.settings_close),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
            primary = true,
        )
    }
}
@Composable
private fun AboutLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = NudgeySpacing.XSmall),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = nudgeySemanticColors().textFaint)
        Text(
            value,
            modifier = Modifier.padding(start = NudgeySpacing.Medium),
            style = MaterialTheme.typography.bodySmall,
            color = nudgeySemanticColors().textMuted,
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
            color = nudgeySemanticColors().textFaint,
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
                    .padding(vertical = NudgeySpacing.Small),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = NudgeySpacing.Medium)) {
                    Text(
                        text = row.feature.key,
                        style = MaterialTheme.typography.bodyMedium,
                        color = nudgeySemanticColors().text,
                    )
                    Text(
                        text = if (row.overridden) {
                            stringResource(Res.string.settings_overridden)
                        } else {
                            row.feature.description
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = nudgeySemanticColors().textMuted,
                    )
                }
                SettingsSwitchIndicator(checked = row.enabled)
            }
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        SettingsDialogAction(
            label = stringResource(Res.string.settings_reset_flags),
            onClick = onClearOverrides,
            modifier = Modifier.fillMaxWidth(),
            primary = false,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        Text(
            text = stringResource(Res.string.settings_telemetry),
            style = MaterialTheme.typography.labelMedium,
            color = nudgeySemanticColors().textFaint,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        SettingsDialogAction(
            label = stringResource(Res.string.settings_log_event),
            onClick = onLogTestEvent,
            modifier = Modifier.fillMaxWidth(),
            primary = false,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        SettingsDialogAction(
            label = stringResource(Res.string.settings_record_non_fatal),
            onClick = onRecordNonFatalError,
            modifier = Modifier.fillMaxWidth(),
            primary = false,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        SettingsDialogAction(
            label = stringResource(Res.string.settings_deep_link_home),
            onClick = { onSimulateDeepLink("nudgey://home") },
            modifier = Modifier.fillMaxWidth(),
            primary = false,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        Text(
            text = stringResource(Res.string.settings_developer_config),
            style = MaterialTheme.typography.labelMedium,
            color = nudgeySemanticColors().textFaint,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        AboutLine(stringResource(Res.string.settings_about_auth), state.authModeName)
        AboutLine(stringResource(Res.string.settings_about_telemetry), state.telemetryModeName)
        AboutLine(stringResource(Res.string.settings_about_api), state.apiBaseUrl)
        Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
        SettingsDialogAction(
            label = stringResource(Res.string.settings_close),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun SettingsAccountSection(
    state: SettingsUiState,
    accountName: String,
    streakDays: Int,
    sessionsToday: Int,
    bestStreakDays: Int,
    onProfileClick: () -> Unit,
    onUpgradeGuest: () -> Unit,
    onLogOutRequest: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    SettingsRoom(
        title = stringResource(Res.string.settings_account),
        icon = Icons.Outlined.Person,
        tint = nudgeySemanticColors().lime,
        container = palette.accent.copy(alpha = 0.14f),
        tag = "settings_room_account",
        index = 0,
    ) {
        ProfilePreviewRow(
            name = accountName,
            email = state.accountEmail?.takeIf { it.isNotBlank() },
            localAvatarPath = state.localAvatarPath,
            photoUrl = state.accountPhotoUrl,
            streakDays = streakDays,
            sessionsToday = sessionsToday,
            bestStreakDays = bestStreakDays,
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
                        tint = nudgeySemanticColors().lime,
                        container = palette.accent.copy(alpha = 0.14f),
                    )
                },
            )
        }
        if (state.authEnabled) {
            SettingsDivider()
            SettingsRow(
                // A guest has no server session to end: this removes the
                // local guest data (the dialog still offers account creation
                // first), so label it as such instead of a plain "Log out"
                // that contradicts the Sign in row right above it.
                title = stringResource(
                    if (state.isGuest) Res.string.settings_guest_delete_local
                    else Res.string.settings_log_out,
                ),
                subtitle = stringResource(
                    if (state.isGuest) Res.string.settings_guest_delete_local_desc
                    else Res.string.settings_log_out_desc,
                ),
                onClick = onLogOutRequest,
                leading = {
                    SettingsIconTile(
                        icon = if (state.isGuest) Icons.Outlined.DeleteForever
                        else Icons.Outlined.Logout,
                        tint = nudgeySemanticColors().coral,
                        container = palette.danger.copy(alpha = 0.16f),
                    )
                },
            )
        }
    }
}

@Composable
private fun SettingsFocusExperienceSection(
    onFocusModeClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onDndClick: () -> Unit,
    dndAccessGranted: Boolean,
    notificationGranted: Boolean,
    appLimitsEnabled: Boolean,
    onAppLimitsClick: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    SettingsRoom(
        title = stringResource(Res.string.settings_focus_experience),
        icon = themeMotif(Icons.Outlined.Eco, Icons.Outlined.Waves),
        tint = nudgeySemanticColors().lime,
        container = palette.accent.copy(alpha = 0.14f),
        tag = "settings_room_focus",
        index = 1,
        status = {
            SettingsStatusLamp(
                label = stringResource(Res.string.app_limits_title),
                on = appLimitsEnabled,
                modifier = Modifier.testTag("settings_room_status_limits"),
            )
            SettingsStatusLamp(
                label = stringResource(Res.string.settings_notifications_title),
                on = notificationGranted,
                modifier = Modifier.testTag("settings_room_status_alerts"),
            )
            SettingsStatusLamp(
                label = stringResource(Res.string.settings_dnd_title),
                on = dndAccessGranted,
                modifier = Modifier.testTag("settings_room_status_quiet"),
            )
        },
    ) {
        SettingsRow(
            title = stringResource(Res.string.settings_focus_mode),
            subtitle = stringResource(Res.string.settings_focus_mode_subtitle),
            onClick = onFocusModeClick,
            modifier = Modifier.testTag("settings_focus_mode"),
            leading = {
                SettingsIconTile(
                    icon = themeMotif(Icons.Outlined.Eco, Icons.Outlined.Waves),
                    tint = nudgeySemanticColors().lime,
                    container = palette.accent.copy(alpha = 0.14f),
                )
            },
        )
        SettingsDivider()
        SettingsRow(
            title = stringResource(Res.string.settings_notifications_title),
            subtitle = stringResource(Res.string.settings_notifications_subtitle),
            onClick = onNotificationsClick,
            leading = {
                SettingsIconTile(
                    icon = Icons.Outlined.NotificationsActive,
                    tint = nudgeySemanticColors().gold,
                    container = palette.accent.copy(alpha = 0.14f),
                )
            },
        )
        SettingsDivider()
        SettingsRow(
            title = stringResource(Res.string.settings_dnd_title),
            subtitle = stringResource(
                if (dndAccessGranted) Res.string.settings_dnd_status_granted
                else Res.string.settings_dnd_status_denied,
            ),
            onClick = onDndClick,
            leading = {
                SettingsIconTile(
                    icon = Icons.Outlined.DarkMode,
                    tint = nudgeySemanticColors().purple,
                    container = palette.accent.copy(alpha = 0.14f),
                )
            },
        )
        if (appLimitsEnabled) {
            SettingsDivider()
            // World gate framing only: the destination and its usage-access
            // flow are unchanged.
            SettingsRow(
                title = stringResource(Res.string.settings_app_limits_gate_title),
                subtitle = stringResource(Res.string.settings_app_limits_gate_desc),
                onClick = onAppLimitsClick,
                modifier = Modifier.testTag("settings_app_limits"),
                leading = {
                    SettingsIconTile(
                        icon = Icons.Outlined.Fence,
                        tint = nudgeySemanticColors().coral,
                        container = palette.accent.copy(alpha = 0.14f),
                    )
                },
            )
        }
    }
}

@Composable
private fun SettingsPersonalizationSection(
    themesFeatureEnabled: Boolean,
    themeChoice: ThemeChoice,
    goalLabel: String,
    onAppearanceClick: () -> Unit,
    onGoalClick: () -> Unit,
    onLanguageClick: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    SettingsRoom(
        title = stringResource(Res.string.settings_personalization),
        icon = Icons.Outlined.Palette,
        tint = nudgeySemanticColors().purple,
        container = palette.accent.copy(alpha = 0.14f),
        tag = "settings_room_style",
        index = 2,
        status = if (themesFeatureEnabled) {
            {
                SettingsThemeSwatches(
                    selected = themeChoice,
                    selectedLabel = themeChoiceLabel(themeChoice),
                    onClick = onAppearanceClick,
                )
            }
        } else {
            null
        },
    ) {
        if (themesFeatureEnabled) {
            SettingsRow(
                title = stringResource(Res.string.settings_appearance),
                subtitle = stringResource(Res.string.settings_appearance_subtitle),
                onClick = onAppearanceClick,
                modifier = Modifier.testTag("settings_appearance"),
                leading = {
                    SettingsIconTile(
                        icon = Icons.Outlined.Palette,
                        tint = nudgeySemanticColors().purple,
                        container = palette.accent.copy(alpha = 0.14f),
                    )
                },
            )
            SettingsDivider()
        }
        SettingsRow(
            title = stringResource(Res.string.onboarding_goal_title),
            subtitle = goalLabel,
            onClick = onGoalClick,
            modifier = Modifier.testTag("settings_goal"),
            leading = {
                SettingsIconTile(
                    icon = Icons.Outlined.TrackChanges,
                    tint = nudgeySemanticColors().lime,
                    container = palette.accent.copy(alpha = 0.14f),
                )
            },
        )
        SettingsDivider()
        SettingsRow(
            title = stringResource(Res.string.settings_language),
            subtitle = stringResource(Res.string.settings_language_subtitle),
            onClick = onLanguageClick,
            modifier = Modifier.testTag("settings_language"),
            leading = {
                SettingsIconTileContainer(
                    tint = nudgeySemanticColors().lime,
                    container = palette.accent.copy(alpha = 0.14f),
                ) {
                    Text(
                        text = stringResource(Res.string.settings_language_short),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                        ),
                        color = nudgeySemanticColors().lime,
                    )
                }
            },
        )
    }
}

/**
 * Live preview of the accessibility choices on the same card: the breathing
 * leaf stills when motion is reduced, the sample line is set in the current
 * font scale, and the motion state is spoken as text (and announced politely
 * when it flips). No new settings machinery — it only reads [reduceMotion].
 */
@Composable
private fun SettingsAccessibilityPreviewStrip(
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val motionLabel = stringResource(
        if (reduceMotion) {
            Res.string.settings_accessibility_preview_motion_reduced
        } else {
            Res.string.settings_accessibility_preview_motion_on
        },
    )
    val shape = RoundedCornerShape(NudgeyRadius.Medium)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        palette.glassTintTop.copy(alpha = 0.34f),
                        palette.glassTintBottom.copy(alpha = 0.24f),
                    ),
                ),
            )
            .border(1.dp, palette.glassBorderTop.copy(alpha = 0.30f), shape)
            .padding(horizontal = NudgeySpacing.Medium, vertical = NudgeySpacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Untagged: the room header leaf already owns settings_breathing_leaf.
        SettingsBreathingLeaf(animate = !reduceMotion, tagged = false)
        Column(modifier = Modifier.weight(1f).padding(start = NudgeySpacing.Medium)) {
            Text(
                text = stringResource(Res.string.profile_tagline),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textHigh,
            )
            Text(
                text = motionLabel,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.labelSmall,
                color = palette.textMid,
            )
        }
    }
}

@Composable
private fun SettingsAccessibilitySection(
    onClick: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    GlassSection(modifier = Modifier.testTag("settings_room_quiet")) {
        SettingsRow(
            title = stringResource(Res.string.settings_accessibility),
            subtitle = stringResource(Res.string.settings_accessibility_subtitle),
            onClick = onClick,
            modifier = Modifier.testTag("settings_accessibility"),
            leading = {
                SettingsIconTile(
                    icon = Icons.Outlined.AccessibilityNew,
                    tint = nudgeySemanticColors().teal,
                    container = palette.accent.copy(alpha = 0.14f),
                )
            },
        )
    }
}

@Composable
private fun SettingsDataPrivacySection(
    onClick: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    GlassSection(modifier = Modifier.testTag("settings_room_roots")) {
        SettingsRow(
            title = stringResource(Res.string.settings_data_privacy),
            subtitle = stringResource(Res.string.settings_privacy_subtitle),
            onClick = onClick,
            modifier = Modifier.testTag("settings_data_privacy"),
            leading = {
                SettingsIconTile(
                    icon = Icons.Outlined.PrivacyTip,
                    tint = nudgeySemanticColors().gold,
                    container = palette.accent.copy(alpha = 0.14f),
                )
            },
        )
    }
}

@Composable
private fun SettingsDataPrivacyDialog(
    telemetryConsentGranted: Boolean,
    onTelemetryConsentChange: (Boolean) -> Unit,
    onExportData: () -> Unit,
    onExportCsv: () -> Unit,
    onImportData: () -> Unit,
    onDeleteDataRequest: () -> Unit,
    onDeleteAccountRequest: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    NudgeySettingsDialog(
        title = stringResource(Res.string.settings_data_privacy),
        onDismiss = onDismiss,
    ) {
        SettingsToggleRow(
            title = stringResource(Res.string.settings_telemetry_consent),
            subtitle = stringResource(Res.string.settings_telemetry_consent_desc),
            checked = telemetryConsentGranted,
            onCheckedChange = onTelemetryConsentChange,
            modifier = Modifier.testTag("settings_telemetry_consent"),
            leading = {
                SettingsIconTile(
                    icon = Icons.Outlined.Info,
                    tint = nudgeySemanticColors().blue,
                    container = palette.accent.copy(alpha = 0.14f),
                )
            },
        )
        SettingsDivider()
        SettingsRow(
            title = stringResource(Res.string.settings_export_data),
            subtitle = stringResource(Res.string.settings_export_data_desc),
            onClick = {
                onDismiss()
                onExportData()
            },
            modifier = Modifier.testTag("settings_export_data"),
            leading = {
                SettingsIconTile(
                    icon = Icons.Outlined.FileDownload,
                    tint = nudgeySemanticColors().blue,
                    container = palette.accent.copy(alpha = 0.14f),
                )
            },
        )
        SettingsDivider()
        SettingsRow(
            title = stringResource(Res.string.settings_export_csv),
            subtitle = stringResource(Res.string.settings_export_csv_desc),
            onClick = {
                onDismiss()
                onExportCsv()
            },
            modifier = Modifier.testTag("settings_export_csv"),
            leading = {
                SettingsIconTile(
                    icon = Icons.Outlined.Description,
                    tint = nudgeySemanticColors().teal,
                    container = palette.accent.copy(alpha = 0.14f),
                )
            },
        )
        SettingsDivider()
        SettingsRow(
            title = stringResource(Res.string.settings_import_data),
            subtitle = stringResource(Res.string.settings_import_data_desc),
            onClick = {
                onDismiss()
                onImportData()
            },
            modifier = Modifier.testTag("settings_import_data"),
            leading = {
                SettingsIconTile(
                    icon = Icons.Outlined.UploadFile,
                    tint = nudgeySemanticColors().lime,
                    container = palette.accent.copy(alpha = 0.14f),
                )
            },
        )
        SettingsDivider()
        SettingsRow(
            title = stringResource(Res.string.settings_delete_data),
            subtitle = stringResource(Res.string.settings_delete_data_desc),
            onClick = {
                onDismiss()
                onDeleteDataRequest()
            },
            modifier = Modifier.testTag("settings_delete_data"),
            leading = {
                SettingsIconTile(
                    icon = Icons.Outlined.DeleteForever,
                    tint = nudgeySemanticColors().coral,
                    container = palette.danger.copy(alpha = 0.16f),
                )
            },
        )
        SettingsDivider()
        SettingsRow(
            title = stringResource(Res.string.settings_delete_account),
            subtitle = stringResource(Res.string.settings_delete_account_desc),
            onClick = {
                onDismiss()
                onDeleteAccountRequest()
            },
            modifier = Modifier.testTag("settings_delete_account"),
            leading = {
                SettingsIconTile(
                    icon = Icons.Outlined.DeleteForever,
                    tint = nudgeySemanticColors().coral,
                    container = palette.danger.copy(alpha = 0.16f),
                )
            },
        )
    }
}

@Composable
private fun SettingsAboutSection(
    debugTools: Boolean,
    onHelpClick: () -> Unit,
    onAboutClick: () -> Unit,
    onDeveloperClick: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    SettingsRoom(
        title = stringResource(Res.string.settings_about_row),
        icon = Icons.Outlined.Info,
        tint = nudgeySemanticColors().blue,
        container = palette.accent.copy(alpha = 0.14f),
        tag = "settings_room_about",
        index = 5,
    ) {
        SettingsRow(
            title = stringResource(Res.string.help_title),
            subtitle = stringResource(Res.string.help_subtitle),
            onClick = onHelpClick,
            modifier = Modifier.testTag("settings_help"),
            leading = {
                SettingsIconTile(
                    icon = Icons.Outlined.HelpOutline,
                    tint = nudgeySemanticColors().teal,
                    container = palette.accent.copy(alpha = 0.14f),
                )
            },
        )
        SettingsDivider()
        SettingsRow(
            title = stringResource(Res.string.settings_about_row),
            subtitle = stringResource(Res.string.settings_about_subtitle),
            onClick = onAboutClick,
            leading = {
                SettingsIconTile(
                    icon = Icons.Outlined.Info,
                    tint = nudgeySemanticColors().blue,
                    container = palette.accent.copy(alpha = 0.14f),
                )
            },
        )
        if (debugTools) {
            SettingsDivider()
            SettingsRow(
                title = stringResource(Res.string.settings_developer),
                subtitle = stringResource(Res.string.settings_developer_subtitle),
                onClick = onDeveloperClick,
                leading = {
                    SettingsIconTile(
                        icon = Icons.Outlined.BugReport,
                        tint = nudgeySemanticColors().gold,
                        container = palette.accent.copy(alpha = 0.14f),
                    )
                },
            )
        }
    }
}

@Composable
private fun SettingsBrandFooter() {
    Text(
        text = stringResource(Res.string.brand_name),
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.labelSmall,
        color = nudgeySemanticColors().textFaint.copy(alpha = 0.7f),
    )
}