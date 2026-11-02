package com.example.filmversefe.data.config

import java.net.URLEncoder

/**
 * Jaringan bioskop yang ditampilkan pada section "In Cinemas".
 *
 * @param id Pengenal unik jaringan
 * @param name Nama tampilan
 * @param websiteUrl URL resmi (https) - dibuka lewat app bila terpasang
 */
data class Cinema(
    val id: String,
    val name: String,
    val websiteUrl: String
)

/**
 * Konfigurasi tautan provider streaming & jaringan bioskop.
 *
 * Semua pemetaan ID provider / nama provider -> URL resmi disimpan di sini
 * supaya mudah ditambah atau diubah tanpa menyentuh UI.
 *
 * Provider yang belum punya pemetaan akan memakai fallback pencarian web
 * dengan kata kunci judul film + nama provider.
 *
 * Catatan: Tautan bioskop & streaming memakai URL https agar sistem membuka
 * aplikasi terkait bila terpasang (app link) dan membuka browser bila tidak.
 */
object ProviderLinks {

    /**
     * Rentang hari rilis film yang dianggap "baru rilis".
     *
     * Film dianggap baru rilis bila tanggal rilisnya berada di antara
     * [NEW_RELEASE_DAYS_BEFORE] hari sebelum sampai [NEW_RELEASE_DAYS_AFTER]
     * hari sesudah hari ini.
     */
    const val NEW_RELEASE_DAYS_BEFORE = 45
    const val NEW_RELEASE_DAYS_AFTER = 7

    /**
     * Jaringan bioskop di Indonesia.
     *
     * TODO: Tambahkan jaringan bioskop lain bila diperlukan - cukup
     *  tambahkan entri baru di sini.
     */
    val CINEMAS: List<Cinema> = listOf(
        Cinema(id = "xxi", name = "Cinema XXI", websiteUrl = "https://www.21cinema.id/"),
        Cinema(id = "cgv", name = "CGV Cinemas", websiteUrl = "https://www.cgvcinemas.com/"),
        Cinema(id = "cinepolis", name = "Cinépolis", websiteUrl = "https://www.cinepolis.co.id/")
    )

    /** Template URL pencarian judul streaming berdasarkan ID provider TMDB. */
    private val STREAMING_URLS_BY_ID: Map<Int, String> = mapOf(
        8 to "https://www.netflix.com/search?q=%s",              // Netflix
        9 to "https://www.primevideo.com/search?queryText=%s",  // Amazon Prime Video
        157 to "https://www.vidio.com/search?q=%s",             // Vidio
        337 to "https://www.disneyplus.com/search?q=%s"         // Disney Plus
    )

    /** Template URL pencarian judul streaming berdasarkan nama provider. */
    private val STREAMING_URLS_BY_NAME: Map<String, String> = mapOf(
        "netflix" to "https://www.netflix.com/search?q=%s",
        "amazon prime video" to "https://www.primevideo.com/search?queryText=%s",
        "prime video" to "https://www.primevideo.com/search?queryText=%s",
        "vidio" to "https://www.vidio.com/search?q=%s",
        "disney plus" to "https://www.disneyplus.com/search?q=%s",
        "disney plus hotstar" to "https://www.disneyplus.com/search?q=%s",
        "goplay" to "https://goplay.go.id/search?q=%s",
        "catchplay+" to "https://www.catchplay.com/search?q=%s"
    )

    /**
     * URL resmi provider streaming untuk judul film.
     *
     * @param providerId ID provider TMDB
     * @param providerName Nama provider (dipakai sebagai kunci cadangan)
     * @param title Judul film
     */
    fun streamingUrl(providerId: Int, providerName: String, title: String): String {
        val template = STREAMING_URLS_BY_ID[providerId]
            ?: STREAMING_URLS_BY_NAME[normalize(providerName)]

        return if (template != null) {
            template.replace("%s", encode(title))
        } else {
            webSearchUrl(title, providerName)
        }
    }

    /**
     * Fallback untuk provider yang belum punya pemetaan:
     * pencarian web dengan kata kunci judul film + nama provider.
     */
    fun webSearchUrl(title: String, providerName: String): String {
        return "https://www.google.com/search?q=${encode("$title $providerName")}"
    }

    /**
     * URL resmi jaringan bioskop.
     */
    fun cinemaUrl(cinemaId: String): String? =
        CINEMAS.firstOrNull { it.id == cinemaId }?.websiteUrl

    /**
     * Normalisasi nama provider agar pencocokan nama lebih tahan variasi
     * penulisan (huruf besar/kecil & spasi berlebih).
     */
    private fun normalize(name: String): String =
        name.trim().lowercase().replace(Regex("\\s+"), " ")

    private fun encode(value: String): String =
        URLEncoder.encode(value, Charsets.UTF_8.name())
}
