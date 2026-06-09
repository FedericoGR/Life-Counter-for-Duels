package com.example.duellpcounter.presentation

import com.example.duellpcounter.domain.model.LifePointOperation
import com.example.duellpcounter.domain.model.PlayerId
import com.example.duellpcounter.domain.model.AppLanguage

sealed interface MatchEvent {
    data class SelectPlayer(val playerId: PlayerId) : MatchEvent
    data class SelectOperation(val operation: LifePointOperation) : MatchEvent
    data class InputDigit(val value: String) : MatchEvent
    data class InputText(val value: String) : MatchEvent
    data object Backspace : MatchEvent
    data object ClearInput : MatchEvent
    data object SubmitCalculatorInput : MatchEvent
    data object Undo : MatchEvent
    data object Redo : MatchEvent
    data object ExportMatch : MatchEvent
    data object RollDie : MatchEvent
    data object TossCoin : MatchEvent
    data object ToggleOrientation : MatchEvent
    data class ResetMatch(val startingLifePoints: Int) : MatchEvent
    data class SelectStartingLifePoints(val startingLifePoints: Int) : MatchEvent
    data class SetKeepScreenAwake(val enabled: Boolean) : MatchEvent
    data class SetHapticsEnabled(val enabled: Boolean) : MatchEvent
    data class SetLanguage(val language: AppLanguage) : MatchEvent
    data object ClearError : MatchEvent
}
