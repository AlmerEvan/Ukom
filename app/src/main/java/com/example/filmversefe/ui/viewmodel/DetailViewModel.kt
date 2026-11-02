package com.example.filmversefe.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.data.model.FilmReview
import com.example.filmversefe.data.repository.FilmRepository
import kotlinx.coroutines.launch

/**
 * Detail Screen ViewModel
 *
 * Mengelola state untuk Detail Screen:
 * - Film detail
 * - Loading state
 * - Error handling
 *
 * Dependency Injection: Manual via Compose viewModel()
 */
class DetailViewModel(
    private val repository: FilmRepository
) : ViewModel() {

    // ========== STATE ==========

    /** Film detail yang ditampilkan */
    var film by mutableStateOf<Film?>(null)
        private set

    /** Loading state */
    var isLoading by mutableStateOf(false)
        private set

    /** Error message */
    var errorMessage by mutableStateOf<String?>(null)
        private set

    /** Reviews list */
    var reviews by mutableStateOf<List<FilmReview>>(emptyList())
        private set

    /** Total count of reviews */
    var totalReviews by mutableStateOf(0)
        private set

    /** Logged-in user's own review if already given */
    var userReview by mutableStateOf<FilmReview?>(null)
        private set

    /** Loading state for reviews */
    var isReviewsLoading by mutableStateOf(false)
        private set

    /** Submitting review loading state */
    var isSubmittingReview by mutableStateOf(false)
        private set

    /** Deleting review loading state */
    var isDeletingReview by mutableStateOf(false)
        private set

    /** Error when submitting review */
    var reviewSubmitError by mutableStateOf<String?>(null)
        private set

    // ========== FUNCTIONS ==========

    /**
     * Load detail film berdasarkan ID
     *
     * @param id Film ID
     */
    fun loadFilm(id: String) {
        if (id.isBlank()) {
            errorMessage = "Film not found"
            film = null
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            try {
                film = repository.fetchFilmDetail(id)
                loadReviews(id)
            } catch (e: Exception) {
                errorMessage = "Failed to load film details. Check your connection and try again."
                film = null
            } finally {
                isLoading = false
            }
        }
    }

    /**
     * Load reviews for the film
     */
    fun loadReviews(id: String) {
        if (id.isBlank()) return
        viewModelScope.launch {
            isReviewsLoading = true
            try {
                val res = repository.fetchReviews(id = id, page = 1, perPage = 20)
                if (res.success) {
                    reviews = res.reviews
                    totalReviews = res.total
                    userReview = res.userReview
                }
            } catch (_: Exception) {
                // Keep existing reviews on error
            } finally {
                isReviewsLoading = false
            }
        }
    }

    /**
     * Submit or update review
     */
    fun submitReview(
        filmId: String,
        rating: Float,
        reviewText: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            isSubmittingReview = true
            reviewSubmitError = null
            try {
                val res = repository.submitReview(filmId, rating, reviewText)
                if (res.success) {
                    // Refresh reviews list
                    loadReviews(filmId)
                    onSuccess()
                } else {
                    reviewSubmitError = res.message.ifBlank { "Failed to submit review" }
                }
            } catch (e: Exception) {
                reviewSubmitError = e.localizedMessage ?: "Failed to connect to server"
            } finally {
                isSubmittingReview = false
            }
        }
    }

    /**
     * Delete user's review
     */
    fun deleteReview(filmId: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isDeletingReview = true
            reviewSubmitError = null
            try {
                val res = repository.deleteReview(filmId)
                if (res.success) {
                    loadReviews(filmId)
                    onSuccess()
                } else {
                    reviewSubmitError = res.message.ifBlank { "Failed to delete review" }
                }
            } catch (e: Exception) {
                reviewSubmitError = e.localizedMessage ?: "Failed to connect to server"
            } finally {
                isDeletingReview = false
            }
        }
    }

    /**
     * Clear submit review error
     */
    fun clearReviewError() {
        reviewSubmitError = null
    }

    /**
     * Toggle favorite status
     */
    fun toggleFavorite() {
        val currentFilm = film ?: return
        val optimisticFilm = currentFilm.copy(isFavorite = !currentFilm.isFavorite)
        film = optimisticFilm
        viewModelScope.launch {
            try {
                val updatedFilm = repository.toggleFavorite(currentFilm.id)
                film = updatedFilm
            } catch (e: Exception) {
                film = currentFilm
                errorMessage = "Failed to update favorite: ${e.message}"
            }
        }
    }

    /**
     * Toggle watchlist status
     */
    fun toggleWatchlist() {
        val currentFilm = film ?: return
        val optimisticFilm = currentFilm.copy(isWatchlist = !currentFilm.isWatchlist)
        film = optimisticFilm
        viewModelScope.launch {
            try {
                val updatedFilm = repository.toggleWatchlist(currentFilm.id)
                film = updatedFilm
            } catch (e: Exception) {
                film = currentFilm
                errorMessage = "Failed to update watchlist: ${e.message}"
            }
        }
    }
}
