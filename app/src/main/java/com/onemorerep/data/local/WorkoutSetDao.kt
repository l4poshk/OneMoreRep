package com.onemorerep.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutSetDao {

    @Query("SELECT * FROM workout_sets WHERE workoutId = :workoutId ORDER BY createdAt")
    fun observeSetsForWorkout(workoutId: Long): Flow<List<WorkoutSetEntity>>

    // All sets of one exercise, used for the progress chart.
    @Query("SELECT * FROM workout_sets WHERE exerciseId = :exerciseId ORDER BY createdAt")
    fun observeSetsForExercise(exerciseId: Long): Flow<List<WorkoutSetEntity>>

    @Query("SELECT * FROM workout_sets WHERE id = :id")
    suspend fun getById(id: Long): WorkoutSetEntity?

    // The most recent set of an exercise, used to prefill the set form.
    @Query("SELECT * FROM workout_sets WHERE exerciseId = :exerciseId ORDER BY createdAt DESC LIMIT 1")
    suspend fun getLastSetForExercise(exerciseId: Long): WorkoutSetEntity?

    @Insert
    suspend fun insert(set: WorkoutSetEntity): Long

    @Update
    suspend fun update(set: WorkoutSetEntity)

    @Delete
    suspend fun delete(set: WorkoutSetEntity)
}
