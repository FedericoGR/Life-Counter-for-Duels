package com.example.duellpcounter.domain.calculator

import java.math.BigDecimal

internal sealed interface CalculatorToken {
    data class Number(
        val value: BigDecimal
    ) : CalculatorToken

    data object Plus : CalculatorToken
    data object Minus : CalculatorToken
    data object Star : CalculatorToken
    data object Slash : CalculatorToken
    data object Percent : CalculatorToken
    data object LeftParen : CalculatorToken
    data object RightParen : CalculatorToken
    data object End : CalculatorToken
}
