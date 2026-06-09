package com.example.duellpcounter.domain.model

data class MatchState(
    val playerOne: Player,
    val playerTwo: Player,
    val startingLifePoints: Int,
    val log: List<LogEntry>,
    val historyCursor: Int,
    val createdAtMillis: Long
)
