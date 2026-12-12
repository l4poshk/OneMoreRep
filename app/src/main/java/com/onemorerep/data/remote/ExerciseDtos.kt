package com.onemorerep.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Response of GET /api/v2/exerciseinfo/. Only the fields the app uses are listed;
// the JSON parser ignores all other fields.

@Serializable
data class ExercisePageDto(
    val count: Int,
    val next: String?, // URL of the next page, null on the last page
    val results: List<ExerciseInfoDto>,
)

@Serializable
data class ExerciseInfoDto(
    val id: Long,
    val category: CategoryDto,
    val muscles: List<MuscleDto>,
    val images: List<ExerciseImageDto>,
    val translations: List<TranslationDto>, // name and description in each language
)

@Serializable
data class CategoryDto(
    val id: Long,
    val name: String,
)

@Serializable
data class MuscleDto(
    val id: Long,
    val name: String, // Latin name, e.g. "Biceps femoris"
    @SerialName("name_en") val nameEn: String, // common English name, e.g. "Hamstrings"; can be empty
)

@Serializable
data class ExerciseImageDto(
    val image: String, // full image URL
    @SerialName("is_main") val isMain: Boolean,
    @SerialName("license_author") val licenseAuthor: String? = null,
)

@Serializable
data class TranslationDto(
    val name: String,
    val description: String, // HTML
    val language: Int, // 2 = English
)
