package com.onemorerep.features.workouts

import com.onemorerep.data.local.ExerciseEntity
import com.onemorerep.data.local.WorkoutSetEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class WorkoutLogicTest {

    private fun set(id: Long, exerciseId: Long) =
        WorkoutSetEntity(id = id, workoutId = 1, exerciseId = exerciseId, weightKg = 50.0, reps = 5, createdAt = id)

    private fun exercise(id: Long, name: String) =
        ExerciseEntity(id, name, "", "Chest", "", null, null, 0)

    @Test
    fun groupSetsByExercise_keepsOrderOfFirstExercise() {
        val sets = listOf(set(1, exerciseId = 7), set(2, exerciseId = 3), set(3, exerciseId = 7))

        val groups = groupSetsByExercise(sets, mapOf(7L to "Bench Press", 3L to "Squat"))

        assertEquals(listOf("Bench Press", "Squat"), groups.map { it.exerciseName })
        assertEquals(listOf(1L, 3L), groups[0].sets.map { it.id })
    }

    @Test
    fun groupSetsByExercise_unknownExercise_getsPlaceholderName() {
        val groups = groupSetsByExercise(listOf(set(1, exerciseId = 99)), emptyMap())

        assertEquals("Unknown exercise", groups.single().exerciseName)
    }

    @Test
    fun filterExercises_ignoresCaseAndSpaces() {
        val exercises = listOf(exercise(1, "Bench Press"), exercise(2, "Squat"), exercise(3, "Incline Bench Press"))

        assertEquals(listOf(1L, 3L), filterExercises(exercises, "  bench ").map { it.id })
        assertEquals(3, filterExercises(exercises, "").size)
    }

    @Test
    fun formatWeight_hidesZeroDecimals() {
        assertEquals("60", formatWeight(60.0))
        assertEquals("62.5", formatWeight(62.5))
    }

    @Test
    fun formatDuration_minutesAndHours() {
        assertEquals("45 min", formatDuration(0, 45 * 60_000))
        assertEquals("1 h 5 min", formatDuration(0, 65 * 60_000))
    }
}
