package com.example.duellpcounter.domain.calculator

import com.example.duellpcounter.domain.model.LifePointOperation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorEvaluatorTest {
    @Test
    fun evaluate_plainValue() {
        assertAmount(1200, evaluate("1200"))
    }

    @Test
    fun evaluate_unaryPlus() {
        assertAmount(500, evaluate("+500"))
    }

    @Test
    fun evaluate_unaryMinus() {
        assertAmount(-800, evaluate("-800"))
    }

    @Test
    fun evaluate_signedNegativeIsAmountInSubtractMode() {
        assertAmount(-800, evaluate("-800", mode = LifePointOperation.SUBTRACT))
    }

    @Test
    fun evaluate_normalExpressionInSetModeReturnsTarget() {
        assertTarget(1200, evaluate("1200", mode = LifePointOperation.SET))
    }

    @Test
    fun evaluate_zeroInSetModeReturnsTargetZero() {
        assertTarget(0, evaluate("0", mode = LifePointOperation.SET))
    }

    @Test
    fun evaluate_zeroInAddModeReturnsAmountZero() {
        assertAmount(0, evaluate("0", mode = LifePointOperation.ADD))
    }

    @Test
    fun evaluate_negativeZeroBehavesAsZero() {
        assertAmount(0, evaluate("-0", mode = LifePointOperation.ADD))
        assertTarget(0, evaluate("-0", mode = LifePointOperation.SET))
    }

    @Test
    fun evaluate_additionAndSubtraction() {
        assertAmount(350, evaluate("200 + 300 - 150"))
    }

    @Test
    fun evaluate_multiplicationAndParentheses() {
        assertAmount(900, evaluate("2*(400+50)"))
    }

    @Test
    fun evaluate_division() {
        assertAmount(250, evaluate("1000/4"))
    }

    @Test
    fun evaluate_decimalMultiplication() {
        assertAmount(2000, evaluate("8000*0.25"))
    }

    @Test
    fun evaluate_operatorPrecedence() {
        assertAmount(1400, evaluate("200 + 300 * 4"))
    }

    @Test
    fun evaluate_nestedParentheses() {
        assertAmount(21, evaluate("((2 + 5) * (10 - 7))"))
    }

    @Test
    fun evaluate_toleratesWhitespace() {
        assertAmount(350, evaluate("  200   +\t300\n-\r150  "))
    }

    @Test
    fun evaluate_lowercaseKSuffix() {
        assertAmount(1000, evaluate("1k"))
    }

    @Test
    fun evaluate_decimalKSuffix() {
        assertAmount(1500, evaluate("1.5k"))
    }

    @Test
    fun evaluate_uppercaseKSuffix() {
        assertAmount(2000, evaluate("2K"))
    }

    @Test
    fun evaluate_kSuffixInsideArithmetic() {
        assertAmount(1500, evaluate("1k + 500"))
    }

    @Test
    fun evaluate_decimalKSuffixInsideArithmetic() {
        assertAmount(2000, evaluate("1.5k + 500"))
    }

    @Test
    fun evaluate_kSuffixPercentageIsSupportedAsPercentValue() {
        assertAmount(80000, evaluate("1k%", currentLifePoints = 8000))
    }

    @Test
    fun evaluate_repeatedKSuffixReturnsError() {
        assertError(evaluate("1kk"))
    }

    @Test
    fun evaluate_percentageInAddMode() {
        assertAmount(4000, evaluate("50%", mode = LifePointOperation.ADD))
    }

    @Test
    fun evaluate_percentageInSubtractMode() {
        assertAmount(2000, evaluate("25%", mode = LifePointOperation.SUBTRACT))
    }

    @Test
    fun evaluate_percentageInSetModeReturnsError() {
        assertError(evaluate("50%", mode = LifePointOperation.SET))
    }

    @Test
    fun evaluate_negativePercentageInAddMode() {
        assertAmount(-4000, evaluate("-50%", mode = LifePointOperation.ADD))
    }

    @Test
    fun evaluate_positivePercentageInAddMode() {
        assertAmount(4000, evaluate("+50%", mode = LifePointOperation.ADD))
    }

    @Test
    fun evaluate_fullPercentageInSubtractMode() {
        assertAmount(8000, evaluate("100%", mode = LifePointOperation.SUBTRACT))
    }

    @Test
    fun evaluate_percentageAboveOneHundred() {
        assertAmount(12000, evaluate("150%", mode = LifePointOperation.ADD))
    }

    @Test
    fun evaluate_zeroPercentage() {
        assertAmount(0, evaluate("0%", mode = LifePointOperation.ADD))
    }

    @Test
    fun evaluate_percentageInsideArithmetic() {
        assertAmount(4500, evaluate("50% + 500"))
    }

    @Test
    fun evaluate_hShortcutHalvesEvenLifePoints() {
        assertTarget(4000, evaluate("h", currentLifePoints = 8000))
    }

    @Test
    fun evaluate_hShortcutHalvesOddLifePoints() {
        assertTarget(3999, evaluate("h", currentLifePoints = 7999))
    }

    @Test
    fun evaluate_hShortcutWithOneLifePointReturnsZero() {
        assertTarget(0, evaluate("h", currentLifePoints = 1))
    }

    @Test
    fun evaluate_percentTwoShortcutHalvesLifePoints() {
        assertTarget(4000, evaluate("%2", currentLifePoints = 8000))
    }

    @Test
    fun evaluate_percentThreeShortcutDividesLifePoints() {
        assertTarget(2666, evaluate("%3", currentLifePoints = 8000))
    }

    @Test
    fun evaluate_percentZeroShortcutReturnsError() {
        assertError(evaluate("%0"))
    }

    @Test
    fun evaluate_negativeShortcutDivisorReturnsError() {
        assertError(evaluate("%-2"))
    }

    @Test
    fun evaluate_percentOneShortcutReturnsCurrentLifePoints() {
        assertTarget(8000, evaluate("%1", currentLifePoints = 8000))
    }

    @Test
    fun evaluate_shortcutDivisorTooLargeReturnsError() {
        assertError(evaluate("%999999999999"))
    }

    @Test
    fun evaluate_percentOnlyReturnsError() {
        assertError(evaluate("%"))
    }

    @Test
    fun evaluate_percentShortcutWithLettersReturnsError() {
        assertError(evaluate("%abc"))
    }

    @Test
    fun evaluate_percentShortcutWithDecimalReturnsError() {
        assertError(evaluate("%2.5"))
    }

    @Test
    fun evaluate_percentShortcutWithWhitespaceReturnsError() {
        assertError(evaluate("% 2"))
    }

    @Test
    fun evaluate_hShortcutWithArithmeticReturnsError() {
        assertError(evaluate("h + 100"))
    }

    @Test
    fun evaluate_percentShortcutWithArithmeticReturnsError() {
        assertError(evaluate("%2 + 100"))
    }

    @Test
    fun evaluate_emptyInputReturnsError() {
        assertError(evaluate("   "))
    }

    @Test
    fun evaluate_invalidCharactersReturnError() {
        assertError(evaluate("100a"))
    }

    @Test
    fun evaluate_malformedNumberReturnsError() {
        assertError(evaluate("1..5"))
    }

    @Test
    fun evaluate_dotOnlyReturnsError() {
        assertError(evaluate("."))
    }

    @Test
    fun evaluate_malformedExpressionReturnsError() {
        assertError(evaluate("100 +"))
    }

    @Test
    fun evaluate_unmatchedParenthesesReturnError() {
        assertError(evaluate("(100 + 200"))
    }

    @Test
    fun evaluate_unmatchedParenthesesInNestedExpressionReturnError() {
        assertError(evaluate("2 * (3 + 4"))
    }

    @Test
    fun evaluate_unexpectedParenthesesOrderReturnsError() {
        assertError(evaluate("2 * )3("))
    }

    @Test
    fun evaluate_divisionByZeroReturnsError() {
        assertError(evaluate("1000 / 0"))
    }

    @Test
    fun evaluate_divisionByZeroFromExpressionReturnsError() {
        assertError(evaluate("2 / (1 - 1)"))
    }

    @Test
    fun evaluate_setNegativeTargetReturnsError() {
        assertError(evaluate("-800", mode = LifePointOperation.SET))
    }

    @Test
    fun evaluate_overflowReturnsError() {
        assertError(evaluate("999999999999999999999999999999999999 * 999999999999999"))
    }

    @Test
    fun evaluate_intMaxIsAccepted() {
        assertAmount(Int.MAX_VALUE, evaluate("2147483647"))
    }

    @Test
    fun evaluate_oneAboveIntMaxReturnsError() {
        assertError(evaluate("2147483648"))
    }

    @Test
    fun evaluate_tooLargeNumberReturnsError() {
        assertError(evaluate("999999999999999999999999"))
    }

    @Test
    fun evaluate_leadingDecimalIsSupported() {
        assertAmount(4000, evaluate(".5 * 8000"))
    }

    @Test
    fun evaluate_decimalResultTruncatesTowardZero() {
        assertAmount(333, evaluate("1000 / 3"))
    }

    @Test
    fun evaluate_decimalAdditionDeterministicallyTruncatesTowardZero() {
        assertAmount(0, evaluate("0.1 + 0.2"))
    }

    @Test
    fun evaluate_oneDividedByThreeDeterministicallyTruncatesTowardZero() {
        assertAmount(0, evaluate("1 / 3"))
    }

    @Test
    fun evaluate_divisionThenMultiplicationUsesBigDecimalThenTruncatesAtEnd() {
        assertAmount(2, evaluate("2 / 3 * 3"))
    }

    private fun evaluate(
        raw: String,
        currentLifePoints: Int = 8000,
        mode: LifePointOperation = LifePointOperation.ADD
    ): CalculatorEvaluationResult {
        return CalculatorEvaluator.evaluate(
            expression = CalculatorExpression(raw),
            currentLifePoints = currentLifePoints,
            mode = mode
        )
    }

    private fun assertAmount(
        expected: Int,
        result: CalculatorEvaluationResult
    ) {
        assertTrue(result is CalculatorEvaluationResult.Amount)
        assertEquals(expected, (result as CalculatorEvaluationResult.Amount).amount)
    }

    private fun assertTarget(
        expected: Int,
        result: CalculatorEvaluationResult
    ) {
        assertTrue(result is CalculatorEvaluationResult.TargetLifePoints)
        assertEquals(expected, (result as CalculatorEvaluationResult.TargetLifePoints).targetLifePoints)
    }

    private fun assertError(result: CalculatorEvaluationResult) {
        assertTrue(result is CalculatorEvaluationResult.Error)
        assertTrue((result as CalculatorEvaluationResult.Error).message.isNotBlank())
    }
}
