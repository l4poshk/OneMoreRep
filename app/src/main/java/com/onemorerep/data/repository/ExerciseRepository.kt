package com.onemorerep.data.repository

import com.onemorerep.data.local.ExerciseDao
import com.onemorerep.data.local.ExerciseEntity
import com.onemorerep.data.remote.WgerApi
import com.onemorerep.data.remote.toEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface ExerciseRepository {
    fun observeExercises(): Flow<List<ExerciseEntity>>
    fun observeExercise(id: Long): Flow<ExerciseEntity?>

    // Downloads the catalog and saves it into Room. Throws if the request fails;
    // in that case Room is not touched, so the cached catalog stays available.
    suspend fun refreshExercises()
}

class ExerciseRepositoryImpl @Inject constructor(
    private val api: WgerApi,
    private val exerciseDao: ExerciseDao,
) : ExerciseRepository {

    // Screens read only from Room; the API only writes into Room.
    override fun observeExercises(): Flow<List<ExerciseEntity>> = exerciseDao.observeAll()

    override fun observeExercise(id: Long): Flow<ExerciseEntity?> = exerciseDao.observeById(id)

    override suspend fun refreshExercises() {
        val page = api.getExercises(limit = CATALOG_SIZE)
        val now = System.currentTimeMillis()
        val exercises = page.results.mapNotNull { it.toEntity(fetchedAt = now) }
        exerciseDao.upsertAll(exercises)
    }

    companion object {
        // The first version loads one page of the catalog only.
        const val CATALOG_SIZE = 100
    }
}
