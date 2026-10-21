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

    // ========== FUNCTIONS ==========

    /**
     * Load detail film berdasarkan ID
     *
     * @param id Film ID
     */
    fun loadFilm(id: String) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            try {
                film = repository.fetchFilmDetail(id)
            } catch (e: Exception) {
                errorMessage = "Failed to load film details: ${e.message}"
                film = null
            } finally {
                isLoading = false
            }
        }
    }

    /**
     * Toggle favorite status
     */
    fun toggleFavorite() {
        film?.let { currentFilm ->
            viewModelScope.launch {
                try {
                    val updatedFilm = repository.toggleFavorite(currentFilm.id)
                    film = updatedFilm
                } catch (e: Exception) {
                    errorMessage = "Failed to update favorite: ${e.message}"
                }
            }
        }
    }

    /**
     * Retry loading film
     *
     * @param id Film ID
     */
    fun retryLoadFilm(id: String) {
        loadFilm(id)
    }
}
