package com.micasong.app.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.micasong.core.music.Note
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

/** Plays reference notes and metronome clicks synthesised on the phone. */
object TonePlayer {
    private const val SAMPLE_RATE = 44_100

    suspend fun playNote(midi: Int, millis: Int) = play(note(Note.midiToFrequency(midi), millis))

    suspend fun playMelody(melody: List<Int>, noteMillis: Int) {
        for (midi in melody) playNote(midi, noteMillis)
    }

    suspend fun click(accent: Boolean = false) = play(click(if (accent) 1600.0 else 1000.0))

    /** A soft piano-like tone: a few harmonics with a quick attack and gentle decay. */
    private fun note(hz: Double, millis: Int): ShortArray {
        val count = SAMPLE_RATE * millis / 1000
        val attack = SAMPLE_RATE * 0.01
        val release = SAMPLE_RATE * 0.05
        return ShortArray(count) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val envelope = min(1.0, i / attack) * min(1.0, (count - i) / release) * exp(-1.2 * t)
            val wave = 0.6 * sin(2 * PI * hz * t) + 0.25 * sin(4 * PI * hz * t) + 0.1 * sin(6 * PI * hz * t)
            (wave * envelope * 0.6 * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun click(hz: Double): ShortArray {
        val count = SAMPLE_RATE * 40 / 1000
        return ShortArray(count) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            (sin(2 * PI * hz * t) * exp(-t * 120) * 0.7 * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private suspend fun play(pcm: ShortArray) = withContext(Dispatchers.IO) {
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build(),
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(pcm.size * 2)
            .build()
        try {
            track.write(pcm, 0, pcm.size)
            track.play()
            delay(pcm.size * 1000L / SAMPLE_RATE + 20)
        } finally {
            track.stop()
            track.release()
        }
    }
}
