package com.littlebridge.samplecodebase.core.common

/**
 * App-wide error contract. Open (not sealed) so higher layers can add domain
 * errors (e.g. `AuthError`) while the common implementations stay here.
 */
interface AppError {
    val message: String?

    data class Network(val cause: Throwable? = null) : AppError {
        override val message: String get() = cause?.message ?: "Network error"
    }

    data class Serialization(val cause: Throwable? = null) : AppError {
        override val message: String get() = cause?.message ?: "Failed to parse data"
    }

    data class Storage(val cause: Throwable? = null) : AppError {
        override val message: String get() = cause?.message ?: "Local storage error"
    }

    data class Unknown(val cause: Throwable? = null) : AppError {
        override val message: String get() = cause?.message ?: "Unknown error"
    }
}
