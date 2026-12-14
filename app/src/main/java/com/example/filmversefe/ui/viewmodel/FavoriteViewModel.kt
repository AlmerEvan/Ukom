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
 * Favorite Screen ViewModel
 *
 * Mengelola state untuk Favorite Screen:
 * - List film favorit
 * - Loading state
 * - Error handling
 *
 * Dependency Injection: Manual via Compose viewModel()
 */
class FavoriteViewModel(
    private val repository: FilmRepository
) : ViewModel() {

    // ========== STATE ==========

    /** List film favorit */
    var favoriteFilms by mutableStateOf<List<Film>>(emptyList())
        private set

    /** Loading state */
    var isLoading by mutableStateOf(false)
        private set

    /** Error message */
    var errorMessage by mutableStateOf<String?>(null)
        private set

    // ========== FUNCTIONS ==========

    /**
     * Load film favorit
     */
    fun loadFavorites(userId: String? = null) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            try {
                favoriteFilms = repository.fetchFavoriteFilms(userId)
            } catch (e: Exception) {
                errorMessage = "Failed to load favorites: ${e.message}"
                favoriteFilms = emptyList()
            } finally {
                isLoading = false
            }
        }
    }

    /**
     * Retry loading favorites
     */
    fun retryLoadFavorites(userId: String? = null) {
        loadFavorites(userId)
    }
}
