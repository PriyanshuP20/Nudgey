package com.littlebridge.nudgey.appgate

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.littlebridge.nudgey.feature.appgate.AppGateMonitorControl

class AndroidAppGateMonitorControl(
    context: Context,
) : AppGateMonitorControl {

    private val appContext = context.applicationContext

    override fun start() {
        ContextCompat.startForegroundService(
            appContext,
            Intent(appContext, AppGateMonitorService::class.java)
                .setAction(AppGateMonitorService.ACTION_START),
        )
    }

    override fun stop() {
        appContext.stopService(Intent(appContext, AppGateMonitorService::class.java))
    }
}
