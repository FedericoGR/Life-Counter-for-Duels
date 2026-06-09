package com.example.duellpcounter.data.datastore

import com.example.duellpcounter.domain.model.LifePointChange
import com.example.duellpcounter.domain.model.LifePointChangeSource
import com.example.duellpcounter.domain.model.LifePointOperation
import com.example.duellpcounter.domain.model.LogEntry
import com.example.duellpcounter.domain.model.MatchState
import com.example.duellpcounter.domain.model.Player
import com.example.duellpcounter.domain.model.PlayerId
import com.example.duellpcounter.domain.model.AppLanguage
import com.example.duellpcounter.domain.model.Settings
import com.example.duellpcounter.domain.rules.MatchEngine
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object PersistenceMappers {
    private val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    fun encodeMatchState(matchState: MatchState): String {
        return json.encodeToString(matchState.toPersistedSnapshot())
    }

    fun decodeMatchStateOrNull(rawJson: String): MatchState? {
        return try {
            json.decodeFromString<PersistedMatchSnapshot>(rawJson).toMatchStateOrNull()
        } catch (_: IllegalArgumentException) {
            null
        } catch (_: SerializationException) {
            null
        }
    }

    fun MatchState.toPersistedSnapshot(): PersistedMatchSnapshot {
        return PersistedMatchSnapshot(
            playerOne = playerOne.toPersistedPlayer(),
            playerTwo = playerTwo.toPersistedPlayer(),
            startingLifePoints = startingLifePoints,
            log = log.map { it.toPersistedLogEntry() },
            historyCursor = historyCursor,
            createdAtMillis = createdAtMillis
        )
    }

    fun PersistedMatchSnapshot.toMatchStateOrNull(): MatchState? {
        if (startingLifePoints !in MatchEngine.VALID_STARTING_LIFE_POINT_PRESETS) return null
        if (historyCursor !in 0..log.size) return null

        val restoredPlayerOne = playerOne.toPlayerOrNull(expectedId = PlayerId.PLAYER_ONE)
            ?: return null
        val restoredPlayerTwo = playerTwo.toPlayerOrNull(expectedId = PlayerId.PLAYER_TWO)
            ?: return null
        val restoredLog = log.map { it.toLogEntryOrNull() ?: return null }

        return MatchState(
            playerOne = restoredPlayerOne,
            playerTwo = restoredPlayerTwo,
            startingLifePoints = startingLifePoints,
            log = restoredLog,
            historyCursor = historyCursor,
            createdAtMillis = createdAtMillis
        )
    }

    fun Settings.toPersistedSettings(): PersistedSettings {
        return PersistedSettings(
            defaultStartingLifePoints = defaultStartingLifePoints,
            lastSelectedStartingLifePoints = lastSelectedStartingLifePoints,
            hapticsEnabled = hapticsEnabled,
            keepScreenAwake = keepScreenAwake,
            language = language.name
        )
    }

    fun PersistedSettings.toSettings(): Settings {
        return Settings(
            defaultStartingLifePoints = defaultStartingLifePoints.validPresetOrDefault(),
            lastSelectedStartingLifePoints = lastSelectedStartingLifePoints.validPresetOrDefault(),
            hapticsEnabled = hapticsEnabled,
            keepScreenAwake = keepScreenAwake,
            language = enumValueOfOrNull<AppLanguage>(language) ?: AppLanguage.ENGLISH
        )
    }

    private fun Player.toPersistedPlayer(): PersistedPlayer {
        return PersistedPlayer(
            id = id.name,
            name = name,
            lifePoints = lifePoints
        )
    }

    private fun PersistedPlayer.toPlayerOrNull(expectedId: PlayerId): Player? {
        val restoredId = enumValueOfOrNull<PlayerId>(id) ?: return null
        if (restoredId != expectedId) return null
        return Player(
            id = restoredId,
            name = name,
            lifePoints = lifePoints
        )
    }

    private fun LogEntry.toPersistedLogEntry(): PersistedLogEntry {
        return PersistedLogEntry(
            id = id,
            timestampMillis = timestampMillis,
            change = change.toPersistedLifePointChange()
        )
    }

    private fun PersistedLogEntry.toLogEntryOrNull(): LogEntry? {
        return LogEntry(
            id = id,
            timestampMillis = timestampMillis,
            change = change.toLifePointChangeOrNull() ?: return null
        )
    }

    private fun LifePointChange.toPersistedLifePointChange(): PersistedLifePointChange {
        return PersistedLifePointChange(
            playerId = playerId.name,
            operation = operation.name,
            source = source.name,
            expression = expression,
            resolvedAmount = resolvedAmount,
            previousLifePoints = previousLifePoints,
            resultLifePoints = resultLifePoints
        )
    }

    private fun PersistedLifePointChange.toLifePointChangeOrNull(): LifePointChange? {
        return LifePointChange(
            playerId = enumValueOfOrNull<PlayerId>(playerId) ?: return null,
            operation = enumValueOfOrNull<LifePointOperation>(operation) ?: return null,
            source = enumValueOfOrNull<LifePointChangeSource>(source) ?: return null,
            expression = expression,
            resolvedAmount = resolvedAmount,
            previousLifePoints = previousLifePoints,
            resultLifePoints = resultLifePoints
        )
    }

    private fun Int.validPresetOrDefault(): Int {
        return if (this in MatchEngine.VALID_STARTING_LIFE_POINT_PRESETS) {
            this
        } else {
            MatchEngine.DEFAULT_STARTING_LIFE_POINTS
        }
    }

    private inline fun <reified T : Enum<T>> enumValueOfOrNull(name: String): T? {
        return enumValues<T>().firstOrNull { it.name == name }
    }
}
