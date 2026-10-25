package com.micasong.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.micasong.app.data.ProgressStore
import com.micasong.core.game.GameRules
import com.micasong.core.game.Progress
import com.micasong.core.levels.Level
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val store = ProgressStore(application)

    val progress: StateFlow<Progress?> = store.progress
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun complete(level: Level, stars: Int, singingSeconds: Int) {
        viewModelScope.launch {
            store.update { GameRules.complete(it, level, stars, singingSeconds, LocalDate.now()) }
        }
    }

    fun chooseCharacter(id: String) {
        viewModelScope.launch {
            store.update { if (id in it.characters) it.copy(activeCharacter = id) else it }
        }
    }
}
