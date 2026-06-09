package com.example.duellpcounter.domain.calculator

import com.example.duellpcounter.domain.model.LifePointOperation
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

object CalculatorEvaluator {
    private val intMin = BigDecimal(Int.MIN_VALUE)
    private val intMax = BigDecimal(Int.MAX_VALUE)

    /**
     * Evaluates user calculator input without mutating match state.
     *
     * Normal expressions produce Amount in ADD/SUBTRACT modes and TargetLifePoints in SET mode.
     * Shortcuts h and %n always produce TargetLifePoints and must be standalone. Percentage terms
     * are relative to currentLifePoints, are allowed inside arithmetic, and are invalid in SET mode.
     * Final decimal values truncate toward zero. Life point clamping stays in MatchEngine.
     */
    fun evaluate(
        expression: CalculatorExpression,
        currentLifePoints: Int,
        mode: LifePointOperation
    ): CalculatorEvaluationResult {
        val raw = expression.raw.trim()
        if (raw.isEmpty()) {
            return CalculatorEvaluationResult.Error("Expression is empty.")
        }

        evaluateShortcut(raw, currentLifePoints)?.let { return it }

        val tokens = when (val tokenization = CalculatorTokenizer.tokenize(raw)) {
            is CalculatorTokenizationResult.Success -> tokenization.tokens
            is CalculatorTokenizationResult.Error -> {
                return CalculatorEvaluationResult.Error(tokenization.message)
            }
        }

        val ast = when (val parseResult = CalculatorParser.parse(tokens)) {
            is CalculatorParseResult.Success -> parseResult.ast
            is CalculatorParseResult.Error -> {
                return CalculatorEvaluationResult.Error(parseResult.message)
            }
        }

        val value = when (val evaluated = evaluateAst(ast, currentLifePoints, mode)) {
            is Evaluation.Success -> evaluated.value
            is Evaluation.Error -> return CalculatorEvaluationResult.Error(evaluated.message)
        }

        val intValue = value.toIntTowardZero()
            ?: return CalculatorEvaluationResult.Error("Result is too large.")

        val normalizedExpression = normalize(raw)
        return when (mode) {
            LifePointOperation.ADD,
            LifePointOperation.SUBTRACT -> CalculatorEvaluationResult.Amount(
                amount = intValue,
                normalizedExpression = normalizedExpression
            )
            LifePointOperation.SET -> {
                if (intValue < 0) {
                    CalculatorEvaluationResult.Error("SET target cannot be negative.")
                } else {
                    CalculatorEvaluationResult.TargetLifePoints(
                        targetLifePoints = intValue,
                        normalizedExpression = normalizedExpression
                    )
                }
            }
        }
    }

    private fun evaluateShortcut(
        raw: String,
        currentLifePoints: Int
    ): CalculatorEvaluationResult? {
        if (raw.equals("h", ignoreCase = true)) {
            return CalculatorEvaluationResult.TargetLifePoints(
                targetLifePoints = currentLifePoints / 2,
                normalizedExpression = "h"
            )
        }

        if (raw.first().equals('h', ignoreCase = true)) {
            return CalculatorEvaluationResult.Error("Shortcut h must be standalone.")
        }

        if (!raw.startsWith("%")) return null

        val divisorText = raw.drop(1)
        if (!divisorText.matches(Regex("-?\\d+"))) {
            return CalculatorEvaluationResult.Error("Shortcut %n must be a standalone integer divisor.")
        }

        val divisor = divisorText.toIntOrNull()
            ?: return CalculatorEvaluationResult.Error("Shortcut divisor is too large.")

        if (divisor <= 0) {
            return CalculatorEvaluationResult.Error("Shortcut divisor must be greater than 0.")
        }

        return CalculatorEvaluationResult.TargetLifePoints(
            targetLifePoints = currentLifePoints / divisor,
            normalizedExpression = "%$divisor"
        )
    }

    private fun evaluateAst(
        ast: CalculatorAst,
        currentLifePoints: Int,
        mode: LifePointOperation
    ): Evaluation {
        return when (ast) {
            is CalculatorAst.Number -> Evaluation.Success(ast.value)
            is CalculatorAst.Percentage -> {
                if (mode == LifePointOperation.SET) {
                    Evaluation.Error("Percentage is not valid in SET mode.")
                } else {
                    val percentValue = when (val value = evaluateAst(ast.value, currentLifePoints, mode)) {
                        is Evaluation.Success -> value.value
                        is Evaluation.Error -> return value
                    }
                    Evaluation.Success(
                        BigDecimal(currentLifePoints)
                            .multiply(percentValue)
                            .divide(BigDecimal(100), MathContext.DECIMAL128)
                    )
                }
            }
            is CalculatorAst.Unary -> {
                val value = when (val result = evaluateAst(ast.expression, currentLifePoints, mode)) {
                    is Evaluation.Success -> result.value
                    is Evaluation.Error -> return result
                }
                when (ast.operator) {
                    CalculatorUnaryOperator.PLUS -> Evaluation.Success(value)
                    CalculatorUnaryOperator.MINUS -> Evaluation.Success(value.negate())
                }
            }
            is CalculatorAst.Binary -> {
                val left = when (val result = evaluateAst(ast.left, currentLifePoints, mode)) {
                    is Evaluation.Success -> result.value
                    is Evaluation.Error -> return result
                }
                val right = when (val result = evaluateAst(ast.right, currentLifePoints, mode)) {
                    is Evaluation.Success -> result.value
                    is Evaluation.Error -> return result
                }

                when (ast.operator) {
                    CalculatorBinaryOperator.ADD -> Evaluation.Success(left.add(right))
                    CalculatorBinaryOperator.SUBTRACT -> Evaluation.Success(left.subtract(right))
                    CalculatorBinaryOperator.MULTIPLY -> Evaluation.Success(left.multiply(right))
                    CalculatorBinaryOperator.DIVIDE -> {
                        if (right.compareTo(BigDecimal.ZERO) == 0) {
                            Evaluation.Error("Division by zero.")
                        } else {
                            Evaluation.Success(left.divide(right, MathContext.DECIMAL128))
                        }
                    }
                }
            }
        }
    }

    private fun BigDecimal.toIntTowardZero(): Int? {
        val truncated = setScale(0, RoundingMode.DOWN)
        if (truncated < intMin || truncated > intMax) return null
        return truncated.toInt()
    }

    private fun normalize(raw: String): String = raw.replace(Regex("\\s+"), " ")

    private sealed interface Evaluation {
        data class Success(
            val value: BigDecimal
        ) : Evaluation

        data class Error(
            val message: String
        ) : Evaluation
    }
}
