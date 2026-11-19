package com.littlebridge.nudgey

import android.content.Context
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import com.littlebridge.nudgey.core.designsystem.theme.ThemeController
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

/**
 * Tide Garden stages are tappable and open a detail sheet with the creature,
 * unlock state, and per-stage copy.
 */
@RunWith(AndroidJUnit4::class)
class TideGardenTest {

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
        scenario?.close()
        scenario = null
    }

    @Test
    fun stageRowOpensDetailDialog() {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
            .commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitForTag("home_start_focus")

        val themeController = GlobalContext.get().get<ThemeController>()
        originalTheme = themeController.choice.value
        themeController.setChoice(ThemeChoice.OCEAN)

        clickTag("nav_progress")
        waitForTag("progress_tide_garden")
        clickTag("progress_tide_garden")
        waitForTag("garden_stage_0")

        clickTag("garden_stage_0")
        waitForTag("garden_stage_art")
        composeRule.onNodeWithTag("garden_stage_art", useUnmergedTree = true).assertIsDisplayed()

        clickTag("garden_stage_close")
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("garden_stage_art", useUnmergedTree = true)
                .fetchSemanticsNodes().isEmpty()
        }
    }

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
