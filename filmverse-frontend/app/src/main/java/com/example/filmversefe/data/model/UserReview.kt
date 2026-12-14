package com.example.filmversefe.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Model ulasan film yang ditulis oleh pengguna.
 */
@Serializable
data class UserReview(
    @SerialName("id")
    val id: Long = 0,

    @SerialName("film_id")
    val filmId: String = "",

    @SerialName("film_title")
    val filmTitle: String = "",

    @SerialName("film_poster")
    val filmPoster: String? = null,

    @SerialName("release_year")
    val releaseYear: String? = null,

    @SerialName("rating")
    val rating: Float = 0f,

    @SerialName("review_text")
    val reviewText: String = "",

    @SerialName("created_at")
    val createdAt: String = ""
)

@Serializable
data class UserReviewsResponse(
    @SerialName("success")
    val success: Boolean = true,

    @SerialName("reviews")
    val reviews: List<UserReview> = emptyList(),

    @SerialName("message")
    val message: String? = null
)
