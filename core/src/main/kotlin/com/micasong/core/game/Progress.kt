package com.micasong.core.game

import com.micasong.core.levels.Island
import java.time.LocalDate

data class Character(val id: String, val name: String, val description: String)

object Characters {
    val MICA = Character("mica", "Mica", "Un pajarito cantor que te acompaña desde el principio")
    private val byIsland = mapOf(
        Island.WARMUP to Character("lumi", "Lumi", "Una luciérnaga que siempre calienta antes de brillar"),
        Island.BREATH to Character("bubu", "Bubu", "Una ballena que aguanta el aire muchísimo"),
        Island.PITCH to Character("tina", "Tina", "Una rana que salta justo a la nota"),
        Island.RHYTHM to Character("tumba", "Tumba", "Un mono que nunca pierde el compás"),
    )

    fun forIsland(island: Island): Character = byIsland.getValue(island)

    val all: List<Character> = listOf(MICA) + Island.entries.map(::forIsland)
}

/** Everything the app remembers about the player, stored only on the phone. */
data class Progress(
    val bestStars: Map<String, Int> = emptyMap(),
    val notes: Int = 0,
    val streakDays: Int = 0,
    val lastPlayedDay: LocalDate? = null,
    val singingSecondsToday: Int = 0,
    val warmedUpOn: LocalDate? = null,
    val characters: Set<String> = setOf(Characters.MICA.id),
    val activeCharacter: String = Characters.MICA.id,
)
