package com.littlebridge.nudgey

import android.content.Context
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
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
 * externally visible tags and navigation paths: the harmony chip, the tune
 * track and its chips, the six rooms, the keeper stats and the
 * search-to-Appearance path. They intentionally assert only user-visible
 * structure (tags, dialog title, theme choices, state descriptions) rather than
 * how the screen is composed.
 *
 * App limits are feature-gated (`APP_GATE`), so `settings_tune_limits` is not
 * asserted unconditionally; the remaining three tune chips always exist.
 */
@RunWith(AndroidJUnit4::class)
class SettingsWorkshopTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var scenario: ActivityScenario<MainActivity>? = null
    private var prefsCaptured = false
    private var savedGoalPresent = false
    private var savedGoal: String? = null
    private var savedValuePropsSeen = false

    @After
    fun tearDown() {
        scenario?.close()
        scenario = null
        if (prefsCaptured) {
            val editor = context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
                .edit()
            if (savedGoalPresent) {
                editor.putString(KEY_GOAL, savedGoal)
            } else {
                editor.remove(KEY_GOAL)
            }
            editor.putBoolean(KEY_VALUE_PROPS_SEEN, savedValuePropsSeen)
            editor.commit()
        }
    }

    @Test
    fun harmonyAndTuneTrackShow() {
        launchSettings()

        waitForTag("settings_harmony")
        waitForTag("settings_tune_track")
        // A capability that is already tuned leaves the shelf: the goal is
        // configured by the test setup, so its chip must be absent.
        composeRule.onNodeWithTag("settings_tune_goal", useUnmergedTree = true)
            .assertDoesNotExist()
        composeRule.onNodeWithTag("settings_tune_notifications", useUnmergedTree = true)
            .assertExists()

        // Harmony is spoken as "Tune your grove, N of M tuned".
        composeRule.onNodeWithTag("settings_harmony")
            .assert(hasTextOrDescriptionContaining("of", "tuned"))
    }

    @Test
    fun tuneGoalOpensGoalDialog() {
        // Leave the goal unset so its tune chip is still on the shelf.
        launchSettings(goal = null)

        clickTag("settings_tune_goal")
        // The goal-row title already renders "What brings you here?" on the
        // Settings page, so assert a tag only the dialog emits.
        waitForTag("settings_goal_less_focus")
    }

    @Test
    fun roomsAndKeeperStatsExist() {
        launchSettings()

        listOf(
            "settings_room_account",
            "settings_room_focus",
            "settings_room_style",
            "settings_room_quiet",
            "settings_room_roots",
            "settings_room_about",
        ).forEach { tag ->
            composeRule.onNodeWithTag(tag, useUnmergedTree = true).performScrollTo()
            assertTagExists(tag)
        }

        composeRule.onNodeWithTag("settings_room_focus", useUnmergedTree = true)
            .performScrollTo()
        assertTagExists("settings_room_status_limits")
        assertTagExists("settings_room_status_alerts")
        assertTagExists("settings_room_status_quiet")

        assertTagExists("settings_keeper_streak")
        assertTagExists("settings_keeper_today")
        assertTagExists("settings_keeper_best")
    }

    @Test
    fun accessibilityRowOpensDialogWithAllToggles() {
        launchSettings()

        composeRule.onNodeWithTag("settings_accessibility", useUnmergedTree = true)
            .performScrollTo()
        clickTag("settings_accessibility")
        waitForTag("settings_reduce_motion")
        assertTagExists("settings_intensity_mode")
        assertTagExists("settings_haptics")
        clickTag("dialog_close")
    }

    @Test
    fun dataPrivacyRowOpensDialogWithAllActions() {
        launchSettings()

        composeRule.onNodeWithTag("settings_data_privacy", useUnmergedTree = true)
            .performScrollTo()
        clickTag("settings_data_privacy")
        waitForTag("settings_telemetry_consent")
        listOf(
            "settings_export_data",
            "settings_export_csv",
            "settings_import_data",
            "settings_delete_data",
            "settings_delete_account",
        ).forEach { tag ->
            composeRule.onNodeWithTag(tag, useUnmergedTree = true).performScrollTo()
            assertTagExists(tag)
        }
    }

    @Test
    fun searchFindsDataPrivacyDialog() {
        launchSettings()

        composeRule.onNodeWithTag("settings_search")
            .performClick()
            .performTextInput("telemetry")
        waitForTag("settings_search_result_dataPrivacy")
        clickTag("settings_search_result_dataPrivacy")
        waitForTag("settings_telemetry_consent")
    }

    @Test
    fun searchStillOpensAppearance() {
        launchSettings()

        composeRule.onNodeWithTag("settings_search")
            .performClick()
            .performTextInput("appearance")
        waitForTag("settings_search_result_appearance")
        clickTag("settings_search_result_appearance")
        waitForTag("settings_homeland_pager")
    }

    private fun launchSettings(goal: String? = GOAL_BUILD_HABIT) {
        val prefs = context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
        if (!prefsCaptured) {
            savedGoalPresent = prefs.contains(KEY_GOAL)
            savedGoal = prefs.getString(KEY_GOAL, null)
            savedValuePropsSeen = prefs.getBoolean(KEY_VALUE_PROPS_SEEN, false)
            prefsCaptured = true
        }
        val editor = prefs
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
        // Deterministic goal: by default tuned (so the goal chip hides); a
        // caller that wants the chip can pass null to leave it unset.
        // tearDown restores the original onboarding preference afterwards.
        if (goal == null) editor.remove(KEY_GOAL) else editor.putString(KEY_GOAL, goal)
        editor.commit()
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

    /**
     * True when the node's spoken content (description or text) contains every
     * supplied fragment, regardless of whether they sit in one merged field.
     */
    private fun hasTextOrDescriptionContaining(vararg fragments: String) =
        SemanticsMatcher("content contains ${fragments.joinToString()}") { node ->
            val spoken = buildList {
                node.config.getOrNull(SemanticsProperties.ContentDescription)
                    ?.let { addAll(it) }
                node.config.getOrNull(SemanticsProperties.Text)
                    ?.mapTo(this) { it.text }
            }
            fragments.all { fragment ->
                spoken.any { it.contains(fragment, ignoreCase = true) }
            }
        }

    private fun waitForTag(tag: String, timeoutMillis: Long = 20_000) {
        composeRule.waitUntil(timeoutMillis) {
            composeRule.onAllNodesWithTag(tag, useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
    }

    private companion object {
        const val ONBOARDING_PREFS = "nudgey_onboarding"
        const val KEY_VALUE_PROPS_SEEN = "value_props_seen"
        const val KEY_GOAL = "onboarding_goal"
        const val GOAL_BUILD_HABIT = "BUILD_HABIT"
    }
}
