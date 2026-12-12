package com.onemorerep.di

import com.onemorerep.data.remote.WgerApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

// Tells Hilt how to create the JSON parser, Retrofit and the wger API.
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // ignoreUnknownKeys: the API returns many fields we don't need; skip them instead of failing.
    @Provides
    @Singleton
    fun provideJson(): Json = Json { ignoreUnknownKeys = true }

    @Provides
    @Singleton
    fun provideRetrofit(json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl(WgerApi.BASE_URL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides
    @Singleton
    fun provideWgerApi(retrofit: Retrofit): WgerApi = retrofit.create(WgerApi::class.java)
}
