package com.littlebridge.nudgey.core.domain.focus

/** Supplies the user's current planned focus length in minutes. */
fun interface FocusPlanProvider {
    fun plannedMinutes(): Int
}
