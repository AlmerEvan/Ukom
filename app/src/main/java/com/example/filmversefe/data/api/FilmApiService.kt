package com.example.filmversefe.data.api

import com.example.filmversefe.data.model.CreateReviewRequest
import com.example.filmversefe.data.model.CreateReviewResponse
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.data.model.ReviewsResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Data tambahan yang diminta dalam satu request detail film.
 *
 * Backend FilmVerse meneruskan parameter ini ke TMDB, jadi detail film,
 * credit, judul alternatif, watch providers, dan tanggal rilis datang
 * dalam satu request.
 */
const val FILM_DETAIL_APPEND =
    "credits,alternative_titles,watch/providers,release_dates"

/**
 * Film API Service
 *
 * Interface untuk memanggil REST API endpoint dari backend
 * Menggunakan Retrofit untuk HTTP client
 *
 * Base URL: http://localhost:8000/api/ (development)
 * Production: https://your-domain.com/api/
 */
interface FilmApiService {

    /**
     * Get daftar semua film
     *
     * Endpoint: GET /api/films
     * Response: List<Film>
     */
    @GET("films")
    suspend fun getFilms(): List<Film>

    /**
     * Get detail film berdasarkan ID
     *
     * Endpoint: GET /api/films/{id}
     * Response: Film
     *
     * @param id Film ID
     * @param appendToResponse Data tambahan yang ikut diambil (credits,
     *        alternative_titles, watch/providers, release_dates)
     */
    @GET("films/{id}")
    suspend fun getFilmDetail(
        @Path("id") id: String,
        @Query("append_to_response") appendToResponse: String = FILM_DETAIL_APPEND
    ): Film

    /**
     * Cari film berdasarkan query
     *
     * Endpoint: GET /api/films/search?query=...
     * Response: List<Film>
     *
     * @param query Search keyword
     */
    @GET("films/search")
    suspend fun searchFilms(
        @Query("query") query: String
    ): List<Film>

    /**
     * Get daftar film favorit (jika ada authentication)
     *
     * Endpoint: GET /api/films/favorites
     * Response: List<Film>
     */
    @GET("films/favorites")
    suspend fun getFavoriteFilms(): List<Film>

    /**
     * Tambah/hapus dari favorit
     *
     * Endpoint: POST /api/films/{id}/favorite
     * Response: Film (updated)
     *
     * @param id Film ID
     */
    @POST("films/{id}/favorite")
    suspend fun toggleFavorite(
        @Path("id") id: String
    ): Film

    /**
     * Get daftar film watchlist (jika ada authentication)
     *
     * Endpoint: GET /api/films/watchlist
     * Response: List<Film>
     */
    @GET("films/watchlist")
    suspend fun getWatchlistFilms(): List<Film>

    /**
     * Tambah/hapus dari watchlist
     *
     * Endpoint: POST /api/films/{id}/watchlist
     * Response: Film (updated)
     *
     * @param id Film ID
     */
    @POST("films/{id}/watchlist")
    suspend fun toggleWatchlist(
        @Path("id") id: String
    ): Film

    /**
     * Get film yang sedang tayang di bioskop (NOW_PLAYING)
     *
     * Endpoint: GET /api/films/in-cinema
     * Response: List<Film>
     */
    @GET("films/in-cinema")
    suspend fun getInCinemaFilms(): List<Film>

    /**
     * Get film yang akan datang (COMING_SOON)
     *
     * Endpoint: GET /api/films/coming-soon
     * Response: List<Film>
     */
    @GET("films/coming-soon")
    suspend fun getComingSoonFilms(): List<Film>

    /**
     * Toggle reminder rilis film
     *
     * Endpoint: POST /api/films/{id}/remind
     * Response: Film (updated)
     */
    @POST("films/{id}/remind")
    suspend fun toggleReminder(
        @Path("id") id: String
    ): Film

    /**
     * Get daftar review film
     *
     * Endpoint: GET /api/films/{id}/reviews
     */
    @GET("films/{id}/reviews")
    suspend fun getFilmReviews(
        @Path("id") id: String,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 10
    ): ReviewsResponse

    /**
     * Tambah atau perbarui review film
     *
     * Endpoint: POST /api/films/{id}/reviews
     */
    @POST("films/{id}/reviews")
    suspend fun postFilmReview(
        @Path("id") id: String,
        @Body request: CreateReviewRequest
    ): CreateReviewResponse

    /**
     * Hapus review film pengguna
     *
     * Endpoint: DELETE /api/films/{id}/reviews
     */
    @DELETE("films/{id}/reviews")
    suspend fun deleteFilmReview(
        @Path("id") id: String
    ): CreateReviewResponse
}
