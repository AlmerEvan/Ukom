package com.example.filmversefe.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.api.ReviewCommentDto
import com.example.filmversefe.data.repository.AccountRepository
import kotlinx.coroutines.launch

/**
 * ViewModel untuk layar komentar sebuah review.
 *
 * Alur: buka layar -> load komentar -> tambah komentar lewat ikon "+"
 * -> hapus komentar milik sendiri.
 */
class ReviewCommentsViewModel(
    private val repository: AccountRepository = AccountRepository()
) : ViewModel() {

    var reviewOwner by mutableStateOf("")
        private set
    var reviewText by mutableStateOf("")
        private set
    var comments by mutableStateOf<List<ReviewCommentDto>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set
    var isSending by mutableStateOf(false)
        private set
    var deletingId by mutableStateOf<Int?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set
    var actionMessage by mutableStateOf<String?>(null)
        private set

    private var loadedReviewId: Int? = null

    fun load(reviewId: Int, force: Boolean = false) {
        if (!force && loadedReviewId == reviewId && comments.isNotEmpty()) return
        if (isLoading) return

        loadedReviewId = reviewId
        isLoading = true
        errorMessage = null

        viewModelScope.launch {
            repository.reviewComments(reviewId)
                .onSuccess { res ->
                    reviewOwner = res.reviewOwner
                    reviewText = res.reviewText
                    comments = res.comments
                }
                .onFailure { e ->
                    errorMessage = e.message ?: "Could not load comments."
                }
            isLoading = false
        }
    }

    fun retry() {
        loadedReviewId?.let { load(it, force = true) }
    }

    fun addComment(reviewId: Int, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || isSending) return

        isSending = true
        actionMessage = null

        viewModelScope.launch {
            repository.addReviewComment(reviewId, trimmed)
                .onSuccess { res ->
                    res.comment?.let { comments = comments + it }
                    actionMessage = res.message ?: "Comment added."
                }
                .onFailure { e ->
                    actionMessage = e.message ?: "Could not send comment."
                }
            isSending = false
        }
    }

    fun deleteComment(reviewId: Int, commentId: Int) {
        if (deletingId != null) return
        deletingId = commentId

        viewModelScope.launch {
            repository.deleteReviewComment(reviewId, commentId)
                .onSuccess {
                    comments = comments.filterNot { it.id == commentId }
                }
                .onFailure { e ->
                    actionMessage = e.message ?: "Could not delete comment."
                }
            deletingId = null
        }
    }

    fun clearActionMessage() {
        actionMessage = null
    }
}

/** Factory sederhana agar ViewModel bisa dibuat dari NavHost. */
class ReviewCommentsViewModelFactory : androidx.lifecycle.ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ReviewCommentsViewModel() as T
    }
}
