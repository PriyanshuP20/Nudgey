package com.littlebridge.nudgey.appgate

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.littlebridge.nudgey.core.domain.appgate.AppGateRepository
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import com.littlebridge.nudgey.feature.appgate.AppGateMonitorControl
import com.littlebridge.nudgey.feature.appgate.AppGatePermissions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext

class AppGateBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED &&
            intent?.action != Intent.ACTION_MY_PACKAGE_REPLACED
        ) return
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val koin = GlobalContext.get()
                if (!koin.get<FeatureFlags>().isEnabled(Feature.APP_GATE)) return@launch
                if (!koin.get<AppGatePermissions>().usageAccessGranted()) return@launch
                if (!koin.get<AppGatePermissions>().overlayGranted()) return@launch
                if (koin.get<AppGateRepository>().enabledRules().isEmpty()) return@launch
                koin.get<AppGateMonitorControl>().start()
            } catch (t: Throwable) {
                Log.w("AppGateBoot", "Unable to restore app limits monitor", t)
            } finally {
                pending.finish()
            }
        }
    }
}
