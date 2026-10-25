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

    /** Clap on every beat for [beats] beats at [bpm], staying silent on the beat indexes in [rests]. */
    data class Rhythm(val bpm: Int, val beats: Int, val rests: Set<Int> = emptySet()) : Exercise {
        val clapBeats: List<Int> get() = (0 until beats).filter { it !in rests }
    }
}

data class Level(val island: Island, val number: Int, val title: String, val exercise: Exercise) {
    val id: String get() = "${island.name.lowercase()}-$number"
}

object Levels {
    val all: List<Level> = listOf(
        Level(Island.WARMUP, 1, "Sirena suave", Exercise.Warmup(listOf(60, 62, 64, 65, 67, 65, 64, 62, 60), 500, "uuu")),
        Level(Island.WARMUP, 2, "Mi-me-ma-mo-mu", Exercise.Warmup(listOf(60, 60, 60, 60, 60, 62, 62, 62, 62, 62), 450, "mi me ma mo mu")),
        Level(Island.WARMUP, 3, "Escalera de cinco", Exercise.Warmup(listOf(60, 62, 64, 65, 67, 65, 64, 62, 60, 62, 64, 65, 67, 69, 67, 65, 64, 62), 400, "la")),
        Level(Island.WARMUP, 4, "Zumbido de abeja", Exercise.Warmup(listOf(62, 64, 65, 67, 65, 64, 62), 450, "mmm")),
        Level(Island.WARMUP, 5, "Sirena alta", Exercise.Warmup(listOf(60, 64, 67, 72, 67, 64, 60), 450, "uuu")),
        Level(Island.WARMUP, 6, "Escalera de La", Exercise.Warmup(listOf(57, 59, 60, 62, 64, 62, 60, 59, 57), 400, "no")),
        Level(Island.WARMUP, 7, "Arpegio saltarín", Exercise.Warmup(listOf(60, 64, 67, 64, 60, 64, 67, 72, 67, 64, 60), 400, "ha")),
        Level(Island.WARMUP, 8, "Trino de pájaro", Exercise.Warmup(listOf(64, 65, 64, 65, 64, 62, 64, 62, 60), 350, "lu")),
        Level(Island.WARMUP, 9, "Escala completa", Exercise.Warmup(listOf(60, 62, 64, 65, 67, 69, 71, 72, 71, 69, 67, 65, 64, 62, 60), 350, "la")),
        Level(Island.WARMUP, 10, "Gran sirena", Exercise.Warmup(listOf(60, 62, 64, 65, 67, 69, 71, 72, 74, 72, 71, 69, 67, 65, 64, 62, 60), 300, "uuu")),

        Level(Island.BREATH, 1, "Globo pequeño", Exercise.Breath(targetSeconds = 5.0)),
        Level(Island.BREATH, 2, "Globo mediano", Exercise.Breath(targetSeconds = 8.0)),
        Level(Island.BREATH, 3, "Globo gigante", Exercise.Breath(targetSeconds = 12.0)),
        Level(Island.BREATH, 4, "Globo de feria", Exercise.Breath(targetSeconds = 14.0)),
        Level(Island.BREATH, 5, "Globo aerostático", Exercise.Breath(targetSeconds = 16.0)),
        Level(Island.BREATH, 6, "Dirigible", Exercise.Breath(targetSeconds = 18.0)),
        Level(Island.BREATH, 7, "Cometa al viento", Exercise.Breath(targetSeconds = 20.0)),
        Level(Island.BREATH, 8, "Hasta las nubes", Exercise.Breath(targetSeconds = 22.0)),
        Level(Island.BREATH, 9, "Hasta la luna", Exercise.Breath(targetSeconds = 24.0)),
        Level(Island.BREATH, 10, "Hasta las estrellas", Exercise.Breath(targetSeconds = 25.0)),

        Level(Island.PITCH, 1, "Primeros saltos", Exercise.Pitch(listOf(60, 64, 67), 1500, toleranceCents = 60.0)),
        Level(Island.PITCH, 2, "Saltos vecinos", Exercise.Pitch(listOf(62, 65, 69, 64), 1500, toleranceCents = 50.0)),
        Level(Island.PITCH, 3, "Gran salto", Exercise.Pitch(listOf(60, 67, 72, 65, 69), 1200, toleranceCents = 40.0)),
        Level(Island.PITCH, 4, "Escalones", Exercise.Pitch(listOf(60, 62, 64, 65, 67), 1200, toleranceCents = 40.0)),
        Level(Island.PITCH, 5, "Saltos de tercera", Exercise.Pitch(listOf(60, 64, 62, 65, 64, 67), 1200, toleranceCents = 40.0)),
        Level(Island.PITCH, 6, "Saltos de quinta", Exercise.Pitch(listOf(60, 67, 62, 69, 64), 1100, toleranceCents = 35.0)),
        Level(Island.PITCH, 7, "Notas altas", Exercise.Pitch(listOf(67, 69, 71, 72), 1100, toleranceCents = 35.0)),
        Level(Island.PITCH, 8, "Notas graves", Exercise.Pitch(listOf(55, 57, 59, 60), 1100, toleranceCents = 35.0)),
        Level(Island.PITCH, 9, "La octava", Exercise.Pitch(listOf(60, 72, 62, 74, 64), 1000, toleranceCents = 30.0)),
        Level(Island.PITCH, 10, "Maestro del salto", Exercise.Pitch(listOf(60, 67, 64, 72, 65, 69, 62, 71), 1000, toleranceCents = 30.0)),

        Level(Island.RHYTHM, 1, "Tambor lento", Exercise.Rhythm(bpm = 70, beats = 8)),
        Level(Island.RHYTHM, 2, "Tambor caminante", Exercise.Rhythm(bpm = 90, beats = 12)),
        Level(Island.RHYTHM, 3, "Tambor corredor", Exercise.Rhythm(bpm = 110, beats = 16)),
        Level(Island.RHYTHM, 4, "Primer silencio", Exercise.Rhythm(bpm = 110, beats = 16, rests = setOf(3, 7, 11, 15))),
        Level(Island.RHYTHM, 5, "Silencio al inicio", Exercise.Rhythm(bpm = 110, beats = 16, rests = setOf(0, 4, 8, 12))),
        Level(Island.RHYTHM, 6, "Dos y descanso", Exercise.Rhythm(bpm = 115, beats = 16, rests = setOf(2, 3, 6, 7, 10, 11, 14, 15))),
        Level(Island.RHYTHM, 7, "Tambor saltarín", Exercise.Rhythm(bpm = 120, beats = 16, rests = setOf(1, 3, 5, 7, 9, 11, 13, 15))),
        Level(Island.RHYTHM, 8, "Marcha", Exercise.Rhythm(bpm = 120, beats = 20, rests = setOf(4, 9, 14, 19))),
        Level(Island.RHYTHM, 9, "Sorpresa", Exercise.Rhythm(bpm = 125, beats = 20, rests = setOf(2, 5, 9, 12, 16, 19))),
        Level(Island.RHYTHM, 10, "Gran final", Exercise.Rhythm(bpm = 130, beats = 24, rests = setOf(3, 6, 7, 11, 14, 15, 19, 22, 23))),
    )

    fun forIsland(island: Island): List<Level> = all.filter { it.island == island }

    fun byId(id: String): Level? = all.firstOrNull { it.id == id }
}
