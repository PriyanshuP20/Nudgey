package com.littlebridge.nudgey

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import com.littlebridge.nudgey.core.designsystem.theme.ThemeController
import com.littlebridge.nudgey.feature.focus.session.FocusSessionManager
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

/** Tide Garden and Streak shortcuts resolve to the corresponding Progress surface. */
@RunWith(AndroidJUnit4::class)
class ProgressDeepLinkTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var scenario: ActivityScenario<MainActivity>? = null
    private var originalTheme: ThemeChoice? = null

    @After
    fun tearDown() {
        runCatching {
            originalTheme?.let { GlobalContext.get().get<ThemeController>().setChoice(it) }
            runBlocking { GlobalContext.get().get<FocusSessionManager>().cancel() }
        }
        runCatching { scenario?.close() }
        scenario = null
    }

    @Test
    fun gardenDeepLinkOpensTideGarden() {
        launchApp()
        sendDeepLink("nudgey://garden")
        waitForTag("garden_stage_0")
    }

    @Test
    fun streakDeepLinkSelectsTheStreakTab() {
        launchApp()
        sendDeepLink("nudgey://streak")
        waitForTag("progress_tab_streak")
        composeRule.onNodeWithTag("progress_tab_streak", useUnmergedTree = true)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Selected, true))
    }

    private fun launchApp() {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
            .commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitForTag("home_start_focus")
        val themeController = GlobalContext.get().get<ThemeController>()
        originalTheme = themeController.choice.value
        themeController.setChoice(ThemeChoice.OCEAN)
    }

    private fun sendDeepLink(uri: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri)).apply {
            setPackage(context.packageName)
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        scenario!!.onActivity { it.startActivity(intent) }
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
