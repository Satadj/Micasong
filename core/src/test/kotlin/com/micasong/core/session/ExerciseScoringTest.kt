package com.micasong.core.session

import com.micasong.core.music.Note
import kotlin.test.Test
import kotlin.test.assertEquals

class ExerciseScoringTest {
    private val c4 = Note.midiToFrequency(60)
    private val d4 = Note.midiToFrequency(62)

    @Test
    fun `pitch note score starts when the child starts singing`() {
        val frames = listOf(null, null, c4, c4, c4, d4, null, c4)
        // Starts at index 2 and looks at the next 4 frames: c4, c4, c4, d4.
        assertEquals(0.75, ExerciseScoring.pitchNote(frames, targetMidi = 60, toleranceCents = 50.0, holdFrames = 4), 1e-9)
    }

    @Test
    fun `pitch note score is zero when the child never sings`() {
        assertEquals(0.0, ExerciseScoring.pitchNote(listOf(null, null), 60, 50.0, 4))
    }

    @Test
    fun `warmup follows the melody over time`() {
        val melody = listOf(60, 62)
        val frames = listOf(
            0.0 to c4, 250.0 to c4, // first note, in tune
            500.0 to c4, 750.0 to d4, // second note: one miss, one hit
            1000.0 to d4, // after the melody: ignored
        )
        assertEquals(0.75, ExerciseScoring.warmup(frames, melody, noteMillis = 500, toleranceCents = 100.0), 1e-9)
    }
}
