package com.aiphoto.mentor.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        val NGROK_URL_KEY = stringPreferencesKey("ngrok_url")
        const val DEFAULT_NGROK_URL = ""
        const val CRITIQUE_ENDPOINT = "/critique"

        val GRID_ENABLED_KEY = booleanPreferencesKey("grid_enabled")
        val COMPLETED_LESSONS_KEY = stringSetPreferencesKey("completed_lessons")
        const val DEFAULT_GRID_ENABLED = true
    }

    val ngrokUrl: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[NGROK_URL_KEY] ?: DEFAULT_NGROK_URL
        }

    suspend fun setNgrokUrl(url: String) {
        context.dataStore.edit { preferences ->
            preferences[NGROK_URL_KEY] = url.trim().trimEnd('/')
        }
    }

    suspend fun getFullCritiqueUrl(): String? {
        val baseUrl = context.dataStore.data.first()[NGROK_URL_KEY] ?: DEFAULT_NGROK_URL
        return if (baseUrl.isNotBlank()) {
            "$baseUrl$CRITIQUE_ENDPOINT"
        } else {
            null
        }
    }

    suspend fun clearNgrokUrl() {
        context.dataStore.edit { preferences ->
            preferences.remove(NGROK_URL_KEY)
        }
    }

    val gridEnabled: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[GRID_ENABLED_KEY] ?: DEFAULT_GRID_ENABLED
        }

    suspend fun setGridEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[GRID_ENABLED_KEY] = enabled
        }
    }

    val completedLessons: Flow<Set<String>> = context.dataStore.data
        .map { preferences ->
            preferences[COMPLETED_LESSONS_KEY] ?: emptySet()
        }

    suspend fun setCompletedLessons(lessonIds: List<String>) {
        context.dataStore.edit { preferences ->
            preferences[COMPLETED_LESSONS_KEY] = lessonIds.toSet()
        }
    }
}
