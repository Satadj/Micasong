package com.micasong.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.micasong.app.ui.Gold
import com.micasong.app.ui.characterEmoji
import com.micasong.app.ui.color
import com.micasong.core.levels.Exercise
import com.micasong.core.levels.Level

private sealed interface Stage {
    data object Intro : Stage
    data object Playing : Stage
    data class Done(val stars: Int) : Stage
}

@Composable
fun LevelScreen(level: Level, character: String, onFinished: (Int, Int) -> Unit, onExit: () -> Unit) {
    val context = LocalContext.current
    var hasMic by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED,
        )
    }
    val askMic = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { hasMic = it }
    var stage by remember { mutableStateOf<Stage>(Stage.Intro) }
    var startedAt by remember { mutableLongStateOf(0L) }

    val finish: (Int) -> Unit = { stars ->
        val seconds = ((SystemClock.elapsedRealtime() - startedAt) / 1000).toInt()
        onFinished(stars, seconds)
        stage = Stage.Done(stars)
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(level.island.color().copy(alpha = 0.12f))
            .safeDrawingPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        TextButton(onClick = onExit, modifier = Modifier.align(Alignment.Start)) { Text("← Mapa") }
        Text("${level.island.title} · Nivel ${level.number}", style = MaterialTheme.typography.titleMedium)
        Text(level.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        when (val current = stage) {
            Stage.Intro -> {
                Text(characterEmoji(character), fontSize = 72.sp)
                Text(instructions(level.exercise), textAlign = TextAlign.Center)
                Spacer(Modifier.weight(1f))
                if (hasMic) {
                    Button(onClick = {
                        startedAt = SystemClock.elapsedRealtime()
                        stage = Stage.Playing
                    }) { Text("¡Empezar!", fontSize = 20.sp) }
                } else {
                    Text("Para escucharte necesito usar el micrófono. Tu voz no se graba ni se envía.", textAlign = TextAlign.Center)
                    Button(onClick = { askMic.launch(Manifest.permission.RECORD_AUDIO) }) { Text("Permitir micrófono") }
                }
            }

            Stage.Playing -> when (val exercise = level.exercise) {
                is Exercise.Breath -> BreathGame(exercise, character, finish)
                is Exercise.Pitch -> PitchGame(exercise, character, finish)
                is Exercise.Warmup -> WarmupGame(exercise, character, finish)
                is Exercise.Rhythm -> RhythmGame(exercise, character, finish)
            }

            is Stage.Done -> {
                Text(characterEmoji(character), fontSize = 72.sp)
                Text(
                    "★".repeat(current.stars) + "☆".repeat(3 - current.stars),
                    color = Gold,
                    fontSize = 56.sp,
                )
                Text(cheer(current.stars), style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                Text("💧 Toma un sorbo de agua antes del siguiente nivel.", textAlign = TextAlign.Center)
                Spacer(Modifier.weight(1f))
                Button(onClick = { stage = Stage.Intro }) { Text("Otra vez") }
                Button(onClick = onExit) { Text("Volver al mapa") }
                Spacer(Modifier.size(8.dp))
            }
        }
    }
}

private fun instructions(exercise: Exercise): String = when (exercise) {
    is Exercise.Breath ->
        "Ponte de pie, hombros relajados. Inhala por la nariz mientras cuento hasta 4 y luego suelta el aire " +
            "con una \"sss\" suave y pareja. ¡Intenta llegar a ${exercise.targetSeconds.toInt()} segundos!"
    is Exercise.Pitch ->
        "Escucha cada nota y luego cántala con \"la\". Ayuda a tu personaje a saltar justo a la plataforma."
    is Exercise.Warmup ->
        "Primero escucha la melodía. Después cántala suave con \"${exercise.syllables}\" siguiendo la línea."
    is Exercise.Rhythm ->
        "Escucha la cuenta 1, 2, 3, 4. Luego da una palmada cada vez que el tambor se ilumine" +
            if (exercise.rests.isEmpty()) "." else ", y quédate en silencio cuando veas 🤫."
}

private fun cheer(stars: Int): String = when (stars) {
    3 -> "¡Increíble! ¡Lo hiciste perfecto!"
    2 -> "¡Muy bien! Ya casi es perfecto."
    1 -> "¡Bien hecho! Cada práctica te hace mejor."
    else -> "¡Buen intento! Vuelve a probar, tú puedes."
}
