package com.littlebridge.nudgey.core.navigation

/**
 * Default whitelist-based resolver. Only hosts explicitly mapped below are ever
 * turned into targets; everything else is [DeepLinkResolution.Unknown]. The
 * optional [gate] can further block an otherwise-valid target.
 */
class DefaultDeepLinkResolver(
    private val scheme: String = "nudgey",
    private val gate: DeepLinkGate = DeepLinkGate.AllowAll,
) : DeepLinkResolver {

    override fun resolve(rawUri: String): DeepLinkResolution {
        val separator = rawUri.indexOf("://")
        if (separator <= 0) return DeepLinkResolution.Unknown

        val uriScheme = rawUri.substring(0, separator)
        if (!uriScheme.equals(scheme, ignoreCase = true)) return DeepLinkResolution.Unknown

        val remainder = rawUri.substring(separator + 3)
        val host = remainder.substringBefore('/').substringBefore('?').lowercase()

        val target = when (host) {
            "home" -> DeepLinkTarget(AppRoute.Home.route)
            "settings" -> {
                val row = remainder.substringAfter('/', "")
                    .substringBefore('/')
                    .substringBefore('?')
                    .trim()
                DeepLinkTarget(
                    AppRoute.Settings.route,
                    arguments = if (row.isBlank()) emptyMap() else mapOf("settings_row" to row),
                )
            }
            "focus" -> DeepLinkTarget(AppRoute.Focus.route)
            "progress" -> DeepLinkTarget(AppRoute.Progress.route)
            "notifications" -> {
                val section = remainder.substringAfter('/', "")
                    .substringBefore('/')
                    .substringBefore('?')
                    .trim()
                if (section == "settings") {
                    DeepLinkTarget(AppRoute.NotificationSettings.route)
                } else {
                    DeepLinkTarget(AppRoute.Notifications.route)
                }
            }
            "app-limits" -> DeepLinkTarget(AppRoute.AppLimits.route)
            "garden" -> DeepLinkTarget(
                AppRoute.Progress.route,
                arguments = mapOf("destination" to "garden"),
            )
            "streak" -> DeepLinkTarget(
                AppRoute.Progress.route,
                arguments = mapOf("destination" to "streak"),
            )
            else -> return DeepLinkResolution.Unknown
        }

        return if (gate.isAllowed(target)) {
            DeepLinkResolution.Allowed(target)
        } else {
            DeepLinkResolution.Blocked("Destination '${target.route}' is gated")
        }
    }
}
