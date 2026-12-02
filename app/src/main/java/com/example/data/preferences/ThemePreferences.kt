package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

enum class AppDesignStyle(val title: String, val subtitle: String) {
    EDITORIAL("Editorial Cálido", "Tipografía serif clásica, tonos salvia y papel cálido"),
    NORDIC_BENTO("Bento Nórdico", "Geometría moderna, tarjetas amplias y azul cobalto")
}

enum class ThemeDarkMode(val title: String) {
    SYSTEM("Automático"),
    LIGHT("Claro"),
    DARK("Oscuro")
}

data class AppearanceSettings(
    val designStyle: AppDesignStyle = AppDesignStyle.EDITORIAL,
    val darkMode: ThemeDarkMode = ThemeDarkMode.SYSTEM,
    val showJoseShiftInCalendar: Boolean = true
)

private val Context.appearanceDataStore: DataStore<Preferences> by preferencesDataStore(name = "family_wall_appearance")

class ThemePreferences(private val context: Context) {
    private val keyStyle = stringPreferencesKey("design_style")
    private val keyDarkMode = stringPreferencesKey("dark_mode")
    private val keyShowJoseShift = booleanPreferencesKey("show_jose_shift_calendar")

    val settingsFlow: Flow<AppearanceSettings> = context.appearanceDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val styleRaw = prefs[keyStyle]
            val darkRaw = prefs[keyDarkMode]
            val showJoseShift = prefs[keyShowJoseShift] ?: true
            val style = AppDesignStyle.entries.firstOrNull { it.name == styleRaw } ?: AppDesignStyle.EDITORIAL
            val dark = ThemeDarkMode.entries.firstOrNull { it.name == darkRaw } ?: ThemeDarkMode.SYSTEM
            AppearanceSettings(
                designStyle = style,
                darkMode = dark,
                showJoseShiftInCalendar = showJoseShift
            )
        }

    suspend fun setDesignStyle(style: AppDesignStyle) {
        runCatching {
            context.appearanceDataStore.edit { prefs ->
                prefs[keyStyle] = style.name
            }
        }
    }

    suspend fun setDarkMode(mode: ThemeDarkMode) {
        runCatching {
            context.appearanceDataStore.edit { prefs ->
                prefs[keyDarkMode] = mode.name
            }
        }
    }

    suspend fun setShowJoseShiftInCalendar(show: Boolean) {
        runCatching {
            context.appearanceDataStore.edit { prefs ->
                prefs[keyShowJoseShift] = show
            }
        }
    }
}
