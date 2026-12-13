package com.onemorerep.data.repository

import com.onemorerep.data.local.WorkoutDao
import com.onemorerep.data.local.WorkoutEntity
import com.onemorerep.data.local.WorkoutSetDao
import com.onemorerep.data.local.WorkoutSetEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface WorkoutRepository {
    fun observeWorkouts(): Flow<List<WorkoutEntity>>
    fun observeWorkout(id: Long): Flow<WorkoutEntity?>
    fun observeSets(workoutId: Long): Flow<List<WorkoutSetEntity>>

    // All sets of one exercise from every workout, used for the progress chart.
    fun observeSetsForExercise(exerciseId: Long): Flow<List<WorkoutSetEntity>>
    suspend fun deleteSet(set: WorkoutSetEntity)

    // Returns the id of the workout in progress, or creates a new one.
    suspend fun startWorkout(): Long
    suspend fun finishWorkout(id: Long)

    suspend fun getSet(id: Long): WorkoutSetEntity?

    // The most recent set of this exercise in any workout, used to prefill the form.
    suspend fun getLastSet(exerciseId: Long): WorkoutSetEntity?

    // New set (id == 0) is inserted, an existing one is updated.
    suspend fun saveSet(set: WorkoutSetEntity)
}

class WorkoutRepositoryImpl @Inject constructor(
    private val workoutDao: WorkoutDao,
    private val workoutSetDao: WorkoutSetDao,
) : WorkoutRepository {

    override fun observeWorkouts(): Flow<List<WorkoutEntity>> = workoutDao.observeAll()

    override fun observeWorkout(id: Long): Flow<WorkoutEntity?> = workoutDao.observeById(id)

    override fun observeSets(workoutId: Long): Flow<List<WorkoutSetEntity>> =
        workoutSetDao.observeSetsForWorkout(workoutId)

    override fun observeSetsForExercise(exerciseId: Long): Flow<List<WorkoutSetEntity>> =
        workoutSetDao.observeSetsForExercise(exerciseId)

    override suspend fun deleteSet(set: WorkoutSetEntity) = workoutSetDao.delete(set)

    override suspend fun startWorkout(): Long {
        // Only one workout can be in progress at a time.
        val active = workoutDao.getActiveWorkout()
        return active?.id ?: workoutDao.insert(WorkoutEntity(startedAt = System.currentTimeMillis()))
    }

    override suspend fun finishWorkout(id: Long) = workoutDao.finish(id, finishedAt = System.currentTimeMillis())

    override suspend fun getSet(id: Long): WorkoutSetEntity? = workoutSetDao.getById(id)

    override suspend fun getLastSet(exerciseId: Long): WorkoutSetEntity? =
        workoutSetDao.getLastSetForExercise(exerciseId)

    override suspend fun saveSet(set: WorkoutSetEntity) {
        if (set.id == 0L) workoutSetDao.insert(set) else workoutSetDao.update(set)
    }
}
