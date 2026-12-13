package com.onemorerep.features.workouts

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.onemorerep.core.theme.OneMoreRepTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

// The set form with the real validateSetInput(): wrong input shows an error, correct input is saved.
class SetFormScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var savedInput: SetInput.Valid? = null

    private fun showForm() {
        composeRule.setContent {
            // Plays the ViewModel's role in a few lines, so the screen can be tested alone.
            var state by remember { mutableStateOf(SetFormUiState(exerciseName = "Bench Press")) }
            OneMoreRepTheme {
                SetFormScreen(
                    uiState = state,
                    onBack = {},
                    onWeightChange = { state = state.copy(weightText = it, errorMessage = null) },
                    onRepsChange = { state = state.copy(repsText = it, errorMessage = null) },
                    onSave = {
                        when (val input = validateSetInput(state.weightText, state.repsText)) {
                            is SetInput.Invalid -> state = state.copy(errorMessage = input.message)
                            is SetInput.Valid -> savedInput = input
                        }
                    },
                    onStartRest = {},
                    onStopRest = {},
                )
            }
        }
    }

    @Test
    fun zeroReps_showsErrorAndDoesNotSave() {
        showForm()

        composeRule.onNodeWithText("Weight (kg)").performTextInput("60")
        composeRule.onNodeWithText("Reps").performTextInput("0")
        composeRule.onNodeWithText("Save set").performClick()

        composeRule.onNodeWithText("Reps must be at least 1").assertIsDisplayed()
        assertEquals(null, savedInput)
    }

    @Test
    fun emptyForm_showsWeightError() {
        showForm()

        composeRule.onNodeWithText("Save set").performClick()

        composeRule.onNodeWithText("Enter the weight in kg").assertIsDisplayed()
    }

    @Test
    fun validInput_isSaved() {
        showForm()

        composeRule.onNodeWithText("Weight (kg)").performTextInput("62,5")
        composeRule.onNodeWithText("Reps").performTextInput("8")
        composeRule.onNodeWithText("Save set").performClick()

        assertEquals(SetInput.Valid(weightKg = 62.5, reps = 8), savedInput)
    }
}
