package com.example.filmversefe.ui.viewmodel.ticketing

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.model.ticketing.Cinema
import com.example.filmversefe.data.repository.TicketingRepository
import kotlinx.coroutines.launch

class CinemaPickerViewModel(
    private val repository: TicketingRepository
) : ViewModel() {

    var cinemas by mutableStateOf<List<Cinema>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun loadCinemas(filmId: String, providerId: Int? = null, city: String? = null) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                cinemas = repository.getCinemas(filmId, providerId, city).cinemas
            } catch (e: Exception) {
                errorMessage = e.localizedMessage ?: "Failed to load cinemas"
            } finally {
                isLoading = false
            }
        }
    }
}
