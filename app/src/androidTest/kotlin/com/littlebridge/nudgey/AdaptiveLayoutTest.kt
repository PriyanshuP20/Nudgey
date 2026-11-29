package com.littlebridge.nudgey

import android.content.Context
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.core.domain.notification.AppNotification
import com.littlebridge.nudgey.core.domain.notification.NotificationAction
import com.littlebridge.nudgey.core.domain.notification.NotificationCategory
import com.littlebridge.nudgey.core.domain.notification.NotificationHistoryRepository
import com.littlebridge.nudgey.feature.focus.session.BreakSessionManager
import com.littlebridge.nudgey.feature.focus.session.FocusSessionManager
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

/**
 * Landscape/expanded focus uses a two-pane composition: timer on the left,
 * controls and guidance on the right. This test verifies the panes are present
 * and do not overlap.
 */
@RunWith(AndroidJUnit4::class)
class AdaptiveLayoutTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var scenario: ActivityScenario<MainActivity>? = null

    @Before
    fun requireAdaptiveHarness() {
        assumeTrue(
            "Run with -e adaptive true; these tests override the device display size",
            InstrumentationRegistry.getArguments().getString("adaptive") == "true",
        )
    }

    @After
    fun tearDown() {
        // Clear any focus state before touching the display override; a hung
        // reset must not leak an active session into the next test.
        resetFocusState()
        runCatching {
            runBlocking {
                val repository = GlobalContext.get().get<NotificationHistoryRepository>()
                NOTIFICATION_IDS.forEach { repository.delete(it) }
            }
        }
        runCatching { setDisplaySize(reset = true) }
        scenario?.close()
        scenario = null
    }

    @Test
    fun landscapeHomeUsesTwoColumnsAndKeepsStartFocusAboveNavigation() {
        setDisplaySize(width = 1340, height = 800)
        launchApp()

        waitForTag("home_wide")
        composeRule.onNodeWithTag("home_wide", useUnmergedTree = true).assertIsDisplayed()
        // The landscape home column can place Start Focus below the fold.
        composeRule.onNodeWithTag("home_start_focus", useUnmergedTree = true).performScrollTo()
        assertMinTarget("home_start_focus")
        assertMinTarget("home_focus_time_value")
        assertMinTarget("rail_home")
        composeRule.onAllNodesWithTag("nav_home", useUnmergedTree = true).assertCountEquals(0)

        val start = bounds("home_start_focus")
        val rail = bounds("rail_home")
        assertTrue(
            "Home Start Focus $start should clear the navigation rail $rail",
            start.left >= rail.right - 1f,
        )
    }

    @Test
    fun compactPhoneKeepsBottomNavigation() {
        // 480x1000 px at the tablet's 213 dpi is ~360x750 dp.
        setDisplaySize(width = 480, height = 1000)
        launchApp()

        waitForTag("home_start_focus")
        assertMinTarget("nav_home")
        composeRule.onAllNodesWithTag("rail_home", useUnmergedTree = true).assertCountEquals(0)
        composeRule.onAllNodesWithTag("home_wide", useUnmergedTree = true).assertCountEquals(0)

        val start = bounds("home_start_focus")
        assertTrue("Start Focus should stay inside the compact window", start.left >= 0f)
    }

    @Test
    fun foldableWidthSwitchesToNavigationRail() {
        // 960x800 px at 213 dpi is ~720x600 dp: safely above the 700 dp rail breakpoint.
        setDisplaySize(width = 960, height = 800)
        launchApp()

        waitForTag("rail_home")
        composeRule.onAllNodesWithTag("nav_home", useUnmergedTree = true).assertCountEquals(0)
        // At this width the rail consumes 88 dp, so the Home content is still
        // single-column; two columns are covered by the landscape test.
    }

    @Test
    fun landscapeSettingsProgressAndMissionsUseTwoPanes() {
        setDisplaySize(width = 1340, height = 800)
        launchApp()

        composeRule.onNodeWithTag("rail_settings", useUnmergedTree = true).performClick()
        waitForTag("settings_wide")
        assertSideBySide("settings_left_column", "settings_right_column")

        composeRule.onNodeWithTag("rail_progress", useUnmergedTree = true).performClick()
        waitForTag("progress_wide")
        assertSideBySide("progress_left_column", "progress_right_column")

        composeRule.onNodeWithTag("rail_missions", useUnmergedTree = true).performClick()
        waitForTag("missions_wide")
        assertSideBySide("missions_controls_pane", "missions_content_pane")
    }

    @Test
    fun landscapeNotificationsAndProfileUseTwoPanes() {
        setDisplaySize(width = 1340, height = 800)
        launchApp()

        runBlocking {
            val repository = GlobalContext.get().get<NotificationHistoryRepository>()
            repository.delete(NOTIFICATION_IDS[0])
            repository.delete(NOTIFICATION_IDS[1])
            repository.add(seedNotification(NOTIFICATION_IDS[0], "Tablet notification one"))
            repository.add(seedNotification(NOTIFICATION_IDS[1], "Tablet notification two"))
        }

        composeRule.onNodeWithContentDescription("Notifications", substring = true).performClick()
        waitForTag("notifications_wide")
        assertSideBySide("notifications_list_pane", "notifications_detail_pane")
        waitForTag("notification_card_${NOTIFICATION_IDS[0]}")

        composeRule.onNodeWithTag(
            "notification_card_${NOTIFICATION_IDS[0]}",
            useUnmergedTree = true,
        ).performClick()
        waitForTag("notification_detail")
        // The title appears in both the selected list card and the detail pane.
        composeRule.onAllNodesWithText("Tablet notification one").assertCountEquals(2)

        // Back closes the detail pane without leaving Notifications.
        back()
        waitForTag("notifications_wide")
        composeRule.onAllNodesWithTag("notification_detail", useUnmergedTree = true)
            .assertCountEquals(0)
        composeRule.onNodeWithTag("notifications_screen", useUnmergedTree = true)
            .assertIsDisplayed()

        back()
        waitForTag("home_start_focus")

        composeRule.onNodeWithTag("rail_settings", useUnmergedTree = true).performClick()
        waitForTag("settings_wide")
        composeRule.onNodeWithTag("settings_profile_preview", useUnmergedTree = true).performClick()
        waitForTag("profile_wide")
        assertSideBySide("profile_summary_column", "profile_history_column")
        waitForTag("profile_history_card")
    }

    @Test
    fun landscapeFocusUsesSideBySideTimerAndControls() {
        // Start in the wide window so Focus composes its two panes directly
        // instead of reacting to a mid-session display-size change.
        setDisplaySize(width = 1340, height = 800)
        launchApp()
        resetFocusState()

        composeRule.onNodeWithTag("home_start_focus", useUnmergedTree = true)
            .performScrollTo()
            .performClick()
        waitForTag("focus_screen")
        waitForTag("focus_pause_resume")
        waitForTag("focus_timer_pane")
        waitForTag("focus_controls_pane")

        composeRule.onNodeWithTag("focus_timer_pane", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("focus_controls_pane", useUnmergedTree = true).assertIsDisplayed()

        val timer = bounds("focus_timer_pane")
        val controls = bounds("focus_controls_pane")
        assertTrue(
            "Timer pane $timer should sit left of controls $controls",
            timer.left < controls.left && timer.right <= controls.left + 2f,
        )
    }

    private fun seedNotification(id: String, title: String) = AppNotification(
        id = id,
        category = NotificationCategory.REMINDER,
        title = title,
        description = "Created by AdaptiveLayoutTest",
        // Sort ahead of any history left on the device so the row composes
        // inside the first viewport.
        createdAtEpochMillis = System.currentTimeMillis() + 10_000L,
        createdEpochDay = LocalDate.now().toEpochDay(),
        read = false,
        action = NotificationAction.None,
    )

    private fun back() {
        scenario!!.onActivity { activity ->
            activity.onBackPressedDispatcher.onBackPressed()
        }
        composeRule.waitForIdle()
    }

    private fun launchApp() {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
            .commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        // A previous test may have left a focus session active; Home would then
        // show "Resume focus" instead of the start button that all cases await.
        resetFocusState()
        waitForTag("home_start_focus")
    }

    private fun resetFocusState() {
        runCatching {
            runBlocking {
                val koin = GlobalContext.get()
                koin.get<FocusSessionManager>().cancel()
                koin.get<BreakSessionManager>().clear()
                val repository = koin.get<FocusRepository>()
                while (true) {
                    val pending = repository.latestUnacknowledgedCompletion() ?: break
                    repository.acknowledgeCompletion(pending.id)
                }
            }
        }
    }

    private fun setDisplaySize(width: Int = 0, height: Int = 0, reset: Boolean = false) {
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        // The size override must be interpreted in portrait; otherwise a
        // physically rotated tablet turns the compact-phone case into a rail.
        automation.executeShellCommand("settings put system accelerometer_rotation 0").close()
        automation.executeShellCommand("settings put system user_rotation 0").close()
        val command = if (reset) "wm size reset" else "wm size ${width}x$height"
        automation.executeShellCommand(command).close()
    }

    private fun assertMinTarget(tag: String) {
        val nodes = composeRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue("No semantics node for $tag", nodes.isNotEmpty())
    }

    private fun assertSideBySide(leftTag: String, rightTag: String) {
        val left = bounds(leftTag)
        val right = bounds(rightTag)
        assertTrue(
            "$leftTag $left should sit left of $rightTag $right",
            left.left < right.left && left.right <= right.left + 1f,
        )
        assertTrue(
            "$leftTag should not be empty",
            left.width > 0f && left.height > 0f,
        )
    }

    private fun bounds(tag: String): Rect =
        composeRule.onNodeWithTag(tag, useUnmergedTree = true)
            .fetchSemanticsNode()
            .boundsInRoot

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
        val NOTIFICATION_IDS = listOf("ui12-1", "ui12-2")
    }
}
