package com.micasong.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.micasong.core.levels.Island

val Purple = Color(0xFF6C5CE7)
val Sky = Color(0xFFEAF4FF)
val Gold = Color(0xFFFFB703)

fun Island.color(): Color = when (this) {
    Island.WARMUP -> Color(0xFFFF7A59)
    Island.BREATH -> Color(0xFF4DABF7)
    Island.PITCH -> Color(0xFF51CF66)
    Island.RHYTHM -> Color(0xFFCC5DE8)
}

fun Island.emoji(): String = when (this) {
    Island.WARMUP -> "🔥"
    Island.BREATH -> "🎈"
    Island.PITCH -> "🎯"
    Island.RHYTHM -> "🥁"
}

fun characterEmoji(id: String): String = when (id) {
    "lumi" -> "✨"
    "bubu" -> "🐋"
    "tina" -> "🐸"
    "tumba" -> "🐒"
    else -> "🐦"
}

@Composable
fun MicaSongTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(primary = Purple, secondary = Gold, background = Sky, surface = Color.White),
        content = content,
    )
}
