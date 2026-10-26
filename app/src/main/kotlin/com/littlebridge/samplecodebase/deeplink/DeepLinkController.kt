package com.littlebridge.samplecodebase.deeplink

import com.littlebridge.samplecodebase.core.featureflags.Feature
import com.littlebridge.samplecodebase.core.featureflags.FeatureFlags
import com.littlebridge.samplecodebase.core.navigation.DeepLinkResolution
import com.littlebridge.samplecodebase.core.navigation.DeepLinkResolver
import com.littlebridge.samplecodebase.core.navigation.DeepLinkTarget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Bridges incoming platform URIs (intents / notification taps) to the Compose
 * NavController. The URI is resolved and gated by [DeepLinkResolver], and the
 * whole capability is additionally gated by `Feature.DEEP_LINKS`.
 */
class DeepLinkController(
    private val resolver: DeepLinkResolver,
    private val featureFlags: FeatureFlags,
) {
    private val _pending = MutableStateFlow<DeepLinkTarget?>(null)
    val pending: StateFlow<DeepLinkTarget?> = _pending.asStateFlow()

    fun handle(rawUri: String?) {
        if (rawUri.isNullOrBlank()) return
        if (!featureFlags.isEnabled(Feature.DEEP_LINKS)) return
        when (val result = resolver.resolve(rawUri)) {
            is DeepLinkResolution.Allowed -> _pending.value = result.target
            is DeepLinkResolution.Blocked -> Unit // Rejected by gate — do not navigate.
            DeepLinkResolution.Unknown -> Unit     // Not a known route — ignore.
        }
    }

    fun consume() {
        _pending.value = null
    }
}
