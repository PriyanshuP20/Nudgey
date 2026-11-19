package com.littlebridge.nudgey.update

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.BuildConfig
import com.littlebridge.nudgey.core.common.AppLinks
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.domain.content.UpdatePolicyRepository
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.update_later
import com.littlebridge.nudgey.localization.update_now
import com.littlebridge.nudgey.localization.update_required_body
import com.littlebridge.nudgey.localization.update_required_title
import com.littlebridge.nudgey.localization.update_soft_body
import com.littlebridge.nudgey.localization.update_soft_title
import com.littlebridge.nudgey.web.AndroidUrlOpener
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

/**
 * Enforces the server update policy (task_13): below minSupportedVersion the
 * dialog is blocking; below softPromptVersion it is dismissible once per
 * version. The live policy targets 1.0.0, so development builds are unaffected.
 */
@Composable
fun UpdateGate() {
    val repository = koinInject<UpdatePolicyRepository>()
    val policy by repository.policy.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Retry once per composition if the startup fetch failed; policies are
    // otherwise refreshed at app start.
    LaunchedEffect(Unit) {
        if (policy == null) repository.refresh()
    }

    val value = policy ?: return

    val currentVersion = BuildConfig.VERSION_NAME
    val forced = compareVersions(currentVersion, value.minSupportedVersion) < 0
    val soft = !forced && compareVersions(currentVersion, value.softPromptVersion) < 0
    if (!forced && !soft) return

    val prefs = remember(context) {
        context.getSharedPreferences(UPDATE_PREFS, Context.MODE_PRIVATE)
    }
    var dismissed by remember(value.softPromptVersion, forced) {
        mutableStateOf(soft && prefs.getString(KEY_DISMISSED_VERSION, null) == value.softPromptVersion)
    }
    if (dismissed) return

    val opener = remember(context) { AndroidUrlOpener(context) }
    val palette = nudgeyTheme().palette
    // Never leave the blocking dialog with a dead button.
    val storeUrl = value.storeUrl.takeIf { it.isNotBlank() } ?: AppLinks.PLAY_STORE

    fun dismiss() {
        prefs.edit().putString(KEY_DISMISSED_VERSION, value.softPromptVersion).apply()
        dismissed = true
    }

    Dialog(
        onDismissRequest = { if (!forced) dismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !forced,
            dismissOnClickOutside = !forced,
        ),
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
                .background(Brush.verticalGradient(listOf(palette.accent.copy(alpha = 0.04f), palette.glassTintBottom)))
                .border(1.dp, palette.glassBorderBottom, RoundedCornerShape(NudgeyRadius.XLarge))
                .padding(NudgeySpacing.XXLarge),
        ) {
            Text(
                text = stringResource(
                    if (forced) Res.string.update_required_title else Res.string.update_soft_title,
                ),
                style = MaterialTheme.typography.titleLarge,
                color = palette.textHigh,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(
                    if (forced) Res.string.update_required_body else Res.string.update_soft_body,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMid,
            )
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
            if (!forced) {
                Spacer(Modifier.height(6.dp))
                TextButton(
                    onClick = { dismiss() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.textButtonColors(contentColor = palette.textMid),
                ) {
                    Text(stringResource(Res.string.update_later))
                }
            }
        }
    }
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

private const val UPDATE_PREFS = "nudgey_update"
private const val KEY_DISMISSED_VERSION = "dismissed_soft_version"
