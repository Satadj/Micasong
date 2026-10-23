package com.micasong.core.scoring

import com.micasong.core.breath.BreathResult
import com.micasong.core.music.Note
import com.micasong.core.rhythm.RhythmResult
import kotlin.test.Test
import kotlin.test.assertEquals

class StarsTest {
    @Test
    fun `score thresholds map to stars`() {
        assertEquals(3, Stars.fromScore(0.9))
        assertEquals(2, Stars.fromScore(0.7))
        assertEquals(1, Stars.fromScore(0.5))
        assertEquals(0, Stars.fromScore(0.2))
    }

    @Test
    fun `breath reaching the target steadily earns three stars`() {
        assertEquals(3, Stars.breath(BreathResult(seconds = 8.0, steadiness = 0.9), targetSeconds = 8.0))
        assertEquals(1, Stars.breath(BreathResult(seconds = 4.0, steadiness = 0.9), targetSeconds = 8.0))
        assertEquals(0, Stars.breath(BreathResult(seconds = 1.0, steadiness = 0.5), targetSeconds = 8.0))
    }

    @Test
    fun `in tune fraction counts frames within tolerance and unvoiced frames as misses`() {
        val target = Note.midiToFrequency(60)
        val slightlySharp = target * Math.pow(2.0, 30 / 1200.0)
        val wayOff = Note.midiToFrequency(62)
        val frames = listOf(target, slightlySharp, wayOff, null)
        assertEquals(0.5, Stars.inTuneFraction(frames, target, toleranceCents = 50.0), 1e-9)
    }

    @Test
    fun `in tune fraction of nothing is zero`() {
        assertEquals(0.0, Stars.inTuneFraction(emptyList(), 440.0, 50.0))
    }

    @Test
    fun `rhythm rewards hits and punishes extras and sloppy timing`() {
        assertEquals(3, Stars.rhythm(RhythmResult(hits = 8, misses = 0, extras = 0, meanOffsetMs = 40.0)))
        assertEquals(2, Stars.rhythm(RhythmResult(hits = 8, misses = 0, extras = 0, meanOffsetMs = 150.0)))
        assertEquals(1, Stars.rhythm(RhythmResult(hits = 4, misses = 4, extras = 0, meanOffsetMs = 40.0)))
        assertEquals(0, Stars.rhythm(RhythmResult(hits = 0, misses = 8, extras = 3, meanOffsetMs = 0.0)))
    }
}
