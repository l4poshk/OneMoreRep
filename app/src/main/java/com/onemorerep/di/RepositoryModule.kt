package com.onemorerep.di

import com.onemorerep.data.repository.ExerciseRepository
import com.onemorerep.data.repository.ExerciseRepositoryImpl
import com.onemorerep.data.repository.SettingsRepository
import com.onemorerep.data.repository.SettingsRepositoryImpl
import com.onemorerep.data.repository.WorkoutRepository
import com.onemorerep.data.repository.WorkoutRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// Tells Hilt which class to use when someone asks for a repository interface.
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindExerciseRepository(impl: ExerciseRepositoryImpl): ExerciseRepository

    @Binds
    abstract fun bindWorkoutRepository(impl: WorkoutRepositoryImpl): WorkoutRepository

    @Binds
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository
}
