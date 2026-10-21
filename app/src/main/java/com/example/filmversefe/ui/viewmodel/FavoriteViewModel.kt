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
    fun loadFavorites() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            try {
                favoriteFilms = repository.fetchFavoriteFilms()
            } catch (e: Exception) {
                errorMessage = "Failed to load favorites: ${e.message}"
                favoriteFilms = emptyList()
            } finally {
                isLoading = false
            }
        }
    }

    /**
     * Remove dari favorit
     *
     * @param film Film yang akan dihapus
     */
    fun removeFavorite(film: Film) {
        viewModelScope.launch {
            try {
                repository.toggleFavorite(film.id)
                // Refresh list
                loadFavorites()
            } catch (e: Exception) {
                errorMessage = "Failed to remove favorite: ${e.message}"
            }
        }
    }

    /**
     * Retry loading favorites
     */
    fun retryLoadFavorites() {
        loadFavorites()
    }
}
