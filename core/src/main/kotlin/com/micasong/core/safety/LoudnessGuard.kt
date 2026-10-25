package com.micasong.core.safety

/** Flags sustained shouting so the guide can ask the child to sing more softly. */
class LoudnessGuard(frameMillis: Int, private val loudRms: Double = 0.5, holdMillis: Int = 2000) {
    private val framesNeeded = (holdMillis / frameMillis).coerceAtLeast(1)
    private var loudFrames = 0

    /** Feeds one frame's loudness; returns true while the child has been too loud for too long. */
    fun push(rms: Double): Boolean {
        loudFrames = if (rms >= loudRms) loudFrames + 1 else 0
        return loudFrames >= framesNeeded
    }
}
