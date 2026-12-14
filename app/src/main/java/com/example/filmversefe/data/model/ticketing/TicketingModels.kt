package com.example.filmversefe.data.model.ticketing

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ─── Provider / Cinema ───────────────────────────────────────────

@Serializable
data class CinemaProvider(
    @SerialName("id") val id: Int,
    @SerialName("key") val key: String,
    @SerialName("name") val name: String,
    @SerialName("logo_url") val logoUrl: String? = null
)

@Serializable
data class Cinema(
    @SerialName("id") val id: Int = 0,
    @SerialName("name") val name: String = "",
    @SerialName("city") val city: String = "",
    @SerialName("address") val address: String = "",
    @SerialName("latitude") val latitude: Double? = null,
    @SerialName("longitude") val longitude: Double? = null,
    @SerialName("provider") val provider: CinemaProvider? = null,
    @SerialName("provider_name") val providerName: String? = null,
    @SerialName("provider_logo") val providerLogo: String? = null
)

@Serializable
data class CinemasResponse(
    @SerialName("success") val success: Boolean,
    @SerialName("film_id") val filmId: String,
    @SerialName("film_title") val filmTitle: String,
    @SerialName("cinemas") val cinemas: List<Cinema>
)

// ─── Showtime ─────────────────────────────────────────────────────

@Serializable
data class Studio(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String,
    @SerialName("type") val type: String,   // REGULAR/IMAX/4DX/PREMIERE
    @SerialName("cinema") val cinema: Cinema? = null
)

@Serializable
data class ShowtimeTitle(
    @SerialName("id") val id: String? = null,
    @SerialName("title") val title: String? = null
)

@Serializable
data class Showtime(
    @SerialName("id") val id: Int,
    @SerialName("start_time") val startTime: String,
    @SerialName("end_time") val endTime: String,
    @SerialName("price") val price: Long,
    @SerialName("studio") val studio: Studio,
    @SerialName("cinema") val cinema: Cinema? = null,
    @SerialName("title") val title: ShowtimeTitle? = null,
    @SerialName("total_seats") val totalSeats: Int? = null,
    @SerialName("available_seats") val availableSeats: Int? = null
)

@Serializable
data class ShowtimesResponse(
    @SerialName("success") val success: Boolean,
    @SerialName("cinema") val cinema: Cinema? = null,
    @SerialName("date") val date: String,
    @SerialName("showtimes") val showtimes: List<Showtime>
)

// ─── Seat ─────────────────────────────────────────────────────────

@Serializable
data class Seat(
    @SerialName("id") val id: Int,
    @SerialName("row_label") val rowLabel: String,
    @SerialName("seat_number") val seatNumber: Int,
    @SerialName("seat_type") val seatType: String,   // REGULAR/SWEETBOX
    @SerialName("status") val status: String          // available/locked/booked
)

@Serializable
data class SeatsResponse(
    @SerialName("success") val success: Boolean,
    @SerialName("showtime_id") val showtimeId: Int,
    @SerialName("price") val price: Long,
    @SerialName("studio") val studio: Studio? = null,
    @SerialName("seats") val seats: List<Seat>
)

// ─── Booking ──────────────────────────────────────────────────────

@Serializable
data class CreateBookingRequest(
    @SerialName("showtime_id") val showtimeId: Int,
    @SerialName("seat_ids") val seatIds: List<Int>
)

@Serializable
data class BookingPayment(
    @SerialName("snap_token") val snapToken: String? = null,
    @SerialName("redirect_url") val redirectUrl: String? = null
)

@Serializable
data class Booking(
    @SerialName("id") val id: Int,
    @SerialName("booking_code") val bookingCode: String,
    @SerialName("status") val status: String,     // PENDING/PAID/EXPIRED/CANCELLED/FAILED
    @SerialName("total_seats") val totalSeats: Int,
    @SerialName("seat_labels") val seatLabels: String? = null,
    @SerialName("subtotal") val subtotal: Long,
    @SerialName("service_fee") val serviceFee: Long,
    @SerialName("total_amount") val totalAmount: Long,
    @SerialName("expires_at") val expiresAt: String? = null,
    @SerialName("paid_at") val paidAt: String? = null,
    @SerialName("refund_status") val refundStatus: String? = null,
    @SerialName("showtime") val showtime: Showtime? = null,
    @SerialName("payment") val payment: BookingPayment? = null,
    @SerialName("ticket") val ticket: Ticket? = null
)

@Serializable
data class BookingResponse(
    @SerialName("success") val success: Boolean,
    @SerialName("booking") val booking: Booking
)

@Serializable
data class BookingsResponse(
    @SerialName("success") val success: Boolean,
    @SerialName("bookings") val bookings: List<Booking>
)

// ─── Ticket ───────────────────────────────────────────────────────

@Serializable
data class Ticket(
    @SerialName("id") val id: Int? = null,
    @SerialName("ticket_code") val ticketCode: String,
    @SerialName("qr_payload") val qrPayload: String? = null,
    @SerialName("issued_at") val issuedAt: String? = null,
    @SerialName("status") val status: String? = null
)

@Serializable
data class UserTicket(
    @SerialName("id") val id: Int,
    @SerialName("booking_id") val bookingId: Int? = null,
    @SerialName("booking_code") val bookingCode: String? = null,
    @SerialName("ticket_code") val ticketCode: String? = null,
    @SerialName("film_title") val filmTitle: String? = null,
    @SerialName("poster_url") val posterUrl: String? = null,
    @SerialName("cinema_name") val cinemaName: String? = null,
    @SerialName("studio_name") val studioName: String? = null,
    @SerialName("show_date") val showDate: String? = null,
    @SerialName("show_time") val showTime: String? = null,
    @SerialName("showtime_datetime") val showtimeDatetime: String? = null,
    @SerialName("seat_numbers") val seatNumbers: List<String> = emptyList(),
    @SerialName("total_price") val totalPrice: Long = 0,
    @SerialName("status") val status: String = "active",
    @SerialName("qr_code") val qrCode: String? = null
)

@Serializable
data class TicketsResponse(
    @SerialName("success") val success: Boolean,
    @SerialName("active") val active: List<UserTicket> = emptyList(),
    @SerialName("history") val history: List<UserTicket> = emptyList()
)
