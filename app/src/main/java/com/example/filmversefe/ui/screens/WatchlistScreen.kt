package com.example.filmversefe.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.filmversefe.data.local.UserPreferences
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.ui.components.FilmverseErrorState
import com.example.filmversefe.ui.components.FilterComponent
import com.example.filmversefe.ui.components.FilterEmptyState
import com.example.filmversefe.ui.components.FilterState
import com.example.filmversefe.ui.components.FilterStateSaver
import com.example.filmversefe.ui.components.FilterTopBarButton
import com.example.filmversefe.ui.components.PosterGridCard
import com.example.filmversefe.ui.components.PosterGridSkeleton4Col
import com.example.filmversefe.ui.components.applyFilterAndSort
import com.example.filmversefe.ui.theme.FilmverseBorder
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.viewmodel.WatchlistViewModel

/**
 * Watchlist Screen (Clean Architecture)
 *
 * Menampilkan:
 * - List film dalam watchlist pengguna
 * - Remove from watchlist action
 * - Empty state
 * - Loading and error states
 *
 * Design System:
 * - Background: Black (FilmverseMidnightBlack)
 * - Cards: Dark Gray (FilmverseDarkSlateGray)
 * - Accent: Red (FilmverseCrimsonRed)
 * - Text: White (FilmverseOffWhite)
 *
 * @param viewModel WatchlistViewModel instance
 * @param onFilmClick Callback when film is clicked
 */
@Composable
fun WatchlistScreen(
    viewModel: WatchlistViewModel,
    userId: String? = null,
    userName: String? = null,
    onBackClick: (() -> Unit)? = null,
    onFilmClick: (Film) -> Unit = {}
) {
    val watchlistFilms = viewModel.watchlistFilms
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage

    val context = LocalContext.current
    val userPrefs = remember { UserPreferences(context) }
    val currentUserId = remember { userPrefs.userId }
    val isCurrentUser = userId == null || (currentUserId != null && userId == currentUserId)

    val screenKey = remember(userId) { "watchlist_${userId ?: "me"}" }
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
    val filteredFilms = remember(watchlistFilms, filterState) {
        applyFilterAndSort(watchlistFilms, filterState, defaultSort)
    }

    LaunchedEffect(filterState) {
        gridState.scrollToItem(0)
    }

    // Load watchlist saat screen muncul
    LaunchedEffect(userId) {
        viewModel.loadWatchlist(userId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        if (isCurrentUser) {
            // Header persis seperti SettingScreen (dinaikkan ke atas) + tombol filter sejajar di pojok kanan
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 56.dp, bottom = 24.dp, start = 32.dp, end = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Watchlist",
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    color = FilmverseOffWhite,
                    letterSpacing = (-1).sp
                )

                FilterTopBarButton(
                    hasActiveFilter = filterState.isActive(defaultSort),
                    onClick = { isFilterOpen = true },
                    iconSize = 20.dp
                )
            }
        } else {
            // Top Bar untuk profil user lain (dengan back button)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = { onBackClick?.invoke() },
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = FilmverseOffWhite
                    )
                }

                Text(
                    text = if (!userName.isNullOrBlank()) "$userName Watchlist" else "Watchlist",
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
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when {
                // Loading State
                isLoading -> {
                    PosterGridSkeleton4Col(modifier = Modifier.fillMaxSize())
                }

                // Error State
                errorMessage != null -> {
                    FilmverseErrorState(
                        message = "Unable to load your watchlist. Please try again.",
                        onRetry = { viewModel.retryLoad() }
                    )
                }

                // Empty State
                watchlistFilms.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {}
                }

                filteredFilms.isEmpty() -> {
                    FilterEmptyState(
                        onResetFilter = {
                            filterState = FilterState(sortBy = defaultSort)
                        }
                    )
                }

                // Success State - Minimal Poster Grid (4 kolom per baris)
                else -> {
                    LazyVerticalGrid(
                        state = gridState,
                        columns = GridCells.Fixed(4),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = filteredFilms,
                            key = { it.id }
                        ) { film ->
                            PosterGridCard(
                                title = film.title,
                                posterUrl = film.posterUrl,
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
