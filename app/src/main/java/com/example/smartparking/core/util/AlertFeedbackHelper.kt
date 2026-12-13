package com.example.smartparking.core.util

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Triggers haptic vibration and audible alert when wrong-slot parking is detected.
 */
@Singleton
class AlertFeedbackHelper @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    fun triggerWrongParkingAlert() {
        vibrateWarningPattern()
        playAlertTone()
    }

    private fun vibrateWarningPattern() {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return

            if (!vibrator.hasVibrator()) return
            val pattern = longArrayOf(0L, 220L, 120L, 220L, 120L, 300L)
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
        }
    }

    private fun playAlertTone() {
        runCatching {
            val toneGenerator = ToneGenerator(AudioManager.STREAM_ALARM, 90)
            toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 600)
            mainHandler.postDelayed(
                { runCatching { toneGenerator.release() } },
                700L
            )
        }
    }
}
