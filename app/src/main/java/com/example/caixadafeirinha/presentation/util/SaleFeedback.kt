package com.example.caixadafeirinha.presentation.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log

private const val TAG = "SaleFeedback"

/** Duas batidas fortes + bipe: dá pra sentir mesmo com o celular no bolso. */
fun Context.saleFeedback() {
    val vibrator: Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

    if (vibrator == null || !vibrator.hasVibrator()) {
        Log.w(TAG, "Este aparelho não tem vibrador")
    } else {
        runCatching {
            val timings = longArrayOf(0, 90, 70, 90)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = if (vibrator.hasAmplitudeControl()) {
                    VibrationEffect.createWaveform(timings, intArrayOf(0, 255, 0, 255), -1)
                } else {
                    VibrationEffect.createWaveform(timings, -1)
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    vibrator.vibrate(
                        effect,
                        VibrationAttributes.createForUsage(VibrationAttributes.USAGE_ALARM)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(
                        effect,
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .build()
                    )
                }
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(timings, -1)
            }
        }.onFailure { Log.e(TAG, "Falha ao vibrar", it) }
    }

    runCatching {
        ToneGenerator(AudioManager.STREAM_NOTIFICATION, 70)
            .startTone(ToneGenerator.TONE_PROP_ACK, 150)
    }
}