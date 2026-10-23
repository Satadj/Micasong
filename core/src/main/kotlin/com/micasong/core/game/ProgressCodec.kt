package com.micasong.core.game

import java.time.LocalDate

/** Flattens [Progress] into string key/values for phone storage, and back. */
object ProgressCodec {
    fun encode(progress: Progress): Map<String, String> = buildMap {
        put("bestStars", progress.bestStars.entries.joinToString(",") { "${it.key}:${it.value}" })
        put("notes", progress.notes.toString())
        put("streakDays", progress.streakDays.toString())
        progress.lastPlayedDay?.let { put("lastPlayedDay", it.toString()) }
        put("singingSecondsToday", progress.singingSecondsToday.toString())
        progress.warmedUpOn?.let { put("warmedUpOn", it.toString()) }
        put("characters", progress.characters.joinToString(","))
        put("activeCharacter", progress.activeCharacter)
    }

    fun decode(values: Map<String, String>): Progress {
        val defaults = Progress()
        val characters = values["characters"]?.split(",")?.filter { it.isNotBlank() }?.toSet()
            ?.plus(Characters.MICA.id) ?: defaults.characters
        return Progress(
            bestStars = values["bestStars"].orEmpty().split(",").mapNotNull { entry ->
                val parts = entry.split(":")
                val stars = parts.getOrNull(1)?.toIntOrNull()
                if (parts.size == 2 && stars != null) parts[0] to stars else null
            }.toMap(),
            notes = values["notes"]?.toIntOrNull() ?: defaults.notes,
            streakDays = values["streakDays"]?.toIntOrNull() ?: defaults.streakDays,
            lastPlayedDay = values["lastPlayedDay"]?.let(::parseDate),
            singingSecondsToday = values["singingSecondsToday"]?.toIntOrNull() ?: defaults.singingSecondsToday,
            warmedUpOn = values["warmedUpOn"]?.let(::parseDate),
            characters = characters,
            activeCharacter = values["activeCharacter"]?.takeIf { it in characters } ?: defaults.activeCharacter,
        )
    }

    private fun parseDate(text: String): LocalDate? = runCatching { LocalDate.parse(text) }.getOrNull()
}
