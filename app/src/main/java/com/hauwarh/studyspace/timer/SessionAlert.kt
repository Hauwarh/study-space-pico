package com.hauwarh.studyspace.timer

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.VibratorManager

/** Plays a short beep and vibration when a timer session ends. Failures are ignored (e.g. no vibrator). */
object SessionAlert {
    fun play(context: Context) {
        runCatching {
            val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 90)
            tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 700)
            Handler(Looper.getMainLooper()).postDelayed({ tone.release() }, 1_000)
        }
        runCatching {
            val vibrator = context.getSystemService(VibratorManager::class.java)?.defaultVibrator
            if (vibrator != null && vibrator.hasVibrator()) {
                vibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 300, 150, 300), -1))
            }
        }
    }
}
