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
import com.example.filmversefe.ui.screens.ProfileScreen
import com.example.filmversefe.ui.theme.FilmVerseFeTheme
import com.example.filmversefe.ui.viewmodel.DetailViewModel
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
        composeTestRule.onNodeWithText("Coba Lagi").assertIsDisplayed()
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
}
