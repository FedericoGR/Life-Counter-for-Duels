package com.example.duellpcounter.domain.calculator

sealed interface CalculatorEvaluationResult {
    data class Amount(
        val amount: Int,
        val normalizedExpression: String
    ) : CalculatorEvaluationResult

    data class TargetLifePoints(
        val targetLifePoints: Int,
        val normalizedExpression: String
    ) : CalculatorEvaluationResult

    data class Error(
        val message: String
    ) : CalculatorEvaluationResult
}
