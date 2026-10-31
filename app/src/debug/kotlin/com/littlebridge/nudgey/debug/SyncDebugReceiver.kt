package com.littlebridge.nudgey.debug

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.littlebridge.nudgey.core.data.sync.SyncCoordinator
import com.littlebridge.nudgey.core.data.sync.SyncStore
import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusPreferencesRepository
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.core.domain.mission.MissionStore
import com.littlebridge.nudgey.core.network.api.nudgey.NudgeyApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext

/**
 * Debug-only adb hook:
 *
 *   adb shell am broadcast -a com.littlebridge.nudgey.DEBUG_SYNC --es action sync
 *   adb shell am broadcast -a com.littlebridge.nudgey.DEBUG_SYNC --es action seed_focus
 *   adb shell am broadcast -a com.littlebridge.nudgey.DEBUG_SYNC --es action progress
 *   adb shell am broadcast -a com.littlebridge.nudgey.DEBUG_SYNC --es action seed_preference
 *   adb shell am broadcast -a com.littlebridge.nudgey.DEBUG_SYNC --es action seed_claim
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
            "seed_claim" -> {
                val clock = koin.get<ActivityClock>()
                val store = koin.get<MissionStore>()
                val today = clock.localEpochDay()
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    store.write("mission_claim:d$today:FOCUS_25", today.toString())
                    println("NudgeyDebug: claim seeded focus_25 d$today")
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
