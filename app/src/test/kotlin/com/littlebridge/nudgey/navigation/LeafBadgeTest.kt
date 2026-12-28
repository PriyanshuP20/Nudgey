package com.littlebridge.nudgey.navigation

import com.littlebridge.nudgey.core.domain.progress.LeafVisitMarker
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LeafBadgeTest {

    @Test fun `leaf badge shows on earn and clears on visit`() {
        assertTrue(leafBadgeVisible(pendingGrowth = true, weeklyComplete = false, visitedSinceEarn = false))
        assertTrue(leafBadgeVisible(pendingGrowth = false, weeklyComplete = true, visitedSinceEarn = false))
        assertFalse(leafBadgeVisible(pendingGrowth = true, weeklyComplete = true, visitedSinceEarn = true))
        assertFalse(leafBadgeVisible(pendingGrowth = false, weeklyComplete = false, visitedSinceEarn = false))
    }

    @Test fun `persisted visit marker suppresses re-show for the same earn after restart`() {
        // Visited Progress in a previous process at 10 sessions in the week
        // starting at epoch day 100; relaunched with the same earn outstanding.
        val marker = LeafVisitMarker(completedSessions = 10, weekStartEpochDay = 100L)
        val visited = leafVisitedForCurrentEarn(
            marker = marker,
            completedSessions = 10,
            weekStartEpochDay = 100L,
        )
        assertTrue(visited)
        assertFalse(
            leafBadgeVisible(
                pendingGrowth = false,
                weeklyComplete = true,
                visitedSinceEarn = visited,
            ),
        )
    }

    @Test fun `new earn after the persisted visit shows the leaf again`() {
        val marker = LeafVisitMarker(completedSessions = 10, weekStartEpochDay = 100L)
        // Higher session count: a session was earned after the visit.
        assertFalse(
            leafVisitedForCurrentEarn(marker = marker, completedSessions = 11, weekStartEpochDay = 100L),
        )
        // New week: the previous week's visit no longer applies.
        assertFalse(
            leafVisitedForCurrentEarn(marker = marker, completedSessions = 10, weekStartEpochDay = 107L),
        )
        // No marker was ever persisted.
        assertFalse(
            leafVisitedForCurrentEarn(marker = null, completedSessions = 10, weekStartEpochDay = 100L),
        )
    }
}
