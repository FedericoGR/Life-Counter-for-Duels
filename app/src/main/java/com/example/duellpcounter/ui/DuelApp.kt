package com.example.duellpcounter.ui

import android.app.Activity
import android.content.pm.ActivityInfo
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.res.Configuration
import android.os.PowerManager
import android.view.HapticFeedbackConstants
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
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
    var interactionCounter by remember { mutableIntStateOf(0) }
    var dimmedForInactivity by remember { mutableStateOf(false) }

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

    LaunchedEffect(interactionCounter) {
        dimmedForInactivity = false
        activity?.setWindowBrightness(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE)
        kotlinx.coroutines.delay(INACTIVITY_DIM_DELAY_MILLIS)
        dimmedForInactivity = true
        activity?.setWindowBrightness(DIMMED_WINDOW_BRIGHTNESS)
    }

    DisposableEffect(activity) {
        onDispose {
            activity?.setWindowBrightness(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE)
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
                MatchUiEffect.ToggleOrientation -> {
                    activity?.toggleRequestedOrientation()
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitPointerEvent(pass = PointerEventPass.Initial)
                    interactionCounter += 1
                }
            }
    ) {
        DuelScreen(
            uiState = uiState,
            onEvent = viewModel::onEvent
        )
        if (dimmedForInactivity) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = DIMMED_OVERLAY_ALPHA))
            )
        }
    }
}

private tailrec fun Context.findActivity(): Activity? {
    return when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}

private const val INACTIVITY_DIM_DELAY_MILLIS = 30_000L
private const val DIMMED_WINDOW_BRIGHTNESS = 0.08f
private const val DIMMED_OVERLAY_ALPHA = 0.72f

private fun Activity.setWindowBrightness(value: Float) {
    val attributes = window.attributes
    attributes.screenBrightness = value
    window.attributes = attributes
}

private fun Activity.toggleRequestedOrientation() {
    requestedOrientation = if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
        ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    } else {
        ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
    }
}
