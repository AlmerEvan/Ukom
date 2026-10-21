package com.example.filmversefe.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.data.repository.FilmRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Home Screen ViewModel
 *
 * Mengelola state untuk Home Screen:
 * - List film
 * - Loading state
 * - Error handling
 *
 * Dependency Injection: Manual via Compose viewModel()
 */
class HomeViewModel(
    private val repository: FilmRepository
) : ViewModel() {

    // ========== STATE ==========

    /** List film yang ditampilkan */
    var films by mutableStateOf<List<Film>>(emptyList())
        private set

    /** Loading state */
    var isLoading by mutableStateOf(false)
        private set

    /** Error message (null if no error) */
    var errorMessage by mutableStateOf<String?>(null)
        private set

    /** Kategori aktif yang ditampilkan di Home (Movie, Series, Animation) */
    var selectedCategory by mutableStateOf(CATEGORY_MOVIE)
        private set

    /** True saat sedang berpindah tab kategori (menampilkan loading state) */
    var isSwitchingCategory by mutableStateOf(false)
        private set

    // ========== FUNCTIONS ==========

    /**
     * Ganti kategori aktif yang ditampilkan di Home.
     *
     * @param category salah satu dari [CATEGORY_MOVIE], [CATEGORY_SERIES],
     *                   atau [CATEGORY_ANIMATION]
     */
    fun selectCategory(category: String) {
        if (category == selectedCategory) return

        selectedCategory = category
        isSwitchingCategory = true

        // Transisi singkat supaya perpindahan tab terasa responsif
        viewModelScope.launch {
            delay(CATEGORY_SWITCH_DELAY_MS)
            isSwitchingCategory = false
        }
    }

    /**
     * Load semua film dari API
     */
    fun loadFilms() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            try {
                // Load semua film sekaligus (tidak filter by type)
                films = repository.fetchAllFilms()
            } catch (e: Exception) {
                errorMessage = "Failed to load films: ${e.message}"
                films = emptyList()
            } finally {
                isLoading = false
            }
        }
    }

    /**
     * Retry loading films
     */
    fun retryLoadFilms() {
        loadFilms()
    }

    /**
     * Toggle favorite status untuk film
     *
     * @param film Film yang akan di-toggle
     */
    fun toggleFavorite(film: Film) {
        viewModelScope.launch {
            try {
                val updatedFilm = repository.toggleFavorite(film.id)

                // Update list dengan film yang sudah updated
                films = films.map {
                    if (it.id == updatedFilm.id) updatedFilm else it
                }
            } catch (e: Exception) {
                errorMessage = "Failed to update favorite: ${e.message}"
            }
        }
    }

    companion object {
        /** Kategori Movie (film) */
        const val CATEGORY_MOVIE = "FILM"

        /** Kategori Series */
        const val CATEGORY_SERIES = "SERIES"

        /** Kategori Animation (anime sudah digabung ke sini) */
        const val CATEGORY_ANIMATION = "ANIMATION"

        /** Durasi transisi saat berpindah tab kategori (ms) */
        private const val CATEGORY_SWITCH_DELAY_MS = 220L
    }
}
