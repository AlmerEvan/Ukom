package com.example.filmversefe.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.filmversefe.R
import com.example.filmversefe.ui.theme.FilmVerseFeTheme
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import kotlinx.coroutines.delay

/**
 * Splash Screen untuk FILMVERSE
 *
 * Menampilkan:
 * - Logo PNG aplikasi di tengah layar
 * - Auto-navigate ke Home (bila sudah login) atau Login (bila belum login)
 *
 * @param isLoggedIn Status login saat ini, dipakai untuk menentukan tujuan navigasi
 * @param onNavigateToHome Callback bila pengguna sudah login
 * @param onNavigateToLogin Callback bila pengguna belum login
 */
@Composable
fun SplashScreen(
    isLoggedIn: Boolean = false,
    onNavigateToHome: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {}
) {
    LaunchedEffect(Unit) {
        delay(SPLASH_DURATION_MS)
        if (isLoggedIn) {
            onNavigateToHome()
        } else {
            onNavigateToLogin()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_splash),
            contentDescription = "FilmVerse Logo",
            modifier = Modifier.fillMaxWidth(0.35f)
        )
    }
}

/** Durasi splash screen (ms). */
private const val SPLASH_DURATION_MS = 1200L

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    FilmVerseFeTheme {
        SplashScreen()
    }
}
