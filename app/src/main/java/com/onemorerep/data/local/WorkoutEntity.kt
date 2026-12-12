package com.onemorerep.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// finishedAt == null means the workout is still in progress.
@Entity(tableName = "workouts")
data class WorkoutEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startedAt: Long,
    val finishedAt: Long? = null,
)
