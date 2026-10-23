package com.micasong.core.rhythm

import kotlin.math.abs

data class RhythmResult(val hits: Int, val misses: Int, val extras: Int, val meanOffsetMs: Double)

/** Matches claps to beats: each beat takes the closest unused clap within the window. */
object RhythmScorer {
    fun score(onsetsMs: List<Double>, beatsMs: List<Double>, windowMs: Double = 200.0): RhythmResult {
        val used = BooleanArray(onsetsMs.size)
        val offsets = mutableListOf<Double>()
        for (beat in beatsMs) {
            val match = onsetsMs.indices
                .filter { !used[it] && abs(onsetsMs[it] - beat) <= windowMs }
                .minByOrNull { abs(onsetsMs[it] - beat) }
                ?: continue
            used[match] = true
            offsets += abs(onsetsMs[match] - beat)
        }
        return RhythmResult(
            hits = offsets.size,
            misses = beatsMs.size - offsets.size,
            extras = used.count { !it },
            meanOffsetMs = if (offsets.isEmpty()) 0.0 else offsets.average(),
        )
    }
}
