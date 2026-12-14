package com.example.filmversefe.ui.viewmodel.ticketing

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.model.ticketing.Seat
import com.example.filmversefe.data.repository.TicketingRepository
import kotlinx.coroutines.launch

class SeatPickerViewModel(
    private val repository: TicketingRepository
) : ViewModel() {

    var seats by mutableStateOf<List<Seat>>(emptyList())
        private set

    var selectedSeatIds by mutableStateOf<Set<Int>>(emptySet())
        private set

    var price by mutableStateOf(0L)
        private set

    var studioType by mutableStateOf<String?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    val selectedCount: Int get() = selectedSeatIds.size

    val totalPrice: Long get() = price * selectedCount

    fun loadSeats(showtimeId: Int) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            selectedSeatIds = emptySet()
            studioType = null
            try {
                val response = repository.getSeats(showtimeId)
                seats = response.seats
                price = response.price
                studioType = response.studio?.type
            } catch (e: Exception) {
                errorMessage = e.localizedMessage ?: "Failed to load the seat map"
            } finally {
                isLoading = false
            }
        }
    }

    /** Toggle pilihan kursi. Hanya kursi berstatus "available" yang bisa dipilih. Max 6. */
    fun toggleSeat(seatId: Int) {
        val seat = seats.find { it.id == seatId } ?: return
        if (seat.status != "available") return

        selectedSeatIds = if (selectedSeatIds.contains(seatId)) {
            selectedSeatIds - seatId
        } else {
            if (selectedSeatIds.size >= 6) return   // max 6 kursi per pesanan
            selectedSeatIds + seatId
        }
    }
}
