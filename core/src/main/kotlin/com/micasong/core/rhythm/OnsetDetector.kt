package com.micasong.core.rhythm

import com.micasong.core.audio.Levels

/** Finds sudden loud sounds (claps, a sharp "ta") in a recording, in milliseconds. */
class OnsetDetector(
    private val sampleRate: Int,
    private val frameSize: Int = 441,
    private val minRms: Double = 0.05,
    private val jumpRatio: Double = 3.0,
    private val refractoryMillis: Int = 120,
) {
    fun detect(samples: FloatArray): List<Double> {
        val frames = Levels.frameRms(samples, frameSize)
        val frameMillis = frameSize * 1000.0 / sampleRate
        val onsets = mutableListOf<Double>()
        var background = frames.firstOrNull() ?: return onsets
        var lastOnset = Double.NEGATIVE_INFINITY
        for ((i, level) in frames.withIndex()) {
            val time = i * frameMillis
            if (level >= minRms && level >= background * jumpRatio && time - lastOnset >= refractoryMillis) {
                onsets += time
                lastOnset = time
            }
            background = 0.8 * background + 0.2 * level
        }
        return onsets
    }
}
