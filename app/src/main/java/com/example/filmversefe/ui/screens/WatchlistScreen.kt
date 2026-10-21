package com.example.filmversefe.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.ui.components.PosterGridCard
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseDarkSlateGray
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.viewmodel.WatchlistViewModel

/**
 * Watchlist Screen (Tonton Nanti)
 *
 * Displays films saved to watch later
 * SEPARATE from Favorite functionality
 *
 * Features:
 * - Grid layout of saved films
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
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WatchlistScreen(
    viewModel: WatchlistViewModel,
    onFilmClick: (Film) -> Unit = {}
) {
    val watchlistFilms = viewModel.watchlistFilms
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = FilmverseMidnightBlack,
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = "Watchlist",
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Bold,
                        fontSize = 34.sp,
                        color = FilmverseOffWhite,
                        letterSpacing = (-1).sp,
                        modifier = Modifier.padding(start = 16.dp)
                    )
                },
                expandedHeight = 124.dp,
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = FilmverseMidnightBlack,
                    scrolledContainerColor = FilmverseMidnightBlack
                ),
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                // Loading State
                isLoading -> {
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
                            text = "Loading watchlist...",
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
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                        Button(
                            onClick = { viewModel.retryLoad() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FilmverseCrimsonRed
                            )
                        ) {
                            Text("Try Again")
                        }
                    }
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

                // Success State - Minimal Poster Grid
                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = watchlistFilms,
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
}


