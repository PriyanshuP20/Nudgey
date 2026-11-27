package com.littlebridge.nudgey.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureParam
import com.littlebridge.nudgey.core.featureflags.FeatureParams
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.diagnostics_close
import com.littlebridge.nudgey.localization.diagnostics_copy_report
import com.littlebridge.nudgey.localization.diagnostics_subtitle
import com.littlebridge.nudgey.localization.diagnostics_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import java.text.DateFormat
import java.util.Date

/**
 * Debug-only remote-config diagnostics: revision/ETag/age, last refresh result,
 * kill switches, overrides, typed parameter values and each flag's winning rule.
 */
@Composable
fun FeatureDiagnosticsDialog(onDismiss: () -> Unit) {
    val featureFlags = koinInject<FeatureFlags>()
    val snapshot by featureFlags.snapshot.collectAsStateWithLifecycle()
    val diagnostics = featureFlags.diagnostics()
    val anonymousId = remember { featureFlags.anonymousId() }
    val clipboard = LocalClipboardManager.current
    val report = remember(snapshot, diagnostics, anonymousId) {
        buildString {
            appendLine("Nudgey remote config diagnostics")
            appendLine("anonymousId=$anonymousId")
            appendLine("revision=${diagnostics.revision}")
            appendLine("source=${diagnostics.source}")
            appendLine("etag=${diagnostics.etag ?: "-"}")
            appendLine("fetchedAt=${time(diagnostics.fetchedAtEpochMillis)}")
            appendLine("lastChecked=${time(diagnostics.lastCheckedAtEpochMillis)}")
            appendLine("lastResult=${diagnostics.lastResult ?: "-"}")
            appendLine("lastError=${diagnostics.lastError ?: "-"}")
            appendLine("killSwitches=${snapshot.killSwitches.joinToString()}")
            appendLine("overrides=${snapshot.overriddenKeys.joinToString()}")
            appendLine("values=${snapshot.configValues}")
            FeatureParams.all.forEach { param ->
                appendLine("${param.key}=${formatParam(featureFlags, param)}")
            }
            Feature.entries.forEach { feature ->
                val rule = snapshot.rules[feature.key]
                appendLine(
                    "${feature.key}=${snapshot.isEnabled(feature)}" +
                        " override=${feature.key in snapshot.overriddenKeys}" +
                        " rule=${rule?.enabled ?: "-"}" +
                        " rollout=${rule?.rolloutPercentage ?: "-"}",
                )
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(NudgeyRadius.XLarge),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.88f),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(NudgeySpacing.XLarge),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    Text(
                        text = stringResource(Res.string.diagnostics_title),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = stringResource(Res.string.diagnostics_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                item { Section("Pipeline") }
                item { DiagnosticRow("Revision", diagnostics.revision.toString()) }
                item { DiagnosticRow("Source", diagnostics.source) }
                item { DiagnosticRow("ETag", diagnostics.etag ?: "—") }
                item { DiagnosticRow("Fetched", ageLabel(diagnostics.fetchedAtEpochMillis)) }
                item { DiagnosticRow("Last checked", ageLabel(diagnostics.lastCheckedAtEpochMillis)) }
                item { DiagnosticRow("Last result", diagnostics.lastResult ?: "—") }
                item { DiagnosticRow("Last error", diagnostics.lastError ?: "—") }
                item { Section("Rollout identity") }
                item {
                    DiagnosticRow("Anonymous ID", anonymousId.ifBlank { "—" })
                }
                item { Section("Safety") }
                item {
                    DiagnosticRow(
                        "Kill switches",
                        snapshot.killSwitches.ifEmpty { setOf("none") }.joinToString(),
                    )
                }
                item {
                    DiagnosticRow(
                        "Debug overrides",
                        snapshot.overriddenKeys.ifEmpty { setOf("none") }.joinToString(),
                    )
                }
                item { Section("Typed parameters") }
                items(FeatureParams.all) { param ->
                    DiagnosticRow(
                        param.key,
                        formatParam(featureFlags, param) +
                            " (default ${param.defaultValue})",
                    )
                }
                item { Section("Flags & winning rules") }
                items(Feature.entries.toList()) { feature ->
                    val rule = snapshot.rules[feature.key]
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(feature.key, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = if (snapshot.isEnabled(feature)) "on" else "off",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        val tags = buildList {
                            if (feature.key in snapshot.overriddenKeys) add("override")
                            if (feature.key in snapshot.killSwitches) add("kill")
                            rule?.let {
                                if (it.rolloutPercentage in 1..99) add("rollout ${it.rolloutPercentage}%")
                                if (it.platforms.isNotEmpty()) add(it.platforms.joinToString("/"))
                                if (it.channels.isNotEmpty()) add(it.channels.joinToString("/"))
                                if (it.minVersionCode != null) add("min v${it.minVersionCode}")
                                if (it.maxVersionCode != null) add("max v${it.maxVersionCode}")
                            }
                        }
                        if (tags.isNotEmpty()) {
                            Text(
                                text = tags.joinToString(" · "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                item {
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { clipboard.setText(AnnotatedString(report)) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(stringResource(Res.string.diagnostics_copy_report))
                        }
                        TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                            Text(stringResource(Res.string.diagnostics_close))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Section(title: String) {
    Column {
        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
        Text(title, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun DiagnosticRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun <T> formatParam(featureFlags: FeatureFlags, param: FeatureParam<T>): String =
    runCatching { featureFlags.value(param).toString() }.getOrDefault("?")

private fun time(epochMillis: Long?): String {
    if (epochMillis == null || epochMillis <= 0L) return "—"
    return DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
        .format(Date(epochMillis))
}

private fun ageLabel(epochMillis: Long?): String {
    if (epochMillis == null || epochMillis <= 0L) return "—"
    val ageSeconds = ((System.currentTimeMillis() - epochMillis) / 1000L).coerceAtLeast(0L)
    val age = when {
        ageSeconds < 60 -> "${ageSeconds}s ago"
        ageSeconds < 3_600 -> "${ageSeconds / 60}m ago"
        ageSeconds < 86_400 -> "${ageSeconds / 3_600}h ago"
        else -> "${ageSeconds / 86_400}d ago"
    }
    return "$age · ${time(epochMillis)}"
}
