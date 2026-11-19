package com.littlebridge.nudgey.feature.progress

internal enum class TideGardenFishColor { CORAL, AQUA, GOLD, TEAL, SILVER }

/**
 * One fish in the Tide Garden aquarium. [phase] staggers the school, [speed]
 * makes some fish overtake others, and [lengthFraction] is relative to the
 * hero-card width so the school scales with the layout.
 */
internal data class TideGardenFish(
    val lane: Float,
    val phase: Float,
    val speed: Float,
    val movesRight: Boolean,
    val lengthFraction: Float,
    val color: TideGardenFishColor,
    val alpha: Float,
)

internal val tideGardenFishSchool = listOf(
    TideGardenFish(
        lane = 0.10f,
        phase = 0.06f,
        speed = 0.85f,
        movesRight = true,
        lengthFraction = 0.060f,
        color = TideGardenFishColor.CORAL,
        alpha = 0.90f,
    ),
    TideGardenFish(
        lane = 0.19f,
        phase = 0.58f,
        speed = 1.00f,
        movesRight = false,
        lengthFraction = 0.045f,
        color = TideGardenFishColor.AQUA,
        alpha = 0.78f,
    ),
    TideGardenFish(
        lane = 0.31f,
        phase = 0.30f,
        speed = 0.70f,
        movesRight = true,
        lengthFraction = 0.072f,
        color = TideGardenFishColor.GOLD,
        alpha = 0.88f,
    ),
    TideGardenFish(
        lane = 0.44f,
        phase = 0.80f,
        speed = 0.95f,
        movesRight = false,
        lengthFraction = 0.040f,
        color = TideGardenFishColor.TEAL,
        alpha = 0.66f,
    ),
    TideGardenFish(
        lane = 0.60f,
        phase = 0.18f,
        speed = 0.82f,
        movesRight = true,
        lengthFraction = 0.055f,
        color = TideGardenFishColor.SILVER,
        alpha = 0.62f,
    ),
    TideGardenFish(
        lane = 0.74f,
        phase = 0.68f,
        speed = 1.05f,
        movesRight = false,
        lengthFraction = 0.050f,
        color = TideGardenFishColor.CORAL,
        alpha = 0.52f,
    ),
    TideGardenFish(
        lane = 0.06f,
        phase = 0.74f,
        speed = 0.78f,
        movesRight = false,
        lengthFraction = 0.036f,
        color = TideGardenFishColor.SILVER,
        alpha = 0.52f,
    ),
    TideGardenFish(
        lane = 0.24f,
        phase = 0.44f,
        speed = 0.92f,
        movesRight = true,
        lengthFraction = 0.052f,
        color = TideGardenFishColor.AQUA,
        alpha = 0.72f,
    ),
)

/** Horizontal position in card-width fractions; fish enter and exit off-card. */
internal fun tideGardenFishX(fish: TideGardenFish, phase: Float): Float {
    val cycle = ((phase * fish.speed + fish.phase) % 1f + 1f) % 1f
    return if (fish.movesRight) {
        -0.10f + cycle * 1.20f
    } else {
        1.10f - cycle * 1.20f
    }
}
