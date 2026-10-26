package com.littlebridge.samplecodebase.core.navigation

/** A validated destination produced from a deep link. */
data class DeepLinkTarget(
    val route: String,
    val arguments: Map<String, String> = emptyMap(),
)

/** Outcome of resolving a raw deep link URI. */
sealed interface DeepLinkResolution {
    data class Allowed(val target: DeepLinkTarget) : DeepLinkResolution
    data class Blocked(val reason: String) : DeepLinkResolution
    data object Unknown : DeepLinkResolution
}

/**
 * Gate that decides whether a resolved target may be navigated to. Use it to
 * enforce auth, onboarding completion, feature-flag rollout, etc. A target that
 * is denied is never navigated to.
 */
fun interface DeepLinkGate {
    fun isAllowed(target: DeepLinkTarget): Boolean

    companion object {
        val AllowAll: DeepLinkGate = DeepLinkGate { true }
    }
}

/**
 * Parses and validates raw URIs into [DeepLinkTarget]s. Pure common code with no
 * platform dependencies; the result is applied to the NavController by the app.
 */
interface DeepLinkResolver {
    fun resolve(rawUri: String): DeepLinkResolution
}
