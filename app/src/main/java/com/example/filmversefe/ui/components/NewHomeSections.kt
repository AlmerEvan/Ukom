package com.example.filmversefe.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

/** Lebar poster "Top 10 Rated" (rasio 2:3). */
private val TOP_RATED_POSTER_WIDTH = 115.dp

/** Tinggi poster "Top 10 Rated" (rasio 2:3 dari lebar 115dp). */
private val TOP_RATED_POSTER_HEIGHT = 173.dp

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
            horizontalArrangement = Arrangement.spacedBy(16.dp),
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
 * Item "Top 10 Rated": poster vertikal (2:3) dengan angka ranking besar
 * berada DI BALIK poster (z-order lebih rendah), sehingga hanya sekitar
 * setengah bagian angka yang terlihat di sebelah kiri poster (sesuai Gambar 2).
 *
 * Angka ranking: ±100-120sp, bold, abu-abu transparan (~30% opacity), rata tengah vertikal.
 * Poster: sudut membulat 8dp, border tipis.
 * Angka 10 (dua digit) tetap proporsional dan tidak terpotong.
 */
@Composable
private fun TopRatedPosterItem(
    rank: Int,
    film: Film,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val numberProtrusion = if (rank >= 10) 48.dp else 28.dp
    val itemWidth = TOP_RATED_POSTER_WIDTH + numberProtrusion

    Box(
        modifier = modifier
            .width(itemWidth)
            .height(TOP_RATED_POSTER_HEIGHT)
    ) {
        // 1. Layer bawah (z-order rendah): Angka urutan besar di balik poster
        Text(
            text = rank.toString(),
            fontSize = 110.sp,
            lineHeight = 110.sp,
            fontWeight = FontWeight.Bold,
            color = FilmverseLightGray.copy(alpha = 0.30f),
            maxLines = 1,
            softWrap = false,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = (-4).dp)
        )

        // 2. Layer atas (z-order lebih tinggi): Poster film menutupi bagian kanan angka
        Card(
            onClick = onClick,
            modifier = Modifier
                .align(Alignment.CenterEnd)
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
 * Layout: Carousel banner otomatis dengan rasio 16:9, lebar layar dikurangi
 * padding horizontal (±16dp), sudut membulat (±12dp), gambar proporsional (Crop),
 * serta tombol geser manual panah overlay di dalam banner.
 */
@Composable
fun TrendingSection(
    films: List<Film>,
    onFilmClick: (Film) -> Unit,
    onFavoriteClick: (Film) -> Unit,
    onTrailerClick: (Film) -> Unit,
    modifier: Modifier = Modifier
) {
    if (films.isEmpty()) return

    // Looping mulus virtual jika film > 1
    val isLooping = films.size > 1
    val virtualCount = if (isLooping) 10_000 else 1
    val initialPage = if (isLooping) (10_000 / 2) - ((10_000 / 2) % films.size) else 0
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { virtualCount })
    var autoSlideKey by remember { mutableIntStateOf(0) }
    val coroutineScope = rememberCoroutineScope()

    // Auto-slide effect (5 detik) - geser horizontal ke kanan dengan looping mulus
    // Timer otomatis reset saat user swipe manual (pagerState.currentPage berubah) atau klik panah
    LaunchedEffect(films.size, pagerState.currentPage, autoSlideKey) {
        if (!isLooping) return@LaunchedEffect
        kotlinx.coroutines.delay(5000)
        if (!pagerState.isScrollInProgress) {
            pagerState.animateScrollToPage(
                page = pagerState.currentPage + 1,
                animationSpec = tween(
                    durationMillis = 500,
                    easing = FastOutSlowInEasing
                )
            )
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

        // Banner with navigation buttons overlay: fillMaxWidth minus ±16dp padding
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            // Horizontal Pager - geseran penuh antar gambar tanpa crossfade
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
            ) { page ->
                val filmIndex = page % films.size
                val film = films[filmIndex]
                TrendingFilmCard(
                    film = film,
                    onFilmClick = { onFilmClick(film) },
                    onWatchlistClick = { onFavoriteClick(film) },
                    onTrailerClick = { onTrailerClick(film) },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Previous Button (Left) - Inside banner overlay
            if (films.size > 1) {
                IconButton(
                    onClick = {
                        if (pagerState.currentPage > 0) {
                            autoSlideKey++
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(
                                    page = pagerState.currentPage - 1,
                                    animationSpec = tween(
                                        durationMillis = 500,
                                        easing = FastOutSlowInEasing
                                    )
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 8.dp)
                        .size(36.dp)
                        .background(
                            color = Color.Black.copy(alpha = 0.55f),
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

                // Next Button (Right) - Inside banner overlay
                IconButton(
                    onClick = {
                        autoSlideKey++
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(
                                page = pagerState.currentPage + 1,
                                animationSpec = tween(
                                    durationMillis = 500,
                                    easing = FastOutSlowInEasing
                                )
                            )
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 8.dp)
                        .size(36.dp)
                        .background(
                            color = Color.Black.copy(alpha = 0.55f),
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
    onWatchlistClick: () -> Unit = {},
    onTrailerClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onFilmClick,
        modifier = modifier
            .aspectRatio(16f / 9f),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            val context = LocalContext.current
            val rawUrl = film.backdropUrl?.ifBlank { film.posterUrl } ?: film.posterUrl
            val imageModel = ImageLoaderUtils.getImageModel(context, rawUrl)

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


