package com.example.filmversefe.data.repository

import com.example.filmversefe.data.api.RetrofitClient

/**
 * Singleton provider untuk [TicketingRepository].
 * Ikuti pola [AuthRepositoryProvider].
 */
object TicketingRepositoryProvider {

    @Volatile
    private var instance: TicketingRepository? = null

    fun get(): TicketingRepository = instance ?: synchronized(this) {
        instance ?: TicketingRepositoryImpl(
            RetrofitClient.getTicketingApiService()
        ).also { instance = it }
    }
}
