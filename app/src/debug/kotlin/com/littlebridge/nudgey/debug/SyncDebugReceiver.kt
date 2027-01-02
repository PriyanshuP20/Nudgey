package com.littlebridge.nudgey.debug

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.littlebridge.nudgey.core.auth.repository.AuthRepository
import com.littlebridge.nudgey.core.data.account.AccountLifecycleManager
import com.littlebridge.nudgey.core.data.account.ExportManager
import com.littlebridge.nudgey.core.data.sync.SyncCoordinator
import com.littlebridge.nudgey.core.data.sync.SyncStore
import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.activity.ActivityStore
import com.littlebridge.nudgey.core.domain.activity.CompletedActivitySession
import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusPreferencesRepository
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.core.domain.mission.MissionStore
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import com.littlebridge.nudgey.sync.SyncWorker
import com.littlebridge.nudgey.core.network.api.nudgey.NudgeyApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext

/**
 * Debug-only adb hook:
 *
 *   adb shell am broadcast -a com.littlebridge.nudgey.DEBUG_SYNC --es action sync
 *   adb shell am broadcast -a com.littlebridge.nudgey.DEBUG_SYNC --es action seed_focus
 *   adb shell am broadcast -a com.littlebridge.nudgey.DEBUG_SYNC --es action progress
 *   adb shell am broadcast -a com.littlebridge.nudgey.DEBUG_SYNC --es action seed_activity
 *   adb shell am broadcast -a com.littlebridge.nudgey.DEBUG_SYNC --es action seed_bulk_focus --ei count 55
 *   adb shell am broadcast -a com.littlebridge.nudgey.DEBUG_SYNC --es action sign_out
 *   adb shell am broadcast -a com.littlebridge.nudgey.DEBUG_SYNC --es action work_now
 *   adb shell am broadcast -a com.littlebridge.nudgey.DEBUG_SYNC --es action sync_off
 *   adb shell am broadcast -a com.littlebridge.nudgey.DEBUG_SYNC --es action sync_on
 *   adb shell am broadcast -a com.littlebridge.nudgey.DEBUG_SYNC --es action outbox
 *   adb shell am broadcast -a com.littlebridge.nudgey.DEBUG_SYNC --es action seed_preference
 *   adb shell am broadcast -a com.littlebridge.nudgey.DEBUG_SYNC --es action seed_preference_stale
 *   adb shell am broadcast -a com.littlebridge.nudgey.DEBUG_SYNC --es action seed_claim
 *   adb shell am broadcast -a com.littlebridge.nudgey.DEBUG_SYNC --es action export
 *   adb shell am broadcast -a com.littlebridge.nudgey.DEBUG_SYNC --es action export_status --es jobId <uuid>
 *   adb shell am broadcast -a com.littlebridge.nudgey.DEBUG_SYNC --es action device_topics
 *   adb shell am broadcast -a com.littlebridge.nudgey.DEBUG_SYNC --es action export_combined
 *   adb shell am broadcast -a com.littlebridge.nudgey.DEBUG_SYNC --es action delete_account_manager
 *   adb shell am broadcast -a com.littlebridge.nudgey.DEBUG_SYNC --es action delete_account
 *   adb shell am broadcast -a com.littlebridge.nudgey.DEBUG_SYNC --es action test_push
 *   adb shell am broadcast -a com.littlebridge.nudgey.DEBUG_SYNC --es action notification --es title "..." --es body "..."
 *   adb shell am broadcast -a com.littlebridge.nudgey.DEBUG_SYNC --es action feedback
 *   adb shell am broadcast -a com.littlebridge.nudgey.DEBUG_SYNC --es action notif_read
 *   adb shell am broadcast -a com.littlebridge.nudgey.DEBUG_SYNC --es action balance
 *
 * `seed_focus` completes a 25-minute local session and enqueues it for sync.
 * This receiver is not part of release builds.
 */
class SyncDebugReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.getStringExtra("action") ?: "sync"
        val koin = GlobalContext.get()
        when (action) {
            "sync" -> koin.get<SyncCoordinator>().requestSync()
            "sign_out" -> {
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    koin.get<AuthRepository>().signOut()
                    println("NudgeyDebug: signed out")
                }
            }
            "work_now" -> {
                WorkManager.getInstance(context).enqueue(OneTimeWorkRequestBuilder<SyncWorker>().build())
                println("NudgeyDebug: one-time sync work enqueued")
            }
            "sync_off" -> {
                koin.get<FeatureFlags>().setOverride(Feature.SYNC, false)
                println("NudgeyDebug: sync disabled")
            }
            "sync_on" -> {
                koin.get<FeatureFlags>().clearOverride(Feature.SYNC)
                koin.get<SyncCoordinator>().requestSync()
                println("NudgeyDebug: sync enabled")
            }
            "outbox" -> {
                val store = koin.get<SyncStore>()
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    println("NudgeyDebug: pending=${store.pendingCount()} cursor=${store.state(SyncStore.KEY_CURSOR)}")
                }
            }
            "seed_bulk_focus" -> {
                val count = intent.getIntExtra("count", 5).coerceIn(1, 200)
                val clock = koin.get<ActivityClock>()
                val store = koin.get<SyncStore>()
                val scheduler = koin.get<SyncCoordinator>()
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    val now = clock.epochMillis()
                    repeat(count) { index ->
                        store.enqueueFocus(
                            CompletedFocusSession(
                                id = SyncStore.randomUuid(),
                                durationMillis = 60_000L,
                                startedAtEpochMillis = now - (index + 1) * 120_000L,
                                completedAtEpochMillis = now - (index + 1) * 60_000L,
                                completedEpochDay = clock.localEpochDay(),
                            ),
                            clock.timeZoneId(),
                        )
                    }
                    println("NudgeyDebug: bulk focus queued count=$count")
                    scheduler.requestSync()
                }
            }
            "seed_activity" -> {
                val clock = koin.get<ActivityClock>()
                val now = clock.epochMillis()
                val session = CompletedActivitySession(
                    id = SyncStore.randomUuid(),
                    activityId = "stretch",
                    durationMillis = 5 * 60 * 1000L,
                    startedAtEpochMillis = now - 5 * 60 * 1000L,
                    completedAtEpochMillis = now,
                    completedEpochDay = clock.localEpochDay(),
                )
                val store = koin.get<ActivityStore>()
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    store.completeSession(session)
                    println("NudgeyDebug: activity seeded stretch")
                }
            }
            "seed_preference" -> {
                val repository = koin.get<FocusPreferencesRepository>()
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    val current = repository.load()
                    val next = current.copy(
                        dailyGoalSessions = if (current.dailyGoalSessions == 4) 5 else 4,
                    )
                    repository.save(next)
                    println("NudgeyDebug: preference saved goal=${next.dailyGoalSessions}")
                }
            }
            "seed_preference_stale" -> {
                val repository = koin.get<FocusPreferencesRepository>()
                val store = koin.get<SyncStore>()
                val clock = koin.get<ActivityClock>()
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    val current = repository.load()
                    store.enqueuePreferences(current, clock.epochMillis(), baseRowVersion = 0L)
                    koin.get<SyncCoordinator>().requestSync()
                    println("NudgeyDebug: stale preference queued base=0")
                }
            }
            "seed_claim" -> {
                val clock = koin.get<ActivityClock>()
                val store = koin.get<MissionStore>()
                val today = clock.localEpochDay()
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    store.write("mission_claim:d$today:FOCUS_25", today.toString())
                    println("NudgeyDebug: claim seeded focus_25 d$today")
                }
            }
            "export" -> {
                val api = koin.get<NudgeyApi>()
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    runCatching { api.export() }
                        .onSuccess { println("NudgeyDebug: export $it") }
                        .onFailure { println("NudgeyDebug: export failed $it") }
                }
            }
            "export_status" -> {
                val api = koin.get<NudgeyApi>()
                val jobId = intent.getStringExtra("jobId")
                if (jobId == null) {
                    println("NudgeyDebug: export_status requires --es jobId")
                } else {
                    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                        runCatching { api.exportStatus(jobId) }
                            .onSuccess { println("NudgeyDebug: export status $it") }
                            .onFailure { println("NudgeyDebug: export status failed $it") }
                    }
                }
            }
            "device_topics" -> {
                val api = koin.get<NudgeyApi>()
                val store = koin.get<SyncStore>()
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    val clientId = store.state(SyncStore.KEY_CLIENT_ID)
                    if (clientId == null) {
                        println("NudgeyDebug: no client id registered")
                    } else {
                        runCatching {
                            api.patchDevice(
                                clientId,
                                com.littlebridge.nudgey.core.network.api.nudgey.DevicePatchDto(
                                    topics = listOf("announcements", "reminders"),
                                ),
                            )
                        }.onSuccess { println("NudgeyDebug: device topics $it") }
                            .onFailure { println("NudgeyDebug: device topics failed $it") }
                    }
                }
            }
            "export_combined" -> {
                val manager = koin.get<ExportManager>()
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    runCatching { manager.combinedExport() }
                        .onSuccess { println("NudgeyDebug: combined export bytes=${it.length}") }
                        .onFailure { println("NudgeyDebug: combined export failed $it") }
                }
            }
            "delete_account_manager" -> {
                val manager = koin.get<AccountLifecycleManager>()
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    manager.deleteAccount("account lifecycle manager test")
                        .onSuccess { println("NudgeyDebug: account deleted via manager") }
                        .onFailure { println("NudgeyDebug: account manager delete failed $it") }
                }
            }
            "delete_account" -> {
                val api = koin.get<NudgeyApi>()
                val coordinator = koin.get<SyncCoordinator>()
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    runCatching { api.deleteAccount("automated lifecycle test") }
                        .onSuccess { result ->
                            println("NudgeyDebug: deletion job ${result.jobId}")
                            repeat(30) {
                                val status = runCatching { api.deletionStatus(result.jobId, result.statusToken) }.getOrNull()
                                println("NudgeyDebug: deletion status ${status?.status}")
                                if (status?.status == "done" || status?.status == "failed") {
                                    coordinator.requestSync()
                                    return@launch
                                }
                                delay(2_000)
                            }
                        }
                        .onFailure { println("NudgeyDebug: delete failed $it") }
                }
            }
            "notification" -> {
                val service = koin.get<com.littlebridge.nudgey.core.notification.NotificationService>()
                service.notify(
                    9001,
                    intent.getStringExtra("title") ?: "Nudgey",
                    intent.getStringExtra("body") ?: "A small ocean pause is waiting.",
                    intent.getStringExtra("deepLink"),
                )
            }
            "test_push" -> {
                val api = koin.get<NudgeyApi>()
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    runCatching { api.sendTestNotification() }
                        .onSuccess { println("NudgeyDebug: test push $it") }
                        .onFailure { println("NudgeyDebug: test push failed $it") }
                }
            }
            "feedback" -> {
                val api = koin.get<NudgeyApi>()
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    runCatching { api.feedback("Automated integration test", "OTHER", false) }
                        .onSuccess { println("NudgeyDebug: feedback $it") }
                        .onFailure { println("NudgeyDebug: feedback failed $it") }
                }
            }
            "notif_read" -> {
                val api = koin.get<NudgeyApi>()
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    val (page, _) = api.notifications()
                    val id = page.items.firstOrNull()?.id
                    if (id == null) {
                        println("NudgeyDebug: no notifications to mark read")
                    } else {
                        runCatching { api.markNotificationRead(id) }
                            .onSuccess { println("NudgeyDebug: notification $id readAt=$it") }
                            .onFailure { println("NudgeyDebug: notification read failed $it") }
                    }
                }
            }
            "balance" -> {
                val api = koin.get<NudgeyApi>()
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    runCatching { api.balance() }
                        .onSuccess { println("NudgeyDebug: balance $it") }
                        .onFailure { println("NudgeyDebug: balance failed $it") }
                }
            }
            "progress" -> {
                val clock = koin.get<ActivityClock>()
                val api = koin.get<NudgeyApi>()
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    runCatching { api.progress(clock.timeZoneId()) }
                        .onSuccess { println("NudgeyDebug: progress $it") }
                        .onFailure { println("NudgeyDebug: progress failed $it") }
                }
            }
            "seed_focus" -> {
                val clock = koin.get<ActivityClock>()
                val now = clock.epochMillis()
                val session = CompletedFocusSession(
                    id = SyncStore.randomUuid(),
                    durationMillis = 25 * 60 * 1000L,
                    startedAtEpochMillis = now - 25 * 60 * 1000L,
                    completedAtEpochMillis = now,
                    completedEpochDay = clock.localEpochDay(),
                )
                val repository = koin.get<FocusRepository>()
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    repository.completeSession(session)
                }
            }
        }
    }
}
