package com.example.duellpcounter.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.duellpcounter.ui.theme.AppColors

@Composable
fun PlayerPanel(
    name: String,
    lifePoints: Int,
    selected: Boolean,
    selectedLabel: String,
    lifePointsLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    large: Boolean = false
) {
    val borderColor = if (selected) AppColors.SelectedBorder else AppColors.Border
    val selectedText = if (selected) "$selectedLabel. " else ""
    val onClickWithHaptics = rememberHapticClick(onClick)

    Column(
        modifier = modifier
            .defaultMinSize(minHeight = if (large) 180.dp else 128.dp)
            .background(AppColors.Surface)
            .border(BorderStroke(if (selected) 2.dp else 1.dp, borderColor))
            .clickable(onClick = onClickWithHaptics)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = "$selectedText$name, $lifePoints $lifePointsLabel"
                stateDescription = if (selected) selectedLabel else name
            }
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = name,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        if (selected) {
            Text(
                text = selectedLabel.uppercase(),
                color = AppColors.MutedText,
                style = MaterialTheme.typography.labelSmall
            )
        }
        Text(
            text = lifePoints.toString(),
            color = Color.White,
            fontSize = if (large) 56.sp else 44.sp,
            lineHeight = if (large) 60.sp else 48.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
