package com.onemorerep.di

import android.content.Context
import androidx.room.Room
import com.onemorerep.data.local.AppDatabase
import com.onemorerep.data.local.ExerciseDao
import com.onemorerep.data.local.WorkoutDao
import com.onemorerep.data.local.WorkoutSetDao
import com.onemorerep.data.remote.CategoryDto
import com.onemorerep.data.remote.ExerciseInfoDto
import com.onemorerep.data.remote.ExercisePageDto
import com.onemorerep.data.remote.TranslationDto
import com.onemorerep.data.remote.WgerApi
import dagger.Module
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

// Replaces the real database with an empty in-memory one: every test starts clean.
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [DatabaseModule::class])
object TestDatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()

    @Provides
    fun provideExerciseDao(database: AppDatabase): ExerciseDao = database.exerciseDao()

    @Provides
    fun provideWorkoutDao(database: AppDatabase): WorkoutDao = database.workoutDao()

    @Provides
    fun provideWorkoutSetDao(database: AppDatabase): WorkoutSetDao = database.workoutSetDao()
}

// Replaces the wger API with a fixed answer, so the test doesn't depend on the internet.
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [NetworkModule::class])
object FakeNetworkModule {

    @Provides
    @Singleton
    fun provideWgerApi(): WgerApi = object : WgerApi {
        override suspend fun getExercises(limit: Int, offset: Int) = ExercisePageDto(
            count = 1,
            next = null,
            results = listOf(
                ExerciseInfoDto(
                    id = 73,
                    category = CategoryDto(id = 11, name = "Chest"),
                    muscles = emptyList(),
                    images = emptyList(),
                    translations = listOf(TranslationDto("Bench Press", "<p>Push the bar up.</p>", language = 2)),
                ),
            ),
        )
    }
}
