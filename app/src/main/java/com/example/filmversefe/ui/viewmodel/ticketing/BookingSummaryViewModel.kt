package com.example.filmversefe.ui.viewmodel.ticketing

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.model.ticketing.Booking
import com.example.filmversefe.data.repository.TicketingRepository
import kotlinx.coroutines.launch

class BookingSummaryViewModel(
    private val repository: TicketingRepository
) : ViewModel() {

    var booking by mutableStateOf<Booking?>(null)
        private set

    var isCreating by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var seatLabels by mutableStateOf<List<String>>(emptyList())
        private set

    var cinemaCity by mutableStateOf<String?>(null)
        private set

    fun loadDetails(showtimeId: Int, seatIds: List<Int>) {
        viewModelScope.launch {
            try {
                val response = repository.getSeats(showtimeId)
                val seatMap = response.seats.associateBy { it.id }
                val labels = seatIds.mapNotNull { id ->
                    seatMap[id]?.let { "${it.rowLabel}${it.seatNumber}" }
                }
                if (labels.isNotEmpty()) {
                    seatLabels = labels
                }
                cinemaCity = response.studio?.cinema?.city
            } catch (_: Exception) {
                // Fallback graceful
            }
        }
    }

    fun createBooking(
        showtimeId: Int,
        seatIds: List<Int>,
        onSuccess: (Booking) -> Unit
    ) {
        viewModelScope.launch {
            isCreating = true
            errorMessage = null
            try {
                val response = repository.createBooking(showtimeId, seatIds)
                if (response.success) {
                    booking = response.booking
                    onSuccess(response.booking)
                } else {
                    errorMessage = "Failed to create booking"
                }
            } catch (e: Exception) {
                errorMessage = e.localizedMessage ?: "Failed to connect to the server"
            } finally {
                isCreating = false
            }
        }
    }
}
