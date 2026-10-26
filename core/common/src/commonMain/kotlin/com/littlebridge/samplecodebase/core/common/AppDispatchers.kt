package com.littlebridge.samplecodebase.core.common

import kotlinx.coroutines.CoroutineDispatcher

/**
 * Abstraction over the coroutine dispatchers used across the app so that common
 * code never depends on platform-specific dispatchers (e.g. Dispatchers.IO is
 * JVM-only). Implementations are provided per platform via DI — no expect/actual.
 */
interface AppDispatchers {
    val main: CoroutineDispatcher
    val io: CoroutineDispatcher
    val default: CoroutineDispatcher
}
