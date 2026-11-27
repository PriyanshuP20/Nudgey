package com.littlebridge.nudgey

import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.appgate.AppGateOverlayActivity
import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.appgate.AppGateEvent
import com.littlebridge.nudgey.core.domain.appgate.AppGateEventType
import com.littlebridge.nudgey.core.domain.appgate.AppGateRepository
import com.littlebridge.nudgey.core.domain.appgate.AppLimitMode
import com.littlebridge.nudgey.core.domain.appgate.AppLimitRule
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

@RunWith(AndroidJUnit4::class)
class AppGateOverlayTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var scenario: ActivityScenario<AppGateOverlayActivity>? = null
    private val createdPackages = mutableSetOf<String>()

    @After
    fun tearDown() {
        scenario?.close()
        scenario = null
        runBlocking {
            createdPackages.forEach { packageName ->
                runCatching {
                    GlobalContext.get().get<AppGateRepository>().delete(packageName)
                }
            }
        }
        createdPackages.clear()
    }

    @Test
    fun nudgeOverlayOffersContinueAndSnooze() {
        val packageName = newPackage()
        seed(packageName)
        launch("NUDGE", packageName)
        waitForOverlay()
        composeRule.onNodeWithTag("app_gate_primary").assertIsDisplayed()
        composeRule.onNodeWithTag("app_gate_snooze").assertIsDisplayed()
        composeRule.onNodeWithTag("app_gate_continue").assertIsDisplayed()
    }

    @Test
    fun hardGateOverlayHasNoContinue() {
        val packageName = newPackage()
        seed(packageName, mode = AppLimitMode.PREVENT)
        launch("HARD_GATE", packageName)
        waitForOverlay()
        composeRule.onNodeWithTag("app_gate_primary").assertIsDisplayed()
        composeRule.onNodeWithTag("app_gate_snooze").assertIsDisplayed()
        composeRule.onNodeWithTag("app_gate_continue").assertDoesNotExist()
    }

    @Test
    fun dailySnoozeCapReplacesTheSnoozeAction() {
        val packageName = newPackage()
        seed(packageName, mode = AppLimitMode.NUDGE)
        val today = GlobalContext.get().get<ActivityClock>().localEpochDay()
        runBlocking {
            repeat(AppLimitRule.MAX_SNOOZES_PER_DAY) {
                GlobalContext.get().get<AppGateRepository>().recordEvent(
                    AppGateEvent(
                        packageName = packageName,
                        type = AppGateEventType.SNOOZED,
                        timestampEpochMillis = System.currentTimeMillis(),
                        epochDay = today,
                    ),
                )
            }
        }
        launch("NUDGE", packageName)
        waitForOverlay()
        composeRule.onNodeWithTag("app_gate_snooze").assertDoesNotExist()
        composeRule.onNodeWithTag("app_gate_no_snoozes").assertIsDisplayed()
    }

    @Test
    fun snoozePersistsUntilTheNextOpen() {
        val packageName = newPackage()
        seed(packageName)
        launch("NUDGE", packageName)
        waitForOverlay()
        composeRule.onNodeWithTag("app_gate_snooze").performClick()
        composeRule.waitUntil(10_000) {
            runBlocking {
                (GlobalContext.get().get<AppGateRepository>()
                    .rule(packageName)?.snoozeUntilEpochMillis ?: 0L) > System.currentTimeMillis()
            }
        }
        assertTrue(
            runBlocking {
                (GlobalContext.get().get<AppGateRepository>()
                    .rule(packageName)?.snoozeUntilEpochMillis ?: 0L) > System.currentTimeMillis()
            },
        )
    }

    private fun seed(
        packageName: String,
        mode: AppLimitMode = AppLimitMode.NUDGE,
    ) {
        createdPackages += packageName
        val koin = GlobalContext.get()
        koin.get<FeatureFlags>().setOverride(Feature.APP_GATE, true)
        runBlocking {
            koin.get<AppGateRepository>().upsert(
                AppLimitRule(
                    id = packageName,
                    packageName = packageName,
                    appLabel = "Chrome",
                    mode = mode,
                    dailyLimitMinutes = 30,
                    createdAtEpochMillis = 1L,
                ),
            )
        }
    }

    private fun launch(kind: String, packageName: String) {
        val intent = Intent(context, AppGateOverlayActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra(AppGateOverlayActivity.EXTRA_PACKAGE, packageName)
            putExtra(AppGateOverlayActivity.EXTRA_LABEL, "Chrome")
            putExtra(AppGateOverlayActivity.EXTRA_KIND, kind)
            putExtra(AppGateOverlayActivity.EXTRA_USAGE_MINUTES, 31)
            putExtra(AppGateOverlayActivity.EXTRA_LIMIT_MINUTES, 30)
        }
        scenario = ActivityScenario.launch(intent)
    }

    private fun waitForOverlay() {
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("app_gate_overlay").fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun newPackage(): String =
        "com.littlebridge.nudgey.overlay.${System.nanoTime()}"
}
