package com.littlebridge.nudgey

import android.content.Context
import androidx.compose.ui.semantics.SemanticsConfiguration
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Contract coverage for The Clearing landing: the explorer crest, the energy
 * and time choices, and the five category trails.
 *
 * These tests assert behaviour through semantics only — tags, selection state
 * and accessible descriptions — so they stay green regardless of how much
 * progress the device has stored. They deliberately do not assert exact
 * tried/streak/today counts or result counts, because that data varies per
 * device.
 *
 * Today the catalogue holds Low and Medium energy activities only, so the dial
 * shows those two stops. No High stop is asserted; one appears automatically
 * when a high-energy activity ships.
 */
@RunWith(AndroidJUnit4::class)
class ActivityLandingTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var scenario: ActivityScenario<MainActivity>? = null

    @After
    fun tearDown() {
        scenario?.close()
        scenario = null
    }

    @Test
    fun clearingShowsCrestAndChoices() {
        openClearing()

        waitForTag("activity_explorer_crest")
        assertTagExists("activity_tried_stat")
        assertTagExists("activity_streak_stat")
        assertTagExists("activity_today_stat")

        assertTagExists("activity_energy_low")
        assertTagExists("activity_energy_medium")

        assertTagExists("activity_time_5")
        assertTagExists("activity_time_10")
        assertTagExists("activity_time_15")
        assertTagExists("activity_time_30")

        assertTagExists("activity_featured")
    }

    @Test
    fun energyChoiceFilters() {
        openClearing()

        scrollToTag("activity_result_count")
        val allResults = textOf("activity_result_count")

        selectTag("activity_energy_medium")
        assertSelected("activity_energy_medium", true)

        // The live count must change when the energy filter is applied. This
        // proves the screen passes `state.energy` into the catalogue filter
        // rather than only toggling the chip's selected state.
        scrollToTag("activity_result_count")
        composeRule.waitUntil(SELECTION_TIMEOUT_MILLIS) {
            textOf("activity_result_count") != allResults
        }

        // Filtering must not tear down the hero or the quest card.
        assertTagExists("activity_explorer_crest")
        assertTagExists("activity_featured")

        selectTag("activity_energy_medium")
        assertSelected("activity_energy_medium", false)

        scrollToTag("activity_result_count")
        composeRule.waitUntil(SELECTION_TIMEOUT_MILLIS) {
            textOf("activity_result_count") == allResults
        }
    }

    @Test
    fun timeChoiceFilters() {
        openClearing()

        scrollToTag("activity_result_count")
        val allResults = textOf("activity_result_count")

        selectTag("activity_time_5")
        assertSelected("activity_time_5", true)

        // Mirrors the energy assertion: the live count must change when the
        // duration filter is applied, proving the screen passes `state.duration`
        // into the catalogue filter.
        scrollToTag("activity_result_count")
        composeRule.waitUntil(SELECTION_TIMEOUT_MILLIS) {
            textOf("activity_result_count") != allResults
        }

        selectTag("activity_time_5")
        assertSelected("activity_time_5", false)

        scrollToTag("activity_result_count")
        composeRule.waitUntil(SELECTION_TIMEOUT_MILLIS) {
            textOf("activity_result_count") == allResults
        }
    }

    @Test
    fun featuredHeaderSurvivesSingleResult() {
        openClearing()

        scrollToTag("activity_result_count")
        val allResults = textOf("activity_result_count")

        // 30+ minutes matches a single catalogue activity today, so the
        // always-visible featured header is the only route to All Activities.
        selectTag("activity_time_30")
        assertSelected("activity_time_30", true)
        scrollToTag("activity_result_count")
        composeRule.waitUntil(SELECTION_TIMEOUT_MILLIS) {
            textOf("activity_result_count") != allResults
        }

        assertTagExists("activity_featured_header")
        assertTagExists("activity_featured")

        selectTag("activity_time_30")
        assertSelected("activity_time_30", false)
    }

    @Test
    fun trailsExist() {
        openClearing()

        scrollToTag("activity_result_count")
        val allResults = textOf("activity_result_count")

        assertTagExists("activity_trail_move")
        assertNonEmptyContentDescription("activity_trail_move")

        selectTag("activity_trail_move")
        assertSelected("activity_trail_move", true)
        scrollToTag("activity_result_count")
        composeRule.waitUntil(SELECTION_TIMEOUT_MILLIS) {
            textOf("activity_result_count") != allResults
        }

        assertTagExists("activity_trail_create")
        assertTagExists("activity_trail_unwind")
        assertTagExists("activity_trail_learn")
        assertTagExists("activity_trail_connect")

        selectTag("activity_trail_move")
        assertSelected("activity_trail_move", false)
        scrollToTag("activity_result_count")
        composeRule.waitUntil(SELECTION_TIMEOUT_MILLIS) {
            textOf("activity_result_count") == allResults
        }
    }

    private fun openClearing() {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
            .commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitForTag("home_start_focus")

        node("home_see_all_activities").performScrollTo().performClick()
        waitForTag("activity_landing")
    }

    /**
     * Scrolls the landing list until [tag] is composed, then leaves it at that
     * position. Fails loudly if the list never contains the tag.
     */
    private fun scrollToTag(tag: String) {
        composeRule.onNodeWithTag(LANDING_LIST, useUnmergedTree = true)
            .performScrollToNode(hasTestTag(tag))
        composeRule.waitForIdle()
    }

    private fun assertTagExists(tag: String) {
        scrollToTag(tag)
        node(tag).assertExists()
    }

    private fun selectTag(tag: String) {
        scrollToTag(tag)
        // Compose can compose list content just outside the viewport; scroll the
        // node itself into view so the tap cannot land outside the window.
        node(tag).performScrollTo().performClick()
        composeRule.waitForIdle()
    }

    /**
     * Selection is asserted from `SemanticsProperties.Selected`, never from the
     * filtered content, because the device may already have completed
     * activities. Both trees are checked so the tag and the selectable semantics
     * can live on the same node or on a merged wrapper.
     */
    private fun assertSelected(tag: String, expected: Boolean) {
        composeRule.waitUntil(SELECTION_TIMEOUT_MILLIS) { selectedOf(tag) == expected }
        assertEquals("$tag selected state", expected, selectedOf(tag))
    }

    private fun selectedOf(tag: String): Boolean? =
        semanticsConfigs(tag).firstNotNullOfOrNull { it.getOrNull(SemanticsProperties.Selected) }

    /** Visible text of a tagged node; empty when it is not composed yet. */
    private fun textOf(tag: String): String {
        val node = composeRule.onAllNodesWithTag(tag, useUnmergedTree = true)
            .fetchSemanticsNodes()
            .firstOrNull() ?: return ""
        return node.config.getOrNull(SemanticsProperties.Text)
            ?.joinToString("") { it.text }
            .orEmpty()
    }

    private fun assertNonEmptyContentDescription(tag: String) {
        val description = semanticsConfigs(tag)
            .mapNotNull { it.getOrNull(SemanticsProperties.ContentDescription) }
            .flatten()
            .joinToString(" ")
            .trim()
        assertTrue(
            "$tag should expose a non-empty content description for TalkBack",
            description.isNotEmpty(),
        )
    }

    private fun semanticsConfigs(tag: String): List<SemanticsConfiguration> =
        composeRule.onAllNodesWithTag(tag, useUnmergedTree = false)
            .fetchSemanticsNodes()
            .map { it.config } +
            composeRule.onAllNodesWithTag(tag, useUnmergedTree = true)
                .fetchSemanticsNodes()
                .map { it.config }

    private fun node(tag: String) = composeRule.onNodeWithTag(tag, useUnmergedTree = true)

    private fun waitForTag(tag: String, timeoutMillis: Long = 15_000) {
        composeRule.waitUntil(timeoutMillis) {
            composeRule.onAllNodesWithTag(tag, useUnmergedTree = true)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.waitForIdle()
    }

    private companion object {
        const val LANDING_LIST = "activity_landing_list"
        const val ONBOARDING_PREFS = "nudgey_onboarding"
        const val KEY_VALUE_PROPS_SEEN = "value_props_seen"
        const val SELECTION_TIMEOUT_MILLIS = 10_000L
    }
}
