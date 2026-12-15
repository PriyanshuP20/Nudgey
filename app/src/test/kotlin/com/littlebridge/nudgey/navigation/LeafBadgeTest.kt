package com.littlebridge.nudgey.navigation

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
}
