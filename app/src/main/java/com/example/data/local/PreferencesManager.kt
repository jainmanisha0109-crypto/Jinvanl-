package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.jinVaniDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "jin_vani_prefs"
)

data class JapMalaPrefs(
    val beadCount: Int = 0,
    val malasCompleted: Int = 0,
    val selectedMantraIndex: Int = 0,
    val soundEnabled: Boolean = true,
    val vibrateEnabled: Boolean = true
)

data class QuizPrefs(
    val streakCount: Int = 0,
    val lastCompletedEpochDay: Long = -1L,
    val lastScore: Int = 0
)

data class AppSettingsPrefs(
    val showHindi: Boolean = true,
    val ttsSpeechRate: Float = 0.9f,
    val adminPin: String = "1080",
    val seededOnce: Boolean = false
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val BEAD_COUNT = intPreferencesKey("bead_count")
        val MALAS_COMPLETED = intPreferencesKey("malas_completed")
        val SELECTED_MANTRA = intPreferencesKey("selected_mantra")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VIBRATE_ENABLED = booleanPreferencesKey("vibrate_enabled")

        val QUIZ_STREAK = intPreferencesKey("quiz_streak")
        val QUIZ_LAST_DAY = longPreferencesKey("quiz_last_day")
        val QUIZ_LAST_SCORE = intPreferencesKey("quiz_last_score")

        val SHOW_HINDI = booleanPreferencesKey("show_hindi")
        val TTS_RATE = floatPreferencesKey("tts_rate")
        val ADMIN_PIN = stringPreferencesKey("admin_pin")
        val SEEDED_ONCE = booleanPreferencesKey("seeded_once")
    }

    val japMalaPrefs: Flow<JapMalaPrefs> = context.jinVaniDataStore.data.map { prefs ->
        JapMalaPrefs(
            beadCount = prefs[Keys.BEAD_COUNT] ?: 0,
            malasCompleted = prefs[Keys.MALAS_COMPLETED] ?: 0,
            selectedMantraIndex = prefs[Keys.SELECTED_MANTRA] ?: 0,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            vibrateEnabled = prefs[Keys.VIBRATE_ENABLED] ?: true
        )
    }

    val quizPrefs: Flow<QuizPrefs> = context.jinVaniDataStore.data.map { prefs ->
        QuizPrefs(
            streakCount = prefs[Keys.QUIZ_STREAK] ?: 0,
            lastCompletedEpochDay = prefs[Keys.QUIZ_LAST_DAY] ?: -1L,
            lastScore = prefs[Keys.QUIZ_LAST_SCORE] ?: 0
        )
    }

    val appSettingsPrefs: Flow<AppSettingsPrefs> = context.jinVaniDataStore.data.map { prefs ->
        AppSettingsPrefs(
            showHindi = prefs[Keys.SHOW_HINDI] ?: true,
            ttsSpeechRate = prefs[Keys.TTS_RATE] ?: 0.9f,
            adminPin = prefs[Keys.ADMIN_PIN] ?: "1080",
            seededOnce = prefs[Keys.SEEDED_ONCE] ?: false
        )
    }

    suspend fun incrementBead() {
        context.jinVaniDataStore.edit { prefs ->
            val current = prefs[Keys.BEAD_COUNT] ?: 0
            val malas = prefs[Keys.MALAS_COMPLETED] ?: 0
            if (current + 1 >= 108) {
                prefs[Keys.BEAD_COUNT] = 0
                prefs[Keys.MALAS_COMPLETED] = malas + 1
            } else {
                prefs[Keys.BEAD_COUNT] = current + 1
            }
        }
    }

    suspend fun resetBeadCount(resetMalas: Boolean = false) {
        context.jinVaniDataStore.edit { prefs ->
            prefs[Keys.BEAD_COUNT] = 0
            if (resetMalas) {
                prefs[Keys.MALAS_COMPLETED] = 0
            }
        }
    }

    suspend fun selectMantra(index: Int) {
        context.jinVaniDataStore.edit { it[Keys.SELECTED_MANTRA] = index }
    }

    suspend fun toggleSound() {
        context.jinVaniDataStore.edit {
            it[Keys.SOUND_ENABLED] = !(it[Keys.SOUND_ENABLED] ?: true)
        }
    }

    suspend fun toggleVibrate() {
        context.jinVaniDataStore.edit {
            it[Keys.VIBRATE_ENABLED] = !(it[Keys.VIBRATE_ENABLED] ?: true)
        }
    }

    suspend fun recordQuizCompletion(todayEpochDay: Long, score: Int) {
        context.jinVaniDataStore.edit { prefs ->
            val lastDay = prefs[Keys.QUIZ_LAST_DAY] ?: -1L
            val currentStreak = prefs[Keys.QUIZ_STREAK] ?: 0
            val newStreak = when {
                lastDay == todayEpochDay -> currentStreak.coerceAtLeast(1)
                lastDay == todayEpochDay - 1L -> currentStreak + 1
                else -> 1
            }
            prefs[Keys.QUIZ_STREAK] = newStreak
            prefs[Keys.QUIZ_LAST_DAY] = todayEpochDay
            prefs[Keys.QUIZ_LAST_SCORE] = score
        }
    }

    suspend fun setShowHindi(enabled: Boolean) {
        context.jinVaniDataStore.edit { it[Keys.SHOW_HINDI] = enabled }
    }

    suspend fun setTtsRate(rate: Float) {
        context.jinVaniDataStore.edit { it[Keys.TTS_RATE] = rate }
    }

    suspend fun setAdminPin(pin: String) {
        context.jinVaniDataStore.edit { it[Keys.ADMIN_PIN] = pin }
    }

    suspend fun markSeededOnce() {
        context.jinVaniDataStore.edit { it[Keys.SEEDED_ONCE] = true }
    }
}
