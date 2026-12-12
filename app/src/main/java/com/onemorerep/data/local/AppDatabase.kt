package com.onemorerep.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

// The schema of each version is exported to app/schemas (see ksp { } in app/build.gradle.kts).
@Database(
    entities = [ExerciseEntity::class, WorkoutEntity::class, WorkoutSetEntity::class],
    version = 1,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun exerciseDao(): ExerciseDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun workoutSetDao(): WorkoutSetDao
}
