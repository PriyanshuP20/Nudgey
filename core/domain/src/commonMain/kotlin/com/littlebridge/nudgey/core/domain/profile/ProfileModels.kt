package com.littlebridge.nudgey.core.domain.profile

/** Supplies the current local day without tying shared profile logic to a platform clock. */
interface CurrentDayProvider {
    fun currentEpochDay(): Long

    /** Local wall-clock hour (0-23) for an instant; used by daily insight buckets. */
    fun localHourOfDay(epochMillis: Long): Int
}
