package com.example.filmversefe.ui.viewmodel.ticketing

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.model.ticketing.Booking
import com.example.filmversefe.data.repository.TicketingRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.OffsetDateTime
import java.time.ZoneOffset

class BookingStatusViewModel(
    private val repository: TicketingRepository
) : ViewModel() {

    var booking by mutableStateOf<Booking?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var isPolling by mutableStateOf(false)
        private set

    /** Pesan singkat hasil aksi (cancel / refund) untuk ditampilkan sebagai toast. */
    var actionMessage by mutableStateOf<String?>(null)
        private set

    /**
     * Sisa waktu bayar dalam detik, dihitung dari expiresAt dikurangi waktu sekarang.
     * Dipakai Tahap 5 untuk tampilan "Bayar dalam 14:32".
     */
    var secondsRemaining by mutableIntStateOf(0)
        private set

    private var pollingJob: Job? = null
    private var countdownJob: Job? = null

    fun startPolling(bookingId: Int) {
        if (isPolling) return
        isPolling = true

        pollingJob = viewModelScope.launch {
            while (isActive) {
                try {
                    val response = repository.getBooking(bookingId)
                    booking = response.booking
                    updateCountdown(response.booking)
                    if (response.booking.status != "PENDING") {
                        stopPolling()
                        break
                    }
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) break
                    errorMessage = e.localizedMessage ?: "Failed to refresh booking status"
                }
                delay(3_000)
            }
        }
    }

    fun stopPolling() {
        pollingJob?.cancel()
        countdownJob?.cancel()
        isPolling = false
    }

    /**
     * Memuat detail booking satu kali tanpa polling.
     * Digunakan oleh ETicketScreen untuk melihat tiket riwayat.
     */
    fun loadOnce(bookingId: Int) {
        if (booking?.id == bookingId) return
        booking = null
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val response = repository.getBooking(bookingId)
                booking = response.booking
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                errorMessage = e.localizedMessage ?: "Failed to load e-ticket"
            } finally {
                isLoading = false
            }
        }
    }

    fun cancelBooking(bookingId: Int) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val response = repository.cancelBooking(bookingId)
                booking = response.booking
                stopPolling()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                errorMessage = e.localizedMessage ?: "Failed to cancel booking"
            } finally {
                isLoading = false
            }
        }
    }

    fun requestRefund(bookingId: Int, reason: String? = null) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val response = repository.requestRefund(bookingId, reason)
                actionMessage = response.message ?: "Refund request sent."
                booking = booking?.copy(refundStatus = response.refundStatus ?: "requested")
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                errorMessage = e.localizedMessage ?: "Failed to request refund"
            } finally {
                isLoading = false
            }
        }
    }

    fun consumeActionMessage() {
        actionMessage = null
    }

    private fun updateCountdown(b: Booking) {
        countdownJob?.cancel()
        val expiresAt = b.expiresAt ?: return
        countdownJob = viewModelScope.launch {
            while (isActive) {
                val expiry = runCatching {
                    OffsetDateTime.parse(expiresAt).toEpochSecond()
                }.getOrNull() ?: break
                val remaining = expiry - OffsetDateTime.now(ZoneOffset.UTC).toEpochSecond()
                secondsRemaining = remaining.coerceAtLeast(0).toInt()
                if (secondsRemaining <= 0) break
                delay(1_000)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopPolling()
    }
}
