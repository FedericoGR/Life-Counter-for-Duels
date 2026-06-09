package com.example.duellpcounter.data.datastore

import kotlinx.serialization.Serializable

@Serializable
data class PersistedSettings(
    val defaultStartingLifePoints: Int = 8000,
    val lastSelectedStartingLifePoints: Int = 8000,
    val hapticsEnabled: Boolean = false,
    val keepScreenAwake: Boolean = false,
    val language: String = "ENGLISH"
)
