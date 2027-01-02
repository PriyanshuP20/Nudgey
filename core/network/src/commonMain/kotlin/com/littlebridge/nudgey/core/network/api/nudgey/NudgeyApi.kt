package com.littlebridge.nudgey.core.network.api.nudgey

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.timeout
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import kotlinx.serialization.json.Json

class ApiException(
    val status: Int,
    val code: String,
    val detail: String? = null,
) : Exception("$code ($status)${detail?.let { ": $it" } ?: ""}")

class NudgeyApi(
    private val client: HttpClient,
    baseUrl: String,
    private val json: Json = Json { ignoreUnknownKeys = true; isLenient = true; encodeDefaults = true },
) {
    private val root = baseUrl.trimEnd('/') + "/v1"
    private var preferencesEtag: String? = null
    private var preferencesCache: PreferencesResponseDto? = null

    suspend fun me(): MeDto = data { client.get("$root/me") }

    suspend fun contentActivities(category: String? = null, energy: String? = null, durationBand: String? = null): ContentActivitiesDto =
        data {
            client.get("$root/content/activities") {
                category?.let { parameter("category", it) }
                energy?.let { parameter("energy", it) }
                durationBand?.let { parameter("durationBand", it) }
            }
        }

    suspend fun preferences(): PreferencesResponseDto {
        val cached = preferencesCache
        val response = try {
            client.get("$root/me/preferences") {
                preferencesEtag?.let { header(HttpHeaders.IfNoneMatch, it) }
            }
        } catch (e: ResponseException) {
            if (e.response.status == HttpStatusCode.NotModified && cached != null) return cached
            throw e.toApiException()
        }
        if (response.status == HttpStatusCode.NotModified && cached != null) return cached
        val body = response.body<ApiEnvelope<PreferencesResponseDto>>().data
        preferencesEtag = response.headers[HttpHeaders.ETag]
        preferencesCache = body
        return body
    }

    suspend fun registerDevice(request: DeviceRegistrationDto): DeviceDto =
        data {
            client.post("$root/devices") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
        }

    suspend fun patchDevice(clientId: String, request: DevicePatchDto): DevicePatchResponseDto =
        data {
            client.patch("$root/devices/$clientId") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
        }

    suspend fun push(operations: List<SyncOperationDto>): PushResponseDto =
        data {
            client.post("$root/sync/push") {
                timeout { requestTimeoutMillis = 60_000 }
                contentType(ContentType.Application.Json)
                setBody(PushRequestDto(operations))
            }
        }

    suspend fun pull(cursor: String?): PullPage {
        val envelope = envelope<PullResponseDto> {
            client.get("$root/sync/pull") {
                timeout { requestTimeoutMillis = 60_000 }
                cursor?.takeIf { it.isNotBlank() }?.let { parameter("cursor", it) }
                parameter("limit", 50)
            }
        }
        return PullPage(
            response = envelope.data,
            nextCursor = envelope.meta?.nextCursor,
            retentionFloorEpochMillis = envelope.meta?.retentionFloorEpochMillis,
        )
    }

    suspend fun claim(
        missionId: String,
        occurredAtEpochMillis: Long,
        timezone: String,
        idempotencyKey: String,
    ): ClaimResponseDto =
        data {
            client.post("$root/missions/$missionId/claim") {
                header("Idempotency-Key", idempotencyKey)
                contentType(ContentType.Application.Json)
                setBody(ClaimRequestDto(occurredAtEpochMillis, timezone))
            }
        }

    suspend fun balance(): BalanceDto = data { client.get("$root/rewards/balance") }

    suspend fun progress(timezone: String): ProgressDto =
        data {
            client.get("$root/progress") { parameter("timezone", timezone) }
        }

    suspend fun config(): ContentConfigDto = data { client.get("$root/content/config") }

    /**
     * Config fetch with conditional caching + targeting metadata. Returns
     * [ConfigFetchResult.NotModified] on HTTP 304; the caller keeps its cache.
     */
    suspend fun configFetch(
        etag: String? = null,
        versionCode: Int? = null,
        versionName: String? = null,
        platform: String? = null,
        channel: String? = null,
    ): ConfigFetchResult {
        val response = try {
            client.get("$root/content/config") {
                etag?.takeIf { it.isNotBlank() }?.let { header(HttpHeaders.IfNoneMatch, it) }
                versionCode?.let { header("X-App-Version-Code", it.toString()) }
                versionName?.let { header("X-App-Version-Name", it) }
                platform?.let { header("X-App-Platform", it) }
                channel?.let { header("X-App-Channel", it) }
            }
        } catch (e: ResponseException) {
            if (e.response.status == HttpStatusCode.NotModified) return ConfigFetchResult.NotModified
            throw e.toApiException()
        }
        if (response.status == HttpStatusCode.NotModified) return ConfigFetchResult.NotModified
        val envelope = response.body<ApiEnvelope<ContentConfigDto>>()
        return ConfigFetchResult.Updated(envelope.data, response.headers[HttpHeaders.ETag])
    }

    suspend fun contentMissions(): ContentMissionsDto =
        data { client.get("$root/content/missions") }

    suspend fun contentQuotes(): ContentQuotesDto =
        data { client.get("$root/content/quotes") }

    suspend fun notifications(cursor: String? = null): Pair<NotificationListDto, String?> {
        val envelope = envelope<NotificationListDto> {
            client.get("$root/notifications") {
                cursor?.takeIf { it.isNotBlank() }?.let { parameter("cursor", it) }
                parameter("limit", 50)
            }
        }
        return envelope.data to envelope.meta?.nextCursor
    }

    suspend fun markNotificationRead(id: String): NotificationReadDto =
        data {
            client.post("$root/notifications/$id/read") {
                contentType(ContentType.Application.Json)
                setBody(emptyMap<String, String>())
            }
        }

    suspend fun sendTestNotification(): TestNotificationDto =
        data {
            client.post("$root/notifications/test") {
                contentType(ContentType.Application.Json)
                setBody(emptyMap<String, String>())
            }
        }

    suspend fun feedback(message: String, category: String = "OTHER", consent: Boolean = false): FeedbackResponseDto =
        data {
            client.post("$root/feedback") {
                header("Idempotency-Key", randomUuid())
                contentType(ContentType.Application.Json)
                setBody(FeedbackRequestDto(message, category, consent))
            }
        }

    suspend fun export(idempotencyKey: String = randomUuid()): ExportDto =
        data {
            client.post("$root/me/export") {
                header("Idempotency-Key", idempotencyKey)
                contentType(ContentType.Application.Json)
                setBody(emptyMap<String, String>())
            }
        }

    suspend fun exportStatus(jobId: String): ExportStatusDto =
        data { client.get("$root/me/export/$jobId") }

    suspend fun downloadExport(jobId: String): String =
        try {
            client.get("$root/me/export/$jobId/download").bodyAsText()
        } catch (e: ResponseException) {
            throw e.toApiException()
        }

    suspend fun deletionStatus(jobId: String, statusToken: String? = null): DeletionStatusDto =
        data {
            client.get("$root/me/deletion/$jobId") {
                statusToken?.takeIf { it.isNotBlank() }?.let { header("X-Deletion-Token", it) }
            }
        }

    suspend fun deleteAccount(
        reason: String? = null,
        idempotencyKey: String = randomUuid(),
    ): DeletionStartedDto =
        data {
            client.delete("$root/me") {
                header("Idempotency-Key", idempotencyKey)
                contentType(ContentType.Application.Json)
                setBody(buildMap<String, String> { reason?.let { put("reason", it) } })
            }
        }

    private suspend inline fun <reified T> data(block: suspend () -> HttpResponse): T =
        try {
            block().body<ApiEnvelope<T>>().data
        } catch (e: ResponseException) {
            throw e.toApiException()
        }

    private suspend inline fun <reified T> envelope(block: suspend () -> HttpResponse): ApiEnvelope<T> =
        try {
            block().body<ApiEnvelope<T>>()
        } catch (e: ResponseException) {
            throw e.toApiException()
        }

    private suspend fun ResponseException.toApiException(): ApiException {
        val body = runCatching { response.bodyAsText() }.getOrNull()
        val problem = body?.let {
            runCatching { json.decodeFromString(ProblemDto.serializer(), it) }.getOrNull()
        }
        return ApiException(
            status = response.status.value,
            code = problem?.code ?: "E-HTTP-${response.status.value}",
            detail = problem?.detail ?: problem?.title ?: body?.take(300),
        )
    }

    private fun randomUuid(): String {
        val hex = "0123456789abcdef"
        val chars = CharArray(36)
        for (i in chars.indices) {
            chars[i] = when (i) {
                8, 13, 18, 23 -> '-'
                14 -> '4'
                19 -> listOf('8', '9', 'a', 'b').random()
                else -> hex.random()
            }
        }
        return chars.concatToString()
    }
}

private fun io.ktor.client.request.HttpRequestBuilder.parameter(key: String, value: Any) {
    url.parameters.append(key, value.toString())
}
