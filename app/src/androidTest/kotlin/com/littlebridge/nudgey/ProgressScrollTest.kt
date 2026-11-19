package com.littlebridge.nudgey

import android.content.Context
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.semantics.SemanticsActions
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Each Progress tab keeps its own scroll position. */
@RunWith(AndroidJUnit4::class)
class ProgressScrollTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var scenario: ActivityScenario<MainActivity>? = null

    @After
    fun tearDown() {
        runCatching { scenario?.close() }
        scenario = null
    }

    @Test
    fun overviewScrollStaysOnOverviewAndStreakStartsAtTop() {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
            .commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitForTag("home_start_focus")

        clickTag("nav_progress")
        waitForTag("progress_scroll")
        assertTrue(scrollValue() == 0f)

        composeRule.onNodeWithTag("progress_scroll", useUnmergedTree = true)
            .performTouchInput { swipeUp() }
        composeRule.waitForIdle()
        assertTrue("Overview should scroll", scrollValue() > 0f)

        clickTag("progress_tab_streak")
        waitForTag("streak_today")
        assertTrue("Streak should start at the top", scrollValue() == 0f)

        clickTag("progress_tab_overview")
        waitForTag("progress_tide_garden")
        assertTrue("Overview scroll should be restored", scrollValue() > 0f)
    }

    private fun scrollValue(): Float =
        composeRule.onNodeWithTag("progress_scroll", useUnmergedTree = true)
            .fetchSemanticsNode()
            .config[SemanticsProperties.VerticalScrollAxisRange]
            .value()

    private fun clickTag(tag: String) {
        composeRule.onNodeWithTag(tag, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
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
    }
}
