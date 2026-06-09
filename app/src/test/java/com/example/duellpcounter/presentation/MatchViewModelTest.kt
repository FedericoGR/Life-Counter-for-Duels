package com.example.duellpcounter.presentation

import com.example.duellpcounter.data.MatchRepository
import com.example.duellpcounter.domain.model.AppLanguage
import com.example.duellpcounter.domain.model.LifePointOperation
import com.example.duellpcounter.domain.model.MatchState
import com.example.duellpcounter.domain.model.PlayerId
import com.example.duellpcounter.domain.model.Settings
import com.example.duellpcounter.domain.rules.MatchEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MatchViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun initialUiState_hasTwoPlayersAt8000() {
        val viewModel = createViewModel()

        val state = viewModel.state

        assertEquals("Player 1", state.playerOneName)
        assertEquals(8000, state.playerOneLifePoints)
        assertEquals("Player 2", state.playerTwoName)
        assertEquals(8000, state.playerTwoLifePoints)
        assertEquals(PlayerId.PLAYER_ONE, state.selectedPlayer)
        assertEquals(LifePointOperation.SUBTRACT, state.selectedOperation)
        assertFalse(state.settings.keepScreenAwake)
        assertFalse(state.settings.hapticsEnabled)
        assertEquals(AppLanguage.ENGLISH, state.settings.language)
        assertFalse(state.canUndo)
        assertFalse(state.canRedo)
    }

    @Test
    fun selectPlayer_changesSelectedPlayer() {
        val viewModel = createViewModel()

        viewModel.onEvent(MatchEvent.SelectPlayer(PlayerId.PLAYER_TWO))

        assertEquals(PlayerId.PLAYER_TWO, viewModel.state.selectedPlayer)
    }

    @Test
    fun selectOperation_changesMode() {
        val viewModel = createViewModel()

        viewModel.onEvent(MatchEvent.SelectOperation(LifePointOperation.SUBTRACT))

        assertEquals(LifePointOperation.SUBTRACT, viewModel.state.selectedOperation)
    }

    @Test
    fun inputText_updatesCalculatorInput() {
        val viewModel = createViewModel()

        viewModel.onEvent(MatchEvent.InputText("500"))

        assertEquals("500", viewModel.state.calculatorInput.text)
    }

    @Test
    fun inputDigit_appendsCalculatorInput() {
        val viewModel = createViewModel()

        viewModel.onEvent(MatchEvent.InputDigit("5"))
        viewModel.onEvent(MatchEvent.InputDigit("0"))

        assertEquals("50", viewModel.state.calculatorInput.text)
    }

    @Test
    fun clearInput_clearsCalculatorInput() {
        val viewModel = createViewModel()
        viewModel.onEvent(MatchEvent.InputText("500"))

        viewModel.onEvent(MatchEvent.ClearInput)

        assertEquals("", viewModel.state.calculatorInput.text)
    }

    @Test
    fun backspace_removesLastCharacter() {
        val viewModel = createViewModel()
        viewModel.onEvent(MatchEvent.InputText("500"))

        viewModel.onEvent(MatchEvent.Backspace)

        assertEquals("50", viewModel.state.calculatorInput.text)
    }

    @Test
    fun submitAdd_changesPlayerOneLifePoints() {
        val viewModel = createViewModel()
        viewModel.onEvent(MatchEvent.SelectOperation(LifePointOperation.ADD))

        viewModel.submit("500")

        assertEquals(8500, viewModel.state.playerOneLifePoints)
        assertTrue(viewModel.state.canUndo)
        assertFalse(viewModel.state.canRedo)
    }

    @Test
    fun submitSubtract_changesPlayerOneLifePoints() {
        val viewModel = createViewModel()
        viewModel.onEvent(MatchEvent.SelectOperation(LifePointOperation.SUBTRACT))

        viewModel.submit("500")

        assertEquals(7500, viewModel.state.playerOneLifePoints)
    }

    @Test
    fun submitSet_changesPlayerOneLifePoints() {
        val viewModel = createViewModel()
        viewModel.onEvent(MatchEvent.SelectOperation(LifePointOperation.SET))

        viewModel.submit("500")

        assertEquals(500, viewModel.state.playerOneLifePoints)
    }

    @Test
    fun submitPercentageInAdd_changesLifePoints() {
        val viewModel = createViewModel()
        viewModel.onEvent(MatchEvent.SelectOperation(LifePointOperation.ADD))

        viewModel.submit("50%")

        assertEquals(12000, viewModel.state.playerOneLifePoints)
    }

    @Test
    fun submitPercentageInSubtract_changesLifePoints() {
        val viewModel = createViewModel()
        viewModel.onEvent(MatchEvent.SelectOperation(LifePointOperation.SUBTRACT))

        viewModel.submit("50%")

        assertEquals(4000, viewModel.state.playerOneLifePoints)
    }

    @Test
    fun submitPercentageInSet_showsErrorAndDoesNotMutateLifePoints() {
        val viewModel = createViewModel()
        viewModel.onEvent(MatchEvent.SelectOperation(LifePointOperation.SET))

        viewModel.submit("50%")

        assertEquals(8000, viewModel.state.playerOneLifePoints)
        assertNotNull(viewModel.state.calculatorInput.errorMessage)
        assertEquals("50%", viewModel.state.calculatorInput.text)
    }

    @Test
    fun submitHShortcut_setsTargetLifePoints() {
        val viewModel = createViewModel()

        viewModel.submit("h")

        assertEquals(4000, viewModel.state.playerOneLifePoints)
        assertEquals(LifePointOperation.SET, viewModel.state.logEntries.single().operation)
        assertEquals("h", viewModel.state.logEntries.single().expression)
    }

    @Test
    fun submitDivideShortcut_setsTargetLifePoints() {
        val viewModel = createViewModel()

        viewModel.submit("%3")

        assertEquals(2666, viewModel.state.playerOneLifePoints)
        assertEquals(LifePointOperation.SET, viewModel.state.logEntries.single().operation)
    }

    @Test
    fun invalidExpression_showsErrorPreservesInputAndDoesNotMutateMatch() {
        val viewModel = createViewModel()

        viewModel.submit("500 +")

        assertEquals(8000, viewModel.state.playerOneLifePoints)
        assertEquals("500 +", viewModel.state.calculatorInput.text)
        assertNotNull(viewModel.state.calculatorInput.errorMessage)
        assertFalse(viewModel.state.canUndo)
    }

    @Test
    fun successfulSubmit_clearsInput() {
        val viewModel = createViewModel()

        viewModel.submit("500")

        assertEquals("", viewModel.state.calculatorInput.text)
        assertEquals(null, viewModel.state.calculatorInput.errorMessage)
    }

    @Test
    fun undo_updatesLifePointsAndUndoRedoFlags() {
        val viewModel = createViewModel()
        viewModel.submit("500")

        viewModel.onEvent(MatchEvent.Undo)

        assertEquals(8000, viewModel.state.playerOneLifePoints)
        assertFalse(viewModel.state.canUndo)
        assertTrue(viewModel.state.canRedo)
    }

    @Test
    fun redo_updatesLifePointsAndUndoRedoFlags() {
        val viewModel = createViewModel()
        viewModel.onEvent(MatchEvent.SelectOperation(LifePointOperation.ADD))
        viewModel.submit("500")
        viewModel.onEvent(MatchEvent.Undo)

        viewModel.onEvent(MatchEvent.Redo)

        assertEquals(8500, viewModel.state.playerOneLifePoints)
        assertTrue(viewModel.state.canUndo)
        assertFalse(viewModel.state.canRedo)
    }

    @Test
    fun newSubmitAfterUndo_truncatesRedo() {
        val viewModel = createViewModel()
        viewModel.onEvent(MatchEvent.SelectOperation(LifePointOperation.ADD))
        viewModel.submit("500")
        viewModel.submit("200")
        viewModel.onEvent(MatchEvent.Undo)

        viewModel.submit("100")

        assertEquals(8600, viewModel.state.playerOneLifePoints)
        assertTrue(viewModel.state.canUndo)
        assertFalse(viewModel.state.canRedo)
        assertEquals(2, viewModel.state.logEntries.size)
        assertEquals("100", viewModel.state.logEntries.last().expression)
    }

    @Test
    fun playerTwoChanges_doNotAffectPlayerOne() {
        val viewModel = createViewModel()
        viewModel.onEvent(MatchEvent.SelectOperation(LifePointOperation.ADD))
        viewModel.onEvent(MatchEvent.SelectPlayer(PlayerId.PLAYER_TWO))

        viewModel.submit("500")

        assertEquals(8000, viewModel.state.playerOneLifePoints)
        assertEquals(8500, viewModel.state.playerTwoLifePoints)
    }

    @Test
    fun resetMatch_createsCleanMatchAtPresetAndClearsHistory() {
        val viewModel = createViewModel()
        viewModel.submit("500")

        viewModel.onEvent(MatchEvent.ResetMatch(4000))

        assertEquals(4000, viewModel.state.startingLifePoints)
        assertEquals(4000, viewModel.state.playerOneLifePoints)
        assertEquals(4000, viewModel.state.playerTwoLifePoints)
        assertTrue(viewModel.state.logEntries.isEmpty())
        assertFalse(viewModel.state.canUndo)
        assertFalse(viewModel.state.canRedo)
    }

    @Test
    fun resetMatch_invalidPresetFallsBackTo8000() {
        val viewModel = createViewModel()

        viewModel.onEvent(MatchEvent.ResetMatch(1234))

        assertEquals(8000, viewModel.state.startingLifePoints)
        assertEquals(8000, viewModel.state.playerOneLifePoints)
        assertEquals(8000, viewModel.state.playerTwoLifePoints)
    }

    @Test
    fun signedNegativeInAddMode_reducesLifePoints() {
        val viewModel = createViewModel()
        viewModel.onEvent(MatchEvent.SelectOperation(LifePointOperation.ADD))

        viewModel.submit("-800")

        assertEquals(7200, viewModel.state.playerOneLifePoints)
    }

    @Test
    fun signedNegativeInSubtractMode_increasesLifePoints() {
        val viewModel = createViewModel()
        viewModel.onEvent(MatchEvent.SelectOperation(LifePointOperation.SUBTRACT))

        viewModel.submit("-800")

        assertEquals(8800, viewModel.state.playerOneLifePoints)
    }

    @Test
    fun signedNegativeInSetMode_isInvalid() {
        val viewModel = createViewModel()
        viewModel.onEvent(MatchEvent.SelectOperation(LifePointOperation.SET))

        viewModel.submit("-800")

        assertEquals(8000, viewModel.state.playerOneLifePoints)
        assertNotNull(viewModel.state.calculatorInput.errorMessage)
    }

    @Test
    fun timestampAndIdProviders_areDeterministicInTests() {
        val viewModel = createViewModel(
            timeProvider = FakeTimeProvider(100L, 200L),
            idProvider = FakeIdProvider("entry-a")
        )
        viewModel.onEvent(MatchEvent.SelectOperation(LifePointOperation.ADD))

        viewModel.submit("500")

        val entry = viewModel.state.logEntries.single()
        assertEquals("entry-a", entry.id)
        assertEquals(200L, entry.timestampMillis)
    }

    @Test
    fun restoresPersistedMatchOnStartup() {
        val persistedMatch = MatchEngine.applyChange(
            matchState = MatchEngine.createNewMatch(timestampMillis = 10L),
            playerId = PlayerId.PLAYER_ONE,
            operation = LifePointOperation.ADD,
            expression = "500",
            resolvedAmount = 500,
            timestampMillis = 20L,
            entryId = "persisted-entry"
        )
        val repository = FakeMatchRepository(persistedMatch = persistedMatch)

        val viewModel = createViewModel(repository = repository)

        assertEquals(8500, viewModel.state.playerOneLifePoints)
        assertEquals("persisted-entry", viewModel.state.logEntries.single().id)
        assertTrue(viewModel.state.canUndo)
    }

    @Test
    fun successfulSubmitPersistsMatchButNotCalculatorInput() {
        val repository = FakeMatchRepository()
        val viewModel = createViewModel(repository = repository)
        viewModel.onEvent(MatchEvent.SelectOperation(LifePointOperation.ADD))

        viewModel.submit("500")

        val savedMatch = repository.savedMatches.single()
        assertEquals(8500, savedMatch.playerOne.lifePoints)
        assertEquals(1, savedMatch.log.size)
        assertEquals("", viewModel.state.calculatorInput.text)
    }

    @Test
    fun resetPersistsMatchAndLastSelectedStartingLifePoints() {
        val repository = FakeMatchRepository()
        val viewModel = createViewModel(repository = repository)

        viewModel.onEvent(MatchEvent.ResetMatch(4000))

        assertEquals(4000, repository.savedMatches.single().startingLifePoints)
        assertEquals(4000, repository.savedSettings.single().lastSelectedStartingLifePoints)
    }

    @Test
    fun settingsAreLoadedIntoUiState() {
        val settings = Settings(
            keepScreenAwake = true,
            hapticsEnabled = true,
            language = AppLanguage.SPANISH
        )
        val viewModel = createViewModel(repository = FakeMatchRepository(settings = settings))

        assertTrue(viewModel.state.settings.keepScreenAwake)
        assertTrue(viewModel.state.settings.hapticsEnabled)
        assertEquals(AppLanguage.SPANISH, viewModel.state.settings.language)
    }

    @Test
    fun togglingKeepScreenAwakeUpdatesUiAndSavesSettingsOnly() {
        val repository = FakeMatchRepository()
        val viewModel = createViewModel(repository = repository)
        viewModel.onEvent(MatchEvent.InputText("500"))

        viewModel.onEvent(MatchEvent.SetKeepScreenAwake(true))

        assertTrue(viewModel.state.settings.keepScreenAwake)
        assertEquals("500", viewModel.state.calculatorInput.text)
        assertTrue(repository.savedMatches.isEmpty())
        assertEquals(1, repository.savedSettings.size)
        assertTrue(repository.savedSettings.single().keepScreenAwake)
    }

    @Test
    fun togglingHapticsUpdatesUiAndSavesSettingsOnly() {
        val repository = FakeMatchRepository()
        val viewModel = createViewModel(repository = repository)
        viewModel.onEvent(MatchEvent.SelectOperation(LifePointOperation.ADD))
        viewModel.submit("500")
        val logEntriesBefore = viewModel.state.logEntries
        repository.savedMatches.clear()

        viewModel.onEvent(MatchEvent.SetHapticsEnabled(true))

        assertTrue(viewModel.state.settings.hapticsEnabled)
        assertEquals(logEntriesBefore, viewModel.state.logEntries)
        assertTrue(repository.savedMatches.isEmpty())
        assertEquals(1, repository.savedSettings.size)
        assertTrue(repository.savedSettings.single().hapticsEnabled)
    }

    @Test
    fun changingLanguageUpdatesUiAndSavesSettingsOnly() {
        val repository = FakeMatchRepository()
        val viewModel = createViewModel(repository = repository)
        viewModel.onEvent(MatchEvent.InputText("500"))

        viewModel.onEvent(MatchEvent.SetLanguage(AppLanguage.SPANISH))

        assertEquals(AppLanguage.SPANISH, viewModel.state.settings.language)
        assertEquals("500", viewModel.state.calculatorInput.text)
        assertTrue(repository.savedMatches.isEmpty())
        assertEquals(1, repository.savedSettings.size)
        assertEquals(AppLanguage.SPANISH, repository.savedSettings.single().language)
    }

    @Test
    fun toggleOrientationEmitsEffectWithoutPersisting() = runTest {
        val repository = FakeMatchRepository()
        val viewModel = createViewModel(repository = repository)
        val effectDeferred = async(start = CoroutineStart.UNDISPATCHED) {
            viewModel.uiEffects.first()
        }

        viewModel.onEvent(MatchEvent.ToggleOrientation)

        assertEquals(MatchUiEffect.ToggleOrientation, effectDeferred.await())
        assertTrue(repository.savedMatches.isEmpty())
        assertTrue(repository.savedSettings.isEmpty())
    }

    @Test
    fun hapticsEnabledEmitsEffectForSuccessfulApply() = runTest {
        val viewModel = createViewModel(
            repository = FakeMatchRepository(settings = Settings(hapticsEnabled = true))
        )
        val effectDeferred = async(start = CoroutineStart.UNDISPATCHED) {
            viewModel.uiEffects.first()
        }

        viewModel.submit("500")

        assertEquals(MatchUiEffect.PerformHapticFeedback, effectDeferred.await())
    }

    @Test
    fun hapticsEnabledEmitsEffectForInvalidApply() = runTest {
        val viewModel = createViewModel(
            repository = FakeMatchRepository(settings = Settings(hapticsEnabled = true))
        )
        val effectDeferred = async(start = CoroutineStart.UNDISPATCHED) {
            viewModel.uiEffects.first()
        }

        viewModel.submit("500 +")

        assertEquals(MatchUiEffect.PerformHapticFeedback, effectDeferred.await())
        assertNotNull(viewModel.state.calculatorInput.errorMessage)
    }

    @Test
    fun inputEventsDoNotPersistMatchOrSettings() {
        val repository = FakeMatchRepository()
        val viewModel = createViewModel(repository = repository)

        viewModel.onEvent(MatchEvent.SelectPlayer(PlayerId.PLAYER_TWO))
        viewModel.onEvent(MatchEvent.SelectOperation(LifePointOperation.SUBTRACT))
        viewModel.onEvent(MatchEvent.InputDigit("5"))
        viewModel.onEvent(MatchEvent.Backspace)
        viewModel.onEvent(MatchEvent.InputText("500"))
        viewModel.onEvent(MatchEvent.ClearInput)

        assertTrue(repository.savedMatches.isEmpty())
        assertTrue(repository.savedSettings.isEmpty())
    }

    @Test
    fun validationErrorDoesNotPersistMatch() {
        val repository = FakeMatchRepository()
        val viewModel = createViewModel(repository = repository)

        viewModel.submit("500 +")

        assertEquals(8000, viewModel.state.playerOneLifePoints)
        assertNotNull(viewModel.state.calculatorInput.errorMessage)
        assertTrue(repository.savedMatches.isEmpty())
    }

    @Test
    fun undoAndRedoPersistMatchWhenStateChanges() {
        val repository = FakeMatchRepository()
        val viewModel = createViewModel(repository = repository)
        viewModel.onEvent(MatchEvent.SelectOperation(LifePointOperation.ADD))
        viewModel.submit("500")
        repository.savedMatches.clear()

        viewModel.onEvent(MatchEvent.Undo)
        viewModel.onEvent(MatchEvent.Redo)

        assertEquals(2, repository.savedMatches.size)
        assertEquals(8000, repository.savedMatches.first().playerOne.lifePoints)
        assertEquals(8500, repository.savedMatches.last().playerOne.lifePoints)
    }

    @Test
    fun undoWithoutHistoryDoesNotPersistMatch() {
        val repository = FakeMatchRepository()
        val viewModel = createViewModel(repository = repository)

        viewModel.onEvent(MatchEvent.Undo)
        viewModel.onEvent(MatchEvent.Redo)

        assertTrue(repository.savedMatches.isEmpty())
    }

    @Test
    fun restoredMatchSupportsUndoRedoThroughViewModel() {
        val persistedMatch = MatchEngine.applyChange(
            matchState = MatchEngine.createNewMatch(),
            playerId = PlayerId.PLAYER_ONE,
            operation = LifePointOperation.ADD,
            expression = "500",
            resolvedAmount = 500,
            entryId = "persisted-entry"
        )
        val viewModel = createViewModel(repository = FakeMatchRepository(persistedMatch = persistedMatch))

        viewModel.onEvent(MatchEvent.Undo)
        viewModel.onEvent(MatchEvent.Redo)

        assertEquals(8500, viewModel.state.playerOneLifePoints)
        assertTrue(viewModel.state.canUndo)
        assertFalse(viewModel.state.canRedo)
    }

    @Test
    fun noPersistedMatchFallsBackToClean8000Match() {
        val viewModel = createViewModel(repository = FakeMatchRepository(persistedMatch = null))

        assertEquals(8000, viewModel.state.startingLifePoints)
        assertEquals(8000, viewModel.state.playerOneLifePoints)
        assertEquals(8000, viewModel.state.playerTwoLifePoints)
        assertTrue(viewModel.state.logEntries.isEmpty())
    }

    @Test
    fun lateRestoreDoesNotOverwriteCommittedLocalAction() = runTest {
        val persistedMatch = MatchEngine.createNewMatch(startingLifePoints = 4000)
        val repository = DelayedRestoreMatchRepository()
        val viewModel = createViewModel(repository = repository)
        viewModel.onEvent(MatchEvent.SelectOperation(LifePointOperation.ADD))

        viewModel.submit("500")
        repository.emitPersistedMatch(persistedMatch)

        assertEquals(8500, viewModel.state.playerOneLifePoints)
        assertEquals(1, repository.savedMatches.size)
    }

    @Test
    fun factoryCreatesViewModelWithProvidedRepository() {
        val repository = FakeMatchRepository()
        val factory = MatchViewModelFactory(
            repository = repository,
            timeProvider = FakeTimeProvider(),
            idProvider = FakeIdProvider()
        )

        val viewModel = factory.create(MatchViewModel::class.java)
        viewModel.onEvent(MatchEvent.SelectOperation(LifePointOperation.ADD))
        viewModel.submit("500")

        assertEquals(1, repository.savedMatches.size)
    }

    @Test
    fun exportRequestEmitsShareTextWithoutMutatingOrPersisting() = runTest {
        val repository = FakeMatchRepository()
        val viewModel = createViewModel(repository = repository)
        viewModel.onEvent(MatchEvent.SelectOperation(LifePointOperation.ADD))
        viewModel.submit("500")
        repository.savedMatches.clear()
        val beforeState = viewModel.state
        val effectDeferred = async(start = CoroutineStart.UNDISPATCHED) {
            viewModel.uiEffects.first()
        }

        viewModel.onEvent(MatchEvent.ExportMatch)
        val effect = effectDeferred.await()

        require(effect is MatchUiEffect.ShareText)
        assertEquals("Share Duel Calculator Summary", effect.title)
        assertTrue(effect.text.contains("Duel Calculator Summary"))
        assertTrue(effect.text.contains("Player 1: 8500 LP"))
        assertTrue(effect.text.contains("ADD from CALCULATOR (500): 8000 -> 8500"))
        assertEquals(beforeState.playerOneLifePoints, viewModel.state.playerOneLifePoints)
        assertEquals(beforeState.logEntries, viewModel.state.logEntries)
        assertTrue(repository.savedMatches.isEmpty())
        assertTrue(repository.savedSettings.isEmpty())
    }

    @Test
    fun exportAfterUndoReflectsCurrentAppliedHistory() = runTest {
        val viewModel = createViewModel()
        viewModel.onEvent(MatchEvent.SelectOperation(LifePointOperation.ADD))
        viewModel.submit("500")
        viewModel.submit("200")
        viewModel.onEvent(MatchEvent.Undo)
        val effectDeferred = async(start = CoroutineStart.UNDISPATCHED) {
            viewModel.uiEffects.first()
        }

        viewModel.onEvent(MatchEvent.ExportMatch)
        val effect = effectDeferred.await()

        require(effect is MatchUiEffect.ShareText)
        assertTrue(effect.text.contains("ADD from CALCULATOR (500): 8000 -> 8500"))
        assertFalse(effect.text.contains("ADD from CALCULATOR (200)"))
    }

    @Test
    fun exportAfterRestoredMatchWorks() = runTest {
        val persistedMatch = MatchEngine.applyChange(
            matchState = MatchEngine.createNewMatch(),
            playerId = PlayerId.PLAYER_ONE,
            operation = LifePointOperation.ADD,
            expression = "500",
            resolvedAmount = 500,
            entryId = "persisted-entry"
        )
        val viewModel = createViewModel(repository = FakeMatchRepository(persistedMatch = persistedMatch))
        val effectDeferred = async(start = CoroutineStart.UNDISPATCHED) {
            viewModel.uiEffects.first()
        }

        viewModel.onEvent(MatchEvent.ExportMatch)
        val effect = effectDeferred.await()

        require(effect is MatchUiEffect.ShareText)
        assertTrue(effect.text.contains("Player 1: 8500 LP"))
        assertTrue(effect.text.contains("persisted-entry").not())
        assertTrue(effect.text.contains("ADD from MANUAL (500): 8000 -> 8500"))
    }

    private val MatchViewModel.state: MatchUiState
        get() = uiState.value

    private fun MatchViewModel.submit(input: String) {
        onEvent(MatchEvent.InputText(input))
        onEvent(MatchEvent.SubmitCalculatorInput)
    }

    private fun createViewModel(
        repository: MatchRepository = FakeMatchRepository(),
        timeProvider: TimeProvider = FakeTimeProvider(),
        idProvider: IdProvider = FakeIdProvider()
    ): MatchViewModel {
        return MatchViewModel(
            repository = repository,
            timeProvider = timeProvider,
            idProvider = idProvider
        )
    }

    private class FakeTimeProvider(
        vararg values: Long
    ) : TimeProvider {
        private val times = if (values.isEmpty()) {
            mutableListOf(100L, 200L, 300L, 400L, 500L, 600L)
        } else {
            values.toMutableList()
        }
        private var fallback = times.lastOrNull() ?: 100L

        override fun nowMillis(): Long {
            if (times.isEmpty()) {
                fallback += 100L
                return fallback
            }
            fallback = times.removeAt(0)
            return fallback
        }
    }

    private class FakeIdProvider(
        vararg values: String
    ) : IdProvider {
        private val ids = if (values.isEmpty()) {
            mutableListOf("entry-1", "entry-2", "entry-3", "entry-4", "entry-5")
        } else {
            values.toMutableList()
        }
        private var fallbackIndex = ids.size + 1

        override fun nextId(): String {
            if (ids.isEmpty()) {
                return "entry-${fallbackIndex++}"
            }
            return ids.removeAt(0)
        }
    }

    private class FakeMatchRepository(
        persistedMatch: MatchState? = null,
        settings: Settings = Settings()
    ) : MatchRepository {
        private val persistedMatchState = MutableStateFlow(persistedMatch)
        private val settingsState = MutableStateFlow(settings)
        val savedMatches = mutableListOf<MatchState>()
        val savedSettings = mutableListOf<Settings>()

        override val persistedMatchFlow: Flow<MatchState?> = persistedMatchState
        override val settingsFlow: Flow<Settings> = settingsState

        override suspend fun saveMatch(matchState: MatchState) {
            savedMatches += matchState
            persistedMatchState.value = matchState
        }

        override suspend fun clearMatch() {
            persistedMatchState.value = null
        }

        override suspend fun saveSettings(settings: Settings) {
            savedSettings += settings
            settingsState.value = settings
        }
    }

    private class DelayedRestoreMatchRepository : MatchRepository {
        private val restoredMatches = MutableSharedFlow<MatchState?>()
        private val settings = MutableStateFlow(Settings())
        val savedMatches = mutableListOf<MatchState>()

        override val persistedMatchFlow: Flow<MatchState?> = restoredMatches
        override val settingsFlow: Flow<Settings> = settings

        override suspend fun saveMatch(matchState: MatchState) {
            savedMatches += matchState
        }

        override suspend fun clearMatch() = Unit

        override suspend fun saveSettings(settings: Settings) = Unit

        suspend fun emitPersistedMatch(matchState: MatchState?) {
            restoredMatches.emit(matchState)
        }
    }
}
