package com.littlebridge.nudgey.core.common

/**
 * Minimal logging facade for shared code. Debug builds may surface these
 * messages; release builds must never log bearer tokens, user content, or
 * notification payloads through it.
 */
expect object AppLog {
    fun debug(message: String)
    fun warn(message: String, error: Throwable? = null)
}
