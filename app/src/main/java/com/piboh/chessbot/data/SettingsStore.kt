package com.piboh.chessbot.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.piboh.chessbot.engine.chess.WHITE
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.settingsData: DataStore<Preferences> by preferencesDataStore(name = "settings")

data class Settings(
    val autoMove: Boolean = true,
    val showArrow: Boolean = true,
    val showThoughts: Boolean = true,
    val playerColor: Int = WHITE,
    val depth: Int = 12,
    val engineMode: String = "builtin",
    val binaryUrl: String = "",
    val apiUrl: String = "",
    val apiModel: String = "",
    val apiKey: String = "",
)

class SettingsStore(context: Context) {
    private val data = context.settingsData

    val settings: Flow<Settings> = data.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { prefs ->
            Settings(
                autoMove = prefs[Keys.AUTO_MOVE] ?: true,
                showArrow = prefs[Keys.SHOW_ARROW] ?: true,
                showThoughts = prefs[Keys.SHOW_THOUGHTS] ?: true,
                playerColor = prefs[Keys.PLAYER_COLOR] ?: WHITE,
                depth = prefs[Keys.DEPTH] ?: 12,
                engineMode = prefs[Keys.ENGINE_MODE] ?: "builtin",
                binaryUrl = prefs[Keys.BINARY_URL].orEmpty(),
                apiUrl = prefs[Keys.API_URL].orEmpty(),
                apiModel = prefs[Keys.API_MODEL].orEmpty(),
                apiKey = prefs[Keys.API_KEY].orEmpty(),
            )
        }

    suspend fun save(settings: Settings) {
        data.edit { prefs ->
            prefs[Keys.AUTO_MOVE] = settings.autoMove
            prefs[Keys.SHOW_ARROW] = settings.showArrow
            prefs[Keys.SHOW_THOUGHTS] = settings.showThoughts
            prefs[Keys.PLAYER_COLOR] = settings.playerColor
            prefs[Keys.DEPTH] = settings.depth
            prefs[Keys.ENGINE_MODE] = settings.engineMode
            prefs[Keys.BINARY_URL] = settings.binaryUrl
            prefs[Keys.API_URL] = settings.apiUrl
            prefs[Keys.API_MODEL] = settings.apiModel
            prefs[Keys.API_KEY] = settings.apiKey
        }
    }

    private object Keys {
        val AUTO_MOVE = booleanPreferencesKey("auto_move")
        val SHOW_ARROW = booleanPreferencesKey("show_arrow")
        val SHOW_THOUGHTS = booleanPreferencesKey("show_thoughts")
        val PLAYER_COLOR = intPreferencesKey("player_color")
        val DEPTH = intPreferencesKey("depth")
        val ENGINE_MODE = stringPreferencesKey("engine_mode")
        val BINARY_URL = stringPreferencesKey("binary_url")
        val API_URL = stringPreferencesKey("api_url")
        val API_MODEL = stringPreferencesKey("api_model")
        val API_KEY = stringPreferencesKey("api_key")
    }
}
