package com.littlebridge.nudgey.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.littlebridge.nudgey.core.auth.model.AuthState
import com.littlebridge.nudgey.core.auth.repository.AuthRepository
import com.littlebridge.nudgey.core.data.sync.SyncCoordinator
import org.koin.core.context.GlobalContext

/**
 * Background outbox flush. Runs even when the UI process was not started; the
 * application restores auth before this worker needs it.
 */
class SyncWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val koin = runCatching { GlobalContext.get() }.getOrNull() ?: return Result.retry()
        val auth = koin.get<AuthRepository>()
        auth.restore()
        if (auth.authState.value !is AuthState.Authenticated) return Result.success()
        val coordinator = koin.get<SyncCoordinator>()
        return if (coordinator.syncNow()) Result.success() else Result.retry()
    }
}
