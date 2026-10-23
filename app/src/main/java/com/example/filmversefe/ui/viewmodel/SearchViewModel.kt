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

    /**
     * Token request terakhir.
     *
     * Dipakai untuk mengabaikan hasil pencarian yang sudah basi (race
     * condition antar request).
     */
    private var searchToken = 0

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
     * - Pencarian dibatalkan & di-debounce selama [SEARCH_DEBOUNCE_MS] agar
     *   tidak ada request bertumpuk.
     * - Hasil basi diabaikan lewat [searchToken].
     * - Pencarian hanya mencocokkan **judul** film (case-insensitive).
     *
     * @param query Search keyword
     */
    fun updateSearchQuery(query: String) {
        searchQuery = query

        // Batalkan pencarian sebelumnya
        searchJob?.cancel()
        val token = ++searchToken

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
                val results = filterByTitle(repository.searchFilms(query), query)
                if (token == searchToken) {
                    searchResults = results
                }
            } catch (e: Exception) {
                if (token == searchToken) {
                    errorMessage = "Failed to search films: ${e.message}"
                    searchResults = emptyList()
                }
            } finally {
                if (token == searchToken) {
                    isLoading = false
                }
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
        val token = ++searchToken
        hasSearched = true

        searchJob = viewModelScope.launch {
            isLoading = true
            try {
                val results = filterByTitle(repository.searchFilms(query), query)
                if (token == searchToken) {
                    searchResults = results
                }
            } catch (e: Exception) {
                if (token == searchToken) {
                    errorMessage = "Failed to search films: ${e.message}"
                    searchResults = emptyList()
                }
            } finally {
                if (token == searchToken) {
                    isLoading = false
                }
            }
        }
    }

    /**
     * Clear search
     */
    fun clearSearch() {
        searchJob?.cancel()
        searchToken++
        searchQuery = ""
        searchResults = emptyList()
        errorMessage = null
        hasSearched = false
        isLoading = false
    }

    /**
     * Filter hasil pencarian **hanya berdasarkan judul film**.
     *
     * - Pencocokan case-insensitive dengan "contains"
     * - Judul yang diawali query didahulukan, lalu judul yang mengandung query
     *
     * @param films Hasil mentah dari repository
     * @param query Keyword pencarian
     */
    private fun filterByTitle(films: List<Film>, query: String): List<Film> {
        val keyword = query.trim()
        if (keyword.isEmpty()) return emptyList()

        val startsWith = films.filter { it.title.startsWith(keyword, ignoreCase = true) }
        val contains = films.filter {
            !it.title.startsWith(keyword, ignoreCase = true) &&
                it.title.contains(keyword, ignoreCase = true)
        }
        return startsWith + contains
    }

    companion object {
        /** Debounce live search (ms) */
        private const val SEARCH_DEBOUNCE_MS = 300L

        /** Jumlah film pada section "Popular Search" */
        private const val POPULAR_FILMS_LIMIT = 9
    }
}
