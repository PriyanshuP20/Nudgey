package com.littlebridge.nudgey.core.common

/**
 * iOS logging is intentionally inert until the iOS app shell and its logging
 * integration ship; this avoids leaking payloads to the system console.
 */
actual object AppLog {
    actual fun debug(message: String) = Unit

    actual fun warn(message: String, error: Throwable?) = Unit
}
