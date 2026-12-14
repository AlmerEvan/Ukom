package com.example.filmversefe.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Film Data Model - Enhanced for Category System
 *
 * Representasi data film/series/anime dari backend API
 * Menggunakan kotlinx.serialization untuk parsing JSON
 *
 * @param id Unique identifier film
 * @param title Judul film
 * @param posterUrl URL gambar poster
 * @param backdropUrl URL gambar backdrop (untuk detail screen)
 * @param rating Rating film (0-10)
 * @param synopsis Sinopsis/deskripsi film
 * @param releaseDate Tanggal rilis
 * @param genres List genre film
 * @param duration Durasi dalam menit (untuk film) atau durasi per episode (untuk series/anime)
 * @param trailerUrl URL trailer (opsional)
 * @param isFavorite Status favorite (liked/loved)
 * @param isWatchlist Status watchlist (saved to watch later) - SEPARATE from favorite
 * @param type Tipe konten: "film", "series", "anime"
 * @param category Category konten: "FILM", "SERIES", "ANIME"
 * @param isTrending Apakah trending sekarang
 * @param totalSeasons Total season (untuk series/anime)
 * @param episodeCount Total episode (untuk anime)
 * @param status Status produksi: "Ongoing", "Finished"
 * @param studio Studio produksi (untuk anime)
 */
@Serializable
data class Film(
    @SerialName("id")
    val id: String,

    @SerialName("title")
    val title: String,

    @SerialName("poster_url")
    val posterUrl: String? = null,

    @SerialName("backdrop_url")
    val backdropUrl: String? = null,

    @SerialName("rating")
    val rating: Float,

    @SerialName("synopsis")
    val synopsis: String,

    @SerialName("release_date")
    val releaseDate: String,

    @SerialName("genres")
    val genres: List<String> = emptyList(),

    @SerialName("duration")
    val duration: Int = 0,

    @SerialName("trailer_url")
    val trailerUrl: String? = null,

    @SerialName("is_favorite")
    val isFavorite: Boolean = false,

    @SerialName("is_watchlist")
    val isWatchlist: Boolean = false,

    @SerialName("is_watched")
    val isWatched: Boolean = false,

    @SerialName("user_rating")
    val userRating: Float = 0f,

    @SerialName("is_reminded")
    val isReminded: Boolean = false,

    @SerialName("type")
    val type: String = "film", // film, series, anime

    @SerialName("category")
    val category: String = "FILM", // FILM, SERIES, ANIME

    @SerialName("is_trending")
    val isTrending: Boolean = false,

    @SerialName("cinema_status")
    val cinemaStatus: String? = null, // "NOW_PLAYING", "COMING_SOON", null

    @SerialName("announced_at")
    val announcedAt: String? = null,


    // Series/Anime specific fields
    @SerialName("total_seasons")
    val totalSeasons: Int? = null,

    @SerialName("episode_count")
    val episodeCount: Int? = null,

    @SerialName("status")
    val status: String? = null, // "Ongoing", "Finished"

    @SerialName("studio")
    val studio: String? = null,

    @SerialName("country")
    val country: String? = null,

    @SerialName("added_at")
    val addedAt: String? = null,
    
    // Director & Cast
    @SerialName("director")
    val director: DirectorInfo? = null,
    
    @SerialName("cast")
    val cast: List<CastMember> = emptyList(),
    
    // ========== DETAIL TAMBAHAN (satu request append_to_response) ==========

    /** Credit film: cast & crew */
    @SerialName("credits")
    val credits: FilmCredits? = null,

    /** Judul alternatif film */
    @SerialName("alternative_titles")
    val alternativeTitles: AlternativeTitles? = null,

    /** Watch providers (stream / rent / buy) untuk region pengguna */
    @SerialName("watch_providers")
    val watchProviders: WatchProviders? = null,

    /** Tanggal rilis film per wilayah */
    @SerialName("release_dates")
    val releaseDates: ReleaseDates? = null,

    /** Perusahaan produksi */
    @SerialName("production_companies")
    val productionCompanies: List<ProductionCompany> = emptyList(),

    /** Negara produksi */
    @SerialName("production_countries")
    val productionCountries: List<ProductionCountry> = emptyList(),

    /** Kode bahasa asli film (ISO 639-1) */
    @SerialName("original_language")
    val originalLanguage: String? = null,

    /** Bahasa yang dipakai dalam film */
    @SerialName("spoken_languages")
    val spokenLanguages: List<SpokenLanguage> = emptyList(),

    /** Jaringan -{@code streaming} untuk film series */
    @SerialName("networks")
    val networks: List<Network> = emptyList(),

    @SerialName("related_films")
    val relatedFilms: List<Film> = emptyList(),

    @SerialName("similar_films")
    val similarFilms: List<Film> = emptyList()
)
