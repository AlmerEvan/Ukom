package com.example.filmversefe.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FilmReview(
    @SerialName("id")
    val id: Long = 0,

    @SerialName("user_id")
    val userId: String = "",

    @SerialName("content_id")
    val contentId: String = "",

    @SerialName("user_name")
    val userName: String = "FilmVerse User",

    @SerialName("avatar_url")
    val avatarUrl: String? = null,

    @SerialName("rating")
    val rating: Float = 0f,

    @SerialName("review_text")
    val reviewText: String = "",

    @SerialName("created_at")
    val createdAt: String = "",

    @SerialName("date")
    val date: String = "",

    @SerialName("likes_count")
    val likesCount: Int = 0,

    @SerialName("is_liked")
    val isLiked: Boolean = false,

    @SerialName("comments_count")
    val commentsCount: Int = 0
)

@Serializable
data class ToggleReviewLikeResponse(
    @SerialName("success")
    val success: Boolean = true,

    @SerialName("is_liked")
    val isLiked: Boolean = false,

    @SerialName("likes_count")
    val likesCount: Int = 0
)

@Serializable
data class ReviewsResponse(
    @SerialName("success")
    val success: Boolean = true,

    @SerialName("total")
    val total: Int = 0,

    @SerialName("current_page")
    val currentPage: Int = 1,

    @SerialName("last_page")
    val lastPage: Int = 1,

    @SerialName("per_page")
    val perPage: Int = 10,

    @SerialName("user_review")
    val userReview: FilmReview? = null,

    @SerialName("reviews")
    val reviews: List<FilmReview> = emptyList()
)

@Serializable
data class CreateReviewRequest(
    @SerialName("rating")
    val rating: Float,

    @SerialName("review_text")
    val reviewText: String
)

@Serializable
data class CreateReviewResponse(
    @SerialName("success")
    val success: Boolean = true,

    @SerialName("message")
    val message: String = "",

    @SerialName("review")
    val review: FilmReview? = null
)
