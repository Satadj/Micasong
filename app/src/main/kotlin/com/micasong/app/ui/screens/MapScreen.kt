package com.micasong.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.micasong.app.ui.Gold
import com.micasong.app.ui.characterEmoji
import com.micasong.app.ui.color
import com.micasong.app.ui.emoji
import com.micasong.core.game.GameRules
import com.micasong.core.game.Progress
import com.micasong.core.levels.Island
import com.micasong.core.levels.Level
import com.micasong.core.levels.Levels
import java.time.LocalDate

@Composable
fun MapScreen(progress: Progress, onLevel: (Level) -> Unit, onCharacters: () -> Unit) {
    val today = LocalDate.now()
    val remaining = GameRules.remainingSeconds(progress, today)
    if (remaining == 0) {
        RestScreen(progress.activeCharacter)
        return
    }
    val needsWarmup = GameRules.needsWarmup(progress, today)

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(characterEmoji(progress.activeCharacter), fontSize = 44.sp, modifier = Modifier.clickable(onClick = onCharacters))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("MicaSong", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("Te quedan ${remaining / 60} min de canto hoy", style = MaterialTheme.typography.bodyMedium)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("🎵 ${progress.notes}", fontWeight = FontWeight.Bold)
                Text("🔥 ${progress.streakDays} días")
            }
        }

        if (needsWarmup) {
            Card(colors = CardDefaults.cardColors(containerColor = Island.WARMUP.color().copy(alpha = 0.15f))) {
                Text(
                    "¡Primero calentamos la voz! Juega un nivel de la Isla Calentamiento para abrir las demás.",
                    modifier = Modifier.padding(16.dp),
                )
            }
        }

        for (island in Island.entries) {
            IslandCard(
                island = island,
                progress = progress,
                blocked = needsWarmup && island != Island.WARMUP,
                onLevel = onLevel,
            )
        }

        TextButton(onClick = onCharacters, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Ver mis personajes")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IslandCard(island: Island, progress: Progress, blocked: Boolean, onLevel: (Level) -> Unit) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = island.color()),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("${island.emoji()} ${island.title}", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.size(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (level in Levels.forIsland(island)) {
                    val open = !blocked && GameRules.isUnlocked(level, progress)
                    LevelBubble(level, progress.bestStars[level.id] ?: 0, open) { onLevel(level) }
                }
            }
        }
    }
}

@Composable
private fun LevelBubble(level: Level, stars: Int, open: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(if (open) Color.White else Color.White.copy(alpha = 0.4f))
                .clickable(enabled = open, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Text(if (open) level.number.toString() else "🔒", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Text(
            "★".repeat(stars) + "☆".repeat(3 - stars),
            color = Gold,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun RestScreen(character: String) {
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(characterEmoji(character) + "💤", fontSize = 72.sp)
        Spacer(Modifier.size(16.dp))
        Text("¡Gran trabajo hoy!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.size(8.dp))
        Text(
            "Ya cantaste 20 minutos. Tu voz también necesita descansar. Bebe agua y vuelve mañana para seguir tu racha.",
            textAlign = TextAlign.Center,
        )
    }
}
