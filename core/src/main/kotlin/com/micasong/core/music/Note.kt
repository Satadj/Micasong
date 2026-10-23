package com.micasong.core.music

import kotlin.math.log2
import kotlin.math.pow
import kotlin.math.roundToInt

/** Conversions between frequencies, MIDI note numbers and Spanish note names. */
object Note {
    private const val A4_MIDI = 69
    private const val A4_HZ = 440.0
    private val NAMES = listOf("Do", "Do#", "Re", "Re#", "Mi", "Fa", "Fa#", "Sol", "Sol#", "La", "La#", "Si")

    fun frequencyToMidi(hz: Double): Double = A4_MIDI + 12 * log2(hz / A4_HZ)

    fun midiToFrequency(midi: Int): Double = A4_HZ * 2.0.pow((midi - A4_MIDI) / 12.0)

    fun nearestMidi(hz: Double): Int = frequencyToMidi(hz).roundToInt()

    /** Name such as "Do4" (middle C) or "Fa#3". */
    fun name(midi: Int): String = NAMES[Math.floorMod(midi, 12)] + (Math.floorDiv(midi, 12) - 1)

    /** Signed distance in cents from [targetHz] to [hz]; positive means sharp. */
    fun centsBetween(hz: Double, targetHz: Double): Double = 1200 * log2(hz / targetHz)
}
