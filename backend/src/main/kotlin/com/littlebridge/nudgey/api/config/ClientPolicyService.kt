package com.littlebridge.nudgey.api.config

import com.littlebridge.nudgey.api.db.Database
import com.littlebridge.nudgey.api.db.queryOne
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.longOrNull

/**
 * Server-side enforcement for unsupported app versions and maintenance mode.
 * Reads the latest config blob (cached briefly), so a new content revision
 * takes effect without a deploy. Enforcement fails open when config/DB is
 * unavailable.
 */
class ClientPolicyService(
    private val database: Database,
    private val json: Json,
) {
    @Volatile
    private var cached: Cached? = null

    fun invalidate() {
        cached = null
    }

    fun evaluate(versionCode: Int?): ClientPolicyDecision? {
        val policy = policy() ?: return null
        if (!policy.enforcementEnabled) return null

        val minimum = policy.minSupportedVersionCode
        if (versionCode != null &&
            policy.forceUpdateEnabled &&
            minimum != null &&
            versionCode < minimum
        ) {
            return ClientPolicyDecision.UpgradeRequired(
                minSupportedVersionCode = minimum,
                latestVersionCode = policy.latestVersionCode,
                storeUrl = policy.storeUrl,
                fallbackUrl = policy.fallbackUrl,
            )
        }

        if (policy.maintenanceEnabled) {
            return ClientPolicyDecision.Maintenance(
                message = policy.maintenanceMessage,
                recoveryAtEpochMillis = policy.maintenanceRecoveryAt,
                retryAfterSeconds = policy.maintenanceRetrySeconds,
            )
        }
        return null
    }

    private fun policy(): Policy? {
        val now = System.currentTimeMillis()
        cached?.takeIf { now - it.loadedAt < CACHE_TTL_MILLIS }?.let { return it.policy }
        val parsed = try {
            database.requireOperational()
            val raw = database.withConnection { connection ->
                connection.prepareStatement(
                    """
                    SELECT p.payload
                    FROM content_revisions c
                    JOIN content_payloads p ON p.kind = c.kind AND p.revision = c.revision
                    WHERE c.kind = 'config'
                    """.trimIndent(),
                ).queryOne { it.getString("payload") }
            } ?: return null
            parse(json.parseToJsonElement(raw).jsonObject)
        } catch (_: Throwable) {
            return null
        }
        cached = Cached(now, parsed)
        return parsed
    }

    private fun parse(payload: JsonObject): Policy {
        val enforcement = payload["policyEnforcement"] as? JsonObject
        val enforcementEnabled = enforcement?.boolean("enabled") ?: true

        val android = (payload["updatePolicy"] as? JsonObject)
            ?.get("android") as? JsonObject

        val maintenance = payload["maintenance"] as? JsonObject
        val message = (maintenance?.get("message") as? JsonObject)
            ?.mapNotNull { (locale, value) ->
                (value as? JsonPrimitive)?.contentOrNull?.let { locale to it }
            }
            ?.toMap()
            ?: emptyMap()

        return Policy(
            enforcementEnabled = enforcementEnabled,
            forceUpdateEnabled = android?.boolean("forceUpdateEnabled") ?: true,
            minSupportedVersionCode = android?.int("minSupportedVersionCode"),
            latestVersionCode = android?.int("latestVersionCode"),
            storeUrl = android?.string("storeUrl"),
            fallbackUrl = android?.string("fallbackUrl"),
            maintenanceEnabled = maintenance?.boolean("enabled") ?: false,
            maintenanceMessage = message,
            maintenanceRecoveryAt = maintenance?.get("recoveryAtEpochMillis")?.let {
                (it as? JsonPrimitive)?.longOrNull
            },
            maintenanceRetrySeconds = maintenance?.int("retryAfterSeconds") ?: 60,
        )
    }

    private fun JsonObject.boolean(key: String): Boolean? =
        (this[key] as? JsonPrimitive)?.booleanOrNull

    private fun JsonObject.int(key: String): Int? =
        (this[key] as? JsonPrimitive)?.intOrNull

    private fun JsonObject.string(key: String): String? =
        (this[key] as? JsonPrimitive)?.contentOrNull

    private data class Policy(
        val enforcementEnabled: Boolean,
        val forceUpdateEnabled: Boolean,
        val minSupportedVersionCode: Int?,
        val latestVersionCode: Int?,
        val storeUrl: String?,
        val fallbackUrl: String?,
        val maintenanceEnabled: Boolean,
        val maintenanceMessage: Map<String, String>,
        val maintenanceRecoveryAt: Long?,
        val maintenanceRetrySeconds: Int,
    )

    private data class Cached(val loadedAt: Long, val policy: Policy)

    private companion object {
        const val CACHE_TTL_MILLIS = 15_000L
    }
}

sealed interface ClientPolicyDecision {
    data class UpgradeRequired(
        val minSupportedVersionCode: Int,
        val latestVersionCode: Int?,
        val storeUrl: String?,
        val fallbackUrl: String?,
    ) : ClientPolicyDecision

    data class Maintenance(
        val message: Map<String, String>,
        val recoveryAtEpochMillis: Long?,
        val retryAfterSeconds: Int,
    ) : ClientPolicyDecision

    fun toBlockResponse(): PolicyBlockResponse = when (this) {
        is UpgradeRequired -> PolicyBlockResponse(
            code = "E-UNSUPPORTED-VERSION",
            title = "Update required",
            detail = "This app version is no longer supported.",
            minSupportedVersionCode = minSupportedVersionCode,
            latestVersionCode = latestVersionCode,
            storeUrl = storeUrl,
            fallbackUrl = fallbackUrl,
        )
        is Maintenance -> PolicyBlockResponse(
            code = "E-MAINTENANCE",
            title = "Maintenance in progress",
            detail = "Nudgey is temporarily unavailable.",
            retryAfterSeconds = retryAfterSeconds,
            recoveryAtEpochMillis = recoveryAtEpochMillis,
            message = message,
        )
    }
}

@Serializable
data class PolicyBlockResponse(
    val code: String,
    val title: String,
    val detail: String,
    val retryAfterSeconds: Int? = null,
    val recoveryAtEpochMillis: Long? = null,
    val minSupportedVersionCode: Int? = null,
    val latestVersionCode: Int? = null,
    val storeUrl: String? = null,
    val fallbackUrl: String? = null,
    val message: Map<String, String>? = null,
)
