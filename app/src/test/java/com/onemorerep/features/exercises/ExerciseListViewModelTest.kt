package com.onemorerep.features.exercises

import com.onemorerep.data.local.ExerciseEntity
import com.onemorerep.data.repository.ExerciseRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.io.IOException

// Repository whose refresh either adds exercises (online) or throws (offline).
class FakeExerciseRepository(initial: List<ExerciseEntity>) : ExerciseRepository {
    val exercises = MutableStateFlow(initial)
    var online = true
    var refreshCalls = 0

    override fun observeExercises(): Flow<List<ExerciseEntity>> = exercises
    override fun observeExercise(id: Long): Flow<ExerciseEntity?> = exercises.map { list -> list.find { it.id == id } }
    override suspend fun refreshExercises() {
        refreshCalls++
        if (!online) throw IOException("No internet")
        exercises.value = listOf(BENCH)
    }

    companion object {
        val BENCH = ExerciseEntity(2, "Bench Press", "", "Chest", "", null, null, 0)
        val SQUAT = ExerciseEntity(1, "Squat", "", "Legs", "", null, null, 0)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ExerciseListViewModelTest {

    // viewModelScope runs on Dispatchers.Main, which doesn't exist in a plain JVM test.
    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun emptyCache_loadsCatalogAutomatically() = runTest {
        val repository = FakeExerciseRepository(initial = emptyList())

        val viewModel = ExerciseListViewModel(repository)

        assertEquals(1, repository.refreshCalls)
        assertEquals(listOf(FakeExerciseRepository.BENCH), viewModel.uiState.value.exercises)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun cachedCatalog_isShownWithoutDownload() = runTest {
        val repository = FakeExerciseRepository(initial = listOf(FakeExerciseRepository.SQUAT))

        val viewModel = ExerciseListViewModel(repository)

        assertEquals(0, repository.refreshCalls)
        assertEquals(listOf(FakeExerciseRepository.SQUAT), viewModel.uiState.value.exercises)
    }

    @Test
    fun refreshOffline_showsErrorAndKeepsCache() = runTest {
        val repository = FakeExerciseRepository(initial = listOf(FakeExerciseRepository.SQUAT))
        val viewModel = ExerciseListViewModel(repository)
        repository.online = false

        viewModel.refresh()

        val state = viewModel.uiState.value
        assertNotNull(state.errorMessage)
        assertEquals(listOf(FakeExerciseRepository.SQUAT), state.exercises)
        assertFalse(state.isLoading)
    }

    @Test
    fun retryOnline_clearsError() = runTest {
        val repository = FakeExerciseRepository(initial = emptyList())
        repository.online = false
        val viewModel = ExerciseListViewModel(repository)
        assertNotNull(viewModel.uiState.value.errorMessage)

        repository.online = true
        viewModel.refresh()

        assertNull(viewModel.uiState.value.errorMessage)
        assertEquals(listOf(FakeExerciseRepository.BENCH), viewModel.uiState.value.exercises)
    }
}
