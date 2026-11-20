package com.littlebridge.nudgey.update

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.BuildConfig
import com.littlebridge.nudgey.core.common.AppLinks
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.domain.content.AppUpdatePolicy
import com.littlebridge.nudgey.core.domain.content.MaintenancePolicy
import com.littlebridge.nudgey.core.domain.content.MaintenanceRepository
import com.littlebridge.nudgey.core.domain.content.UpdatePolicyRepository
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.maintenance_body
import com.littlebridge.nudgey.localization.maintenance_eta
import com.littlebridge.nudgey.localization.maintenance_retry
import com.littlebridge.nudgey.localization.maintenance_support
import com.littlebridge.nudgey.localization.maintenance_title
import com.littlebridge.nudgey.localization.update_later
import com.littlebridge.nudgey.localization.update_latest
import com.littlebridge.nudgey.localization.update_now
import com.littlebridge.nudgey.localization.update_required_body
import com.littlebridge.nudgey.localization.update_required_title
import com.littlebridge.nudgey.localization.update_retry
import com.littlebridge.nudgey.localization.update_soft_body
import com.littlebridge.nudgey.localization.update_soft_title
import com.littlebridge.nudgey.localization.update_support
import com.littlebridge.nudgey.web.AndroidUrlOpener
import kotlinx.coroutines.launch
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
    val palette = nudgeyTheme().palette
    val opener = remember(context) { AndroidUrlOpener(context) }
    val scope = rememberCoroutineScope()
    var refreshing by remember { mutableStateOf(false) }

    // Soft prompts are bounded by dismissal, per-version prompt count and the
    // reminder interval. Keys include the policy revision, so publishing a new
    // policy resets the soft-prompt lifecycle.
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

    if (force) {
        BackHandler(enabled = true) { }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .systemBarsPadding()
                .padding(NudgeySpacing.XLarge),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                UpdateCopy(title = title, message = message, policy = policy, palette = palette)
                Spacer(Modifier.height(22.dp))
                Button(
                    onClick = { opener.open(storeUrl) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = palette.onAccent,
                    ),
                ) {
                    Text(stringResource(Res.string.update_now))
                }
                if (onRetry != null) {
                    Spacer(Modifier.height(8.dp))
                    TextButton(
                        onClick = {
                            scope.launch {
                                refreshing = true
                                runCatching { onRetry() }
                                refreshing = false
                            }
                        },
                        enabled = !refreshing,
                        colors = ButtonDefaults.textButtonColors(contentColor = palette.textMid),
                    ) {
                        if (refreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = palette.textMid,
                            )
                        }
                        Text(stringResource(Res.string.update_retry))
                    }
                }
                TextButton(
                    onClick = { opener.open(AppLinks.supportMailto()) },
                    colors = ButtonDefaults.textButtonColors(contentColor = palette.textMid),
                ) {
                    Text(stringResource(Res.string.update_support))
                }
            }
        }
        return
    }

    Dialog(
        onDismissRequest = ::dismiss,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(NudgeySpacing.XLarge)
                .nudgeyStaticGlass(
                    shape = RoundedCornerShape(NudgeyRadius.XLarge),
                    tintTop = palette.glassOverlaySolid,
                    tintBottom = palette.glassTintBottom,
                    borderBrush = Brush.verticalGradient(
                        listOf(palette.glassBorderTop, palette.glassBorderBottom),
                    ),
                    shadowRadius = 20.dp,
                    sheenAlpha = palette.glassSheen.alpha,
                )
                .background(
                    Brush.verticalGradient(
                        listOf(palette.accent.copy(alpha = 0.04f), palette.glassTintBottom),
                    ),
                )
                .border(1.dp, palette.glassBorderBottom, RoundedCornerShape(NudgeyRadius.XLarge))
                .padding(NudgeySpacing.XXLarge),
        ) {
            UpdateCopy(title = title, message = message, policy = policy, palette = palette)
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = { opener.open(storeUrl) },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accent,
                    contentColor = palette.onAccent,
                ),
            ) {
                Text(stringResource(Res.string.update_now))
            }
            Spacer(Modifier.height(6.dp))
            TextButton(
                onClick = ::dismiss,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.textButtonColors(contentColor = palette.textMid),
            ) {
                Text(stringResource(Res.string.update_later))
            }
        }
    }
}

@Composable
private fun UpdateCopy(
    title: String,
    message: String,
    policy: AppUpdatePolicy,
    palette: com.littlebridge.nudgey.core.designsystem.theme.NudgeyPalette,
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = palette.textHigh,
    )
    Spacer(Modifier.height(10.dp))
    Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = palette.textMid,
    )
    val latest = policy.latestVersionName ?: policy.latestVersion
    if (latest.isNotBlank() && latest != "0.0.0") {
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(Res.string.update_latest, latest),
            style = MaterialTheme.typography.labelMedium,
            color = palette.textLow,
        )
    }
    if (policy.releaseNotes.isNotEmpty()) {
        Spacer(Modifier.height(10.dp))
        policy.releaseNotes.take(4).forEach { note ->
            Text(
                text = "• $note",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textLow,
            )
        }
    }
}

@Composable
private fun MaintenanceGate(
    policy: MaintenancePolicy,
    onRetry: suspend () -> MaintenancePolicy?,
) {
    BackHandler(enabled = true) { }
    val context = LocalContext.current
    val opener = remember(context) { AndroidUrlOpener(context) }
    val palette = nudgeyTheme().palette
    val scope = rememberCoroutineScope()
    var refreshing by remember { mutableStateOf(false) }
    val message = localized(policy.message) ?: stringResource(Res.string.maintenance_body)
    val recovery = policy.recoveryAtEpochMillis?.let {
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(it))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(NudgeySpacing.XXLarge),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(Res.string.maintenance_title),
                style = MaterialTheme.typography.headlineSmall,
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
            Button(
                onClick = {
                    scope.launch {
                        refreshing = true
                        runCatching { onRetry() }
                        refreshing = false
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(50),
                enabled = !refreshing,
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accent,
                    contentColor = palette.onAccent,
                ),
            ) {
                if (refreshing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = palette.onAccent,
                    )
                } else {
                    Text(stringResource(Res.string.maintenance_retry))
                }
            }
            Spacer(Modifier.height(8.dp))
            TextButton(
                onClick = { opener.open(AppLinks.supportMailto()) },
                colors = ButtonDefaults.textButtonColors(contentColor = palette.textMid),
            ) {
                Text(stringResource(Res.string.maintenance_support))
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

/**
 * Version-code enforcement is authoritative when present. Legacy policies
 * only carry dotted version names, so those fall back to name comparison.
 */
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
