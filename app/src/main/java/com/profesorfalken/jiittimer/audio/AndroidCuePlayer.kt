package com.profesorfalken.jiittimer.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.SoundPool
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.os.VibrationAttributes
import com.profesorfalken.jiittimer.R
import com.profesorfalken.jiittimer.timer.IntervalType
import com.profesorfalken.jiittimer.timer.WorkoutCuePlayer

/**
 * Short, low-latency cues through SoundPool. Audio focus is requested for each
 * cue and abandoned shortly afterwards, and vibration patterns differ between
 * work, rest and the final finish signal.
 */
class AndroidCuePlayer(context: Context) : WorkoutCuePlayer {
    private val appContext = context.applicationContext
    private val handler = Handler(Looper.getMainLooper())
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private val attributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
        .build()

    private val soundPool = SoundPool.Builder()
        .setMaxStreams(3)
        .setAudioAttributes(attributes)
        .build()

    private val workSound = soundPool.load(appContext, R.raw.beep_work, 1)
    private val restSound = soundPool.load(appContext, R.raw.beep_rest, 1)
    private val prepareSound = soundPool.load(appContext, R.raw.beep_prepare, 1)
    private val countSound = soundPool.load(appContext, R.raw.beep_count, 1)
    private val finishSound = soundPool.load(appContext, R.raw.beep_finish, 1)

    private val focusRequest: AudioFocusRequest? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(attributes)
                .setOnAudioFocusChangeListener { }
                .build()
        } else {
            null
        }

    private val abandonFocus = Runnable { abandonAudioFocus() }
    private val previewCallbacks = mutableListOf<Runnable>()

    @Volatile
    private var soundEnabled: Boolean = true

    @Volatile
    private var vibrationEnabled: Boolean = true

    fun setEnabled(sound: Boolean, vibration: Boolean) {
        soundEnabled = sound
        vibrationEnabled = vibration
    }

    override fun onIntervalStarted(type: IntervalType) {
        when (type) {
            IntervalType.Prepare -> play(prepareSound, longArrayOf(0, 45))
            IntervalType.Work -> play(workSound, longArrayOf(0, 80, 60, 80))
            IntervalType.Rest -> play(restSound, longArrayOf(0, 55))
            IntervalType.Cooldown -> play(restSound, longArrayOf(0, 45))
        }
    }

    override fun onCountdown(seconds: Long) {
        val rate = when (seconds) {
            3L -> 1.0f
            2L -> 1.12f
            else -> 1.25f
        }
        play(countSound, longArrayOf(0, 55), rate)
    }

    override fun onPaused() {
        play(countSound, longArrayOf(0, 35, 70, 35))
    }

    override fun onResumed() {
        play(countSound, longArrayOf(0, 35))
    }

    override fun onFinished() {
        play(finishSound, longArrayOf(0, 100, 80, 100, 80, 250))
    }

    override fun onStopped() {
        play(restSound, longArrayOf(0, 45))
    }

    /** Plays a short sequence so the user can test every cue and its vibration. */
    fun preview() {
        previewCallbacks.forEach(handler::removeCallbacks)
        previewCallbacks.clear()

        onIntervalStarted(IntervalType.Prepare)
        schedulePreview(400L) { onIntervalStarted(IntervalType.Work) }
        schedulePreview(750L) { onIntervalStarted(IntervalType.Rest) }
        schedulePreview(1_150L) { onCountdown(3) }
        schedulePreview(1_450L) { onFinished() }
    }

    private fun schedulePreview(delayMs: Long, action: () -> Unit) {
        val runnable = Runnable { action() }
        previewCallbacks += runnable
        handler.postDelayed(runnable, delayMs)
    }

    fun release() {
        previewCallbacks.forEach(handler::removeCallbacks)
        previewCallbacks.clear()
        handler.removeCallbacks(abandonFocus)
        abandonAudioFocus()
        soundPool.release()
    }

    private fun play(soundId: Int, vibration: LongArray, rate: Float = 1f) {
        if (!soundEnabled && !vibrationEnabled) return

        if (soundEnabled) {
            requestAudioFocus()
            soundPool.play(soundId, 0.9f, 0.9f, 1, 0, rate)
            handler.removeCallbacks(abandonFocus)
            handler.postDelayed(abandonFocus, FOCUS_HOLD_MS)
        }
        if (vibrationEnabled) vibrate(vibration)
    }

    private fun requestAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focusRequest?.let(audioManager::requestAudioFocus)
        } else {
            @Suppress("DEPRECATION")
            audioManager.requestAudioFocus(
                null,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK,
            )
        }
    }

    private fun abandonAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focusRequest?.let(audioManager::abandonAudioFocusRequest)
        } else {
            @Suppress("DEPRECATION")
            audioManager.abandonAudioFocus(null)
        }
    }

    private fun vibrate(pattern: LongArray) {
        val vibrator = vibrator() ?: return
        if (!vibrator.hasVibrator()) return
        if (pattern.size < 2) return

        // Cancel any previous waveform so a long cue cannot swallow the next one.
        vibrator.cancel()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val attributes = VibrationAttributes.createForUsage(VibrationAttributes.USAGE_ALARM)
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1), attributes)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Android 8-12L has no VibrationAttributes. The deprecated overload
            // still carries the usage that OEMs use to decide whether to vibrate.
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .build()
            @Suppress("DEPRECATION")
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1), audioAttributes)
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(pattern, -1)
        }
    }

    private fun vibrator(): Vibrator? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            appContext.getSystemService(VibratorManager::class.java)
                ?.defaultVibrator
                ?.let { return it }
        }
        @Suppress("DEPRECATION")
        return appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    private companion object {
        const val FOCUS_HOLD_MS = 1_500L
    }
}
