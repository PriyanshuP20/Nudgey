package com.littlebridge.nudgey

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.domain.notification.AppNotification
import com.littlebridge.nudgey.core.domain.notification.NotificationAction
import com.littlebridge.nudgey.core.domain.notification.NotificationCategory
import com.littlebridge.nudgey.core.domain.notification.NotificationHistoryRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

/**
 * Clear-all is intentionally reversible instead of modal: clearing immediately
 * shows an undo snackbar, and undo restores the exact history snapshot.
 */
@RunWith(AndroidJUnit4::class)
class NotificationFeedbackTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var scenario: ActivityScenario<MainActivity>? = null

    @After
    fun tearDown() {
        scenario?.close()
        scenario = null
        runCatching {
            runBlocking {
                val repository = GlobalContext.get().get<NotificationHistoryRepository>()
                (SEEDED_IDS + SINGLE_ID + SWIPE_READ_ID + SWIPE_DELETE_ID).forEach {
                    repository.delete(it)
                }
            }
        }
    }

    @Test
    fun clearAllShowsUndoAndRestoresTheHistory() {
        launchApp()
        val repository = GlobalContext.get().get<NotificationHistoryRepository>()
        runBlocking {
            repository.delete("undo-1")
            repository.delete("undo-2")
            repository.add(seed("undo-1", "Undo coverage one"))
            repository.add(seed("undo-2", "Undo coverage two"))
        }

        composeRule.onNodeWithContentDescription("Notifications", substring = true).performClick()
        waitForTag("notifications_screen")
        composeRule.onNodeWithTag("notifications_overflow").performClick()
        waitForTag("notifications_clear_all")
        composeRule.onNodeWithTag("notifications_clear_all").performClick()

        composeRule.waitUntil(15_000) {
            composeRule.onAllNodesWithText("Undo").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Undo").performClick()

        // Earlier tests may add notifications, so the restored rows can sit
        // below the LazyColumn viewport. Verify the complete restore through
        // the repository rather than relying on the composed rows.
        composeRule.waitUntil(15_000) {
            runBlocking {
                repository.observeAll().first().map { it.id }.containsAll(SEEDED_IDS)
            }
        }
        val restoredIds = runBlocking {
            repository.observeAll().first().map { it.id }.toSet()
        }
        assertTrue(restoredIds.containsAll(SEEDED_IDS))
    }


    @Test
    fun singleDeleteShowsUndoAndRestoresTheNotification() {
        launchApp()
        val repository = GlobalContext.get().get<NotificationHistoryRepository>()
        runBlocking {
            repository.delete(SINGLE_ID)
            repository.add(seedVisible(SINGLE_ID, "Single undo coverage"))
        }

        composeRule.onNodeWithContentDescription("Notifications", substring = true).performClick()
        waitForTag("notifications_screen")
        waitForTag("notification_options_$SINGLE_ID")
        composeRule.onNodeWithTag("notification_options_$SINGLE_ID", useUnmergedTree = true)
            .performClick()
        composeRule.onNodeWithText("Delete").performClick()

        composeRule.waitUntil(15_000) {
            composeRule.onAllNodesWithText("Notification deleted")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Undo").performClick()

        composeRule.waitUntil(15_000) {
            runBlocking {
                repository.observeAll().first().any { it.id == SINGLE_ID && !it.read }
            }
        }
    }


    @Test
    fun swipeRightTogglesReadWithoutRemovingTheRow() {
        launchApp()
        val repository = GlobalContext.get().get<NotificationHistoryRepository>()
        runBlocking {
            repository.delete(SWIPE_READ_ID)
            repository.add(seedVisible(SWIPE_READ_ID, "Swipe read coverage"))
        }

        composeRule.onNodeWithContentDescription("Notifications", substring = true).performClick()
        waitForTag("notification_card_$SWIPE_READ_ID")
        composeRule.onNodeWithTag("notification_card_$SWIPE_READ_ID", useUnmergedTree = true)
            .performTouchInput { swipeRight() }

        composeRule.waitUntil(15_000) {
            runBlocking {
                repository.observeAll().first().any { it.id == SWIPE_READ_ID && it.read }
            }
        }
    }

    @Test
    fun swipeLeftDeletesAndUndoRestoresTheRow() {
        launchApp()
        val repository = GlobalContext.get().get<NotificationHistoryRepository>()
        runBlocking {
            repository.delete(SWIPE_DELETE_ID)
            repository.add(seedVisible(SWIPE_DELETE_ID, "Swipe delete coverage"))
        }

        composeRule.onNodeWithContentDescription("Notifications", substring = true).performClick()
        waitForTag("notification_card_$SWIPE_DELETE_ID")
        composeRule.onNodeWithTag("notification_card_$SWIPE_DELETE_ID", useUnmergedTree = true)
            .performTouchInput { swipeLeft() }

        composeRule.waitUntil(15_000) {
            composeRule.onAllNodesWithText("Notification deleted")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Undo").performClick()

        composeRule.waitUntil(15_000) {
            runBlocking {
                repository.observeAll().first().any { it.id == SWIPE_DELETE_ID && !it.read }
            }
        }
    }

    private fun launchApp() {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
            .commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitForTag("home_start_focus")
    }

    private fun seedVisible(id: String, title: String) = AppNotification(
        id = id,
        category = NotificationCategory.REMINDER,
        title = title,
        description = "Created by NotificationFeedbackTest",
        createdAtEpochMillis = System.currentTimeMillis() + 10_000L,
        createdEpochDay = LocalDate.now().toEpochDay(),
        read = false,
        action = NotificationAction.None,
    )

    private fun seed(id: String, title: String) = AppNotification(
        id = id,
        category = NotificationCategory.REMINDER,
        title = title,
        description = "Created by NotificationFeedbackTest",
        createdAtEpochMillis = 1_793_000_000_000L,
        createdEpochDay = 20_755,
        read = false,
        action = NotificationAction.None,
    )

    private fun waitForTag(tag: String, timeoutMillis: Long = 15_000) {
        composeRule.waitUntil(timeoutMillis) {
            composeRule.onAllNodesWithTag(tag, useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
    }

    private companion object {
        val SEEDED_IDS = listOf("undo-1", "undo-2")
        const val SINGLE_ID = "undo-single"
        const val SWIPE_READ_ID = "swipe-read"
        const val SWIPE_DELETE_ID = "swipe-delete"
        const val ONBOARDING_PREFS = "nudgey_onboarding"
        const val KEY_VALUE_PROPS_SEEN = "value_props_seen"
    }
}
