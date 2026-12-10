package com.ojasos.app.data.local.prefs

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.ojasos.app.domain.model.AssistantSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class SettingsStore(
    private val dataStore: DataStore<Preferences>
) {
    private object Keys {
        val CALLER_NAME = stringPreferencesKey("caller_name")
        val USER_NAME = stringPreferencesKey("user_name")
        val WINDOW_START_HOUR = intPreferencesKey("window_start_hour")
        val WINDOW_START_MIN = intPreferencesKey("window_start_min")
        val WINDOW_END_HOUR = intPreferencesKey("window_end_hour")
        val WINDOW_END_MIN = intPreferencesKey("window_end_min")
        val RETRY_INTERVAL_MIN = intPreferencesKey("retry_interval_min")
        val MAX_NIGHT_ATTEMPTS = intPreferencesKey("max_night_attempts")
        val VOICE_SPEECH_RATE = floatPreferencesKey("voice_speech_rate")
        val CUSTOM_AVATAR_URI = stringPreferencesKey("custom_avatar_uri")
    }

    val settingsFlow: Flow<AssistantSettings> = dataStore.data.map { prefs ->
        AssistantSettings(
            callerName = prefs[Keys.CALLER_NAME] ?: "Pippo",
            userName = prefs[Keys.USER_NAME] ?: "Ojaswa",
            callWindowStartHour = prefs[Keys.WINDOW_START_HOUR] ?: 21,
            callWindowStartMinute = prefs[Keys.WINDOW_START_MIN] ?: 30,
            callWindowEndHour = prefs[Keys.WINDOW_END_HOUR] ?: 22,
            callWindowEndMinute = prefs[Keys.WINDOW_END_MIN] ?: 0,
            retryIntervalMinutes = prefs[Keys.RETRY_INTERVAL_MIN] ?: 10,
            maxNightAttempts = prefs[Keys.MAX_NIGHT_ATTEMPTS] ?: 5,
            voiceSpeechRate = prefs[Keys.VOICE_SPEECH_RATE] ?: 0.94f,
            customAvatarUri = prefs[Keys.CUSTOM_AVATAR_URI]
        )
    }

    suspend fun getSettings(): AssistantSettings = settingsFlow.first()

    suspend fun updateCallerName(name: String) {
        dataStore.edit { it[Keys.CALLER_NAME] = name.ifBlank { "Pippo" } }
    }

    suspend fun updateUserName(name: String) {
        dataStore.edit { it[Keys.USER_NAME] = name.ifBlank { "Ojaswa" } }
    }

    suspend fun updateCallWindow(startHour: Int, startMinute: Int, endHour: Int, endMinute: Int) {
        dataStore.edit {
            it[Keys.WINDOW_START_HOUR] = startHour
            it[Keys.WINDOW_START_MIN] = startMinute
            it[Keys.WINDOW_END_HOUR] = endHour
            it[Keys.WINDOW_END_MIN] = endMinute
        }
    }

    suspend fun updateRetryInterval(minutes: Int) {
        dataStore.edit { it[Keys.RETRY_INTERVAL_MIN] = minutes.coerceIn(5, 30) }
    }

    suspend fun updateVoiceSpeechRate(rate: Float) {
        dataStore.edit { it[Keys.VOICE_SPEECH_RATE] = rate.coerceIn(0.85f, 1.10f) }
    }

    suspend fun updateCustomAvatarUri(uri: String?) {
        dataStore.edit {
            if (uri == null) {
                it.remove(Keys.CUSTOM_AVATAR_URI)
            } else {
                it[Keys.CUSTOM_AVATAR_URI] = uri
            }
        }
    }
}
