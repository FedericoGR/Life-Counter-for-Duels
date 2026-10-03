package com.example.duellpcounter.ui

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.duellpcounter.domain.model.AppLanguage
import com.example.duellpcounter.domain.model.PlayerId
import com.example.duellpcounter.presentation.MatchEvent
import com.example.duellpcounter.presentation.MatchUiState
import com.example.duellpcounter.ui.components.ActionControls
import com.example.duellpcounter.ui.components.CalculatorDisplay
import com.example.duellpcounter.ui.components.CalculatorKeypad
import com.example.duellpcounter.ui.components.DuelToolsControls
import com.example.duellpcounter.ui.components.LocalHapticsEnabled
import com.example.duellpcounter.ui.components.LogPreview
import com.example.duellpcounter.ui.components.PlayerPanel
import com.example.duellpcounter.ui.components.PresetControls
import com.example.duellpcounter.ui.components.ResetConfirmationDialog
import com.example.duellpcounter.ui.components.SettingsControls
import com.example.duellpcounter.ui.components.TextButtonBox
import com.example.duellpcounter.ui.theme.AppColors

@Composable
fun DuelScreen(
    uiState: MatchUiState,
    onEvent: (MatchEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val strings = uiState.settings.language.strings()
    var pendingResetLifePoints by rememberSaveable { mutableStateOf<Int?>(null) }

    CompositionLocalProvider(LocalHapticsEnabled provides uiState.settings.hapticsEnabled) {
        Box(modifier = modifier.fillMaxSize()) {
            if (isLandscape) {
                LandscapeDuelScreen(
                    uiState = uiState,
                    strings = strings,
                    onEvent = onEvent,
                    onPresetSelected = { pendingResetLifePoints = it },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                PortraitDuelScreen(
                    uiState = uiState,
                    strings = strings,
                    onEvent = onEvent,
                    onPresetSelected = { pendingResetLifePoints = it },
                    modifier = Modifier.fillMaxSize()
                )
            }

            pendingResetLifePoints?.let { startingLifePoints ->
                ResetConfirmationDialog(
                    startingLifePoints = startingLifePoints,
                    strings = strings,
                    onConfirm = {
                        onEvent(MatchEvent.ResetMatch(startingLifePoints))
                        pendingResetLifePoints = null
                    },
                    onCancel = { pendingResetLifePoints = null }
                )
            }
        }
    }
}

@Composable
private fun PortraitDuelScreen(
    uiState: MatchUiState,
    strings: AppStrings,
    onEvent: (MatchEvent) -> Unit,
    onPresetSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppColors.TrueBlack)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PlayerPanel(
                name = uiState.playerOneName.localizedDefaultPlayerName(strings),
                lifePoints = uiState.playerOneLifePoints,
                selected = uiState.selectedPlayer == PlayerId.PLAYER_ONE,
                selectedLabel = strings.selected,
                lifePointsLabel = strings.lifePoints,
                onClick = { onEvent(MatchEvent.SelectPlayer(PlayerId.PLAYER_ONE)) },
                modifier = Modifier.weight(1f)
            )
            PlayerPanel(
                name = uiState.playerTwoName.localizedDefaultPlayerName(strings),
                lifePoints = uiState.playerTwoLifePoints,
                selected = uiState.selectedPlayer == PlayerId.PLAYER_TWO,
                selectedLabel = strings.selected,
                lifePointsLabel = strings.lifePoints,
                onClick = { onEvent(MatchEvent.SelectPlayer(PlayerId.PLAYER_TWO)) },
                modifier = Modifier.weight(1f)
            )
        }

        CalculatorDisplay(
            input = uiState.calculatorInput.text,
            operation = uiState.selectedOperation,
            errorMessage = uiState.calculatorInput.errorMessage,
            strings = strings
        )

        CalculatorKeypad(
            operation = uiState.selectedOperation,
            strings = strings,
            onInput = { onEvent(MatchEvent.InputDigit(it)) },
            onClear = { onEvent(MatchEvent.ClearInput) },
            onOperationSelected = { onEvent(MatchEvent.SelectOperation(it)) },
            onHalve = {
                onEvent(MatchEvent.InputText("h"))
                onEvent(MatchEvent.SubmitCalculatorInput)
            },
            onSubmit = { onEvent(MatchEvent.SubmitCalculatorInput) }
        )

        ActionControls(
            canUndo = uiState.canUndo,
            canRedo = uiState.canRedo,
            strings = strings,
            onUndo = { onEvent(MatchEvent.Undo) },
            onRedo = { onEvent(MatchEvent.Redo) },
            onExport = { onEvent(MatchEvent.ExportMatch) }
        )

        DuelToolsControls(
            toolResultMessage = uiState.toolResultMessage,
            strings = strings,
            onRollDie = { onEvent(MatchEvent.RollDie) },
            onTossCoin = { onEvent(MatchEvent.TossCoin) }
        )

        PresetControls(
            selectedStartingLifePoints = uiState.startingLifePoints,
            strings = strings,
            onPresetSelected = onPresetSelected
        )

        SettingsControls(
            keepScreenAwake = uiState.settings.keepScreenAwake,
            hapticsEnabled = uiState.settings.hapticsEnabled,
            isLandscape = false,
            language = uiState.settings.language,
            strings = strings,
            onKeepScreenAwakeChanged = { onEvent(MatchEvent.SetKeepScreenAwake(it)) },
            onHapticsEnabledChanged = { onEvent(MatchEvent.SetHapticsEnabled(it)) },
            onToggleOrientation = { onEvent(MatchEvent.ToggleOrientation) },
            onLanguageChanged = { onEvent(MatchEvent.SetLanguage(it)) }
        )

        LogPreview(logEntries = uiState.logEntries, strings = strings)
        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
private fun LandscapeDuelScreen(
    uiState: MatchUiState,
    strings: AppStrings,
    onEvent: (MatchEvent) -> Unit,
    onPresetSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var calculatorOpen by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(uiState.appliedActionCount) {
        if (uiState.appliedActionCount > 0) {
            calculatorOpen = false
        }
    }

    Row(
        modifier = modifier
            .fillMaxSize()
            .background(AppColors.TrueBlack)
            .safeDrawingPadding()
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PlayerPanel(
            name = uiState.playerOneName.localizedDefaultPlayerName(strings),
            lifePoints = uiState.playerOneLifePoints,
            selected = uiState.selectedPlayer == PlayerId.PLAYER_ONE,
            selectedLabel = strings.selected,
            lifePointsLabel = strings.lifePoints,
            onClick = {
                onEvent(MatchEvent.SelectPlayer(PlayerId.PLAYER_ONE))
                calculatorOpen = true
            },
            large = true,
            modifier = Modifier
                .weight(1.1f)
                .fillMaxHeight()
        )

        Column(
            modifier = Modifier
                .weight(1.25f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AnimatedVisibility(
                visible = calculatorOpen,
                enter = fadeIn(animationSpec = tween(140)),
                exit = fadeOut(animationSpec = tween(140))
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButtonBox(
                        text = strings.closeCalculator,
                        contentDescription = strings.closeCalculatorDescription,
                        onClick = { calculatorOpen = false },
                        modifier = Modifier.fillMaxWidth()
                    )
                    CalculatorDisplay(
                        input = uiState.calculatorInput.text,
                        operation = uiState.selectedOperation,
                        errorMessage = uiState.calculatorInput.errorMessage,
                        strings = strings,
                        compact = true
                    )
                    CalculatorKeypad(
                        operation = uiState.selectedOperation,
                        strings = strings,
                        onInput = { onEvent(MatchEvent.InputDigit(it)) },
                        onClear = { onEvent(MatchEvent.ClearInput) },
                        onOperationSelected = { onEvent(MatchEvent.SelectOperation(it)) },
                        onHalve = {
                            onEvent(MatchEvent.InputText("h"))
                            onEvent(MatchEvent.SubmitCalculatorInput)
                        },
                        onSubmit = { onEvent(MatchEvent.SubmitCalculatorInput) },
                        buttonMinHeight = 40.dp,
                        verticalSpacing = 4.dp
                    )
                }
            }
            AnimatedVisibility(
                visible = !calculatorOpen,
                enter = fadeIn(animationSpec = tween(140)),
                exit = fadeOut(animationSpec = tween(140))
            ) {
                Text(
                    text = strings.tapPlayerToOpenCalculator,
                    color = Color.White,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = strings.tapPlayerToOpenCalculatorDescription }
                        .padding(vertical = 8.dp)
                )
            }

            ActionControls(
                canUndo = uiState.canUndo,
                canRedo = uiState.canRedo,
                strings = strings,
                onUndo = { onEvent(MatchEvent.Undo) },
                onRedo = { onEvent(MatchEvent.Redo) },
                onExport = { onEvent(MatchEvent.ExportMatch) }
            )

            DuelToolsControls(
                toolResultMessage = uiState.toolResultMessage,
                strings = strings,
                onRollDie = { onEvent(MatchEvent.RollDie) },
                onTossCoin = { onEvent(MatchEvent.TossCoin) }
            )

            PresetControls(
                selectedStartingLifePoints = uiState.startingLifePoints,
                strings = strings,
                onPresetSelected = onPresetSelected
            )

            SettingsControls(
                keepScreenAwake = uiState.settings.keepScreenAwake,
                hapticsEnabled = uiState.settings.hapticsEnabled,
                isLandscape = true,
                language = uiState.settings.language,
                strings = strings,
                onKeepScreenAwakeChanged = { onEvent(MatchEvent.SetKeepScreenAwake(it)) },
                onHapticsEnabledChanged = { onEvent(MatchEvent.SetHapticsEnabled(it)) },
                onToggleOrientation = { onEvent(MatchEvent.ToggleOrientation) },
                onLanguageChanged = { onEvent(MatchEvent.SetLanguage(it)) }
            )

            LogPreview(logEntries = uiState.logEntries, strings = strings)
        }

        PlayerPanel(
            name = uiState.playerTwoName.localizedDefaultPlayerName(strings),
            lifePoints = uiState.playerTwoLifePoints,
            selected = uiState.selectedPlayer == PlayerId.PLAYER_TWO,
            selectedLabel = strings.selected,
            lifePointsLabel = strings.lifePoints,
            onClick = {
                onEvent(MatchEvent.SelectPlayer(PlayerId.PLAYER_TWO))
                calculatorOpen = true
            },
            large = true,
            modifier = Modifier
                .weight(1.1f)
                .fillMaxHeight()
        )
    }
}

private fun String.localizedDefaultPlayerName(strings: AppStrings): String {
    return when (this) {
        "Player 1" -> strings.playerOne
        "Player 2" -> strings.playerTwo
        else -> this
    }
}
