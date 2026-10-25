package com.micasong.core.rhythm

import com.micasong.core.testing.Signals
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RhythmTest {
    private val sampleRate = 44_100

    /** Short noise bursts (claps) at the given times, in a quiet room. */
    private fun claps(durationMs: Int, atMs: List<Int>): FloatArray {
        val samples = Signals.noise(sampleRate * durationMs / 1000, 0.005, seed = 7)
        val clapLength = sampleRate * 30 / 1000
        for ((index, ms) in atMs.withIndex()) {
            val start = sampleRate * ms / 1000
            Signals.noise(clapLength, 0.8, seed = index).copyInto(samples, start)
        }
        return samples
    }

    @Test
    fun `finds each clap within one frame`() {
        val times = listOf(500, 1000, 1500, 2000)
        val onsets = OnsetDetector(sampleRate).detect(claps(2500, times))
        assertEquals(times.size, onsets.size, "onsets: $onsets")
        onsets.zip(times).forEach { (found, expected) ->
            assertTrue(kotlin.math.abs(found - expected) <= 25, "found $found, expected $expected")
        }
    }

    @Test
    fun `ignores a quiet room`() {
        assertEquals(emptyList(), OnsetDetector(sampleRate).detect(claps(2000, emptyList())))
    }

    @Test
    fun `scores hits, misses and extra claps against the beat`() {
        val beats = listOf(0.0, 500.0, 1000.0, 1500.0)
        val result = RhythmScorer.score(onsetsMs = listOf(20.0, 460.0, 1300.0, 1510.0), beatsMs = beats)
        assertEquals(3, result.hits)
        assertEquals(1, result.misses)
        assertEquals(1, result.extras)
        assertEquals((20.0 + 40.0 + 10.0) / 3, result.meanOffsetMs, 1e-9)
    }

    @Test
    fun `each clap counts for at most one beat`() {
        val result = RhythmScorer.score(onsetsMs = listOf(250.0), beatsMs = listOf(100.0, 400.0))
        assertEquals(1, result.hits)
        assertEquals(1, result.misses)
    }
}
