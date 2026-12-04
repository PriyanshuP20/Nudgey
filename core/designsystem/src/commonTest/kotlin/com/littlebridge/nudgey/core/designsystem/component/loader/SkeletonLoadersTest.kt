package com.littlebridge.nudgey.core.designsystem.component.loader

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SkeletonLoadersTest {

    @Test
    fun `skeleton cards stay bounded`() {
        assertEquals(0, skeletonCardCount(-2))
        assertEquals(3, skeletonCardCount(3))
        assertEquals(MaxSkeletonCards, skeletonCardCount(100))
    }

    @Test
    fun `staggered skeleton entrances are capped`() {
        assertEquals(0, skeletonStaggerDelay(0))
        assertEquals(45, skeletonStaggerDelay(1))
        assertEquals(180, skeletonStaggerDelay(4))
        assertEquals(180, skeletonStaggerDelay(20))
        assertTrue(skeletonStaggerDelay(-1) >= 0)
    }
}
