package com.littlebridge.nudgey

import android.content.Context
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
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Regression coverage for the predictive-back-friendly navigation stack and
 * the activity hero shared element. The gesture preview itself is verified on
 * device; this test proves the same back stack still pops correctly.
 */
@RunWith(AndroidJUnit4::class)
class NavigationMotionTest {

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
    fun activityHeroNavigatesToDetailAndBackToHome() {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
            .commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitForTag("home_start_focus")

        node("home_see_all_activities").performScrollTo().performClick()
        waitForTag("activity_landing")

        // The clearing puts the crest, choices and trails above the quest, so
        // the featured card starts outside the composed viewport.
        composeRule.onNodeWithTag("activity_landing_list", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("activity_featured"))
        composeRule.waitForIdle()

        node("activity_featured").performClick()
        waitForTag("activity_detail")

        back()
        waitForTag("activity_landing")

        back()
        waitForTag("home_start_focus")
    }

    private fun back() {
        scenario!!.onActivity { activity ->
            activity.onBackPressedDispatcher.onBackPressed()
        }
        composeRule.waitForIdle()
    }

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
        const val ONBOARDING_PREFS = "nudgey_onboarding"
        const val KEY_VALUE_PROPS_SEEN = "value_props_seen"
    }
}
