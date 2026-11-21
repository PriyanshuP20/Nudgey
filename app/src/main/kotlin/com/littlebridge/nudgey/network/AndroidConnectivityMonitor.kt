package com.littlebridge.nudgey.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import com.littlebridge.nudgey.core.common.AppLog
import com.littlebridge.nudgey.core.common.ConnectivityMonitor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Tracks the default network's validated internet capability. The initial
 * value is computed synchronously so the first composition does not flash an
 * offline banner on a connected device.
 */
class AndroidConnectivityMonitor(context: Context) : ConnectivityMonitor {

    private val manager = context.applicationContext
        .getSystemService(ConnectivityManager::class.java)

    private val _isOnline = MutableStateFlow(manager.isValidatedOnline())
    override val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            update(manager.isValidatedOnline())
        }

        override fun onLost(network: Network) {
            update(manager.isValidatedOnline())
        }

        override fun onCapabilitiesChanged(
            network: Network,
            capabilities: NetworkCapabilities,
        ) {
            update(capabilities.isUsableInternet())
        }
    }

    init {
        runCatching { manager.registerDefaultNetworkCallback(callback) }
    }

    private fun update(online: Boolean) {
        if (_isOnline.value != online) {
            AppLog.debug("NudgeyConnectivity: online=$online")
        }
        _isOnline.value = online
    }
}

private fun ConnectivityManager.isValidatedOnline(): Boolean =
    getNetworkCapabilities(activeNetwork)?.isUsableInternet() == true

private fun NetworkCapabilities.isUsableInternet(): Boolean =
    hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
        hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
