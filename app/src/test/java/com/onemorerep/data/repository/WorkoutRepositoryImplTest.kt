package com.onemorerep.data.repository

import com.onemorerep.data.local.WorkoutDao
import com.onemorerep.data.local.WorkoutEntity
import com.onemorerep.data.local.WorkoutSetDao
import com.onemorerep.data.local.WorkoutSetEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class FakeWorkoutDao : WorkoutDao {
    val workouts = MutableStateFlow(emptyList<WorkoutEntity>())

    override fun observeAll(): Flow<List<WorkoutEntity>> = workouts.map { list -> list.sortedByDescending { it.startedAt } }
    override fun observeById(id: Long): Flow<WorkoutEntity?> = workouts.map { list -> list.find { it.id == id } }
    override suspend fun getActiveWorkout(): WorkoutEntity? = workouts.value.find { it.finishedAt == null }
    override suspend fun insert(workout: WorkoutEntity): Long {
        val id = workouts.value.size + 1L
        workouts.value += workout.copy(id = id)
        return id
    }
    override suspend fun finish(id: Long, finishedAt: Long) {
        workouts.value = workouts.value.map { if (it.id == id) it.copy(finishedAt = finishedAt) else it }
    }
}

class FakeWorkoutSetDao : WorkoutSetDao {
    val sets = MutableStateFlow(emptyList<WorkoutSetEntity>())
    private var nextId = 1L

    override fun observeSetsForWorkout(workoutId: Long) = sets.map { list -> list.filter { it.workoutId == workoutId } }
    override fun observeSetsForExercise(exerciseId: Long) = sets.map { list -> list.filter { it.exerciseId == exerciseId } }
    override suspend fun getById(id: Long) = sets.value.find { it.id == id }
    override suspend fun getLastSetForExercise(exerciseId: Long) =
        sets.value.filter { it.exerciseId == exerciseId }.maxByOrNull { it.createdAt }
    override suspend fun insert(set: WorkoutSetEntity): Long {
        val id = nextId++
        sets.value += set.copy(id = id)
        return id
    }
    override suspend fun update(set: WorkoutSetEntity) {
        sets.value = sets.value.map { if (it.id == set.id) set else it }
    }
    override suspend fun delete(set: WorkoutSetEntity) {
        sets.value = sets.value.filter { it.id != set.id }
    }
}

class WorkoutRepositoryImplTest {

    private val workoutDao = FakeWorkoutDao()
    private val setDao = FakeWorkoutSetDao()
    private val repository = WorkoutRepositoryImpl(workoutDao, setDao)

    @Test
    fun saveSet_newSet_isInsertedAndShownInWorkout() = runTest {
        val workoutId = repository.startWorkout()

        repository.saveSet(WorkoutSetEntity(workoutId = workoutId, exerciseId = 7, weightKg = 60.0, reps = 8, createdAt = 1))

        val sets = repository.observeSets(workoutId).first()
        assertEquals(1, sets.size)
        assertEquals(60.0, sets.single().weightKg, 0.0)
    }

    @Test
    fun saveSet_existingSet_isUpdatedNotDuplicated() = runTest {
        val workoutId = repository.startWorkout()
        repository.saveSet(WorkoutSetEntity(workoutId = workoutId, exerciseId = 7, weightKg = 60.0, reps = 8, createdAt = 1))
        val saved = repository.observeSets(workoutId).first().single()

        repository.saveSet(saved.copy(weightKg = 62.5))

        val sets = repository.observeSets(workoutId).first()
        assertEquals(1, sets.size)
        assertEquals(62.5, sets.single().weightKg, 0.0)
    }

    @Test
    fun getLastSet_returnsNewestSetOfExercise() = runTest {
        val workoutId = repository.startWorkout()
        repository.saveSet(WorkoutSetEntity(workoutId = workoutId, exerciseId = 7, weightKg = 60.0, reps = 8, createdAt = 1))
        repository.saveSet(WorkoutSetEntity(workoutId = workoutId, exerciseId = 7, weightKg = 65.0, reps = 6, createdAt = 2))

        assertEquals(65.0, repository.getLastSet(exerciseId = 7)!!.weightKg, 0.0)
    }

    @Test
    fun startWorkout_twice_reusesActiveWorkout() = runTest {
        val first = repository.startWorkout()
        val second = repository.startWorkout()

        assertEquals(first, second)
        assertEquals(1, workoutDao.workouts.value.size)
    }

    @Test
    fun finishWorkout_thenStart_createsNewWorkout() = runTest {
        val first = repository.startWorkout()
        repository.finishWorkout(first)

        val second = repository.startWorkout()

        assertNotNull(workoutDao.workouts.value.find { it.id == first }!!.finishedAt)
        assertEquals(2L, second)
    }
}
