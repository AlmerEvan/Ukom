package com.example.filmversefe.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.api.CustomListDto
import com.example.filmversefe.data.api.ReviewCommentDto
import com.example.filmversefe.data.repository.AccountRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Detail satu list (Screen 2): data list, like, dan hapus.
 */
data class ListDetailUiState(
    val isLoading: Boolean = true,
    val list: CustomListDto? = null,
    val error: String? = null,
    val isLiking: Boolean = false,
    val deleted: Boolean = false,
    val message: String? = null,
    // Tab "Comment"
    val comments: List<ReviewCommentDto> = emptyList(),
    val isLoadingComments: Boolean = false,
    val isSendingComment: Boolean = false,
    val deletingCommentId: Int? = null,
    val commentsError: String? = null
)

class ListDetailViewModel(
    private val repository: AccountRepository = AccountRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(ListDetailUiState())
    val state: StateFlow<ListDetailUiState> = _state.asStateFlow()

    private var loadedId: Int? = null
    private var likeInFlight = false

    fun load(listId: Int, force: Boolean = false) {
        if (!force && loadedId == listId && _state.value.list != null) return
        loadedId = listId
        _state.value = _state.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            repository.listDetail(listId)
                .onSuccess { _state.value = ListDetailUiState(isLoading = false, list = it) }
                .onFailure {
                    _state.value = ListDetailUiState(
                        isLoading = false,
                        error = it.message ?: "Could not load lists."
                    )
                }
        }
    }

    /**
     * Like/unlike satu kali per tap; angka langsung diperbarui secara optimistis.
     * Permintaan kedua diabaikan sampai request pertama selesai agar angka
     * tidak berlipat saat ditekan cepat.
     */
    fun toggleLike() {
        val current = _state.value.list ?: return
        if (likeInFlight) return
        likeInFlight = true

        val optimisticLiked = !current.isLiked
        val optimisticCount = (current.likesCount + if (optimisticLiked) 1 else -1).coerceAtLeast(0)
        _state.value = _state.value.copy(
            list = current.copy(isLiked = optimisticLiked, likesCount = optimisticCount),
            isLiking = true
        )

        viewModelScope.launch {
            repository.toggleListLike(current.id)
                .onSuccess { res ->
                    _state.value = _state.value.copy(
                        list = _state.value.list?.copy(
                            isLiked = res.isLiked,
                            likesCount = res.likesCount
                        ),
                        isLiking = false
                    )
                }
                .onFailure {
                    _state.value = _state.value.copy(
                        list = _state.value.list?.copy(
                            isLiked = current.isLiked,
                            likesCount = current.likesCount
                        ),
                        isLiking = false,
                        message = it.message ?: "Could not update like."
                    )
                }
            likeInFlight = false
        }
    }

    fun deleteList(onDeleted: () -> Unit) {
        val list = _state.value.list ?: return
        viewModelScope.launch {
            repository.deleteList(list.id)
                .onSuccess {
                    _state.value = _state.value.copy(deleted = true)
                    onDeleted()
                }
                .onFailure {
                    _state.value = _state.value.copy(
                        message = it.message ?: "Could not delete list."
                    )
                }
        }
    }

    fun consumeMessage() {
        _state.value = _state.value.copy(message = null)
    }

    /** Muat komentar list (tab Comment). */
    fun loadComments(listId: Int, force: Boolean = false) {
        if (!force && _state.value.comments.isNotEmpty()) return
        if (_state.value.isLoadingComments) return

        _state.value = _state.value.copy(isLoadingComments = true, commentsError = null)
        viewModelScope.launch {
            repository.listComments(listId)
                .onSuccess { res ->
                    _state.value = _state.value.copy(
                        isLoadingComments = false,
                        comments = res.comments
                    )
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isLoadingComments = false,
                        commentsError = e.message ?: "Could not load comments."
                    )
                }
        }
    }

    /** Tambah komentar baru lalu sisipkan ke daftar tanpa reload. */
    fun addComment(listId: Int, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || _state.value.isSendingComment) return

        _state.value = _state.value.copy(isSendingComment = true)
        viewModelScope.launch {
            repository.addListComment(listId, trimmed)
                .onSuccess { res ->
                    val current = _state.value
                    _state.value = current.copy(
                        isSendingComment = false,
                        comments = res.comment?.let { current.comments + it } ?: current.comments,
                        list = current.list?.let { list ->
                            list.copy(commentsCount = res.commentsCount)
                        }
                    )
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isSendingComment = false,
                        message = e.message ?: "Could not send comment."
                    )
                }
        }
    }

    fun deleteComment(listId: Int, commentId: Int) {
        if (_state.value.deletingCommentId != null) return
        _state.value = _state.value.copy(deletingCommentId = commentId)

        viewModelScope.launch {
            repository.deleteListComment(listId, commentId)
                .onSuccess { count ->
                    val current = _state.value
                    _state.value = current.copy(
                        deletingCommentId = null,
                        comments = current.comments.filterNot { it.id == commentId },
                        list = current.list?.copy(commentsCount = count)
                    )
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        deletingCommentId = null,
                        message = e.message ?: "Could not delete comment."
                    )
                }
        }
    }

    /** Laporkan list ke admin (dipakai menu titik tiga). */
    fun reportList(listId: Int, reason: String) {
        viewModelScope.launch {
            repository.reportList(listId, reason)
                .onSuccess { _state.value = _state.value.copy(message = it) }
                .onFailure {
                    _state.value = _state.value.copy(
                        message = it.message ?: "Could not send report."
                    )
                }
        }
    }
}

/** Daftar list publik milik user lain (dari halaman profil). */
data class UserListsUiState(
    val isLoading: Boolean = true,
    val lists: List<CustomListDto> = emptyList(),
    val error: String? = null
)

class UserListsViewModel(
    private val repository: AccountRepository = AccountRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(UserListsUiState())
    val state: StateFlow<UserListsUiState> = _state.asStateFlow()

    fun load(userId: String) {
        _state.value = _state.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            repository.userLists(userId)
                .onSuccess { _state.value = UserListsUiState(isLoading = false, lists = it) }
                .onFailure {
                    _state.value = UserListsUiState(
                        isLoading = false,
                        error = it.message ?: "Could not load lists."
                    )
                }
        }
    }
}
