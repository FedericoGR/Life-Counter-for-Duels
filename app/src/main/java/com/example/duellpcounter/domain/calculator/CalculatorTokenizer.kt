package com.example.duellpcounter.domain.calculator

import java.math.BigDecimal

internal object CalculatorTokenizer {
    fun tokenize(raw: String): CalculatorTokenizationResult {
        val tokens = mutableListOf<CalculatorToken>()
        var index = 0

        while (index < raw.length) {
            when (val char = raw[index]) {
                ' ', '\t', '\n', '\r' -> index++
                '+' -> {
                    tokens += CalculatorToken.Plus
                    index++
                }
                '-' -> {
                    tokens += CalculatorToken.Minus
                    index++
                }
                '*' -> {
                    tokens += CalculatorToken.Star
                    index++
                }
                '/' -> {
                    tokens += CalculatorToken.Slash
                    index++
                }
                '%' -> {
                    tokens += CalculatorToken.Percent
                    index++
                }
                '(' -> {
                    tokens += CalculatorToken.LeftParen
                    index++
                }
                ')' -> {
                    tokens += CalculatorToken.RightParen
                    index++
                }
                else -> {
                    if (char.isDigit() || char == '.') {
                        val numberResult = readNumber(raw, index)
                        when (numberResult) {
                            is NumberReadResult.Error -> {
                                return CalculatorTokenizationResult.Error(numberResult.message)
                            }
                            is NumberReadResult.Success -> {
                                tokens += CalculatorToken.Number(numberResult.value)
                                index = numberResult.nextIndex
                            }
                        }
                    } else {
                        return CalculatorTokenizationResult.Error("Invalid character '$char'.")
                    }
                }
            }
        }

        tokens += CalculatorToken.End
        return CalculatorTokenizationResult.Success(tokens)
    }

    private fun readNumber(raw: String, startIndex: Int): NumberReadResult {
        var index = startIndex
        var hasDigit = false
        var hasDot = false

        while (index < raw.length) {
            val char = raw[index]
            when {
                char.isDigit() -> {
                    hasDigit = true
                    index++
                }
                char == '.' && !hasDot -> {
                    hasDot = true
                    index++
                }
                char == '.' -> return NumberReadResult.Error("Malformed number.")
                else -> break
            }
        }

        if (!hasDigit) return NumberReadResult.Error("Malformed number.")

        val numberText = raw.substring(startIndex, index)
        val parsed = numberText.toBigDecimalOrNull()
            ?: return NumberReadResult.Error("Malformed number.")

        val value = if (index < raw.length && raw[index].isKiloSuffix()) {
            index++
            parsed.multiply(BigDecimal(1000))
        } else {
            parsed
        }

        return NumberReadResult.Success(value = value, nextIndex = index)
    }

    private fun Char.isKiloSuffix(): Boolean = this == 'k' || this == 'K'

    private sealed interface NumberReadResult {
        data class Success(
            val value: BigDecimal,
            val nextIndex: Int
        ) : NumberReadResult

        data class Error(
            val message: String
        ) : NumberReadResult
    }
}

internal sealed interface CalculatorTokenizationResult {
    data class Success(
        val tokens: List<CalculatorToken>
    ) : CalculatorTokenizationResult

    data class Error(
        val message: String
    ) : CalculatorTokenizationResult
}
