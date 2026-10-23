package com.micasong.core.levels

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LevelsTest {
    @Test
    fun `each island has three levels`() {
        Island.entries.forEach { island ->
            assertEquals(listOf(1, 2, 3), Levels.forIsland(island).map { it.number })
        }
        assertEquals(12, Levels.all.size)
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
    }

    @Test
    fun `first levels stay in a comfortable child range`() {
        val firstPitch = Levels.forIsland(Island.PITCH).first().exercise as Exercise.Pitch
        assertTrue(firstPitch.notes.all { it in 60..67 }, "Do4 to Sol4")
    }
}
