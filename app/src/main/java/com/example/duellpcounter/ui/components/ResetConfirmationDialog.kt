package com.example.duellpcounter.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.duellpcounter.ui.AppStrings
import com.example.duellpcounter.ui.theme.AppColors

@Composable
fun ResetConfirmationDialog(
    startingLifePoints: Int,
    strings: AppStrings,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    val message = strings.confirmNewMatchMessage.format(startingLifePoints)

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .background(AppColors.TrueBlack)
                .border(BorderStroke(1.dp, AppColors.Border))
                .semantics { paneTitle = strings.confirmNewMatchTitle }
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = strings.confirmNewMatchTitle,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = message,
                color = AppColors.MutedText,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Start
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ButtonSpacing)
            ) {
                TextButtonBox(
                    text = strings.cancel,
                    contentDescription = strings.cancel,
                    onClick = onCancel,
                    modifier = Modifier.weight(1f)
                )
                TextButtonBox(
                    text = strings.confirm,
                    contentDescription = "${strings.confirm}. ${strings.startNewMatchWith} $startingLifePoints ${strings.lifePoints}",
                    onClick = onConfirm,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
