package com.littlebridge.nudgey.feature.forest

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import com.littlebridge.nudgey.core.domain.forest.ForestSpecies
import com.littlebridge.nudgey.core.domain.forest.ForestStage
import com.littlebridge.nudgey.core.domain.forest.ForestState
import com.littlebridge.nudgey.core.domain.forest.WorldPoint
import kotlin.math.roundToInt

internal enum class ForestLighting {
    MORNING,
    DAY,
    EVENING,
    NIGHT;

    fun next(): ForestLighting = entries[(ordinal + 1) % entries.size]
}

internal data class ForestBounds(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
)

internal data class ForestRenderTree(
    val id: String,
    val index: Int,
    val species: ForestSpecies,
    val stage: ForestStage,
    val position: WorldPoint,
    val active: Boolean,
    val sessions: Long,
    val seconds: Long,
)

internal fun forestRenderTrees(state: ForestState): List<ForestRenderTree> {
    val completed = state.completed.map { tree ->
        ForestRenderTree(
            id = tree.id,
            index = tree.index,
            species = tree.species,
            stage = ForestStage.COMPLETE,
            position = com.littlebridge.nudgey.core.domain.forest.ForestLayout.position(tree.index),
            active = false,
            sessions = tree.allocatedSessions,
            seconds = tree.allocatedSeconds,
        )
    }
    val active = state.active.let { tree ->
        ForestRenderTree(
            id = tree.id,
            index = tree.index,
            species = tree.species,
            stage = tree.stage,
            position = com.littlebridge.nudgey.core.domain.forest.ForestLayout.position(tree.index),
            active = true,
            sessions = tree.sessions,
            seconds = tree.seconds,
        )
    }
    return completed + active
}

internal fun forestBounds(trees: List<ForestRenderTree>): ForestBounds? {
    if (trees.isEmpty()) return null
    val minX = trees.minOf { it.position.x } - 700f
    val maxX = trees.maxOf { it.position.x } + 700f
    val minY = trees.minOf { it.position.y } - 900f
    val maxY = trees.maxOf { it.position.y } + 500f
    return ForestBounds(minX, minY, maxX, maxY)
}

internal data class ForestCamera(
    val centerX: Float,
    val centerY: Float,
    val zoom: Float = 1f,
) {
    fun scaleFor(viewportWidth: Int): Float = viewportWidth / BASE_WORLD_WIDTH * zoom

    fun worldToScreen(point: WorldPoint, viewport: IntSize): Offset {
        val scale = scaleFor(viewport.width)
        return Offset(
            x = viewport.width / 2f + (point.x - centerX) * scale,
            y = viewport.height / 2f + (point.y - centerY) * scale,
        )
    }

    fun screenToWorld(point: Offset, viewport: IntSize): WorldPoint {
        val scale = scaleFor(viewport.width)
        return WorldPoint(
            x = centerX + (point.x - viewport.width / 2f) / scale,
            y = centerY + (point.y - viewport.height / 2f) / scale,
        )
    }

    fun clamp(bounds: ForestBounds?, viewport: IntSize): ForestCamera {
        if (bounds == null || viewport.width <= 0) return this
        val scale = scaleFor(viewport.width)
        val halfW = viewport.width / (2f * scale)
        val halfH = viewport.height / (2f * scale)
        val minX = bounds.left + halfW
        val maxX = bounds.right - halfW
        val minY = bounds.top + halfH
        val maxY = bounds.bottom - halfH
        val clampedX = if (minX <= maxX) centerX.coerceIn(minX, maxX) else (bounds.left + bounds.right) / 2f
        val clampedY = if (minY <= maxY) centerY.coerceIn(minY, maxY) else (bounds.top + bounds.bottom) / 2f
        return copy(centerX = clampedX, centerY = clampedY)
    }

    fun zoomedBy(factor: Float): ForestCamera =
        copy(zoom = (zoom * factor).coerceIn(MIN_ZOOM, MAX_ZOOM))

    companion object {
        const val BASE_WORLD_WIDTH = 720f
        const val MIN_ZOOM = 0.5f
        const val MAX_ZOOM = 3f
        fun centeredOn(point: WorldPoint): ForestCamera = ForestCamera(point.x, point.y)
    }
}

/** Approximate sprite hit test; transparent sprite padding is included. */
internal fun hitTestForest(
    trees: List<ForestRenderTree>,
    camera: ForestCamera,
    viewport: IntSize,
    tap: Offset,
): ForestRenderTree? {
    if (viewport.width <= 0 || viewport.height <= 0) return null
    val scale = camera.scaleFor(viewport.width)
    val sprite = 320f * scale
    val padding = 18f * scale
    return trees
        .asSequence()
        .filter { tree ->
            val root = camera.worldToScreen(tree.position, viewport)
            val left = root.x - sprite / 2f - padding
            val right = root.x + sprite / 2f + padding
            val top = root.y - sprite * 0.92f - padding
            val bottom = root.y + sprite * 0.08f + padding
            tap.x in left..right && tap.y in top..bottom
        }
        .maxByOrNull { it.position.y }
}

internal fun forestTreeCountLabel(count: Int): Int = count.coerceAtLeast(0)
internal fun Float.toIntPx(): Int = roundToInt()
