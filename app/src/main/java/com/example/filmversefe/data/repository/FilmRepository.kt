package com.example.filmversefe.data.repository

import com.example.filmversefe.data.api.FilmApiService
import com.example.filmversefe.data.model.CreateReviewRequest
import com.example.filmversefe.data.model.CreateReviewResponse
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.data.model.NotificationsResponse
import com.example.filmversefe.data.model.ReviewsResponse
import com.example.filmversefe.data.model.SearchPerson
import com.example.filmversefe.data.model.SocialUser
import com.example.filmversefe.data.model.ToggleReviewLikeResponse

/**
 * Film Repository
 *
 * Single source of truth penghubung antara ViewModel dan backend REST API.
 */
class FilmRepository(
    private val api: FilmApiService
) {

    /**
     * Fetch semua film dari API
     */
    suspend fun fetchFilms(): List<Film> {
        return api.getFilms()
    }

    suspend fun fetchAllFilms(): List<Film> = fetchFilms()

    /**
     * Fetch film berdasarkan genre
     */
    suspend fun fetchFilmsByGenre(genre: String): List<Film> {
        val trimmed = genre.trim()
        if (trimmed.isBlank()) return emptyList()
        return try {
            val result = api.getFilmsByGenre(trimmed)
            if (result.isNotEmpty()) result
            else api.getFilms().filter { film ->
                film.genres.any { it.equals(trimmed, ignoreCase = true) || it.contains(trimmed, ignoreCase = true) }
            }
        } catch (_: Exception) {
            api.getFilms().filter { film ->
                film.genres.any { it.equals(trimmed, ignoreCase = true) || it.contains(trimmed, ignoreCase = true) }
            }
        }
    }

    /**
     * Fetch film berdasarkan person dan peran (cast / director)
     */
    suspend fun fetchFilmsByPerson(personId: String, role: String): List<Film> {
        val trimmedId = personId.trim()
        val normalizedRole = role.lowercase().trim()
        if (trimmedId.isBlank()) return emptyList()

        val primary = try {
            api.getFilmsByPerson(trimmedId, normalizedRole)
        } catch (_: Exception) {
            emptyList()
        }
        if (primary.isNotEmpty()) {
            return primary.distinctBy { it.id }.sortedByDescending { it.releaseDate }
        }

        // Sebagian orang bisa tercatat sebagai cast sekaligus director. Jika hasil
        // untuk peran yang diminta kosong, coba peran lainnya lebih dulu agar
        // layar filmografi tidak menampilkan data kosong.
        val alternateRole = if (normalizedRole == "director") "cast" else "director"
        val alternate = try {
            api.getFilmsByPerson(trimmedId, alternateRole)
        } catch (_: Exception) {
            emptyList()
        }
        if (alternate.isNotEmpty()) {
            return alternate.distinctBy { it.id }.sortedByDescending { it.releaseDate }
        }

        return fallbackFilmsByPerson(trimmedId, normalizedRole)
    }

    private suspend fun fallbackFilmsByPerson(personId: String, role: String): List<Film> {
        val all = try { api.getFilms() } catch (_: Exception) { emptyList() }
        return all.filter { film ->
            if (role == "director") {
                film.director?.personId.equals(personId, ignoreCase = true) ||
                    film.credits?.crew.orEmpty().any {
                        it.job.equals("Director", ignoreCase = true) &&
                            (it.personId.equals(personId, ignoreCase = true) || (it.id != 0 && it.id.toString() == personId))
                    }
            } else {
                film.cast.any { it.personId.equals(personId, ignoreCase = true) } ||
                    film.credits?.cast.orEmpty().any {
                        it.personId.equals(personId, ignoreCase = true) || (it.id != 0 && it.id.toString() == personId)
                    }
            }
        }.distinctBy { it.id }.sortedByDescending { it.releaseDate }
    }

    /**
     * Fetch detail film berdasarkan ID
     */
    suspend fun fetchFilmDetail(id: String): Film {
        return api.getFilmDetail(id).also { detailCache[id] = it }
    }

    /**
     * Cari film berdasarkan query
     */
    suspend fun searchFilms(query: String): List<Film> {
        if (query.isBlank()) return emptyList()
        return api.searchFilms(query)
    }

    suspend fun searchPeople(query: String): List<SearchPerson> {
        if (query.isBlank() || query.length < 2) return emptyList()
        return try {
            api.searchPeople(query)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun searchUsers(query: String): List<SocialUser> {
        if (query.isBlank() || query.length < 2) return emptyList()
        return try {
            val response = api.searchUsers(query)
            if (response.success) response.users else emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Fetch film favorit user
     */
    suspend fun fetchFavoriteFilms(userId: String? = null): List<Film> {
        return api.getFavoriteFilms(userId)
    }

    /**
     * Fetch film watchlist user
     */
    suspend fun fetchWatchlistFilms(userId: String? = null): List<Film> {
        return api.getWatchlistFilms(userId)
    }

    suspend fun fetchWatchedFilms(userId: String? = null): List<Film> {
        return api.getWatchedFilms(userId)
    }

    /**
     * Toggle status favorit
     */
    suspend fun toggleFavorite(id: String): Film {
        val updated = api.toggleFavorite(id)
        detailCache[id] = updated
        return updated
    }

    /**
     * Toggle status watchlist
     */
    suspend fun toggleWatchlist(id: String): Film {
        val updated = api.toggleWatchlist(id)
        detailCache[id] = updated
        return updated
    }

    suspend fun toggleWatched(id: String, rating: Float? = null, isWatched: Boolean? = null): Film {
        val updated = api.toggleWatched(id, rating, isWatched)
        detailCache[id] = updated
        return updated
    }

    /**
     * Fetch film yang sedang tayang di bioskop
     */
    suspend fun fetchInCinemaFilms(): List<Film> {
        return api.getInCinemaFilms()
    }

    /**
     * Fetch film yang akan datang
     */
    suspend fun fetchComingSoonFilms(): List<Film> {
        return api.getComingSoonFilms()
    }

    /**
     * Toggle status reminder rilis film
     */
    suspend fun toggleReminder(id: String): Film {
        val updated = api.toggleReminder(id)
        detailCache[id] = updated
        return updated
    }

    suspend fun fetchRelatedFilms(id: String): List<Film> {
        return api.getRelatedFilms(id)
    }

    suspend fun fetchSimilarFilms(id: String): List<Film> {
        return api.getSimilarFilms(id)
    }

    suspend fun fetchReviews(id: String, page: Int = 1, perPage: Int = 10): ReviewsResponse {
        return api.getFilmReviews(id = id, page = page, perPage = perPage)
    }

    suspend fun submitReview(id: String, rating: Float, reviewText: String): CreateReviewResponse {
        return api.postFilmReview(
            id = id,
            request = CreateReviewRequest(rating = rating, reviewText = reviewText)
        )
    }

    suspend fun deleteReview(id: String): CreateReviewResponse {
        return api.deleteFilmReview(id = id)
    }

    suspend fun fetchUserReviews(userId: String? = null): List<com.example.filmversefe.data.model.UserReview> {
        return api.getUserReviews(userId).reviews
    }

    suspend fun fetchGenres(): List<String> {
        return try {
            api.getGenres().ifEmpty { DEFAULT_GENRES }
        } catch (_: Exception) {
            DEFAULT_GENRES
        }
    }

    suspend fun fetchCountries(): List<String> {
        return try {
            val list = api.getCountries()
            (list + DEFAULT_COUNTRIES).distinct().sorted()
        } catch (_: Exception) {
            DEFAULT_COUNTRIES
        }
    }

    companion object {
        private val detailCache = mutableMapOf<String, Film>()

        val DEFAULT_GENRES = listOf(
            "Action", "Adventure", "Animation", "Comedy", "Crime",
            "Documentary", "Drama", "Family", "Fantasy", "History",
            "Horror", "Music", "Mystery", "Romance", "Science Fiction",
            "Thriller", "War & Politics"
        )

        val DEFAULT_COUNTRIES = listOf(
            "Afghanistan", "Albania", "Algeria", "Andorra", "Angola", "Argentina", "Armenia", "Australia",
            "Austria", "Azerbaijan", "Bahamas", "Bahrain", "Bangladesh", "Barbados", "Belarus", "Belgium",
            "Belize", "Benin", "Bhutan", "Bolivia", "Bosnia and Herzegovina", "Botswana", "Brazil", "Brunei",
            "Bulgaria", "Burkina Faso", "Burundi", "Cambodia", "Cameroon", "Canada", "Chad", "Chile",
            "China", "Colombia", "Costa Rica", "Croatia", "Cuba", "Cyprus", "Czech Republic", "Denmark",
            "Dominican Republic", "Ecuador", "Egypt", "El Salvador", "Estonia", "Ethiopia", "Fiji",
            "Finland", "France", "Georgia", "Germany", "Ghana", "Greece", "Guatemala", "Honduras",
            "Hong Kong", "Hungary", "Iceland", "India", "Indonesia", "Iran", "Iraq", "Ireland", "Israel",
            "Italy", "Jamaica", "Japan", "Jordan", "Kazakhstan", "Kenya", "Kuwait", "Latvia", "Lebanon",
            "Lithuania", "Luxembourg", "Malaysia", "Maldives", "Mali", "Malta", "Mexico", "Monaco",
            "Mongolia", "Montenegro", "Morocco", "Myanmar", "Nepal", "Netherlands", "New Zealand",
            "Nicaragua", "Nigeria", "North Korea", "North Macedonia", "Norway", "Oman", "Pakistan",
            "Panama", "Paraguay", "Peru", "Philippines", "Poland", "Portugal", "Qatar", "Romania",
            "Russia", "Rwanda", "Saudi Arabia", "Senegal", "Serbia", "Singapore", "Slovakia", "Slovenia",
            "South Africa", "South Korea", "Spain", "Sri Lanka", "Sudan", "Sweden", "Switzerland", "Syria",
            "Taiwan", "Tajikistan", "Tanzania", "Thailand", "Tunisia", "Turkey", "Uganda", "Ukraine",
            "United Arab Emirates", "United Kingdom", "United States", "Uruguay", "Uzbekistan", "Vatican City",
            "Venezuela", "Vietnam", "Yemen", "Zambia", "Zimbabwe"
        )
    }

    /**
     * Toggle like review
     */
    suspend fun toggleReviewLike(reviewId: Long): ToggleReviewLikeResponse {
        return api.toggleReviewLike(reviewId)
    }

    /**
     * Fetch paginated notifications
     */
    suspend fun getNotifications(page: Int = 1, perPage: Int = 20): NotificationsResponse {
        return api.getNotifications(page, perPage)
    }

    /**
     * Fetch unread notification count
     */
    suspend fun getUnreadCount(): Int {
        return try {
            api.getUnreadCount().unreadCount
        } catch (e: Exception) {
            0
        }
    }

    /**
     * Mark single notification as read
     */
    suspend fun markNotificationRead(id: Long): Boolean {
        return try {
            api.markNotificationRead(id).success
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Mark all notifications as read
     */
    suspend fun markAllNotificationsRead(): Boolean {
        return try {
            api.markAllNotificationsRead().success
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Delete notification
     */
    suspend fun deleteNotification(id: Long): Boolean {
        return try {
            api.deleteNotification(id).success
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Delete all notifications
     */
    suspend fun deleteAllNotifications(): Boolean {
        return try {
            api.deleteAllNotifications().success
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Follow a user
     */
    suspend fun followUser(userId: String): Boolean {
        return try {
            api.followUser(userId).success
        } catch (e: Exception) {
            false
        }
    }
}
