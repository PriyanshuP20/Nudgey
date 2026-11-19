package com.littlebridge.nudgey.core.domain.profile

/** The little reef creature that can keep the user company on Profile. */
enum class OceanCompanion { JELLYFISH, MANTA, TURTLE }

/** Local selection; it is small, personal, and not synced yet. */
interface CompanionRepository {
    suspend fun selected(): OceanCompanion
    suspend fun select(companion: OceanCompanion)
}

/** Bob height rises with the streak but stays gentle. */
fun companionLiftDp(streakDays: Int): Float =
    2f + streakDays.coerceIn(0, 7) * 0.6f

/** A companion starts visibly thriving after a few consistent days. */
fun companionIsThriving(streakDays: Int): Boolean = streakDays >= 3
