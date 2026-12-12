package com.onemorerep.features.workouts

// Result of checking the set form: either the parsed numbers or an error message.
sealed interface SetInput {
    data class Valid(val weightKg: Double, val reps: Int) : SetInput
    data class Invalid(val message: String) : SetInput
}

const val MAX_WEIGHT_KG = 500.0
const val MAX_REPS = 100

// Checks the text typed into the form. Accepts "62.5" and "62,5" for the weight.
fun validateSetInput(weightText: String, repsText: String): SetInput {
    val weight = weightText.trim().replace(',', '.').toDoubleOrNull()
    val reps = repsText.trim().toIntOrNull()
    return when {
        weight == null -> SetInput.Invalid("Enter the weight in kg")
        weight < 0 -> SetInput.Invalid("Weight can't be negative")
        weight > MAX_WEIGHT_KG -> SetInput.Invalid("Weight must be at most ${MAX_WEIGHT_KG.toInt()} kg")
        reps == null -> SetInput.Invalid("Enter the number of reps")
        reps < 1 -> SetInput.Invalid("Reps must be at least 1")
        reps > MAX_REPS -> SetInput.Invalid("Reps must be at most $MAX_REPS")
        else -> SetInput.Valid(weight, reps)
    }
}
