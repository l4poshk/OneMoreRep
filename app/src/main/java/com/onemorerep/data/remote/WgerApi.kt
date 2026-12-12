package com.onemorerep.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

// wger REST API (https://wger.de/api/v2/). Public data, no API key needed.
interface WgerApi {

    // One page of exercises with category, muscles, images and translations.
    @GET("exerciseinfo/")
    suspend fun getExercises(
        @Query("limit") limit: Int,
        @Query("offset") offset: Int = 0,
    ): ExercisePageDto

    companion object {
        const val BASE_URL = "https://wger.de/api/v2/"
        const val ENGLISH_LANGUAGE_ID = 2
    }
}
