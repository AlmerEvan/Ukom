package com.example.filmversefe

import com.example.filmversefe.data.config.AvailabilityMapper
import com.example.filmversefe.data.config.ProviderLinks
import com.example.filmversefe.data.model.AvailabilityType
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.data.model.ReleaseDateEntry
import com.example.filmversefe.data.model.ReleaseDates
import com.example.filmversefe.data.model.WatchProvider
import com.example.filmversefe.data.model.WatchProviders
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * Unit test untuk logika ketersediaan movie
 * (jendela "baru rilis", section bioskop, dan section streaming).
 */
class AvailabilityMapperTest {

    private val today = LocalDate.of(2026, 6, 15)

    private fun film(
        type: String = "movie",
        releaseDate: String = "2026-06-10",
        releaseDates: ReleaseDates? = null,
        watchProviders: WatchProviders? = null
    ) = Film(
        id = "1",
        title = "Test Movie",
        posterUrl = "",
        backdropUrl = "",
        rating = 8f,
        overview = "",
        releaseDate = releaseDate,
        type = type,
        releaseDates = releaseDates,
        watchProviders = watchProviders
    )

    @Test
    fun movieWithinNewReleaseWindow_showsCinemas() {
        val availability = AvailabilityMapper.build(
            film = film(releaseDate = "2026-06-10"),
            region = "ID",
            today = today
        )

        assertTrue(
            availability.sections.any { it.type == AvailabilityType.CINEMAS }
        )
        assertEquals(
            listOf("Cinema XXI", "CGV Cinemas", "Cinépolis"),
            availability.sections.first { it.type == AvailabilityType.CINEMAS }.providers.map { it.name }
        )
    }

    @Test
    fun movieTooOld_doesNotShowCinemas() {
        val availability = AvailabilityMapper.build(
            film = film(releaseDate = "2026-03-01"), // lebih dari 45 hari lalu
            region = "ID",
            today = today
        )

        assertFalse(
            availability.sections.any { it.type == AvailabilityType.CINEMAS }
        )
    }

    @Test
    fun movieTooFarInFuture_doesNotShowCinemas() {
        val availability = AvailabilityMapper.build(
            film = film(releaseDate = "2026-07-30"), // lebih dari 7 hari ke depan
            region = "ID",
            today = today
        )

        assertFalse(
            availability.sections.any { it.type == AvailabilityType.CINEMAS }
        )
    }

    @Test
    fun series_neverShowsCinemas() {
        val availability = AvailabilityMapper.build(
            film = film(type = "series", releaseDate = "2026-06-10"),
            region = "ID",
            today = today
        )

        assertFalse(
            availability.sections.any { it.type == AvailabilityType.CINEMAS }
        )
    }

    @Test
    fun releaseDatesFromRegion_arePreferred() {
        val dates = ReleaseDates(
            results = listOf(
                ReleaseDateEntry(countryCode = "US", releaseDate = "2026-01-01", type = 3),
                ReleaseDateEntry(countryCode = "ID", releaseDate = "2026-06-12", type = 3)
            )
        )

        val resolved = AvailabilityMapper.resolveReleaseDate(
            film(releaseDates = dates),
            "ID"
        )

        assertEquals(LocalDate.of(2026, 6, 12), resolved)
    }

    @Test
    fun watchProviders_createStreamRentBuySections() {
        val providers = WatchProviders(
            flatrate = listOf(WatchProvider(providerId = 8, providerName = "Netflix")),
            rent = listOf(WatchProvider(providerId = 3, providerName = "Google Play")),
            buy = emptyList()
        )

        val availability = AvailabilityMapper.build(
            film(watchProviders = providers),
            region = "ID",
            today = today
        )

        assertTrue(availability.sections.any { it.type == AvailabilityType.STREAM })
        assertTrue(availability.sections.any { it.type == AvailabilityType.RENT })
        assertFalse(availability.sections.any { it.type == AvailabilityType.BUY })
    }

    @Test
    fun noData_producesEmptyAvailability() {
        val availability = AvailabilityMapper.build(
            // Film lama (di luar jendela "baru rilis") tanpa watch providers
            film(releaseDate = "2026-01-01"),
            region = "ID",
            today = today
        )

        assertTrue(availability.isEmpty)
    }

    @Test
    fun providerWithoutMapping_fallsBackToWebSearch() {
        val url = ProviderLinks.streamingUrl(
            providerId = 9999,
            providerName = "Unknown Provider",
            title = "Inception"
        )

        assertTrue(url.startsWith("https://"))
        assertTrue(url.contains("Inception"))
    }

    @Test
    fun knownProvider_usesOfficialSearchUrl() {
        val url = ProviderLinks.streamingUrl(
            providerId = 8,
            providerName = "Netflix",
            title = "Inception"
        )

        assertTrue(url.startsWith("https://www.netflix.com/search"))
    }

    @Test
    fun cinemaConfig_containsIndonesianCinemas() {
        assertEquals(3, ProviderLinks.CINEMAS.size)
        assertTrue(ProviderLinks.CINEMAS.all { it.websiteUrl.startsWith("https://") })
    }
}
