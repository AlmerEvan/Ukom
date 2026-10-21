package com.example.filmversefe.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseDarkSlateGray
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.theme.FilmverseSurfaceVariant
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

@Composable
fun TrendingFilmCard_Old(
    film: Film,
    onFilmClick: () -> Unit,
    onWatchlistClick: () -> Unit,
    onTrailerClick: () -> Unit
) {
    var isInWatchlist by remember { mutableStateOf(film.isWatchlist) }
    
    Card(
        onClick = onFilmClick,
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1C1C1E)
        ),
        modifier = Modifier
            .width(320.dp)
            .height(180.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize()
        ) {
            // Poster Image - Left Side
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .fillMaxHeight()
            ) {
                val context = LocalContext.current
                val imageModel = ImageLoaderUtils.getImageModel(context, film.posterUrl)
                
                AsyncImage(
                    model = imageModel,
                    contentDescription = film.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Info Section - Right Side
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Title
                    Text(
                        text = film.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = FilmverseOffWhite,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 16.sp
                    )
                    
                    // Rating & Year
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "⭐",
                                fontSize = 14.sp
                            )
                            Text(
                                text = "${film.rating}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = FilmverseOffWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Text(text = "•", color = FilmverseLightGray, fontSize = 12.sp)
                        Text(
                            text = film.releaseDate.take(4),
                            style = MaterialTheme.typography.bodySmall,
                            color = FilmverseLightGray,
                            fontSize = 13.sp
                        )
                    }
                    
                    // Duration
                    if (film.duration > 0) {
                        Text(
                            text = "${film.duration} min",
                            style = MaterialTheme.typography.bodySmall,
                            color = FilmverseLightGray,
                            fontSize = 12.sp
                        )
                    }
                }

                // Action Buttons Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Watchlist Button
                    val interactionSource = remember { MutableInteractionSource() }
                    val buttonColor by animateColorAsState(
                        targetValue = if (isInWatchlist) 
                            FilmverseCrimsonRed 
                        else 
                            FilmverseSurfaceVariant,
                        animationSpec = tween(300),
                        label = "watchlist_color"
                    )
                    
                    Button(
                        onClick = { 
                            isInWatchlist = !isInWatchlist
                            onWatchlistClick()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = buttonColor
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp),
                        interactionSource = interactionSource
                    ) {
                        Icon(
                            imageVector = if (isInWatchlist) Icons.Default.Favorite else Icons.Default.Add,
                            contentDescription = "Watchlist",
                            tint = FilmverseOffWhite,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // Trailer Button
                    Button(
                        onClick = onTrailerClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FilmverseCrimsonRed
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Trailer",
                            tint = FilmverseOffWhite,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * SECTION 3: TOP 10 THIS WEEK
 * Layout: Vertical list with ranking, year, rating, vote count
 */
@Composable
fun Top10WeekSection(
    films: List<Film>,
    onFilmClick: (Film) -> Unit,
    onSeeAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Section Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "📊 Top 10 This Week",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = FilmverseOffWhite
            )
            TextButton(onClick = onSeeAllClick) {
                Text("See All", color = FilmverseCrimsonRed)
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "See All",
                    tint = FilmverseCrimsonRed,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Vertical list
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            films.take(10).forEachIndexed { index, film ->
                Top10WeekCard(
                    rank = index + 1,
                    film = film,
                    onFilmClick = { onFilmClick(film) }
                )
            }
        }
    }
}

@Composable
fun Top10WeekCard(
    rank: Int,
    film: Film,
    onFilmClick: () -> Unit
) {
    Card(
        onClick = onFilmClick,
        colors = CardDefaults.cardColors(
            containerColor = FilmverseDarkSlateGray
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Large rank number
            Text(
                text = "#$rank",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = FilmverseCrimsonRed
            )

            // Poster
            val context = LocalContext.current
            val imageModel = ImageLoaderUtils.getImageModel(context, film.posterUrl)
            
            AsyncImage(
                model = imageModel,
                contentDescription = film.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(60.dp)
                    .height(90.dp)
                    .background(FilmverseSurfaceVariant, RoundedCornerShape(4.dp))
            )

            // Info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = film.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = FilmverseOffWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = film.releaseDate.take(4),
                        style = MaterialTheme.typography.bodySmall,
                        color = FilmverseLightGray
                    )
                    Text(text = "•", color = FilmverseLightGray)
                    Text(
                        text = "⭐ ${film.rating}",
                        style = MaterialTheme.typography.bodySmall,
                        color = FilmverseLightGray
                    )
                }
                Text(
                    text = "${film.voteCount.div(1000)}K votes",
                    style = MaterialTheme.typography.labelSmall,
                    color = FilmverseLightGray
                )
            }
        }
    }
}

/**
 * TRENDING THIS WEEK SECTION
 * Film paling populer minggu ini berdasarkan vote count
 * Layout: Horizontal cards dengan badge trending dan fire icon
 */
@Composable
fun TrendingThisWeekSection(
    films: List<Film>,
    onFilmClick: (Film) -> Unit,
    onFavoriteClick: (Film) -> Unit,
    onSeeAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Section Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "🔥",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = "Trending This Week",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = FilmverseOffWhite
                )
            }
            TextButton(onClick = onSeeAllClick) {
                Text("See All", color = FilmverseCrimsonRed)
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "See All",
                    tint = FilmverseCrimsonRed,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))

        // Horizontal scrollable list of trending cards
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(films.take(10)) { film ->
                TrendingWeekCard(
                    film = film,
                    onClick = { onFilmClick(film) },
                    onFavoriteClick = { onFavoriteClick(film) }
                )
            }
        }
    }
}

@Composable
fun TrendingWeekCard(
    film: Film,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    var isFavorite by remember { mutableStateOf(film.isFavorite) }
    
    Card(
        onClick = onClick,
        modifier = Modifier
            .width(160.dp)
            .height(260.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = FilmverseDarkSlateGray
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Poster Image
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                ) {
                    val context = LocalContext.current
                    val imageModel = ImageLoaderUtils.getImageModel(context, film.posterUrl)
                    
                    AsyncImage(
                        model = imageModel,
                        contentDescription = film.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    
                    // Trending Badge
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp),
                        shape = RoundedCornerShape(6.dp),
                        color = FilmverseCrimsonRed
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "📈",
                                fontSize = 10.sp
                            )
                            Text(
                                text = "TRENDING",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                fontSize = 9.sp
                            )
                        }
                    }
                    
                    // Favorite Button
                    IconButton(
                        onClick = {
                            isFavorite = !isFavorite
                            onFavoriteClick()
                        },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) FilmverseCrimsonRed else FilmverseOffWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                
                // Film Info
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = film.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = FilmverseOffWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 13.sp
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = Color(0xFFFFB800),
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = String.format("%.1f", film.rating),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = FilmverseOffWhite,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "• ${film.releaseDate.take(4)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = FilmverseLightGray,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}
