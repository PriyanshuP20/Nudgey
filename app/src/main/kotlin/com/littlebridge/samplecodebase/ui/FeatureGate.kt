package com.littlebridge.samplecodebase.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.samplecodebase.core.featureflags.Feature
import com.littlebridge.samplecodebase.core.featureflags.FeatureFlags
import org.koin.compose.koinInject

/**
 * Renders [content] only when [feature] is enabled. Prefer gating at the
 * navigation/use-case boundary; use this for progressive disclosure inside a
 * screen.
 */
@Composable
fun FeatureGate(
    feature: Feature,
    content: @Composable () -> Unit,
) {
    val featureFlags = koinInject<FeatureFlags>()
    val snapshot by featureFlags.snapshot.collectAsStateWithLifecycle()
    if (snapshot.isEnabled(feature)) content()
}
