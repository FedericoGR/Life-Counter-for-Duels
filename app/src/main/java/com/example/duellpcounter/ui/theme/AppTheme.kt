package com.example.duellpcounter.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkOnlyColorScheme = darkColorScheme(
    primary = Color.White,
    onPrimary = Color.Black,
    background = AppColors.TrueBlack,
    onBackground = Color.White,
    surface = AppColors.TrueBlack,
    onSurface = Color.White,
    surfaceVariant = AppColors.TrueBlack,
    onSurfaceVariant = Color.White,
    error = AppColors.ErrorText,
    onError = Color.Black
)

@Composable
fun DuelLpCounterTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkOnlyColorScheme,
        content = content
    )
}
