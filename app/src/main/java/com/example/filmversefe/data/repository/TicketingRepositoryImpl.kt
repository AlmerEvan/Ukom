package com.example.filmversefe.data.repository

import com.example.filmversefe.data.api.TicketingApiService
import com.example.filmversefe.data.api.RefundResponse
import com.example.filmversefe.data.api.RefundRequestBody
import com.example.filmversefe.data.model.ticketing.BookingResponse
import com.example.filmversefe.data.model.ticketing.BookingsResponse
import com.example.filmversefe.data.model.ticketing.CinemasResponse
import com.example.filmversefe.data.model.ticketing.CreateBookingRequest
import com.example.filmversefe.data.model.ticketing.SeatsResponse
import com.example.filmversefe.data.model.ticketing.ShowtimesResponse
import com.example.filmversefe.data.model.ticketing.TicketsResponse

/**
 * Implementasi [TicketingRepository].
 */
class TicketingRepositoryImpl(
    private val api: TicketingApiService
) : TicketingRepository {

    override suspend fun getCinemas(filmId: String, providerId: Int?, city: String?): CinemasResponse {
        return api.getCinemas(filmId, providerId, city)
    }

    override suspend fun getShowtimes(filmId: String, cinemaId: Int, date: String): ShowtimesResponse {
        return api.getShowtimes(filmId, cinemaId, date)
    }

    override suspend fun getSeats(showtimeId: Int): SeatsResponse {
        return api.getSeats(showtimeId)
    }

    override suspend fun createBooking(showtimeId: Int, seatIds: List<Int>): BookingResponse {
        return api.createBooking(CreateBookingRequest(showtimeId, seatIds))
    }

    override suspend fun getBooking(bookingId: Int): BookingResponse {
        return api.getBooking(bookingId)
    }

    override suspend fun getBookingHistory(): BookingsResponse {
        return api.getBookingHistory()
    }

    override suspend fun getTickets(): TicketsResponse {
        return api.getTickets()
    }

    override suspend fun cancelBooking(bookingId: Int): BookingResponse {
        return api.cancelBooking(bookingId)
    }

    override suspend fun requestRefund(bookingId: Int, reason: String?): RefundResponse {
        return api.requestRefund(bookingId, RefundRequestBody(reason))
    }
}
