package com.example.filmversefe.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import coil.compose.AsyncImage
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.theme.FilmverseSurfaceVariant
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.utils.ImageLoaderUtils

/** Lebar item "Top 10 Rated" (poster + ruang untuk angka ranking). */
private val TOP_RATED_ITEM_WIDTH = 224.dp

/** Lebar poster "Top 10 Rated" (rasio 2:3). */
private val TOP_RATED_POSTER_WIDTH = 132.dp

/** Tinggi poster "Top 10 Rated" (rasio 2:3 dari lebar 132dp). */
private val TOP_RATED_POSTER_HEIGHT = 198.dp

/**
 * SECTION 1: TOP 10 RATED
 * Layout: Horizontal scrollable list (10 film) dengan card yang sama seperti
 *         section "Trending Now"
 */
@Composable
fun TopRatedSection(
    films: List<Film>,
    onFilmClick: (Film) -> Unit,
    onFavoriteClick: (Film) -> Unit,
    onTrailerClick: (Film) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Section Header (tanpa tombol "See All")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    painter = androidx.compose.ui.res.painterResource(id = com.example.filmversefe.R.drawable.icons8_star_50),
                    contentDescription = "Top Rated",
                    tint = FilmverseCrimsonRed,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "Top 10 Rated",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = FilmverseOffWhite
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Horizontal scrollable list - 10 item: poster 2:3 + angka ranking
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            itemsIndexed(films.take(10)) { index, film ->
                TopRatedPosterItem(
                    rank = index + 1,
                    film = film,
                    onClick = { onFilmClick(film) }
                )
            }
        }
    }
}

/**
 * Item "Top 10 Rated": poster vertikal (2:3) dengan angka ranking besar di
 * sisi kiri-bawah, meniru gaya desain lama (Gambar 5) tetapi untuk list
 * horizontal.
 *
 * Angka ranking dibuat besar, abu-abu transparan, dan selalu terbaca penuh
 * (ruang kiri diberi cukup untuk dua digit).
 */
@Composable
private fun TopRatedPosterItem(
    rank: Int,
    film: Film,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(TOP_RATED_ITEM_WIDTH)
            .height(TOP_RATED_POSTER_HEIGHT)
    ) {
        // Angka ranking (kiri-bawah, abu-abu transparan)
        Text(
            text = rank.toString(),
            fontSize = 88.sp,
            lineHeight = 92.sp,
            fontWeight = FontWeight.Black,
            color = FilmverseOffWhite.copy(alpha = 0.18f),
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.align(Alignment.BottomStart)
        )

        // Poster 2:3 di sisi kanan
        Card(
            onClick = onClick,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .width(TOP_RATED_POSTER_WIDTH)
                .height(TOP_RATED_POSTER_HEIGHT),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, FilmverseLightGray.copy(alpha = 0.3f)),
            colors = CardDefaults.cardColors(containerColor = FilmverseSurfaceVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                // Placeholder saat poster gagal dimuat
                Icon(
                    imageVector = Icons.Default.Movie,
                    contentDescription = null,
                    tint = FilmverseOffWhite.copy(alpha = 0.25f),
                    modifier = Modifier.size(32.dp)
                )

                val context = LocalContext.current
                val imageModel = ImageLoaderUtils.getImageModel(context, film.posterUrl)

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
}

/**
 * SECTION 2: TRENDING NOW
 * Layout: Horizontal scrollable list with favorite button
 */
@Composable
fun TrendingSection(
    films: List<Film>,
    onFilmClick: (Film) -> Unit,
    onFavoriteClick: (Film) -> Unit,
    onTrailerClick: (Film) -> Unit,
    modifier: Modifier = Modifier
) {
    // State for current banner index
    var currentIndex by remember { mutableIntStateOf(0) }
    val listState = rememberLazyListState()
    val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()

    // Auto-slide effect - restarts whenever currentIndex changes
    LaunchedEffect(films.size) {
        while (films.isNotEmpty()) {
            kotlinx.coroutines.delay(5000) // 5 seconds
            currentIndex = (currentIndex + 1) % films.size
            listState.animateScrollToItem(currentIndex)
        }
    }

    // Sinkronkan index dengan posisi scroll (biar swipe manual & panah sinkron)
    LaunchedEffect(listState, films.size) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .collect { index ->
                if (films.isNotEmpty()) {
                    currentIndex = index.coerceIn(0, films.lastIndex)
                }
            }
    }
    
    Column(modifier = modifier.fillMaxWidth()) {
        // Section Header (without "See All")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    painter = androidx.compose.ui.res.painterResource(id = com.example.filmversefe.R.drawable.icons8_trending_24),
                    contentDescription = "Trending",
                    tint = FilmverseCrimsonRed,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "Trending Now",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = FilmverseOffWhite
                )
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))

        // Banner with navigation buttons
        Box(modifier = Modifier.fillMaxWidth()) {
            // Horizontal scrollable list - banner 16:9 (85% lebar layar)
            LazyRow(
                state = listState,
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp)
            ) {
                items(films) { film ->
                    TrendingFilmCard(
                        film = film,
                        onFilmClick = { onFilmClick(film) },
                        onWatchlistClick = { onFavoriteClick(film) },
                        onTrailerClick = { onTrailerClick(film) }
                    )
                }
            }
            
            // Previous Button (Left) - Inside banner
            if (films.size > 1) {
                IconButton(
                    onClick = {
                        currentIndex = if (currentIndex > 0) currentIndex - 1 else films.size - 1
                        coroutineScope.launch {
                            listState.animateScrollToItem(currentIndex)
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 24.dp)
                        .size(36.dp)
                        .background(
                            color = FilmverseMidnightBlack.copy(alpha = 0.45f),
                            shape = CircleShape
                        )
                ) {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(id = com.example.filmversefe.R.drawable.icons8_previous_50),
                        contentDescription = "Previous",
                        tint = FilmverseOffWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }
                
                // Next Button (Right) - Inside banner
                IconButton(
                    onClick = {
                        currentIndex = (currentIndex + 1) % films.size
                        coroutineScope.launch {
                            listState.animateScrollToItem(currentIndex)
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 24.dp)
                        .size(36.dp)
                        .background(
                            color = FilmverseMidnightBlack.copy(alpha = 0.45f),
                            shape = CircleShape
                        )
                ) {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(id = com.example.filmversefe.R.drawable.icons8_next_50),
                        contentDescription = "Next",
                        tint = FilmverseOffWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TrendingFilmCard(
    film: Film,
    onFilmClick: () -> Unit,
    onWatchlistClick: () -> Unit,
    onTrailerClick: () -> Unit
) {
    Card(
        onClick = onFilmClick,
        modifier = Modifier
            .fillMaxWidth(0.85f)
            .aspectRatio(16f / 9f),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            val context = LocalContext.current
            val imageModel = ImageLoaderUtils.getImageModel(context, film.backdropUrl)
            
            AsyncImage(
                model = imageModel,
                contentDescription = film.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Gradient tipis di bawah supaya teks pada poster tetap terbaca
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Transparent,
                                FilmverseMidnightBlack.copy(alpha = 0.55f)
                            )
                        )
                    )
            )
        }
    }
}


