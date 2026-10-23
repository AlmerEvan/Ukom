package com.example.filmversefe.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.compose.ui.unit.sp
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.ui.components.FilmVerseLogo
import com.example.filmversefe.ui.components.TabIndicator
import com.example.filmversefe.ui.components.TopRatedSection
import com.example.filmversefe.ui.components.TrendingSection
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.viewmodel.HomeViewModel

/**
 * Tab kategori pada top bar Home.
 *
 * Konten "anime" sudah digabung ke kategori "Animation" (lihat
 * [com.example.filmversefe.data.repository.DummyFilmRepository]).
 */
private val HomeCategoryTabs = listOf(
    "Movie" to HomeViewModel.CATEGORY_MOVIE,
    "Series" to HomeViewModel.CATEGORY_SERIES,
    "Animation" to HomeViewModel.CATEGORY_ANIMATION
)

/**
 * Home Screen dengan Top Bar Baru
 *
 * Features:
 * - Top bar: logo FILMVERSE di tengah + 3 tab kategori (Movie, Series, Animation)
 * - Tab aktif ditandai dengan teks terang + garis indikator di bawah teks
 * - Setiap kategori memiliki 2 section:
 *   1. Trending Now - Horizontal cards
 *   2. Top 10 Rated - Horizontal scrollable cards
 * - Section tanpa konten pada kategori terpilih otomatis disembunyikan
 *
 * Design System:
 * - Background: FilmverseMidnightBlack
 * - Accent: FilmverseCrimsonRed
 * - Text: FilmverseOffWhite / FilmverseLightGray
 *
 * @param viewModel HomeViewModel instance
 * @param onFilmClick Callback when film is clicked
 * @param onFavoriteClick Callback when favorite button is clicked
 */
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onFilmClick: (Film) -> Unit = {},
    onFavoriteClick: (Film) -> Unit = {}
) {
    val films = viewModel.films
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage
    val selectedCategory = viewModel.selectedCategory
    val isSwitchingCategory = viewModel.isSwitchingCategory

    // Load films on first render
    LaunchedEffect(Unit) {
        if (films.isEmpty() && !isLoading && errorMessage == null) {
            viewModel.loadFilms()
        }
    }

    // Filter films by selected category - derived state will recompose when films or selectedCategory changes
    val filteredFilms = remember(films, selectedCategory) {
        films.filter { it.category == selectedCategory }
    }

    // Trailer handler
    val context = LocalContext.current
    val onTrailerClick: (Film) -> Unit = { film ->
        film.trailerUrl?.let { url ->
            val intent = Intent(Intent.ACTION_VIEW, url.toUri())
            context.startActivity(intent)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        // ========== TOP BAR: LOGO + TAB KATEGORI ==========
        HomeTopBar(
            selectedCategory = selectedCategory,
            onCategorySelected = { viewModel.selectCategory(it) }
        )

        // ========== MAIN CONTENT ==========
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                // Loading State (including saat berpindah tab kategori)
                isLoading || isSwitchingCategory -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            color = FilmverseCrimsonRed,
                            modifier = Modifier.size(50.dp)
                        )
                        Text(
                            text = "Loading content...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = FilmverseLightGray,
                            modifier = Modifier.padding(top = 16.dp)
                        )
                    }
                }

                // Error State
                errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "⚠️",
                            style = MaterialTheme.typography.displayLarge
                        )
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = FilmverseLightGray,
                            modifier = Modifier.padding(top = 16.dp)
                        )
                    }
                }

                // Empty State
                filteredFilms.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "🎬",
                            style = MaterialTheme.typography.displayLarge
                        )
                        Text(
                            text = "No content found",
                            style = MaterialTheme.typography.titleMedium,
                            color = FilmverseLightGray,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                }

                // Success State
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        // ========== SECTION 1: TRENDING NOW ==========
                        // Layout: Horizontal list with poster, title, rating, favorite button
                        val trendingFilms = filteredFilms
                            .filter { it.isTrending }
                            .take(10)

                        // If no trending films, show recent films from this category
                        val displayTrending = if (trendingFilms.isEmpty()) {
                            filteredFilms
                                .sortedByDescending { it.voteCount }
                                .take(10)
                        } else {
                            trendingFilms
                        }

                        if (displayTrending.isNotEmpty()) {
                            TrendingSection(
                                films = displayTrending,
                                onFilmClick = onFilmClick,
                                onFavoriteClick = onFavoriteClick,
                                onTrailerClick = onTrailerClick,
                                modifier = Modifier.padding(vertical = 16.dp)
                            )
                        }

                        // ========== SECTION 2: TOP 10 RATED ==========
                        // Layout: Horizontal scroll, card sama seperti Trending Now
                        val topRatedFilms = filteredFilms
                            .filter { it.isTopRated }
                            .sortedByDescending { it.rating }

                        // If no top rated films, show highest rated from this category
                        val displayTopRated = if (topRatedFilms.isEmpty()) {
                            filteredFilms
                                .sortedByDescending { it.rating }
                                .take(10)
                        } else {
                            topRatedFilms
                        }

                        if (displayTopRated.isNotEmpty()) {
                            TopRatedSection(
                                films = displayTopRated,
                                onFilmClick = onFilmClick,
                                onFavoriteClick = onFavoriteClick,
                                onTrailerClick = onTrailerClick,
                                modifier = Modifier.padding(vertical = 16.dp)
                            )
                        }

                        // Bottom padding for scrolling
                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }
        }
    }
}

/**
 * Top Bar Home
 *
 * - Baris atas: logo FILMVERSE di tengah (komponen yang sama dengan splash screen)
 * - Baris bawah: 3 tab kategori dengan indikator garis pada tab aktif
 */
@Composable
private fun HomeTopBar(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(FilmverseMidnightBlack)
            .statusBarsPadding()
    ) {
        // Logo FILMVERSE di tengah
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            FilmVerseLogo(fontSize = 30.sp)
        }

        // Tab kategori
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            HomeCategoryTabs.forEach { (label, key) ->
                CategoryTab(
                    label = label,
                    selected = key == selectedCategory,
                    onClick = { onCategorySelected(key) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * Tab kategori dengan indikator garis bawah pada tab aktif.
 */
@Composable
private fun CategoryTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(top = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 15.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) FilmverseOffWhite else FilmverseLightGray,
            maxLines = 1
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Indikator garis bawah - gaya sama dengan tab Movie Detail (Gambar 3)
        TabIndicator(
            selected = selected,
            width = 28.dp,
            height = 2.dp
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}
