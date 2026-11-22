package com.littlebridge.nudgey.feature.forest

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import com.littlebridge.nudgey.core.domain.forest.CompletedForestTree
import com.littlebridge.nudgey.core.domain.forest.ForestSpecies
import com.littlebridge.nudgey.core.domain.forest.ForestStage
import com.littlebridge.nudgey.core.domain.forest.ForestState
import com.littlebridge.nudgey.core.domain.forest.WorldPoint
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class ForestRenderModelsTest {

    private val viewport = IntSize(720, 1280)

    @Test
    fun cameraConversionRoundTrips() {
        val camera = ForestCamera(centerX = 120f, centerY = -40f, zoom = 1.4f)
        val world = WorldPoint(260f, 90f)
        val screen = camera.worldToScreen(world, viewport)
        val roundTrip = camera.screenToWorld(screen, viewport)
        assertEquals(world.x, roundTrip.x, 0.01f)
        assertEquals(world.y, roundTrip.y, 0.01f)
    }

    @Test
    fun cameraClampsToWorldBounds() {
        val camera = ForestCamera(centerX = 10_000f, centerY = -10_000f, zoom = 1f)
        val bounded = camera.clamp(
            ForestBounds(left = -500f, top = -500f, right = 500f, bottom = 500f),
            viewport,
        )
        assert(bounded.centerX <= 500f)
        assert(bounded.centerY >= -500f)
        assert(bounded.zoom in ForestCamera.MIN_ZOOM..ForestCamera.MAX_ZOOM)
    }

    @Test
    fun hitTestSelectsForegroundTree() {
        val back = tree(id = "back", index = 0, y = 0f)
        val front = tree(id = "front", index = 1, y = 80f)
        val camera = ForestCamera.centeredOn(WorldPoint(0f, 0f))
        val tap = camera.worldToScreen(front.position, viewport)
        val hit = hitTestForest(listOf(back, front), camera, viewport, tap)
        assertNotNull(hit)
        assertEquals("front", hit?.id)
    }

    @Test
    fun renderTreesIncludeCompletedAndActive() {
        val state = ForestState(
            completed = listOf(
                CompletedForestTree(
                    index = 0,
                    species = ForestSpecies.OAK,
                    plantedAtEpochMs = 1L,
                    completedAtEpochMs = 2L,
                    allocatedSessions = 20,
                    allocatedSeconds = 30_000,
                    rulesVersion = 1,
                ),
            ),
            bankSessions = 2,
            bankSeconds = 3_000,
        )
        val trees = forestRenderTrees(state)
        assertEquals(2, trees.size)
        assertEquals(ForestStage.COMPLETE, trees[0].stage)
        assertEquals(ForestSpecies.PINE, trees[1].species)
        assertEquals(ForestStage.SPROUT, trees[1].stage)
        assertEquals(ForestStage.SPROUT, state.active.stage)
    }

    private fun tree(id: String, index: Int, y: Float) = ForestRenderTree(
        id = id,
        index = index,
        species = ForestSpecies.OAK,
        stage = ForestStage.MATURE,
        position = WorldPoint(0f, y),
        active = false,
        sessions = 20,
        seconds = 30_000,
    )
}
