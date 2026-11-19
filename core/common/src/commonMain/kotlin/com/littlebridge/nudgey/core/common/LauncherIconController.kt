package com.littlebridge.nudgey.core.common

/**
 * Runtime launcher-icon choice. Android implements this with activity aliases;
 * other targets keep the bundled icon and treat this as a no-op.
 */
enum class LauncherIcon {
    CLASSIC,
    OCEAN,
}

interface LauncherIconController {
    fun current(): LauncherIcon

    /** Applies the icon and returns false when the platform rejected it. */
    fun set(icon: LauncherIcon): Boolean
}
