package com.example.duellpcounter.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.duellpcounter.domain.model.PlayerId
import com.example.duellpcounter.presentation.LogEntryUiState
import com.example.duellpcounter.ui.AppStrings
import com.example.duellpcounter.ui.theme.AppColors

@Composable
fun LogPreview(
    logEntries: List<LogEntryUiState>,
    strings: AppStrings,
    modifier: Modifier = Modifier
) {
    val latestEntries = logEntries.takeLast(4).asReversed()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .border(BorderStroke(1.dp, AppColors.Border))
            .semantics { contentDescription = strings.recentActionLog }
            .padding(12.dp)
    ) {
        Text(
            text = strings.recentLog,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() }
        )
        if (latestEntries.isEmpty()) {
            Text(
                text = strings.noActionsYet,
                color = AppColors.MutedText,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 6.dp)
            )
        } else {
            latestEntries.forEach { entry ->
                Text(
                    text = "${entry.playerLabel()} ${strings.operationLabel(entry.operation)} ${entry.expression}: " +
                        "${entry.previousLifePoints} -> ${entry.resultLifePoints}",
                    color = AppColors.MutedText,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

private fun LogEntryUiState.playerLabel(): String {
    return when (playerId) {
        PlayerId.PLAYER_ONE -> "P1"
        PlayerId.PLAYER_TWO -> "P2"
    }
}
