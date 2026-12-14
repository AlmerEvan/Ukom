package com.example.filmversefe.data.api

import com.example.filmversefe.data.model.ticketing.BookingResponse
import com.example.filmversefe.data.model.ticketing.BookingsResponse
import com.example.filmversefe.data.model.ticketing.CinemasResponse
import com.example.filmversefe.data.model.ticketing.CreateBookingRequest
import com.example.filmversefe.data.model.ticketing.SeatsResponse
import com.example.filmversefe.data.model.ticketing.ShowtimesResponse
import com.example.filmversefe.data.model.ticketing.TicketsResponse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Ticketing API Service
 *
 * Semua endpoint dilindungi Bearer token (dihandle RetrofitClient.tokenProvider).
 */
interface TicketingApiService {

    /** Cabang bioskop yang memutar film tertentu */
    @GET("films/{id}/cinemas")
    suspend fun getCinemas(
        @Path("id") filmId: String,
        @Query("provider_id") providerId: Int? = null,
        @Query("city") city: String? = null
    ): CinemasResponse

    /** Jadwal tayang film di bioskop pada tanggal tertentu */
    @GET("films/{id}/showtimes")
    suspend fun getShowtimes(
        @Path("id") filmId: String,
        @Query("cinema_id") cinemaId: Int,
        @Query("date") date: String          // "yyyy-MM-dd"
    ): ShowtimesResponse

    /** Denah + status kursi untuk satu jadwal */
    @GET("showtimes/{id}/seats")
    suspend fun getSeats(
        @Path("id") showtimeId: Int
    ): SeatsResponse

    /** Buat pesanan baru + kunci kursi */
    @POST("bookings")
    suspend fun createBooking(
        @Body request: CreateBookingRequest
    ): BookingResponse

    /** Status pesanan (dipakai polling) */
    @GET("bookings/{id}")
    suspend fun getBooking(
        @Path("id") bookingId: Int
    ): BookingResponse

    /** Riwayat pesanan / Tiket Saya */
    @GET("bookings")
    suspend fun getBookingHistory(): BookingsResponse

    /** Tiket terbit user, dipisahkan menjadi aktif dan riwayat */
    @GET("tickets")
    suspend fun getTickets(): TicketsResponse

    /** Batalkan pesanan PENDING */
    @POST("bookings/{id}/cancel")
    suspend fun cancelBooking(
        @Path("id") bookingId: Int
    ): BookingResponse

    /** Ajukan refund untuk pesanan PAID */
    @POST("bookings/{id}/refund-request")
    suspend fun requestRefund(
        @Path("id") bookingId: Int,
        @Body body: RefundRequestBody
    ): RefundResponse
}

@Serializable
data class RefundRequestBody(
    @SerialName("reason") val reason: String? = null
)

@Serializable
data class RefundResponse(
    @SerialName("success") val success: Boolean = true,
    @SerialName("message") val message: String? = null,
    @SerialName("refund_status") val refundStatus: String? = null
)
