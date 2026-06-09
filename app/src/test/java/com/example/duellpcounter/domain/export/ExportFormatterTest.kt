package com.example.duellpcounter.domain.export

import com.example.duellpcounter.domain.model.LifePointChangeSource
import com.example.duellpcounter.domain.model.LifePointOperation
import com.example.duellpcounter.domain.model.PlayerId
import com.example.duellpcounter.domain.rules.MatchEngine
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExportFormatterTest {
    @Test
    fun formatPlainTextSummary_includesPlayersCurrentLifePointsAndStartingLifePoints() {
        val match = MatchEngine.createNewMatch(startingLifePoints = 4000, timestampMillis = 123L)
            .apply(PlayerId.PLAYER_ONE, LifePointOperation.ADD, "500", 500, "a", 200L)

        val summary = ExportFormatter.formatPlainTextSummary(match)

        assertTrue(summary.contains("Duel Calculator Summary"))
        assertTrue(summary.contains("Created: 123"))
        assertTrue(summary.contains("Starting LP: 4000"))
        assertTrue(summary.contains("Player 1: 4500 LP"))
        assertTrue(summary.contains("Player 2: 4000 LP"))
    }

    @Test
    fun formatPlainTextSummary_exportsOnlyAppliedEntries() {
        val changed = MatchEngine.createNewMatch()
            .apply(PlayerId.PLAYER_ONE, LifePointOperation.ADD, "500", 500, "a", 1L)
            .apply(PlayerId.PLAYER_ONE, LifePointOperation.SUBTRACT, "200", 200, "b", 2L)
        val undone = MatchEngine.undo(changed)

        val summary = ExportFormatter.formatPlainTextSummary(undone)

        assertTrue(summary.contains("1. 1 - Player 1 ADD from CALCULATOR (500): 8000 -> 8500"))
        assertFalse(summary.contains("SUBTRACT"))
        assertFalse(summary.contains("200"))
    }

    @Test
    fun formatPlainTextSummary_handlesEmptyLog() {
        val summary = ExportFormatter.formatPlainTextSummary(MatchEngine.createNewMatch())

        assertTrue(summary.contains("No actions yet."))
    }

    @Test
    fun formatPlainTextSummary_handlesAddSubtractAndSetEntries() {
        val match = MatchEngine.createNewMatch()
            .apply(PlayerId.PLAYER_ONE, LifePointOperation.ADD, "500", 500, "a", 1L)
            .apply(PlayerId.PLAYER_ONE, LifePointOperation.SUBTRACT, "200", 200, "b", 2L)
            .apply(PlayerId.PLAYER_TWO, LifePointOperation.SET, "1200", 1200, "c", 3L)

        val summary = ExportFormatter.formatPlainTextSummary(match)

        assertTrue(summary.contains("ADD from CALCULATOR (500): 8000 -> 8500"))
        assertTrue(summary.contains("SUBTRACT from CALCULATOR (200): 8500 -> 8300"))
        assertTrue(summary.contains("SET from CALCULATOR (1200): 8000 -> 1200"))
    }

    private fun com.example.duellpcounter.domain.model.MatchState.apply(
        playerId: PlayerId,
        operation: LifePointOperation,
        expression: String,
        amount: Int,
        id: String,
        timestampMillis: Long
    ) = MatchEngine.applyChange(
        matchState = this,
        playerId = playerId,
        operation = operation,
        source = LifePointChangeSource.CALCULATOR,
        expression = expression,
        resolvedAmount = amount,
        timestampMillis = timestampMillis,
        entryId = id
    )
}
