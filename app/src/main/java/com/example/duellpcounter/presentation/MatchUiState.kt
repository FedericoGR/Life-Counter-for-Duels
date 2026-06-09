package com.example.duellpcounter.presentation

import com.example.duellpcounter.domain.model.LifePointOperation
import com.example.duellpcounter.domain.model.PlayerId
import com.example.duellpcounter.domain.model.AppLanguage

/**
 * Immutable screen state for future Compose UI.
 *
 * Keep generated time/ids and other side effects outside composables so UI collection does not
 * trigger unnecessary recomposition, background work, timers, network work, or random generation.
 */
data class MatchUiState(
    val playerOneName: String = "Player 1",
    val playerOneLifePoints: Int = 8000,
    val playerTwoName: String = "Player 2",
    val playerTwoLifePoints: Int = 8000,
    val selectedPlayer: PlayerId = PlayerId.PLAYER_ONE,
    val selectedOperation: LifePointOperation = LifePointOperation.SUBTRACT,
    val calculatorInput: CalculatorInputState = CalculatorInputState(),
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val startingLifePoints: Int = 8000,
    val settings: SettingsUiState = SettingsUiState(),
    val logEntries: List<LogEntryUiState> = emptyList(),
    val lastAppliedChangeMessage: String? = null,
    val toolResultMessage: String? = null,
    val appliedActionCount: Int = 0
)

data class SettingsUiState(
    val keepScreenAwake: Boolean = false,
    val hapticsEnabled: Boolean = false,
    val language: AppLanguage = AppLanguage.ENGLISH
)

data class LogEntryUiState(
    val id: String,
    val timestampMillis: Long,
    val playerId: PlayerId,
    val operation: LifePointOperation,
    val expression: String,
    val previousLifePoints: Int,
    val resultLifePoints: Int
)
