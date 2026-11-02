package com.littlebridge.nudgey.core.featureflags

/**
 * Every user-facing capability is behind a typed flag. Add new features here —
 * never gate behaviour with an ad-hoc string.
 *
 * `defaultValue` is the safe fallback when no rule/override is available
 * (offline first launch, provider failure, etc.).
 */
enum class Feature(
    val key: String,
    val defaultValue: Boolean,
    val description: String,
) {
    HOME("feature.home", true, "Home screen"),
    FOCUS("feature.focus", true, "Focus mode"),
    SETTINGS("feature.settings", true, "Settings screen"),
    MISSIONS("feature.missions", true, "Missions screen"),
    PROGRESS("feature.progress", true, "Progress screen"),
    ACTIVITIES("feature.activities", true, "Try something instead activities"),
    NOTIFICATIONS("feature.notifications", true, "Local notifications"),
    DEEP_LINKS("feature.deeplinks", true, "Incoming deep links"),
    TELEMETRY("feature.telemetry", true, "Analytics and crash reporting"),
    BACKEND("feature.backend", true, "Remote backend and account sync"),
    SYNC("feature.sync", true, "Background push/pull synchronization"),
    THEMES("feature.themes", true, "Dynamic theme selection (Forest / White / Dark)"),
    CONTENT_REMOTE("feature.content.remote", true, "Server-driven activity content"),
    ;

    companion object {
        fun fromKey(key: String): Feature? = entries.firstOrNull { it.key == key }
    }
}
