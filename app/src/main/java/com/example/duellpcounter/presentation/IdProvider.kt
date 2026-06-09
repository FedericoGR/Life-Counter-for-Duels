package com.example.duellpcounter.presentation

import java.util.concurrent.atomic.AtomicLong

fun interface IdProvider {
    fun nextId(): String
}

class IncrementingIdProvider(
    startAt: Long = 1L
) : IdProvider {
    private val nextValue = AtomicLong(startAt)

    override fun nextId(): String = "log-${nextValue.getAndIncrement()}"
}
