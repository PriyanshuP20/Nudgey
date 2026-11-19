package com.littlebridge.nudgey.feature.home

import kotlin.test.Test
import kotlin.test.assertEquals

class HomeAquariumTest {

    @Test
    fun `the school grows every five focused sessions and caps`() {
        assertEquals(1, homeFishCount(0))
        assertEquals(1, homeFishCount(4))
        assertEquals(2, homeFishCount(5))
        assertEquals(3, homeFishCount(10))
        assertEquals(6, homeFishCount(29))
        assertEquals(6, homeFishCount(500))
    }
}
