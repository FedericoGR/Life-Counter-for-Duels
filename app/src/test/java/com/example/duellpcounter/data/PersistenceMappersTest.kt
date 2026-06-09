package com.example.duellpcounter.data

import com.example.duellpcounter.data.datastore.PersistedSettings
import com.example.duellpcounter.data.datastore.PersistenceMappers
import com.example.duellpcounter.domain.model.AppLanguage
import com.example.duellpcounter.domain.model.LifePointOperation
import com.example.duellpcounter.domain.model.PlayerId
import com.example.duellpcounter.domain.model.Settings
import com.example.duellpcounter.domain.rules.MatchEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class PersistenceMappersTest {
    @Test
    fun matchStateRoundTrip_preservesPlayersLogAndHistoryCursor() {
        val changed = MatchEngine.createNewMatch(timestampMillis = 100L)
            .apply(PlayerId.PLAYER_ONE, LifePointOperation.ADD, "500", 500, "a", 200L)
            .apply(PlayerId.PLAYER_TWO, LifePointOperation.SUBTRACT, "300", 300, "b", 300L)
        val undone = MatchEngine.undo(changed)

        val restored = PersistenceMappers.decodeMatchStateOrNull(
            PersistenceMappers.encodeMatchState(undone)
        )

        requireNotNull(restored)
        assertEquals(8500, restored.playerOne.lifePoints)
        assertEquals(8000, restored.playerTwo.lifePoints)
        assertEquals(2, restored.log.size)
        assertEquals(1, restored.historyCursor)
        assertEquals("a", restored.log.first().id)
        assertEquals("b", restored.log.last().id)
    }

    @Test
    fun undoRedoStillWorksAfterRestoredMatchState() {
        val changed = MatchEngine.createNewMatch()
            .apply(PlayerId.PLAYER_ONE, LifePointOperation.ADD, "500", 500, "a", 1L)
            .apply(PlayerId.PLAYER_ONE, LifePointOperation.SUBTRACT, "200", 200, "b", 2L)
        val restored = requireNotNull(
            PersistenceMappers.decodeMatchStateOrNull(
                PersistenceMappers.encodeMatchState(MatchEngine.undo(changed))
            )
        )

        val redone = MatchEngine.redo(restored)

        assertEquals(8300, redone.playerOne.lifePoints)
        assertEquals(2, redone.historyCursor)
    }

    @Test
    fun corruptSnapshotReturnsNull() {
        assertNull(PersistenceMappers.decodeMatchStateOrNull("not-json"))
    }

    @Test
    fun unknownFutureFieldsAreIgnored() {
        val encoded = PersistenceMappers.encodeMatchState(MatchEngine.createNewMatch())
        val withFutureField = encoded.dropLast(1) + ""","futureField":"ignored"}"""

        val restored = PersistenceMappers.decodeMatchStateOrNull(withFutureField)

        requireNotNull(restored)
        assertEquals(8000, restored.playerOne.lifePoints)
    }

    @Test
    fun missingRequiredFieldsReturnNull() {
        val missingPlayerTwo = """
            {
              "playerOne": {"id":"PLAYER_ONE","name":"Player 1","lifePoints":8000},
              "startingLifePoints":8000,
              "log":[],
              "historyCursor":0,
              "createdAtMillis":0
            }
        """.trimIndent()

        assertNull(PersistenceMappers.decodeMatchStateOrNull(missingPlayerTwo))
    }

    @Test
    fun invalidHistoryCursorReturnsNull() {
        val encoded = PersistenceMappers.encodeMatchState(MatchEngine.createNewMatch())
            .replace(""""historyCursor":0""", """"historyCursor":3""")

        assertNull(PersistenceMappers.decodeMatchStateOrNull(encoded))
    }

    @Test
    fun numericOverflowInSnapshotReturnsNull() {
        val overflow = """
            {
              "playerOne": {"id":"PLAYER_ONE","name":"Player 1","lifePoints":999999999999},
              "playerTwo": {"id":"PLAYER_TWO","name":"Player 2","lifePoints":8000},
              "startingLifePoints":8000,
              "log":[],
              "historyCursor":0,
              "createdAtMillis":0
            }
        """.trimIndent()

        assertNull(PersistenceMappers.decodeMatchStateOrNull(overflow))
    }

    @Test
    fun settingsDefaultsAreSafe() {
        val settings = Settings()

        assertEquals(8000, settings.defaultStartingLifePoints)
        assertEquals(8000, settings.lastSelectedStartingLifePoints)
        assertFalse(settings.hapticsEnabled)
        assertFalse(settings.keepScreenAwake)
        assertEquals(AppLanguage.ENGLISH, settings.language)
    }

    @Test
    fun persistedSettingsInvalidPresetsFallBackToDefault() {
        val settings = with(PersistenceMappers) {
            PersistedSettings(
                defaultStartingLifePoints = 1234,
                lastSelectedStartingLifePoints = 9999,
                hapticsEnabled = true,
                keepScreenAwake = true,
                language = "SPANISH"
            ).toSettings()
        }

        assertEquals(8000, settings.defaultStartingLifePoints)
        assertEquals(8000, settings.lastSelectedStartingLifePoints)
        assertEquals(true, settings.hapticsEnabled)
        assertEquals(true, settings.keepScreenAwake)
        assertEquals(AppLanguage.SPANISH, settings.language)
    }

    @Test
    fun persistedSettingsInvalidLanguageFallsBackToEnglish() {
        val settings = with(PersistenceMappers) {
            PersistedSettings(language = "KLINGON").toSettings()
        }

        assertEquals(AppLanguage.ENGLISH, settings.language)
    }

    @Test
    fun encodedSnapshotDoesNotIncludeTransientCalculatorUiState() {
        val encoded = PersistenceMappers.encodeMatchState(MatchEngine.createNewMatch())

        assertFalse(encoded.contains("calculatorInput"))
        assertFalse(encoded.contains("errorMessage"))
        assertFalse(encoded.contains("selectedOperation"))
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
        expression = expression,
        resolvedAmount = amount,
        timestampMillis = timestampMillis,
        entryId = id
    )
}
