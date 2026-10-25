package com.micasong.core.breath

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BreathAnalyzerTest {
    // 20 ms frames: 50 frames per second.
    private val analyzer = BreathAnalyzer(frameMillis = 20)

    private fun frames(vararg runs: Pair<Int, Double>): DoubleArray =
        runs.flatMap { (count, level) -> List(count) { level } }.toDoubleArray()

    @Test
    fun `measures the longest sustained sound`() {
        val result = analyzer.analyze(frames(25 to 0.0, 300 to 0.1, 50 to 0.0, 100 to 0.1))
        assertEquals(6.0, result.seconds, 0.001)
    }

    @Test
    fun `short dropouts do not break the breath`() {
        val result = analyzer.analyze(frames(100 to 0.1, 5 to 0.0, 100 to 0.1))
        assertEquals(4.1, result.seconds, 0.001)
    }

    @Test
    fun `a perfectly even sound is fully steady`() {
        val result = analyzer.analyze(frames(200 to 0.1))
        assertEquals(1.0, result.steadiness, 0.001)
    }

    @Test
    fun `a wobbly sound is less steady`() {
        val wobbly = DoubleArray(200) { if (it % 2 == 0) 0.05 else 0.15 }
        val result = analyzer.analyze(wobbly)
        assertTrue(result.steadiness < 0.6, "steadiness was ${result.steadiness}")
    }

    @Test
    fun `silence gives zero`() {
        val result = analyzer.analyze(frames(100 to 0.0))
        assertEquals(0.0, result.seconds)
        assertEquals(0.0, result.steadiness)
    }
}
