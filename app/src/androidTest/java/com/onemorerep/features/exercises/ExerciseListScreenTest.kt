package com.onemorerep.features.exercises

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.onemorerep.core.theme.OneMoreRepTheme
import com.onemorerep.data.local.ExerciseEntity
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

// Catalog screen states: loading, error + retry, data, data with a failed refresh.
class ExerciseListScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val squat = ExerciseEntity(1, "Squat", "", "Legs", "Quads", null, null, 0)
    private var refreshClicks = 0

    private fun showScreen(state: ExerciseListUiState) {
        composeRule.setContent {
            OneMoreRepTheme {
                ExerciseListScreen(uiState = state, onRefresh = { refreshClicks++ }, onExerciseClick = {})
            }
        }
    }

    @Test
    fun loading_showsProgressIndicator() {
        showScreen(ExerciseListUiState(isLoading = true))

        composeRule.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertIsDisplayed()
    }

    @Test
    fun errorWithoutCache_showsMessageAndRetryWorks() {
        showScreen(ExerciseListUiState(isLoading = false, errorMessage = "Couldn't load exercises."))

        composeRule.onNodeWithText("Couldn't load exercises.").assertIsDisplayed()
        composeRule.onNodeWithText("Retry").performClick()

        assertEquals(1, refreshClicks)
    }

    @Test
    fun data_showsExercises() {
        showScreen(ExerciseListUiState(exercises = listOf(squat), isLoading = false))

        composeRule.onNodeWithText("Squat").assertIsDisplayed()
    }

    @Test
    fun refreshFailedWithCache_keepsListAndShowsRetry() {
        showScreen(ExerciseListUiState(exercises = listOf(squat), isLoading = false, errorMessage = "No internet."))

        composeRule.onNodeWithText("Squat").assertIsDisplayed()
        composeRule.onNodeWithText("No internet. Showing saved exercises.").assertIsDisplayed()
        composeRule.onNodeWithText("Retry").performClick()

        assertEquals(1, refreshClicks)
    }
}
