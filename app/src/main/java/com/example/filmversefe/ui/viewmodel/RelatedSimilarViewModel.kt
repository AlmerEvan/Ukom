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
 * ViewModel untuk Related Films dan Similar Films Screen
 */
class RelatedSimilarViewModel(
    private val repository: FilmRepository
) : ViewModel() {

    var films by mutableStateOf<List<Film>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun loadRelated(filmId: String) {
        if (filmId.isBlank()) return
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                films = repository.fetchRelatedFilms(filmId)
            } catch (_: Exception) {
                errorMessage = "Failed to load related films. Check your connection."
            } finally {
                isLoading = false
            }
        }
    }

    fun loadSimilar(filmId: String) {
        if (filmId.isBlank()) return
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                films = repository.fetchSimilarFilms(filmId)
            } catch (_: Exception) {
                errorMessage = "Failed to load similar films. Check your connection."
            } finally {
                isLoading = false
            }
        }
    }
}
