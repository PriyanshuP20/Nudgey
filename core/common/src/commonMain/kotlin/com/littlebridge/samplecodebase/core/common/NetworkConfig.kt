package com.littlebridge.samplecodebase.core.common

/**
 * Network configuration provided by the platform app (per build type / environment).
 * Keeps the base URL out of shared modules.
 */
data class NetworkConfig(
    val baseUrl: String,
)
