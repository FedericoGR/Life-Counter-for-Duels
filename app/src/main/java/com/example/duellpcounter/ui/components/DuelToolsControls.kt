package com.example.duellpcounter.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.duellpcounter.ui.AppStrings
import com.example.duellpcounter.ui.theme.AppColors

@Composable
fun DuelToolsControls(
    toolResultMessage: String?,
    strings: AppStrings,
    onRollDie: () -> Unit,
    onTossCoin: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .border(BorderStroke(1.dp, AppColors.Border))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = strings.toolsTitle,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() }
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(ButtonSpacing)
        ) {
            TextButtonBox(
                text = strings.dice,
                contentDescription = strings.rollDie,
                onClick = onRollDie,
                modifier = Modifier.weight(1f)
            )
            TextButtonBox(
                text = strings.coin,
                contentDescription = strings.tossCoin,
                onClick = onTossCoin,
                modifier = Modifier.weight(1f)
            )
        }
        Text(
            text = toolResultMessage ?: strings.noToolResult,
            color = if (toolResultMessage == null) AppColors.MutedText else Color.White,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = toolResultMessage ?: strings.noToolResult
                    liveRegion = LiveRegionMode.Polite
                }
        )
    }
}
