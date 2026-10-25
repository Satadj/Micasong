package com.micasong.core.pitch

import com.micasong.core.audio.Levels

data class PitchResult(val frequency: Double, val confidence: Double)

/**
 * Fundamental frequency estimation with the YIN algorithm
 * (de Cheveigné & Kawahara, 2002).
 */
class YinPitchDetector(
    private val sampleRate: Int,
    bufferSize: Int,
    private val threshold: Double = 0.15,
    private val silenceRms: Double = 0.01,
    minFrequency: Double = 70.0,
    maxFrequency: Double = 1500.0,
) {
    private val minTau = (sampleRate / maxFrequency).toInt().coerceAtLeast(2)
    private val maxTau = (sampleRate / minFrequency).toInt().coerceAtMost(bufferSize / 2)
    private val difference = DoubleArray(maxTau + 1)

    /** Returns the detected pitch, or null when the buffer is silent or unpitched. */
    fun detect(buffer: FloatArray): PitchResult? {
        if (Levels.rms(buffer) < silenceRms) return null
        val window = buffer.size - maxTau
        if (window <= 0) return null

        // Step 2: difference function.
        for (tau in 1..maxTau) {
            var sum = 0.0
            for (i in 0 until window) {
                val delta = buffer[i] - buffer[i + tau]
                sum += delta * delta
            }
            difference[tau] = sum
        }

        // Step 3: cumulative mean normalized difference.
        difference[0] = 1.0
        var runningSum = 0.0
        for (tau in 1..maxTau) {
            runningSum += difference[tau]
            difference[tau] = if (runningSum == 0.0) 1.0 else difference[tau] * tau / runningSum
        }

        // Step 4: first dip under the threshold, followed to its local minimum.
        var tau = minTau
        while (tau <= maxTau) {
            if (difference[tau] < threshold) {
                while (tau + 1 <= maxTau && difference[tau + 1] < difference[tau]) tau++
                break
            }
            tau++
        }
        if (tau > maxTau) return null

        // Step 5: parabolic interpolation around the minimum.
        val betterTau = if (tau in 1 until maxTau) {
            val s0 = difference[tau - 1]
            val s1 = difference[tau]
            val s2 = difference[tau + 1]
            val denominator = 2 * (2 * s1 - s2 - s0)
            if (denominator != 0.0) tau + (s2 - s0) / denominator else tau.toDouble()
        } else {
            tau.toDouble()
        }
        return PitchResult(sampleRate / betterTau, (1 - difference[tau]).coerceIn(0.0, 1.0))
    }
}
