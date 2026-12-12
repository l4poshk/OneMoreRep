package com.onemorerep.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {

    @Query("SELECT * FROM exercises ORDER BY name")
    fun observeAll(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE id = :id")
    fun observeById(id: Long): Flow<ExerciseEntity?>

    // Insert new exercises and update existing ones. Room runs the whole list in one transaction.
    @Upsert
    suspend fun upsertAll(exercises: List<ExerciseEntity>)
}
