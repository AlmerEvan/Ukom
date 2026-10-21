package com.example.filmversefe.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.ui.text.style.TextOverflow
import com.example.filmversefe.R
import com.example.filmversefe.data.config.AvailabilityMapper
import com.example.filmversefe.ui.components.CastCrewDetailsSection
import com.example.filmversefe.ui.components.WhereToWatchRow
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseDarkSlateGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.utils.ImageLoaderUtils
import com.example.filmversefe.ui.viewmodel.DetailViewModel

/**
 * Movie Detail Screen with FILMVERSE Redesign
 *
 * Features:
 * - Loading, Error, and Success states
 * - Like and Watchlist action buttons with animations
 * - Animated emoji interactions
 * - Cast & Director section
 * - Modern Comments section
 * - NO Rate This Movie section (removed)
 * - NO Similar Movies section (removed)
 *
 * @param viewModel DetailViewModel for state management
 * @param filmId Film ID to display
 * @param onBackClick Back navigation callback
 * @param onTrailerClick Trailer play callback
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MovieDetailScreen(
    viewModel: DetailViewModel,
    filmId: String,
    onBackClick: () -> Unit = {},
    onTrailerClick: () -> Unit = {},
    onAvailabilityClick: (filmId: String) -> Unit = {}
) {
    val film = viewModel.film
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage

    val context = LocalContext.current
    val backdropImageModel = remember(film?.backdropUrl) {
        ImageLoaderUtils.getBackdropImageModel(context, film?.backdropUrl)
    }

    // Ketersediaan tempat menonton (dihitung dari watch providers + release dates)
    val availability = remember(film) {
        film?.let { AvailabilityMapper.build(it) }
    }

    var isFavorite by remember { mutableStateOf(false) }
    var isWatchlist by remember { mutableStateOf(false) }

    // Load film when screen opens
    LaunchedEffect(filmId) {
        viewModel.loadFilm(filmId)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        // Loading State
        if (isLoading) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(
                    color = FilmverseCrimsonRed,
                    modifier = Modifier.size(50.dp)
                )
                Text(
                    text = "Loading film details...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = FilmverseOffWhite,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }
        // Error State
        else if (errorMessage != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Error",
                    tint = FilmverseCrimsonRed,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = FilmverseOffWhite,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 24.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onBackClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(45.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FilmverseDarkSlateGray
                        )
                    ) {
                        Text("Back", color = FilmverseOffWhite)
                    }
                    Button(
                        onClick = { viewModel.loadFilm(filmId) },
                        modifier = Modifier
                            .weight(1f)
                            .height(45.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FilmverseCrimsonRed
                        )
                    ) {
                        Text("Retry", color = Color.White)
                    }
                }
            }
        }
        // Success State
        else if (film != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // ========== HERO BACKDROP SECTION - 16:9 ==========
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                ) {
                    // Backdrop Image (BoxFit.cover + placeholder + error fallback)
                    AsyncImage(
                        model = backdropImageModel,
                        contentDescription = "Backdrop",
                        contentScale = ContentScale.Crop,
                        placeholder = painterResource(R.drawable.bg_image_placeholder),
                        error = painterResource(R.drawable.ic_image_error),
                        modifier = Modifier.fillMaxSize()
                    )

                    // ========== GRADIENT OVERLAY - tipis di bagian bawah ==========
                    // Menyatukan backdrop dengan background halaman
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Transparent,
                                        FilmverseMidnightBlack.copy(alpha = 0.35f),
                                        FilmverseMidnightBlack.copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )

                    // ========== BACK BUTTON - Top Left Floating ==========
                    // SafeArea (status bar) + padding tambahan, touch area min 48x48dp
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .statusBarsPadding()
                            .padding(start = 12.dp, top = 8.dp)
                            .size(48.dp)
                            .background(
                                color = Color.Black.copy(alpha = 0.55f),
                                shape = CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // ========== PLAY BUTTON - "Play Trailer" pill di tengah ==========
                    // NOTE: This is an INFORMATION app - button plays TRAILER only
                    // Warna putih semi-transparan + ikon gelap agar kontras di
                    // backdrop terang maupun gelap.
                    Surface(
                        onClick = { onTrailerClick() },
                        shape = RoundedCornerShape(50.dp),
                        color = Color.White.copy(alpha = 0.92f),
                        contentColor = Color.Black,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 24.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Play Trailer",
                                tint = Color.Black,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Play Trailer",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                                maxLines = 1
                            )
                        }
                    }
                }

                // ========== FILM INFO SECTION - Clean & Readable ==========
                Column(modifier = Modifier.padding(24.dp)) {
                    // Title - Large & Bold
                    Text(
                        text = film.title,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    // Year, Duration, Rating Row - Prominent Meta
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        InfoChip(label = film.releaseDate.take(4))
                        InfoChip(label = "${film.duration} min")
                        InfoChip(label = "★ ${film.rating}")
                    }

                    // Genres - Wrap (jarak antar baris tetap rapat)
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        film.genres.forEach { genre ->
                            AssistChip(
                                onClick = {},
                                label = { Text(genre) }
                            )
                        }
                    }

                    // Divider
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    // ========== ACTION BUTTONS - Separate Favorite and Watchlist ==========
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Favorite Button (Liked/Loved)
                        AnimatedActionButton(
                            icon = if (isFavorite) Icons.Filled.Favorite else Icons.Default.FavoriteBorder,
                            label = if (isFavorite) "Liked" else "Like",
                            isActive = isFavorite,
                            onClick = { isFavorite = !isFavorite },
                            modifier = Modifier.weight(1f)
                        )

                        // Watchlist Button - SEPARATE from Favorite
                        AnimatedActionButton(
                            icon = Icons.Default.Add,
                            label = "Watchlist",
                            isActive = isWatchlist,
                            onClick = { isWatchlist = !isWatchlist },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // ========== SYNOPSIS SECTION ==========
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Synopsis",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = FilmverseOffWhite,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Text(
                        text = film.overview,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            lineHeight = 20.sp
                        ),
                        color = FilmverseOffWhite.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }

                // ========== WHERE TO WATCH ==========
                // Section baru pertama di bawah blok info utama
                WhereToWatchRow(
                    availability = availability,
                    isLoading = isLoading,
                    onClick = { onAvailabilityClick(film.id) }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // ========== CAST / CREW / DETAILS ==========
                // Section baru kedua
                CastCrewDetailsSection(film = film)

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun AnimatedActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "scale"
    )

    Button(
        onClick = onClick,
        modifier = modifier
            .height(48.dp)
            .scale(scale),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isActive) 
                if (label == "Watchlist") 
                    androidx.compose.ui.graphics.Color(0xFFF5C518) // Gold for watchlist
                else 
                    FilmverseCrimsonRed // Red for like
            else 
                FilmverseDarkSlateGray
        ),
        shape = RoundedCornerShape(12.dp),
        interactionSource = interactionSource
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isActive && label == "Watchlist") 
                androidx.compose.ui.graphics.Color.Black 
            else 
                Color.White,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            color = if (isActive && label == "Watchlist") 
                androidx.compose.ui.graphics.Color.Black 
            else 
                Color.White
        )
    }
}

@Composable
fun AnimatedEmojiButton(emoji: String, label: String) {
    var isSelected by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 1.4f
            isSelected -> 1.2f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = 0.4f,
            stiffness = 250f
        ),
        label = "emojiScale"
    )
    
    val alpha by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0.7f,
        animationSpec = tween(durationMillis = 200),
        label = "emojiAlpha"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { 
                isSelected = !isSelected
            }
            .padding(8.dp)
            .background(
                color = if (isSelected) 
                    androidx.compose.ui.graphics.Color(0xFFF5C518).copy(alpha = 0.2f)
                else 
                    androidx.compose.ui.graphics.Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(8.dp)
    ) {
        Text(
            text = emoji,
            fontSize = 36.sp,
            modifier = Modifier
                .scale(scale)
                .alpha(alpha)
                .padding(bottom = 4.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isSelected) 
                androidx.compose.ui.graphics.Color(0xFFF5C518)
            else 
                FilmverseLightGray,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}





@Composable
fun ModernCommentsSection() {
    val commentText = remember { mutableStateOf("") }

    Column {
        Text(
            text = "COMMENTS",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold
            ),
            color = FilmverseOffWhite,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Comment input
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextField(
                value = commentText.value,
                onValueChange = { commentText.value = it },
                placeholder = { Text("Add a comment...", color = FilmverseLightGray) },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = FilmverseDarkSlateGray,
                    unfocusedContainerColor = FilmverseDarkSlateGray,
                    focusedTextColor = FilmverseOffWhite,
                    unfocusedTextColor = FilmverseOffWhite,
                    cursorColor = FilmverseCrimsonRed,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            IconButton(
                onClick = {
                    if (commentText.value.isNotBlank()) {
                        commentText.value = ""
                    }
                },
                modifier = Modifier
                    .size(50.dp)
                    .background(
                        color = FilmverseCrimsonRed,
                        shape = RoundedCornerShape(12.dp)
                    )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send Comment",
                    tint = Color.White
                )
            }
        }

        // Sample Comments
        Spacer(modifier = Modifier.height(16.dp))
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ModernCommentCard(
                username = "MovieFan123",
                comment = "Absolutely stunning! The cinematography was breathtaking.",
                avatarEmoji = "🎬",
                timeAgo = "2h ago"
            )
            ModernCommentCard(
                username = "CinemaLover",
                comment = "One of the best films I've seen this year. Highly recommended!",
                avatarEmoji = "🍿",
                timeAgo = "5h ago"
            )
            ModernCommentCard(
                username = "FilmCritic",
                comment = "Great storytelling and excellent performances from the cast.",
                avatarEmoji = "⭐",
                timeAgo = "1d ago"
            )
        }
    }
}

@Composable
fun ModernCommentCard(
    username: String,
    comment: String,
    avatarEmoji: String,
    timeAgo: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = FilmverseDarkSlateGray,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Avatar
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(FilmverseCrimsonRed.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = avatarEmoji,
                fontSize = 20.sp
            )
        }

        // Comment content
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = username,
                    style = MaterialTheme.typography.labelMedium,
                    color = FilmverseOffWhite,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = timeAgo,
                    style = MaterialTheme.typography.labelSmall,
                    color = FilmverseLightGray
                )
            }
            Text(
                text = comment,
                style = MaterialTheme.typography.bodySmall,
                color = FilmverseOffWhite.copy(alpha = 0.9f),
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun InfoChip(label: String) {
    AssistChip(
        onClick = {},
        label = { Text(label) }
    )
}

/**
 * Trivia & Fun Facts Section
 */


/**
 * Similar Movies Section
 */
@Composable
fun SimilarMoviesSection(
    currentFilmGenre: String,
    onMovieClick: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SIMILAR FILMS",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = FilmverseOffWhite
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { /* View all similar */ }
            ) {
                Text(
                    text = "See All",
                    style = MaterialTheme.typography.labelMedium,
                    color = FilmverseCrimsonRed
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "See all",
                    tint = FilmverseCrimsonRed,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Horizontal scrollable list of similar movies
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Sample similar movies (replace with real data)
            SimilarMovieCard(
                title = "Inception",
                posterUrl = "https://via.placeholder.com/120x180",
                rating = 8.8,
                onClick = { onMovieClick("inception-id") }
            )
            SimilarMovieCard(
                title = "Interstellar",
                posterUrl = "https://via.placeholder.com/120x180",
                rating = 8.6,
                onClick = { onMovieClick("interstellar-id") }
            )
            SimilarMovieCard(
                title = "The Prestige",
                posterUrl = "https://via.placeholder.com/120x180",
                rating = 8.5,
                onClick = { onMovieClick("prestige-id") }
            )
        }
    }
}

@Composable
fun SimilarMovieCard(
    title: String,
    posterUrl: String,
    rating: Double,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(120.dp)
            .clickable { onClick() },
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box {
            AsyncImage(
                model = posterUrl,
                contentDescription = title,
                modifier = Modifier
                    .width(120.dp)
                    .height(180.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            // Rating badge
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .background(
                        color = FilmverseCrimsonRed,
                        shape = RoundedCornerShape(6.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "★ $rating",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            color = FilmverseOffWhite,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            fontWeight = FontWeight.Medium
        )
    }
}

/**
 * User Reviews & Ratings Section
 */
@Composable
fun UserReviewsSection() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "USER REVIEWS",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = FilmverseOffWhite
            )
            Text(
                text = "234 reviews",
                style = MaterialTheme.typography.labelMedium,
                color = FilmverseLightGray
            )
        }

        // Overall rating summary
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = FilmverseDarkSlateGray.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rating score
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "4.5",
                    style = MaterialTheme.typography.displaySmall,
                    color = FilmverseOffWhite,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    repeat(5) { index ->
                        Icon(
                            imageVector = if (index < 4) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = null,
                            tint = Color(0xFFFFD700),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = "out of 5",
                    style = MaterialTheme.typography.labelSmall,
                    color = FilmverseLightGray
                )
            }

            // Rating distribution
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                RatingBar(stars = 5, percentage = 75)
                RatingBar(stars = 4, percentage = 15)
                RatingBar(stars = 3, percentage = 7)
                RatingBar(stars = 2, percentage = 2)
                RatingBar(stars = 1, percentage = 1)
            }
        }

        // Sample user reviews
        UserReviewCard(
            username = "CinemaExpert",
            rating = 5,
            review = "Masterpiece! Every frame is a work of art. The performances are outstanding and the story keeps you engaged from start to finish.",
            helpful = 142,
            timeAgo = "1 week ago"
        )
        UserReviewCard(
            username = "MovieBuff2024",
            rating = 4,
            review = "Great film with stunning visuals. The pacing could be better in some parts, but overall a solid watch.",
            helpful = 89,
            timeAgo = "3 days ago"
        )
    }
}

@Composable
fun RatingBar(stars: Int, percentage: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$stars ★",
            style = MaterialTheme.typography.labelSmall,
            color = FilmverseLightGray,
            modifier = Modifier.width(30.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .background(
                    color = FilmverseDarkSlateGray,
                    shape = RoundedCornerShape(3.dp)
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(percentage / 100f)
                    .fillMaxSize()
                    .background(
                        color = Color(0xFFFFD700),
                        shape = RoundedCornerShape(3.dp)
                    )
            )
        }
        Text(
            text = "$percentage%",
            style = MaterialTheme.typography.labelSmall,
            color = FilmverseLightGray,
            modifier = Modifier.width(35.dp)
        )
    }
}

@Composable
fun UserReviewCard(
    username: String,
    rating: Int,
    review: String,
    helpful: Int,
    timeAgo: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = FilmverseDarkSlateGray.copy(alpha = 0.5f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = username,
                    style = MaterialTheme.typography.labelMedium,
                    color = FilmverseOffWhite,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    repeat(rating) {
                        Text(text = "★", color = Color(0xFFFFD700), fontSize = 12.sp)
                    }
                }
            }
            Text(
                text = timeAgo,
                style = MaterialTheme.typography.labelSmall,
                color = FilmverseLightGray
            )
        }

        Text(
            text = review,
            style = MaterialTheme.typography.bodySmall,
            color = FilmverseOffWhite.copy(alpha = 0.9f),
            lineHeight = 18.sp
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "👍",
                fontSize = 14.sp
            )
            Text(
                text = "$helpful people found this helpful",
                style = MaterialTheme.typography.labelSmall,
                color = FilmverseLightGray
            )
        }
    }
}
