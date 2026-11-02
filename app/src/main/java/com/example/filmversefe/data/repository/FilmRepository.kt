package com.example.filmversefe.data.repository

import com.example.filmversefe.data.api.FilmApiService
import com.example.filmversefe.data.model.CreateReviewRequest
import com.example.filmversefe.data.model.CreateReviewResponse
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.data.model.ReviewsResponse

/**
 * Film Repository
 *
 * Single source of truth penghubung antara ViewModel dan backend REST API.
 */
class FilmRepository(
    private val api: FilmApiService
) {

    /**
     * Fetch semua film dari API
     */
    suspend fun fetchFilms(): List<Film> {
        return api.getFilms()
    }

    /**
     * Fetch semua film (alias untuk fetchFilms)
     */
    suspend fun fetchAllFilms(): List<Film> {
        return fetchFilms()
    }

    /**
     * Fetch detail film berdasarkan ID
     */
    suspend fun fetchFilmDetail(id: String): Film {
        return api.getFilmDetail(id).also { detailCache[id] = it }
    }

    /**
     * Cari film berdasarkan query
     */
    suspend fun searchFilms(query: String): List<Film> {
        if (query.isBlank()) return emptyList()
        return api.searchFilms(query)
    }

    /**
     * Fetch film favorit user
     */
    suspend fun fetchFavoriteFilms(): List<Film> {
        return api.getFavoriteFilms()
    }

    /**
     * Fetch film watchlist user
     */
    suspend fun fetchWatchlistFilms(): List<Film> {
        return api.getWatchlistFilms()
    }

    /**
     * Toggle status favorit
     */
    suspend fun toggleFavorite(id: String): Film {
        val updated = api.toggleFavorite(id)
        detailCache[id] = updated
        return updated
    }

    /**
     * Toggle status watchlist
     */
    suspend fun toggleWatchlist(id: String): Film {
        val updated = api.toggleWatchlist(id)
        detailCache[id] = updated
        return updated
    }

    /**
     * Fetch film yang sedang tayang di bioskop
     */
    suspend fun fetchInCinemaFilms(): List<Film> {
        return api.getInCinemaFilms()
    }

    /**
     * Fetch film yang akan datang
     */
    suspend fun fetchComingSoonFilms(): List<Film> {
        return api.getComingSoonFilms()
    }

    /**
     * Toggle status reminder rilis film
     */
    suspend fun toggleReminder(id: String): Film {
        val updated = api.toggleReminder(id)
        detailCache[id] = updated
        return updated
    }

    suspend fun fetchReviews(id: String, page: Int = 1, perPage: Int = 10): ReviewsResponse {
        return api.getFilmReviews(id = id, page = page, perPage = perPage)
    }

    suspend fun submitReview(id: String, rating: Float, reviewText: String): CreateReviewResponse {
        return api.postFilmReview(
            id = id,
            request = CreateReviewRequest(rating = rating, reviewText = reviewText)
        )
    }

    suspend fun deleteReview(id: String): CreateReviewResponse {
        return api.deleteFilmReview(id = id)
    }

    companion object {
        private val detailCache = mutableMapOf<String, Film>()
    }
}
