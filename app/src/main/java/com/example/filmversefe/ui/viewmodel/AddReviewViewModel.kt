package com.example.filmversefe.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.model.FilmReview
import com.example.filmversefe.data.repository.FilmRepository
import kotlinx.coroutines.launch

/**
 * ViewModel untuk screen Add / Edit Review.
 *
 * Menggantikan bottom sheet lama: rating dan teks disimpan lokal, dikirim ke API
 * lewat [FilmRepository], lalu layar ditutup.
 */
class AddReviewViewModel(
    private val repository: FilmRepository
) : ViewModel() {

    var rating by mutableStateOf(0f)
        private set

    var reviewText by mutableStateOf("")
        private set

    /** Review milik pengguna untuk film ini (null = mode tambah) */
    var userReview by mutableStateOf<FilmReview?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isSubmitting by mutableStateOf(false)
        private set

    var isDeleting by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var saveMessage by mutableStateOf<String?>(null)
        private set

    private var loadedFilmId: String? = null
    private var ratingTouched = false

    val isEditMode: Boolean
        get() = userReview != null

    val canSubmit: Boolean
        get() = rating > 0f && reviewText.isNotBlank() && !isSubmitting && !isDeleting

    /**
     * Muat review pengguna yang sudah ada supaya form bisa di-prefill (edit).
     */
    fun load(filmId: String) {
        if (filmId.isBlank() || loadedFilmId == filmId) return
        loadedFilmId = filmId

        viewModelScope.launch {
            isLoading = true
            try {
                val res = repository.fetchReviews(id = filmId, page = 1, perPage = 10)
                val existing = res.userReview
                userReview = existing

                if (existing != null) {
                    if (!ratingTouched) rating = existing.rating
                    if (reviewText.isBlank()) reviewText = existing.reviewText
                }
            } catch (_: Exception) {
                // Form tetap bisa dipakai walau prefill gagal
            } finally {
                isLoading = false
            }
        }
    }

    fun updateRating(value: Float) {
        rating = value.coerceIn(0f, 5f)
        ratingTouched = true
    }

    fun updateText(value: String) {
        reviewText = value
    }

    fun clearError() {
        errorMessage = null
    }

    fun clearSaveMessage() {
        saveMessage = null
    }

    /**
     * Kirim review (tambah atau ubah). [onDone] dipanggil setelah berhasil.
     */
    fun submit(filmId: String, onDone: () -> Unit) {
        if (!canSubmit) return

        viewModelScope.launch {
            isSubmitting = true
            errorMessage = null

            try {
                val res = repository.submitReview(
                    id = filmId,
                    rating = rating,
                    reviewText = reviewText.trim()
                )

                if (res.success) {
                    userReview = res.review ?: userReview
                    saveMessage = if (userReview != null) "Review saved" else "Review posted"
                    onDone()
                } else {
                    errorMessage = res.message.ifBlank { "Failed to save review. Try again." }
                }
            } catch (e: Exception) {
                errorMessage = "Failed to save review. Check your connection and try again."
            } finally {
                isSubmitting = false
            }
        }
    }

    /**
     * Hapus review milik pengguna (mode edit).
     */
    fun delete(filmId: String, onDone: () -> Unit) {
        viewModelScope.launch {
            isDeleting = true
            errorMessage = null

            try {
                val res = repository.deleteReview(filmId)
                if (res.success) {
                    userReview = null
                    rating = 0f
                    reviewText = ""
                    saveMessage = "Review deleted"
                    onDone()
                } else {
                    errorMessage = res.message.ifBlank { "Failed to delete review. Try again." }
                }
            } catch (e: Exception) {
                errorMessage = "Failed to delete review. Check your connection and try again."
            } finally {
                isDeleting = false
            }
        }
    }
}
