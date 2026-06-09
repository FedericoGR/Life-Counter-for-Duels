package com.example.duellpcounter.ui.components

import android.content.Context
import android.os.PowerManager
import android.view.HapticFeedbackConstants
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView

internal val LocalHapticsEnabled = compositionLocalOf { false }

@Composable
internal fun rememberHapticClick(onClick: () -> Unit): () -> Unit {
    val context = LocalContext.current
    val view = LocalView.current
    val hapticsEnabled = LocalHapticsEnabled.current

    return remember(context, view, hapticsEnabled, onClick) {
        {
            if (hapticsEnabled && !context.isPowerSaveMode()) {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            }
            onClick()
        }
    }
}

private fun Context.isPowerSaveMode(): Boolean {
    return getSystemService(PowerManager::class.java)?.isPowerSaveMode == true
}