package com.example.duellpcounter.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.duellpcounter.domain.model.LifePointOperation
import com.example.duellpcounter.ui.AppStrings
import com.example.duellpcounter.ui.theme.AppColors

@Composable
fun CalculatorDisplay(
    input: String,
    operation: LifePointOperation,
    errorMessage: String?,
    strings: AppStrings,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val visibleInput = input.ifBlank { "0" }
    val operationLabel = strings.operationLabel(operation)
    val padding = if (compact) 8.dp else 12.dp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(AppColors.Surface)
            .semantics {
                contentDescription = "${strings.calculatorInput} $visibleInput. ${strings.mode} $operationLabel."
            }
            .padding(padding)
    ) {
        Text(
            text = operationLabel,
            color = AppColors.MutedText,
            style = MaterialTheme.typography.labelLarge
        )
        Text(
            text = visibleInput,
            color = Color.White,
            style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth()
        )
        AnimatedVisibility(
            visible = errorMessage != null,
            enter = fadeIn(animationSpec = tween(140)),
            exit = fadeOut(animationSpec = tween(140))
        ) {
            Text(
                text = errorMessage.orEmpty(),
                color = AppColors.ErrorText,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .padding(top = 6.dp)
                    .semantics {
                        contentDescription = "${strings.error}: $errorMessage"
                        liveRegion = LiveRegionMode.Polite
                    }
            )
        }
    }
}
