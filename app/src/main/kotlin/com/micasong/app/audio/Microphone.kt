package com.micasong.app.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import com.micasong.core.audio.Levels
import com.micasong.core.pitch.YinPitchDetector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive

/** One analysed slice of microphone audio. Nothing is ever recorded to disk. */
class Frame(val timeMillis: Double, val rms: Double, val pitchHz: Double?, val samples: FloatArray)

object Microphone {
    const val SAMPLE_RATE = 44_100
    const val CHUNK = 1024
    const val FRAME_MILLIS = CHUNK * 1000 / SAMPLE_RATE
    private const val WINDOW = 2048

    /** Raw 16-bit microphone audio converted to floats in [-1, 1], one [CHUNK] at a time. */
    @SuppressLint("MissingPermission")
    private fun chunks(): Flow<FloatArray> = flow {
        val minBuffer = AudioRecord.getMinBufferSize(
            SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT,
        )
        // VOICE_RECOGNITION avoids automatic gain control, so loudness readings stay honest.
        val record = AudioRecord(
            MediaRecorder.AudioSource.VOICE_RECOGNITION,
            SAMPLE_RATE,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            maxOf(minBuffer, CHUNK * 8),
        )
        val shorts = ShortArray(CHUNK)
        try {
            record.startRecording()
            while (currentCoroutineContext().isActive) {
                var read = 0
                while (read < CHUNK) {
                    val n = record.read(shorts, read, CHUNK - read)
                    if (n <= 0) break
                    read += n
                }
                emit(FloatArray(CHUNK) { shorts[it] / 32768f })
            }
        } finally {
            if (record.state == AudioRecord.STATE_INITIALIZED) record.stop()
            record.release()
        }
    }.flowOn(Dispatchers.IO)

    /** Microphone frames with loudness and detected pitch, timed from the start of listening. */
    fun frames(): Flow<Frame> = flow {
        val detector = YinPitchDetector(SAMPLE_RATE, WINDOW)
        val window = FloatArray(WINDOW)
        var samplesSeen = 0L
        chunks().collect { chunk ->
            System.arraycopy(window, chunk.size, window, 0, WINDOW - chunk.size)
            chunk.copyInto(window, WINDOW - chunk.size)
            samplesSeen += chunk.size
            val time = samplesSeen * 1000.0 / SAMPLE_RATE
            emit(Frame(time, Levels.rms(chunk), detector.detect(window)?.frequency, chunk))
        }
    }.flowOn(Dispatchers.Default)
}
