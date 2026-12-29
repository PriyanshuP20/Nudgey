package com.littlebridge.nudgey.core.navigation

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
            assertIs<DeepLinkResolution.Allowed>(resolver.resolve("nudgey://home")).target,
        )
        assertEquals(
            DeepLinkTarget(AppRoute.Settings.route),
            assertIs<DeepLinkResolution.Allowed>(resolver.resolve("nudgey://settings")).target,
        )
        assertEquals(
            DeepLinkTarget(AppRoute.Focus.route),
            assertIs<DeepLinkResolution.Allowed>(resolver.resolve("nudgey://focus")).target,
        )
        assertEquals(
            DeepLinkTarget(
                AppRoute.Progress.route,
                arguments = mapOf("destination" to "garden"),
            ),
            assertIs<DeepLinkResolution.Allowed>(resolver.resolve("nudgey://garden")).target,
        )
        assertEquals(
            DeepLinkTarget(
                AppRoute.Progress.route,
                arguments = mapOf("destination" to "streak"),
            ),
            assertIs<DeepLinkResolution.Allowed>(resolver.resolve("nudgey://streak")).target,
        )
    }

    @Test
    fun notificationSettingsDeepLinkIsExplicit() {
        assertEquals(
            DeepLinkTarget(AppRoute.NotificationSettings.route),
            assertIs<DeepLinkResolution.Allowed>(
                resolver.resolve("nudgey://notifications/settings"),
            ).target,
        )
        assertEquals(
            DeepLinkTarget(AppRoute.Notifications.route),
            assertIs<DeepLinkResolution.Allowed>(
                resolver.resolve("nudgey://notifications"),
            ).target,
        )
    }

    @Test
    fun settingsRowIsCarriedAsAnArgument() {
        assertEquals(
            DeepLinkTarget(
                AppRoute.Settings.route,
                arguments = mapOf("settings_row" to "notifications"),
            ),
            assertIs<DeepLinkResolution.Allowed>(
                resolver.resolve("nudgey://settings/notifications"),
            ).target,
        )
    }

    @Test
    fun unknownSchemeIsRejected() {
        assertIs<DeepLinkResolution.Unknown>(resolver.resolve("https://example.com/home"))
    }

    @Test
    fun unknownHostIsRejected() {
        assertIs<DeepLinkResolution.Unknown>(resolver.resolve("nudgey://admin"))
    }

    @Test
    fun malformedUriIsRejected() {
        assertIs<DeepLinkResolution.Unknown>(resolver.resolve("not-a-uri"))
    }

    @Test
    fun gateCanBlockAnAllowListedTarget() {
        val gated = DefaultDeepLinkResolver(gate = { false })
        val result = assertIs<DeepLinkResolution.Blocked>(gated.resolve("nudgey://settings"))
        assertTrue(result.reason.contains("settings"))
    }

    @Test
    fun schemeIsCaseInsensitive() {
        assertIs<DeepLinkResolution.Allowed>(resolver.resolve("NUDGEY://home"))
    }
}
