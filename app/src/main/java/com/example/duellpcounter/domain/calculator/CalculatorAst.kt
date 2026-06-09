package com.example.duellpcounter.domain.calculator

import java.math.BigDecimal

internal sealed interface CalculatorAst {
    data class Number(
        val value: BigDecimal
    ) : CalculatorAst

    data class Percentage(
        val value: CalculatorAst
    ) : CalculatorAst

    data class Unary(
        val operator: CalculatorUnaryOperator,
        val expression: CalculatorAst
    ) : CalculatorAst

    data class Binary(
        val left: CalculatorAst,
        val operator: CalculatorBinaryOperator,
        val right: CalculatorAst
    ) : CalculatorAst
}

internal enum class CalculatorUnaryOperator {
    PLUS,
    MINUS
}

internal enum class CalculatorBinaryOperator {
    ADD,
    SUBTRACT,
    MULTIPLY,
    DIVIDE
}
