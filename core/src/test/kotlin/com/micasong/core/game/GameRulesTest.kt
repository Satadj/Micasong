package com.micasong.core.game

import com.micasong.core.levels.Island
import com.micasong.core.levels.Levels
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GameRulesTest {
    private val today = LocalDate.of(2026, 10, 23)
    private val breath = Levels.forIsland(Island.BREATH)
    private val warmup = Levels.forIsland(Island.WARMUP)

    @Test
    fun `first level of each island is open, the next needs a star`() {
        val fresh = Progress()
        assertTrue(GameRules.isUnlocked(breath[0], fresh))
        assertFalse(GameRules.isUnlocked(breath[1], fresh))
        val after = GameRules.complete(fresh, breath[0], stars = 1, singingSeconds = 30, today = today)
        assertTrue(GameRules.isUnlocked(breath[1], after))
    }

    @Test
    fun `zero stars does not unlock the next level`() {
        val after = GameRules.complete(Progress(), breath[0], stars = 0, singingSeconds = 30, today = today)
        assertFalse(GameRules.isUnlocked(breath[1], after))
    }

    @Test
    fun `best stars are kept and only improvements pay full notes`() {
        var p = GameRules.complete(Progress(), breath[0], stars = 2, singingSeconds = 10, today = today)
        assertEquals(2 * 10 + 2, p.notes)
        p = GameRules.complete(p, breath[0], stars = 1, singingSeconds = 10, today = today)
        assertEquals(2, p.bestStars[breath[0].id])
        assertEquals(22 + 1, p.notes)
        p = GameRules.complete(p, breath[0], stars = 3, singingSeconds = 10, today = today)
        assertEquals(3, p.bestStars[breath[0].id])
        assertEquals(23 + 10 + 3, p.notes)
    }

    @Test
    fun `warm up is required once per day`() {
        assertTrue(GameRules.needsWarmup(Progress(), today))
        val warm = GameRules.complete(Progress(), warmup[0], stars = 0, singingSeconds = 60, today = today)
        assertFalse(GameRules.needsWarmup(warm, today))
        assertTrue(GameRules.needsWarmup(warm, today.plusDays(1)))
    }

    @Test
    fun `daily singing limit is twenty minutes and resets the next day`() {
        var p = Progress()
        assertEquals(1200, GameRules.remainingSeconds(p, today))
        p = GameRules.complete(p, breath[0], stars = 1, singingSeconds = 1100, today = today)
        assertEquals(100, GameRules.remainingSeconds(p, today))
        p = GameRules.complete(p, breath[0], stars = 1, singingSeconds = 300, today = today)
        assertEquals(0, GameRules.remainingSeconds(p, today))
        assertEquals(1200, GameRules.remainingSeconds(p, today.plusDays(1)))
    }

    @Test
    fun `streak grows on consecutive days and restarts after a gap`() {
        var p = GameRules.complete(Progress(), breath[0], 1, 10, today)
        assertEquals(1, p.streakDays)
        p = GameRules.complete(p, breath[0], 1, 10, today)
        assertEquals(1, p.streakDays)
        p = GameRules.complete(p, breath[0], 1, 10, today.plusDays(1))
        assertEquals(2, p.streakDays)
        p = GameRules.complete(p, breath[0], 1, 10, today.plusDays(3))
        assertEquals(1, p.streakDays)
    }

    @Test
    fun `finishing an island unlocks its character`() {
        var p = Progress()
        assertEquals(setOf(Characters.MICA.id), p.characters)
        for (level in breath) p = GameRules.complete(p, level, 1, 10, today)
        assertTrue(Characters.forIsland(Island.BREATH).id in p.characters)
    }
}
