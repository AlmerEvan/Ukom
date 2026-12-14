package com.example.filmversefe

import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.filmversefe.data.api.RetrofitClient
import com.example.filmversefe.data.local.UserPreferences
import com.example.filmversefe.data.repository.FilmRepository
import com.example.filmversefe.ui.screens.MovieDetailScreen
import com.example.filmversefe.ui.screens.PersonFilmographyScreen
import com.example.filmversefe.ui.screens.ProfileScreen
import com.example.filmversefe.ui.theme.FilmVerseFeTheme
import com.example.filmversefe.ui.viewmodel.DetailViewModel
import com.example.filmversefe.ui.viewmodel.PersonFilmographyViewModel
import com.example.filmversefe.ui.viewmodel.SearchViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * Verifikasi revisi UI/UX (Search, Profile, Movie Detail).
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class UiRevisionsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun repository(): FilmRepository =
        FilmRepository(RetrofitClient.getApiService())

    /**
     * Menunggu kondisi terpenuhi dengan waktu nyata (network call berjalan di
     * background thread) sambil memajukan virtual clock + meng-idlekan main
     * looper, sehingga delay/timeout di coroutine ikut berjalan.
     */
    private fun waitFor(timeoutMs: Long = 20_000, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            if (condition()) return
            Thread.sleep(10)
        }
    }

    // ---------- H. Movie Detail tidak force close ----------

    @Test
    fun movieDetail_rendersWithoutCrash() {
        val viewModel = DetailViewModel(repository())

        composeTestRule.setContent {
            FilmVerseFeTheme {
                MovieDetailScreen(
                    viewModel = viewModel,
                    filmId = "1",
                    onBackClick = {},
                    onTrailerClick = {},
                    onAvailabilityClick = {}
                )
            }
        }

        viewModel.loadFilm("1")
        waitFor { viewModel.film != null }
        composeTestRule.waitForIdle()

        // Film dari dummy repository (Inception) harus tampil
        composeTestRule.onNodeWithText("Inception").assertIsDisplayed()
    }

    @Test
    fun movieDetail_unknownId_showsErrorStateNotCrash() {
        val viewModel = DetailViewModel(repository())

        composeTestRule.setContent {
            FilmVerseFeTheme {
                MovieDetailScreen(
                    viewModel = viewModel,
                    filmId = "9999",
                    onBackClick = {},
                    onTrailerClick = {},
                    onAvailabilityClick = {}
                )
            }
        }

        viewModel.loadFilm("9999")
        waitFor { viewModel.errorMessage != null }
        composeTestRule.waitForIdle()

        // Error state + tombol coba lagi
        composeTestRule.onNodeWithText("Try Again").assertIsDisplayed()
    }

    @Test
    fun movieDetail_blankId_doesNotCrash() {
        val viewModel = DetailViewModel(repository())

        composeTestRule.setContent {
            FilmVerseFeTheme {
                MovieDetailScreen(
                    viewModel = viewModel,
                    filmId = "",
                    onBackClick = {},
                    onTrailerClick = {},
                    onAvailabilityClick = {}
                )
            }
        }

        viewModel.loadFilm("")
        composeTestRule.waitForIdle()

        assertTrue(viewModel.film == null)
        assertTrue(viewModel.errorMessage != null)
    }

    // ---------- C. Pencarian hanya berdasarkan judul ----------

    @Test
    fun search_onlyMatchesTitleAndPrioritizesStartsWith() {
        val viewModel = SearchViewModel(repository())

        viewModel.updateSearchQuery("i")
        waitFor { viewModel.searchResults.isNotEmpty() || viewModel.errorMessage != null }

        val results = viewModel.searchResults
        assertTrue("Harus ada hasil untuk 'i'", results.isNotEmpty())
        results.forEach { film ->
            assertTrue(
                "Judul harus mengandung 'i': ${film.title}",
                film.title.contains("i", ignoreCase = true)
            )
        }

        // Judul yang diawali query harus mendahulukan yang hanya mengandung
        val lastStartsWith = results.last().title.startsWith("i", ignoreCase = true)
        val firstNotStartsWith = results.first().title.startsWith("i", ignoreCase = true)
        assertTrue(
            "Urutan startsWith harus di depan",
            firstNotStartsWith || !lastStartsWith
        )
    }

    @Test
    fun search_queryWithoutTitleMatch_returnsEmpty() {
        val viewModel = SearchViewModel(repository())

        viewModel.updateSearchQuery("zzzzzz")
        waitFor { !viewModel.isLoading }

        assertTrue(viewModel.searchResults.isEmpty())
    }

    @Test
    fun search_clearingQuery_resetsResults() {
        val viewModel = SearchViewModel(repository())

        viewModel.updateSearchQuery("in")
        waitFor { viewModel.searchResults.isNotEmpty() }

        viewModel.clearSearch()
        composeTestRule.waitForIdle()

        assertEquals("", viewModel.searchQuery)
        assertTrue(viewModel.searchResults.isEmpty())
    }

    // ---------- D. Tombol Setting di section Collections ----------

    @Test
    fun profile_showsSettingItemInsideCollections() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        UserPreferences(context).login("Demo User", "demo@movieapp.com")

        composeTestRule.setContent {
            FilmVerseFeTheme {
                ProfileScreen(
                    onEditProfileClick = {},
                    onSettingsClick = {}
                )
            }
        }

        // Item "Setting" berada di section Collections (paling bawah)
        composeTestRule.onNodeWithText("Collections").assertIsDisplayed()
        composeTestRule.onNode(hasScrollAction())
            .performScrollToNode(hasText("Setting"))
        composeTestRule.onNodeWithText("Setting").assertIsDisplayed()
    }

    // ---------- I. Person Filmography Screen ----------

    @Test
    fun personFilmography_rendersWithoutCrash() {
        val viewModel = PersonFilmographyViewModel(repository())

        composeTestRule.setContent {
            FilmVerseFeTheme {
                PersonFilmographyScreen(
                    personId = "nolan_1",
                    name = "Christopher Nolan",
                    role = "director",
                    viewModel = viewModel,
                    onBackClick = {},
                    onFilmClick = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Christopher Nolan").assertIsDisplayed()
    }

    // ---------- J. FilterComponent & applyFilterAndSort Unit Tests ----------

    @Test
    fun filter_decade_filtersFilmsCorrectly() {
        val f1 = com.example.filmversefe.data.model.Film(
            id = "1", title = "Film 2024", synopsis = "", releaseDate = "2024-05-10"
        )
        val f2 = com.example.filmversefe.data.model.Film(
            id = "2", title = "Film 2015", synopsis = "", releaseDate = "2015-11-20"
        )
        val f3 = com.example.filmversefe.data.model.Film(
            id = "3", title = "Film 1999", synopsis = "", releaseDate = "1999-03-31"
        )

        val list = listOf(f1, f2, f3)

        val filtered2020s = com.example.filmversefe.ui.components.applyFilterAndSort(
            list,
            com.example.filmversefe.ui.components.FilterState(decade = "2020s")
        )
        assertEquals(listOf(f1), filtered2020s)

        val filtered2010s = com.example.filmversefe.ui.components.applyFilterAndSort(
            list,
            com.example.filmversefe.ui.components.FilterState(decade = "2010s")
        )
        assertEquals(listOf(f2), filtered2010s)

        val filtered1990s = com.example.filmversefe.ui.components.applyFilterAndSort(
            list,
            com.example.filmversefe.ui.components.FilterState(decade = "1990s")
        )
        assertEquals(listOf(f3), filtered1990s)
    }

    @Test
    fun filter_genre_includeAndExcludeWorks() {
        val f1 = com.example.filmversefe.data.model.Film(
            id = "1", title = "Action Drama", synopsis = "", releaseDate = "2024-01-01",
            genres = listOf("Action", "Drama")
        )
        val f2 = com.example.filmversefe.data.model.Film(
            id = "2", title = "Action Horror", synopsis = "", releaseDate = "2024-01-01",
            genres = listOf("Action", "Horror")
        )
        val f3 = com.example.filmversefe.data.model.Film(
            id = "3", title = "Pure Comedy", synopsis = "", releaseDate = "2024-01-01",
            genres = listOf("Comedy")
        )

        val list = listOf(f1, f2, f3)

        // Include Action, Exclude Horror -> Only f1
        val result = com.example.filmversefe.ui.components.applyFilterAndSort(
            list,
            com.example.filmversefe.ui.components.FilterState(
                genresIncluded = setOf("Action"),
                genresExcluded = setOf("Horror")
            )
        )
        assertEquals(listOf(f1), result)
    }

    @Test
    fun filter_country_filtersCorrectly() {
        val f1 = com.example.filmversefe.data.model.Film(
            id = "1", title = "US Film", synopsis = "", releaseDate = "2024-01-01",
            country = "United States"
        )
        val f2 = com.example.filmversefe.data.model.Film(
            id = "2", title = "Japan Film", synopsis = "", releaseDate = "2024-01-01",
            country = "Japan"
        )

        val list = listOf(f1, f2)

        val resUS = com.example.filmversefe.ui.components.applyFilterAndSort(
            list,
            com.example.filmversefe.ui.components.FilterState(country = "United States")
        )
        assertEquals(listOf(f1), resUS)

        val resJP = com.example.filmversefe.ui.components.applyFilterAndSort(
            list,
            com.example.filmversefe.ui.components.FilterState(country = "Japan")
        )
        assertEquals(listOf(f2), resJP)
    }

    @Test
    fun filter_sorting_worksCorrectly() {
        val f1 = com.example.filmversefe.data.model.Film(
            id = "1", title = "Zebra", synopsis = "", releaseDate = "2020-01-01",
            rating = 8.5f, userRating = 0f, duration = 120
        )
        val f2 = com.example.filmversefe.data.model.Film(
            id = "2", title = "Alpha", synopsis = "", releaseDate = "2024-01-01",
            rating = 6.0f, userRating = 4.5f, duration = 90
        )

        val list = listOf(f1, f2)

        // Film name -> Alpha, Zebra
        val sortName = com.example.filmversefe.ui.components.applyFilterAndSort(
            list,
            com.example.filmversefe.ui.components.FilterState(sortBy = "Film name")
        )
        assertEquals("Alpha", sortName[0].title)

        // Average rating highest -> Zebra (8.5), Alpha (6.0)
        val sortRating = com.example.filmversefe.ui.components.applyFilterAndSort(
            list,
            com.example.filmversefe.ui.components.FilterState(sortBy = "Highest first")
        )
        assertEquals("Zebra", sortRating[0].title)

        // Film length shortest -> Alpha (90), Zebra (120)
        val sortDuration = com.example.filmversefe.ui.components.applyFilterAndSort(
            list,
            com.example.filmversefe.ui.components.FilterState(sortBy = "Shortest first")
        )
        assertEquals("Alpha", sortDuration[0].title)
    }

    // ---------- K. SearchInputViewModel & Tabs Unit Tests ----------

    @Test
    fun searchInput_tabCountAndTitlesAreCorrect() {
        val tabs = com.example.filmversefe.ui.viewmodel.SearchInputTab.entries
        assertEquals(3, tabs.size)
        assertEquals("Films", tabs[0].title)
        assertEquals("Cast or Director", tabs[1].title)
        assertEquals("All", tabs[2].title)
    }

    @Test
    fun searchInput_queryLessThanTwoChars_doesNotSearch() {
        val viewModel = com.example.filmversefe.ui.viewmodel.SearchInputViewModel(repository())
        viewModel.updateSearchQuery("a")
        assertEquals("a", viewModel.searchQuery)
        assertTrue(viewModel.filmsResults.isEmpty())
        assertFalse(viewModel.isFilmsLoading)
    }

    @Test
    fun searchInput_tabSwitchingPreservesQuery() {
        val viewModel = com.example.filmversefe.ui.viewmodel.SearchInputViewModel(repository())
        viewModel.updateSearchQuery("batman")
        assertEquals(0, viewModel.selectedTabIndex)
        viewModel.selectTab(1)
        assertEquals(1, viewModel.selectedTabIndex)
        assertEquals("batman", viewModel.searchQuery)
    }
}
