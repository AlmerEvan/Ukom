package com.example.filmversefe.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Star
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import coil.compose.AsyncImage
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.ui.components.PosterGridCard
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseDarkSlateGray
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.utils.ImageLoaderUtils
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

/**
 * Watchlist Category Section Component
 *
 * Displays a collapsible section with films from a specific category
 *
 * @param title Section title (Movies, Series, etc.)
 * @param subtitle Section subtitle
 * @param itemCount Number of items in this category
 * @param films List of films in this category
 * @param viewModel WatchlistViewModel for actions
 * @param onFilmClick Callback when film is clicked
 */
@Composable
fun WatchlistCategorySection(
    title: String,
    subtitle: String,
    itemCount: Int,
    films: List<Film>,
    viewModel: WatchlistViewModel,
    onFilmClick: (Film) -> Unit
) {
    var isExpanded by remember { mutableStateOf(true) }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        // Section Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { isExpanded = !isExpanded }
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = FilmverseOffWhite,
                        fontSize = 22.sp
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF2C2C2E)
                    ) {
                        Text(
                            text = itemCount.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = FilmverseOffWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = FilmverseLightGray.copy(alpha = 0.8f),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            
            // Expand/Collapse Icon
            Icon(
                imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = if (isExpanded) "Collapse" else "Expand",
                tint = FilmverseLightGray,
                modifier = Modifier.size(24.dp)
            )
        }
        
        // Films List with Animation
        AnimatedVisibility(
            visible = isExpanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                films.forEach { film ->
                    WatchlistCompactCard(
                        film = film,
                        onFilmClick = { onFilmClick(film) },
                        onRemoveClick = { viewModel.removeFromWatchlist(film) },
                        onFavoriteClick = { viewModel.toggleFavorite(film) }
                    )
                }
            }
        }
    }
}

/**
 * Watchlist Compact Card Component
 *
 * Horizontal compact card optimized for watchlist management
 * Different from Home screen cards - focus on information density
 *
 * @param film Film to display
 * @param onFilmClick Callback when card is clicked
 * @param onRemoveClick Callback when remove button is clicked
 * @param onFavoriteClick Callback when favorite button is clicked
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WatchlistCompactCard(
    film: Film,
    onFilmClick: () -> Unit,
    onRemoveClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    var isFavorite by remember { mutableStateOf(film.isFavorite) }
    
    Card(
        onClick = onFilmClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1C1C1E)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ========== POSTER - Larger Size ==========
            Box(
                modifier = Modifier
                    .width(80.dp)
                    .height(116.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF0D0D0D))
            ) {
                val context = LocalContext.current
                val imageModel = ImageLoaderUtils.getImageModel(context, film.posterUrl)
                
                AsyncImage(
                    model = imageModel,
                    contentDescription = film.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            
            // ========== INFO SECTION ==========
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(116.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top: Title and Category
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = film.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = FilmverseOffWhite,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 16.sp
                    )
                    
                    // Year, Duration, Rating, Category
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = film.releaseDate.take(4),
                            style = MaterialTheme.typography.bodySmall,
                            color = FilmverseLightGray,
                            fontSize = 11.sp
                        )
                        
                        if (film.duration > 0) {
                            Text(
                                text = "•",
                                color = FilmverseLightGray.copy(alpha = 0.5f),
                                fontSize = 11.sp
                            )
                            
                            Text(
                                text = "${film.duration}m",
                                style = MaterialTheme.typography.bodySmall,
                                color = FilmverseLightGray,
                                fontSize = 11.sp
                            )
                        }
                        
                        Text(
                            text = "•",
                            color = FilmverseLightGray.copy(alpha = 0.5f),
                            fontSize = 11.sp
                        )
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Rating",
                                tint = Color(0xFFFFB800),
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = String.format("%.1f", film.rating),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = FilmverseOffWhite,
                                fontSize = 11.sp
                            )
                        }
                        
                        Text(
                            text = "•",
                            color = FilmverseLightGray.copy(alpha = 0.5f),
                            fontSize = 11.sp
                        )
                        
                        // Category Badge
                        Surface(
                            shape = RoundedCornerShape(3.dp),
                            color = Color(0xFF2C2C2E)
                        ) {
                            Text(
                                text = when (film.category.uppercase()) {
                                    "FILM" -> "Movie"
                                    "SERIES" -> "Series"
                                    "ANIME" -> "Anime"
                                    "ANIMATION" -> "Animation"
                                    else -> film.category
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = FilmverseLightGray,
                                fontSize = 9.sp,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                    
                    // Genre tags with background (max 2)
                    if (film.genres.isNotEmpty()) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            film.genres.take(2).forEach { genre ->
                                Surface(
                                    shape = RoundedCornerShape(3.dp),
                                    color = Color(0xFF2C2C2E)
                                ) {
                                    Text(
                                        text = genre,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = FilmverseLightGray,
                                        fontSize = 9.sp,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                
                // Bottom: Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Favorite Button
                    IconButton(
                        onClick = {
                            isFavorite = !isFavorite
                            onFavoriteClick()
                        },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) FilmverseCrimsonRed else FilmverseLightGray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    
                    // Remove from Watchlist Button
                    IconButton(
                        onClick = onRemoveClick,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Remove from Watchlist",
                            tint = FilmverseLightGray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
