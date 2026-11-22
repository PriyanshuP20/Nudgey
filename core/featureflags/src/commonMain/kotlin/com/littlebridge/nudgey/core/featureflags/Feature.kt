package com.littlebridge.nudgey.core.featureflags

/**
 * Every user-facing capability is behind a typed flag. Add new features here —
 * never gate behaviour with an ad-hoc string.
 *
 * `defaultValue` is the safe fallback when no rule/override is available
 * (offline first launch, provider failure, etc.).
 *
 * `networkBacked` features are disabled by the global safe-mode kill switch;
 * local-only screens remain usable so the app cannot brick itself.
 */
enum class Feature(
    val key: String,
    val defaultValue: Boolean,
    val description: String,
    val networkBacked: Boolean = false,
) {
    TODAY("feature.today", false, "Today destination"),
    APP_GATE("feature.app_gate", false, "Mindful app limits and app gate"),
    APP_GATE_HARD("feature.app_gate.hard", true, "Allow PREVENT-hard app limits"),
    LIVING_FOREST("feature.living_forest", false, "Living Forest progress in the Forest theme"),
    LIVING_FOREST_WORLD("feature.living_forest.world", false, "Immersive My Forest world"),
    HOME("feature.home", true, "Home screen"),
    FOCUS("feature.focus", true, "Focus mode"),
    SETTINGS("feature.settings", true, "Settings screen"),
    MISSIONS("feature.missions", true, "Missions screen"),
    PROGRESS("feature.progress", true, "Progress screen"),
    ACTIVITIES("feature.activities", true, "Try something instead activities"),
    NOTIFICATIONS("feature.notifications", true, "Local notifications", networkBacked = true),
    DEEP_LINKS("feature.deeplinks", true, "Incoming deep links"),
    TELEMETRY("feature.telemetry", true, "Analytics and crash reporting", networkBacked = true),
    BACKEND("feature.backend", true, "Remote backend and account sync", networkBacked = true),
    SYNC("feature.sync", true, "Background push/pull synchronization", networkBacked = true),
    THEMES("feature.themes", true, "Theme selection (System / Forest / Ocean / White / Dark)"),
    CONTENT_REMOTE("feature.content.remote", true, "Server-driven activity content", networkBacked = true),
    ;

    companion object {
        fun fromKey(key: String): Feature? = entries.firstOrNull { it.key == key }
    }
}
