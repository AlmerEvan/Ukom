package com.example.filmversefe.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/**
 * Dark Color Scheme untuk FILMVERSE
 * 
 * Menggunakan palet warna sinematik:
 * - Primary: Midnight Black (background utama)
 * - Secondary: Dark Slate Gray (card background)
 * - Tertiary: Crimson Red (aksen)
 * 
 * Dark Mode adalah default karena:
 * - Sinematik seperti bioskop
 * - Poster film lebih hidup
 * - Lebih nyaman di mata
 */
private val FilmverseDarkColorScheme = darkColorScheme(
    primary = FilmverseMidnightBlack,
    onPrimary = FilmverseOffWhite,
    primaryContainer = FilmverseDarkSlateGray,
    onPrimaryContainer = FilmverseOffWhite,
    
    secondary = FilmverseDarkSlateGray,
    onSecondary = FilmverseOffWhite,
    secondaryContainer = FilmverseBorder,
    onSecondaryContainer = FilmverseLightGray,
    
    tertiary = FilmverseCrimsonRed,
    onTertiary = FilmverseOffWhite,
    tertiaryContainer = FilmverseCrimsonRed,
    onTertiaryContainer = FilmverseOffWhite,
    
    background = FilmverseMidnightBlack,
    onBackground = FilmverseOffWhite,
    
    surface = FilmverseDarkSlateGray,
    onSurface = FilmverseOffWhite,
    surfaceVariant = FilmverseBorder,
    onSurfaceVariant = FilmverseLightGray,
    
    error = FilmverseCrimsonRed,
    onError = FilmverseOffWhite,
    errorContainer = FilmverseCrimsonRed,
    onErrorContainer = FilmverseOffWhite,
    
    outline = FilmverseBorder,
    outlineVariant = FilmverseMutedGray,
    
    scrim = FilmverseOverlay
)

/**
 * Light Color Scheme (tidak digunakan untuk FILMVERSE, tapi tetap ada untuk fallback)
 */
private val FilmverseLightColorScheme = lightColorScheme(
    primary = FilmverseCrimsonRed,
    secondary = FilmverseDarkSlateGray,
    tertiary = FilmverseCrimsonRed
)

/**
 * FILMVERSE Theme
 * 
 * Selalu menggunakan dark mode karena:
 * - Design sinematik yang konsisten
 * - Poster film sebagai fokus utama
 * - Premium dark theme experience
 * 
 * @param darkTheme Diabaikan karena FILMVERSE hanya menggunakan dark theme
 * @param dynamicColor Tidak digunakan untuk konsistensi visual FILMVERSE
 * @param content Composable content yang akan di-render dengan theme ini
 */
@Composable
fun FilmVerseFeTheme(
    darkTheme: Boolean = true, // SELALU dark theme untuk FILMVERSE
    dynamicColor: Boolean = false, // Tidak gunakan dynamic color untuk konsistensi
    content: @Composable () -> Unit
) {
    // FILMVERSE hanya menggunakan dark color scheme
    val colorScheme = FilmverseDarkColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = FilmverseTypography,
        content = content
    )
}