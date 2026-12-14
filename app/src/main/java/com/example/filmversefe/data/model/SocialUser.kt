package com.example.filmversefe.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Model pengguna untuk Following dan Followers.
 */
@Serializable
data class SocialUser(
    @SerialName("id")
    val id: String,

    @SerialName("name")
    val name: String,

    @SerialName("username")
    val username: String,

    @SerialName("avatar_url")
    val avatarUrl: String? = null,

    @SerialName("bio")
    val bio: String = "",

    @SerialName("is_following")
    val isFollowing: Boolean = false,

    @SerialName("is_follower")
    val isFollower: Boolean = false,

    @SerialName("is_reported")
    val isReported: Boolean = false,

    @SerialName("is_requested")
    val isRequested: Boolean = false,

    @SerialName("is_self")
    val isSelf: Boolean = false
)

@Serializable
data class OtherUserProfile(
    @SerialName("id")
    val id: String,

    @SerialName("name")
    val name: String,

    @SerialName("username")
    val username: String,

    @SerialName("avatar_url")
    val avatarUrl: String? = null,

    @SerialName("bio")
    val bio: String = "",

    @SerialName("favorite_count")
    val favoriteCount: Int = 0,

    @SerialName("watchlist_count")
    val watchlistCount: Int = 0,

    @SerialName("watched_count")
    val watchedCount: Int = 0,

    @SerialName("review_count")
    val reviewCount: Int = 0,

    @SerialName("following_count")
    val followingCount: Int = 0,

    @SerialName("follower_count")
    val followerCount: Int = 0,

    @SerialName("is_following")
    val isFollowing: Boolean = false,

    @SerialName("is_reported")
    val isReported: Boolean = false,

    @SerialName("is_requested")
    val isRequested: Boolean = false,

    @SerialName("is_private")
    val isPrivate: Boolean = false,

    @SerialName("is_locked")
    val isLocked: Boolean = false,

    @SerialName("is_self")
    val isSelf: Boolean = false
)

@Serializable
data class OtherUserProfileResponse(
    @SerialName("success")
    val success: Boolean,

    @SerialName("user")
    val user: OtherUserProfile? = null,

    @SerialName("message")
    val message: String? = null
)

@Serializable
data class SocialUsersResponse(
    @SerialName("success")
    val success: Boolean,

    @SerialName("users")
    val users: List<SocialUser> = emptyList(),

    @SerialName("message")
    val message: String? = null
)

@Serializable
data class SocialActionResponse(
    @SerialName("success")
    val success: Boolean,

    @SerialName("is_following")
    val isFollowing: Boolean? = null,

    @SerialName("is_requested")
    val isRequested: Boolean? = null,

    @SerialName("message")
    val message: String? = null
)

@Serializable
data class FollowRequestAction(
    @SerialName("action")
    val action: String
)

@Serializable
data class ReportUserRequest(
    @SerialName("reason")
    val reason: String,

    @SerialName("details")
    val details: String = ""
)
