package com.example.duellpcounter.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.os.PowerManager
import android.view.HapticFeedbackConstants
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.duellpcounter.presentation.MatchUiEffect
import com.example.duellpcounter.presentation.MatchViewModel

@Composable
fun DuelApp(
    viewModelFactory: ViewModelProvider.Factory? = null
) {
    val viewModel = if (viewModelFactory != null) {
        viewModel<MatchViewModel>(factory = viewModelFactory)
    } else {
        viewModel()
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context.findActivity()
    val view = LocalView.current

    DisposableEffect(activity, uiState.settings.keepScreenAwake) {
        if (uiState.settings.keepScreenAwake) {
            activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }

        onDispose {
            if (uiState.settings.keepScreenAwake) {
                activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.uiEffects.collect { effect ->
            when (effect) {
                is MatchUiEffect.ShareText -> {
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, effect.text)
                    }
                    context.startActivity(
                        Intent.createChooser(sendIntent, effect.title)
                    )
                }
                MatchUiEffect.PerformHapticFeedback -> {
                    val powerManager = context.getSystemService(PowerManager::class.java)
                    if (powerManager?.isPowerSaveMode != true) {
                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    }
                }
            }
        }
    }

    DuelScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent
    )
}

private tailrec fun Context.findActivity(): Activity? {
    return when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}