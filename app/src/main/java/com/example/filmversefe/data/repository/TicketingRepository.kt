package com.example.filmversefe.data.repository

import com.example.filmversefe.data.model.ticketing.BookingResponse
import com.example.filmversefe.data.model.ticketing.BookingsResponse
import com.example.filmversefe.data.model.ticketing.CinemasResponse
import com.example.filmversefe.data.model.ticketing.SeatsResponse
import com.example.filmversefe.data.model.ticketing.ShowtimesResponse
import com.example.filmversefe.data.model.ticketing.TicketsResponse
import com.example.filmversefe.data.api.RefundResponse

/**
 * Kontrak data layer untuk fitur ticketing bioskop.
 */
interface TicketingRepository {
    suspend fun getCinemas(filmId: String, providerId: Int? = null, city: String? = null): CinemasResponse
    suspend fun getShowtimes(filmId: String, cinemaId: Int, date: String): ShowtimesResponse
    suspend fun getSeats(showtimeId: Int): SeatsResponse
    suspend fun createBooking(showtimeId: Int, seatIds: List<Int>): BookingResponse
    suspend fun getBooking(bookingId: Int): BookingResponse
    suspend fun getBookingHistory(): BookingsResponse
    suspend fun getTickets(): TicketsResponse
    suspend fun cancelBooking(bookingId: Int): BookingResponse
    suspend fun requestRefund(bookingId: Int, reason: String? = null): RefundResponse
}
