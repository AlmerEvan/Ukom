package com.example.filmversefe.data.repository

import com.example.filmversefe.data.api.FilmApiService
import com.example.filmversefe.data.model.Film
import kotlinx.coroutines.withTimeout

/**
 * Film Repository
 *
 * Penghubung antara ViewModel dan API Service
 * Menangani:
 * - Error handling
 * - Data transformation
 * - Caching (opsional)
 *
 * Dependency Injection: Manual (di cellphone via FilmViewModelFactory)
 */
class FilmRepository(
    private val api: FilmApiService
) {

    /**
     * Fetch semua film
     *
     * @return List<Film> atau throw exception
     */
    suspend fun fetchFilms(): List<Film> {
        return try {
            withTimeout(2_500) {
                api.getFilms()
            }
        } catch (e: Exception) {
            // Fallback to dummy data if API fails
            DummyFilmRepository.getDummyFilms()
        }
    }

    /**
     * Fetch semua film (alias untuk fetchFilms)
     *
     * @return List<Film>
     */
    suspend fun fetchAllFilms(): List<Film> {
        return fetchFilms()
    }

    /**
     * Fetch detail film berdasarkan ID
     *
     * Detail diambil dalam satu request (credits, alternative_titles,
     * watch/providers, release_dates) dan disimpan di cache agar tidak
     * melakukan request ulang.
     *
     * Request dibatasi dengan [withTimeout] agar screen detail tidak
     * menggantung di state loading ketika server tidak terjangkau.
     *
     * @param id Film ID
     * @return Film
     */
    suspend fun fetchFilmDetail(id: String): Film {
        detailCache[id]?.let { return it }

        return try {
            withTimeout(DETAIL_TIMEOUT_MS) {
                api.getFilmDetail(id)
            }.also { detailCache[id] = it }
        } catch (e: Exception) {
            // Fallback ke dummy data
            val dummy = DummyFilmRepository.getDummyFilms().firstOrNull { it.id == id }
                ?: throw Exception("Film tidak ditemukan: $id")
            detailCache[id] = dummy
            dummy
        }
    }

    /**
     * Cari film
     *
     * @param query Search keyword
     * @return List<Film> hasil search
     */
    suspend fun searchFilms(query: String): List<Film> {
        return try {
            if (query.isBlank()) {
                emptyList()
            } else {
                // Batas waktu agar search screen tidak menggantung di state
                // loading ketika server tidak terjangkau
                withTimeout(SEARCH_TIMEOUT_MS) {
                    api.searchFilms(query)
                }
            }
        } catch (e: Exception) {
            // Fallback ke dummy data search
            DummyFilmRepository.searchFilms(query)
        }
    }

    /**
     * Fetch film favorit
     *
     * @return List<Film> film favorit
     */
    suspend fun fetchFavoriteFilms(): List<Film> {
        return try {
            withTimeout(2_500) {
                api.getFavoriteFilms()
            }
        } catch (e: Exception) {
            // Fallback ke dummy data
            DummyFilmRepository.getFavoriteFilms()
        }
    }

    /**
     * Toggle favorite status
     *
     * @param id Film ID
     * @return Film (updated)
     */
    suspend fun toggleFavorite(id: String): Film {
        return try {
            api.toggleFavorite(id)
        } catch (e: Exception) {
            // Fallback - toggle in DummyFilmRepository and return updated film
            DummyFilmRepository.toggleFavorite(id)
            val updatedFilm = DummyFilmRepository.getDummyFilms().firstOrNull { it.id == id }
            updatedFilm ?: throw Exception("Film tidak ditemukan: $id")
        }
    }
    
    /**
     * Toggle watchlist status
     *
     * @param id Film ID
     * @return Film (updated)
     */
    suspend fun toggleWatchlist(id: String): Film {
        return try {
            api.toggleWatchlist(id)
        } catch (e: Exception) {
            // Fallback - toggle in DummyFilmRepository and return updated film
            DummyFilmRepository.toggleWatchlist(id)
            val updatedFilm = DummyFilmRepository.getDummyFilms().firstOrNull { it.id == id }
            updatedFilm ?: throw Exception("Film tidak ditemukan: $id")
        }
    }

    companion object {
        /**
         * Cache detail film (shared antar instance repository).
         */
        private val detailCache = mutableMapOf<String, Film>()

        /** Batas waktu request detail film (ms). */
        private const val DETAIL_TIMEOUT_MS = 4_000L

        /** Batas waktu request pencarian film (ms). */
        private const val SEARCH_TIMEOUT_MS = 2_500L
    }
}
