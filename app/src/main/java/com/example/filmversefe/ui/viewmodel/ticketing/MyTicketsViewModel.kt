package com.example.filmversefe.ui.viewmodel.ticketing

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.model.ticketing.UserTicket
import com.example.filmversefe.data.repository.TicketingRepository
import java.time.OffsetDateTime
import java.time.ZoneOffset
import kotlinx.coroutines.launch

class MyTicketsViewModel(
    private val repository: TicketingRepository
) : ViewModel() {

    var tickets by mutableStateOf<List<UserTicket>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun loadHistory() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val response = repository.getTickets()
                tickets = (response.active + response.history).distinctBy { it.id }
            } catch (e: Exception) {
                errorMessage = e.localizedMessage ?: "Failed to load ticket history"
            } finally {
                isLoading = false
            }
        }
    }

    fun isActive(ticket: UserTicket): Boolean {
        if (!ticket.status.equals("active", ignoreCase = true)) return false

        val showtime = ticket.showtimeDatetime ?: return true
        return try {
            OffsetDateTime.parse(showtime).isAfter(OffsetDateTime.now(ZoneOffset.UTC))
        } catch (_: Exception) {
            true
        }
    }

    fun activeTickets(): List<UserTicket> = tickets.filter(::isActive)

    fun historyTickets(): List<UserTicket> = tickets.filterNot(::isActive)
}
