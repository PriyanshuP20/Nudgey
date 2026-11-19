package com.littlebridge.nudgey.feature.focus

internal enum class FocusFishColor { CORAL, AQUA, GOLD, TEAL }

/**
 * One fish in the school that follows the Focus progress arc.
 * [progress] is the arc position (0..1); [lengthFraction] scales the fish to the
 * ring; [alpha] fades a fish in as the timer reaches its launch point.
 */
internal data class FocusFish(
    val progress: Float,
    val lengthFraction: Float,
    val color: FocusFishColor,
    val tailPhaseOffset: Float,
    val alpha: Float = 1f,
)

/**
 * A small school grows along the travelled part of the ring instead of one fish
 * carrying the whole timer. Fish are spaced ~5% of the arc apart so they never
 * overlap, and each fades in over the first moments after its launch point.
 */
internal fun focusFishSchool(progress: Float): List<FocusFish> {
    val position = progress.coerceIn(0f, 1f)
    return buildList {
        add(FocusFish(position, LEAD_LENGTH, FocusFishColor.CORAL, tailPhaseOffset = 0f))
        if (position >= 0.055f) {
            add(
                FocusFish(
                    progress = position - 0.050f,
                    lengthFraction = 0.100f,
                    color = FocusFishColor.AQUA,
                    tailPhaseOffset = 1.7f,
                    alpha = fadeIn(position, 0.055f),
                ),
            )
        }
        if (position >= 0.110f) {
            add(
                FocusFish(
                    progress = position - 0.100f,
                    lengthFraction = 0.082f,
                    color = FocusFishColor.GOLD,
                    tailPhaseOffset = 3.3f,
                    alpha = fadeIn(position, 0.110f),
                ),
            )
        }
        if (position >= 0.165f) {
            add(
                FocusFish(
                    progress = position - 0.150f,
                    lengthFraction = 0.066f,
                    color = FocusFishColor.TEAL,
                    tailPhaseOffset = 4.9f,
                    alpha = fadeIn(position, 0.165f),
                ),
            )
        }
    }
}

private const val LEAD_LENGTH = 0.140f

private fun fadeIn(progress: Float, launchAt: Float): Float =
    ((progress - launchAt) / 0.018f).coerceIn(0f, 1f)
