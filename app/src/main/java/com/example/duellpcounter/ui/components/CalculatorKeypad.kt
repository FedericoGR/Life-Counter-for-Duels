package com.example.duellpcounter.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.duellpcounter.domain.model.LifePointOperation
import com.example.duellpcounter.ui.AppStrings

private val CalculatorRows = listOf(
    listOf("CLR", "7", "8", "9"),
    listOf("+", "4", "5", "6"),
    listOf("-", "1", "2", "3"),
    listOf("÷2", "0", "00", "000")
)

@Composable
fun CalculatorKeypad(
    operation: LifePointOperation,
    strings: AppStrings,
    onInput: (String) -> Unit,
    onClear: () -> Unit,
    onOperationSelected: (LifePointOperation) -> Unit,
    onHalve: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    buttonMinHeight: Dp = 48.dp,
    verticalSpacing: Dp = ButtonSpacing
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(verticalSpacing)
    ) {
        CalculatorRows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ButtonSpacing)
            ) {
                row.forEach { key ->
                    val action = when (key) {
                        "CLR" -> onClear
                        "+" -> ({ onOperationSelected(LifePointOperation.ADD) })
                        "-" -> ({ onOperationSelected(LifePointOperation.SUBTRACT) })
                        "÷2" -> onHalve
                        else -> ({ onInput(key) })
                    }
                    val text = when (key) {
                        "CLR" -> "CLR"
                        else -> key
                    }
                    val label = when (key) {
                        "CLR" -> strings.clear
                        "+" -> strings.selectAddMode
                        "-" -> strings.selectSubtractMode
                        "÷2" -> strings.halveLifePoints
                        else -> key
                    }
                    TextButtonBox(
                        text = text,
                        selected = when (key) {
                            "+" -> operation == LifePointOperation.ADD
                            "-" -> operation == LifePointOperation.SUBTRACT
                            else -> false
                        },
                        contentDescription = label,
                        onClick = action,
                        modifier = Modifier.weight(1f),
                        minHeight = buttonMinHeight
                    )
                }
            }
        }
        TextButtonBox(
            text = "=",
            contentDescription = "${strings.equals}. ${strings.apply} ${strings.operationLabel(operation)}",
            onClick = onSubmit,
            modifier = Modifier.fillMaxWidth(),
            minHeight = buttonMinHeight
        )
    }
}
