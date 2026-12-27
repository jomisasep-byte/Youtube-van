package com.example.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.SoundCategory
import com.example.model.SoundSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure synthesized original ninja/chakra sound effects engine.
 * Generates short PCM waveforms in memory — zero copyrighted anime audio.
 */
class ShinobiSoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050

    @Volatile
    private var settings: SoundSettings = SoundSettings()

    fun updateSettings(newSettings: SoundSettings) {
        settings = newSettings
    }

    fun play(category: SoundCategory) {
        val cfg = settings
        if (!cfg.enabled || cfg.silentMode || cfg.volume <= 0.01f) return
        if (category !in cfg.enabledCategories) return

        scope.launch {
            runCatching {
                val samples = when (category) {
                    SoundCategory.CLICK -> synthClick()
                    SoundCategory.MENU -> synthMenuWhoosh()
                    SoundCategory.SEARCH -> synthSearchChidori()
                    SoundCategory.LOADING -> synthLoadingPulse()
                    SoundCategory.SUCCESS -> synthSuccessChord()
                    SoundCategory.NOTIFICATION -> synthNotificationPing()
                    SoundCategory.DASHBOARD -> synthDashboardBurst()
                }
                playPcm(samples, cfg.volume)
            }
        }
    }

    private fun synthClick(): ShortArray {
        val count = (sampleRate * 0.055).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = (1.0 - i.toDouble() / count) * (1.0 - i.toDouble() / count)
            val freq = 920.0 - 520.0 * (i.toDouble() / count)
            out[i] = (sin(2.0 * PI * freq * t) * env * 0.45 * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthMenuWhoosh(): ShortArray {
        val count = (sampleRate * 0.14).toInt()
        val out = ShortArray(count)
        var lastNoise = 0.0
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val env = sin(p * PI)
            val t = i.toDouble() / sampleRate
            val sweep = sin(2.0 * PI * (240.0 + 480.0 * p) * t) * 0.35
            val raw = Random.nextDouble(-1.0, 1.0)
            lastNoise = lastNoise * 0.72 + raw * 0.28
            out[i] = ((sweep + lastNoise * 0.30) * env * 0.45 * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthSearchChidori(): ShortArray {
        val count = (sampleRate * 0.22).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val t = i.toDouble() / sampleRate
            val env = sin(p * PI) * (1.0 - p * 0.35)
            val tone = sin(2.0 * PI * (420.0 + 880.0 * p) * t) * 0.30
            val crackle = if (i % 7 < 2) Random.nextDouble(-0.6, 0.6) else 0.0
            out[i] = ((tone + crackle * 0.25) * env * 0.42 * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthLoadingPulse(): ShortArray {
        val count = (sampleRate * 0.16).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val t = i.toDouble() / sampleRate
            val env = sin(p * PI)
            val sub = sin(2.0 * PI * 190.0 * t) * 0.4 + sin(2.0 * PI * 380.0 * t) * 0.2
            out[i] = (sub * env * 0.38 * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthSuccessChord(): ShortArray {
        val count = (sampleRate * 0.28).toInt()
        val out = ShortArray(count)
        val f1 = 523.25 // C5
        val f2 = 659.25 // E5
        val f3 = 783.99 // G5
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val t = i.toDouble() / sampleRate
            val env = (1.0 - p) * (1.0 - p * 0.3)
            val s = (sin(2.0 * PI * f1 * t) +
                (if (p > 0.12) sin(2.0 * PI * f2 * t) else 0.0) +
                (if (p > 0.24) sin(2.0 * PI * f3 * t) else 0.0)) / 3.0
            out[i] = (s * env * 0.55 * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthNotificationPing(): ShortArray {
        val count = (sampleRate * 0.15).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val t = i.toDouble() / sampleRate
            val env = (1.0 - p) * (1.0 - p)
            val s = sin(2.0 * PI * 880.0 * t) * 0.65 + sin(2.0 * PI * 1320.0 * t) * 0.35
            out[i] = (s * env * 0.45 * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthDashboardBurst(): ShortArray {
        val count = (sampleRate * 0.38).toInt()
        val out = ShortArray(count)
        var lastNoise = 0.0
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val t = i.toDouble() / sampleRate
            val env = if (p < 0.25) p / 0.25 else 1.0 - ((p - 0.25) / 0.75)
            val bass = sin(2.0 * PI * (110.0 + 180.0 * p) * t) * 0.38
            val chime = sin(2.0 * PI * (440.0 + 440.0 * p) * t) * 0.22
            lastNoise = lastNoise * 0.8 + Random.nextDouble(-1.0, 1.0) * 0.2
            out[i] = ((bass + chime + lastNoise * 0.18) * env * 0.5 * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun playPcm(samples: ShortArray, volume: Float) {
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(samples.size * 2)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.setVolume(volume.coerceIn(0f, 1f))
        track.write(samples, 0, samples.size)
        track.play()
        val sleepMs = (samples.size * 1000L / sampleRate) + 40L
        Thread.sleep(sleepMs)
        track.release()
    }
}
