package com.littlebridge.nudgey

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.common.LauncherIcon
import com.littlebridge.nudgey.core.common.LauncherIconController
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import com.littlebridge.nudgey.core.designsystem.theme.ThemeController
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

/**
 * Visiting a homeland page only previews it; Apply commits the choice through
 * the controller. Launcher icon changes read back the platform alias state
 * and surface success/failure.
 */
@RunWith(AndroidJUnit4::class)
class ThemeAndIconPreferenceTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var scenario: ActivityScenario<MainActivity>? = null
    private var originalTheme: ThemeChoice? = null
    private var originalIcon: LauncherIcon? = null

    @After
    fun tearDown() {
        runCatching {
            val koin = GlobalContext.get()
            originalTheme?.let { koin.get<ThemeController>().setChoice(it) }
            originalIcon?.let { koin.get<LauncherIconController>().set(it) }
        }
        scenario?.close()
        scenario = null
    }

    @Test
    fun themeSelectionAppliesOnApply() {
        launchApp()
        val themeController = GlobalContext.get().get<ThemeController>()
        originalTheme = themeController.choice.value
        val target = if (originalTheme == ThemeChoice.OCEAN) ThemeChoice.FOREST else ThemeChoice.OCEAN

        openAppearance()
        selectThemeAndApply(target)

        composeRule.waitUntil(10_000) { themeController.choice.value == target }
        assertEquals(target, themeController.choice.value)

        // Reopening the dialog reflects the applied choice and can restore it.
        waitForTag("settings_appearance")
        clickTag("settings_appearance")
        waitForTag("theme_${target.name.lowercase()}")
        selectThemeAndApply(originalTheme!!)
        composeRule.waitUntil(10_000) { themeController.choice.value == originalTheme }
    }

    @Test
    fun fireSelectionAppliesAndReopensAsSelected() {
        launchApp()
        val themeController = GlobalContext.get().get<ThemeController>()
        originalTheme = themeController.choice.value

        openAppearance()
        selectThemeAndApply(ThemeChoice.FIRE)

        composeRule.waitUntil(10_000) { themeController.choice.value == ThemeChoice.FIRE }
        assertEquals(ThemeChoice.FIRE, themeController.choice.value)

        // Reopening the dialog reflects the applied Fire choice and marks it selected.
        waitForTag("settings_appearance")
        clickTag("settings_appearance")
        waitForTag("theme_fire")
        composeRule.onNodeWithTag("theme_fire", useUnmergedTree = true).assertIsSelected()

        // Restore the original theme through the same flow.
        selectThemeAndApply(originalTheme!!)
        composeRule.waitUntil(10_000) { themeController.choice.value == originalTheme }
    }

    @Test
    fun launcherIconSelectionReadsBackThePlatformState() {
        launchApp()
        val iconController = GlobalContext.get().get<LauncherIconController>()
        originalIcon = iconController.current()

        openAppearance()
        clickTag("launcher_icon_ocean")
        waitForTag("app_icon_status")
        composeRule.onNodeWithTag("app_icon_status", useUnmergedTree = true).assertIsDisplayed()
        assertEquals(LauncherIcon.OCEAN, iconController.current())

        clickTag("launcher_icon_classic")
        composeRule.waitUntil(5_000) { iconController.current() == LauncherIcon.CLASSIC }
        assertEquals(LauncherIcon.CLASSIC, iconController.current())
    }

    /** Visit a homeland via its pager dot, then commit it with Apply. */
    private fun selectThemeAndApply(choice: ThemeChoice) {
        clickTag("settings_homeland_dot_${choice.name.lowercase()}")
        clickTag("settings_homeland_apply")
    }

    private fun openAppearance() {
        clickTag("nav_settings")
        waitForTag("settings_appearance")
        clickTag("settings_appearance")
        waitForTag("launcher_icon_ocean")
    }

    /**
     * Invoke the semantics click action rather than a coordinate tap: the
     * Appearance row can sit beneath the floating bottom bar on a phone.
     */
    private fun clickTag(tag: String) {
        composeRule.onNodeWithTag(tag, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
    }

    private fun launchApp() {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
            .commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitForTag("home_start_focus")
    }

    private fun waitForTag(tag: String, timeoutMillis: Long = 15_000) {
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
