package com.micasong.core.game

import com.micasong.core.levels.Island
import com.micasong.core.levels.Level
import com.micasong.core.levels.Levels

object GameRules {
    const val DAILY_LIMIT_SECONDS = 20 * 60
    const val NOTES_PER_NEW_STAR = 10

    fun isUnlocked(level: Level, progress: Progress): Boolean {
        if (level.number == 1) return true
        val previous = Levels.forIsland(level.island).first { it.number == level.number - 1 }
        return (progress.bestStars[previous.id] ?: 0) >= 1
    }

    fun needsWarmup(progress: Progress, today: java.time.LocalDate): Boolean = progress.warmedUpOn != today

    fun remainingSeconds(progress: Progress, today: java.time.LocalDate): Int {
        val used = if (progress.lastPlayedDay == today) progress.singingSecondsToday else 0
        return (DAILY_LIMIT_SECONDS - used).coerceAtLeast(0)
    }

    /** Records a finished level: best stars, notes earned, streak, daily singing time and unlocks. */
    fun complete(progress: Progress, level: Level, stars: Int, singingSeconds: Int, today: java.time.LocalDate): Progress {
        val previousBest = progress.bestStars[level.id] ?: 0
        val bestStars = progress.bestStars + (level.id to maxOf(previousBest, stars))
        val earned = (stars - previousBest).coerceAtLeast(0) * NOTES_PER_NEW_STAR + stars

        val streak = when (progress.lastPlayedDay) {
            today -> progress.streakDays
            today.minusDays(1) -> progress.streakDays + 1
            else -> 1
        }
        val sungToday = (if (progress.lastPlayedDay == today) progress.singingSecondsToday else 0) + singingSeconds

        val islandDone = Levels.forIsland(level.island).all { (bestStars[it.id] ?: 0) >= 1 }
        val characters = if (islandDone) progress.characters + Characters.forIsland(level.island).id else progress.characters

        return progress.copy(
            bestStars = bestStars,
            notes = progress.notes + earned,
            streakDays = streak,
            lastPlayedDay = today,
            singingSecondsToday = sungToday,
            warmedUpOn = if (level.island == Island.WARMUP) today else progress.warmedUpOn,
            characters = characters,
        )
    }
}
