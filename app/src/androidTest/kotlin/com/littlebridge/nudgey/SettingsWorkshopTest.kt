package com.littlebridge.nudgey

import android.content.Context
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Contract tests for the keeper's workshop Settings layout. These pin the
 * externally visible tags and navigation paths Tasks 3-4 must emit: the
 * harmony chip, the tune track and its chips, the six rooms, the keeper
 * stats and the search-to-Appearance path. They intentionally assert only
 * user-visible structure (tags, dialog title, theme choices) rather than how
 * the screen is composed.
 */
@RunWith(AndroidJUnit4::class)
class SettingsWorkshopTest {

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
    fun harmonyAndTuneTrackShow() {
        launchSettings()

        waitForTag("settings_harmony")
        waitForTag("settings_tune_track")
        assertTagExists("settings_tune_limits")
        assertTagExists("settings_tune_notifications")
        assertTagExists("settings_tune_dnd")
        assertTagExists("settings_tune_goal")
    }

    @Test
    fun tuneGoalOpensGoalDialog() {
        launchSettings()

        clickTag("settings_tune_goal")
        waitForText("What brings you here?")
    }

    @Test
    fun roomsAndKeeperStatsExist() {
        launchSettings()

        listOf(
            "settings_room_focus",
            "settings_room_style",
            "settings_room_quiet",
            "settings_room_roots",
            "settings_room_about",
        ).forEach { tag ->
            composeRule.onNodeWithTag(tag, useUnmergedTree = true).performScrollTo()
            assertTagExists(tag)
        }

        assertTagExists("settings_keeper_streak")
        assertTagExists("settings_keeper_today")
        assertTagExists("settings_keeper_best")
    }

    @Test
    fun searchStillOpensAppearance() {
        launchSettings()

        composeRule.onNodeWithTag("settings_search")
            .performClick()
            .performTextInput("appearance")
        waitForTag("settings_search_result_appearance")
        clickTag("settings_search_result_appearance")
        waitForTag("theme_forest")
    }

    private fun launchSettings() {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
            .commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitForTag("home_start_focus")
        clickTag("nav_settings")
        // Existing anchor: proves the Settings tab settled before asserting
        // the new contract tags, so a missing tag fails for the right reason.
        waitForTag("settings_appearance")
    }

    /**
     * Invoke the semantics click action rather than a coordinate tap: rows can
     * sit beneath the floating bottom bar on a phone.
     */
    private fun clickTag(tag: String) {
        composeRule.onNodeWithTag(tag, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
    }

    private fun assertTagExists(tag: String) {
        composeRule.onNodeWithTag(tag, useUnmergedTree = true).assertExists()
    }

    private fun waitForTag(tag: String, timeoutMillis: Long = 20_000) {
        composeRule.waitUntil(timeoutMillis) {
            composeRule.onAllNodesWithTag(tag, useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
    }

    private fun waitForText(text: String, timeoutMillis: Long = 20_000) {
        composeRule.waitUntil(timeoutMillis) {
            composeRule.onAllNodesWithText(text, useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
    }

    private companion object {
        const val ONBOARDING_PREFS = "nudgey_onboarding"
        const val KEY_VALUE_PROPS_SEEN = "value_props_seen"
    }
}
