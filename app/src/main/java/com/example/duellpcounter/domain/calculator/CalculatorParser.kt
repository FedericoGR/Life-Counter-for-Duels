package com.example.duellpcounter.domain.calculator

internal object CalculatorParser {
    fun parse(tokens: List<CalculatorToken>): CalculatorParseResult {
        val parser = Parser(tokens)
        return parser.parse()
    }

    private class Parser(
        private val tokens: List<CalculatorToken>
    ) {
        private var current = 0

        fun parse(): CalculatorParseResult {
            val expression = parseExpression()
            if (expression is CalculatorParseResult.Error) return expression

            if (peek() != CalculatorToken.End) {
                return CalculatorParseResult.Error("Malformed expression.")
            }

            return expression
        }

        private fun parseExpression(): CalculatorParseResult {
            var expression = parseTerm().astOrReturn()
                ?: return lastError

            while (match(CalculatorToken.Plus) || match(CalculatorToken.Minus)) {
                val operator = if (previous() == CalculatorToken.Plus) {
                    CalculatorBinaryOperator.ADD
                } else {
                    CalculatorBinaryOperator.SUBTRACT
                }
                val right = parseTerm().astOrReturn()
                    ?: return lastError
                expression = CalculatorAst.Binary(expression, operator, right)
            }

            return CalculatorParseResult.Success(expression)
        }

        private fun parseTerm(): CalculatorParseResult {
            var expression = parseUnary().astOrReturn()
                ?: return lastError

            while (match(CalculatorToken.Star) || match(CalculatorToken.Slash)) {
                val operator = if (previous() == CalculatorToken.Star) {
                    CalculatorBinaryOperator.MULTIPLY
                } else {
                    CalculatorBinaryOperator.DIVIDE
                }
                val right = parseUnary().astOrReturn()
                    ?: return lastError
                expression = CalculatorAst.Binary(expression, operator, right)
            }

            return CalculatorParseResult.Success(expression)
        }

        private fun parseUnary(): CalculatorParseResult {
            if (match(CalculatorToken.Plus)) {
                val expression = parseUnary().astOrReturn()
                    ?: return lastError
                return CalculatorParseResult.Success(
                    CalculatorAst.Unary(CalculatorUnaryOperator.PLUS, expression)
                )
            }

            if (match(CalculatorToken.Minus)) {
                val expression = parseUnary().astOrReturn()
                    ?: return lastError
                return CalculatorParseResult.Success(
                    CalculatorAst.Unary(CalculatorUnaryOperator.MINUS, expression)
                )
            }

            return parsePrimary()
        }

        private fun parsePrimary(): CalculatorParseResult {
            val token = peek()

            if (token is CalculatorToken.Number) {
                advance()
                val number = CalculatorAst.Number(token.value)
                return if (match(CalculatorToken.Percent)) {
                    CalculatorParseResult.Success(CalculatorAst.Percentage(number))
                } else {
                    CalculatorParseResult.Success(number)
                }
            }

            if (match(CalculatorToken.LeftParen)) {
                val expression = parseExpression().astOrReturn()
                    ?: return lastError

                if (!match(CalculatorToken.RightParen)) {
                    return CalculatorParseResult.Error("Unmatched parentheses.")
                }

                return CalculatorParseResult.Success(expression)
            }

            return CalculatorParseResult.Error("Expected a number or parenthesized expression.")
        }

        private var lastError: CalculatorParseResult.Error =
            CalculatorParseResult.Error("Malformed expression.")

        private fun CalculatorParseResult.astOrReturn(): CalculatorAst? {
            return when (this) {
                is CalculatorParseResult.Success -> ast
                is CalculatorParseResult.Error -> {
                    lastError = this
                    null
                }
            }
        }

        private fun match(token: CalculatorToken): Boolean {
            if (peek() == token) {
                advance()
                return true
            }
            return false
        }

        private fun advance(): CalculatorToken {
            if (peek() != CalculatorToken.End) current++
            return previous()
        }

        private fun peek(): CalculatorToken = tokens.getOrElse(current) { CalculatorToken.End }

        private fun previous(): CalculatorToken = tokens[current - 1]
    }
}

internal sealed interface CalculatorParseResult {
    data class Success(
        val ast: CalculatorAst
    ) : CalculatorParseResult

    data class Error(
        val message: String
    ) : CalculatorParseResult
}
