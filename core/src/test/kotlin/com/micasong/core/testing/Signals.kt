package com.micasong.core.testing

import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/** Synthetic audio used by tests in place of a microphone. */
object Signals {
    fun sine(hz: Double, sampleRate: Int, samples: Int, amplitude: Double = 0.5): FloatArray =
        FloatArray(samples) { i -> (amplitude * sin(2 * PI * hz * i / sampleRate)).toFloat() }

    /** A voice-like tone: fundamental plus decaying harmonics. */
    fun voice(hz: Double, sampleRate: Int, samples: Int): FloatArray =
        FloatArray(samples) { i ->
            val t = i.toDouble() / sampleRate
            (0.5 * sin(2 * PI * hz * t) + 0.3 * sin(2 * PI * 2 * hz * t) + 0.15 * sin(2 * PI * 3 * hz * t)).toFloat()
        }

    fun noise(samples: Int, amplitude: Double, seed: Int = 1): FloatArray {
        val random = Random(seed)
        return FloatArray(samples) { ((random.nextDouble() * 2 - 1) * amplitude).toFloat() }
    }

    fun silence(samples: Int): FloatArray = FloatArray(samples)

    fun mix(a: FloatArray, b: FloatArray): FloatArray = FloatArray(a.size) { a[it] + b[it] }

    fun concat(vararg parts: FloatArray): FloatArray {
        val out = FloatArray(parts.sumOf { it.size })
        var offset = 0
        for (part in parts) {
            part.copyInto(out, offset)
            offset += part.size
        }
        return out
    }
}
