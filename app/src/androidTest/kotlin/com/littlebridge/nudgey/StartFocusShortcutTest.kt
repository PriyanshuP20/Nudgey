package com.littlebridge.nudgey

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.feature.focus.session.BreakSessionManager
import com.littlebridge.nudgey.feature.focus.session.FocusSessionManager
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

/** The Start focus launcher shortcut resolves the existing nudgey://focus link. */
@RunWith(AndroidJUnit4::class)
class StartFocusShortcutTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var scenario: ActivityScenario<MainActivity>? = null

    @After
    fun tearDown() {
        runCatching { scenario?.close() }
        scenario = null
        runCatching {
            runBlocking {
                val koin = GlobalContext.get()
                koin.get<FocusSessionManager>().cancel()
                koin.get<BreakSessionManager>().clear()
            }
        }
    }

    @Test
    fun focusDeepLinkOpensTheFocusScreen() {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
            .commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitForTag("home_start_focus")

        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("nudgey://focus")).apply {
            setPackage(context.packageName)
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        scenario!!.onActivity { it.startActivity(intent) }

        waitForTag("focus_screen")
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
