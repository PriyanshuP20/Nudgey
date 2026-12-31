package com.littlebridge.nudgey.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import com.littlebridge.nudgey.R
import com.littlebridge.nudgey.core.domain.focus.FocusSound
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicInteger

/**
 * Loops the bundled focus soundscapes and fades between tracks/volumes.
 *
 * Playback uses the media stream so the device's media volume and mute state
 * still apply. All MediaPlayer work runs on the main thread; callers can use any
 * dispatcher.
 */
class SoundscapePlayer(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var player: MediaPlayer? = null
    private var currentSound: FocusSound? = null
    private var currentVolume = 0f
    private var fadeJob: Job? = null
    private val generation = AtomicInteger(0)

    fun update(sound: FocusSound, volume: Float) {
        val normalized = volume.coerceIn(0f, 1f)
        val version = generation.get()
        scope.launch {
            if (version == generation.get()) updateInternal(sound, normalized)
        }
    }

    fun stop() {
        val version = generation.get()
        scope.launch {
            if (version == generation.get()) stopInternal()
        }
    }

    /**
     * Releases the active MediaPlayer when a session ends. The scope stays
     * alive on purpose: this player is a Koin singleton and the next focus
     * session reuses it, so cancelling the scope here would silently kill
     * audio for every later session.
     */
    fun release() {
        generation.incrementAndGet()
        fadeJob?.cancel()
        player?.release()
        player = null
        currentSound = null
        currentVolume = 0f
    }

    private fun updateInternal(sound: FocusSound, volume: Float) {
        if (!sound.hasAudioTrack || volume <= 0.001f) {
            stopInternal()
            return
        }
        if (currentSound != sound || player == null) {
            switchTo(sound, volume)
        } else {
            fadeTo(volume, FADE_VOLUME_MILLIS)
        }
    }

    private fun switchTo(sound: FocusSound, volume: Float) {
        val resource = when (sound) {
            FocusSound.FOREST -> R.raw.soundscape_forest
            FocusSound.RAIN -> R.raw.soundscape_rain
            FocusSound.OCEAN -> R.raw.soundscape_ocean
            FocusSound.EMBERS -> R.raw.soundscape_embers
            FocusSound.MUSIC -> R.raw.soundscape_music
            FocusSound.TICK_TOCK -> R.raw.soundscape_tick_tock
            FocusSound.WHITE_NOISE -> R.raw.soundscape_white_noise
            FocusSound.VIBRATION, FocusSound.NONE -> return
        }
        fadeJob?.cancel()
        player?.release()
        player = null
        currentSound = null
        currentVolume = 0f
        val next = MediaPlayer.create(context, resource)
        if (next == null) {
            Log.w(TAG, "Could not open soundscape resource $resource")
            return
        }
        Log.d(TAG, "Playing $sound at $volume")
        next.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build(),
        )
        next.isLooping = true
        next.setVolume(0f, 0f)
        next.start()
        player = next
        currentSound = sound
        fadeTo(volume, FADE_TRACK_MILLIS)
    }

    private fun fadeTo(target: Float, durationMillis: Int) {
        val active = player ?: return
        fadeJob?.cancel()
        val start = currentVolume
        if (start == target) return
        val steps = (durationMillis / FADE_STEP_MILLIS).coerceAtLeast(1)
        fadeJob = scope.launch {
            repeat(steps) { index ->
                if (player !== active) return@launch
                val fraction = (index + 1).toFloat() / steps
                val volume = start + (target - start) * fraction
                active.setVolume(volume, volume)
                currentVolume = volume
                delay(FADE_STEP_MILLIS.toLong())
            }
        }
    }

    private fun stopInternal() {
        val active = player ?: return
        Log.d(TAG, "Stopping soundscape")
        val start = currentVolume
        fadeJob?.cancel()
        player = null
        currentSound = null
        currentVolume = 0f
        if (start <= 0.01f) {
            active.release()
            return
        }
        val steps = (FADE_STOP_MILLIS / FADE_STEP_MILLIS).coerceAtLeast(1)
        scope.launch {
            repeat(steps) { index ->
                val fraction = 1f - (index + 1).toFloat() / steps
                active.setVolume(start * fraction, start * fraction)
                delay(FADE_STEP_MILLIS.toLong())
            }
            active.stop()
            active.release()
        }
    }

    private companion object {
        const val TAG = "SoundscapePlayer"
        const val FADE_STEP_MILLIS = 30
        const val FADE_TRACK_MILLIS = 600
        const val FADE_VOLUME_MILLIS = 350
        const val FADE_STOP_MILLIS = 240
    }
}
