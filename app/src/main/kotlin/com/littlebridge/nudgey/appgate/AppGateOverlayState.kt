package com.littlebridge.nudgey.appgate

/** Tracks the currently shown gate so the monitor cannot stack overlays. */
object AppGateOverlayState {
    @Volatile
    var visiblePackage: String? = null
        private set

    fun isVisibleFor(packageName: String): Boolean = visiblePackage == packageName

    fun markVisible(packageName: String) {
        visiblePackage = packageName
    }

    fun clear(packageName: String? = null) {
        if (packageName == null || visiblePackage == packageName) visiblePackage = null
    }
}
