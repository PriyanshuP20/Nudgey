package com.littlebridge.nudgey.update

import android.content.Context
import com.littlebridge.nudgey.core.domain.content.MaintenanceCache
import com.littlebridge.nudgey.core.domain.content.MaintenancePolicy
import org.json.JSONObject

/** SharedPreferences-backed last-known-good maintenance state. */
class SharedPreferencesMaintenanceCache(
    context: Context,
) : MaintenanceCache {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun load(): MaintenancePolicy? {
        if (!prefs.contains(KEY_FETCHED_AT)) return null
        return MaintenancePolicy(
            enabled = prefs.getBoolean(KEY_ENABLED, false),
            message = prefs.getString(KEY_MESSAGE, null)?.let(::decodeMessage).orEmpty(),
            recoveryAtEpochMillis = prefs.getLong(KEY_RECOVERY_AT, 0L).takeIf { it > 0L },
            retryAfterSeconds = prefs.getInt(KEY_RETRY_AFTER, 60),
            revision = prefs.getInt(KEY_REVISION, 0),
            fetchedAtEpochMillis = prefs.getLong(KEY_FETCHED_AT, 0L),
        )
    }

    override fun save(policy: MaintenancePolicy) {
        prefs.edit()
            .putBoolean(KEY_ENABLED, policy.enabled)
            .putString(KEY_MESSAGE, encodeMessage(policy.message))
            .putLong(KEY_RECOVERY_AT, policy.recoveryAtEpochMillis ?: 0L)
            .putInt(KEY_RETRY_AFTER, policy.retryAfterSeconds)
            .putInt(KEY_REVISION, policy.revision)
            .putLong(KEY_FETCHED_AT, policy.fetchedAtEpochMillis)
            .apply()
    }

    private fun encodeMessage(message: Map<String, String>): String =
        JSONObject(message as Map<*, *>).toString()

    private fun decodeMessage(raw: String): Map<String, String> = runCatching {
        val json = JSONObject(raw)
        json.keys().asSequence().associateWith { key -> json.optString(key) }
    }.getOrDefault(emptyMap())

    private companion object {
        const val PREFS_NAME = "nudgey_maintenance_policy"
        const val KEY_ENABLED = "enabled"
        const val KEY_MESSAGE = "message"
        const val KEY_RECOVERY_AT = "recovery_at"
        const val KEY_RETRY_AFTER = "retry_after"
        const val KEY_REVISION = "revision"
        const val KEY_FETCHED_AT = "fetched_at"
    }
}
