package com.example.duellpcounter.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.duellpcounter.ui.AppStrings

@Composable
fun ActionControls(
    canUndo: Boolean,
    canRedo: Boolean,
    strings: AppStrings,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onExport: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ButtonSpacing)
    ) {
        TextButtonBox(
            text = strings.undo,
            enabled = canUndo,
            contentDescription = if (canUndo) strings.undoAvailable else strings.undoUnavailable,
            onClick = onUndo,
            modifier = Modifier.weight(1f)
        )
        TextButtonBox(
            text = strings.redo,
            enabled = canRedo,
            contentDescription = if (canRedo) strings.redoAvailable else strings.redoUnavailable,
            onClick = onRedo,
            modifier = Modifier.weight(1f)
        )
        TextButtonBox(
            text = strings.shareLog,
            contentDescription = strings.shareLogDescription,
            onClick = onExport,
            modifier = Modifier.weight(1f)
        )
    }
}
