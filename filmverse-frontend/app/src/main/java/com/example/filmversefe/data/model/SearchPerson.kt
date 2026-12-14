package com.example.filmversefe.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Model untuk hasil pencarian Cast or Director.
 */
@Serializable
data class SearchPerson(
    @SerialName("id")
    val id: String,

    @SerialName("name")
    val name: String,

    @SerialName("role")
    val role: String, // e.g. "Cast", "Director", "Cast, Director"

    @SerialName("primary_role")
    val primaryRole: String = "cast", // "cast" or "director"

    @SerialName("avatar_url")
    val avatarUrl: String? = null
)
