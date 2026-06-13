package com.example.duellpcounter.domain.rules

import com.example.duellpcounter.domain.model.LifePointChange
import com.example.duellpcounter.domain.model.LifePointChangeSource
import com.example.duellpcounter.domain.model.LifePointOperation
import com.example.duellpcounter.domain.model.LogEntry
import com.example.duellpcounter.domain.model.MatchState
import com.example.duellpcounter.domain.model.Player
import com.example.duellpcounter.domain.model.PlayerId

object MatchEngine {
    const val DEFAULT_STARTING_LIFE_POINTS = 8000
    val VALID_STARTING_LIFE_POINT_PRESETS = setOf(8000, 4000, 16000)

    fun createNewMatch(
        startingLifePoints: Int = DEFAULT_STARTING_LIFE_POINTS,
        timestampMillis: Long = 0L
    ): MatchState {
        val normalizedStartingLifePoints = normalizeStartingLifePoints(startingLifePoints)
        return MatchState(
            playerOne = Player(
                id = PlayerId.PLAYER_ONE,
                name = "Player 1",
                lifePoints = normalizedStartingLifePoints
            ),
            playerTwo = Player(
                id = PlayerId.PLAYER_TWO,
                name = "Player 2",
                lifePoints = normalizedStartingLifePoints
            ),
            startingLifePoints = normalizedStartingLifePoints,
            log = emptyList(),
            historyCursor = 0,
            createdAtMillis = timestampMillis
        )
    }

    fun applyChange(
        matchState: MatchState,
        playerId: PlayerId,
        operation: LifePointOperation,
        source: LifePointChangeSource = LifePointChangeSource.MANUAL,
        expression: String,
        resolvedAmount: Int,
        timestampMillis: Long = 0L,
        entryId: String = "log-${matchState.log.size + 1}"
    ): MatchState {
        val player = matchState.player(playerId)
        val resultLifePoints = calculateLifePoints(
            previousLifePoints = player.lifePoints,
            operation = operation,
            resolvedAmount = resolvedAmount
        )
        val change = LifePointChange(
            playerId = playerId,
            operation = operation,
            source = source,
            expression = expression,
            resolvedAmount = resolvedAmount,
            previousLifePoints = player.lifePoints,
            resultLifePoints = resultLifePoints
        )
        val activeLog = matchState.log.take(matchState.historyCursor)
        val updatedLog = activeLog + LogEntry(
            id = entryId,
            timestampMillis = timestampMillis,
            change = change
        )

        return matchState
            .withPlayerLifePoints(playerId, resultLifePoints)
            .copy(
                log = updatedLog,
                historyCursor = updatedLog.size
            )
    }

    fun undo(matchState: MatchState): MatchState {
        if (matchState.historyCursor <= 0) return matchState

        val entryToUndo = matchState.log[matchState.historyCursor - 1]
        return matchState
            .withPlayerLifePoints(
                playerId = entryToUndo.change.playerId,
                lifePoints = entryToUndo.change.previousLifePoints
            )
            .copy(historyCursor = matchState.historyCursor - 1)
    }

    fun redo(matchState: MatchState): MatchState {
        if (matchState.historyCursor >= matchState.log.size) return matchState

        val entryToRedo = matchState.log[matchState.historyCursor]
        return matchState
            .withPlayerLifePoints(
                playerId = entryToRedo.change.playerId,
                lifePoints = entryToRedo.change.resultLifePoints
            )
            .copy(historyCursor = matchState.historyCursor + 1)
    }

    /**
     * Starts a new clean match for MVP.
     *
     * This intentionally clears log/history instead of recording a RESET action. A logged reset can
     * be added later if product behavior needs reset to participate in undo/redo.
     */
    fun resetMatch(
        matchState: MatchState,
        startingLifePoints: Int = matchState.startingLifePoints,
        timestampMillis: Long = matchState.createdAtMillis
    ): MatchState = createNewMatch(
        startingLifePoints = startingLifePoints,
        timestampMillis = timestampMillis
    )

    private fun normalizeStartingLifePoints(startingLifePoints: Int): Int {
        // MVP-safe behavior: invalid presets fall back to the default instead of throwing.
        return if (startingLifePoints in VALID_STARTING_LIFE_POINT_PRESETS) {
            startingLifePoints
        } else {
            DEFAULT_STARTING_LIFE_POINTS
        }
    }

    private fun calculateLifePoints(
        previousLifePoints: Int,
        operation: LifePointOperation,
        resolvedAmount: Int
    ): Int {
        val rawResult = when (operation) {
            LifePointOperation.ADD -> previousLifePoints + resolvedAmount
            LifePointOperation.SUBTRACT -> previousLifePoints - resolvedAmount
            LifePointOperation.SET -> resolvedAmount
        }
        return rawResult.coerceAtLeast(0)
    }

    private fun MatchState.player(playerId: PlayerId): Player {
        return when (playerId) {
            PlayerId.PLAYER_ONE -> playerOne
            PlayerId.PLAYER_TWO -> playerTwo
        }
    }

    private fun MatchState.withPlayerLifePoints(
        playerId: PlayerId,
        lifePoints: Int
    ): MatchState {
        return when (playerId) {
            PlayerId.PLAYER_ONE -> copy(playerOne = playerOne.copy(lifePoints = lifePoints))
            PlayerId.PLAYER_TWO -> copy(playerTwo = playerTwo.copy(lifePoints = lifePoints))
        }
    }
}
