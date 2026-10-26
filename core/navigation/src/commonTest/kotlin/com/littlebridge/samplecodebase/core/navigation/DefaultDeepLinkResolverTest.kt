package com.littlebridge.samplecodebase.core.navigation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class DefaultDeepLinkResolverTest {

    private val resolver = DefaultDeepLinkResolver()

    @Test
    fun knownHostsAreAllowed() {
        assertEquals(
            DeepLinkTarget(AppRoute.Home.route),
            assertIs<DeepLinkResolution.Allowed>(resolver.resolve("sample://home")).target,
        )
        assertEquals(
            DeepLinkTarget(AppRoute.Settings.route),
            assertIs<DeepLinkResolution.Allowed>(resolver.resolve("sample://settings")).target,
        )
    }

    @Test
    fun unknownSchemeIsRejected() {
        assertIs<DeepLinkResolution.Unknown>(resolver.resolve("https://example.com/home"))
    }

    @Test
    fun unknownHostIsRejected() {
        assertIs<DeepLinkResolution.Unknown>(resolver.resolve("sample://admin"))
    }

    @Test
    fun malformedUriIsRejected() {
        assertIs<DeepLinkResolution.Unknown>(resolver.resolve("not-a-uri"))
    }

    @Test
    fun gateCanBlockAnAllowListedTarget() {
        val gated = DefaultDeepLinkResolver(gate = { false })
        val result = assertIs<DeepLinkResolution.Blocked>(gated.resolve("sample://settings"))
        assertTrue(result.reason.contains("settings"))
    }

    @Test
    fun schemeIsCaseInsensitive() {
        assertIs<DeepLinkResolution.Allowed>(resolver.resolve("SAMPLE://home"))
    }
}
