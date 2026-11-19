package com.littlebridge.nudgey

import android.content.Context
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Geometry regressions for controls that previously sat inside decorative
 * artwork. These are user-visible defects that semantics-only tests miss.
 */
@RunWith(AndroidJUnit4::class)
class LayoutRegressionTest {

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
    fun progressDateChipDoesNotOverlapOceanMedallion() {
        launchApp()
        composeRule.onNodeWithTag("nav_progress").performClick()
        waitForTag("progress_date_chip")
        waitForTag("progress_medallion")

        assertNoOverlap(
            bounds("progress_date_chip"),
            bounds("progress_medallion"),
            "Progress date chip overlaps the coral medallion",
        )
    }

    @Test
    fun missionsHelpDoesNotOverlapTurtleMedallion() {
        launchApp()
        composeRule.onNodeWithTag("nav_missions").performClick()
        waitForTag("missions_help")
        waitForTag("missions_medallion")

        assertNoOverlap(
            bounds("missions_help"),
            bounds("missions_medallion"),
            "Missions help button overlaps the turtle medallion",
        )
    }

    private fun launchApp() {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
            .commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitForTag("home_start_focus")
    }

    private fun bounds(tag: String): Rect =
        composeRule.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot

    private fun assertNoOverlap(first: Rect, second: Rect, message: String) {
        val overlaps = first.left < second.right &&
            first.right > second.left &&
            first.top < second.bottom &&
            first.bottom > second.top
        assertFalse("$message: $first vs $second", overlaps)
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
