package com.example.duellpcounter.domain

import com.example.duellpcounter.domain.export.ExportFormatter
import com.example.duellpcounter.domain.model.LifePointChangeSource
import com.example.duellpcounter.domain.model.LifePointOperation
import com.example.duellpcounter.domain.model.PlayerId
import com.example.duellpcounter.domain.rules.MatchEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MatchEngineTest {
    @Test
    fun createNewMatch_usesDefaultLifePoints() {
        val match = MatchEngine.createNewMatch(timestampMillis = 123L)

        assertEquals(8000, match.startingLifePoints)
        assertEquals(8000, match.playerOne.lifePoints)
        assertEquals(8000, match.playerTwo.lifePoints)
        assertEquals(0, match.historyCursor)
        assertEquals(123L, match.createdAtMillis)
    }

    @Test
    fun createNewMatch_acceptsPreset4000() {
        val match = MatchEngine.createNewMatch(startingLifePoints = 4000)

        assertEquals(4000, match.startingLifePoints)
        assertEquals(4000, match.playerOne.lifePoints)
        assertEquals(4000, match.playerTwo.lifePoints)
    }

    @Test
    fun createNewMatch_acceptsPreset16000() {
        val match = MatchEngine.createNewMatch(startingLifePoints = 16000)

        assertEquals(16000, match.startingLifePoints)
        assertEquals(16000, match.playerOne.lifePoints)
        assertEquals(16000, match.playerTwo.lifePoints)
    }

    @Test
    fun createNewMatch_invalidStartingLifePointsFallsBackToDefault() {
        val match = MatchEngine.createNewMatch(startingLifePoints = 1234)

        assertEquals(8000, match.startingLifePoints)
        assertEquals(8000, match.playerOne.lifePoints)
        assertEquals(8000, match.playerTwo.lifePoints)
    }

    @Test
    fun applyChange_addsLifePoints() {
        val match = MatchEngine.createNewMatch()
            .applyPlayerOneChange(LifePointOperation.ADD, 500)

        assertEquals(8500, match.playerOne.lifePoints)
        assertEquals(8000, match.log.single().change.previousLifePoints)
        assertEquals(8500, match.log.single().change.resultLifePoints)
    }

    @Test
    fun applyChange_usesProvidedTimestampAndEntryId() {
        val match = MatchEngine.applyChange(
            matchState = MatchEngine.createNewMatch(),
            playerId = PlayerId.PLAYER_ONE,
            operation = LifePointOperation.ADD,
            source = LifePointChangeSource.MANUAL,
            expression = "500",
            resolvedAmount = 500,
            timestampMillis = 456L,
            entryId = "entry-1"
        )

        assertEquals("entry-1", match.log.single().id)
        assertEquals(456L, match.log.single().timestampMillis)
    }

    @Test
    fun applyChange_subtractsLifePoints() {
        val match = MatchEngine.createNewMatch()
            .applyPlayerOneChange(LifePointOperation.SUBTRACT, 800)

        assertEquals(7200, match.playerOne.lifePoints)
    }

    @Test
    fun applyChange_subtractClampsAtZero() {
        val match = MatchEngine.createNewMatch()
            .applyPlayerOneChange(LifePointOperation.SUBTRACT, 9000)

        assertEquals(0, match.playerOne.lifePoints)
    }

    @Test
    fun applyChange_setsLifePoints() {
        val match = MatchEngine.createNewMatch()
            .applyPlayerOneChange(LifePointOperation.SET, 1200)

        assertEquals(1200, match.playerOne.lifePoints)
    }

    @Test
    fun applyChange_setsLifePointsToZero() {
        val match = MatchEngine.createNewMatch()
            .applyPlayerOneChange(LifePointOperation.SET, 0)

        assertEquals(0, match.playerOne.lifePoints)
    }

    @Test
    fun applyChange_allowsLifePointsAboveStartingLifePoints() {
        val match = MatchEngine.createNewMatch(startingLifePoints = 4000)
            .applyPlayerOneChange(LifePointOperation.ADD, 5000)

        assertEquals(9000, match.playerOne.lifePoints)
    }

    @Test
    fun undo_restoresSingleAction() {
        val changed = MatchEngine.createNewMatch()
            .applyPlayerOneChange(LifePointOperation.SUBTRACT, 500)

        val undone = MatchEngine.undo(changed)

        assertEquals(8000, undone.playerOne.lifePoints)
        assertEquals(0, undone.historyCursor)
        assertEquals(1, undone.log.size)
    }

    @Test
    fun undo_doesNotAppendLogEntry() {
        val changed = MatchEngine.createNewMatch()
            .applyPlayerOneChange(LifePointOperation.SUBTRACT, 500)

        val undone = MatchEngine.undo(changed)

        assertEquals(changed.log, undone.log)
    }

    @Test
    fun redo_reappliesSingleAction() {
        val changed = MatchEngine.createNewMatch()
            .applyPlayerOneChange(LifePointOperation.SUBTRACT, 500)
        val undone = MatchEngine.undo(changed)

        val redone = MatchEngine.redo(undone)

        assertEquals(7500, redone.playerOne.lifePoints)
        assertEquals(1, redone.historyCursor)
    }

    @Test
    fun redo_doesNotAppendLogEntry() {
        val changed = MatchEngine.createNewMatch()
            .applyPlayerOneChange(LifePointOperation.SUBTRACT, 500)
        val undone = MatchEngine.undo(changed)

        val redone = MatchEngine.redo(undone)

        assertEquals(changed.log, redone.log)
    }

    @Test
    fun undo_restoresMultipleActionsInReverseOrder() {
        val changed = MatchEngine.createNewMatch()
            .applyPlayerOneChange(LifePointOperation.SUBTRACT, 500)
            .applyPlayerOneChange(LifePointOperation.ADD, 200)

        val undoneOnce = MatchEngine.undo(changed)
        val undoneTwice = MatchEngine.undo(undoneOnce)

        assertEquals(7500, undoneOnce.playerOne.lifePoints)
        assertEquals(8000, undoneTwice.playerOne.lifePoints)
        assertEquals(0, undoneTwice.historyCursor)
    }

    @Test
    fun redo_reappliesMultipleActionsInOrder() {
        val changed = MatchEngine.createNewMatch()
            .applyPlayerOneChange(LifePointOperation.SUBTRACT, 500)
            .applyPlayerOneChange(LifePointOperation.ADD, 200)
        val undoneTwice = MatchEngine.undo(MatchEngine.undo(changed))

        val redoneOnce = MatchEngine.redo(undoneTwice)
        val redoneTwice = MatchEngine.redo(redoneOnce)

        assertEquals(7500, redoneOnce.playerOne.lifePoints)
        assertEquals(7700, redoneTwice.playerOne.lifePoints)
        assertEquals(2, redoneTwice.historyCursor)
    }

    @Test
    fun applyChange_afterUndoTruncatesRedoHistory() {
        val changed = MatchEngine.createNewMatch()
            .applyPlayerOneChange(LifePointOperation.SUBTRACT, 500)
            .applyPlayerOneChange(LifePointOperation.ADD, 200)
        val undone = MatchEngine.undo(changed)

        val newBranch = undone.applyPlayerOneChange(LifePointOperation.SUBTRACT, 1000)

        assertEquals(6500, newBranch.playerOne.lifePoints)
        assertEquals(2, newBranch.log.size)
        assertEquals(2, newBranch.historyCursor)
        assertEquals("1000", newBranch.log.last().change.expression)
    }

    @Test
    fun applyChange_playerOneAndPlayerTwoAreIndependent() {
        val match = MatchEngine.createNewMatch()
            .applyPlayerOneChange(LifePointOperation.SUBTRACT, 500)
            .applyPlayerTwoChange(LifePointOperation.ADD, 300)

        assertEquals(7500, match.playerOne.lifePoints)
        assertEquals(8300, match.playerTwo.lifePoints)
    }

    @Test
    fun resetMatch_createsCleanMatch() {
        val changed = MatchEngine.createNewMatch(timestampMillis = 100L)
            .applyPlayerOneChange(LifePointOperation.SUBTRACT, 500)

        val reset = MatchEngine.resetMatch(
            matchState = changed,
            startingLifePoints = 4000,
            timestampMillis = 200L
        )

        assertEquals(4000, reset.startingLifePoints)
        assertEquals(4000, reset.playerOne.lifePoints)
        assertEquals(4000, reset.playerTwo.lifePoints)
        assertTrue(reset.log.isEmpty())
        assertEquals(0, reset.historyCursor)
        assertEquals(200L, reset.createdAtMillis)
    }

    @Test
    fun exportFormatter_includesPlayersLifePointsAndLogEntries() {
        val match = MatchEngine.createNewMatch()
            .applyPlayerOneChange(LifePointOperation.SUBTRACT, 500)
            .applyPlayerTwoChange(LifePointOperation.ADD, 300)

        val summary = ExportFormatter.formatPlainTextSummary(match)

        assertTrue(summary.contains("Player 1: 7500 LP"))
        assertTrue(summary.contains("Player 2: 8300 LP"))
        assertTrue(summary.contains("1. 0 - Player 1 SUBTRACT from MANUAL (500): 8000 -> 7500"))
        assertTrue(summary.contains("2. 0 - Player 2 ADD from MANUAL (300): 8000 -> 8300"))
    }

    private fun com.example.duellpcounter.domain.model.MatchState.applyPlayerOneChange(
        operation: LifePointOperation,
        amount: Int
    ) = MatchEngine.applyChange(
        matchState = this,
        playerId = PlayerId.PLAYER_ONE,
        operation = operation,
        source = LifePointChangeSource.MANUAL,
        expression = amount.toString(),
        resolvedAmount = amount
    )

    private fun com.example.duellpcounter.domain.model.MatchState.applyPlayerTwoChange(
        operation: LifePointOperation,
        amount: Int
    ) = MatchEngine.applyChange(
        matchState = this,
        playerId = PlayerId.PLAYER_TWO,
        operation = operation,
        source = LifePointChangeSource.MANUAL,
        expression = amount.toString(),
        resolvedAmount = amount
    )
}
