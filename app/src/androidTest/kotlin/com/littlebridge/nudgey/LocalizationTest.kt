package com.littlebridge.nudgey

import android.content.Context
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.localization.AppLanguage
import com.littlebridge.nudgey.core.localization.LocaleController
import com.littlebridge.nudgey.core.localization.supportedLanguages
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

/** Runtime language switching updates resources and persists through the controller. */
@RunWith(AndroidJUnit4::class)
class LocalizationTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var scenario: ActivityScenario<MainActivity>? = null
    private var originalLanguage: AppLanguage? = null

    @After
    fun tearDown() {
        runCatching {
            originalLanguage?.let { GlobalContext.get().get<LocaleController>().setLanguage(it) }
        }
        scenario?.close()
        scenario = null
    }

    @Test
    fun spanishSwitchesNavigationAndCanBeRestored() {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
            .commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitForTag("home_start_focus")

        val localeController = GlobalContext.get().get<LocaleController>()
        originalLanguage = localeController.current.value
        val english = supportedLanguages.first { it.tag == "en" }
        localeController.setLanguage(english)
        composeRule.waitUntil(10_000) { localeController.current.value.tag == "en" }

        clickTag("nav_settings")
        waitForTag("settings_language")
        clickTag("settings_language")
        waitForTag("language_es")
        clickTag("language_es")
        composeRule.waitUntil(10_000) { localeController.current.value.tag == "es" }

        waitForText("Ajustes", useUnmergedTree = true)

        clickTag("nav_settings")
        waitForTag("settings_language")
        clickTag("settings_language")
        val restoreTag = originalLanguage?.tag ?: "system"
        waitForTag("language_$restoreTag")
        clickTag("language_$restoreTag")
        composeRule.waitUntil(10_000) { localeController.current.value == originalLanguage }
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

    private fun waitForText(
        text: String,
        timeoutMillis: Long = 20_000,
        useUnmergedTree: Boolean = false,
    ) {
        composeRule.waitUntil(timeoutMillis) {
            composeRule.onAllNodesWithText(text, useUnmergedTree = useUnmergedTree)
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
    }

    private companion object {
        const val ONBOARDING_PREFS = "nudgey_onboarding"
        const val KEY_VALUE_PROPS_SEEN = "value_props_seen"
    }
}
