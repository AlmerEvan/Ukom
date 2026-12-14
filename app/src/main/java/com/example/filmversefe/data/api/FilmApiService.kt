package com.example.filmversefe.data.api

import com.example.filmversefe.data.model.CreateReviewRequest
import com.example.filmversefe.data.model.CreateReviewResponse
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.data.model.NotificationActionResponse
import com.example.filmversefe.data.model.NotificationsResponse
import com.example.filmversefe.data.model.OtherUserProfileResponse
import com.example.filmversefe.data.model.ReportUserRequest
import com.example.filmversefe.data.model.ReviewsResponse
import com.example.filmversefe.data.model.SearchPerson
import com.example.filmversefe.data.model.FollowRequestAction
import com.example.filmversefe.data.model.SocialActionResponse
import com.example.filmversefe.data.model.SocialUsersResponse
import com.example.filmversefe.data.model.ToggleReviewLikeResponse
import com.example.filmversefe.data.model.UnreadCountResponse
import com.example.filmversefe.data.model.UserReviewsResponse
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
     * Get daftar film berdasarkan genre
     *
     * Endpoint: GET /api/films?genre=...
     * Response: List<Film>
     */
    @GET("films")
    suspend fun getFilmsByGenre(
        @Query("genre") genre: String
    ): List<Film>

    /**
     * Get daftar film berdasarkan orang (cast / director)
     *
     * Endpoint: GET /api/films?person_id=...&role=...
     * Response: List<Film>
     */
    @GET("films")
    suspend fun getFilmsByPerson(
        @Query("person_id") personId: String,
        @Query("role") role: String
    ): List<Film>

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

    @GET("people/search")
    suspend fun searchPeople(
        @Query("query") query: String
    ): List<SearchPerson>

    @GET("users/search")
    suspend fun searchUsers(
        @Query("query") query: String
    ): SocialUsersResponse

    /**
     * Get daftar film favorit (jika ada authentication)
     *
     * Endpoint: GET /api/films/favorites
     * Response: List<Film>
     */
    @GET("films/favorites")
    suspend fun getFavoriteFilms(
        @Query("user_id") userId: String? = null
    ): List<Film>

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
    suspend fun getWatchlistFilms(
        @Query("user_id") userId: String? = null
    ): List<Film>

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
     * Get daftar film yang sudah ditonton (Watched)
     *
     * Endpoint: GET /api/films/watched
     * Response: List<Film>
     */
    @GET("films/watched")
    suspend fun getWatchedFilms(
        @Query("user_id") userId: String? = null
    ): List<Film>

    /**
     * Tandai/batalkan film sebagai ditonton dan simpan rating
     *
     * Endpoint: POST /api/films/{id}/watched
     * Response: Film (updated)
     *
     * @param id Film ID
     * @param rating Rating bintang (opsional, 0.5 - 5.0 atau 0)
     * @param isWatched Status watched (opsional, boolean)
     */
    @POST("films/{id}/watched")
    suspend fun toggleWatched(
        @Path("id") id: String,
        @Query("rating") rating: Float? = null,
        @Query("is_watched") isWatched: Boolean? = null
    ): Film

    /**
     * Get daftar film related (sequel, prequel, spin-off, same universe)
     *
     * Endpoint: GET /api/films/{id}/related
     * Response: List<Film>
     */
    @GET("films/{id}/related")
    suspend fun getRelatedFilms(
        @Path("id") id: String
    ): List<Film>

    /**
     * Get daftar film similar (kemiripan tema, genre, cerita)
     *
     * Endpoint: GET /api/films/{id}/similar
     * Response: List<Film>
     */
    @GET("films/{id}/similar")
    suspend fun getSimilarFilms(
        @Path("id") id: String
    ): List<Film>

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
     * Get daftar semua genre dari database
     */
    @GET("genres")
    suspend fun getGenres(): List<String>

    /**
     * Get daftar semua negara dari database
     */
    @GET("countries")
    suspend fun getCountries(): List<String>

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

    /**
     * Get daftar review yang ditulis oleh pengguna saat ini atau spesifik user
     *
     * Endpoint: GET /api/user/reviews
     */
    @GET("user/reviews")
    suspend fun getUserReviews(
        @Query("user_id") userId: String? = null
    ): UserReviewsResponse

    /**
     * Profile user lain
     * Endpoint: GET /api/users/{userId}/profile
     */
    @GET("users/{userId}/profile")
    suspend fun getOtherUserProfile(
        @Path("userId") userId: String
    ): OtherUserProfileResponse

    /**
     * Get list following
     * Endpoint: GET /api/user/following
     */
    @GET("user/following")
    suspend fun getFollowingUsers(
        @Query("user_id") userId: String? = null
    ): SocialUsersResponse

    /**
     * Get list followers
     * Endpoint: GET /api/user/followers
     */
    @GET("user/followers")
    suspend fun getFollowerUsers(
        @Query("user_id") userId: String? = null
    ): SocialUsersResponse

    /**
     * Follow user
     * Endpoint: POST /api/users/{userId}/follow
     */
    @POST("users/{userId}/follow")
    suspend fun followUser(
        @Path("userId") userId: String
    ): SocialActionResponse

    /**
     * Unfollow user
     * Endpoint: POST /api/users/{userId}/unfollow
     */
    @POST("users/{userId}/unfollow")
    suspend fun unfollowUser(
        @Path("userId") userId: String
    ): SocialActionResponse

    /**
     * Daftar permintaan follow yang masuk (akun private).
     * Endpoint: GET /api/user/follow-requests
     */
    @GET("user/follow-requests")
    suspend fun getFollowRequests(): SocialUsersResponse

    /**
     * Setujui / tolak permintaan follow.
     * Endpoint: POST /api/user/follow-requests/{userId}
     */
    @POST("user/follow-requests/{userId}")
    suspend fun respondFollowRequest(
        @Path("userId") userId: String,
        @Body request: FollowRequestAction
    ): SocialActionResponse

    /**
     * Block user
     * Endpoint: POST /api/users/{userId}/block
     */
    @POST("users/{userId}/block")
    suspend fun blockUser(
        @Path("userId") userId: String
    ): SocialActionResponse

    /**
     * Report user
     * Endpoint: POST /api/users/{userId}/report
     */
    @POST("users/{userId}/report")
    suspend fun reportUser(
        @Path("userId") userId: String,
        @Body request: ReportUserRequest
    ): SocialActionResponse

    /**
     * Toggle like pada review
     * Endpoint: POST /api/reviews/{id}/like
     */
    @POST("reviews/{id}/like")
    suspend fun toggleReviewLike(
        @Path("id") reviewId: Long
    ): ToggleReviewLikeResponse

    /**
     * Get paginated notifications
     * Endpoint: GET /api/notifications
     */
    @GET("notifications")
    suspend fun getNotifications(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20
    ): NotificationsResponse

    /**
     * Get unread notifications count
     * Endpoint: GET /api/notifications/unread-count
     */
    @GET("notifications/unread-count")
    suspend fun getUnreadCount(): UnreadCountResponse

    /**
     * Mark single notification as read
     * Endpoint: POST /api/notifications/{id}/read
     */
    @POST("notifications/{id}/read")
    suspend fun markNotificationRead(
        @Path("id") id: Long
    ): NotificationActionResponse

    /**
     * Mark all notifications as read
     * Endpoint: POST /api/notifications/mark-all-read
     */
    @POST("notifications/mark-all-read")
    suspend fun markAllNotificationsRead(): NotificationActionResponse

    /**
     * Delete notification
     * Endpoint: DELETE /api/notifications/{id}
     */
    @DELETE("notifications/{id}")
    suspend fun deleteNotification(
        @Path("id") id: Long
    ): NotificationActionResponse

    /**
     * Delete all notifications
     * Endpoint: DELETE /api/notifications
     */
    @DELETE("notifications")
    suspend fun deleteAllNotifications(): NotificationActionResponse
}
