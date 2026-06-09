package com.example.duellpcounter.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duellpcounter.data.MatchRepository
import com.example.duellpcounter.data.NoOpMatchRepository
import com.example.duellpcounter.domain.calculator.CalculatorEvaluationResult
import com.example.duellpcounter.domain.calculator.CalculatorEvaluator
import com.example.duellpcounter.domain.calculator.CalculatorExpression
import com.example.duellpcounter.domain.export.ExportFormatter
import com.example.duellpcounter.domain.model.AppLanguage
import com.example.duellpcounter.domain.model.LifePointChangeSource
import com.example.duellpcounter.domain.model.LifePointOperation
import com.example.duellpcounter.domain.model.LogEntry
import com.example.duellpcounter.domain.model.MatchState
import com.example.duellpcounter.domain.model.Settings
import com.example.duellpcounter.domain.rules.MatchEngine
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MatchViewModel(
    private val repository: MatchRepository = NoOpMatchRepository,
    private val timeProvider: TimeProvider = SystemTimeProvider,
    private val idProvider: IdProvider = IncrementingIdProvider(),
    private val randomProvider: RandomProvider = KotlinRandomProvider
) : ViewModel() {
    private var matchState: MatchState = MatchEngine.createNewMatch()

    private var selectedPlayer = matchState.playerOne.id
    private var selectedOperation = LifePointOperation.SUBTRACT
    private var calculatorInput = ""
    private var errorMessage: String? = null
    private var lastAppliedChangeMessage: String? = null
    private var toolResultMessage: String? = null
    private var appliedActionCount = 0
    private var settings: Settings = Settings()
    private var hasLocalCommittedAction = false

    private val _uiState = MutableStateFlow(toUiState())
    val uiState: StateFlow<MatchUiState> = _uiState.asStateFlow()
    private val _uiEffects = MutableSharedFlow<MatchUiEffect>(extraBufferCapacity = 1)
    val uiEffects: SharedFlow<MatchUiEffect> = _uiEffects

    init {
        viewModelScope.launch {
            settings = repository.settingsFlow.first()
            val restoredMatchState = repository.persistedMatchFlow.first()
            if (!hasLocalCommittedAction) {
                matchState = restoredMatchState
                    ?: MatchEngine.createNewMatch(
                        startingLifePoints = settings.lastSelectedStartingLifePoints,
                        timestampMillis = timeProvider.nowMillis()
                )
                selectedPlayer = matchState.playerOne.id
                selectedOperation = LifePointOperation.SUBTRACT
                calculatorInput = ""
                errorMessage = null
                lastAppliedChangeMessage = null
            }
            publishState()
        }
    }

    fun onEvent(event: MatchEvent) {
        when (event) {
            is MatchEvent.SelectPlayer -> {
                selectedPlayer = event.playerId
                errorMessage = null
            }
            is MatchEvent.SelectOperation -> {
                selectedOperation = event.operation
                errorMessage = null
            }
            is MatchEvent.InputDigit -> {
                calculatorInput += event.value
                errorMessage = null
            }
            is MatchEvent.InputText -> {
                calculatorInput = event.value
                errorMessage = null
            }
            MatchEvent.Backspace -> {
                calculatorInput = calculatorInput.dropLast(1)
                errorMessage = null
            }
            MatchEvent.ClearInput -> {
                calculatorInput = ""
                errorMessage = null
            }
            MatchEvent.SubmitCalculatorInput -> submitCalculatorInput()
            MatchEvent.Undo -> {
                val previousMatchState = matchState
                matchState = MatchEngine.undo(matchState)
                errorMessage = null
                lastAppliedChangeMessage = null
                if (matchState != previousMatchState) {
                    markLocalCommittedAction()
                    persistCurrentMatch()
                    emitHapticFeedbackIfEnabled()
                }
            }
            MatchEvent.Redo -> {
                val previousMatchState = matchState
                matchState = MatchEngine.redo(matchState)
                errorMessage = null
                lastAppliedChangeMessage = null
                if (matchState != previousMatchState) {
                    markLocalCommittedAction()
                    persistCurrentMatch()
                    emitHapticFeedbackIfEnabled()
                }
            }
            MatchEvent.ExportMatch -> {
                _uiEffects.tryEmit(
                    MatchUiEffect.ShareText(
                        text = ExportFormatter.formatPlainTextSummary(matchState),
                        title = "Share Duel Calculator Summary"
                    )
                )
            }
            MatchEvent.RollDie -> {
                toolResultMessage = when (settings.language) {
                    AppLanguage.ENGLISH -> "Dice: ${randomProvider.nextDieRoll()}"
                    AppLanguage.SPANISH -> "Dado: ${randomProvider.nextDieRoll()}"
                }
                emitHapticFeedbackIfEnabled()
            }
            MatchEvent.TossCoin -> {
                val heads = randomProvider.nextCoinIsHeads()
                toolResultMessage = when (settings.language) {
                    AppLanguage.ENGLISH -> if (heads) "Coin: Heads" else "Coin: Tails"
                    AppLanguage.SPANISH -> if (heads) "Moneda: Cara" else "Moneda: Cruz"
                }
                emitHapticFeedbackIfEnabled()
            }
            MatchEvent.ToggleOrientation -> {
                _uiEffects.tryEmit(MatchUiEffect.ToggleOrientation)
            }
            is MatchEvent.ResetMatch -> {
                matchState = MatchEngine.resetMatch(
                    matchState = matchState,
                    startingLifePoints = event.startingLifePoints,
                    timestampMillis = timeProvider.nowMillis()
                )
                selectedPlayer = matchState.playerOne.id
                calculatorInput = ""
                errorMessage = null
                lastAppliedChangeMessage = null
                settings = settings.copy(lastSelectedStartingLifePoints = matchState.startingLifePoints)
                markLocalCommittedAction()
                persistCurrentMatch()
                persistSettings()
                emitHapticFeedbackIfEnabled()
            }
            is MatchEvent.SelectStartingLifePoints -> {
                matchState = MatchEngine.resetMatch(
                    matchState = matchState,
                    startingLifePoints = event.startingLifePoints,
                    timestampMillis = timeProvider.nowMillis()
                )
                calculatorInput = ""
                errorMessage = null
                lastAppliedChangeMessage = null
                settings = settings.copy(lastSelectedStartingLifePoints = matchState.startingLifePoints)
                markLocalCommittedAction()
                persistCurrentMatch()
                persistSettings()
                emitHapticFeedbackIfEnabled()
            }
            is MatchEvent.SetKeepScreenAwake -> {
                settings = settings.copy(keepScreenAwake = event.enabled)
                persistSettings()
            }
            is MatchEvent.SetHapticsEnabled -> {
                settings = settings.copy(hapticsEnabled = event.enabled)
                persistSettings()
            }
            is MatchEvent.SetLanguage -> {
                settings = settings.copy(language = event.language)
                persistSettings()
            }
            MatchEvent.ClearError -> errorMessage = null
        }

        publishState()
    }

    private fun submitCalculatorInput() {
        val currentLifePoints = when (selectedPlayer) {
            matchState.playerOne.id -> matchState.playerOne.lifePoints
            matchState.playerTwo.id -> matchState.playerTwo.lifePoints
            else -> matchState.playerOne.lifePoints
        }

        when (
            val result = CalculatorEvaluator.evaluate(
                expression = CalculatorExpression(calculatorInput),
                currentLifePoints = currentLifePoints,
                mode = selectedOperation
            )
        ) {
            is CalculatorEvaluationResult.Amount -> applyAmount(result)
            is CalculatorEvaluationResult.TargetLifePoints -> applyTargetLifePoints(result)
            is CalculatorEvaluationResult.Error -> {
                errorMessage = result.message
                lastAppliedChangeMessage = null
                emitHapticFeedbackIfEnabled()
            }
        }
    }

    private fun applyAmount(result: CalculatorEvaluationResult.Amount) {
        if (selectedOperation == LifePointOperation.SET && result.amount < 0) {
            errorMessage = "SET target cannot be negative."
            lastAppliedChangeMessage = null
            emitHapticFeedbackIfEnabled()
            return
        }

        val operation = when (selectedOperation) {
            LifePointOperation.ADD -> LifePointOperation.ADD
            LifePointOperation.SUBTRACT -> LifePointOperation.SUBTRACT
            LifePointOperation.SET -> LifePointOperation.SET
        }

        applyChange(
            operation = operation,
            resolvedAmount = result.amount,
            normalizedExpression = result.normalizedExpression
        )
    }

    private fun applyTargetLifePoints(result: CalculatorEvaluationResult.TargetLifePoints) {
        applyChange(
            operation = LifePointOperation.SET,
            resolvedAmount = result.targetLifePoints,
            normalizedExpression = result.normalizedExpression
        )
    }

    private fun applyChange(
        operation: LifePointOperation,
        resolvedAmount: Int,
        normalizedExpression: String
    ) {
        matchState = MatchEngine.applyChange(
            matchState = matchState,
            playerId = selectedPlayer,
            operation = operation,
            source = LifePointChangeSource.CALCULATOR,
            expression = normalizedExpression,
            resolvedAmount = resolvedAmount,
            timestampMillis = timeProvider.nowMillis(),
            entryId = idProvider.nextId()
        )
        calculatorInput = ""
        errorMessage = null
        lastAppliedChangeMessage = "Applied $normalizedExpression"
        appliedActionCount += 1
        markLocalCommittedAction()
        persistCurrentMatch()
        emitHapticFeedbackIfEnabled()
    }

    private fun markLocalCommittedAction() {
        hasLocalCommittedAction = true
    }

    private fun persistCurrentMatch() {
        viewModelScope.launch {
            repository.saveMatch(matchState)
        }
    }

    private fun persistSettings() {
        viewModelScope.launch {
            repository.saveSettings(settings)
        }
    }

    private fun emitHapticFeedbackIfEnabled() {
        if (settings.hapticsEnabled) {
            _uiEffects.tryEmit(MatchUiEffect.PerformHapticFeedback)
        }
    }

    private fun publishState() {
        _uiState.value = toUiState()
    }

    private fun toUiState(): MatchUiState {
        return MatchUiState(
            playerOneName = matchState.playerOne.name,
            playerOneLifePoints = matchState.playerOne.lifePoints,
            playerTwoName = matchState.playerTwo.name,
            playerTwoLifePoints = matchState.playerTwo.lifePoints,
            selectedPlayer = selectedPlayer,
            selectedOperation = selectedOperation,
            calculatorInput = CalculatorInputState(
                text = calculatorInput,
                errorMessage = errorMessage
            ),
            canUndo = matchState.historyCursor > 0,
            canRedo = matchState.historyCursor < matchState.log.size,
            startingLifePoints = matchState.startingLifePoints,
            settings = SettingsUiState(
                keepScreenAwake = settings.keepScreenAwake,
                hapticsEnabled = settings.hapticsEnabled,
                language = settings.language
            ),
            logEntries = matchState.log.take(matchState.historyCursor).map { it.toUiState() },
            lastAppliedChangeMessage = lastAppliedChangeMessage,
            toolResultMessage = toolResultMessage,
            appliedActionCount = appliedActionCount
        )
    }

    private fun LogEntry.toUiState(): LogEntryUiState {
        return LogEntryUiState(
            id = id,
            timestampMillis = timestampMillis,
            playerId = change.playerId,
            operation = change.operation,
            expression = change.expression,
            previousLifePoints = change.previousLifePoints,
            resultLifePoints = change.resultLifePoints
        )
    }
}
