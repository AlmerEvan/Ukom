package com.example.filmversefe.data.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

@Serializable
data class CinemaOwnerDetail(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String,
    @SerialName("address") val address: String,
    @SerialName("city") val city: String,
    @SerialName("phone") val phone: String? = null,
    @SerialName("photo_url") val photoUrl: String? = null,
    @SerialName("studio_count") val studioCount: Int = 0
)

typealias OwnerCinemaDto = CinemaOwnerDetail

@Serializable
data class UpdateCinemaRequest(
    @SerialName("name") val name: String,
    @SerialName("address") val address: String,
    @SerialName("city") val city: String,
    @SerialName("phone") val phone: String? = null,
    @SerialName("photo_url") val photoUrl: String? = null
)

@Serializable
data class StudioItem(
    @SerialName("id") val id: Int = 0,
    @SerialName("name") val name: String = "",
    @SerialName("capacity") val capacity: Int? = null,
    @SerialName("type") val type: String = "REGULAR",
    @SerialName("seat_count") val seatCount: Int = 0
)

/**
 * Balasan API saat membuat / mengubah studio.
 * Backend mengirim objek bersampul: `{ success: true, studio: { ... } }`.
 */
@Serializable
data class StudioResponse(
    @SerialName("success") val success: Boolean = true,
    @SerialName("studio") val studio: StudioItem? = null
)

/**
 * Balasan API saat membuat / mengubah jadwal tayang.
 * Backend mengirim objek bersampul: `{ success: true, showtime: { ... } }`.
 */
@Serializable
data class ShowtimeResponse(
    @SerialName("success") val success: Boolean = true,
    @SerialName("showtime") val showtime: ShowtimeOwnerItem? = null
)

@Serializable
data class CreateStudioRequest(
    @SerialName("name") val name: String,
    @SerialName("capacity") val capacity: Int? = null,
    @SerialName("type") val type: String = "REGULAR"
)

@Serializable
data class GenerateSeatsRequest(
    @SerialName("rows") val rows: List<String>,
    @SerialName("seats_per_row") val seatsPerRow: Int
)

@Serializable
data class GenerateSeatsResponse(
    @SerialName("total_seats") val totalSeats: Int = 0,
    @SerialName("message") val message: String = ""
)

@Serializable
data class ShowtimeOwnerItem(
    @SerialName("id") val id: Int = 0,
    @SerialName("film_id") val filmId: String = "",
    @SerialName("film_title") val filmTitle: String? = null,
    @SerialName("film_poster") val filmPoster: String? = null,
    @SerialName("studio_id") val studioId: Int = 0,
    @SerialName("studio_name") val studioName: String? = null,
    @SerialName("studio_type") val studioType: String? = null,
    @SerialName("start_time") val startTime: String = "",
    @SerialName("end_time") val endTime: String? = null,
    @SerialName("price") val price: Long = 0L,
    @SerialName("language") val language: String = "SUBTITLE",
    @SerialName("booked_seats") val bookedSeats: Int = 0,
    @SerialName("total_seats") val totalSeats: Int = 0
)

@Serializable
data class BulkShowtimeRequest(
    @SerialName("film_id") val filmId: String,
    @SerialName("studio_id") val studioId: Int,
    @SerialName("date") val date: String,
    @SerialName("times") val times: List<String>,
    @SerialName("price") val price: Long
)

@Serializable
data class BulkShowtimeSkipped(
    val time: String = "",
    val reason: String = ""
)

@Serializable
data class BulkShowtimeResponse(
    @SerialName("success") val success: Boolean = true,
    @SerialName("message") val message: String? = null,
    val created: List<ShowtimeOwnerItem> = emptyList(),
    val skipped: List<BulkShowtimeSkipped> = emptyList()
)

@Serializable
data class CreateShowtimeRequest(
    @SerialName("film_id") val filmId: String,
    @SerialName("studio_id") val studioId: Int,
    @SerialName("start_time") val startTime: String,
    @SerialName("price") val price: Long
)

@Serializable
data class UpdateShowtimeRequest(
    @SerialName("start_time") val startTime: String,
    @SerialName("price") val price: Long
)

@Serializable
data class SalesPeriod(
    val from: String,
    val to: String
)

@Serializable
data class SalesSummary(
    @SerialName("total_bookings") val totalBookings: Int = 0,
    @SerialName("total_revenue") val totalRevenue: Long = 0L,
    @SerialName("total_tickets") val totalTickets: Int = 0
)

@Serializable
data class FilmSalesItem(
    @SerialName("film_id") val filmId: String,
    @SerialName("film_title") val filmTitle: String,
    @SerialName("film_poster") val filmPoster: String? = null,
    val bookings: Int = 0,
    val tickets: Int = 0,
    val revenue: Long = 0L
)

@Serializable
data class DateSalesItem(
    val date: String,
    val bookings: Int = 0,
    val revenue: Long = 0L
)

@Serializable
data class SalesReportResponse(
    val period: SalesPeriod? = null,
    val summary: SalesSummary = SalesSummary(),
    @SerialName("by_film") val byFilm: List<FilmSalesItem> = emptyList(),
    @SerialName("by_date") val byDate: List<DateSalesItem> = emptyList()
)

@Serializable
data class FilmSubmissionItem(
    val id: Int = 0,
    @SerialName("title_id") val titleId: String = "",
    val title: String? = null,
    @SerialName("poster_url") val posterUrl: String? = null,
    val status: String = "pending", // pending | approved | rejected
    @SerialName("rejection_reason") val rejectionReason: String? = null,
    @SerialName("removal_status") val removalStatus: String = "none",
    @SerialName("submitted_at") val submittedAt: String? = null
)

@Serializable
data class CatalogFilmItem(
    val id: String,
    val title: String,
    @SerialName("poster_url") val posterUrl: String? = null,
    @SerialName("release_date") val releaseDate: String? = null
)

@Serializable
data class SubmitFilmRequest(
    @SerialName("title_id") val titleId: String
)

@Serializable
data class MessageResponse(val message: String = "")

@Serializable
data class GenreItem(val id: Int, val name: String)

@Serializable
data class PersonItem(val id: String, val name: String)

@Serializable
data class FormDataResponse(
    val genres: List<GenreItem> = emptyList(),
    val people: List<PersonItem> = emptyList()
)

@Serializable
data class CastInput(
    @SerialName("person_id") val personId: String,
    val character: String? = null,
    val order: Int? = null
)

@Serializable
data class CrewInput(
    @SerialName("person_id") val personId: String,
    val job: String,
    val order: Int? = null
)

/**
 * Pengajuan JUDUL BARU. Hanya judul yang wajib; detail film lain
 * (sinopsis, poster, durasi, genre, cast, crew) dilengkapi admin
 * sebelum film diverifikasi dan bisa tayang.
 */
@Serializable
data class SubmitNewFilmRequest(
    val title: String,
    val synopsis: String? = null,
    @SerialName("release_date") val releaseDate: String? = null,
    val duration: Int? = null,
    @SerialName("poster_url") val posterUrl: String? = null,
    @SerialName("backdrop_url") val backdropUrl: String? = null,
    @SerialName("trailer_url") val trailerUrl: String? = null,
    val genres: List<Int> = emptyList(),
    val cast: List<CastInput> = emptyList(),
    val crew: List<CrewInput> = emptyList()
)

interface CinemaOwnerApiService {
    // Bioskop
    @GET("owner/cinema")
    suspend fun getCinema(): Response<CinemaOwnerDetail>

    @PUT("owner/cinema")
    suspend fun updateCinema(@Body req: UpdateCinemaRequest): Response<CinemaOwnerDetail>

    // Studio
    @GET("owner/studios")
    suspend fun getStudios(): Response<List<StudioItem>>

    @POST("owner/studios")
    suspend fun createStudio(@Body req: CreateStudioRequest): Response<StudioResponse>

    @PUT("owner/studios/{id}")
    suspend fun updateStudio(@Path("id") id: Int, @Body req: CreateStudioRequest): Response<StudioResponse>

    @DELETE("owner/studios/{id}")
    suspend fun deleteStudio(@Path("id") id: Int): Response<Void>

    @POST("owner/studios/{id}/seats/generate")
    suspend fun generateSeats(@Path("id") id: Int, @Body req: GenerateSeatsRequest): Response<GenerateSeatsResponse>

    // Showtime
    @GET("owner/showtimes")
    suspend fun getShowtimes(@Query("date") date: String? = null): Response<List<ShowtimeOwnerItem>>

    @POST("owner/showtimes")
    suspend fun createShowtime(@Body req: CreateShowtimeRequest): Response<ShowtimeResponse>

    @POST("owner/showtimes/bulk")
    suspend fun createShowtimesBulk(@Body req: BulkShowtimeRequest): Response<BulkShowtimeResponse>

    @DELETE("owner/showtimes/{id}")
    suspend fun deleteShowtime(@Path("id") id: Int): Response<Void>

    @PUT("owner/showtimes/{id}")
    suspend fun updateShowtime(
        @Path("id") id: Int,
        @Body req: UpdateShowtimeRequest
    ): Response<ShowtimeResponse>

    // Laporan
    @GET("owner/reports/sales")
    suspend fun getSalesReport(
        @Query("from") from: String,
        @Query("to") to: String
    ): Response<SalesReportResponse>

    // Film Submission — form-data dan catalog HARUS sebelum {id} di backend route
    @GET("owner/films/form-data")
    suspend fun getFormData(): Response<FormDataResponse>

    @GET("owner/films/catalog")
    suspend fun getCatalog(@Query("q") q: String? = null): Response<List<CatalogFilmItem>>

    @GET("owner/films")
    suspend fun getSubmissions(@Query("status") status: String? = null): Response<List<FilmSubmissionItem>>

    @POST("owner/films")
    suspend fun submitNewFilm(@Body req: SubmitNewFilmRequest): Response<FilmSubmissionItem>

    /** Ajukan film yang sudah ada di katalog (tanpa mengubah data filmnya). */
    @POST("owner/films")
    suspend fun submitExistingFilm(@Body req: SubmitFilmRequest): Response<FilmSubmissionItem>

    @DELETE("owner/films/{id}")
    suspend fun requestRemoval(@Path("id") id: Int): Response<MessageResponse>
}
