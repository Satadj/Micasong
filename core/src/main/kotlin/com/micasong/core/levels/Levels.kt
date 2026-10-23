package com.micasong.core.levels

enum class Island(val title: String) {
    WARMUP("Isla Calentamiento"),
    BREATH("Isla Respiración"),
    PITCH("Isla Afinación"),
    RHYTHM("Isla Ritmo"),
}

sealed interface Exercise {
    /** Hold a steady "sss" for [targetSeconds] after a 4-count inhale. */
    data class Breath(val targetSeconds: Double) : Exercise

    /** Listen to each note (MIDI) and sing it back for [holdMillis]. */
    data class Pitch(val notes: List<Int>, val holdMillis: Int, val toleranceCents: Double) : Exercise

    /** Follow a melody (MIDI per step) on a vowel or syllable shown as [syllables]. */
    data class Warmup(val melody: List<Int>, val noteMillis: Int, val syllables: String) : Exercise

    /** Clap on every beat for [beats] beats at [bpm]. */
    data class Rhythm(val bpm: Int, val beats: Int) : Exercise
}

data class Level(val island: Island, val number: Int, val title: String, val exercise: Exercise) {
    val id: String get() = "${island.name.lowercase()}-$number"
}

object Levels {
    val all: List<Level> = listOf(
        Level(Island.WARMUP, 1, "Sirena suave", Exercise.Warmup(listOf(60, 62, 64, 65, 67, 65, 64, 62, 60), 500, "uuu")),
        Level(Island.WARMUP, 2, "Mi-me-ma-mo-mu", Exercise.Warmup(listOf(60, 60, 60, 60, 60, 62, 62, 62, 62, 62), 450, "mi me ma mo mu")),
        Level(Island.WARMUP, 3, "Escalera de cinco", Exercise.Warmup(listOf(60, 62, 64, 65, 67, 65, 64, 62, 60, 62, 64, 65, 67, 69, 67, 65, 64, 62), 400, "la")),

        Level(Island.BREATH, 1, "Globo pequeño", Exercise.Breath(targetSeconds = 5.0)),
        Level(Island.BREATH, 2, "Globo mediano", Exercise.Breath(targetSeconds = 8.0)),
        Level(Island.BREATH, 3, "Globo gigante", Exercise.Breath(targetSeconds = 12.0)),

        Level(Island.PITCH, 1, "Primeros saltos", Exercise.Pitch(listOf(60, 64, 67), 1500, toleranceCents = 60.0)),
        Level(Island.PITCH, 2, "Saltos vecinos", Exercise.Pitch(listOf(62, 65, 69, 64), 1500, toleranceCents = 50.0)),
        Level(Island.PITCH, 3, "Gran salto", Exercise.Pitch(listOf(60, 67, 72, 65, 69), 1200, toleranceCents = 40.0)),

        Level(Island.RHYTHM, 1, "Tambor lento", Exercise.Rhythm(bpm = 70, beats = 8)),
        Level(Island.RHYTHM, 2, "Tambor caminante", Exercise.Rhythm(bpm = 90, beats = 12)),
        Level(Island.RHYTHM, 3, "Tambor corredor", Exercise.Rhythm(bpm = 110, beats = 16)),
    )

    fun forIsland(island: Island): List<Level> = all.filter { it.island == island }

    fun byId(id: String): Level? = all.firstOrNull { it.id == id }
}
