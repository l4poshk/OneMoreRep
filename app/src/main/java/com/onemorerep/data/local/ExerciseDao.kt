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

    // Used by the exercise picker's search field.
    @Query("SELECT * FROM exercises WHERE name LIKE '%' || :query || '%' ORDER BY name")
    fun searchByName(query: String): Flow<List<ExerciseEntity>>

    // Insert new exercises and update existing ones. Room runs the whole list in one transaction.
    @Upsert
    suspend fun upsertAll(exercises: List<ExerciseEntity>)
}
