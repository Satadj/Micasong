package com.micasong.app.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.micasong.core.game.Progress
import com.micasong.core.game.ProgressCodec
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "progress")

/** Keeps the player's progress on the phone only. */
class ProgressStore(private val context: Context) {
    val progress: Flow<Progress> = context.dataStore.data.map { ProgressCodec.decode(it.asStrings()) }

    suspend fun update(transform: (Progress) -> Progress) {
        context.dataStore.edit { prefs ->
            val next = transform(ProgressCodec.decode(prefs.asStrings()))
            prefs.clear()
            ProgressCodec.encode(next).forEach { (key, value) -> prefs[stringPreferencesKey(key)] = value }
        }
    }

    private fun Preferences.asStrings(): Map<String, String> =
        asMap().entries.mapNotNull { (key, value) -> (value as? String)?.let { key.name to it } }.toMap()
}
