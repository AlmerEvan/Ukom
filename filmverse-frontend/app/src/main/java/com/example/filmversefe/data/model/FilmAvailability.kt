package com.example.filmversefe.data.model

/**
 * Jenis ketersediaan movie.
 */
enum class AvailabilityType {
    /** Tayangan di jaringan bioskop. */
    CINEMAS,

    /** Streaming include (flatrate). */
    STREAM,

    /** Streaming sewa (rent). */
    RENT,

    /** Streaming beli (buy). */
    BUY
}

/**
 * Satu provider ketersediaan (bioskop atau layanan streaming).
 *
 * @param key Pengenal unik (id jaringan bioskop atau id provider TMDB)
 * @param name Nama tampilan provider
 * @param logoPath Path logo relatif dari TMDB (null untuk bioskop)
 * @param tmdbProviderId ID provider TMDB (0 untuk jaringan bioskop)
 * @param isCinema True untuk jaringan bioskop
 * @param region Nama negara/region tempat provider tersedia
 */
data class AvailabilityProvider(
    val key: String,
    val name: String,
    val logoPath: String? = null,
    val tmdbProviderId: Int = 0,
    val isCinema: Boolean = false,
    val region: String = ""
)

/**
 * Satu bagian ketersediaan, mis. "In Cinemas", "Stream", "Rent", atau "Buy".
 */
data class AvailabilitySection(
    val type: AvailabilityType,
    val title: String,
    val providers: List<AvailabilityProvider>
)

/**
 * Ringkasan ketersediaan movie untuk sebuah region.
 *
 * @param region Kode negara ISO 3166-1 yang dipakai (mis. "ID")
 * @param sections Bagian ketersediaan yang tersedia (bisa kosong)
 */
data class FilmAvailability(
    val region: String,
    val sections: List<AvailabilitySection>
) {
    /** True bila tidak ada provider sama sekali. */
    val isEmpty: Boolean get() = sections.isEmpty()

    /** Semua provider dari seluruh section. */
    val allProviders: List<AvailabilityProvider>
        get() = sections.flatMap { it.providers }

    /** Provider untuk ditampilkan pada baris ringkas di detail screen. */
    val topProviders: List<AvailabilityProvider>
        get() = allProviders.take(MAX_PREVIEW_PROVIDERS)

    companion object {
        /** Jumlah provider yang ditampilkan pada baris "Where to Watch". */
        const val MAX_PREVIEW_PROVIDERS = 3
    }
}
