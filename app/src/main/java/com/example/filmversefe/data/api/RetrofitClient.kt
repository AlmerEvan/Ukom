package com.example.filmversefe.data.api

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Retrofit Configuration untuk API Client
 *
 * Setup:
 * - Base URL ke backend
 * - JSON serialization
 * - Logging interceptor (untuk debug)
 * - Timeout configuration
 */
object RetrofitClient {

    // Base URL backend (sesuaikan dengan server Anda)
    // Development: http://localhost:8000/api/
    // Production: https://api.yourserver.com/
    private const val BASE_URL = "http://192.168.1.100:8000/api/"

    // JSON instance untuk serialization
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    /**
     * Create Retrofit instance
     *
     * @return Retrofit configured instance
     */
    private fun createRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(createOkHttpClient())
            .addConverterFactory(
                json.asConverterFactory(
                    "application/json".toMediaType()
                )
            )
            .build()
    }

    /**
     * Create OkHttpClient dengan logging & timeout
     */
    private fun createOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.NONE
            })
            .connectTimeout(3, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .writeTimeout(5, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Lazy initialize Retrofit
     */
    val instance: Retrofit by lazy {
        createRetrofit()
    }

    /**
     * Get API Service instance
     *
     * @return FilmApiService
     */
    fun getApiService(): FilmApiService {
        return instance.create(FilmApiService::class.java)
    }
}
