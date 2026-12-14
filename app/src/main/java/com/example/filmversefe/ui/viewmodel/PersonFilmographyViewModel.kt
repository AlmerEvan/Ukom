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
 * ViewModel untuk PersonFilmographyScreen
 *
 * Mengelola daftar film yang pernah dibintangi atau disutradarai seorang tokoh.
 */
class PersonFilmographyViewModel(
    private val repository: FilmRepository
) : ViewModel() {

    var films by mutableStateOf<List<Film>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var currentLoadedPersonId by mutableStateOf<String?>(null)
        private set

    var currentLoadedRole by mutableStateOf<String?>(null)
        private set

    fun loadFilmography(personId: String, role: String) {
        if (personId.isBlank()) return
        val normalizedRole = role.lowercase().trim()

        if (currentLoadedPersonId != personId || currentLoadedRole != normalizedRole) {
            films = emptyList()
            isLoading = true
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                films = repository.fetchFilmsByPerson(personId, normalizedRole)
                currentLoadedPersonId = personId
                currentLoadedRole = normalizedRole
            } catch (e: Exception) {
                errorMessage = "Failed to load filmography: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun retryLoad(personId: String, role: String) {
        loadFilmography(personId, role)
    }
}
