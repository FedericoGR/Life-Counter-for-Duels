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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.duellpcounter.domain.model.AppLanguage
import com.example.duellpcounter.ui.AppStrings
import com.example.duellpcounter.ui.theme.AppColors

@Composable
fun SettingsControls(
    keepScreenAwake: Boolean,
    hapticsEnabled: Boolean,
    isLandscape: Boolean,
    language: AppLanguage,
    strings: AppStrings,
    onKeepScreenAwakeChanged: (Boolean) -> Unit,
    onHapticsEnabledChanged: (Boolean) -> Unit,
    onToggleOrientation: () -> Unit,
    onLanguageChanged: (AppLanguage) -> Unit,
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
            text = strings.optionsTitle,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() }
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(ButtonSpacing)
        ) {
            TextButtonBox(
                text = "${strings.keepAwake} ${keepScreenAwake.onOffLabel(strings)}",
                selected = keepScreenAwake,
                contentDescription = "${strings.keepAwake} ${keepScreenAwake.onOffLabel(strings)}",
                onClick = { onKeepScreenAwakeChanged(!keepScreenAwake) },
                modifier = Modifier.weight(1f)
            )
            TextButtonBox(
                text = "${strings.haptics} ${hapticsEnabled.onOffLabel(strings)}",
                selected = hapticsEnabled,
                contentDescription = "${strings.haptics} ${hapticsEnabled.onOffLabel(strings)}",
                onClick = { onHapticsEnabledChanged(!hapticsEnabled) },
                modifier = Modifier.weight(1f)
            )
        }
        TextButtonBox(
            text = "${strings.orientation}: ${if (isLandscape) strings.switchToPortrait else strings.switchToLandscape}",
            contentDescription = "${strings.orientation}: ${if (isLandscape) strings.switchToPortrait else strings.switchToLandscape}",
            onClick = onToggleOrientation,
            modifier = Modifier.fillMaxWidth()
        )
        TextButtonBox(
            text = "${strings.language}: ${language.displayName(strings)}",
            contentDescription = "${strings.language}: ${language.displayName(strings)}",
            onClick = { onLanguageChanged(language.next()) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private fun Boolean.onOffLabel(strings: AppStrings): String = if (this) strings.on else strings.off

private fun AppLanguage.displayName(strings: AppStrings): String {
    return when (this) {
        AppLanguage.ENGLISH -> strings.english
        AppLanguage.SPANISH -> strings.spanish
    }
}

private fun AppLanguage.next(): AppLanguage {
    return when (this) {
        AppLanguage.ENGLISH -> AppLanguage.SPANISH
        AppLanguage.SPANISH -> AppLanguage.ENGLISH
    }
}
