package com.example.filmversefe.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Model tambahan untuk detail film.
 *
 * Semua field ini diambil dalam satu request detail memakai
 * `append_to_response` (credits, alternative_titles, watch/providers,
 * release_dates) agar tidak melakukan banyak request terpisah.
 *
 * Backend FilmVerse yang bersifat proxy TMDB meneruskan field ini apa adanya,
 * jadi formatnya mengikuti TMDB.
 */

/**
 * Credit film (aktor & crew).
 */
@Serializable
data class FilmCredits(
    @SerialName("cast")
    val cast: List<CreditPerson> = emptyList(),

    @SerialName("crew")
    val crew: List<CreditPerson> = emptyList()
)

/**
 * Orang yang terlibat dalam produksi film (aktor atau crew).
 */
@Serializable
data class CreditPerson(
    @SerialName("id")
    val id: Int = 0,

    @SerialName("person_id")
    val personId: String? = null,

    @SerialName("name")
    val name: String = "",

    /** Nama karakter - hanya untuk aktor. */
    @SerialName("character")
    val character: String = "",

    /** Jabatan - hanya untuk crew (mis. "Director", "Writer"). */
    @SerialName("job")
    val job: String = "",

    /** Departemen - hanya untuk crew (mis. "Directing", "Writing"). */
    @SerialName("department")
    val department: String = ""
)

/**
 * Provider streaming / rental / pembelian (TMDB watch providers).
 */
@Serializable
data class WatchProvider(
    @SerialName("provider_id")
    val providerId: Int = 0,

    @SerialName("provider_name")
    val providerName: String = "",

    /** Path logo relatif dari TMDB, contoh: "/abc123.jpg". */
    @SerialName("logo_path")
    val logoPath: String? = null,

    @SerialName("display_priority")
    val displayPriority: Int = 0
)

/**
 * Kumpulan watch providers per kategori.
 */
@Serializable
data class WatchProviders(
    @SerialName("flatrate")
    val flatrate: List<WatchProvider> = emptyList(),

    @SerialName("rent")
    val rent: List<WatchProvider> = emptyList(),

    @SerialName("buy")
    val buy: List<WatchProvider> = emptyList(),

    @SerialName("ads")
    val ads: List<WatchProvider> = emptyList()
)

/**
 * Satu tanggal rilis film pada suatu wilayah.
 */
@Serializable
data class ReleaseDateEntry(
    @SerialName("iso_639_1")
    val languageCode: String = "",

    /** Kode negara ISO 3166-1, contoh: "ID". */
    @SerialName("iso_3166_1")
    val countryCode: String = "",

    @SerialName("release_date")
    val releaseDate: String = "",

    /**
     * Tipe rilis TMDB:
     * 1 = Premiere, 2 = Theatrical (limited), 3 = Theatrical,
     * 4 = Digital, 5 = Physical, 6 = TV.
     */
    @SerialName("type")
    val type: Int = 0
)

/**
 * Daftar tanggal rilis film.
 */
@Serializable
data class ReleaseDates(
    @SerialName("results")
    val results: List<ReleaseDateEntry> = emptyList()
)

/**
 * Judul alternatif film (judul di negara lain).
 */
@Serializable
data class AlternativeTitle(
    @SerialName("title")
    val title: String = "",

    @SerialName("iso_3166_1")
    val countryCode: String = ""
)

/**
 * Daftar judul alternatif.
 */
@Serializable
data class AlternativeTitles(
    @SerialName("titles")
    val titles: List<AlternativeTitle> = emptyList()
)

/**
 * Perusahaan produksi film.
 */
@Serializable
data class ProductionCompany(
    @SerialName("name")
    val name: String = "",

    @SerialName("origin_country")
    val originCountry: String = ""
)

/**
 * Negara produksi film.
 */
@Serializable
data class ProductionCountry(
    @SerialName("iso_3166_1")
    val countryCode: String = "",

    @SerialName("name")
    val name: String = ""
)

/**
 * Bahasa yang dipakai dalam film.
 */
@Serializable
data class SpokenLanguage(
    @SerialName("iso_639_1")
    val languageCode: String = "",

    @SerialName("name")
    val name: String = ""
)

/**
 * Jaringan -{@code streaming} untuk film series.
 */
@Serializable
data class Network(
    @SerialName("id")
    val id: Int = 0,

    @SerialName("name")
    val name: String = "",

    @SerialName("logo_path")
    val logoPath: String? = null
)
