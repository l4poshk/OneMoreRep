package com.onemorerep.features.workouts

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.onemorerep.core.theme.OneMoreRepTheme
import com.onemorerep.data.local.WorkoutEntity
import com.onemorerep.data.local.WorkoutSetEntity
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class WorkoutDetailScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val set = WorkoutSetEntity(id = 5, workoutId = 1, exerciseId = 7, weightKg = 60.0, reps = 8, createdAt = 0)
    private var deletedSet: WorkoutSetEntity? = null

    private fun showWorkout(finishedAt: Long?) {
        composeRule.setContent {
            OneMoreRepTheme {
                WorkoutDetailScreen(
                    uiState = WorkoutDetailUiState(
                        workout = WorkoutEntity(id = 1, startedAt = 0, finishedAt = finishedAt),
                        exerciseGroups = listOf(ExerciseSets(7, "Bench Press", listOf(set))),
                        isLoading = false,
                    ),
                    onBack = {},
                    onAddExercise = {},
                    onAddSet = {},
                    onEditSet = {},
                    onDeleteSet = { deletedSet = it },
                    onFinishWorkout = {},
                )
            }
        }
    }

    @Test
    fun savedSet_isShownUnderItsExercise() {
        showWorkout(finishedAt = null)

        composeRule.onNodeWithText("Bench Press").assertIsDisplayed()
        composeRule.onNodeWithText("60 kg × 8").assertIsDisplayed()
        composeRule.onNodeWithText("Add exercise").assertIsDisplayed()
    }

    @Test
    fun finishedWorkout_hidesAddButtonsButAllowsDelete() {
        showWorkout(finishedAt = 60_000)

        composeRule.onNodeWithText("Add exercise").assertDoesNotExist()
        composeRule.onNodeWithText("Add set").assertDoesNotExist()
        composeRule.onNodeWithText("Finish workout").assertDoesNotExist()

        composeRule.onNodeWithContentDescription("Delete set 1 of Bench Press").performClick()
        assertEquals(set, deletedSet)
    }
}
