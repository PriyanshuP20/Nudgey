package com.littlebridge.nudgey.focus

import android.content.Context
import android.os.SystemClock
import android.provider.Settings
import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.profile.CurrentDayProvider
import com.littlebridge.nudgey.feature.focus.session.FocusSessionClock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class AndroidFocusClock(
    private val context: Context? = null,
) : FocusSessionClock, CurrentDayProvider, ActivityClock {
    override fun elapsedRealtimeMillis(): Long = SystemClock.elapsedRealtime()
    override fun epochMillis(): Long = System.currentTimeMillis()
    override fun localEpochDay(): Long = LocalDate.now().toEpochDay()

    override fun bootId(): String? = context?.let { ctx ->
        runCatching {
            Settings.Global.getInt(ctx.contentResolver, Settings.Global.BOOT_COUNT, -1).toString()
        }.getOrNull()
    }

    override fun currentEpochDay(): Long = LocalDate.now().toEpochDay()
    override fun localEpochDayAt(epochMillis: Long): Long =
        Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).toLocalDate().toEpochDay()
    override fun timeZoneId(): String = ZoneId.systemDefault().id

    override fun localHourOfDay(epochMillis: Long): Int =
        Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).hour
}
