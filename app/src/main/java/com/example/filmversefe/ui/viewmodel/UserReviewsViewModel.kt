package com.example.filmversefe.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.model.UserReview
import com.example.filmversefe.data.repository.FilmRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * ViewModel untuk ReviewScreen
 */
class UserReviewsViewModel(
    private val repository: FilmRepository
) : ViewModel() {

    var reviews by mutableStateOf<List<UserReview>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var currentLoadedUserId by mutableStateOf<String?>("__UNSET__")
        private set

    fun loadReviews(userId: String? = null) {
        val targetId = userId ?: ""
        if (currentLoadedUserId != targetId) {
            reviews = emptyList()
            isLoading = true
        }
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val result = repository.fetchUserReviews(userId)
                reviews = result.sortedByDescending { it.id }
                currentLoadedUserId = targetId
            } catch (e: Exception) {
                errorMessage = "Failed to load reviews: ${e.message}"
                reviews = emptyList()
            } finally {
                isLoading = false
            }
        }
    }

    fun retryLoad(userId: String? = null) {
        loadReviews(userId)
    }

    fun deleteReview(reviewId: Long, filmId: String) {
        viewModelScope.launch {
            try {
                if (filmId.isNotBlank()) {
                    repository.deleteReview(filmId)
                }
            } catch (_: Exception) {}
            reviews = reviews.filter { it.id != reviewId }
        }
    }
}
