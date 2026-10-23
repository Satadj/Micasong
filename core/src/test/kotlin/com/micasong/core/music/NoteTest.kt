package com.micasong.core.music

import kotlin.test.Test
import kotlin.test.assertEquals

class NoteTest {
    @Test
    fun `A4 is 440 Hz and MIDI 69`() {
        assertEquals(69.0, Note.frequencyToMidi(440.0), 1e-9)
        assertEquals(440.0, Note.midiToFrequency(69), 1e-9)
    }

    @Test
    fun `middle C is about 261_63 Hz`() {
        assertEquals(261.63, Note.midiToFrequency(60), 0.01)
    }

    @Test
    fun `note names use Spanish solfege with octave`() {
        assertEquals("Do4", Note.name(60))
        assertEquals("La4", Note.name(69))
        assertEquals("Fa#3", Note.name(54))
        assertEquals("Sol5", Note.name(79))
    }

    @Test
    fun `cents measure distance from a target`() {
        assertEquals(0.0, Note.centsBetween(440.0, 440.0), 1e-9)
        assertEquals(1200.0, Note.centsBetween(880.0, 440.0), 1e-9)
        assertEquals(-100.0, Note.centsBetween(Note.midiToFrequency(68), 440.0), 1e-9)
    }

    @Test
    fun `nearest midi rounds to the closest semitone`() {
        assertEquals(69, Note.nearestMidi(445.0))
        assertEquals(70, Note.nearestMidi(460.0))
    }
}
