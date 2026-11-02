package com.example.filmversefe.data.config

import com.example.filmversefe.data.model.AvailabilityProvider
import com.example.filmversefe.data.model.AvailabilitySection
import com.example.filmversefe.data.model.AvailabilityType
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.data.model.FilmAvailability
import com.example.filmversefe.data.model.WatchProvider
import com.example.filmversefe.ui.utils.LocaleNames
import java.time.LocalDate
import java.time.format.DateTimeParseException
import java.util.Locale

/**
 * Membangun ringkasan ketersediaan movie dari data detail TMDB.
 *
 * Aturan:
 * - Hanya film bertipe "movie" yang memakai logika bioskop ("In Cinemas").
 * - Film dianggap baru rilis bila tanggal rilisnya berada di antara
 *   [ProviderLinks.NEW_RELEASE_DAYS_BEFORE] hari sebelum sampai
 *   [ProviderLinks.NEW_RELEASE_DAYS_AFTER] hari sesudah hari ini.
 * - Tanggal rilis diambil dari release_dates (utamakan region, lalu tipe
 *   theatrical) dengan fallback ke field release_date biasa.
 */
object AvailabilityMapper {

    /** Tipe rilis TMDB: theatrical (tayang di bioskop). */
    private const val RELEASE_TYPE_THEATRICAL = 3

    /** Region fallback bila perangkat tidak punya negara yang_valid. */
    const val FALLBACK_REGION = "ID"

    /**
     * Region dari locale/negara perangkat, fallback ke Indonesia.
     */
    fun currentRegion(): String {
        val country = Locale.getDefault().country
        return country.ifBlank { FALLBACK_REGION }.uppercase(Locale.ROOT)
    }

    /**
     * Membangun [FilmAvailability] untuk sebuah film.
     *
     * @param film Film yang sudah dimuat beserta data watch/providers &
     *              release_dates
     * @param region Kode negara ISO 3166-1
     * @param today Tanggal acuan (default: hari ini)
     */
    fun build(
        film: Film,
        region: String = currentRegion(),
        today: LocalDate = LocalDate.now()
    ): FilmAvailability {
        val sections = mutableListOf<AvailabilitySection>()

        val providers = film.watchProviders
        val isMovie = film.type.equals("movie", ignoreCase = true) ||
                film.type.equals("film", ignoreCase = true)
        val isNowPlayingCinema = film.cinemaStatus.equals("NOW_PLAYING", ignoreCase = true)

        val regionName = LocaleNames.countryName(region)

        // --- In Cinemas (NOW_PLAYING atau movie baru rilis) ---
        if (isNowPlayingCinema || (isMovie && isNewRelease(resolveReleaseDate(film, region), today))) {
            val dbCinemas = providers?.flatrate.orEmpty()
            val cinemaProviders = if (dbCinemas.isNotEmpty()) {
                dbCinemas.map { wp ->
                    val matchedCinema = ProviderLinks.CINEMAS.find { c ->
                        wp.providerName.contains(c.name, ignoreCase = true) ||
                        c.name.contains(wp.providerName, ignoreCase = true) ||
                        wp.providerName.contains(c.id, ignoreCase = true)
                    }
                    AvailabilityProvider(
                        key = matchedCinema?.id ?: wp.providerId.toString(),
                        name = wp.providerName,
                        logoPath = wp.logoPath,
                        tmdbProviderId = wp.providerId,
                        isCinema = true,
                        region = regionName
                    )
                }
            } else {
                ProviderLinks.CINEMAS.map { cinema ->
                    AvailabilityProvider(
                        key = cinema.id,
                        name = cinema.name,
                        logoPath = null,
                        tmdbProviderId = 0,
                        isCinema = true,
                        region = regionName
                    )
                }
            }
            if (cinemaProviders.isNotEmpty()) {
                sections += AvailabilitySection(
                    type = AvailabilityType.CINEMAS,
                    title = "In Cinemas",
                    providers = cinemaProviders
                )
            }
        }

        // --- Streaming (tidak ditampilkan bila status NOW_PLAYING di bioskop) ---
        if (!isNowPlayingCinema && providers != null) {
            addSection(sections, AvailabilityType.STREAM, "Stream", providers.flatrate, regionName)
            addSection(sections, AvailabilityType.RENT, "Rent", providers.rent, regionName)
            addSection(sections, AvailabilityType.BUY, "Buy", providers.buy, regionName)
        }

        return FilmAvailability(region = region, sections = sections)
    }

    private fun addSection(
        target: MutableList<AvailabilitySection>,
        type: AvailabilityType,
        title: String,
        providers: List<WatchProvider>,
        regionName: String
    ) {
        if (providers.isEmpty()) return

        val mapped = providers
            .sortedBy { it.displayPriority }
            .map { provider ->
                AvailabilityProvider(
                    key = provider.providerId.toString(),
                    name = provider.providerName,
                    logoPath = provider.logoPath,
                    tmdbProviderId = provider.providerId,
                    isCinema = false,
                    region = regionName
                )
            }

        target += AvailabilitySection(type = type, title = title, providers = mapped)
    }

    /**
     * Tanggal rilis film: utamakan region perangkat, lalu tipe theatrical,
     * lalu fallback ke field release_date biasa.
     */
    fun resolveReleaseDate(film: Film, region: String): LocalDate? {
        val entries = film.releaseDates?.results.orEmpty()

        val regional = entries.filter { it.countryCode.equals(region, ignoreCase = true) }
        val theatrical = entries.filter { it.type == RELEASE_TYPE_THEATRICAL }

        val chosen = regional.firstOrNull { it.type == RELEASE_TYPE_THEATRICAL }
            ?: regional.firstOrNull()
            ?: theatrical.firstOrNull()
            ?: entries.firstOrNull()

        return parseDate(chosen?.releaseDate) ?: parseDate(film.releaseDate)
    }

    /**
     * True bila tanggal rilis berada di dalam jendela "baru rilis".
     */
    fun isNewRelease(
        releaseDate: LocalDate?,
        today: LocalDate = LocalDate.now()
    ): Boolean {
        if (releaseDate == null) return false

        val earliest = today.minusDays(ProviderLinks.NEW_RELEASE_DAYS_BEFORE.toLong())
        val latest = today.plusDays(ProviderLinks.NEW_RELEASE_DAYS_AFTER.toLong())

        return !releaseDate.isBefore(earliest) && !releaseDate.isAfter(latest)
    }

    /**
     * Parse tanggal format "YYYY-MM-DD" (TMDB) menjadi [LocalDate].
     */
    fun parseDate(value: String?): LocalDate? {
        if (value.isNullOrBlank()) return null
        return try {
            LocalDate.parse(value.take(10))
        } catch (e: DateTimeParseException) {
            null
        }
    }
}
