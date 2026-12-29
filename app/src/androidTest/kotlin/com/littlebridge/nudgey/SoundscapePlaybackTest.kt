package com.littlebridge.nudgey

import android.content.Context
import android.os.ParcelFileDescriptor
import android.os.Process
import android.os.SystemClock
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.littlebridge.nudgey.audio.SoundscapePlayer
import com.littlebridge.nudgey.core.domain.focus.FocusSound
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Proves the bundled Ocean loop reaches a real MediaPlayer and stops cleanly. */
@RunWith(AndroidJUnit4::class)
class SoundscapePlaybackTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun musicTickTockAndWhiteNoiseReachMediaPlayback() {
        listOf(FocusSound.MUSIC, FocusSound.EMBERS, FocusSound.TICK_TOCK, FocusSound.WHITE_NOISE).forEach { sound ->
            val player = SoundscapePlayer(context)
            try {
                player.update(sound, 0.05f)
                assertTrue(
                    "$sound resource never reached a started MediaPlayer",
                    waitUntil(5_000) { hasStartedMediaPlayer() },
                )
                player.stop()
                assertTrue(
                    "$sound MediaPlayer did not stop",
                    waitUntil(5_000) { !hasStartedMediaPlayer() },
                )
            } finally {
                player.release()
            }
        }
    }

    @Test
    fun vibrationCueDoesNotStartAudioPlayback() {
        val player = SoundscapePlayer(context)
        try {
            player.update(FocusSound.VIBRATION, 0.5f)
            SystemClock.sleep(600)
            assertTrue(
                "Vibration cue must stay haptic-only",
                !hasStartedMediaPlayer(),
            )
        } finally {
            player.release()
        }
    }

    @Test
    fun oceanSoundscapeStartsAndStopsMediaPlayback() {
        val player = SoundscapePlayer(context)
        try {
            player.update(FocusSound.OCEAN, 0.05f)
            assertTrue(
                "Ocean soundscape never reached a started MediaPlayer",
                waitUntil(5_000) { hasStartedMediaPlayer() },
            )

            player.stop()
            assertTrue(
                "Soundscape MediaPlayer did not stop",
                waitUntil(5_000) { !hasStartedMediaPlayer() },
            )
        } finally {
            player.release()
        }
    }

    private fun hasStartedMediaPlayer(): Boolean {
        val descriptor = InstrumentationRegistry.getInstrumentation()
            .uiAutomation
            .executeShellCommand("dumpsys audio")
        val dump = ParcelFileDescriptor.AutoCloseInputStream(descriptor)
            .use { it.bufferedReader().readText() }
        return dump.lineSequence().any { line ->
            line.contains("u/pid:${Process.myUid()}/") &&
                line.contains("type:android.media.MediaPlayer") &&
                line.contains("state:started") &&
                line.contains("usage=USAGE_MEDIA")
        }
    }

    private fun waitUntil(timeoutMillis: Long, condition: () -> Boolean): Boolean {
        val deadline = SystemClock.uptimeMillis() + timeoutMillis
        while (SystemClock.uptimeMillis() < deadline) {
            if (condition()) return true
            SystemClock.sleep(100)
        }
        return condition()
    }
}
