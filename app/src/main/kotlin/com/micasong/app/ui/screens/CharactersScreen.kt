package com.micasong.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.micasong.app.ui.characterEmoji
import com.micasong.core.game.Characters
import com.micasong.core.game.Progress
import com.micasong.core.levels.Island

@Composable
fun CharactersScreen(progress: Progress, onChoose: (String) -> Unit, onBack: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TextButton(onClick = onBack) { Text("← Volver al mapa") }
        Text("Mis personajes", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        for (character in Characters.all) {
            val owned = character.id in progress.characters
            val active = character.id == progress.activeCharacter
            val unlockHint = Island.entries.firstOrNull { Characters.forIsland(it) == character }
                ?.let { "Completa la ${it.title} para conocerlo" }
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = owned) { onChoose(character.id) },
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (owned) characterEmoji(character.id) else "❔", fontSize = 40.sp)
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(if (owned) character.name else "???", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text(if (owned) character.description else unlockHint.orEmpty())
                    }
                    if (active) Text("✔", fontSize = 24.sp)
                }
            }
        }
    }
}
