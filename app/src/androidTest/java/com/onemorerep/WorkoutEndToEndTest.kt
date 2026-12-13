package com.onemorerep

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

// The whole app (real screens, ViewModels, repositories and Room) with a fake API and an in-memory database.
@HiltAndroidTest
class WorkoutEndToEndTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    // Room works on a background thread, so wait until the text shows up.
    private fun waitForText(text: String) {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun newWorkout_logSet_setAppearsInWorkout() {
        // 1. The catalog is downloaded (from the fake API) into Room.
        composeRule.onNodeWithText("Exercises").performClick()
        waitForText("Bench Press")

        // 2. Start a new workout.
        composeRule.onNodeWithText("Workouts").performClick()
        waitForText("Start workout")
        composeRule.onNodeWithText("Start workout").performClick()
        waitForText("Add exercise")

        // 3. Pick the exercise and log a set.
        composeRule.onNodeWithText("Add exercise").performClick()
        waitForText("Bench Press")
        composeRule.onNodeWithText("Bench Press").performClick()
        waitForText("Save set")
        composeRule.onNodeWithText("Weight (kg)").performTextInput("60")
        composeRule.onNodeWithText("Reps").performTextInput("8")
        composeRule.onNodeWithText("Save set").performClick()
        waitForText("Saved 1 set(s). Log the next one or go back.")

        // 4. Back in the workout, the saved set is listed under its exercise.
        composeRule.onNodeWithContentDescription("Back").performClick()
        waitForText("60 kg × 8")
        composeRule.onNodeWithText("Bench Press").assertIsDisplayed()

        // 5. Finish the workout: adding is no longer possible.
        composeRule.onNodeWithText("Finish workout").performClick()
        composeRule.onNodeWithText("Finish").performClick()
        composeRule.waitUntil(5_000) { composeRule.onAllNodes(hasText("Add exercise")).fetchSemanticsNodes().isEmpty() }
        composeRule.onNodeWithText("Finish workout").assertDoesNotExist()
        composeRule.onNodeWithText("60 kg × 8").assertIsDisplayed()
    }
}
