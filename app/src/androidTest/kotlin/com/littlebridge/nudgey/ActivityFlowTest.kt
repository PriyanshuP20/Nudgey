package com.littlebridge.nudgey

import android.content.Context
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.feature.activities.session.ActivitySessionManager
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

/**
 * Covers the activity journey that was previously only manually smoke-tested:
 * discovery → detail → timed session → pause/resume → end confirmation.
 *
 * Activity screens use merged semantics for their scroll/click containers, so
 * selectors use the unmerged tree to keep test tags addressable.
 */
@RunWith(AndroidJUnit4::class)
class ActivityFlowTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var scenario: ActivityScenario<MainActivity>? = null

    @After
    fun tearDown() {
        scenario?.close()
        scenario = null
        runCatching {
            runBlocking { GlobalContext.get().get<ActivitySessionManager>().cancel() }
        }
    }

    @Test
    fun activitySessionPausesResumesAndCancelEndKeepsSession() {
        launchApp()
        openFeaturedSession()
        node("activity_timer_ring").assert(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo),
        )

        node("activity_session_pause").performClick()
        waitForTag("activity_session_resume")

        node("activity_session_resume").performClick()
        waitForTag("activity_session_pause")

        // End is only confirmed after 2% progress; wait on the visible timer.
        val startSeconds = parseTime(textOf("activity_session_time"))
        val secondsForTwoPercent = (startSeconds / 50) + 1
        composeRule.waitUntil(30_000) {
            parseTime(textOf("activity_session_time")) <= startSeconds - secondsForTwoPercent
        }

        node("activity_session_end").performClick()
        waitForTag("activity_end_confirm")
        node("activity_end_dismiss").performClick()
        waitForNoTag("activity_end_confirm")
        node("activity_session").assertIsDisplayed()

        node("activity_session_end").performClick()
        waitForTag("activity_end_confirm")
        node("activity_end_confirm").performClick()
        waitForTag("activity_detail")
        node("activity_detail").assertIsDisplayed()
    }

    @Test
    fun pausedActivitySessionSurvivesRecreation() {
        launchApp()
        openFeaturedSession()

        node("activity_session_pause").performClick()
        waitForTag("activity_session_resume")

        scenario!!.recreate()

        waitForTag("activity_session")
        waitForTag("activity_session_resume")

        // Paused sessions have less than 2% progress, so closing ends immediately.
        node("activity_session_close").performClick()
        waitForTag("activity_detail")
    }

    @Test
    fun activityDurationOverrideIsUsedBySession() {
        launchApp()
        openFeaturedDetail()

        node("activity_duration_10").performSemanticsAction(SemanticsActions.OnClick)
        node("activity_start").performClick()
        waitForTag("activity_session")

        val seconds = parseTime(textOf("activity_session_time"))
        assertTrue("Expected about 10 minutes, got ${seconds}s", seconds in 590..600)

        node("activity_session_close").performClick()
        waitForTag("activity_detail")
    }

    @Test
    fun rapidStartTapCreatesOneSession() {
        launchApp()
        openFeaturedDetail()

        node("activity_start").performTouchInput {
            click()
            click()
        }

        waitForTag("activity_session")
        composeRule.onAllNodesWithTag("activity_session", useUnmergedTree = true).assertCountEquals(1)

        // The session has less than 2% progress, so closing ends it immediately.
        node("activity_session_close").performClick()
        waitForTag("activity_detail")
    }

    private fun launchApp() {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
            .commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitForTag("home_start_focus")
        runCatching {
            runBlocking { GlobalContext.get().get<ActivitySessionManager>().cancel() }
        }
    }

    private fun openFeaturedDetail() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_scroll", useUnmergedTree = true)
            .performTouchInput { swipeUp() }
        composeRule.waitForIdle()
        node("home_activity_go-for-a-walk").performClick()
        waitForTag("activity_detail")
    }

    private fun openFeaturedSession() {
        openFeaturedDetail()
        node("activity_start").performClick()
        waitForTag("activity_session")
    }

    private fun node(tag: String) = composeRule.onNodeWithTag(tag, useUnmergedTree = true)

    private fun textOf(tag: String): String =
        node(tag)
            .fetchSemanticsNode()
            .config[SemanticsProperties.Text]
            .joinToString("") { it.text }

    private fun parseTime(value: String): Int {
        val parts = value.split(":")
        if (parts.size != 2) return Int.MAX_VALUE
        return (parts[0].toIntOrNull() ?: return Int.MAX_VALUE) * 60 +
            (parts[1].toIntOrNull() ?: return Int.MAX_VALUE)
    }

    private fun waitForTag(tag: String, timeoutMillis: Long = 15_000) {
        composeRule.waitUntil(timeoutMillis) {
            composeRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
    }

    private fun waitForNoTag(tag: String, timeoutMillis: Long = 10_000) {
        composeRule.waitUntil(timeoutMillis) {
            composeRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isEmpty()
        }
    }

    private companion object {
        const val ONBOARDING_PREFS = "nudgey_onboarding"
        const val KEY_VALUE_PROPS_SEEN = "value_props_seen"
    }
}
