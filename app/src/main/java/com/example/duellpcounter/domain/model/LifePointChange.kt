package com.example.duellpcounter.domain.model

data class LifePointChange(
    val playerId: PlayerId,
    val operation: LifePointOperation,
    val source: LifePointChangeSource,
    val expression: String,
    val resolvedAmount: Int,
    val previousLifePoints: Int,
    val resultLifePoints: Int
)
