package com.micasong.core.session

import com.micasong.core.music.Note
import com.micasong.core.scoring.Stars

/** Scores the raw pitch frames captured while a child sings an exercise. */
object ExerciseScoring {
    /**
     * In-tune share of [holdFrames] frames, counted from the first frame with a voice.
     * Waiting before singing is not penalised; stopping early is.
     */
    fun pitchNote(frames: List<Double?>, targetMidi: Int, toleranceCents: Double, holdFrames: Int): Double {
        val start = frames.indexOfFirst { it != null }
        if (start < 0) return 0.0
        val sung = frames.drop(start).take(holdFrames)
        val padded = sung + List(holdFrames - sung.size) { null }
        return Stars.inTuneFraction(padded, Note.midiToFrequency(targetMidi), toleranceCents)
    }

    /** In-tune share of frames (time in ms from the start of the melody, detected Hz) against the melody note at that time. */
    fun warmup(frames: List<Pair<Double, Double?>>, melody: List<Int>, noteMillis: Int, toleranceCents: Double): Double {
        val scored = frames.mapNotNull { (time, hz) ->
            val step = (time / noteMillis).toInt()
            if (step !in melody.indices) return@mapNotNull null
            hz != null && Stars.inTuneFraction(listOf(hz), Note.midiToFrequency(melody[step]), toleranceCents) == 1.0
        }
        return if (scored.isEmpty()) 0.0 else scored.count { it }.toDouble() / scored.size
    }
}
