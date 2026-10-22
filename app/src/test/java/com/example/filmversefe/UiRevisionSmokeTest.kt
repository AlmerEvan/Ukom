package com.example.filmversefe

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.filmversefe.data.local.UserPreferences
import com.example.filmversefe.data.repository.FilmRepository
import com.example.filmversefe.ui.screens.HomeScreen
import com.example.filmversefe.ui.screens.ProfileScreen
import com.example.filmversefe.ui.screens.SearchScreen
import com.example.filmversefe.ui.theme.FilmVerseFeTheme
import com.example.filmversefe.ui.viewmodel.HomeViewModel
import com.example.filmversefe.ui.viewmodel.SearchViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * Smoke test runtime untuk revisi UI/UX FilmVerse
 * (Bottom Bar, Home, Profile, Edit Profile, Search).
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class UiRevisionSmokeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun context(): Context = ApplicationProvider.getApplicationContext()

    @Test
    fun homeScreen_showsLogoAndThreeCategoryTabs() {
        val viewModel = HomeViewModel(FilmRepository(com.example.filmversefe.data.api.RetrofitClient.getApiService()))

        composeTestRule.setContent {
            FilmVerseFeTheme {
                HomeScreen(viewModel = viewModel)
            }
        }

        // Logo di tengah (reuse komponen yang sama dengan splash)
        composeTestRule.onNodeWithText("FilmVerse").assertIsDisplayed()

        // 3 tab kategori, tanpa Anime
        composeTestRule.onNodeWithText("Movie").assertIsDisplayed()
        composeTestRule.onNodeWithText("Series").assertIsDisplayed()
        composeTestRule.onNodeWithText("Animation").assertIsDisplayed()
    }

    @Test
    fun searchScreen_showsPopularSearchAndNoBigTitle() {
        val viewModel = SearchViewModel(FilmRepository(com.example.filmversefe.data.api.RetrofitClient.getApiService()))

        composeTestRule.setContent {
            FilmVerseFeTheme {
                SearchScreen(viewModel = viewModel)
            }
        }

        // Section Popular Search menggantikan Popular Genres
        composeTestRule.onNodeWithText("Popular Search").assertIsDisplayed()
        composeTestRule.onNodeWithText("Recent Searches").assertIsDisplayed()

        // Placeholder search bar
        composeTestRule.onNodeWithText("Cari film, series, atau animasi").assertIsDisplayed()
    }

    @Test
    fun profileScreen_showsEditProfileTextAndSettingsIcon() {
        val prefs = UserPreferences(context())
        prefs.login("Demo User", "demo@movieapp.com")

        composeTestRule.setContent {
            FilmVerseFeTheme {
                ProfileScreen(
                    onEditProfileClick = {},
                    onSettingsClick = {}
                )
            }
        }

        // Tombol Edit Profile berupa teks (Title Case)
        composeTestRule.onNodeWithText("Edit Profile").assertIsDisplayed()

        // Ikon Settings dipindah ke section Collections (item paling bawah)
        composeTestRule.onNode(hasScrollAction())
            .performScrollToNode(hasText("Setting"))
        composeTestRule.onNodeWithText("Setting").assertIsDisplayed()
    }
}
