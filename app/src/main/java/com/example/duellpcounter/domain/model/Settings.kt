package com.example.duellpcounter.domain.model

data class Settings(
    val defaultStartingLifePoints: Int = 8000,
    val lastSelectedStartingLifePoints: Int = 8000,
    // Haptics default off for the MVP to keep behavior quiet and battery-conscious.
    val hapticsEnabled: Boolean = false,
    val keepScreenAwake: Boolean = false,
    val language: AppLanguage = AppLanguage.ENGLISH
)
