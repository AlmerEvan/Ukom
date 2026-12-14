package com.example.filmversefe.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import com.example.filmversefe.ui.utils.ImageLoaderUtils
import com.example.filmversefe.ui.viewmodel.RelatedSimilarViewModel

/**
 * Screen untuk menampilkan daftar "Related Films" atau "Similar Films"
 * dalam grid poster 4 kolom tanpa ikon/rating di bawah poster.
 */
@Composable
fun RelatedSimilarFilmsScreen(
    title: String,
    filmId: String,
    isSimilar: Boolean,
    viewModel: RelatedSimilarViewModel,
    onBackClick: () -> Unit,
    onFilmClick: (Film) -> Unit
) {
    val films = viewModel.films
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage

    val context = LocalContext.current
    val userPrefs = remember { UserPreferences(context) }
    val screenKey = remember(filmId, isSimilar) {
        if (isSimilar) "similar_$filmId" else "related_$filmId"
    }
    val defaultSort = "Newest first"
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
    val filteredFilms = remember(films, filterState) {
        applyFilterAndSort(films, filterState, defaultSort)
    }

    LaunchedEffect(filterState) {
        gridState.scrollToItem(0)
    }

    LaunchedEffect(filmId, isSimilar) {
        if (isSimilar) {
            viewModel.loadSimilar(filmId)
        } else {
            viewModel.loadRelated(filmId)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        // ── 1. Top Bar bergaya Studio Location / WatchedScreen ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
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
                text = title,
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
                isLoading -> {
                    PosterGridSkeleton4Col(modifier = Modifier.fillMaxSize())
                }

                errorMessage != null -> {
                    FilmverseErrorState(
                        message = errorMessage,
                        onRetry = {
                            if (isSimilar) viewModel.loadSimilar(filmId)
                            else viewModel.loadRelated(filmId)
                        },
                        onBack = onBackClick
                    )
                }

                films.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Movie,
                            contentDescription = null,
                            tint = FilmverseOffWhite.copy(alpha = 0.25f),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (isSimilar) "No similar films yet" else "No related films yet",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Normal,
                                color = FilmverseLightGray.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center
                            )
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

                else -> {
                    // Grid 4 kolom TANPA ikon apa pun di bawah poster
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
                            FilmGridCardItem(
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
            supportsWhenAdded = false,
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
 * Item poster grid rasio 2:3 tanpa ikon di bawahnya
 */
@Composable
fun FilmGridCardItem(
    film: Film,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val imageModel = remember(film.posterUrl) {
        ImageLoaderUtils.getImageModel(context, film.posterUrl)
    }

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
                imageVector = Icons.Filled.Movie,
                contentDescription = null,
                tint = FilmverseOffWhite.copy(alpha = 0.25f),
                modifier = Modifier.size(24.dp)
            )

            if (imageModel != null) {
                AsyncImage(
                    model = imageModel,
                    contentDescription = film.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
