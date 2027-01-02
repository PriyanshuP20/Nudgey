package com.littlebridge.nudgey.core.network.api.nudgey

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable
data class ApiEnvelope<T>(
    val data: T,
    val meta: ApiMeta? = null,
)

@Serializable
data class ApiMeta(
    val requestId: String? = null,
    val nextCursor: String? = null,
    val appliedLimit: Int? = null,
    val retentionFloorEpochMillis: Long? = null,
    val schemaVersion: Int? = null,
    val revision: Int? = null,
    val etag: String? = null,
)

@Serializable
data class ProblemDto(
    val type: String? = null,
    val title: String? = null,
    val status: Int? = null,
    val code: String? = null,
    val detail: String? = null,
    val requestId: String? = null,
)

@Serializable
data class MeDto(
    val userId: String,
    val isGuest: Boolean,
    val email: String? = null,
    val emailVerified: Boolean = false,
    val displayName: String? = null,
    val createdAtEpochMillis: Long = 0,
)

@Serializable
data class PreferencesDto(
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
)

@Serializable
data class PreferencesResponseDto(
    val preferences: PreferencesDto,
    val rowVersion: Long,
)

@Serializable
data class DeviceRegistrationDto(
    val clientId: String,
    val platform: String,
    val appVersion: String,
    val locale: String,
    val timezone: String,
    val deviceModel: String? = null,
)

@Serializable
data class DeviceDto(
    val clientId: String,
    val firstSeenAtEpochMillis: Long,
    val lastSeenAtEpochMillis: Long,
)

@Serializable
data class DevicePatchDto(
    val fcmToken: String? = null,
    val topics: List<String>? = null,
)

@Serializable
data class DevicePatchResponseDto(
    val clientId: String,
    val fcmUpdatedAtEpochMillis: Long,
)

@Serializable
data class SyncOperationDto(
    val operationId: String,
    val type: String,
    val schemaVersion: Int = 1,
    val occurredAtEpochMillis: Long,
    val payload: JsonObject,
)

@Serializable
data class PushRequestDto(val operations: List<SyncOperationDto>)

@Serializable
data class PushResultDto(
    val operationId: String,
    val status: String,
    val reason: String? = null,
    val retryable: Boolean = false,
    val rowVersion: Long? = null,
    val xpDelta: Int? = null,
    val balance: Int? = null,
)

@Serializable
data class PushResponseDto(val results: List<PushResultDto>)

@Serializable
data class TombstoneDto(
    val kind: String,
    val targetId: String,
    val deletedAtEpochMillis: Long,
    val seq: Long,
)

@Serializable
data class PullResponseDto(
    val results: List<JsonObject>,
    val tombstones: List<TombstoneDto> = emptyList(),
)

data class PullPage(
    val response: PullResponseDto,
    val nextCursor: String?,
    val retentionFloorEpochMillis: Long?,
)

@Serializable
data class ClaimRequestDto(
    val occurredAtEpochMillis: Long,
    val timezone: String,
)

@Serializable
data class ClaimResponseDto(
    val status: String,
    val reason: String? = null,
    val xpDelta: Int? = null,
    val balance: Int = 0,
    val missionId: String = "",
    val periodKey: String = "",
)

@Serializable
data class BalanceDto(
    val xpBalance: Int,
    val balanceVersion: Long,
)

@Serializable
data class FocusProgressDto(
    val sessionsToday: Int,
    val minutesToday: Int,
    val streakDays: Int,
)

@Serializable
data class ActivityProgressDto(
    val completedToday: Int,
    val streakDays: Int,
)

@Serializable
data class WeeklyProgressDto(
    val sessions: Int,
    val focusMinutes: Int,
)

@Serializable
data class MissionProgressDto(
    val missionId: String,
    val periodKey: String,
    val current: Int,
    val target: Int,
    val completed: Boolean,
)

@Serializable
data class ProgressDto(
    val timezone: String,
    val epochDay: Int,
    val weeklyPeriodKey: String,
    val focus: FocusProgressDto,
    val activity: ActivityProgressDto,
    val weekly: WeeklyProgressDto,
    val missions: List<MissionProgressDto> = emptyList(),
)

@Serializable
data class ContentConfigDto(
    val schemaVersion: Int = 1,
    val revision: Int = 0,
    val flags: Map<String, Boolean> = emptyMap(),
    val rules: List<FeatureRuleDto> = emptyList(),
    val values: JsonObject = JsonObject(emptyMap()),
    /** Legacy payloads use an object; new payloads use an array. */
    val killSwitches: JsonElement? = null,
    val maintenance: MaintenancePolicyDto? = null,
    val thresholds: Map<String, Long> = emptyMap(),
    val latestAppVersion: String? = null,
    val updatePolicy: AppUpdatePolicyDto? = null,
)

@Serializable
data class FeatureRuleDto(
    val key: String,
    val enabled: Boolean = true,
    val killSwitch: Boolean = false,
    val rollout: Int = 100,
    val allowlist: List<String> = emptyList(),
    val prerequisites: List<String> = emptyList(),
    val minVersionCode: Int? = null,
    val maxVersionCode: Int? = null,
    val platforms: List<String> = emptyList(),
    val channels: List<String> = emptyList(),
)

sealed interface ConfigFetchResult {
    data class Updated(val config: ContentConfigDto, val etag: String?) : ConfigFetchResult

    data object NotModified : ConfigFetchResult
}

@Serializable
data class MaintenancePolicyDto(
    val enabled: Boolean = false,
    val message: Map<String, String> = emptyMap(),
    val recoveryAtEpochMillis: Long? = null,
    val retryAfterSeconds: Int = 60,
)

@Serializable
data class AppUpdatePolicyDto(
    val android: PlatformUpdateDto? = null,
    val ios: PlatformUpdateDto? = null,
)

@Serializable
data class PlatformUpdateDto(
    val minSupportedVersion: String = "0.0.0",
    val softPromptVersion: String = "0.0.0",
    val latestVersion: String = "0.0.0",
    val latestVersionName: String? = null,
    val minSupportedVersionCode: Int? = null,
    val softPromptVersionCode: Int? = null,
    val latestVersionCode: Int? = null,
    val forceUpdateEnabled: Boolean = true,
    val softUpdateEnabled: Boolean = true,
    val title: Map<String, String> = emptyMap(),
    val message: Map<String, String> = emptyMap(),
    val storeUrl: String = "",
    val fallbackUrl: String = "",
    val releaseNotes: List<String> = emptyList(),
    val remindAfterHours: Int = 24,
    val maxPromptsPerVersion: Int = 3,
    val channels: List<String> = emptyList(),
)

@Serializable
data class ContentMissionsDto(
    val revision: Int,
    val items: List<MissionContentDto> = emptyList(),
)

@Serializable
data class MissionContentDto(
    val id: String,
    val period: String,
    val target: Int,
    val rewardXp: Int = 0,
    val manual: Boolean = false,
    val sortKey: Int = 0,
    val copy: Map<String, MissionCopyDto> = emptyMap(),
)

@Serializable
data class MissionCopyDto(
    val title: String,
    val description: String,
)

@Serializable
data class ContentQuotesDto(
    val revision: Int,
    val items: List<QuoteContentDto> = emptyList(),
)

@Serializable
data class QuoteContentDto(
    val id: String,
    val copy: Map<String, String> = emptyMap(),
    val author: String? = null,
    val tone: String? = null,
    val weight: Int = 0,
)

@Serializable
data class BootstrapDto(
    val revisions: Map<String, Int> = emptyMap(),
    val serverTimeEpochMillis: Long = 0,
)

@Serializable
data class NotificationItemDto(
    val id: String,
    val category: String,
    val copy: JsonObject,
    val action: JsonObject,
    val publishedAtEpochMillis: Long,
    val expiresAtEpochMillis: Long? = null,
)

@Serializable
data class NotificationListDto(val items: List<NotificationItemDto>)

@Serializable
data class NotificationReadDto(val readAtEpochMillis: Long)

@Serializable
data class TestNotificationDto(val messageId: String)

@Serializable
data class FeedbackRequestDto(
    val message: String,
    val category: String = "OTHER",
    val consentDiagnostics: Boolean = false,
)

@Serializable
data class FeedbackResponseDto(val feedbackId: String)

@Serializable
data class ExportDto(val jobId: String)

@Serializable
data class DeletionStartedDto(
    val jobId: String,
    val statusToken: String? = null,
)

@Serializable
data class ExportStatusDto(
    val status: String,
    val downloadUrl: String? = null,
    val expiresAtEpochMillis: Long? = null,
)

@Serializable
data class DeletionStatusDto(
    val status: String,
    val requestedAtEpochMillis: Long = 0,
    val completedAtEpochMillis: Long? = null,
    val error: String? = null,
)

// --- Server-driven content (task_12) --------------------------------------

@Serializable
data class ContentActivitiesDto(
    val revision: Int,
    val items: List<ActivityContentDto> = emptyList(),
)

@Serializable
data class ActivityContentDto(
    val id: String,
    val category: String,
    val energy: String,
    val bestTime: String,
    val durationMinutes: Int,
    val popularity: Int = 0,
    val addedOrder: Int = 0,
    val art: ActivityArtRefDto? = null,
    val copy: Map<String, ActivityCopyDto> = emptyMap(),
)

@Serializable
data class ActivityArtRefDto(val ref: String? = null)

@Serializable
data class ActivityCopyDto(
    val title: String,
    val shortDescription: String,
    val whyItHelps: String,
    val steps: List<ActivityStepCopyDto> = emptyList(),
    val tips: List<String> = emptyList(),
)

@Serializable
data class ActivityStepCopyDto(
    val title: String,
    val body: String,
)
