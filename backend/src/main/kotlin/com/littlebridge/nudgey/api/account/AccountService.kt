package com.littlebridge.nudgey.api.account

import com.littlebridge.nudgey.api.auth.AuthPrincipal
import com.littlebridge.nudgey.api.db.Database
import com.littlebridge.nudgey.api.http.ApiException
import com.littlebridge.nudgey.api.http.Meta
import com.littlebridge.nudgey.api.http.badRequest
import com.littlebridge.nudgey.api.sync.FeedRepository
import io.ktor.http.HttpStatusCode
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.UUID

class AccountService(
    private val database: Database,
    private val repository: AccountRepository = AccountRepository(),
    private val feedRepository: FeedRepository = FeedRepository(),
) {
    fun resolveActiveUser(principal: AuthPrincipal): UserRow {
        database.requireOperational()
        return database.transaction { connection ->
            val job = repository.deletionJobByUid(connection, principal.uid)
            if (job != null) {
                when (job.status) {
                    "done" -> throw ApiException(
                        HttpStatusCode.Gone,
                        "E-ACCOUNT-GONE",
                        "Account deleted",
                        "This account has been deleted.",
                    )
                    else -> throw ApiException(
                        HttpStatusCode.Forbidden,
                        "E-ACCOUNT-DELETION-PENDING",
                        "Account deletion pending",
                        "The account is being deleted; writes are disabled.",
                    )
                }
            }
            // Upsert on every request so linking an anonymous account to an
            // email/Google credential flips is_guest and keeps the same row.
            val user = repository.upsertUser(
                connection,
                principal.uid,
                principal.isAnonymous,
                principal.displayName,
            )
            if (user.deletionRequestedAt != null) {
                throw ApiException(
                    HttpStatusCode.Forbidden,
                    "E-ACCOUNT-DELETION-PENDING",
                    "Account deletion pending",
                    "The account is being deleted; writes are disabled.",
                )
            }
            user
        }
    }

    fun profile(principal: AuthPrincipal): UserProfileResponse {
        val user = resolveActiveUser(principal)
        return UserProfileResponse(
            userId = user.id.toString(),
            isGuest = user.isGuest,
            email = principal.email,
            emailVerified = principal.emailVerified,
            displayName = user.displayName,
            createdAtEpochMillis = user.createdAt.toEpochMilli(),
        )
    }

    fun preferences(principal: AuthPrincipal): Pair<PreferencesResponse, String> {
        val user = resolveActiveUser(principal)
        val row = database.transaction { connection -> repository.ensurePreferences(connection, user.id) }
        return PreferencesResponse(row.preferences, row.rowVersion) to etag(row.rowVersion)
    }

    fun applyPreferences(
        userId: UUID,
        preferences: Preferences,
        baseRowVersion: Long?,
    ): PreferenceWriteResult {
        preferences.validate()
        return database.transaction { connection ->
            when (val result = repository.updatePreferences(connection, userId, preferences, baseRowVersion)) {
                is PreferenceWriteResult.Applied -> {
                    feedRepository.append(
                        connection,
                        userId,
                        "preferences",
                        buildJsonObject {
                            put("preferences", preferences.toJson())
                            put("rowVersion", result.rowVersion)
                        },
                    )
                    result
                }
                PreferenceWriteResult.Conflict -> result
            }
        }
    }

    fun updateDisplayName(userId: UUID, displayName: String?): String? {
        val validated = com.littlebridge.nudgey.api.util.Validation.displayName(displayName)
        return database.transaction { connection ->
            val user = repository.updateDisplayName(connection, userId, validated)
            feedRepository.append(
                connection,
                userId,
                "profile",
                buildJsonObject { put("displayName", user.displayName) },
            )
            user.displayName
        }
    }

    fun registerDevice(principal: AuthPrincipal, request: DeviceRegistrationRequest): DeviceResponse {
        val user = resolveActiveUser(principal)
        val validated = request.validated()
        return database.transaction { connection -> repository.upsertDevice(connection, user.id, validated) }
    }

    fun patchDevice(
        principal: AuthPrincipal,
        clientIdRaw: String,
        request: DevicePatchRequest,
    ): DevicePatchResponse {
        val user = resolveActiveUser(principal)
        val clientId = com.littlebridge.nudgey.api.util.Validation.uuid(clientIdRaw, "clientId")
        val validated = request.validated()
        val updatedAt = database.transaction { connection ->
            repository.updateDeviceFcm(connection, user.id, clientId, validated.fcmToken, validated.topics)
        } ?: throw ApiException(HttpStatusCode.NotFound, "E-NOT-FOUND", "Not found", "Device not found")
        return DevicePatchResponse(clientId = clientId.toString(), fcmUpdatedAtEpochMillis = updatedAt.toEpochMilli())
    }

    fun meta(requestId: String, rowVersion: Long? = null): Meta =
        Meta(requestId = requestId, revision = rowVersion?.toInt())

    fun etag(rowVersion: Long): String = "\"pref-$rowVersion\""

    fun etagMatches(header: String?, rowVersion: Long): Boolean {
        val target = etag(rowVersion)
        // Proxies and compression may weaken strong ETags (`W/"pref-1"`), and
        // If-None-Match on a GET uses weak comparison by spec.
        return header?.split(',')?.map { it.trim().removePrefix("W/") }
            ?.any { it == target || it == "*" } == true
    }

    fun submitFeedback(userId: UUID, request: FeedbackRequest): UUID {
        val validated = request.validated()
        return database.transaction { connection ->
            val device = repository.deviceForFeedback(connection, userId)
                ?: badRequest("register a device before sending feedback")
            repository.insertFeedback(connection, userId, validated, device)
        }
    }
}
