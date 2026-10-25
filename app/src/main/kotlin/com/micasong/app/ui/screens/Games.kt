package com.micasong.app.ui.screens

import android.os.SystemClock
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.micasong.app.audio.Microphone
import com.micasong.app.audio.TonePlayer
import com.micasong.app.ui.characterEmoji
import com.micasong.app.ui.color
import com.micasong.core.breath.BreathAnalyzer
import com.micasong.core.levels.Exercise
import com.micasong.core.levels.Island
import com.micasong.core.music.Note
import com.micasong.core.rhythm.OnsetDetector
import com.micasong.core.rhythm.RhythmScorer
import com.micasong.core.safety.LoudnessGuard
import com.micasong.core.scoring.Stars
import com.micasong.core.session.ExerciseScoring
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.takeWhile
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

private const val SOFTER = "¡Más suave! Cuida tu voz, no hace falta gritar."

@Composable
private fun Prompt(text: String, warning: Boolean) {
    Text(text, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
    if (warning) {
        Text(SOFTER, color = Color(0xFFD9480F), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

/** Cents from the target, clamped to ±[range], as a vertical offset in dp (sharp goes up). */
private fun centsToOffset(hz: Double?, targetMidi: Int, range: Double = 300.0, height: Float = 120f): Float {
    if (hz == null) return height
    val cents = Note.centsBetween(hz, Note.midiToFrequency(targetMidi)).coerceIn(-range, range)
    return (-cents / range * height).toFloat()
}

@Composable
fun BreathGame(exercise: Exercise.Breath, character: String, onDone: (Int) -> Unit) {
    var prompt by remember { mutableStateOf("Inhala por la nariz…") }
    var held by remember { mutableDoubleStateOf(0.0) }
    var loud by remember { mutableStateOf(false) }

    LaunchedEffect(exercise) {
        for (count in 1..4) {
            prompt = "Inhala por la nariz… $count"
            launch { TonePlayer.click(accent = count == 1) }
            delay(1000)
        }
        prompt = "¡Ahora suelta el aire: sssss!"
        val analyzer = BreathAnalyzer(Microphone.FRAME_MILLIS, soundRms = 0.015)
        val guard = LoudnessGuard(Microphone.FRAME_MILLIS)
        val levels = mutableListOf<Double>()
        var started = false
        var quietMillis = 0
        withTimeoutOrNull(((exercise.targetSeconds + 10) * 1000).toLong()) {
            Microphone.frames().takeWhile { frame ->
                levels += frame.rms
                loud = guard.push(frame.rms)
                if (frame.rms >= 0.015) {
                    started = true
                    quietMillis = 0
                } else if (started) {
                    quietMillis += Microphone.FRAME_MILLIS
                }
                held = analyzer.analyze(levels.toDoubleArray()).seconds
                !(started && quietMillis > 1000) && held < exercise.targetSeconds + 3
            }.collect {}
        }
        onDone(Stars.breath(analyzer.analyze(levels.toDoubleArray()), exercise.targetSeconds))
    }

    val fill = (held / exercise.targetSeconds).coerceIn(0.0, 1.0).toFloat()
    val balloon by animateDpAsState(targetValue = (60 + 160 * fill).dp, label = "balloon")
    Prompt(prompt, loud)
    Box(Modifier.height(240.dp), contentAlignment = Alignment.BottomCenter) {
        Box(
            Modifier
                .size(balloon)
                .clip(CircleShape)
                .background(Island.BREATH.color()),
            contentAlignment = Alignment.Center,
        ) { Text(characterEmoji(character), fontSize = 32.sp) }
    }
    Text("%.1f / %.0f segundos".format(held, exercise.targetSeconds), fontSize = 20.sp)
}

@Composable
fun PitchGame(exercise: Exercise.Pitch, character: String, onDone: (Int) -> Unit) {
    var prompt by remember { mutableStateOf("Escucha…") }
    var target by remember { mutableIntStateOf(exercise.notes.first()) }
    var currentHz by remember { mutableStateOf<Double?>(null) }
    var loud by remember { mutableStateOf(false) }

    LaunchedEffect(exercise) {
        val holdFrames = exercise.holdMillis / Microphone.FRAME_MILLIS
        val guard = LoudnessGuard(Microphone.FRAME_MILLIS)
        val scores = mutableListOf<Double>()
        for ((index, midi) in exercise.notes.withIndex()) {
            target = midi
            currentHz = null
            prompt = "Nota ${index + 1} de ${exercise.notes.size}: escucha ${Note.name(midi)}"
            TonePlayer.playNote(midi, 1000)
            prompt = "¡Canta \"la\"!"
            val frames = mutableListOf<Double?>()
            withTimeoutOrNull(exercise.holdMillis + 2000L) {
                Microphone.frames().collect { frame ->
                    frames += frame.pitchHz
                    currentHz = frame.pitchHz
                    loud = guard.push(frame.rms)
                }
            }
            scores += ExerciseScoring.pitchNote(frames, midi, exercise.toleranceCents, holdFrames)
            delay(400)
        }
        onDone(Stars.pitch(scores.average()))
    }

    val jump by animateFloatAsState(targetValue = centsToOffset(currentHz, target), label = "jump")
    val inTune = currentHz?.let { kotlin.math.abs(Note.centsBetween(it, Note.midiToFrequency(target))) <= exercise.toleranceCents } == true
    Prompt(prompt, loud)
    Box(Modifier.height(300.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .width(140.dp)
                .height(16.dp)
                .offset(y = 28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (inTune) Island.PITCH.color() else Color(0xFF8D6E63)),
        )
        Text(characterEmoji(character), fontSize = 44.sp, modifier = Modifier.offset(y = jump.dp))
    }
    Text(
        when {
            currentHz == null -> " "
            inTune -> "¡Justo ahí!"
            Note.centsBetween(currentHz!!, Note.midiToFrequency(target)) > 0 -> "Un poquito más grave ↓"
            else -> "Un poquito más agudo ↑"
        },
        fontSize = 20.sp,
    )
}

@Composable
fun WarmupGame(exercise: Exercise.Warmup, character: String, onDone: (Int) -> Unit) {
    var prompt by remember { mutableStateOf("Escucha la melodía…") }
    var step by remember { mutableIntStateOf(-1) }
    var currentHz by remember { mutableStateOf<Double?>(null) }
    var loud by remember { mutableStateOf(false) }

    LaunchedEffect(exercise) {
        TonePlayer.playMelody(exercise.melody, exercise.noteMillis)
        prompt = "Tu turno en 3…"
        for (count in 3 downTo 1) {
            prompt = "Tu turno en $count…"
            launch { TonePlayer.click(accent = count == 3) }
            delay(700)
        }
        prompt = "¡Canta \"${exercise.syllables}\"!"
        val guard = LoudnessGuard(Microphone.FRAME_MILLIS)
        val frames = mutableListOf<Pair<Double, Double?>>()
        val total = exercise.melody.size * exercise.noteMillis
        var origin = -1.0
        withTimeoutOrNull(total + 1500L) {
            Microphone.frames().takeWhile { frame ->
                if (origin < 0) origin = frame.timeMillis
                val time = frame.timeMillis - origin
                frames += time to frame.pitchHz
                step = (time / exercise.noteMillis).toInt()
                currentHz = frame.pitchHz
                loud = guard.push(frame.rms)
                time < total
            }.collect {}
        }
        onDone(Stars.pitch(ExerciseScoring.warmup(frames, exercise.melody, exercise.noteMillis, toleranceCents = 100.0)))
    }

    Prompt(prompt, loud)
    val low = exercise.melody.min()
    val high = exercise.melody.max()
    // A staircase of the melody; the current step glows and the character rides on it.
    Row(
        Modifier.height(220.dp).fillMaxWidth().padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        for ((index, midi) in exercise.melody.withIndex()) {
            val heightFraction = 0.2f + 0.8f * (midi - low) / maxOf(1, high - low)
            val active = index == step
            val hit = active && currentHz?.let { kotlin.math.abs(Note.centsBetween(it, Note.midiToFrequency(midi))) <= 100 } == true
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                if (active) Text(characterEmoji(character), fontSize = 20.sp)
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height((160 * heightFraction).dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            when {
                                hit -> Island.PITCH.color()
                                active -> Island.WARMUP.color()
                                else -> Island.WARMUP.color().copy(alpha = 0.3f)
                            },
                        ),
                )
            }
        }
    }
}

@Composable
fun RhythmGame(exercise: Exercise.Rhythm, character: String, onDone: (Int) -> Unit) {
    var prompt by remember { mutableStateOf("Prepárate…") }
    var beat by remember { mutableIntStateOf(-1) }
    var flash by remember { mutableStateOf(false) }

    LaunchedEffect(exercise) {
        val interval = 60_000.0 / exercise.bpm
        val chunks = mutableListOf<FloatArray>()
        var micStartWall = -1.0
        var firstBeatWall = 0.0
        coroutineScope {
            val recorder = launch {
                Microphone.frames().collect { frame ->
                    if (micStartWall < 0) micStartWall = SystemClock.elapsedRealtime() - frame.timeMillis
                    chunks += frame.samples
                }
            }
            delay(500) // let the microphone settle
            val countStart = SystemClock.elapsedRealtime() + 200.0
            firstBeatWall = countStart + 4 * interval
            for (count in 0 until 4) {
                waitUntil(countStart + count * interval)
                prompt = "${count + 1}…"
                launch { TonePlayer.click(accent = count == 0) }
            }
            // No clicks during the beats: the microphone would hear them as claps.
            for (index in 0 until exercise.beats) {
                waitUntil(firstBeatWall + index * interval)
                beat = index
                if (index in exercise.rests) {
                    prompt = "🤫 Silencio…"
                    continue
                }
                prompt = "¡Palmada!"
                flash = true
                launch {
                    delay(150)
                    flash = false
                }
            }
            waitUntil(firstBeatWall + exercise.beats * interval + 300)
            recorder.cancelAndJoin()
        }
        val samples = FloatArray(chunks.sumOf { it.size })
        var offset = 0
        for (chunk in chunks) {
            chunk.copyInto(samples, offset)
            offset += chunk.size
        }
        val onsets = OnsetDetector(Microphone.SAMPLE_RATE).detect(samples)
        val beats = exercise.clapBeats.map { firstBeatWall + it * interval - micStartWall }
        onDone(Stars.rhythm(RhythmScorer.score(onsets, beats)))
    }

    val scale by animateFloatAsState(targetValue = if (flash) 1.25f else 1f, label = "drum")
    Prompt(prompt, warning = false)
    Box(
        Modifier
            .size(200.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(if (flash) Island.RHYTHM.color() else Island.RHYTHM.color().copy(alpha = 0.35f)),
        contentAlignment = Alignment.Center,
    ) { Text("🥁", fontSize = 72.sp) }
    Text(characterEmoji(character), fontSize = 44.sp)
    Text(if (beat >= 0) "Golpe ${beat + 1} de ${exercise.beats}" else " ", fontSize = 20.sp)
}

private suspend fun waitUntil(wallMillis: Double) {
    val wait = (wallMillis - SystemClock.elapsedRealtime()).toLong()
    if (wait > 0) delay(wait)
}
