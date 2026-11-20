package com.littlebridge.nudgey

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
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

/** Forest's ambient fireflies are theme-level: present on app screens, absent elsewhere. */
@RunWith(AndroidJUnit4::class)
class ThemeAmbientFirefliesTest {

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
    fun firefliesFollowTheForestTheme() {
        launchApp()
        val themeController = GlobalContext.get().get<ThemeController>()
        originalTheme = themeController.choice.value

        themeController.setChoice(ThemeChoice.FOREST)
        waitForTag("theme_ambient_fireflies")
        composeRule.onNodeWithTag("theme_ambient_fireflies", useUnmergedTree = true)
            .assertIsDisplayed()

        themeController.setChoice(ThemeChoice.OCEAN)
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("theme_ambient_fireflies", useUnmergedTree = true)
                .fetchSemanticsNodes().isEmpty()
        }

        themeController.setChoice(ThemeChoice.FOREST)
        waitForTag("theme_ambient_fireflies")
    }

    private fun launchApp() {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
            .commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitForTag("home_start_focus")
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
