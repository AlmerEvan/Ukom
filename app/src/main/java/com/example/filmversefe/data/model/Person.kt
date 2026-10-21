package com.example.filmversefe.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Person Data Model
 * Represents Directors, Actors, and other cast/crew members
 */
@Serializable
data class Person(
    @SerialName("id")
    val id: String,
    
    @SerialName("name")
    val name: String,
    
    @SerialName("photo_url")
    val photoUrl: String,
    
    @SerialName("role_type")
    val roleType: PersonRole, // DIRECTOR, ACTOR, PRODUCER, etc.
    
    @SerialName("character_name")
    val characterName: String? = null, // For actors - role in the film
    
    @SerialName("short_bio")
    val shortBio: String = "",
    
    @SerialName("birth_year")
    val birthYear: Int? = null,
    
    @SerialName("birth_place")
    val birthPlace: String? = null,
    
    @SerialName("is_followed")
    val isFollowed: Boolean = false,
    
    @SerialName("total_films")
    val totalFilms: Int = 0,
    
    @SerialName("average_rating")
    val averageRating: Float = 0f,
    
    @SerialName("awards")
    val awards: List<Award> = emptyList(),
    
    @SerialName("known_for")
    val knownFor: String = "", // Genre or specialty
    
    @SerialName("popularity_score")
    val popularityScore: Float = 0f,
    
    @SerialName("collaborations")
    val collaborations: List<Collaboration> = emptyList(),
    
    @SerialName("career_timeline")
    val careerTimeline: List<CareerTimelineEvent> = emptyList()
)

/**
 * Person Role Enum
 */
@Serializable
enum class PersonRole {
    @SerialName("director")
    DIRECTOR,
    
    @SerialName("actor")
    ACTOR,
    
    @SerialName("producer")
    PRODUCER,
    
    @SerialName("writer")
    WRITER,
    
    @SerialName("cinematographer")
    CINEMATOGRAPHER
}

/**
 * Award Data Model
 */
@Serializable
data class Award(
    @SerialName("name")
    val name: String,
    
    @SerialName("category")
    val category: String,
    
    @SerialName("year")
    val year: Int,
    
    @SerialName("film_name")
    val filmName: String? = null,
    
    @SerialName("is_winner")
    val isWinner: Boolean = true, // winner vs nominee
    
    @SerialName("icon_type")
    val iconType: AwardIconType = AwardIconType.TROPHY
)

/**
 * Award Icon Type for visual representation
 */
@Serializable
enum class AwardIconType {
    @SerialName("trophy")
    TROPHY,
    
    @SerialName("medal")
    MEDAL,
    
    @SerialName("star")
    STAR
}

/**
 * Collaboration Data Model - People who worked together
 */
@Serializable
data class Collaboration(
    @SerialName("person_id")
    val personId: String,
    
    @SerialName("name")
    val name: String,
    
    @SerialName("photo_url")
    val photoUrl: String,
    
    @SerialName("collaboration_count")
    val collaborationCount: Int, // Number of films worked together
    
    @SerialName("role_type")
    val roleType: PersonRole
)

/**
 * Career Timeline Event
 */
@Serializable
data class CareerTimelineEvent(
    @SerialName("id")
    val id: String,
    
    @SerialName("title")
    val title: String,
    
    @SerialName("year")
    val year: Int,
    
    @SerialName("description")
    val description: String,
    
    @SerialName("event_type")
    val eventType: TimelineEventType
)

/**
 * Timeline Event Type
 */
@Serializable
enum class TimelineEventType {
    @SerialName("award")
    AWARD,
    
    @SerialName("breakthrough")
    BREAKTHROUGH,
    
    @SerialName("debut")
    DEBUT,
    
    @SerialName("milestone")
    MILESTONE
}

/**
 * Cast Member (simplified for Film model)
 */
@Serializable
data class CastMember(
    @SerialName("person_id")
    val personId: String,
    
    @SerialName("name")
    val name: String,
    
    @SerialName("photo_url")
    val photoUrl: String,
    
    @SerialName("character_name")
    val characterName: String,
    
    @SerialName("order")
    val order: Int = 0 // billing order (1 = lead)
)

/**
 * Director Info (simplified for Film model)
 */
@Serializable
data class DirectorInfo(
    @SerialName("person_id")
    val personId: String,
    
    @SerialName("name")
    val name: String,
    
    @SerialName("photo_url")
    val photoUrl: String
)
