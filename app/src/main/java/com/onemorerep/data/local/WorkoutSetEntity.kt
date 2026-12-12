package com.onemorerep.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// One set: an exercise done with some weight and reps inside a workout.
// Deleting a workout deletes its sets (CASCADE). exerciseId has no foreign key,
// so refreshing the catalog from the API can never break saved workouts.
@Entity(
    tableName = "workout_sets",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutEntity::class,
            parentColumns = ["id"],
            childColumns = ["workoutId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("workoutId"), Index("exerciseId")],
)
data class WorkoutSetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workoutId: Long,
    val exerciseId: Long,
    val weightKg: Double,
    val reps: Int,
    val createdAt: Long,
)
