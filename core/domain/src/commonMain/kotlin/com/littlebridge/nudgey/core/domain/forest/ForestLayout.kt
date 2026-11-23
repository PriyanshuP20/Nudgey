package com.littlebridge.nudgey.core.domain.forest

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.sqrt

data class WorldPoint(val x: Float, val y: Float)

data class TreePlacement(
    val id: String,
    val index: Int,
    val species: ForestSpecies,
    val stage: ForestStage,
    val position: WorldPoint,
    val active: Boolean,
)

/**
 * Stable expanding square spiral. A tree's slot never changes because a new
 * tree was added; the active tree gets the next slot.
 */
object ForestLayout {
    const val STEP_X = 340f
    const val STEP_Y = 260f

    fun position(index: Int): WorldPoint {
        require(index >= 0)
        if (index == 0) return WorldPoint(0f, 0f)
        val ring = ceil((sqrt(index.toDouble() + 1.0) - 1.0) / 2.0).toInt()
        val side = 2L * ring
        val max = (side + 1) * (side + 1) - 1
        val offset = max - index
        val (x, y) = when {
            offset < side -> (ring - offset.toInt()) to ring
            offset < side * 2 -> -ring to (ring - (offset - side).toInt())
            offset < side * 3 -> (-ring + (offset - side * 2).toInt()) to -ring
            else -> ring to (-ring + (offset - side * 3).toInt())
        }
        // Larger deterministic jitter breaks the raw square-spiral grid into an
        // organic grove without making a slot depend on newer trees.
        val jitterX = ((index.toLong() * 137 % 181) - 90).toFloat()
        val jitterY = ((index.toLong() * 89 % 121) - 60).toFloat()
        return WorldPoint(
            x = x * STEP_X + (if (y % 2 != 0) 24f else 0f) + jitterX,
            y = y * STEP_Y + jitterY,
        )
    }

    fun placements(state: ForestState): List<TreePlacement> =
        state.completed.map { tree ->
            TreePlacement(
                id = tree.id,
                index = tree.index,
                species = tree.species,
                stage = ForestStage.COMPLETE,
                position = position(tree.index),
                active = false,
            )
        } + state.active.let { tree ->
            TreePlacement(
                id = tree.id,
                index = tree.index,
                species = tree.species,
                stage = tree.stage,
                position = position(tree.index),
                active = true,
            )
        }
}

/** Simple chunked world index for visible-tree culling. */
class SpatialIndex<T>(
    items: List<T>,
    private val point: (T) -> WorldPoint,
    private val chunk: Float = 512f,
) {
    init {
        require(chunk > 0f)
    }

    private fun cell(value: Float): Int = floor(value / chunk).toInt()
    private val buckets = items.groupBy {
        val p = point(it)
        cell(p.x) to cell(p.y)
    }

    fun query(left: Float, top: Float, right: Float, bottom: Float): List<T> = buildList {
        require(left <= right && top <= bottom)
        for (y in cell(top)..cell(bottom)) {
            for (x in cell(left)..cell(right)) {
                buckets[x to y]?.forEach { item ->
                    val p = point(item)
                    if (p.x in left..right && p.y in top..bottom) add(item)
                }
            }
        }
    }
}
