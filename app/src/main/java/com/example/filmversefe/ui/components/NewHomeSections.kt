package com.example.filmversefe.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import coil.compose.AsyncImage
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.utils.ImageLoaderUtils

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

        // Horizontal scrollable list - 10 film, card sama seperti "Trending Now"
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            items(films.take(10)) { film ->
                TrendingFilmCard(
                    film = film,
                    onFilmClick = { onFilmClick(film) },
                    onWatchlistClick = { onFavoriteClick(film) },
                    onTrailerClick = { onTrailerClick(film) }
                )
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
            // Horizontal scrollable list - Full screen banners (swipe disabled)
            LazyRow(
                state = listState,
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
                userScrollEnabled = false // Disable swipe gestures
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
                        .size(48.dp)
                ) {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(id = com.example.filmversefe.R.drawable.icons8_previous_50),
                        contentDescription = "Previous",
                        tint = FilmverseOffWhite,
                        modifier = Modifier.size(32.dp)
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
                        .size(48.dp)
                ) {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(id = com.example.filmversefe.R.drawable.icons8_next_50),
                        contentDescription = "Next",
                        tint = FilmverseOffWhite,
                        modifier = Modifier.size(32.dp)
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
            .width(360.dp)
            .height(200.dp),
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
        }
    }
}


