package com.littlebridge.nudgey.focus

import android.os.SystemClock
import com.littlebridge.nudgey.feature.focus.session.FocusSessionClock
import java.time.LocalDate

class AndroidFocusClock : FocusSessionClock {
    override fun elapsedRealtimeMillis(): Long = SystemClock.elapsedRealtime()
    override fun epochMillis(): Long = System.currentTimeMillis()
    override fun localEpochDay(): Long = LocalDate.now().toEpochDay()
}
