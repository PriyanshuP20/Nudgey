package com.littlebridge.nudgey.update

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.tasks.await

enum class AppUpdateFlow {
    IMMEDIATE,
    FLEXIBLE,
}

sealed interface AppUpdateResult {
    data object Started : AppUpdateResult

    data object Unavailable : AppUpdateResult

    data class Failed(val reason: String? = null) : AppUpdateResult
}

/**
 * Play in-app update entry point. The fake implementation used by tests and the
 * store-URL fallback live at the gate, so the shell never depends on Play.
 */
interface AppUpdateProvider {
    suspend fun start(activity: Activity?, flow: AppUpdateFlow): AppUpdateResult
}

class PlayAppUpdateProvider(context: Context) : AppUpdateProvider {
    private val manager: AppUpdateManager = AppUpdateManagerFactory.create(context.applicationContext)
    private var flexibleUpdateRunning = false

    private val listener = InstallStateUpdatedListener { state ->
        if (state.installStatus() == InstallStatus.DOWNLOADED && flexibleUpdateRunning) {
            flexibleUpdateRunning = false
            runCatching { manager.completeUpdate() }
        }
    }

    init {
        manager.registerListener(listener)
    }

    override suspend fun start(activity: Activity?, flow: AppUpdateFlow): AppUpdateResult {
        val host = activity ?: return AppUpdateResult.Unavailable
        val type = if (flow == AppUpdateFlow.IMMEDIATE) {
            AppUpdateType.IMMEDIATE
        } else {
            AppUpdateType.FLEXIBLE
        }
        return try {
            val info = manager.appUpdateInfo.await()
            if (info.updateAvailability() != UpdateAvailability.UPDATE_AVAILABLE ||
                !info.isUpdateTypeAllowed(type)
            ) {
                return AppUpdateResult.Unavailable
            }
            if (flow == AppUpdateFlow.FLEXIBLE) flexibleUpdateRunning = true
            val started = manager.startUpdateFlowForResult(
                info,
                host,
                AppUpdateOptions.newBuilder(type).build(),
                REQUEST_CODE,
            )
            if (started) {
                AppUpdateResult.Started
            } else {
                flexibleUpdateRunning = false
                AppUpdateResult.Failed("The Play update flow did not start")
            }
        } catch (t: Throwable) {
            flexibleUpdateRunning = false
            AppUpdateResult.Failed(t.message)
        }
    }

    private companion object {
        const val REQUEST_CODE = 71_204
    }
}

internal tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
