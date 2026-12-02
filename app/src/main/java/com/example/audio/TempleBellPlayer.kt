package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Zero-asset PCM synthesizer for temple Ghanti (bell) chimes.
 * Generates harmonic C6/G6 (and grand E6/C7) metallic bell overtones without bundling audio files.
 */
object TempleBellPlayer {
  private const val SAMPLE_RATE = 22050
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

  fun play(grandChime: Boolean = false) {
    scope.launch {
      runCatching {
        val durationSec = if (grandChime) 1.45 else 1.05
        val numSamples = (SAMPLE_RATE * durationSec).toInt()
        val buffer = ShortArray(numSamples)

        // C6 (1046.5 Hz) + G6 (1568 Hz) + shimmer overtone; grand adds E6 (1318.5 Hz) + C7 (2093 Hz)
        val f1 = 1046.5
        val f2 = 1568.0
        val f3 = 1318.5
        val f4 = 2093.0
        val delaySamples = (SAMPLE_RATE * 0.16).toInt()

        for (i in 0 until numSamples) {
          val t = i.toDouble() / SAMPLE_RATE
          val attack = if (t < 0.006) t / 0.006 else 1.0
          val env1 = attack * exp(-3.4 * t)
          var sample =
            env1 * (0.48 * sin(2.0 * PI * f1 * t) + 0.30 * sin(2.0 * PI * f2 * t))

          if (grandChime && i >= delaySamples) {
            val t2 = (i - delaySamples).toDouble() / SAMPLE_RATE
            val att2 = if (t2 < 0.006) t2 / 0.006 else 1.0
            val env2 = att2 * exp(-2.9 * t2)
            sample +=
              env2 * (0.40 * sin(2.0 * PI * f3 * t2) + 0.24 * sin(2.0 * PI * f4 * t2))
          }

          val clamped = (sample * 0.65).coerceIn(-1.0, 1.0)
          buffer[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
        }

        val byteCount = buffer.size * 2
        val track =
          AudioTrack.Builder()
            .setAudioAttributes(
              AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            )
            .setAudioFormat(
              AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(SAMPLE_RATE)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(byteCount)
            .build()

        track.write(buffer, 0, buffer.size)
        track.play()
        Thread.sleep((durationSec * 1000).toLong() + 120L)
        track.stop()
        track.release()
      }
    }
  }
}
