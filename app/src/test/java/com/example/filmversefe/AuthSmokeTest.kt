package com.example.filmversefe

import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.filmversefe.data.repository.FakeAuthRepository
import com.example.filmversefe.ui.navigation.FilmVerseNavHost
import com.example.filmversefe.ui.screens.LoginScreen
import com.example.filmversefe.ui.screens.OtpVerificationScreen
import com.example.filmversefe.ui.screens.SplashScreen
import com.example.filmversefe.ui.theme.FilmVerseFeTheme
import com.example.filmversefe.ui.viewmodel.AuthViewModel
import java.time.Duration
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * Smoke test runtime untuk alur autentikasi FILMVERSE.
 *
 * Dijalankan di JVM dengan Robolectric sehingga composable benar-benar
 * dirender - error runtime (resource hilang, crash saat compose, dsb.)
 * akan membuat test gagal.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class AuthSmokeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun newAuthViewModel(): AuthViewModel {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        return AuthViewModel(FakeAuthRepository(context))
    }

    /**
     * Memajukan waktu pada main looper Robolectric.
     *
     * Repository dummy memakai `delay(1 detik)` untuk mensimulasikan jaringan,
     * dan delay tersebut berjalan di Dispatchers.Main (main looper), bukan di
     * clock Compose - jadi harus dimajukan secara eksplisit.
     */
    private fun advanceMainLooper(millis: Long) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(millis))
    }

    @Test
    fun splashScreen_rendersFilmVerseLogo() {
        composeTestRule.setContent {
            FilmVerseFeTheme {
                SplashScreen(isLoggedIn = false)
            }
        }

        composeTestRule.onNodeWithText("FilmVerse").assertIsDisplayed()
    }

    @Test
    fun loginScreen_loginWithEmail_createsSession_withoutOtp() {
        val viewModel = newAuthViewModel()

        composeTestRule.setContent {
            FilmVerseFeTheme {
                LoginScreen(
                    viewModel = viewModel,
                    onRegisterClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Selamat datang kembali").assertIsDisplayed()
        composeTestRule.onNode(hasSetTextAction()).performTextInput("ahmad@filmverse.id")
        composeTestRule.onNodeWithText("Masuk").performClick()

        // Delay jaringan dummy (1 detik) dimajukan pada main looper
        advanceMainLooper(2_000)

        assertTrue(viewModel.signedIn)
    }

    @Test
    fun loginScreen_invalidEmail_showsError() {
        val viewModel = newAuthViewModel()

        composeTestRule.setContent {
            FilmVerseFeTheme {
                LoginScreen(
                    viewModel = viewModel,
                    onRegisterClick = {}
                )
            }
        }

        composeTestRule.onNode(hasSetTextAction()).performTextInput("bukan-email")
        composeTestRule.onNodeWithText("Masuk").performClick()

        composeTestRule.onNodeWithText("Format email tidak valid").assertIsDisplayed()
    }

    @Test
    fun otpScreen_validCode_createsSession() {
        val viewModel = newAuthViewModel()

        composeTestRule.setContent {
            FilmVerseFeTheme {
                OtpVerificationScreen(
                    viewModel = viewModel,
                    email = "ahmad@filmverse.id",
                    name = "Ahmad Fauzi"
                )
            }
        }

        composeTestRule.onNodeWithText("Kode dikirim ke ahmad@filmverse.id").assertIsDisplayed()
        composeTestRule.onNode(hasSetTextAction()).performTextInput("123456")
        composeTestRule.onNodeWithText("Verifikasi").performClick()

        advanceMainLooper(2_000)

        assertTrue(viewModel.signedIn)
    }

    @Test
    fun otpScreen_wrongCode_showsError() {
        val viewModel = newAuthViewModel()

        composeTestRule.setContent {
            FilmVerseFeTheme {
                OtpVerificationScreen(
                    viewModel = viewModel,
                    email = "ahmad@filmverse.id",
                    name = "Ahmad Fauzi"
                )
            }
        }

        composeTestRule.onNode(hasSetTextAction()).performTextInput("111111")
        composeTestRule.onNodeWithText("Verifikasi").performClick()

        advanceMainLooper(2_000)

        composeTestRule.onNodeWithText("Kode OTP salah. Silakan coba lagi.").assertIsDisplayed()
    }

    @Test
    fun app_startsAndRedirectsToLoginWhenNotLoggedIn() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()

        composeTestRule.setContent {
            FilmVerseFeTheme {
                FilmVerseNavHost(context = context)
            }
        }

        // Splash tampil dulu, lalu dialihkan ke halaman Login
        composeTestRule.waitUntil(timeoutMillis = 15_000) {
            composeTestRule.onAllNodesWithText("Selamat datang kembali").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("Selamat datang kembali").assertIsDisplayed()
    }
}
