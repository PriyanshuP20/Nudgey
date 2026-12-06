package com.littlebridge.nudgey

import android.content.Context
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Contract tests for the Missions daily trail and chapter navigation. */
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
    fun missionsShowsLevelDailyProgressAndFeaturedMission() {
        launchMissions()
        waitForTag("missions_level_badge")
        waitForTag("missions_daily_meter")
        waitForTag("pull_to_refresh")
        composeRule.waitUntil(15_000) {
            nodes("missions_featured").isNotEmpty() || nodes("missions_daily_complete").isNotEmpty()
        }
        if (nodes("missions_featured").isNotEmpty()) {
            composeRule.onNodeWithTag("missions_featured").performScrollTo()
            composeRule.onNodeWithTag(
                "missions_featured_action",
                useUnmergedTree = true,
            ).assertIsDisplayed()
        } else {
            composeRule.onNodeWithTag("missions_daily_complete").assertIsDisplayed()
        }
    }

    @Test
    fun featuredMissionCardOpensDetail() {
        launchMissions()
        composeRule.waitUntil(15_000) { nodes("missions_featured").isNotEmpty() }
        composeRule.onNodeWithTag("missions_featured")
            .performScrollTo()
            .performClick()
        waitForTag("mission_detail")
    }

    @Test
    fun weeklyPreviewOpensAndReturnsFromWeeklyBoard() {
        launchMissions()
        waitForTag("missions_week_strip")
        waitForTag("missions_weekly_view_all")
        composeRule.onNodeWithTag("missions_weekly_view_all")
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.OnClick)
        waitForTag("missions_weekly_board")
        composeRule.onAllNodesWithTag("missions_daily_meter").assertCountEquals(0)

        composeRule.onNodeWithTag("missions_back", useUnmergedTree = true).performClick()
        waitForTag("missions_daily_meter")
    }

    @Test
    fun specialPreviewOpensAndReturnsFromSpecialList() {
        launchMissions()
        waitForTag("missions_special_view_all")
        composeRule.onNodeWithTag("missions_special_view_all")
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.OnClick)
        waitForTag("missions_special_list")
        composeRule.onAllNodesWithTag("missions_weekly_board").assertCountEquals(0)

        composeRule.onNodeWithTag("missions_back", useUnmergedTree = true).performClick()
        waitForTag("missions_daily_meter")
    }

    @Test
    fun systemBackClosesTheChapterBeforeLeavingMissions() {
        launchMissions()
        waitForTag("missions_weekly_view_all")
        composeRule.onNodeWithTag("missions_weekly_view_all")
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.OnClick)
        waitForTag("missions_weekly_board")

        scenario?.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        waitForTag("missions_daily_meter")
        composeRule.onAllNodesWithTag("missions_weekly_board").assertCountEquals(0)
    }

    @Test
    fun historyLinkOpensCompletedShelf() {
        launchMissions()
        org.junit.Assume.assumeTrue(
            "History link is state-dependent; skip on a clean install",
            runCatching { waitForTag("missions_history_link", timeoutMillis = 5_000) }.isSuccess,
        )
        composeRule.onNodeWithTag("missions_history_link")
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.OnClick)
        waitForTag("missions_completed_shelf")
        val historyRows = composeRule.onAllNodesWithTag(
            "missions_history_row",
            useUnmergedTree = true,
        )
        org.junit.Assume.assumeTrue(
            "Completed history is state-dependent; skip on a clean install",
            historyRows.fetchSemanticsNodes().isNotEmpty(),
        )
        historyRows[0].performSemanticsAction(SemanticsActions.OnClick)
        waitForTag("mission_history_status")
        composeRule.onNodeWithTag("mission_history_status", useUnmergedTree = true)
            .assertIsDisplayed()
    }

    @Test
    fun crestOpensLevelDialog() {
        launchMissions()
        waitForTag("missions_level_badge")
        val height = composeRule.onNodeWithTag("missions_level_badge")
            .fetchSemanticsNode().boundsInRoot.height
        val minTarget = with(composeRule.density) { 48.dp.toPx() }
        assertTrue("crest target $height < $minTarget", height >= minTarget)
        composeRule.onNodeWithTag("missions_level_badge").performClick()
        composeRule.waitUntil(15_000) {
            composeRule.onAllNodesWithText("Your growth level").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun remainingMissionRowOpensDetail() {
        launchMissions()
        waitForTag("missions_quest_trail")
        composeRule.onAllNodesWithTag("missions_quest_stop")[0]
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.OnClick)
        waitForTag("mission_detail")
    }

    @Test
    fun missionDetailReturnKeepsTheLandingScrollPosition() {
        launchMissions()
        waitForTag("missions_quest_trail")
        composeRule.onNodeWithTag("missions_scroll").performTouchInput { swipeUp() }
        composeRule.waitForIdle()
        assertTrue("Missions landing should scroll", scrollValue() > 0f)

        composeRule.onAllNodesWithTag("missions_quest_stop")[0]
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.OnClick)
        waitForTag("mission_detail")
        composeRule.onNodeWithTag("missions_back", useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.OnClick)
        waitForTag("missions_scroll")
        assertTrue("Returning from detail must keep the landing position", scrollValue() > 0f)
    }

    @Test
    fun socialMissionDetailUsesItsRealAction() {
        launchMissions()
        waitForTag("missions_quest_trail")
        composeRule.onNodeWithText("Stay off social apps")
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.OnClick)
        waitForTag("mission_detail")
        composeRule.onNodeWithText("Open App Limits").assertIsDisplayed()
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

    private fun nodes(tag: String) =
        composeRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes()

    private fun scrollValue(): Float =
        composeRule.onNodeWithTag("missions_scroll", useUnmergedTree = true)
            .fetchSemanticsNode()
            .config[androidx.compose.ui.semantics.SemanticsProperties.VerticalScrollAxisRange]
            .value()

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
