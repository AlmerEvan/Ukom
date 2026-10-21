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
 * Watchlist ViewModel
 *
 * Manages watchlist state (Tonton Nanti feature)
 * COMPLETELY SEPARATE from Favorite functionality
 *
 * Watchlist = "Saved to watch later"
 * Favorite = "Liked/loved content"
 *
 * @param repository FilmRepository instance
 */
class WatchlistViewModel(
    private val repository: FilmRepository
) : ViewModel() {

    // State for watchlist films
    var watchlistFilms by mutableStateOf<List<Film>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        loadWatchlist()
    }

    /**
     * Load watchlist films from repository
     */
    fun loadWatchlist() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                // TODO: Replace with actual repository call when backend is integrated
                // watchlistFilms = repository.getWatchlistFilms()
                
                // For now, using dummy data
                watchlistFilms = com.example.filmversefe.data.repository.DummyFilmRepository
                    .getWatchlistFilms()
                
            } catch (e: Exception) {
                errorMessage = "Failed to load watchlist: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    /**
     * Toggle watchlist status for a film
     * 
     * @param film Film to toggle
     */
    fun toggleWatchlist(film: Film) {
        viewModelScope.launch {
            try {
                // TODO: Call repository to update watchlist status
                // repository.toggleWatchlist(film.id)
                
                // For now, update local state
                val updatedFilm = film.copy(isWatchlist = !film.isWatchlist)
                
                if (updatedFilm.isWatchlist) {
                    watchlistFilms = watchlistFilms + updatedFilm
                } else {
                    watchlistFilms = watchlistFilms.filter { it.id != film.id }
                }
                
            } catch (e: Exception) {
                errorMessage = "Failed to update watchlist: ${e.message}"
            }
        }
    }

    /**
     * Remove film from watchlist
     * 
     * @param film Film to remove
     */
    fun removeFromWatchlist(film: Film) {
        viewModelScope.launch {
            try {
                // TODO: Call repository to remove from watchlist
                // repository.removeFromWatchlist(film.id)
                
                watchlistFilms = watchlistFilms.filter { it.id != film.id }
                
            } catch (e: Exception) {
                errorMessage = "Failed to remove from watchlist: ${e.message}"
            }
        }
    }
    
    /**
     * Toggle favorite status for a film
     * 
     * @param film Film to toggle
     */
    fun toggleFavorite(film: Film) {
        viewModelScope.launch {
            try {
                val updatedFilm = repository.toggleFavorite(film.id)
                
                // Update the film in watchlist
                watchlistFilms = watchlistFilms.map {
                    if (it.id == updatedFilm.id) updatedFilm else it
                }
                
            } catch (e: Exception) {
                errorMessage = "Failed to update favorite: ${e.message}"
            }
        }
    }

    /**
     * Retry loading watchlist
     */
    fun retryLoad() {
        loadWatchlist()
    }
}
