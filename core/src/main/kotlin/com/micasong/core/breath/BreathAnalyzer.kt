package com.micasong.core.breath

import kotlin.math.sqrt

data class BreathResult(val seconds: Double, val steadiness: Double)

/**
 * Measures a sustained "sss" from per-frame loudness: how long the longest
 * sound lasted and how even its volume was.
 */
class BreathAnalyzer(
    private val frameMillis: Int,
    private val soundRms: Double = 0.02,
    maxGapMillis: Int = 150,
) {
    private val maxGapFrames = maxGapMillis / frameMillis

    fun analyze(frameRms: DoubleArray): BreathResult {
        var bestStart = -1
        var bestEnd = -1
        var start = -1
        var lastSound = -1
        for (i in frameRms.indices) {
            if (frameRms[i] < soundRms) continue
            if (start < 0 || i - lastSound - 1 > maxGapFrames) start = i
            lastSound = i
            if (lastSound - start > bestEnd - bestStart) {
                bestStart = start
                bestEnd = lastSound
            }
        }
        if (bestStart < 0) return BreathResult(0.0, 0.0)

        val seconds = (bestEnd - bestStart + 1) * frameMillis / 1000.0
        val voiced = (bestStart..bestEnd).map { frameRms[it] }.filter { it >= soundRms }
        val mean = voiced.average()
        val deviation = sqrt(voiced.sumOf { (it - mean) * (it - mean) } / voiced.size)
        val steadiness = (1 - deviation / mean).coerceIn(0.0, 1.0)
        return BreathResult(seconds, steadiness)
    }
}
