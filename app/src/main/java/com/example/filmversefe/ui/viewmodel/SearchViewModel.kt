package com.example.filmversefe.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.data.repository.FilmRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Search Screen ViewModel
 *
 * Mengelola state untuk Search Screen:
 * - Query search
 * - Hasil search
 * - Loading state
 * - Error handling
 *
 * Dependency Injection: Manual via Compose viewModel()
 */
class SearchViewModel(
    private val repository: FilmRepository
) : ViewModel() {

    // ========== STATE ==========

    /** Search query */
    var searchQuery by mutableStateOf("")
        private set

    /** Hasil search */
    var searchResults by mutableStateOf<List<Film>>(emptyList())
        private set

    /** Film yang paling banyak dicari (dipakai section "Popular Search") */
    var popularFilms by mutableStateOf<List<Film>>(emptyList())
        private set

    /** Loading state */
    var isLoading by mutableStateOf(false)
        private set

    /** True setelah user mengetik (live search) */
    var hasSearched by mutableStateOf(false)
        private set

    /** Error message */
    var errorMessage by mutableStateOf<String?>(null)
        private set

    /** Job pencarian aktif (dibatalkan bila query berubah) */
    private var searchJob: Job? = null

    init {
        loadPopularFilms()
    }

    // ========== FUNCTIONS ==========

    /**
     * Load film yang paling banyak dicari untuk section "Popular Search".
     *
     * Film dengan vote count tertinggi dipakai sebagai proxy "paling dicari".
     */
    fun loadPopularFilms() {
        viewModelScope.launch {
            try {
                popularFilms = repository.fetchAllFilms()
                    .sortedByDescending { it.voteCount }
                    .take(POPULAR_FILMS_LIMIT)
            } catch (e: Exception) {
                popularFilms = emptyList()
            }
        }
    }

    /**
     * Update search query dan langsung menjalankan pencarian (live search).
     *
     * Pencarian dibatalkan & di-debounce selama [SEARCH_DEBOUNCE_MS] supaya
     * request sebelumnya tidak menimpa hasil yang baru (race condition).
     *
     * @param query Search keyword
     */
    fun updateSearchQuery(query: String) {
        searchQuery = query

        // Batalkan pencarian sebelumnya
        searchJob?.cancel()

        if (query.isBlank()) {
            searchResults = emptyList()
            errorMessage = null
            hasSearched = false
            isLoading = false
            return
        }

        hasSearched = true
        searchJob = viewModelScope.launch {
            isLoading = true
            delay(SEARCH_DEBOUNCE_MS)

            try {
                searchResults = repository.searchFilms(query)
            } catch (e: Exception) {
                errorMessage = "Gagal mencari film: ${e.message}"
                searchResults = emptyList()
            } finally {
                isLoading = false
            }
        }
    }

    /**
     * Execute search - dipanggil saat user menekan ENTER / tombol search
     */
    fun executeSearch() {
        val query = searchQuery
        if (query.isBlank()) {
            clearSearch()
            return
        }

        // Batalkan pencarian sebelumnya & jalankan tanpa debounce
        searchJob?.cancel()
        hasSearched = true

        searchJob = viewModelScope.launch {
            isLoading = true
            try {
                searchResults = repository.searchFilms(query)
            } catch (e: Exception) {
                errorMessage = "Gagal mencari film: ${e.message}"
                searchResults = emptyList()
            } finally {
                isLoading = false
            }
        }
    }

    /**
     * Clear search
     */
    fun clearSearch() {
        searchJob?.cancel()
        searchQuery = ""
        searchResults = emptyList()
        errorMessage = null
        hasSearched = false
        isLoading = false
    }

    /**
     * Toggle favorite status
     *
     * @param film Film yang akan di-toggle
     */
    fun toggleFavorite(film: Film) {
        viewModelScope.launch {
            try {
                val updatedFilm = repository.toggleFavorite(film.id)

                // Update search results dengan film yang sudah updated
                searchResults = searchResults.map {
                    if (it.id == updatedFilm.id) updatedFilm else it
                }
            } catch (e: Exception) {
                errorMessage = "Failed to update favorite: ${e.message}"
            }
        }
    }
    
    /**
     * Toggle watchlist status
     *
     * @param film Film yang akan di-toggle
     */
    fun toggleWatchlist(film: Film) {
        viewModelScope.launch {
            try {
                val updatedFilm = repository.toggleWatchlist(film.id)

                // Update search results dengan film yang sudah updated
                searchResults = searchResults.map {
                    if (it.id == updatedFilm.id) updatedFilm else it
                }
            } catch (e: Exception) {
                errorMessage = "Failed to update watchlist: ${e.message}"
            }
        }
    }

    companion object {
        /** Debounce live search (ms) */
        private const val SEARCH_DEBOUNCE_MS = 300L

        /** Jumlah film pada section "Popular Search" */
        private const val POPULAR_FILMS_LIMIT = 9
    }
}
