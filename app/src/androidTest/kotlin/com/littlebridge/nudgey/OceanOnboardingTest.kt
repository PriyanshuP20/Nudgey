package com.littlebridge.nudgey

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import com.littlebridge.nudgey.core.designsystem.theme.ThemeController
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

/**
 * Verifies the theme-selected onboarding art and the live chrome around it:
 * Ocean/Ocean Light get the Ocean pages, Forest keeps the shipped pages, and
 * Back plus the progress indicator stay reachable on every variant.
 */
@RunWith(AndroidJUnit4::class)
class OceanOnboardingTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var scenario: ActivityScenario<MainActivity>? = null
    private var originalTheme: ThemeChoice? = null

    @After
    fun tearDown() {
        runCatching {
            originalTheme?.let { GlobalContext.get().get<ThemeController>().setChoice(it) }
        }
        // Never leave the suite stuck on onboarding.
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
            .commit()
        scenario?.close()
        scenario = null
    }

    @Test
    fun oceanOnboardingUsesOceanArtworkAndLiveChrome() {
        assertOnboarding(ThemeChoice.OCEAN, OceanPages, ForestPages)
    }

    @Test
    fun oceanLightOnboardingUsesOceanArtworkAndLiveChrome() {
        assertOnboarding(ThemeChoice.OCEAN_LIGHT, OceanPages, ForestPages)
    }

    @Test
    fun forestOnboardingKeepsForestArtworkAndLiveDots() {
        assertOnboarding(ThemeChoice.FOREST, ForestPages, OceanPages)
    }

    @Test
    fun backDismissesGoalStepInsteadOfScrollingThePager() {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        val controller = GlobalContext.get().get<ThemeController>()
        originalTheme = controller.choice.value
        controller.setChoice(ThemeChoice.OCEAN)
        scenario = ActivityScenario.launch(MainActivity::class.java)

        waitForTag("onboarding_continue")
        click("onboarding_continue")
        click("onboarding_continue")
        click("onboarding_continue")
        waitForTag("onboarding_goal_step")

        scenario?.onActivity { it.onBackPressedDispatcher.onBackPressed() }

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("onboarding_goal_step", useUnmergedTree = true)
                .fetchSemanticsNodes().isEmpty()
        }
        waitForTag("onboarding_art_3_${R.drawable.nudgey_value_prop_ocean_3}")
        composeRule.onNodeWithTag("onboarding_continue", useUnmergedTree = true)
            .assertIsDisplayed()
    }

    private fun assertOnboarding(
        choice: ThemeChoice,
        expectedPages: List<Int>,
        unexpectedPages: List<Int>,
    ) {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        val controller = GlobalContext.get().get<ThemeController>()
        originalTheme = controller.choice.value
        controller.setChoice(choice)
        scenario = ActivityScenario.launch(MainActivity::class.java)

        // Match ValuePropositionScreen: Ocean hides the live dots only while
        // the baked ones are still inside the visible Crop/TopCenter area.
        val liveDotsExpected = if (choice == ThemeChoice.FOREST) {
            true
        } else {
            var aspect = 1f
            scenario?.onActivity {
                val config = it.resources.configuration
                aspect = config.screenWidthDp.toFloat() /
                    config.screenHeightDp.coerceAtLeast(1)
            }
            aspect > 0.75f
        }

        assertPage(page = 1, expectedPages[0], unexpectedPages[0], liveDotsExpected)
        waitForTag("onboarding_skip")
        waitForTag("onboarding_continue")

        click("onboarding_continue")
        assertPage(page = 2, expectedPages[1], unexpectedPages[1], liveDotsExpected)
        waitForTag("onboarding_back")
        composeRule.onNodeWithTag("onboarding_back", useUnmergedTree = true)
            .assertIsDisplayed()

        click("onboarding_continue")
        assertPage(page = 3, expectedPages[2], unexpectedPages[2], liveDotsExpected)
    }

    private fun assertPage(
        page: Int,
        expectedId: Int,
        unexpectedId: Int,
        liveDotsExpected: Boolean,
    ) {
        val expectedTag = "onboarding_art_${page}_$expectedId"
        waitForTag(expectedTag)
        composeRule.onNodeWithTag(expectedTag, useUnmergedTree = true)
            .assertIsDisplayed()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTag(
                "onboarding_art_${page}_$unexpectedId",
                useUnmergedTree = true,
            ).fetchSemanticsNodes().isEmpty()
        }
        val dotsPresent = composeRule
            .onAllNodesWithTag("onboarding_page_dots", useUnmergedTree = true)
            .fetchSemanticsNodes()
            .isNotEmpty()
        assertEquals("live dots on page $page", liveDotsExpected, dotsPresent)
    }

    private fun click(tag: String) {
        composeRule.onNodeWithTag(tag, useUnmergedTree = true).performClick()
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

        val OceanPages = listOf(
            R.drawable.nudgey_value_prop_ocean_1,
            R.drawable.nudgey_value_prop_ocean_2,
            R.drawable.nudgey_value_prop_ocean_3,
        )
        val ForestPages = listOf(
            R.drawable.nudgey_value_prop_1,
            R.drawable.nudgey_value_prop_2,
            R.drawable.nudgey_value_prop_3,
        )
    }
}
