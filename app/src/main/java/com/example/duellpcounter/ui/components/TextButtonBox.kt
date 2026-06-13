package com.example.duellpcounter.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.duellpcounter.ui.theme.AppColors

internal val ButtonSpacing = 6.dp

@Composable
internal fun TextButtonBox(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
    contentDescription: String = text,
    minHeight: Dp = 48.dp
) {
    val borderColor = when {
        selected -> AppColors.SelectedBorder
        enabled -> AppColors.Border
        else -> AppColors.DisabledBorder
    }
    val textColor = when {
        selected -> Color.White
        enabled -> Color.White
        else -> AppColors.DisabledText
    }
    val selectedPrefix = if (selected) "Selected. " else ""
    val onClickWithHaptics = rememberHapticClick(onClick)

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = minHeight)
            .border(BorderStroke(if (selected) 2.dp else 1.dp, borderColor))
            .clickable(enabled = enabled, onClick = onClickWithHaptics)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                this.contentDescription = selectedPrefix + contentDescription
                stateDescription = when {
                    !enabled -> "Disabled"
                    selected -> "Selected"
                    else -> "Not selected"
                }
                if (!enabled) disabled()
            }
            .padding(horizontal = 6.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (selected) "[$text]" else text,
            color = textColor,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
