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

    /** User's rating for this film (synced between MovieOptionsSheet and Review pop-up) */
    var userRating by mutableStateOf(0f)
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
                val fetched = repository.fetchFilmDetail(id)
                film = fetched
                if (fetched.userRating > 0f) {
                    userRating = fetched.userRating
                }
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
                    res.userReview?.let { userRating = it.rating }
                }
            } catch (_: Exception) {
                // Keep existing reviews on error
            } finally {
                isReviewsLoading = false
            }
        }
    }

    /**
     * Update user rating in memory (keeps MovieOptionsSheet and Review pop-up in sync)
     */
    fun updateUserRating(rating: Float) {
        userRating = rating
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
            userRating = rating
            try {
                val res = repository.submitReview(filmId, rating, reviewText)
                if (res.success) {
                    film = film?.copy(isWatched = true, userRating = rating)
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
                    userRating = 0f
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

    /**
     * Toggle watched status
     */
    fun toggleWatched() {
        val currentFilm = film ?: return
        val optimisticWatched = !currentFilm.isWatched
        film = currentFilm.copy(
            isWatched = optimisticWatched,
            userRating = if (optimisticWatched) userRating else 0f
        )
        if (!optimisticWatched) {
            userRating = 0f
        }
        viewModelScope.launch {
            try {
                val updatedFilm = repository.toggleWatched(
                    id = currentFilm.id,
                    rating = if (optimisticWatched) userRating else null,
                    isWatched = optimisticWatched
                )
                film = updatedFilm
                userRating = updatedFilm.userRating
            } catch (e: Exception) {
                film = currentFilm
                errorMessage = "Failed to update watched status: ${e.message}"
            }
        }
    }

    /**
     * Update watched rating persistently to backend
     */
    fun updateWatchedRating(rating: Float) {
        userRating = rating
        val currentFilm = film ?: return
        film = currentFilm.copy(isWatched = true, userRating = rating)
        viewModelScope.launch {
            try {
                val updatedFilm = repository.toggleWatched(
                    id = currentFilm.id,
                    rating = rating,
                    isWatched = true
                )
                film = updatedFilm
            } catch (e: Exception) {
                // Silently keep rating locally
            }
        }
    }

    fun toggleReviewLike(reviewId: Long) {
        val currentReviews = reviews
        val index = currentReviews.indexOfFirst { it.id == reviewId }
        if (index != -1) {
            val item = currentReviews[index]
            val newIsLiked = !item.isLiked
            val newLikesCount = if (newIsLiked) item.likesCount + 1 else maxOf(0, item.likesCount - 1)
            val updated = item.copy(isLiked = newIsLiked, likesCount = newLikesCount)
            val mutable = currentReviews.toMutableList()
            mutable[index] = updated
            reviews = mutable

            if (userReview?.id == reviewId) {
                userReview = updated
            }

            viewModelScope.launch {
                try {
                    val res = repository.toggleReviewLike(reviewId)
                    val confirmed = item.copy(isLiked = res.isLiked, likesCount = res.likesCount)
                    val confirmedList = reviews.toMutableList()
                    val idx = confirmedList.indexOfFirst { it.id == reviewId }
                    if (idx != -1) {
                        confirmedList[idx] = confirmed
                        reviews = confirmedList
                    }
                    if (userReview?.id == reviewId) {
                        userReview = confirmed
                    }
                } catch (e: Exception) {
                    reviews = currentReviews
                }
            }
        }
    }
}
