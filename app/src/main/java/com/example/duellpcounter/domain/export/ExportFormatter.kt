package com.example.duellpcounter.domain.export

import com.example.duellpcounter.domain.model.LifePointChange
import com.example.duellpcounter.domain.model.LogEntry
import com.example.duellpcounter.domain.model.MatchState
import com.example.duellpcounter.domain.model.PlayerId

object ExportFormatter {
    fun formatPlainTextSummary(matchState: MatchState): String {
        val appliedLog = matchState.log.take(matchState.historyCursor)

        return buildString {
            appendLine("Duel Calculator Summary")
            appendLine()
            appendLine("Created: ${matchState.createdAtMillis}")
            appendLine("Starting LP: ${matchState.startingLifePoints}")
            appendLine()
            appendLine("${matchState.playerOne.name}: ${matchState.playerOne.lifePoints} LP")
            appendLine("${matchState.playerTwo.name}: ${matchState.playerTwo.lifePoints} LP")
            appendLine()
            appendLine("Applied log:")

            if (appliedLog.isEmpty()) {
                appendLine("No actions yet.")
            } else {
                appliedLog.forEachIndexed { index, entry ->
                    appendLine("${index + 1}. ${formatEntry(entry)}")
                }
            }
        }.trimEnd()
    }

    private fun formatEntry(entry: LogEntry): String {
        return "${entry.timestampMillis} - ${formatChange(entry.change)}"
    }

    private fun formatChange(change: LifePointChange): String {
        val playerLabel = when (change.playerId) {
            PlayerId.PLAYER_ONE -> "Player 1"
            PlayerId.PLAYER_TWO -> "Player 2"
        }
        return "$playerLabel ${change.operation} from ${change.source} (${change.expression}): " +
            "${change.previousLifePoints} -> ${change.resultLifePoints}"
    }
}
