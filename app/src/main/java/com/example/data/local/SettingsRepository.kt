package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppSettings
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.ehliyetimDataStore by preferencesDataStore(name = "ehliyetim_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val EXAM_DURATION_MIN = intPreferencesKey("exam_duration_min")
        val EXAM_QUESTION_COUNT = intPreferencesKey("exam_question_count")
    }

    val settingsFlow: Flow<AppSettings> = context.ehliyetimDataStore.data.map { prefs ->
        AppSettings(
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.key),
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            examDurationMin = (prefs[Keys.EXAM_DURATION_MIN] ?: 45).coerceIn(5, 120),
            examQuestionCount = (prefs[Keys.EXAM_QUESTION_COUNT] ?: 50).coerceIn(5, 100)
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.ehliyetimDataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.ehliyetimDataStore.edit { it[Keys.VIBRATION_ENABLED] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.ehliyetimDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setExamDurationMin(minutes: Int) {
        context.ehliyetimDataStore.edit { it[Keys.EXAM_DURATION_MIN] = minutes.coerceIn(5, 120) }
    }

    suspend fun setExamQuestionCount(count: Int) {
        context.ehliyetimDataStore.edit { it[Keys.EXAM_QUESTION_COUNT] = count.coerceIn(5, 100) }
    }
}
