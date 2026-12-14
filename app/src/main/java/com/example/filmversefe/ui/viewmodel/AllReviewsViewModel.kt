package com.example.filmversefe.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.model.FilmReview
import com.example.filmversefe.data.repository.FilmRepository
import com.example.filmversefe.data.repository.SocialRepository
import kotlinx.coroutines.launch

/**
 * ViewModel untuk layar "See all" review film.
 *
 * Mengumpulkan seluruh review film (beberapa halaman sekaligus) beserta daftar
 * user yang di-follow, sehingga tab Popular / Friends / You / Liked bisa
 * difilter tanpa request tambahan per tab.
 */
class AllReviewsViewModel(
    private val filmRepository: FilmRepository,
    private val socialRepository: SocialRepository = SocialRepository()
) : ViewModel() {

    /** Semua review film, terbaru lebih dulu dari API */
    var reviews by mutableStateOf<List<FilmReview>>(emptyList())
        private set

    /** Total review menurut API */
    var totalReviews by mutableStateOf(0)
        private set

    /** Review milik pengguna yang sedang login (jika ada) */
    var userReview by mutableStateOf<FilmReview?>(null)
        private set

    /** ID user yang di-follow, untuk tab "Friends" */
    var followingIds by mutableStateOf<Set<String>>(emptySet())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private var loadedFilmId: String? = null

    /**
     * Muat semua review untuk film (maksimal 5 halaman pertama).
     */
    fun load(filmId: String, force: Boolean = false) {
        if (filmId.isBlank()) return
        if (!force && loadedFilmId == filmId) return

        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            try {
                val collected = mutableListOf<FilmReview>()
                var page = 1
                var lastPage = 1

                do {
                    val res = filmRepository.fetchReviews(id = filmId, page = page, perPage = 20)

                    if (page == 1) {
                        totalReviews = res.total
                        userReview = res.userReview
                    }

                    collected += res.reviews
                    lastPage = res.lastPage
                    page++
                } while (page <= lastPage && page <= 5)

                reviews = collected.distinctBy { it.id }
                followingIds = socialRepository.getFollowing().map { it.id }.toSet()
                loadedFilmId = filmId
            } catch (e: Exception) {
                errorMessage = "Failed to load reviews. Check your connection and try again."
            } finally {
                isLoading = false
            }
        }
    }
}
