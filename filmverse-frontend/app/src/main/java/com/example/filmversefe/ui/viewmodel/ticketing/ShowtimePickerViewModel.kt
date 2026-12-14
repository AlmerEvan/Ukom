package com.example.filmversefe.ui.viewmodel.ticketing

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.api.RetrofitClient
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.data.model.ticketing.Cinema
import com.example.filmversefe.data.model.ticketing.Showtime
import com.example.filmversefe.data.repository.FilmRepository
import com.example.filmversefe.data.repository.TicketingRepository
import kotlinx.coroutines.launch
import java.time.LocalDate

class ShowtimePickerViewModel(
    private val repository: TicketingRepository,
    private val filmRepository: FilmRepository = FilmRepository(RetrofitClient.getApiService())
) : ViewModel() {

    var showtimes by mutableStateOf<List<Showtime>>(emptyList())
        private set

    var cinema by mutableStateOf<Cinema?>(null)
        private set

    var film by mutableStateOf<Film?>(null)
        private set

    // Format yyyy-MM-dd — sesuai yang diterima backend
    var selectedDate by mutableStateOf(LocalDate.now().toString())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun loadShowtimes(filmId: String, cinemaId: Int, date: String = selectedDate) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            // Muat detail film bila belum ada
            if (film == null && filmId.isNotBlank()) {
                try {
                    film = filmRepository.fetchFilmDetail(filmId)
                } catch (_: Exception) {
                    // Fallback gracefully bila gagal memuat detail film
                }
            }

            try {
                val response = repository.getShowtimes(filmId, cinemaId, date)
                showtimes = response.showtimes
                if (response.cinema != null) {
                    cinema = response.cinema
                } else if (cinema == null) {
                    cinema = showtimes.firstOrNull()?.cinema
                }
            } catch (e: Exception) {
                errorMessage = e.localizedMessage ?: "Failed to load showtimes"
            } finally {
                isLoading = false
            }
        }
    }

    fun selectDate(filmId: String, cinemaId: Int, date: String) {
        selectedDate = date
        loadShowtimes(filmId, cinemaId, date)
    }
}
