package com.example.filmversefe.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import com.example.filmversefe.ui.components.PosterGridSkeleton4Col
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.filmversefe.data.local.UserPreferences
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.ui.components.FilmverseErrorState
import com.example.filmversefe.ui.components.FilterComponent
import com.example.filmversefe.ui.components.FilterEmptyState
import com.example.filmversefe.ui.components.FilterState
import com.example.filmversefe.ui.components.FilterStateSaver
import com.example.filmversefe.ui.components.FilterTopBarButton
import com.example.filmversefe.ui.components.applyFilterAndSort
import com.example.filmversefe.ui.theme.FilmverseBorder
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseDarkSlateGray
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.components.SmartPoster
import com.example.filmversefe.ui.utils.ImageLoaderUtils
import com.example.filmversefe.ui.viewmodel.WatchedViewModel

/**
 * Watched Screen
 *
 * Menampilkan daftar film yang sudah ditandai "Watched" oleh pengguna.
 * Top bar bergaya Studio Location dengan judul nama user yang login.
 * Grid 4 kolom dengan rating bintang di bawah setiap poster.
 */
@Composable
fun WatchedScreen(
    viewModel: WatchedViewModel,
    userId: String? = null,
    userName: String? = null,
    onBackClick: () -> Unit,
    onFilmClick: (Film) -> Unit = {}
) {
    val context = LocalContext.current
    val userPrefs = remember { UserPreferences(context) }
    val displayName = if (!userName.isNullOrBlank()) "$userName Watched" else (userPrefs.username?.ifBlank { "Watched" } ?: "Watched")

    val watchedFilms = viewModel.watchedFilms
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage
    val isDataForTargetUser = viewModel.currentLoadedUserId == (userId ?: "")

    val screenKey = remember(userId) { "watched_${userId ?: "me"}" }
    val defaultSort = "When added"
    val initialSort = remember(screenKey) {
        if (userPrefs.isRememberSortEnabled(screenKey)) {
            userPrefs.getSavedSortOption(screenKey) ?: defaultSort
        } else {
            defaultSort
        }
    }

    var filterState by rememberSaveable(screenKey, stateSaver = FilterStateSaver) {
        mutableStateOf(FilterState(sortBy = initialSort))
    }
    var isFilterOpen by remember { mutableStateOf(false) }

    val gridState = rememberLazyGridState()
    val filteredFilms = remember(watchedFilms, filterState) {
        applyFilterAndSort(watchedFilms, filterState, defaultSort)
    }

    LaunchedEffect(filterState) {
        gridState.scrollToItem(0)
    }

    // Ambil data terbaru saat screen dibuka
    LaunchedEffect(userId) {
        viewModel.loadWatched(userId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        // ── 1. Top Bar: sama persis seperti Studio Location (CinemaPickerScreen) ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = FilmverseOffWhite
                )
            }

            Text(
                text = displayName,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 0.2.sp,
                    color = FilmverseLightGray,
                    textAlign = TextAlign.Center
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 48.dp)
            )

            FilterTopBarButton(
                hasActiveFilter = filterState.isActive(defaultSort),
                onClick = { isFilterOpen = true },
                modifier = Modifier.align(Alignment.CenterEnd)
            )
        }

        HorizontalDivider(
            color = FilmverseBorder.copy(alpha = 0.5f),
            thickness = 0.5.dp
        )

        // ── 2. Konten Utama ──
        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            when {
                // Loading State (atau data belum untuk target user ini)
                isLoading || !isDataForTargetUser -> {
                    PosterGridSkeleton4Col(modifier = Modifier.fillMaxSize())
                }

                // Error State
                errorMessage != null -> {
                    FilmverseErrorState(
                        message = errorMessage,
                        onRetry = { viewModel.retryLoad() },
                        onBack = onBackClick
                    )
                }

                // Empty State
                watchedFilms.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RemoveRedEye,
                            contentDescription = null,
                            tint = FilmverseOffWhite.copy(alpha = 0.25f),
                            modifier = Modifier.size(56.dp)
                        )
                    }
                }

                filteredFilms.isEmpty() -> {
                    FilterEmptyState(
                        onResetFilter = {
                            filterState = FilterState(sortBy = defaultSort)
                        }
                    )
                }

                // Success State - Grid 4 Kolom
                else -> {
                    LazyVerticalGrid(
                        state = gridState,
                        columns = GridCells.Fixed(4),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = filteredFilms,
                            key = { it.id }
                        ) { film ->
                            WatchedFilmItem(
                                film = film,
                                onClick = { onFilmClick(film) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (isFilterOpen) {
        FilterComponent(
            filterState = filterState,
            screenKey = screenKey,
            defaultSort = defaultSort,
            supportsWhenAdded = true,
            supportsUserRating = true,
            onDismiss = { isFilterOpen = false },
            onApply = { newState ->
                filterState = newState
                isFilterOpen = false
            }
        )
    }
}

/**
 * Item poster 4 kolom dengan baris bintang rating di bawahnya
 */
@Composable
private fun WatchedFilmItem(
    film: Film,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val imageModel = remember(film.posterUrl) {
        ImageLoaderUtils.getImageModel(context, film.posterUrl)
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(1.dp, FilmverseBorder.copy(alpha = 0.85f)),
            colors = CardDefaults.cardColors(containerColor = FilmverseDarkSlateGray),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2f / 3f)
                    .background(FilmverseDarkSlateGray),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Movie,
                    contentDescription = null,
                    tint = FilmverseOffWhite.copy(alpha = 0.25f),
                    modifier = Modifier.size(24.dp)
                )

                if (imageModel != null) {
                    SmartPoster(
                        posterUrl = film.posterUrl,
                        contentDescription = film.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // Bintang rating di bawah poster
        WatchedStarRating(rating = film.userRating)
    }
}

/**
 * Deretan ikon bintang sesuai rating yang diberikan pengguna.
 * Tanpa ikon hati, ukuran proporsional untuk 4 kolom.
 */
@Composable
fun WatchedStarRating(
    rating: Float,
    modifier: Modifier = Modifier,
    starSize: androidx.compose.ui.unit.Dp = 10.5.dp,
    topPadding: androidx.compose.ui.unit.Dp = 4.dp,
    startPadding: androidx.compose.ui.unit.Dp = 2.dp
) {
    if (rating <= 0f) return

    Row(
        modifier = modifier.padding(top = topPadding, start = startPadding),
        horizontalArrangement = Arrangement.spacedBy(1.5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val fullStars = rating.toInt()
        val hasHalfStar = (rating - fullStars) >= 0.5f

        for (i in 1..fullStars) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = Color(0xFF8FA3B8),
                modifier = Modifier.size(starSize)
            )
        }

        if (hasHalfStar) {
            Box(
                modifier = Modifier
                    .size(starSize)
                    .drawWithContent {
                        clipRect(right = size.width * 0.5f) {
                            this@drawWithContent.drawContent()
                        }
                    }
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = Color(0xFF8FA3B8),
                    modifier = Modifier.size(starSize)
                )
            }
        }
    }
}
