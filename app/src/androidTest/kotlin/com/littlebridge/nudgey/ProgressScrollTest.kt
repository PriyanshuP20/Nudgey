package com.littlebridge.nudgey

import android.content.Context
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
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

/**
 * The living Progress page keeps one scroll position while Field Notes tabs
 * change below the world; legacy Fire/neutral tabs still keep their own.
 */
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
    fun worldScrollSurvivesFieldNotesTabChanges() {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
            .commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitForTag("home_start_focus")

        clickTag("nav_progress")
        waitForTag("progress_scroll")
        assertTrue("The world starts at the top", scrollValue() == 0f)

        composeRule.onNodeWithTag("progress_scroll", useUnmergedTree = true)
            .performTouchInput { swipeUp() }
        composeRule.waitForIdle()
        assertTrue("The living page should scroll", scrollValue() > 0f)
        val fieldNotesScroll = scrollValue()

        composeRule.onNodeWithTag("progress_scroll", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("progress_tab_streak"))
        clickTag("progress_tab_streak")
        composeRule.onNodeWithTag("progress_tab_streak", useUnmergedTree = true)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Selected, true))
        assertTrue(
            "Switching Field Notes tabs must not throw the world back to the top",
            scrollValue() >= fieldNotesScroll - 1f,
        )

        composeRule.onNodeWithTag("progress_scroll", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("progress_tab_overview"))
        clickTag("progress_tab_overview")
        composeRule.onNodeWithTag("progress_tab_overview", useUnmergedTree = true)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Selected, true))
        assertTrue("Overview keeps the living-page position", scrollValue() > 0f)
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
