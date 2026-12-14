package com.example.filmversefe.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Model untuk Notifikasi.
 */
@Serializable
data class NotificationItem(
    @SerialName("id")
    val id: Long,

    @SerialName("type")
    val type: String, // follow, review_like, ticket_success, remind_added, coming_soon_released, showtime_reminder, account

    @SerialName("title")
    val title: String,

    @SerialName("message")
    val message: String,

    @SerialName("actor_id")
    val actorId: String? = null,

    @SerialName("actor_name")
    val actorName: String? = null,

    @SerialName("actor_avatar")
    val actorAvatar: String? = null,

    @SerialName("film_id")
    val filmId: String? = null,

    @SerialName("film_title")
    val filmTitle: String? = null,

    @SerialName("film_poster")
    val filmPoster: String? = null,

    @SerialName("ticket_id")
    val ticketId: Long? = null,

    @SerialName("review_id")
    val reviewId: Long? = null,

    @SerialName("is_read")
    val isRead: Boolean = false,

    @SerialName("is_following_back")
    val isFollowingBack: Boolean = false,

    @SerialName("created_at")
    val createdAt: String = "",

    @SerialName("time_ago")
    val timeAgo: String = "",

    @SerialName("date_group")
    val dateGroup: String = "Today"
)

@Serializable
data class NotificationsResponse(
    @SerialName("success")
    val success: Boolean = true,

    @SerialName("total")
    val total: Int = 0,

    @SerialName("current_page")
    val currentPage: Int = 1,

    @SerialName("last_page")
    val lastPage: Int = 1,

    @SerialName("per_page")
    val perPage: Int = 20,

    @SerialName("unread_count")
    val unreadCount: Int = 0,

    @SerialName("notifications")
    val notifications: List<NotificationItem> = emptyList()
)

@Serializable
data class UnreadCountResponse(
    @SerialName("success")
    val success: Boolean = true,

    @SerialName("unread_count")
    val unreadCount: Int = 0
)

@Serializable
data class NotificationActionResponse(
    @SerialName("success")
    val success: Boolean = true,

    @SerialName("message")
    val message: String = "",

    @SerialName("unread_count")
    val unreadCount: Int = 0
)
