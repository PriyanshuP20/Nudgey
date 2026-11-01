package com.littlebridge.nudgey.auth

import android.content.Context
import com.littlebridge.nudgey.core.common.AppDispatchers
import com.littlebridge.nudgey.core.common.GuestProgressPolicy
import com.littlebridge.nudgey.core.common.SessionDataCleaner
import com.littlebridge.nudgey.core.data.sync.SyncStore
import com.littlebridge.nudgey.core.domain.backup.UserDataManager
import kotlinx.coroutines.withContext

/**
 * Local data is device-global, so switching accounts must not leak the previous
 * account's sessions, preferences, notifications or outbox into the new one.
 */
class SharedPreferencesSessionDataCleaner(
    context: Context,
    private val userData: UserDataManager,
    private val syncStore: SyncStore,
    private val dispatchers: AppDispatchers,
) : SessionDataCleaner {
    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override suspend fun onAuthenticated(
        userId: String,
        guestProgressPolicy: GuestProgressPolicy,
    ) = withContext(dispatchers.io) {
        val previous = prefs.getString(KEY_LAST_USER, null)
        if (previous != null && previous != userId) {
            when (guestProgressPolicy) {
                GuestProgressPolicy.DISCARD -> {
                    userData.deleteAll()
                    syncStore.clear()
                }
                GuestProgressPolicy.MERGE -> {
                    // Keep local sessions/outbox. Clearing sync metadata forces
                    // the account's next sync to backfill them server-side.
                    syncStore.clearSyncState()
                }
            }
        }
        prefs.edit().putString(KEY_LAST_USER, userId).apply()
    }

    private companion object {
        const val PREFS_NAME = "nudgey_auth_identity"
        const val KEY_LAST_USER = "last_auth_user_id"
    }
}
