package com.example.filmversefe.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.data.repository.FilmRepository
import kotlinx.coroutines.launch

/**
 * Watched ViewModel
 *
 * Manages list of watched films marked by the user
 *
 * @param repository FilmRepository instance
 */
class WatchedViewModel(
    private val repository: FilmRepository
) : ViewModel() {

    var watchedFilms by mutableStateOf<List<Film>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var currentLoadedUserId by mutableStateOf<String?>("__UNSET__")
        private set

    /**
     * Load watched films from repository
     */
    fun loadWatched(userId: String? = null) {
        val targetId = userId ?: ""
        if (currentLoadedUserId != targetId) {
            watchedFilms = emptyList()
            isLoading = true
        }
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                watchedFilms = repository.fetchWatchedFilms(userId)
                currentLoadedUserId = targetId
            } catch (e: Exception) {
                errorMessage = "Failed to load watched films: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    /**
     * Retry loading watched films
     */
    fun retryLoad(userId: String? = null) {
        loadWatched(userId)
    }
}
