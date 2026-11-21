package com.littlebridge.nudgey.core.common

import kotlinx.coroutines.flow.StateFlow

/**
 * App-wide network availability. Implementations report a validated internet
 * connection rather than merely a connected interface, so the offline banner
 * matches what requests can actually reach.
 */
interface ConnectivityMonitor {
    val isOnline: StateFlow<Boolean>
}
