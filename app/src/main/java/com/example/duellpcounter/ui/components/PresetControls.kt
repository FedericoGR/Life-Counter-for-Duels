package com.example.duellpcounter.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.duellpcounter.ui.AppStrings

private val StartingLifePointPresets = listOf(8000, 4000, 16000)

@Composable
fun PresetControls(
    selectedStartingLifePoints: Int,
    strings: AppStrings,
    onPresetSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ButtonSpacing)
    ) {
        StartingLifePointPresets.forEach { preset ->
            TextButtonBox(
                text = preset.toString(),
                selected = selectedStartingLifePoints == preset,
                contentDescription = "${strings.startNewMatchWith} $preset ${strings.lifePoints}",
                onClick = { onPresetSelected(preset) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}
