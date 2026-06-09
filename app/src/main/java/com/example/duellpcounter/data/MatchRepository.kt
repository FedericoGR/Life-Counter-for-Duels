package com.example.duellpcounter.data

import com.example.duellpcounter.domain.model.MatchState
import com.example.duellpcounter.domain.model.Settings
import kotlinx.coroutines.flow.Flow

interface MatchRepository {
    val persistedMatchFlow: Flow<MatchState?>
    val settingsFlow: Flow<Settings>

    suspend fun saveMatch(matchState: MatchState)
    suspend fun clearMatch()
    suspend fun saveSettings(settings: Settings)
}
