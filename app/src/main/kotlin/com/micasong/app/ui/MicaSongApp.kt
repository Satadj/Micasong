package com.micasong.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.micasong.app.ui.screens.CharactersScreen
import com.micasong.app.ui.screens.LevelScreen
import com.micasong.app.ui.screens.MapScreen
import com.micasong.core.levels.Levels

@Composable
fun MicaSongApp(viewModel: AppViewModel = viewModel()) {
    MicaSongTheme {
        val progress by viewModel.progress.collectAsStateWithLifecycle()
        val current = progress
        if (current == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return@MicaSongTheme
        }
        val nav = rememberNavController()
        NavHost(navController = nav, startDestination = "map") {
            composable("map") {
                MapScreen(
                    progress = current,
                    onLevel = { nav.navigate("level/${it.id}") },
                    onCharacters = { nav.navigate("characters") },
                )
            }
            composable("level/{id}") { entry ->
                val level = Levels.byId(entry.arguments?.getString("id").orEmpty())
                if (level == null) {
                    nav.popBackStack()
                } else {
                    LevelScreen(
                        level = level,
                        character = current.activeCharacter,
                        onFinished = { stars, seconds -> viewModel.complete(level, stars, seconds) },
                        onExit = { nav.popBackStack() },
                    )
                }
            }
            composable("characters") {
                CharactersScreen(
                    progress = current,
                    onChoose = viewModel::chooseCharacter,
                    onBack = { nav.popBackStack() },
                )
            }
        }
    }
}
