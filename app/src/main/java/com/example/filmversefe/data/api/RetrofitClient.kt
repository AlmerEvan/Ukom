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

    // Base URL memakai tunnel ngrok (meneruskan ke http://localhost:8000 di laptop).
    // Ganti kembali ke "http://192.168.43.26:8000/api/" bila ingin memakai Wi-Fi LAN.
    const val BASE_URL = "https://perpetual-squealer-snack.ngrok-free.dev/api/"

    @Volatile
    var baseUrl: String = BASE_URL
        set(value) {
            val normalized = if (value.endsWith("/")) value else "$value/"
            if (field != normalized) {
                field = normalized
                retrofitInstance = null
                apiServiceInstance = null
            }
        }

    @Volatile
    var tokenProvider: (() -> String?)? = null

    @Volatile
    private var retrofitInstance: Retrofit? = null

    @Volatile
    private var apiServiceInstance: FilmApiService? = null

    // JSON instance untuk serialization
    val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient = true
    }

    private fun createOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor { chain ->
                val requestBuilder = chain.request().newBuilder()
                    .addHeader("Accept", "application/json")
                    // Lewati halaman peringatan ngrok pada domain gratis.
                    .addHeader("ngrok-skip-browser-warning", "true")
                tokenProvider?.invoke()?.let { token ->
                    if (token.isNotBlank()) {
                        requestBuilder.addHeader("Authorization", "Bearer $token")
                    }
                }
                chain.proceed(requestBuilder.build())
            }
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.HEADERS
            })
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    private fun createRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(createOkHttpClient())
            .addConverterFactory(
                json.asConverterFactory(
                    "application/json".toMediaType()
                )
            )
            .build()
    }

    val instance: Retrofit
        get() = retrofitInstance ?: synchronized(this) {
            retrofitInstance ?: createRetrofit().also { retrofitInstance = it }
        }

    fun getApiService(): FilmApiService {
        return apiServiceInstance ?: synchronized(this) {
            apiServiceInstance ?: instance.create(FilmApiService::class.java).also { apiServiceInstance = it }
        }
    }

    fun getAuthApiService(): AuthApiService {
        return instance.create(AuthApiService::class.java)
    }

    fun getTicketingApiService(): TicketingApiService {
        return instance.create(TicketingApiService::class.java)
    }

    fun getCinemaOwnerApiService(): CinemaOwnerApiService {
        return instance.create(CinemaOwnerApiService::class.java)
    }

    fun getAccountApiService(): AccountApiService {
        return instance.create(AccountApiService::class.java)
    }
}
