package com.littlebridge.nudgey.feature.focus

/**
 * One leaf in the trail that sprouts along the Forest focus progress arc.
 * [progress] is the arc position (0..1); [sizeFraction] scales the leaf to the
 * ring; [alpha] fades a leaf in as the timer reaches its sprout point.
 */
internal data class FocusLeaf(
    val progress: Float,
    val sizeFraction: Float,
    val swayPhaseOffset: Float,
    val alpha: Float = 1f,
)

/**
 * A small vine trail grows along the travelled part of the ring instead of one
 * leaf carrying the whole timer — the Forest counterpart to [focusFishSchool].
 * Leaves are spaced ~5% of the arc apart so they never overlap, and each fades
 * in over the first moments after its sprout point.
 */
internal fun focusLeafTrail(progress: Float): List<FocusLeaf> {
    val position = progress.coerceIn(0f, 1f)
    return buildList {
        add(FocusLeaf(position, LEAD_SIZE, swayPhaseOffset = 0f))
        if (position >= 0.055f) {
            add(
                FocusLeaf(
                    progress = position - 0.050f,
                    sizeFraction = 0.100f,
                    swayPhaseOffset = 1.7f,
                    alpha = fadeIn(position, 0.055f),
                ),
            )
        }
        if (position >= 0.110f) {
            add(
                FocusLeaf(
                    progress = position - 0.100f,
                    sizeFraction = 0.082f,
                    swayPhaseOffset = 3.3f,
                    alpha = fadeIn(position, 0.110f),
                ),
            )
        }
        if (position >= 0.165f) {
            add(
                FocusLeaf(
                    progress = position - 0.150f,
                    sizeFraction = 0.066f,
                    swayPhaseOffset = 4.9f,
                    alpha = fadeIn(position, 0.165f),
                ),
            )
        }
    }
}

private const val LEAD_SIZE = 0.140f

private fun fadeIn(progress: Float, launchAt: Float): Float =
    ((progress - launchAt) / 0.018f).coerceIn(0f, 1f)
