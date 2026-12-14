package com.example.filmversefe.data.config

import com.example.filmversefe.data.api.RetrofitClient
import java.net.URLEncoder

/**
 * Jaringan bioskop yang ditampilkan pada section "In Cinemas".
 *
 * @param id Pengenal unik jaringan
 * @param name Nama tampilan
 * @param websiteUrl URL resmi (https) - dibuka lewat app bila terpasang
 * @param logoUrl URL logo provider
 */
data class Cinema(
    val id: String,
    val name: String,
    val websiteUrl: String,
    val logoUrl: String? = null
)

/**
 * Konfigurasi tautan provider streaming & jaringan bioskop.
 */
object ProviderLinks {

    const val NEW_RELEASE_DAYS_BEFORE = 45
    const val NEW_RELEASE_DAYS_AFTER = 7

    /** Base URL storage backend — derived from RetrofitClient so it tracks IP changes. */
    private val storageBase: String
        get() {
            val base = RetrofitClient.baseUrl // e.g. http://192.168.43.26:8000/api/
            return base.replace(Regex("/api/?$"), "") + "/storage/uploads/providers/"
        }

    /** URL logo lokal per nama file. */
    private fun localLogo(filename: String): String = storageBase + filename

    val CINEMAS: List<Cinema>
        get() = listOf(
            Cinema(
                id = "xxi",
                name = "Cinema XXI",
                websiteUrl = "https://www.21cinema.id/",
                logoUrl = localLogo("xxi.jpg")
            ),
            Cinema(
                id = "cgv",
                name = "CGV Cinemas",
                websiteUrl = "https://www.cgvcinemas.com/",
                logoUrl = localLogo("cgv.png")
            ),
            Cinema(
                id = "cinepolis",
                name = "Cinépolis",
                websiteUrl = "https://www.cinepolis.co.id/",
                logoUrl = localLogo("Cinepolis.jpg")
            )
        )

    /**
     * Map nama provider (lowercase) → URL logo lokal.
     * Dipakai sebagai override/fallback ketika logo TMDB gagal load.
     */
    val LOCAL_STREAMING_LOGOS: Map<String, String>
        get() = mapOf(
            "netflix"                to localLogo("netflix.png"),
            "amazon prime video"     to localLogo("icons8-amazon-prime-video-96.png"),
            "prime video"            to localLogo("icons8-amazon-prime-video-96.png"),
            "vidio"                  to localLogo("Vidio.png"),
            "disney plus"            to localLogo("disney-hotstar.webp"),
            "disney+ hotstar"        to localLogo("disney-hotstar.webp"),
            "disney plus hotstar"    to localLogo("disney-hotstar.webp"),
            "disney hotstar"         to localLogo("disney-hotstar.webp"),
            "goplay"                 to localLogo("goplay.jpg"),
            "catchplay+"             to localLogo("Catchplay.png"),
            "catchplay"              to localLogo("Catchplay.png")
        )

    /**
     * Map ID provider TMDB → URL logo lokal.
     */
    val LOCAL_STREAMING_LOGOS_BY_ID: Map<Int, String>
        get() = mapOf(
            8   to localLogo("netflix.png"),
            9   to localLogo("icons8-amazon-prime-video-96.png"),
            157 to localLogo("Vidio.png"),
            337 to localLogo("disney-hotstar.webp"),
            // GoPlay & Catchplay tidak punya ID TMDB resmi — pakai name fallback
        )

    /** Template URL pencarian judul streaming berdasarkan ID provider TMDB. */
    private val STREAMING_URLS_BY_ID: Map<Int, String> = mapOf(
        8 to "https://www.netflix.com/search?q=%s",
        9 to "https://www.primevideo.com/search?queryText=%s",
        157 to "https://www.vidio.com/search?q=%s",
        337 to "https://www.disneyplus.com/search?q=%s"
    )

    /** Template URL pencarian judul streaming berdasarkan nama provider. */
    private val STREAMING_URLS_BY_NAME: Map<String, String> = mapOf(
        "netflix"                to "https://www.netflix.com/search?q=%s",
        "amazon prime video"     to "https://www.primevideo.com/search?queryText=%s",
        "prime video"            to "https://www.primevideo.com/search?queryText=%s",
        "vidio"                  to "https://www.vidio.com/search?q=%s",
        "disney plus"            to "https://www.disneyplus.com/search?q=%s",
        "disney plus hotstar"    to "https://www.disneyplus.com/search?q=%s",
        "goplay"                 to "https://goplay.go.id/search?q=%s",
        "catchplay+"             to "https://www.catchplay.com/search?q=%s"
    )

    fun streamingUrl(providerId: Int, providerName: String, title: String): String {
        val template = STREAMING_URLS_BY_ID[providerId]
            ?: STREAMING_URLS_BY_NAME[normalize(providerName)]
        return if (template != null) {
            template.replace("%s", encode(title))
        } else {
            webSearchUrl(title, providerName)
        }
    }

    fun webSearchUrl(title: String, providerName: String): String =
        "https://www.google.com/search?q=${encode("$title $providerName")}"

    fun cinemaUrl(cinemaId: String): String? =
        CINEMAS.firstOrNull { it.id == cinemaId }?.websiteUrl

    /**
     * Cari bioskop berdasarkan key atau nama (e.g. "cgv", "CGV Cinemas", "Cinépolis").
     */
    fun findCinema(key: String?, name: String?): Cinema? {
        val k = key?.trim()?.lowercase().orEmpty()
        val n = name?.trim()?.lowercase().orEmpty()
        return CINEMAS.find { c ->
            (k.isNotEmpty() && (k == c.id || k.contains(c.id) || c.id.contains(k))) ||
            (n.isNotEmpty() && (
                n.contains(c.id) ||
                n.contains(c.name.lowercase()) ||
                c.name.lowercase().contains(n) ||
                (c.id == "xxi" && (n.contains("xxi") || n.contains("21"))) ||
                (c.id == "cgv" && n.contains("cgv")) ||
                (c.id == "cinepolis" && (n.contains("cinepolis") || n.contains("cinépolis")))
            ))
        }
    }

    /** Resolve logo URL lokal berdasarkan nama provider atau bioskop (case-insensitive). */
    fun localLogoForName(name: String): String? {
        val norm = normalize(name)
        if (norm.isBlank()) return null

        // 1. Cek bioskop
        when {
            norm.contains("xxi") || norm.contains("21") -> return localLogo("xxi.jpg")
            norm.contains("cgv") -> return localLogo("cgv.png")
            norm.contains("cinepolis") || norm.contains("cinépolis") -> return localLogo("Cinepolis.jpg")
        }

        // 2. Cek streaming exact match
        LOCAL_STREAMING_LOGOS[norm]?.let { return it }

        // 3. Cek streaming partial match
        for ((key, url) in LOCAL_STREAMING_LOGOS) {
            if (norm.contains(key) || key.contains(norm)) return url
        }

        return null
    }

    /** Resolve logo URL lokal berdasarkan TMDB provider ID. */
    fun localLogoForId(providerId: Int): String? =
        LOCAL_STREAMING_LOGOS_BY_ID[providerId]

    private fun normalize(name: String): String =
        name.trim().lowercase().replace(Regex("\\s+"), " ")

    private fun encode(value: String): String =
        URLEncoder.encode(value, Charsets.UTF_8.name())
}
