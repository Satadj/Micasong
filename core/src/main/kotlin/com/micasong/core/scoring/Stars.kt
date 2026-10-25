package com.micasong.core.scoring

import com.micasong.core.breath.BreathResult
import com.micasong.core.music.Note
import com.micasong.core.rhythm.RhythmResult
import kotlin.math.abs

/** Turns each exercise's measurement into a 0..1 score and then into 0..3 stars. */
object Stars {
    fun fromScore(score: Double): Int = when {
        score >= 0.85 -> 3
        score >= 0.65 -> 2
        score >= 0.4 -> 1
        else -> 0
    }

    fun breath(result: BreathResult, targetSeconds: Double): Int {
        val reach = (result.seconds / targetSeconds).coerceAtMost(1.0)
        return fromScore(0.75 * reach + 0.25 * result.steadiness * reach)
    }

    /** Share of frames sung within [toleranceCents] of the target; null frames (no voice) count as misses. */
    fun inTuneFraction(frames: List<Double?>, targetHz: Double, toleranceCents: Double): Double {
        if (frames.isEmpty()) return 0.0
        return frames.count { it != null && abs(Note.centsBetween(it, targetHz)) <= toleranceCents }.toDouble() / frames.size
    }

    fun pitch(inTuneFraction: Double): Int = fromScore(inTuneFraction / 0.8)

    fun rhythm(result: RhythmResult): Int {
        val beats = result.hits + result.misses
        if (beats == 0) return 0
        val accuracy = result.hits.toDouble() / (beats + result.extras)
        val timing = when {
            result.meanOffsetMs <= 60 -> 1.0
            result.meanOffsetMs <= 120 -> 0.85
            else -> 0.7
        }
        return fromScore(accuracy * timing)
    }
}
