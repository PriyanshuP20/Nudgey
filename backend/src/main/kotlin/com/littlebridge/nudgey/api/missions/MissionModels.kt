package com.littlebridge.nudgey.api.missions

import kotlinx.serialization.Serializable

data class MissionDefinition(
    val id: String,
    val period: String,
    val target: Int,
    val rewardXp: Int,
    val manual: Boolean,
    val sortKey: Int,
    val activeFromEpochDay: Int?,
    val activeToEpochDay: Int?,
)

data class ExistingClaim(
    val xpDelta: Int,
    val claimedAtEpochMillis: Long,
)

data class BalanceRow(val balance: Int, val version: Long)

data class ClaimOutcome(
    val status: String,
    val reason: String?,
    val xpDelta: Int?,
    val balance: Int,
    val missionId: String,
    val periodKey: String,
    val claimedAtEpochMillis: Long,
)

@Serializable
data class ClaimRequest(
    val occurredAtEpochMillis: Long,
    val timezone: String,
)

@Serializable
data class ClaimResponse(
    val status: String,
    val reason: String? = null,
    val xpDelta: Int? = null,
    val balance: Int,
    val missionId: String,
    val periodKey: String,
)

@Serializable
data class BalanceResponse(
    val xpBalance: Int,
    val balanceVersion: Long,
)
