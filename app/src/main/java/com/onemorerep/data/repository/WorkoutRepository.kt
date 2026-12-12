package com.onemorerep.data.repository

import com.onemorerep.data.local.WorkoutDao
import com.onemorerep.data.local.WorkoutEntity
import com.onemorerep.data.local.WorkoutSetDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface WorkoutRepository {
    fun observeWorkouts(): Flow<List<WorkoutEntity>>
}

class WorkoutRepositoryImpl @Inject constructor(
    private val workoutDao: WorkoutDao,
    private val workoutSetDao: WorkoutSetDao,
) : WorkoutRepository {

    override fun observeWorkouts(): Flow<List<WorkoutEntity>> = workoutDao.observeAll()
}
