package com.example.duellpcounter.data.datastore

import kotlinx.serialization.Serializable

@Serializable
data class PersistedMatchSnapshot(
    val playerOne: PersistedPlayer,
    val playerTwo: PersistedPlayer,
    val startingLifePoints: Int,
    val log: List<PersistedLogEntry>,
    val historyCursor: Int,
    val createdAtMillis: Long
)

@Serializable
data class PersistedPlayer(
    val id: String,
    val name: String,
    val lifePoints: Int
)

@Serializable
data class PersistedLogEntry(
    val id: String,
    val timestampMillis: Long,
    val change: PersistedLifePointChange
)

@Serializable
data class PersistedLifePointChange(
    val playerId: String,
    val operation: String,
    val source: String,
    val expression: String,
    val resolvedAmount: Int,
    val previousLifePoints: Int,
    val resultLifePoints: Int
)
