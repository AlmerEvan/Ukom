package com.example.filmversefe.data.repository

import com.example.filmversefe.data.api.AccountApiService
import com.example.filmversefe.data.api.ActivityItemDto
import com.example.filmversefe.data.api.AddReviewCommentRequest
import com.example.filmversefe.data.api.AddReviewCommentResponse
import com.example.filmversefe.data.api.BasicMessageResponse
import com.example.filmversefe.data.api.BlockedUserDto
import com.example.filmversefe.data.api.ChangePasswordRequest
import com.example.filmversefe.data.api.CreateListRequest
import com.example.filmversefe.data.api.CustomListDto
import com.example.filmversefe.data.api.DeleteAccountRequest
import com.example.filmversefe.data.api.ListCommentsResponse
import com.example.filmversefe.data.api.ListLikeResponse
import com.example.filmversefe.data.api.NotificationPreferenceDto
import com.example.filmversefe.data.api.AddListItemRequest
import com.example.filmversefe.data.api.ReportReviewRequest
import com.example.filmversefe.data.api.ReviewCommentsResponse
import com.example.filmversefe.data.api.RetrofitClient
import com.example.filmversefe.data.api.UpdateNotificationPreferencesRequest
import com.example.filmversefe.data.api.BasicMessageResponse as Message
import kotlinx.serialization.Serializable
import retrofit2.HttpException

/**
 * Satu tempat untuk fitur pengaturan akun yang baru:
 * ganti password, hapus akun, blokir, preferensi notifikasi, diary, custom list,
 * laporan review, dan permintaan refund.
 */
class AccountRepository(
    private val api: AccountApiService = RetrofitClient.getAccountApiService()
) {

    private fun errorMessage(e: Throwable): String {
        if (e is HttpException) {
            val body = e.response()?.errorBody()?.string()
            if (!body.isNullOrBlank()) {
                runCatching {
                    val parsed = RetrofitClient.json.decodeFromString<ServerError>(body)
                    parsed.message?.let { return it }
                }
            }
            return "Server error (${e.code()})"
        }
        return e.message ?: "Something went wrong. Please try again."
    }

    suspend fun changePassword(
        currentPassword: String?,
        newPassword: String,
        confirmation: String
    ): Result<String> = runCatching {
        val res = api.changePassword(
            ChangePasswordRequest(currentPassword, newPassword, confirmation)
        )
        res.message ?: "Password updated."
    }.recoverCatching { throw IllegalStateException(errorMessage(it)) }

    /**
     * Hapus akun. Akun dengan password mengirim [password]; akun Google mengirim [confirmEmail].
     */
    suspend fun deleteAccount(password: String?, confirmEmail: String? = null): Result<String> = runCatching {
        val res: BasicMessageResponse = api.deleteAccount(DeleteAccountRequest(password, confirmEmail))
        res.message ?: "Account deleted."
    }.recoverCatching { throw IllegalStateException(errorMessage(it)) }

    suspend fun blockedUsers(): Result<List<BlockedUserDto>> = runCatching {
        api.blockedUsers().users
    }.recoverCatching { throw IllegalStateException(errorMessage(it)) }

    suspend fun unblock(userId: String): Result<String> = runCatching {
        api.unblockUser(userId).message ?: "User unblocked."
    }.recoverCatching { throw IllegalStateException(errorMessage(it)) }

    suspend fun notificationPreferences(): Result<List<NotificationPreferenceDto>> = runCatching {
        api.notificationPreferences().preferences
    }.recoverCatching { throw IllegalStateException(errorMessage(it)) }

    suspend fun updateNotificationPreferences(
        preferences: List<NotificationPreferenceDto>
    ): Result<List<NotificationPreferenceDto>> = runCatching {
        api.updateNotificationPreferences(
            UpdateNotificationPreferencesRequest(preferences)
        ).preferences
    }.recoverCatching { throw IllegalStateException(errorMessage(it)) }

    suspend fun activity(): Result<List<ActivityItemDto>> = runCatching {
        api.activity().items
    }.recoverCatching { throw IllegalStateException(errorMessage(it)) }

    suspend fun myLists(): Result<List<CustomListDto>> = runCatching {
        api.myLists().lists
    }.recoverCatching { throw IllegalStateException(errorMessage(it)) }

    suspend fun createList(
        name: String,
        description: String?,
        isPublic: Boolean,
        entries: List<String> = emptyList()
    ): Result<CustomListDto> = runCatching {
        api.createList(CreateListRequest(name, description, isPublic, entries)).list
            ?: throw IllegalStateException("List could not be created.")
    }.recoverCatching { throw IllegalStateException(errorMessage(it)) }

    suspend fun searchLists(query: String): Result<List<CustomListDto>> = runCatching {
        api.searchLists(query).lists
    }.recoverCatching { throw IllegalStateException(errorMessage(it)) }

    suspend fun userLists(userId: String): Result<List<CustomListDto>> = runCatching {
        api.userLists(userId).lists
    }.recoverCatching { throw IllegalStateException(errorMessage(it)) }

    suspend fun toggleListLike(listId: Int): Result<ListLikeResponse> = runCatching {
        api.toggleListLike(listId)
    }.recoverCatching { throw IllegalStateException(errorMessage(it)) }

    suspend fun listDetail(id: Int): Result<CustomListDto> = runCatching {
        api.listDetail(id).list ?: throw IllegalStateException("List not found.")
    }.recoverCatching { throw IllegalStateException(errorMessage(it)) }

    suspend fun deleteList(id: Int): Result<String> = runCatching {
        api.deleteList(id).message ?: "List deleted."
    }.recoverCatching { throw IllegalStateException(errorMessage(it)) }

    suspend fun updateList(
        id: Int,
        name: String,
        description: String?,
        isPublic: Boolean,
        entries: List<String>? = null
    ): Result<CustomListDto> = runCatching {
        api.updateList(id, CreateListRequest(name, description, isPublic, entries)).list
            ?: throw IllegalStateException("List could not be updated.")
    }.recoverCatching { throw IllegalStateException(errorMessage(it)) }

    suspend fun addFilmToList(listId: Int, titleId: String): Result<CustomListDto> = runCatching {
        api.addListItem(listId, AddListItemRequest(titleId)).list
            ?: throw IllegalStateException("Film could not be added.")
    }.recoverCatching { throw IllegalStateException(errorMessage(it)) }

    suspend fun removeFilmFromList(listId: Int, titleId: String): Result<CustomListDto> = runCatching {
        api.removeListItem(listId, titleId).list
            ?: throw IllegalStateException("Film could not be removed.")
    }.recoverCatching { throw IllegalStateException(errorMessage(it)) }

    suspend fun reportReview(reviewId: Int, reason: String, details: String? = null): Result<String> = runCatching {
        val res: Message = api.reportReview(reviewId, ReportReviewRequest(reason, details))
        res.message ?: "Report submitted."
    }.recoverCatching { throw IllegalStateException(errorMessage(it)) }

    suspend fun requestRefund(bookingId: Int, reason: String?): Result<String> = runCatching {
        api.requestRefund(bookingId, com.example.filmversefe.data.api.RefundRequestDto(reason)).message
            ?: "Refund request sent."
    }.recoverCatching { throw IllegalStateException(errorMessage(it)) }

    /** Komentar pada sebuah custom list. */
    suspend fun listComments(listId: Int): Result<ListCommentsResponse> = runCatching {
        api.listComments(listId)
    }.recoverCatching { throw IllegalStateException(errorMessage(it)) }

    suspend fun addListComment(listId: Int, comment: String): Result<AddReviewCommentResponse> = runCatching {
        api.addListComment(listId, AddReviewCommentRequest(comment.trim()))
    }.recoverCatching { throw IllegalStateException(errorMessage(it)) }

    suspend fun deleteListComment(listId: Int, commentId: Int): Result<Int> = runCatching {
        api.deleteListComment(listId, commentId).commentsCount
    }.recoverCatching { throw IllegalStateException(errorMessage(it)) }

    suspend fun reportList(listId: Int, reason: String, details: String? = null): Result<String> = runCatching {
        api.reportList(listId, ReportReviewRequest(reason, details)).message ?: "Report submitted."
    }.recoverCatching { throw IllegalStateException(errorMessage(it)) }

    /** Semua komentar pada sebuah review. */
    suspend fun reviewComments(reviewId: Int): Result<ReviewCommentsResponse> = runCatching {
        api.reviewComments(reviewId)
    }.recoverCatching { throw IllegalStateException(errorMessage(it)) }

    /** Kirim komentar baru; mengembalikan komentar + jumlah terbaru. */
    suspend fun addReviewComment(reviewId: Int, comment: String): Result<AddReviewCommentResponse> = runCatching {
        api.addReviewComment(reviewId, AddReviewCommentRequest(comment.trim()))
    }.recoverCatching { throw IllegalStateException(errorMessage(it)) }

    /** Hapus komentar (milik sendiri atau review milik sendiri). */
    suspend fun deleteReviewComment(reviewId: Int, commentId: Int): Result<Int> = runCatching {
        api.deleteReviewComment(reviewId, commentId).commentsCount
    }.recoverCatching { throw IllegalStateException(errorMessage(it)) }
}

@Serializable
private data class ServerError(
    val message: String? = null,
    val error: String? = null
)
