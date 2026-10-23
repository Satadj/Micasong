package com.micasong.core.safety

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LoudnessGuardTest {
    @Test
    fun `warns only after sustained shouting`() {
        val guard = LoudnessGuard(frameMillis = 100, loudRms = 0.5, holdMillis = 1000)
        repeat(9) { assertFalse(guard.push(0.8)) }
        assertTrue(guard.push(0.8))
    }

    @Test
    fun `a quieter moment resets the warning`() {
        val guard = LoudnessGuard(frameMillis = 100, loudRms = 0.5, holdMillis = 300)
        repeat(3) { guard.push(0.8) }
        assertFalse(guard.push(0.1))
        assertFalse(guard.push(0.8))
    }
}
