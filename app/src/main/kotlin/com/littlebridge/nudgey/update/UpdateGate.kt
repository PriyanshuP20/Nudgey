package com.littlebridge.nudgey.update

import android.content.Context
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.BuildConfig
import com.littlebridge.nudgey.core.common.AppLinks
import com.littlebridge.nudgey.core.designsystem.component.LocalNudgeyAppHealth
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.theme.NudgeyPalette
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.NudgeyThemeBundle
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themePainterOrNull
import com.littlebridge.nudgey.core.domain.content.AppUpdatePolicy
import com.littlebridge.nudgey.core.domain.content.MaintenancePolicy
import com.littlebridge.nudgey.core.domain.content.MaintenanceRepository
import com.littlebridge.nudgey.core.domain.content.UpdatePolicyRepository
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.error_link_open
import com.littlebridge.nudgey.localization.maintenance_body
import com.littlebridge.nudgey.localization.maintenance_eta
import com.littlebridge.nudgey.localization.maintenance_retry
import com.littlebridge.nudgey.localization.maintenance_retry_failed
import com.littlebridge.nudgey.localization.maintenance_support
import com.littlebridge.nudgey.localization.maintenance_title
import com.littlebridge.nudgey.localization.update_feature_fixes
import com.littlebridge.nudgey.localization.update_feature_improvements
import com.littlebridge.nudgey.localization.update_feature_smooth
import com.littlebridge.nudgey.localization.update_later
import com.littlebridge.nudgey.localization.update_latest
import com.littlebridge.nudgey.localization.update_now
import com.littlebridge.nudgey.localization.update_required_body
import com.littlebridge.nudgey.localization.update_required_title
import com.littlebridge.nudgey.localization.update_retry
import com.littlebridge.nudgey.localization.update_retry_failed
import com.littlebridge.nudgey.localization.update_soft_body
import com.littlebridge.nudgey.localization.update_soft_title
import com.littlebridge.nudgey.localization.update_support
import com.littlebridge.nudgey.web.AndroidUrlOpener
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

/**
 * Shell policy gate. Precedence follows the locked spec:
 * mandatory update -> maintenance -> soft update prompt.
 */
@Composable
fun AppPolicyGate() {
    val updateRepository = koinInject<UpdatePolicyRepository>()
    val maintenanceRepository = koinInject<MaintenanceRepository>()
    val updatePolicy by updateRepository.policy.collectAsStateWithLifecycle()
    val maintenancePolicy by maintenanceRepository.policy.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        if (updatePolicy == null) updateRepository.refresh()
        if (maintenancePolicy == null) maintenanceRepository.refresh()
    }

    val decision = updatePolicy?.let {
        evaluateUpdate(it, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE)
    }
    val maintenanceActive = maintenancePolicy?.isActive(System.currentTimeMillis()) == true

    when {
        decision?.force == true && updatePolicy != null -> UpdatePrompt(
            policy = updatePolicy!!,
            force = true,
            onRetry = updateRepository::refresh,
        )

        maintenanceActive && maintenancePolicy != null -> MaintenanceGate(
            policy = maintenancePolicy!!,
            onRetry = maintenanceRepository::refresh,
        )

        decision?.soft == true && updatePolicy != null -> UpdatePrompt(
            policy = updatePolicy!!,
            force = false,
            onRetry = null,
        )
    }
}

@Composable
private fun UpdatePrompt(
    policy: AppUpdatePolicy,
    force: Boolean,
    onRetry: (suspend () -> AppUpdatePolicy?)?,
) {
    val context = LocalContext.current
    val theme = nudgeyTheme()
    val palette = theme.palette
    val opener = remember(context) { AndroidUrlOpener(context) }
    val scope = rememberCoroutineScope()
    val updateProvider = koinInject<AppUpdateProvider>()
    var refreshing by remember { mutableStateOf(false) }
    var updating by remember { mutableStateOf(false) }
    var actionError by remember { mutableStateOf<String?>(null) }
    val retryFailedText = stringResource(Res.string.update_retry_failed)
    val linkFailedText = stringResource(Res.string.error_link_open)
    val appHealth = LocalNudgeyAppHealth.current

    val softKey = "${policy.revision}:${policy.softPromptVersionCode ?: policy.softPromptVersion}"
    val prefs = remember(context) {
        context.getSharedPreferences(UPDATE_PREFS, Context.MODE_PRIVATE)
    }
    var dismissed by remember(softKey, force) {
        mutableStateOf(!force && prefs.getBoolean("dismissed:$softKey", false))
    }
    val promptCount = remember(softKey, force) { prefs.getInt("count:$softKey", 0) }
    val lastShown = remember(softKey, force) { prefs.getLong("last:$softKey", 0L) }
    val withinPromptLimit = promptCount < policy.maxPromptsPerVersion
    val afterReminderInterval = lastShown == 0L ||
        System.currentTimeMillis() - lastShown >= policy.remindAfterHours.coerceAtLeast(1) * 3_600_000L
    val softVisible = !force && !dismissed && withinPromptLimit && afterReminderInterval

    LaunchedEffect(softKey, force, softVisible) {
        if (softVisible) {
            prefs.edit()
                .putInt("count:$softKey", promptCount + 1)
                .putLong("last:$softKey", System.currentTimeMillis())
                .apply()
        }
    }

    if (!force && !softVisible) return

    val storeUrl = policy.storeUrl.takeIf { it.isNotBlank() }
        ?: policy.fallbackUrl.takeIf { it.isNotBlank() }
        ?: AppLinks.PLAY_STORE
    val title = localized(policy.title) ?: stringResource(
        if (force) Res.string.update_required_title else Res.string.update_soft_title,
    )
    val message = localized(policy.message) ?: stringResource(
        if (force) Res.string.update_required_body else Res.string.update_soft_body,
    )

    fun dismiss() {
        prefs.edit().putBoolean("dismissed:$softKey", true).apply()
        dismissed = true
    }

    fun retry() {
        if (onRetry == null) return
        scope.launch {
            refreshing = true
            val result = runCatching { onRetry() }
            // Config repositories fall back to cached policy on a failed fetch,
            // so a successful call alone is not proof the retry worked. Connectivity
            // is the additional signal the shell already exposes to every screen.
            val failed = result.isFailure || result.getOrNull() == null || appHealth.offline
            actionError = if (failed) retryFailedText else null
            refreshing = false
        }
    }

    fun startUpdate() {
        if (updating) return
        scope.launch {
            updating = true
            val activity = context.findActivity()
            val result = runCatching {
                updateProvider.start(
                    activity,
                    if (force) AppUpdateFlow.IMMEDIATE else AppUpdateFlow.FLEXIBLE,
                )
            }.getOrElse { AppUpdateResult.Failed(it.message) }
            actionError = if (result is AppUpdateResult.Started) {
                null
            } else if (!opener.open(storeUrl)) {
                // Play unavailable (sideloaded/unsupported) and no browser could
                // be launched either: never leave Update now with a dead end.
                linkFailedText
            } else {
                null
            }
            updating = false
        }
    }

    if (force) {
        ForceUpdateOverlay(
            title = title,
            message = message,
            policy = policy,
            theme = theme,
            palette = palette,
            refreshing = refreshing,
            updating = updating,
            onUpdate = ::startUpdate,
            onRetry = onRetry?.let { ::retry },
            onSupport = {
                if (!opener.open(AppLinks.supportMailto())) actionError = linkFailedText
            },
            error = actionError,
        )
    } else {
        SoftUpdateSheet(
            title = title,
            message = message,
            theme = theme,
            palette = palette,
            updating = updating,
            onUpdate = ::startUpdate,
            onDismiss = ::dismiss,
            error = actionError,
        )
    }
}

@Composable
private fun ForceUpdateOverlay(
    title: String,
    message: String,
    policy: AppUpdatePolicy,
    theme: NudgeyThemeBundle,
    palette: NudgeyPalette,
    refreshing: Boolean,
    updating: Boolean,
    onUpdate: () -> Unit,
    onRetry: (() -> Unit)?,
    onSupport: () -> Unit,
    error: String?,
) {
    BackHandler(enabled = true) { }
    val sheet = MaterialTheme.colorScheme.surface
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .systemBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 760.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(sheet)
                .border(1.dp, palette.glassBorderTop, RoundedCornerShape(32.dp))
                .verticalScroll(rememberScrollState()),
        ) {
            UpdateHero(theme = theme, force = true, sheetColor = sheet)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = NudgeySpacing.XXLarge)
                    .padding(top = 4.dp, bottom = NudgeySpacing.XXLarge),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = palette.textHigh,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.textMid,
                    textAlign = TextAlign.Center,
                )
                UpdateLatest(policy = policy, palette = palette)
                Spacer(Modifier.height(24.dp))
                UpdateButton(
                    palette = palette,
                    arrow = true,
                    busy = updating,
                    onClick = onUpdate,
                )
                if (onRetry != null) {
                    TextButton(
                        onClick = onRetry,
                        enabled = !refreshing,
                        colors = ButtonDefaults.textButtonColors(contentColor = palette.textMid),
                    ) {
                        Text(stringResource(Res.string.update_retry))
                    }
                }
                InlineActionError(
                    message = error,
                    palette = palette,
                    modifier = Modifier.padding(top = NudgeySpacing.Small),
                )
                TextButton(
                    onClick = onSupport,
                    colors = ButtonDefaults.textButtonColors(contentColor = palette.textMid),
                ) {
                    Text(stringResource(Res.string.update_support))
                }
            }
        }
    }
}

@Composable
private fun SoftUpdateSheet(
    title: String,
    message: String,
    theme: NudgeyThemeBundle,
    palette: NudgeyPalette,
    updating: Boolean,
    onUpdate: () -> Unit,
    onDismiss: () -> Unit,
    error: String?,
) {
    BackHandler(onBack = onDismiss)
    val sheet = MaterialTheme.colorScheme.surface
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(onClick = onDismiss),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .heightIn(max = 820.dp)
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .background(sheet)
                .clickable(onClick = {})
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState()),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(palette.textHigh.copy(alpha = 0.35f)),
                )
            }
            UpdateHero(theme = theme, force = false, sheetColor = sheet)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = NudgeySpacing.XXLarge)
                    .padding(bottom = NudgeySpacing.XXLarge),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.textHigh,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textMid,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(20.dp))
                UpdateFeatureRow(palette = palette)
                Spacer(Modifier.height(24.dp))
                UpdateButton(
                    palette = palette,
                    arrow = false,
                    busy = updating,
                    onClick = onUpdate,
                )
                InlineActionError(
                    message = error,
                    palette = palette,
                    modifier = Modifier.padding(top = NudgeySpacing.Small),
                )
                Spacer(Modifier.height(6.dp))
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.textButtonColors(contentColor = palette.textMid),
                ) {
                    Text(stringResource(Res.string.update_later))
                }
            }
        }
    }
}

@Composable
private fun UpdateHero(
    theme: NudgeyThemeBundle,
    force: Boolean,
    sheetColor: Color,
) {
    val backdrop = themePainterOrNull(ThemeAssetSlot.UPDATE_HERO)
    val iconPainter = themePainterOrNull(ThemeAssetSlot.LOGO)
    val heroHeight = if (force) 236.dp else 268.dp
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(heroHeight),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = backdrop ?: ColorPainter(sheetColor),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomCenter,
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0f to Color.Transparent,
                            0.55f to Color.Transparent,
                            0.82f to sheetColor.copy(alpha = 0.78f),
                            1f to sheetColor,
                        ),
                    ),
                ),
        )
        Box(
            modifier = Modifier.size(if (force) 92.dp else 116.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(if (force) 88.dp else 100.dp)
                    .shadow(28.dp, RoundedCornerShape(26.dp), ambientColor = Color.Black)
                    .clip(RoundedCornerShape(26.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (iconPainter != null) {
                    Image(
                        painter = iconPainter,
                        contentDescription = null,
                        modifier = Modifier.size(if (force) 62.dp else 72.dp),
                        contentScale = ContentScale.Fit,
                    )
                }
            }
            if (!force) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(theme.palette.accent)
                        .border(2.dp, sheetColor, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ArrowDownward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = theme.palette.onAccent,
                    )
                }
            }
        }
    }
}

@Composable
private fun UpdateLatest(policy: AppUpdatePolicy, palette: NudgeyPalette) {
    val latest = policy.latestVersionName ?: policy.latestVersion
    if (latest.isNotBlank() && latest != "0.0.0") {
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(Res.string.update_latest, latest),
            style = MaterialTheme.typography.labelMedium,
            color = palette.textLow,
        )
    }
}

@Composable
private fun UpdateButton(
    palette: NudgeyPalette,
    arrow: Boolean,
    busy: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .shadow(18.dp, NudgeyRadius.PillShape, ambientColor = palette.accent.copy(alpha = 0.4f))
            .clip(NudgeyRadius.PillShape)
            .background(
                Brush.horizontalGradient(
                    listOf(palette.accentSecondary, palette.accent, palette.accentSecondary),
                ),
            )
            .clickable(enabled = !busy, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (busy) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.dp,
                color = palette.onAccent,
            )
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(Res.string.update_now),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = palette.onAccent,
                )
                if (arrow) {
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Outlined.ArrowForward,
                        contentDescription = null,
                        tint = palette.onAccent,
                    )
                }
            }
        }
    }
}

@Composable
private fun UpdateFeatureRow(palette: NudgeyPalette) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        UpdateFeature(
            icon = { Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = palette.accent) },
            label = stringResource(Res.string.update_feature_smooth),
            palette = palette,
            modifier = Modifier.weight(1f),
        )
        FeatureDivider(palette)
        UpdateFeature(
            icon = { Icon(Icons.Outlined.BugReport, contentDescription = null, tint = palette.accent) },
            label = stringResource(Res.string.update_feature_fixes),
            palette = palette,
            modifier = Modifier.weight(1f),
        )
        FeatureDivider(palette)
        UpdateFeature(
            icon = { Icon(Icons.Outlined.BarChart, contentDescription = null, tint = palette.accent) },
            label = stringResource(Res.string.update_feature_improvements),
            palette = palette,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun UpdateFeature(
    icon: @Composable () -> Unit,
    label: String,
    palette: NudgeyPalette,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(palette.textHigh.copy(alpha = 0.06f))
                .border(1.dp, palette.glassBorderTop, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            icon()
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = palette.textMid,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun FeatureDivider(palette: NudgeyPalette) {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(48.dp)
            .background(palette.glassBorderTop),
    )
}

@Composable
private fun InlineActionError(
    message: String?,
    palette: NudgeyPalette,
    modifier: Modifier = Modifier,
) {
    if (message == null) return
    Text(
        text = message,
        style = MaterialTheme.typography.bodySmall,
        color = palette.danger,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .testTag("policy_action_error")
            .semantics { liveRegion = LiveRegionMode.Polite },
    )
}

@Composable
private fun MaintenanceGate(
    policy: MaintenancePolicy,
    onRetry: suspend () -> MaintenancePolicy?,
) {
    BackHandler(enabled = true) { }
    val context = LocalContext.current
    val opener = remember(context) { AndroidUrlOpener(context) }
    val theme = nudgeyTheme()
    val palette = theme.palette
    val scope = rememberCoroutineScope()
    var refreshing by remember { mutableStateOf(false) }
    var actionError by remember { mutableStateOf<String?>(null) }
    val retryFailedText = stringResource(Res.string.maintenance_retry_failed)
    val linkFailedText = stringResource(Res.string.error_link_open)
    val appHealth = LocalNudgeyAppHealth.current
    val message = localized(policy.message) ?: stringResource(Res.string.maintenance_body)
    val recovery = policy.recoveryAtEpochMillis?.let {
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(it))
    }
    val sheet = MaterialTheme.colorScheme.surface

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(NudgeySpacing.XXLarge),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(32.dp))
                .background(sheet)
                .border(1.dp, palette.glassBorderTop, RoundedCornerShape(32.dp))
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            UpdateHero(theme = theme, force = true, sheetColor = sheet)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = NudgeySpacing.XXLarge)
                    .padding(bottom = NudgeySpacing.XXLarge),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(Res.string.maintenance_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.textHigh,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textMid,
                    textAlign = TextAlign.Center,
                )
                if (recovery != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = stringResource(Res.string.maintenance_eta, recovery),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textLow,
                        textAlign = TextAlign.Center,
                    )
                }
                Spacer(Modifier.height(24.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(NudgeyRadius.PillShape)
                        .background(Brush.horizontalGradient(listOf(palette.accentSecondary, palette.accent)))
                        .clickable(enabled = !refreshing) {
                            scope.launch {
                                refreshing = true
                                val result = runCatching { onRetry() }
                                val failed = result.isFailure ||
                                    result.getOrNull() == null ||
                                    appHealth.offline
                                actionError = if (failed) retryFailedText else null
                                refreshing = false
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(Res.string.maintenance_retry),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.onAccent,
                    )
                }
                InlineActionError(
                    message = actionError,
                    palette = palette,
                    modifier = Modifier.padding(top = NudgeySpacing.Small),
                )
                TextButton(
                    onClick = {
                        if (!opener.open(AppLinks.supportMailto())) actionError = linkFailedText
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = palette.textMid),
                ) {
                    Text(stringResource(Res.string.maintenance_support))
                }
            }
        }
    }
}

internal data class UpdateDecision(
    val force: Boolean,
    val soft: Boolean,
)

internal fun evaluateUpdate(
    policy: AppUpdatePolicy,
    currentVersionName: String,
    currentVersionCode: Int,
): UpdateDecision {
    val forced = policy.forceUpdateEnabled && isBelow(
        requiredCode = policy.minSupportedVersionCode,
        requiredName = policy.minSupportedVersion,
        currentCode = currentVersionCode,
        currentName = currentVersionName,
    )
    val soft = !forced && policy.softUpdateEnabled && isBelow(
        requiredCode = policy.softPromptVersionCode,
        requiredName = policy.softPromptVersion,
        currentCode = currentVersionCode,
        currentName = currentVersionName,
    )
    return UpdateDecision(force = forced, soft = soft)
}

private fun isBelow(
    requiredCode: Int?,
    requiredName: String,
    currentCode: Int,
    currentName: String,
): Boolean = if (requiredCode != null && requiredCode > 0) {
    currentCode < requiredCode
} else {
    compareVersions(currentName, requiredName) < 0
}

/** Numeric dotted version comparison (`1.0` == `1.0.0`). */
internal fun compareVersions(current: String, required: String): Int {
    fun parse(value: String): List<Int> = value.trim()
        .removePrefix("v")
        .substringBefore('-')
        .split('.')
        .map { part -> part.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
    val left = parse(current)
    val right = parse(required)
    val size = maxOf(left.size, right.size, 3)
    for (index in 0 until size) {
        val a = left.getOrElse(index) { 0 }
        val b = right.getOrElse(index) { 0 }
        if (a != b) return a.compareTo(b)
    }
    return 0
}

private fun localized(copy: Map<String, String>): String? {
    if (copy.isEmpty()) return null
    val language = Locale.getDefault().language
    return copy[language]
        ?: copy["en"]
        ?: copy.values.firstOrNull { it.isNotBlank() }
}

private const val UPDATE_PREFS = "nudgey_update_prompts"
