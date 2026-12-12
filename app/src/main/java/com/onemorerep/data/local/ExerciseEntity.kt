package com.onemorerep.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// One exercise from the wger catalog. The id comes from the API, so it is not auto-generated.
@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val description: String,
    val category: String,
    val muscles: String, // comma-separated muscle names, e.g. "Biceps, Forearms"
    val imageUrl: String?,
    val imageAuthor: String?,
    val fetchedAt: Long,
)
