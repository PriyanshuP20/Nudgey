package com.littlebridge.nudgey.core.domain.profile

/** A one-tap answer to "How are you arriving?" on Home. */
enum class DailyMood { LOW, STEADY, HIGH }

/** Local, per-day mood used to tune Home suggestions and the daily report. */
interface DailyMoodRepository {
    suspend fun mood(epochDay: Long): DailyMood?
    suspend fun save(epochDay: Long, mood: DailyMood)
}
