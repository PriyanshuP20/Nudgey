package com.littlebridge.nudgey.core.domain.progress

/**
 * Remembers which [ProgressTreeStage] ordinal has already been celebrated on
 * the living Progress screen, so returning to the screen never replays the
 * transition. A null value means the user has no persisted celebration yet.
 */
interface EcosystemCelebrationStore {
    fun lastCelebratedStage(): Int?
    fun setLastCelebratedStage(stage: Int)
}
