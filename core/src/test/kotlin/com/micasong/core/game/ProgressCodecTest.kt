package com.micasong.core.game

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class ProgressCodecTest {
    @Test
    fun `round trips a full progress`() {
        val progress = Progress(
            bestStars = mapOf("breath-1" to 3, "pitch-2" to 1),
            notes = 57,
            streakDays = 4,
            lastPlayedDay = LocalDate.of(2026, 10, 23),
            singingSecondsToday = 312,
            warmedUpOn = LocalDate.of(2026, 10, 22),
            characters = setOf("mica", "bubu"),
            activeCharacter = "bubu",
        )
        assertEquals(progress, ProgressCodec.decode(ProgressCodec.encode(progress)))
    }

    @Test
    fun `round trips a fresh progress`() {
        assertEquals(Progress(), ProgressCodec.decode(ProgressCodec.encode(Progress())))
    }

    @Test
    fun `missing or broken values fall back to defaults`() {
        assertEquals(Progress(), ProgressCodec.decode(emptyMap()))
        assertEquals(Progress(), ProgressCodec.decode(mapOf("notes" to "abc", "bestStars" to "garbage", "lastPlayedDay" to "x")))
    }
}
