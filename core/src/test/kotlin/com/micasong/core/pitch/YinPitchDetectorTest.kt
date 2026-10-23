package com.micasong.core.pitch

import com.micasong.core.music.Note
import com.micasong.core.testing.Signals
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class YinPitchDetectorTest {
    private val sampleRate = 44_100
    private val bufferSize = 2048
    private val detector = YinPitchDetector(sampleRate, bufferSize)

    private fun assertWithinCents(expectedHz: Double, actual: PitchResult?, cents: Double = 10.0) {
        assertNotNull(actual, "expected a pitch near $expectedHz Hz")
        val diff = abs(Note.centsBetween(actual.frequency, expectedHz))
        assertTrue(diff <= cents, "detected ${actual.frequency} Hz, expected $expectedHz Hz ($diff cents off)")
    }

    @Test
    fun `detects pure tones across a child's singing range`() {
        for (midi in 55..84) { // Sol3 to Do6
            val hz = Note.midiToFrequency(midi)
            assertWithinCents(hz, detector.detect(Signals.sine(hz, sampleRate, bufferSize)))
        }
    }

    @Test
    fun `detects the fundamental of a tone with harmonics`() {
        for (midi in listOf(60, 64, 67, 72, 76)) {
            val hz = Note.midiToFrequency(midi)
            assertWithinCents(hz, detector.detect(Signals.voice(hz, sampleRate, bufferSize)))
        }
    }

    @Test
    fun `tolerates moderate background noise`() {
        val hz = Note.midiToFrequency(67)
        val noisy = Signals.mix(Signals.voice(hz, sampleRate, bufferSize), Signals.noise(bufferSize, 0.05))
        assertWithinCents(hz, detector.detect(noisy), cents = 20.0)
    }

    @Test
    fun `returns null for silence`() {
        assertNull(detector.detect(Signals.silence(bufferSize)))
    }

    @Test
    fun `returns null for pure noise`() {
        assertNull(detector.detect(Signals.noise(bufferSize, 0.3)))
    }
}
