package com.example.filmversefe.di

import com.example.filmversefe.data.api.FilmApiService
import com.example.filmversefe.data.api.RetrofitClient
import com.example.filmversefe.data.repository.FilmRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt Dependency Injection Module
 *
 * Mengatur dependency injection untuk:
 * - FilmApiService (Retrofit)
 * - FilmRepository
 *
 * Scope: Singleton (satu instance untuk seluruh app)
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    /**
     * Provide FilmApiService instance
     *
     * @return FilmApiService
     */
    @Provides
    @Singleton
    fun provideFilmApiService(): FilmApiService {
        return RetrofitClient.getApiService()
    }

    /**
     * Provide FilmRepository instance
     *
     * @param api FilmApiService (injected)
     * @return FilmRepository
     */
    @Provides
    @Singleton
    fun provideFilmRepository(
        api: FilmApiService
    ): FilmRepository {
        return FilmRepository(api)
    }
}
