package com.micasong.core.audio

import kotlin.math.sqrt

/** Loudness helpers for raw audio buffers with samples in [-1, 1]. */
object Levels {
    fun rms(samples: FloatArray, from: Int = 0, to: Int = samples.size): Double {
        if (to <= from) return 0.0
        var sum = 0.0
        for (i in from until to) sum += samples[i] * samples[i]
        return sqrt(sum / (to - from))
    }

    /** RMS of consecutive frames of [frameSize] samples (the last partial frame is dropped). */
    fun frameRms(samples: FloatArray, frameSize: Int): DoubleArray =
        DoubleArray(samples.size / frameSize) { rms(samples, it * frameSize, (it + 1) * frameSize) }
}
