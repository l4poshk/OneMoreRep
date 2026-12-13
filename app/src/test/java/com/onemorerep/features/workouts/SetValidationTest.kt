package com.onemorerep.features.workouts

import org.junit.Assert.assertEquals
import org.junit.Test

class SetValidationTest {

    @Test
    fun validInput_returnsParsedNumbers() {
        assertEquals(SetInput.Valid(weightKg = 62.5, reps = 8), validateSetInput("62.5", "8"))
    }

    @Test
    fun commaInWeight_isAccepted() {
        assertEquals(SetInput.Valid(weightKg = 62.5, reps = 8), validateSetInput("62,5", " 8 "))
    }

    @Test
    fun zeroWeight_isAllowedForBodyweightExercises() {
        assertEquals(SetInput.Valid(weightKg = 0.0, reps = 12), validateSetInput("0", "12"))
    }

    @Test
    fun emptyWeight_isInvalid() {
        assertEquals(SetInput.Invalid("Enter the weight in kg"), validateSetInput("", "8"))
    }

    @Test
    fun negativeWeight_isInvalid() {
        assertEquals(SetInput.Invalid("Weight can't be negative"), validateSetInput("-5", "8"))
    }

    @Test
    fun tooHeavy_isInvalid() {
        assertEquals(SetInput.Invalid("Weight must be at most 500 kg"), validateSetInput("500.5", "8"))
    }

    @Test
    fun zeroReps_isInvalid() {
        assertEquals(SetInput.Invalid("Reps must be at least 1"), validateSetInput("60", "0"))
    }

    @Test
    fun tooManyReps_isInvalid() {
        assertEquals(SetInput.Invalid("Reps must be at most 100"), validateSetInput("60", "101"))
    }

    @Test
    fun repsNotANumber_isInvalid() {
        assertEquals(SetInput.Invalid("Enter the number of reps"), validateSetInput("60", "8.5"))
    }
}
