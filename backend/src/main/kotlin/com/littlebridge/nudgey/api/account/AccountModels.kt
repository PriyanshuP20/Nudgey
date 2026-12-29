package com.littlebridge.nudgey.api.account

import com.littlebridge.nudgey.api.http.badRequest
import com.littlebridge.nudgey.api.util.Validation
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.time.Instant
import java.util.UUID

@Serializable
data class Preferences(
    val defaultDurationMinutes: Int = 25,
    val keepMeInFocus: Boolean = false,
    val shortBreakMinutes: Int = 5,
    val longBreakIntervalSessions: Int = 2,
    val autoStartBreak: Boolean = true,
    val focusSound: String = "FOREST",
    val showMotivationalQuotes: Boolean = true,
    val ambientAnimation: Boolean = true,
    val screenStayAwake: Boolean = true,
    val autoStartScheduledSession: Boolean = false,
    val schedule: String = "OFF",
    val endSessionOnAppExit: Boolean = false,
    val dailyGoalSessions: Int = 1,
) {
    fun validate() {
        if (defaultDurationMinutes !in 1..180) badRequest("defaultDurationMinutes is out of bounds")
        if (shortBreakMinutes !in 1..30) badRequest("shortBreakMinutes is out of bounds")
        if (longBreakIntervalSessions !in 1..10) badRequest("longBreakIntervalSessions is out of bounds")
        if (dailyGoalSessions !in 1..12) badRequest("dailyGoalSessions is out of bounds")
        if (focusSound !in setOf("FOREST", "RAIN", "OCEAN", "EMBERS", "MUSIC", "TICK_TOCK", "WHITE_NOISE", "VIBRATION", "NONE")) {
            badRequest("focusSound is invalid")
        }
        if (schedule !in setOf("OFF", "DAILY", "WEEKDAYS")) badRequest("schedule is invalid")
    }

    fun toJson(): JsonObject = buildJsonObject {
        put("defaultDurationMinutes", defaultDurationMinutes)
        put("keepMeInFocus", keepMeInFocus)
        put("shortBreakMinutes", shortBreakMinutes)
        put("longBreakIntervalSessions", longBreakIntervalSessions)
        put("autoStartBreak", autoStartBreak)
        put("focusSound", focusSound)
        put("showMotivationalQuotes", showMotivationalQuotes)
        put("ambientAnimation", ambientAnimation)
        put("screenStayAwake", screenStayAwake)
        put("autoStartScheduledSession", autoStartScheduledSession)
        put("schedule", schedule)
        put("endSessionOnAppExit", endSessionOnAppExit)
        put("dailyGoalSessions", dailyGoalSessions)
    }

    companion object {
        fun fromJson(obj: JsonObject): Preferences = Preferences(
            defaultDurationMinutes = obj.int("defaultDurationMinutes", 25),
            keepMeInFocus = obj.bool("keepMeInFocus", false),
            shortBreakMinutes = obj.int("shortBreakMinutes", 5),
            longBreakIntervalSessions = obj.int("longBreakIntervalSessions", 2),
            autoStartBreak = obj.bool("autoStartBreak", true),
            focusSound = obj.string("focusSound", "FOREST"),
            showMotivationalQuotes = obj.bool("showMotivationalQuotes", true),
            ambientAnimation = obj.bool("ambientAnimation", true),
            screenStayAwake = obj.bool("screenStayAwake", true),
            autoStartScheduledSession = obj.bool("autoStartScheduledSession", false),
            schedule = obj.string("schedule", "OFF"),
            endSessionOnAppExit = obj.bool("endSessionOnAppExit", false),
            dailyGoalSessions = obj.int("dailyGoalSessions", 1),
        ).also { it.validate() }
    }
}

@Serializable
data class PreferencesResponse(
    val preferences: Preferences,
    val rowVersion: Long,
)

@Serializable
data class UserProfileResponse(
    val userId: String,
    val isGuest: Boolean,
    val email: String? = null,
    val emailVerified: Boolean,
    val displayName: String? = null,
    val createdAtEpochMillis: Long,
)

@Serializable
data class DeviceRegistrationRequest(
    val clientId: String,
    val platform: String,
    val appVersion: String,
    val locale: String,
    val timezone: String,
    val deviceModel: String? = null,
) {
    fun validated(): DeviceRegistrationRequest {
        if (platform !in setOf("android", "ios")) badRequest("platform must be android or ios")
        return copy(
            clientId = Validation.uuid(clientId, "clientId").toString(),
            appVersion = Validation.semver(appVersion),
            locale = Validation.locale(locale),
            timezone = Validation.timezone(timezone),
            deviceModel = Validation.deviceModel(deviceModel),
        )
    }
}

@Serializable
data class DeviceResponse(
    val clientId: String,
    val firstSeenAtEpochMillis: Long,
    val lastSeenAtEpochMillis: Long,
)

@Serializable
data class DevicePatchRequest(
    val fcmToken: String? = null,
    val topics: List<String>? = null,
) {
    fun validated(): DevicePatchRequest {
        if (fcmToken == null && topics == null) badRequest("fcmToken or topics is required")
        if (fcmToken != null && fcmToken.length > 4096) badRequest("fcmToken is too long")
        if (topics != null) {
            if (topics.size > 20) badRequest("too many topics")
            val allowed = setOf("announcements", "reminders", "missions")
            if (topics.any { it !in allowed }) badRequest("unknown topic")
        }
        return this
    }
}

@Serializable
data class DevicePatchResponse(
    val clientId: String,
    val fcmUpdatedAtEpochMillis: Long,
)

@Serializable
data class FeedbackRequest(
    val message: String,
    val category: String = "OTHER",
    val consentDiagnostics: Boolean = false,
) {
    fun validated(): FeedbackRequest {
        if (message.isBlank() || message.length > 2000) badRequest("message must be 1..2000 characters")
        if (category !in setOf("BUG", "IDEA", "OTHER")) badRequest("category is invalid")
        return this
    }
}

@Serializable
data class FeedbackResponse(val feedbackId: String)

@Serializable
data class JobResponse(val jobId: String)

@Serializable
data class ExportStatusResponse(
    val status: String,
    val downloadUrl: String? = null,
    val expiresAtEpochMillis: Long? = null,
)

@Serializable
data class DeletionStatusResponse(
    val status: String,
    val requestedAtEpochMillis: Long,
    val completedAtEpochMillis: Long? = null,
    val error: String? = null,
)

data class UserRow(
    val id: UUID,
    val firebaseUid: String,
    val isGuest: Boolean,
    val displayName: String?,
    val createdAt: Instant,
    val deletionRequestedAt: Instant?,
)

data class PreferencesRow(val preferences: Preferences, val rowVersion: Long)

data class DeletionJobRow(
    val id: UUID,
    val userId: UUID?,
    val firebaseUid: String,
    val status: String,
    val createdAt: Instant,
    val terminalAt: Instant?,
    val error: String?,
)

data class ExportJobRow(
    val id: UUID,
    val userId: UUID?,
    val status: String,
    val requestedAt: Instant,
    val completedAt: Instant?,
    val expiresAt: Instant?,
    val artifactPath: String?,
    val artifactJson: String?,
    val error: String?,
)

private fun JsonObject.int(key: String, default: Int): Int =
    this[key]?.jsonPrimitive?.takeIf { it.isString.not() }?.int ?: default

private fun JsonObject.bool(key: String, default: Boolean): Boolean =
    this[key]?.jsonPrimitive?.takeIf { it.isString.not() }?.boolean ?: default

private fun JsonObject.string(key: String, default: String): String =
    this[key]?.jsonPrimitive?.takeIf { it is JsonPrimitive }?.content ?: default
