package com.example.filmversefe.data.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// ===== Request / response bodies untuk pengaturan akun =====

@Serializable
data class ChangePasswordRequest(
    @SerialName("current_password") val currentPassword: String? = null,
    @SerialName("password") val password: String,
    @SerialName("password_confirmation") val passwordConfirmation: String
)

@Serializable
data class DeleteAccountRequest(
    @SerialName("password") val password: String? = null,
    @SerialName("confirm_email") val confirmEmail: String? = null
)

@Serializable
data class BasicMessageResponse(
    @SerialName("success") val success: Boolean = true,
    @SerialName("message") val message: String? = null
)

// ===== Komentar review =====

@Serializable
data class ReviewCommentDto(
    @SerialName("id") val id: Int = 0,
    @SerialName("user_id") val userId: String = "",
    @SerialName("user_name") val userName: String = "FilmVerse User",
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("comment") val comment: String = "",
    @SerialName("is_own") val isOwn: Boolean = false,
    @SerialName("created_at") val createdAt: String = ""
)

@Serializable
data class ReviewCommentsResponse(
    @SerialName("success") val success: Boolean = true,
    @SerialName("review_id") val reviewId: Int = 0,
    @SerialName("review_owner") val reviewOwner: String = "",
    @SerialName("review_text") val reviewText: String = "",
    @SerialName("comments_count") val commentsCount: Int = 0,
    @SerialName("comments") val comments: List<ReviewCommentDto> = emptyList()
)

@Serializable
data class ListCommentsResponse(
    @SerialName("success") val success: Boolean = true,
    @SerialName("comments_count") val commentsCount: Int = 0,
    @SerialName("comments") val comments: List<ReviewCommentDto> = emptyList()
)

@Serializable
data class AddReviewCommentRequest(
    @SerialName("comment") val comment: String
)

@Serializable
data class AddReviewCommentResponse(
    @SerialName("success") val success: Boolean = true,
    @SerialName("message") val message: String? = null,
    @SerialName("comments_count") val commentsCount: Int = 0,
    @SerialName("comment") val comment: ReviewCommentDto? = null
)

@Serializable
data class DeleteReviewCommentResponse(
    @SerialName("success") val success: Boolean = true,
    @SerialName("message") val message: String? = null,
    @SerialName("comments_count") val commentsCount: Int = 0
)

@Serializable
data class BlockedUserDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String = "",
    @SerialName("avatar_url") val avatarUrl: String? = null
)

@Serializable
data class BlockedUsersResponse(
    @SerialName("success") val success: Boolean = true,
    @SerialName("users") val users: List<BlockedUserDto> = emptyList()
)

@Serializable
data class NotificationPreferenceDto(
    @SerialName("category") val category: String,
    @SerialName("enabled") val enabled: Boolean
)

@Serializable
data class NotificationPreferencesResponse(
    @SerialName("success") val success: Boolean = true,
    @SerialName("preferences") val preferences: List<NotificationPreferenceDto> = emptyList()
)

@Serializable
data class UpdateNotificationPreferencesRequest(
    @SerialName("preferences") val preferences: List<NotificationPreferenceDto>
)

@Serializable
data class ActivityItemDto(
    @SerialName("type") val type: String = "watched",
    @SerialName("id") val id: String = "",
    @SerialName("title_id") val titleId: String? = null,
    @SerialName("film_title") val filmTitle: String? = null,
    @SerialName("poster_url") val posterUrl: String? = null,
    @SerialName("rating") val rating: Double? = null,
    @SerialName("text") val text: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("release_year") val releaseYear: String? = null
)

@Serializable
data class ActivityCountsDto(
    @SerialName("reviews") val reviews: Int = 0,
    @SerialName("watched") val watched: Int = 0
)

@Serializable
data class ActivityResponse(
    @SerialName("success") val success: Boolean = true,
    @SerialName("items") val items: List<ActivityItemDto> = emptyList(),
    @SerialName("counts") val counts: ActivityCountsDto = ActivityCountsDto()
)

@Serializable
data class CustomListFilmDto(
    @SerialName("title_id") val titleId: String,
    @SerialName("title") val title: String = "",
    @SerialName("poster_url") val posterUrl: String? = null,
    @SerialName("release_date") val releaseDate: String? = null,
    @SerialName("position") val position: Int = 0
)

@Serializable
data class CustomListDto(
    @SerialName("id") val id: Int,
    @SerialName("owner_id") val ownerId: String? = null,
    @SerialName("owner_name") val ownerName: String? = null,
    @SerialName("owner_avatar") val ownerAvatar: String? = null,
    @SerialName("name") val name: String = "",
    @SerialName("description") val description: String? = null,
    @SerialName("is_public") val isPublic: Boolean = false,
    @SerialName("is_owner") val isOwner: Boolean = false,
    @SerialName("film_count") val filmCount: Int = 0,
    @SerialName("likes_count") val likesCount: Int = 0,
    @SerialName("comments_count") val commentsCount: Int = 0,
    @SerialName("is_liked") val isLiked: Boolean = false,
    @SerialName("cover_urls") val coverUrls: List<String> = emptyList(),
    @SerialName("films") val films: List<CustomListFilmDto> = emptyList(),
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class CustomListsResponse(
    @SerialName("success") val success: Boolean = true,
    @SerialName("lists") val lists: List<CustomListDto> = emptyList()
)

@Serializable
data class CustomListResponse(
    @SerialName("success") val success: Boolean = true,
    @SerialName("message") val message: String? = null,
    @SerialName("list") val list: CustomListDto? = null
)

@Serializable
data class CreateListRequest(
    @SerialName("name") val name: String,
    @SerialName("description") val description: String? = null,
    @SerialName("is_public") val isPublic: Boolean = false,
    @SerialName("entries") val entries: List<String>? = null
)

@Serializable
data class ListLikeResponse(
    @SerialName("success") val success: Boolean = true,
    @SerialName("is_liked") val isLiked: Boolean = false,
    @SerialName("likes_count") val likesCount: Int = 0
)

@Serializable
data class AddListItemRequest(
    @SerialName("title_id") val titleId: String
)

@Serializable
data class ReportReviewRequest(
    @SerialName("reason") val reason: String = "other",
    @SerialName("details") val details: String? = null
)

@Serializable
data class RefundRequestDto(
    @SerialName("reason") val reason: String? = null
)

interface AccountApiService {

    @POST("auth/change-password")
    suspend fun changePassword(@Body body: ChangePasswordRequest): BasicMessageResponse

    @POST("auth/delete-account")
    suspend fun deleteAccount(@Body body: DeleteAccountRequest): BasicMessageResponse

    @GET("user/blocked")
    suspend fun blockedUsers(): BlockedUsersResponse

    @DELETE("users/{userId}/block")
    suspend fun unblockUser(@Path("userId") userId: String): BasicMessageResponse

    @GET("user/notification-preferences")
    suspend fun notificationPreferences(): NotificationPreferencesResponse

    @PUT("user/notification-preferences")
    suspend fun updateNotificationPreferences(
        @Body body: UpdateNotificationPreferencesRequest
    ): NotificationPreferencesResponse

    @GET("user/activity")
    suspend fun activity(
        @Query("per_page") perPage: Int = 40
    ): ActivityResponse

    @GET("user/lists")
    suspend fun myLists(): CustomListsResponse

    @GET("lists/search")
    suspend fun searchLists(@Query("query") query: String): CustomListsResponse

    @GET("users/{userId}/lists")
    suspend fun userLists(@Path("userId") userId: String): CustomListsResponse

    @POST("lists/{id}/like")
    suspend fun toggleListLike(@Path("id") id: Int): ListLikeResponse

    @POST("user/lists")
    suspend fun createList(@Body body: CreateListRequest): CustomListResponse

    @GET("lists/{id}")
    suspend fun listDetail(@Path("id") id: Int): CustomListResponse

    @DELETE("user/lists/{id}")
    suspend fun deleteList(@Path("id") id: Int): BasicMessageResponse

    @PUT("user/lists/{id}")
    suspend fun updateList(
        @Path("id") id: Int,
        @Body body: CreateListRequest
    ): CustomListResponse

    @POST("user/lists/{id}/items")
    suspend fun addListItem(
        @Path("id") id: Int,
        @Body body: AddListItemRequest
    ): CustomListResponse

    @DELETE("user/lists/{id}/items/{titleId}")
    suspend fun removeListItem(
        @Path("id") id: Int,
        @Path("titleId") titleId: String
    ): CustomListResponse

    @POST("reviews/{id}/report")
    suspend fun reportReview(
        @Path("id") id: Int,
        @Body body: ReportReviewRequest
    ): BasicMessageResponse

    // ===== Komentar review =====

    @GET("reviews/{id}/comments")
    suspend fun reviewComments(@Path("id") id: Int): ReviewCommentsResponse

    @POST("reviews/{id}/comments")
    suspend fun addReviewComment(
        @Path("id") id: Int,
        @Body body: AddReviewCommentRequest
    ): AddReviewCommentResponse

    @DELETE("reviews/{id}/comments/{commentId}")
    suspend fun deleteReviewComment(
        @Path("id") id: Int,
        @Path("commentId") commentId: Int
    ): DeleteReviewCommentResponse

    @GET("lists/{id}/comments")
    suspend fun listComments(@Path("id") id: Int): ListCommentsResponse

    @POST("lists/{id}/comments")
    suspend fun addListComment(
        @Path("id") id: Int,
        @Body body: AddReviewCommentRequest
    ): AddReviewCommentResponse

    @DELETE("lists/{id}/comments/{commentId}")
    suspend fun deleteListComment(
        @Path("id") id: Int,
        @Path("commentId") commentId: Int
    ): DeleteReviewCommentResponse

    @POST("lists/{id}/report")
    suspend fun reportList(
        @Path("id") id: Int,
        @Body body: ReportReviewRequest
    ): BasicMessageResponse

    @POST("bookings/{id}/refund-request")
    suspend fun requestRefund(
        @Path("id") id: Int,
        @Body body: RefundRequestDto
    ): BasicMessageResponse
}
