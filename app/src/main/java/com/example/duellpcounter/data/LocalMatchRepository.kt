package com.example.duellpcounter.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.duellpcounter.data.datastore.PersistenceMappers
import com.example.duellpcounter.data.datastore.appDataStore
import com.example.duellpcounter.domain.model.AppLanguage
import com.example.duellpcounter.domain.model.MatchState
import com.example.duellpcounter.domain.model.Settings
import com.example.duellpcounter.domain.rules.MatchEngine
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class LocalMatchRepository(
    private val dataStore: DataStore<Preferences>
) : MatchRepository {
    constructor(context: Context) : this(context.appDataStore)

    override val persistedMatchFlow: Flow<MatchState?> = dataStore.data
        .catch { throwable ->
            if (throwable is IOException) emit(emptyPreferences()) else throw throwable
        }
        .map { preferences ->
            preferences[Keys.MATCH_SNAPSHOT_JSON]?.let(PersistenceMappers::decodeMatchStateOrNull)
        }

    override val settingsFlow: Flow<Settings> = dataStore.data
        .catch { throwable ->
            if (throwable is IOException) emit(emptyPreferences()) else throw throwable
        }
        .map { preferences ->
            Settings(
                defaultStartingLifePoints = preferences[Keys.DEFAULT_STARTING_LIFE_POINTS]
                    .orValidPreset(defaultValue = MatchEngine.DEFAULT_STARTING_LIFE_POINTS),
                lastSelectedStartingLifePoints = preferences[Keys.LAST_SELECTED_STARTING_LIFE_POINTS]
                    .orValidPreset(defaultValue = MatchEngine.DEFAULT_STARTING_LIFE_POINTS),
                hapticsEnabled = preferences[Keys.HAPTICS_ENABLED] ?: false,
                keepScreenAwake = preferences[Keys.KEEP_SCREEN_AWAKE] ?: false,
                language = preferences[Keys.LANGUAGE].toAppLanguageOrDefault()
            )
        }

    override suspend fun saveMatch(matchState: MatchState) {
        dataStore.edit { preferences ->
            preferences[Keys.MATCH_SNAPSHOT_JSON] = PersistenceMappers.encodeMatchState(matchState)
        }
    }

    override suspend fun clearMatch() {
        dataStore.edit { preferences ->
            preferences.remove(Keys.MATCH_SNAPSHOT_JSON)
        }
    }

    override suspend fun saveSettings(settings: Settings) {
        dataStore.edit { preferences ->
            preferences[Keys.DEFAULT_STARTING_LIFE_POINTS] =
                settings.defaultStartingLifePoints.orValidPreset(MatchEngine.DEFAULT_STARTING_LIFE_POINTS)
            preferences[Keys.LAST_SELECTED_STARTING_LIFE_POINTS] =
                settings.lastSelectedStartingLifePoints.orValidPreset(MatchEngine.DEFAULT_STARTING_LIFE_POINTS)
            preferences[Keys.HAPTICS_ENABLED] = settings.hapticsEnabled
            preferences[Keys.KEEP_SCREEN_AWAKE] = settings.keepScreenAwake
            preferences[Keys.LANGUAGE] = settings.language.name
        }
    }

    private fun Int?.orValidPreset(defaultValue: Int): Int {
        val value = this ?: return defaultValue
        return if (value in MatchEngine.VALID_STARTING_LIFE_POINT_PRESETS) {
            value
        } else {
            defaultValue
        }
    }

    private fun String?.toAppLanguageOrDefault(): AppLanguage {
        val rawValue = this ?: return AppLanguage.ENGLISH
        return AppLanguage.entries.firstOrNull { it.name == rawValue } ?: AppLanguage.ENGLISH
    }

    private object Keys {
        val MATCH_SNAPSHOT_JSON = stringPreferencesKey("match_snapshot_json")
        val DEFAULT_STARTING_LIFE_POINTS = intPreferencesKey("default_starting_life_points")
        val LAST_SELECTED_STARTING_LIFE_POINTS = intPreferencesKey("last_selected_starting_life_points")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val KEEP_SCREEN_AWAKE = booleanPreferencesKey("keep_screen_awake")
        val LANGUAGE = stringPreferencesKey("language")
    }
}
