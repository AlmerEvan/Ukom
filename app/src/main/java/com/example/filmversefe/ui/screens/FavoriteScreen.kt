package com.example.filmversefe.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.fillMaxWidth
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.ui.components.PosterGridCard
import com.example.filmversefe.ui.theme.FilmverseDarkSlateGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.viewmodel.FavoriteViewModel

/**
 * Favorite Screen dengan MVVM Pattern
 *
 * Menampilkan:
 * - Loading state (CircularProgressIndicator)
 * - Error state with retry button
 * - List of favorited films
 * - Empty state if no favorites
 *
 * @param viewModel FavoriteViewModel to manage favorites state
 * @param onFilmClick Callback saat film card diklik
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoriteScreen(
    viewModel: FavoriteViewModel,
    onFilmClick: (Film) -> Unit = {}
) {
    val favoriteFilms = viewModel.favoriteFilms
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage

    // Load favorites saat screen pertama kali muncul
    LaunchedEffect(Unit) {
        if (favoriteFilms.isEmpty() && !isLoading && errorMessage == null) {
            viewModel.loadFavorites()
        }
    }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            .background(FilmverseMidnightBlack),
        containerColor = FilmverseMidnightBlack,
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = "Favorites",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(FilmverseMidnightBlack)
        ) {
            // Loading State
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = FilmverseCrimsonRed,
                        modifier = Modifier.size(50.dp)
                    )
                }
            }
            // Error State
            else if (errorMessage != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Error",
                            tint = FilmverseCrimsonRed,
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = { viewModel.retryLoadFavorites() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FilmverseCrimsonRed
                            )
                        ) {
                            Text("Try Again", color = Color.White)
                        }
                    }
                }
            }
            // Empty State
            else if (favoriteFilms.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {}
            }
            // Success State - Favorite Grid
            else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = favoriteFilms,
                        key = { film -> "fav_${film.id}" }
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