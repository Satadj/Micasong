package com.micasong.core.levels

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LevelsTest {
    @Test
    fun `each island has ten levels`() {
        Island.entries.forEach { island ->
            assertEquals((1..10).toList(), Levels.forIsland(island).map { it.number })
        }
        assertEquals(40, Levels.all.size)
    }

    @Test
    fun `level ids are unique`() {
        assertEquals(Levels.all.size, Levels.all.map { it.id }.toSet().size)
    }

    @Test
    fun `difficulty grows within each island`() {
        val breath = Levels.forIsland(Island.BREATH).map { (it.exercise as Exercise.Breath).targetSeconds }
        assertEquals(breath.sorted(), breath)
        val rhythm = Levels.forIsland(Island.RHYTHM).map { (it.exercise as Exercise.Rhythm).bpm }
        assertEquals(rhythm.sorted(), rhythm)
        val tolerance = Levels.forIsland(Island.PITCH).map { (it.exercise as Exercise.Pitch).toleranceCents }
        assertEquals(tolerance.sortedDescending(), tolerance)
    }

    @Test
    fun `notes stay within a child's range`() {
        for (level in Levels.all) {
            val notes = when (val exercise = level.exercise) {
                is Exercise.Pitch -> exercise.notes
                is Exercise.Warmup -> exercise.melody
                else -> emptyList()
            }
            assertTrue(notes.all { it in 55..76 }, "${level.id} goes outside Sol3 to Mi5")
        }
    }

    @Test
    fun `rhythm rests are silent beats inside the exercise`() {
        val rhythm = Exercise.Rhythm(bpm = 100, beats = 8, rests = setOf(3, 7))
        assertEquals(listOf(0, 1, 2, 4, 5, 6), rhythm.clapBeats)
        for (level in Levels.forIsland(Island.RHYTHM)) {
            val exercise = level.exercise as Exercise.Rhythm
            assertTrue(exercise.rests.all { it in 0 until exercise.beats }, level.id)
            assertTrue(exercise.clapBeats.size >= exercise.beats / 2, level.id)
        }
    }

    @Test
    fun `first levels stay in a comfortable child range`() {
        val firstPitch = Levels.forIsland(Island.PITCH).first().exercise as Exercise.Pitch
        assertTrue(firstPitch.notes.all { it in 60..67 }, "Do4 to Sol4")
    }
}
