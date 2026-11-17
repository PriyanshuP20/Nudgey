package com.littlebridge.nudgey.core.common

import android.util.Log

actual object AppLog {
    private const val TAG = "Nudgey"

    actual fun debug(message: String) {
        Log.d(TAG, message)
    }

    actual fun warn(message: String, error: Throwable?) {
        Log.w(TAG, message, error)
    }
}
