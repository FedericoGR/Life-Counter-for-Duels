package com.example.duellpcounter.presentation

sealed interface MatchUiEffect {
    data class ShareText(
        val text: String,
        val title: String
    ) : MatchUiEffect

    data object PerformHapticFeedback : MatchUiEffect

    data object ToggleOrientation : MatchUiEffect
}
