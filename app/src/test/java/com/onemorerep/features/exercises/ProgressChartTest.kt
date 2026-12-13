package com.onemorerep.features.exercises

import com.onemorerep.data.local.WorkoutSetEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class ProgressChartTest {

    private fun set(workoutId: Long, weightKg: Double, createdAt: Long) =
        WorkoutSetEntity(workoutId = workoutId, exerciseId = 1, weightKg = weightKg, reps = 5, createdAt = createdAt)

    @Test
    fun maxWeightPerWorkout_takesHeaviestSetOfEachWorkout() {
        val sets = listOf(
            set(workoutId = 1, weightKg = 60.0, createdAt = 100),
            set(workoutId = 1, weightKg = 65.0, createdAt = 110),
            set(workoutId = 2, weightKg = 70.0, createdAt = 200),
            set(workoutId = 2, weightKg = 67.5, createdAt = 210),
        )

        val points = maxWeightPerWorkout(sets)

        assertEquals(listOf(65.0, 70.0), points.map { it.maxWeightKg })
    }

    @Test
    fun maxWeightPerWorkout_isOrderedByWorkoutDate() {
        // Sets arrive mixed up; the chart must still go from the oldest workout to the newest.
        val sets = listOf(
            set(workoutId = 5, weightKg = 80.0, createdAt = 500),
            set(workoutId = 3, weightKg = 70.0, createdAt = 300),
        )

        val points = maxWeightPerWorkout(sets)

        assertEquals(listOf(3L, 5L), points.map { it.workoutId })
        assertEquals(300L, points.first().date)
    }

    @Test
    fun maxWeightPerWorkout_noSets_isEmpty() {
        assertEquals(emptyList<ProgressPoint>(), maxWeightPerWorkout(emptyList()))
    }

    @Test
    fun progressSummary_describesFirstLastAndBest() {
        val points = listOf(
            ProgressPoint(workoutId = 1, date = 1, maxWeightKg = 60.0),
            ProgressPoint(workoutId = 2, date = 2, maxWeightKg = 72.5),
            ProgressPoint(workoutId = 3, date = 3, maxWeightKg = 70.0),
        )

        assertEquals("3 workouts: from 60 kg to 70 kg, best 72.5 kg.", progressSummary(points))
    }

    @Test
    fun progressSummary_noData() {
        assertEquals("No sets of this exercise yet. Log a set to see your progress.", progressSummary(emptyList()))
    }
}
