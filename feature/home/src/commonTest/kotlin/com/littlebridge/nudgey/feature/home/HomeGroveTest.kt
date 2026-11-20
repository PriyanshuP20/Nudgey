package com.littlebridge.nudgey.feature.home

import kotlin.test.Test
import kotlin.test.assertEquals

class HomeGroveTest {

    @Test
    fun `the gathering grows every five focused sessions and caps`() {
        assertEquals(1, homeFireflyCount(0))
        assertEquals(1, homeFireflyCount(4))
        assertEquals(2, homeFireflyCount(5))
        assertEquals(3, homeFireflyCount(10))
        assertEquals(6, homeFireflyCount(29))
        assertEquals(6, homeFireflyCount(500))
    }
}
