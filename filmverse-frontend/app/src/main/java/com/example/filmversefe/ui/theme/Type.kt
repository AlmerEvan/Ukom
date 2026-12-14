package com.example.filmversefe.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Typography System untuk FILMVERSE
 * 
 * Dirancang untuk:
 * - Hierarki visual yang jelas
 * - Readability optimal
 * - Konsistensi di semua screen
 * - Terlihat premium & sinematik
 */
val FilmverseTypography = Typography(
    // ========== DISPLAY STYLES ==========
    /**
     * Display Large - Untuk title screen utama
     * Contoh: Judul halaman "EXPLORE", "SEARCH", "FAVORITES"
     * Font Size: 32sp | Weight: Bold
     */
    displayLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.sp,
        color = FilmverseOffWhite
    ),

    /**
     * Display Medium - Untuk headline penting
     * Contoh: Judul section "TRENDING NOW", "TOP RATED"
     * Font Size: 28sp | Weight: Bold
     */
    displayMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.sp,
        color = FilmverseOffWhite
    ),

    // ========== HEADLINE STYLES ==========
    /**
     * Headline Large - Judul halaman & section header
     * Contoh: "New Releases", "Popular Movies"
     * Font Size: 24sp | Weight: Bold
     */
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.sp,
        color = FilmverseOffWhite
    ),

    /**
     * Headline Medium - Subtitle halaman
     * Contoh: "Recommended For You"
     * Font Size: 20sp | Weight: Bold
     */
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp,
        color = FilmverseOffWhite
    ),

    /**
     * Headline Small - Minor heading
     * Contoh: Sub-section titles
     * Font Size: 18sp | Weight: Bold
     */
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.sp,
        color = FilmverseOffWhite
    ),

    // ========== TITLE STYLES ==========
    /**
     * Title Large - Judul film di card & detail page
     * Contoh: "The Dark Knight", "Inception"
     * Font Size: 22sp | Weight: Bold
     */
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp,
        color = FilmverseOffWhite
    ),

    /**
     * Title Medium - Judul sekunder
     * Contoh: Tab names, dialog title
     * Font Size: 16sp | Weight: Medium
     */
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp,
        color = FilmverseOffWhite
    ),

    /**
     * Title Small - Judul mini
     * Contoh: Card subtitle, list item title
     * Font Size: 14sp | Weight: Medium
     */
    titleSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
        color = FilmverseOffWhite
    ),

    // ========== BODY STYLES ==========
    /**
     * Body Large - Teks konten utama (sinopsis, deskripsi panjang)
     * Font Size: 16sp | Weight: Regular
     * Line Height: 24sp untuk readability optimal
     */
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp,
        color = FilmverseOffWhite
    ),

    /**
     * Body Medium - Teks konten standar
     * Contoh: Description, synopsis
     * Font Size: 14sp | Weight: Regular
     */
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp,
        color = FilmverseLightGray
    ),

    /**
     * Body Small - Teks sekunder, keterangan
     * Contoh: Additional info
     * Font Size: 12sp | Weight: Regular
     */
    bodySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp,
        color = FilmverseLightGray
    ),

    // ========== LABEL STYLES ==========
    /**
     * Label Large - Label penting (genre, rating label)
     * Font Size: 14sp | Weight: Medium
     * Contoh: "Action", "PG-13", "2024"
     */
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
        color = FilmverseLightGray
    ),

    /**
     * Label Medium - Label standar
     * Font Size: 12sp | Weight: Medium
     * Contoh: Tag, badge, button text
     */
    labelMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp,
        color = FilmverseLightGray
    ),

    /**
     * Label Small - Label mini
     * Font Size: 11sp | Weight: Medium
     * Contoh: Chip, small badge
     */
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp,
        color = FilmverseMutedGray
    )
)

// Alias untuk memudahkan penggunaan
val Typography = FilmverseTypography

val AppGoogleFontProvider = androidx.compose.ui.text.googlefonts.GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage   = "com.google.android.gms",
    certificates      = com.example.filmversefe.R.array.com_google_android_gms_fonts_certs
)

val PlusJakartaSans = FontFamily(
    androidx.compose.ui.text.googlefonts.Font(googleFont = androidx.compose.ui.text.googlefonts.GoogleFont("Plus Jakarta Sans"), fontProvider = AppGoogleFontProvider, weight = FontWeight.Light),
    androidx.compose.ui.text.googlefonts.Font(googleFont = androidx.compose.ui.text.googlefonts.GoogleFont("Plus Jakarta Sans"), fontProvider = AppGoogleFontProvider, weight = FontWeight.Normal),
    androidx.compose.ui.text.googlefonts.Font(googleFont = androidx.compose.ui.text.googlefonts.GoogleFont("Plus Jakarta Sans"), fontProvider = AppGoogleFontProvider, weight = FontWeight.Medium),
    androidx.compose.ui.text.googlefonts.Font(googleFont = androidx.compose.ui.text.googlefonts.GoogleFont("Plus Jakarta Sans"), fontProvider = AppGoogleFontProvider, weight = FontWeight.SemiBold),
    androidx.compose.ui.text.googlefonts.Font(googleFont = androidx.compose.ui.text.googlefonts.GoogleFont("Plus Jakarta Sans"), fontProvider = AppGoogleFontProvider, weight = FontWeight.Bold),
    androidx.compose.ui.text.googlefonts.Font(googleFont = androidx.compose.ui.text.googlefonts.GoogleFont("Plus Jakarta Sans"), fontProvider = AppGoogleFontProvider, weight = FontWeight.ExtraBold)
)

val InterFontFamily = FontFamily(
    androidx.compose.ui.text.googlefonts.Font(googleFont = androidx.compose.ui.text.googlefonts.GoogleFont("Inter"), fontProvider = AppGoogleFontProvider, weight = FontWeight.Normal),
    androidx.compose.ui.text.googlefonts.Font(googleFont = androidx.compose.ui.text.googlefonts.GoogleFont("Inter"), fontProvider = AppGoogleFontProvider, weight = FontWeight.Medium),
    androidx.compose.ui.text.googlefonts.Font(googleFont = androidx.compose.ui.text.googlefonts.GoogleFont("Inter"), fontProvider = AppGoogleFontProvider, weight = FontWeight.SemiBold),
    androidx.compose.ui.text.googlefonts.Font(googleFont = androidx.compose.ui.text.googlefonts.GoogleFont("Inter"), fontProvider = AppGoogleFontProvider, weight = FontWeight.Bold)
)