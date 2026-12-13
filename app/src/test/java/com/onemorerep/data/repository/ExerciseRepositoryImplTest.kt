package com.onemorerep.data.repository

import com.onemorerep.data.local.ExerciseDao
import com.onemorerep.data.local.ExerciseEntity
import com.onemorerep.data.remote.CategoryDto
import com.onemorerep.data.remote.ExerciseInfoDto
import com.onemorerep.data.remote.ExercisePageDto
import com.onemorerep.data.remote.TranslationDto
import com.onemorerep.data.remote.WgerApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException

// In-memory DAO: a list in a StateFlow instead of a real database.
class FakeExerciseDao(initial: List<ExerciseEntity> = emptyList()) : ExerciseDao {
    val exercises = MutableStateFlow(initial)

    override fun observeAll(): Flow<List<ExerciseEntity>> = exercises
    override fun observeById(id: Long): Flow<ExerciseEntity?> = exercises.map { list -> list.find { it.id == id } }
    override suspend fun upsertAll(exercises: List<ExerciseEntity>) {
        val newIds = exercises.map { it.id }.toSet()
        this.exercises.value = this.exercises.value.filter { it.id !in newIds } + exercises
    }
}

// API that either returns a fixed page or fails like a phone without internet.
class FakeWgerApi(private val page: ExercisePageDto? = null) : WgerApi {
    override suspend fun getExercises(limit: Int, offset: Int): ExercisePageDto =
        page ?: throw IOException("No internet")
}

class ExerciseRepositoryImplTest {

    private val cachedSquat = ExerciseEntity(1, "Squat", "", "Legs", "Quads", null, null, fetchedAt = 0)

    @Test
    fun refreshFails_cachedCatalogIsKept() = runTest {
        val dao = FakeExerciseDao(initial = listOf(cachedSquat))
        val repository = ExerciseRepositoryImpl(FakeWgerApi(page = null), dao)

        try {
            repository.refreshExercises()
            fail("refreshExercises() should throw when the API fails")
        } catch (e: IOException) {
            // expected: the ViewModel shows the error
        }

        assertEquals(listOf(cachedSquat), repository.observeExercises().first())
    }

    @Test
    fun refreshSucceeds_englishExercisesAreSavedToRoom() = runTest {
        val bench = ExerciseInfoDto(
            id = 2,
            category = CategoryDto(id = 11, name = "Chest"),
            muscles = emptyList(),
            images = emptyList(),
            translations = listOf(
                TranslationDto(name = "Bankdrücken", description = "", language = 1),
                TranslationDto(name = "Bench Press", description = "<p>Push.</p>", language = 2),
            ),
        )
        val germanOnly = bench.copy(id = 3, translations = listOf(bench.translations.first()))
        val dao = FakeExerciseDao(initial = listOf(cachedSquat))
        val api = FakeWgerApi(ExercisePageDto(count = 2, next = null, results = listOf(bench, germanOnly)))

        ExerciseRepositoryImpl(api, dao).refreshExercises()

        val saved = dao.exercises.value
        assertEquals(listOf("Squat", "Bench Press"), saved.map { it.name })
        assertEquals("Push.", saved.last().description)
    }
}
