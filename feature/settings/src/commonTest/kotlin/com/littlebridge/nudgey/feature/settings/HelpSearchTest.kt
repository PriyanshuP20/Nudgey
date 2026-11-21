package com.littlebridge.nudgey.feature.settings

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HelpSearchTest {
    private val article = helpArticles.first { it.id == "data" }

    @Test
    fun `search matches title body and keywords`() {
        assertTrue(helpMatches(article, "Export data", "body", "export", null))
        assertTrue(helpMatches(article, "Export data", "CSV backup", "csv", null))
        assertTrue(helpMatches(article, "Export data", "body", "BACKUP", null))
    }

    @Test
    fun `category and query must both pass`() {
        assertFalse(helpMatches(article, "Export data", "body", "export", HelpCategory.SYNC))
        assertTrue(helpMatches(article, "Export data", "body", "", HelpCategory.DATA))
        assertFalse(helpMatches(article, "Export data", "body", "nonsense", null))
    }
}
