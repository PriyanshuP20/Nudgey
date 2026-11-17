package com.littlebridge.nudgey.core.domain.progress

/**
 * Remembers which Tide Garden stage each level has already celebrated so the
 * unlock animation is shown once, not every time the garden is opened.
 */
interface GardenCelebrationStore {
    fun lastCelebratedThreshold(level: Int): Int
    fun setLastCelebratedThreshold(level: Int, threshold: Int)
}
