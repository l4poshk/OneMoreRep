package com.onemorerep.data.remote

import com.onemorerep.data.local.ExerciseEntity

// Converts one exercise from the API into a Room row.
// Returns null when the exercise has no English translation, so it is skipped.
fun ExerciseInfoDto.toEntity(fetchedAt: Long): ExerciseEntity? {
    val english = translations.firstOrNull {
        it.language == WgerApi.ENGLISH_LANGUAGE_ID && it.name.isNotBlank()
    } ?: return null
    val mainImage = images.firstOrNull { it.isMain } ?: images.firstOrNull()

    return ExerciseEntity(
        id = id,
        name = english.name.trim(),
        description = htmlToPlainText(english.description),
        category = category.name,
        // Many muscles have an empty English name; fall back to the Latin one.
        muscles = muscles.joinToString(", ") { it.nameEn.ifBlank { it.name } },
        imageUrl = mainImage?.image,
        imageAuthor = mainImage?.licenseAuthor?.takeIf { it.isNotBlank() },
        fetchedAt = fetchedAt,
    )
}

// The API sends descriptions as HTML. Turn paragraphs and list items into lines
// and remove all other tags.
fun htmlToPlainText(html: String): String =
    html.replace(Regex("<br\\s*/?>|</p>|</li>", RegexOption.IGNORE_CASE), "\n")
        .replace(Regex("<[^>]*>"), "")
        .replace("&nbsp;", " ")
        .replace("&amp;", "&")
        .lines()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .joinToString("\n")
