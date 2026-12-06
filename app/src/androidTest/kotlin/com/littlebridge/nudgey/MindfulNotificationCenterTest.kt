package com.littlebridge.nudgey

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.domain.notification.AppNotification
import com.littlebridge.nudgey.core.domain.notification.NotificationAction
import com.littlebridge.nudgey.core.domain.notification.NotificationCategory
import com.littlebridge.nudgey.core.domain.notification.NotificationHistoryRepository
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

/** Covers the mindful hierarchy, repeated-item expansion and the preferences route. */
@RunWith(AndroidJUnit4::class)
class MindfulNotificationCenterTest {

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
                ALL_IDS.forEach { repository.delete(it) }
            }
        }
    }

    @Test
    fun headerExposesUnreadCountSettingsAndPreferences() {
        launchApp()
        seed(SINGLE_ID, "Header coverage", createdAt = System.currentTimeMillis() + 20_000L)

        openNotifications()
        waitForTag("notifications_attention_summary")
        waitForTag("notifications_mark_all_read")
        composeRule.onNodeWithTag("notifications_mark_all_read").assertIsEnabled()

        composeRule.onNodeWithTag("notifications_settings_button").performClick()
        waitForTag("notification_preferences_screen")
        waitForTag("notification_preferences_permission")
        composeRule.onNodeWithTag("notification_preferences_screen")
            .performScrollToNode(hasTestTag("notification_preferences_preview"))
        waitForTag("notification_preferences_preview")

        composeRule.onNodeWithContentDescription("Back").performClick()
        waitForTag("notifications_screen")
    }

    @Test
    fun repeatedNotificationsCollapseAndExpandWithoutLosingItems() {
        launchApp()
        val now = System.currentTimeMillis()
        seed(CLUSTER_NEWEST_ID, "Repeated mindful pause", createdAt = now + 22_000L)
        seed(CLUSTER_OLDER_ID, "Repeated mindful pause", createdAt = now + 21_000L)

        openNotifications()
        waitForTag("notification_cluster_$CLUSTER_NEWEST_ID")
        waitForTag("notification_cluster_expand_$CLUSTER_NEWEST_ID")
        composeRule.onNodeWithTag("notification_cluster_expand_$CLUSTER_NEWEST_ID")
            .performClick()

        waitForTag("notification_card_$CLUSTER_NEWEST_ID")
        composeRule.onNodeWithTag("notifications_feed")
            .performScrollToNode(hasTestTag("notification_card_$CLUSTER_OLDER_ID"))
        waitForTag("notification_card_$CLUSTER_OLDER_ID")
        waitForTag("notification_options_$CLUSTER_NEWEST_ID")
        waitForTag("notification_options_$CLUSTER_OLDER_ID")
        composeRule.onNodeWithTag("notification_card_$CLUSTER_NEWEST_ID")
            .assertIsDisplayed()
        composeRule.onNodeWithTag("notification_card_$CLUSTER_OLDER_ID")
            .assertIsDisplayed()
    }

    private fun openNotifications() {
        composeRule.onNodeWithContentDescription("Notifications", substring = true).performClick()
        waitForTag("notifications_screen")
    }

    private fun launchApp() {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
            .commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitForTag("home_start_focus")
    }

    private fun seed(id: String, title: String, createdAt: Long) {
        runBlocking {
            val repository = GlobalContext.get().get<NotificationHistoryRepository>()
            repository.delete(id)
            repository.add(
                AppNotification(
                    id = id,
                    category = NotificationCategory.REMINDER,
                    title = title,
                    description = "You focused for 25 min. Take a short walk.",
                    createdAtEpochMillis = createdAt,
                    createdEpochDay = LocalDate.now().toEpochDay(),
                    read = false,
                    action = NotificationAction.OpenActivityLanding,
                ),
            )
        }
    }

    private fun waitForTag(tag: String, timeoutMillis: Long = 15_000) {
        composeRule.waitUntil(timeoutMillis) {
            composeRule.onAllNodesWithTag(tag, useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
    }

    private companion object {
        const val SINGLE_ID = "mindful-header"
        const val CLUSTER_NEWEST_ID = "mindful-cluster-new"
        const val CLUSTER_OLDER_ID = "mindful-cluster-old"
        val ALL_IDS = listOf(SINGLE_ID, CLUSTER_NEWEST_ID, CLUSTER_OLDER_ID)
        const val ONBOARDING_PREFS = "nudgey_onboarding"
        const val KEY_VALUE_PROPS_SEEN = "value_props_seen"
    }
}
