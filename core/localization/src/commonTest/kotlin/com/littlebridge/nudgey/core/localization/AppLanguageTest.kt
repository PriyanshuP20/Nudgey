package com.littlebridge.nudgey.core.localization

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AppLanguageTest {
    @Test
    fun `search matches native and english names`() {
        val hindi = supportedLanguages.first { it.tag == "hi" }
        assertTrue(hindi.matches("हिन्दी"))
        assertTrue(hindi.matches("Hindi"))
        assertTrue(hindi.matches("hi"))
        assertTrue(!hindi.matches("Spanish"))
        assertEquals(4, supportedLanguages.count { it.matches("") })
    }
}
