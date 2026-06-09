package com.example.duellpcounter.domain.model

data class LogEntry(
    val id: String,
    val timestampMillis: Long,
    val change: LifePointChange
)
