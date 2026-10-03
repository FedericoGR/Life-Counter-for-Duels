package com.example.duellpcounter

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso.pressBack
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

@RunWith(AndroidJUnit4::class)
class DuelScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun startFromCleanMatch() {
        resetTo8000()
    }

    @Test
    fun initialScreen_showsBothPlayersAt8000AndKeyControls() {
        composeRule.onNodeWithContentDescription("Selected. Player 1, 8000 life points")
            .assertExists()
        composeRule.onNodeWithContentDescription("Player 2, 8000 life points")
            .assertExists()
        composeRule.onAllNodesWithText("8000").assertCountEquals(2)
        composeRule.onNodeWithContentDescription("Selected. Select subtract mode").assertExists()
        composeRule.onNodeWithContentDescription("Equals. Apply SUBTRACT").assertExists()
        composeRule.onNodeWithContentDescription("Undo unavailable").assertExists()
        composeRule.onNodeWithContentDescription("Redo unavailable").assertExists()
        composeRule.onNodeWithContentDescription("Share plain text log summary").assertExists()
        composeRule.onNodeWithContentDescription("Awake off").assertExists()
        composeRule.onNodeWithContentDescription("Haptics off").assertExists()
    }

    @Test
    fun tappingPlayerTwo_selectsPlayerTwo() {
        composeRule.onNodeWithContentDescription("Player 2, 8000 life points")
            .performClick()

        composeRule.onNodeWithContentDescription("Selected. Player 2, 8000 life points")
            .assertExists()
    }

    @Test
    fun entering500AndApplyingAdd_updatesSelectedPlayerLifePoints() {
        composeRule.onNodeWithContentDescription("Select add mode").performClick()
        enter("500")
        composeRule.onNodeWithContentDescription("Equals. Apply ADD").performClick()

        composeRule.onNodeWithText("8500").assertExists()
    }

    @Test
    fun switchingToSubtractAndApplying500_subtractsLifePoints() {
        enter("500")
        composeRule.onNodeWithContentDescription("Equals. Apply SUBTRACT").performClick()

        composeRule.onNodeWithText("7500").assertExists()
    }

    @Test
    fun invalidInput_showsErrorAndPreservesInput() {
        composeRule.onNodeWithContentDescription("Equals. Apply SUBTRACT").performClick()

        composeRule.onNodeWithContentDescription("Calculator input 0. Mode SUBTRACT.")
            .assertExists()
        composeRule.onNodeWithContentDescription(
            "Error: Expression is empty."
        ).assertExists()
    }

    @Test
    fun undoAndRedo_updateLifePoints() {
        composeRule.onNodeWithContentDescription("Select add mode").performClick()
        enter("500")
        composeRule.onNodeWithContentDescription("Equals. Apply ADD").performClick()
        composeRule.onNodeWithText("8500").assertExists()

        composeRule.onNodeWithContentDescription("Undo last action").performClick()
        composeRule.onAllNodesWithText("8000").assertCountEquals(2)

        composeRule.onNodeWithContentDescription("Redo last undone action").performClick()
        composeRule.onNodeWithText("8500").assertExists()
    }

    @Test
    fun preset4000_startsCleanMatchAt4000() {
        composeRule.onNodeWithContentDescription("Select add mode").performClick()
        enter("500")
        composeRule.onNodeWithContentDescription("Equals. Apply ADD").performClick()

        composeRule.onNodeWithContentDescription("Start new match with 4000 life points")
            .performClick()
        composeRule.onNodeWithText("Start new match?").assertExists()
        composeRule.onNodeWithContentDescription("Confirm. Start new match with 4000 life points")
            .performClick()

        composeRule.onNodeWithContentDescription("Selected. Player 1, 4000 life points")
            .assertExists()
        composeRule.onNodeWithContentDescription("Player 2, 4000 life points")
            .assertExists()
        composeRule.onNodeWithText("Start new match?").assertDoesNotExist()
        composeRule.onNodeWithText("No actions yet").assertExists()
    }

    @Test
    fun presetCancel_keepsBothLifePointTotals() {
        composeRule.onNodeWithContentDescription("Select add mode").performClick()
        enter("500")
        composeRule.onNodeWithContentDescription("Equals. Apply ADD").performClick()

        composeRule.onNodeWithContentDescription("Start new match with 4000 life points")
            .performClick()
        composeRule.onNodeWithText("Start new match?").assertExists()
        composeRule.onNodeWithContentDescription("Cancel").performClick()

        composeRule.onNodeWithText("Start new match?").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Selected. Player 1, 8500 life points")
            .assertExists()
        composeRule.onNodeWithContentDescription("Player 2, 8000 life points")
            .assertExists()
    }

    @Test
    fun presetBackDismissesDialogWithoutResetting() {
        composeRule.onNodeWithContentDescription("Start new match with 4000 life points")
            .performClick()
        composeRule.onNodeWithText("Start new match?").assertExists()

        pressBack()

        composeRule.onNodeWithText("Start new match?").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Selected. Player 1, 8000 life points")
            .assertExists()
        composeRule.onNodeWithContentDescription("Player 2, 8000 life points")
            .assertExists()
    }

    private fun resetTo8000() {
        composeRule.onNodeWithContentDescription(
            "Start new match with 8000 life points",
            substring = true
        )
            .performClick()
        composeRule.onNodeWithContentDescription("Confirm. Start new match with 8000 life points")
            .performClick()
    }

    private fun enter(text: String) {
        text.forEach { char ->
            composeRule.onNodeWithContentDescription(char.toString()).performClick()
        }
    }
}
