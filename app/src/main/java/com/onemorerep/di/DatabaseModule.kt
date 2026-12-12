package com.onemorerep.di

import android.content.Context
import androidx.room.Room
import com.onemorerep.data.local.AppDatabase
import com.onemorerep.data.local.ExerciseDao
import com.onemorerep.data.local.WorkoutDao
import com.onemorerep.data.local.WorkoutSetDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// Tells Hilt how to create the database and DAOs.
// @Singleton: the whole app shares one database instance.
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "onemorerep.db").build()

    @Provides
    fun provideExerciseDao(database: AppDatabase): ExerciseDao = database.exerciseDao()

    @Provides
    fun provideWorkoutDao(database: AppDatabase): WorkoutDao = database.workoutDao()

    @Provides
    fun provideWorkoutSetDao(database: AppDatabase): WorkoutSetDao = database.workoutSetDao()
}
