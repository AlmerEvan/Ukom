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
 * ViewModel untuk Genre Films Screen
 */
class GenreFilmsViewModel(
    private val repository: FilmRepository
) : ViewModel() {

    var films by mutableStateOf<List<Film>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun loadFilmsByGenre(genre: String) {
        if (genre.isBlank()) return
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                films = repository.fetchFilmsByGenre(genre)
            } catch (_: Exception) {
                errorMessage = "Failed to load $genre films. Check your connection."
            } finally {
                isLoading = false
            }
        }
    }
}
