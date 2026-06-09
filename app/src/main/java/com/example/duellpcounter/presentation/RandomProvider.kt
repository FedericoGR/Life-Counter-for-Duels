package com.example.duellpcounter.presentation

import kotlin.random.Random

interface RandomProvider {
    fun nextDieRoll(): Int
    fun nextCoinIsHeads(): Boolean
}

object KotlinRandomProvider : RandomProvider {
    override fun nextDieRoll(): Int = Random.nextInt(from = 1, until = 7)

    override fun nextCoinIsHeads(): Boolean = Random.nextBoolean()
}