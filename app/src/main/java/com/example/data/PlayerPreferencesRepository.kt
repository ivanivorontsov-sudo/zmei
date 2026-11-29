package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.arcadeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "neon_snake_prefs"
)

data class PlayerPreferences(
    val playerName: String = DEFAULT_PLAYER_NAME,
    val showDpad: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val lastDifficulty: GameDifficulty = GameDifficulty.CLASSIC
) {
    companion object {
        const val DEFAULT_PLAYER_NAME = "Игрок 1"
    }
}

class PlayerPreferencesRepository(context: Context) {
    private val dataStore = context.applicationContext.arcadeDataStore

    private object Keys {
        val PLAYER_NAME = stringPreferencesKey("player_name")
        val SHOW_DPAD = booleanPreferencesKey("show_dpad")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val LAST_DIFFICULTY = stringPreferencesKey("last_difficulty")
    }

    val preferencesFlow: Flow<PlayerPreferences> = dataStore.data.map { prefs ->
        PlayerPreferences(
            playerName = prefs[Keys.PLAYER_NAME]?.takeIf { it.isNotBlank() }
                ?: PlayerPreferences.DEFAULT_PLAYER_NAME,
            showDpad = prefs[Keys.SHOW_DPAD] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            lastDifficulty = GameDifficulty.fromId(prefs[Keys.LAST_DIFFICULTY])
        )
    }

    suspend fun setPlayerName(name: String) {
        val cleaned = name.trim().take(24)
        if (cleaned.length < 2) return
        dataStore.edit { it[Keys.PLAYER_NAME] = cleaned }
    }

    suspend fun setShowDpad(enabled: Boolean) {
        dataStore.edit { it[Keys.SHOW_DPAD] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setLastDifficulty(difficulty: GameDifficulty) {
        dataStore.edit { it[Keys.LAST_DIFFICULTY] = difficulty.id }
    }
}
