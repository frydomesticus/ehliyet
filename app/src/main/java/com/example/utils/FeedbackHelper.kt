package com.example.utils

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class FeedbackHelper(private val context: Context) {

    fun triggerAnswerFeedback(isCorrect: Boolean, vibrate: Boolean, playSound: Boolean) {
        if (vibrate) {
            vibratePattern(isCorrect)
        }
        if (playSound) {
            playTone(isCorrect)
        }
    }

    private fun vibratePattern(isCorrect: Boolean) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return

            if (!vibrator.hasVibrator()) return

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (isCorrect) {
                    vibrator.vibrate(VibrationEffect.createOneShot(32L, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    vibrator.vibrate(
                        VibrationEffect.createWaveform(longArrayOf(0L, 55L, 45L, 70L), -1)
                    )
                }
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(if (isCorrect) 32L else 120L)
            }
        } catch (_: Throwable) {
            // Safely ignore on devices/emulators without vibrator hardware
        }
    }

    private fun playTone(isCorrect: Boolean) {
        try {
            val toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 65)
            val toneType = if (isCorrect) {
                ToneGenerator.TONE_PROP_ACK
            } else {
                ToneGenerator.TONE_PROP_NACK
            }
            toneGen.startTone(toneType, if (isCorrect) 110 else 180)
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                try {
                    toneGen.release()
                } catch (_: Throwable) {
                }
            }, 300L)
        } catch (_: Throwable) {
            // Safely ignore on muted or headless audio environments
        }
    }
}
