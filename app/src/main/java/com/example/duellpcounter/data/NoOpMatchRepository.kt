package com.example.duellpcounter.data

import com.example.duellpcounter.domain.model.MatchState
import com.example.duellpcounter.domain.model.Settings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

object NoOpMatchRepository : MatchRepository {
    override val persistedMatchFlow: Flow<MatchState?> = flowOf(null)
    override val settingsFlow: Flow<Settings> = flowOf(Settings())

    override suspend fun saveMatch(matchState: MatchState) = Unit
    override suspend fun clearMatch() = Unit
    override suspend fun saveSettings(settings: Settings) = Unit
}
