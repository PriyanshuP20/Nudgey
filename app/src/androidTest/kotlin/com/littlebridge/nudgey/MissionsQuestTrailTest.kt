package com.littlebridge.nudgey

import android.content.Context
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Contract tests for the Missions quest-trail composition. */
@RunWith(AndroidJUnit4::class)
class MissionsQuestTrailTest {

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
    fun missionsShowsCrestMeterAndChapters() {
        launchMissions()
        waitForTag("missions_daily_meter")
        waitForTag("missions_chapters")
        waitForTag("missions_quest_trail")
    }

    @Test
    fun chapterTabsSwitchContent() {
        launchMissions()
        waitForTag("missions_chapters")

        composeRule.onNodeWithText("Weekly").performClick()
        waitForTag("missions_weekly_board")

        composeRule.onNodeWithText("Special").performClick()
        waitForTag("missions_special_section")

        composeRule.onNodeWithText("Completed").performClick()
        waitForTag("missions_completed_shelf")
    }

    @Test
    fun firstQuestOpensDetail() {
        launchMissions()
        waitForTag("missions_quest_trail")
        composeRule.onAllNodesWithTag("missions_quest_stop")[0]
            .performScrollTo()
            .performClick()
        waitForTag("mission_detail")
    }

    private fun launchMissions() {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
            .commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitForTag("home_start_focus")
        composeRule.onNodeWithTag("nav_missions").performClick()
    }

    private fun waitForTag(tag: String, timeoutMillis: Long = 15_000) {
        composeRule.waitUntil(timeoutMillis) {
            composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
    }

    private companion object {
        const val ONBOARDING_PREFS = "nudgey_onboarding"
        const val KEY_VALUE_PROPS_SEEN = "value_props_seen"
    }
}
