package com.example.filmversefe.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.filmversefe.R
import com.example.filmversefe.data.config.AvailabilityMapper
import com.example.filmversefe.data.local.UserPreferences
import com.example.filmversefe.ui.components.CastCrewDetailsSection
import com.example.filmversefe.ui.components.ReviewSection
import com.example.filmversefe.ui.components.WhereToWatchRow
import com.example.filmversefe.ui.theme.FilmverseBorder
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseDarkSlateGray
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.theme.FilmverseSurfaceVariant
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
    onAvailabilityClick: (filmId: String) -> Unit = {},
    onRequireLogin: () -> Unit = {}
) {
    val film = viewModel.film
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage

    val context = LocalContext.current
    val userPreferences = remember { UserPreferences(context) }
    val backdropImageModel = remember(film?.backdropUrl) {
        ImageLoaderUtils.getBackdropImageModel(context, film?.backdropUrl)
    }

    // Ketersediaan tempat menonton (dihitung dari watch providers + release dates)
    val availability = remember(film) {
        film?.let { AvailabilityMapper.build(it) }
    }

    val isFavorite = film?.isFavorite ?: false
    val isWatchlist = film?.isWatchlist ?: false

    // Load film when screen opens
    LaunchedEffect(filmId) {
        viewModel.loadFilm(filmId)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        // Loading State: Skeleton shimmer rapi tanpa kedipan
        if (isLoading) {
            MovieDetailSkeleton(onBackClick = onBackClick)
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
                        Text("Try Again", color = Color.White)
                    }
                }
            }
        }
        // Success State
        else if (film != null) {
            val isComingSoonFilm = film.cinemaStatus.equals("COMING_SOON", ignoreCase = true)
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
                    // CATATAN: placeholder memakai ColorPainter, bukan painterResource(),
                    // karena drawable <shape> tidak bisa dipakai oleh painterResource()
                    // (hanya vector & bitmap) - sebelumnya menyebabkan force close.
                    AsyncImage(
                        model = backdropImageModel,
                        contentDescription = "Backdrop",
                        contentScale = ContentScale.Crop,
                        placeholder = ColorPainter(FilmverseSurfaceVariant),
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

                    // ========== TOP GRADIENT SCRIM - for back button readability ==========
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.55f),
                                        Color.Transparent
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
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // ========== PLAY BUTTON - Circular icon-only button at center ==========
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .align(Alignment.Center)
                            .background(
                                color = Color.Black.copy(alpha = 0.55f),
                                shape = CircleShape
                            )
                            .clickable { onTrailerClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Play Trailer",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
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

                    val isSeriesOrAnime = film.type.equals("series", ignoreCase = true) ||
                            film.type.equals("anime", ignoreCase = true) ||
                            film.category.equals("SERIES", ignoreCase = true) ||
                            film.category.equals("ANIME", ignoreCase = true)

                    // Year, Duration, Rating Row (plus Studio for series/anime) - Prominent Meta
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (film.releaseDate.isNotBlank()) {
                            InfoChip(label = film.releaseDate.take(4))
                        }
                        if (film.duration > 0) {
                            InfoChip(label = "${film.duration} min")
                        }
                        InfoChip(label = "★ ${film.rating}")
                        if (isSeriesOrAnime && !film.studio.isNullOrBlank()) {
                            InfoChip(label = film.studio.trim())
                        }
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

                    // Action Buttons (Hidden for COMING_SOON)
                    if (!isComingSoonFilm) {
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
                            // Favorite Button
                            AnimatedActionButton(
                                icon = if (isFavorite) Icons.Filled.Favorite else Icons.Default.FavoriteBorder,
                                label = "Favorite",
                                isActive = isFavorite,
                                onClick = {
                                    if (!userPreferences.isLoggedIn) {
                                        onRequireLogin()
                                    } else {
                                        viewModel.toggleFavorite()
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )

                            // Watchlist Button - SEPARATE from Favorite
                            AnimatedActionButton(
                                icon = if (isWatchlist) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                label = "Watchlist",
                                isActive = isWatchlist,
                                onClick = {
                                    if (!userPreferences.isLoggedIn) {
                                        onRequireLogin()
                                    } else {
                                        viewModel.toggleWatchlist()
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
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
                        text = film.synopsis,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            lineHeight = 20.sp
                        ),
                        color = FilmverseOffWhite.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }

                // ========== WHERE TO WATCH (Hidden for COMING_SOON) ==========
                if (!isComingSoonFilm) {
                    WhereToWatchRow(
                        availability = availability,
                        isLoading = isLoading,
                        onClick = { onAvailabilityClick(film.id) }
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }

                // ========== CAST / CREW / DETAILS ==========
                CastCrewDetailsSection(film = film)

                // ========== UNIVERSAL REVIEW SECTION (Hidden for COMING_SOON) ==========
                if (!isComingSoonFilm) {
                    Spacer(modifier = Modifier.height(24.dp))

                    HorizontalDivider(
                        color = FilmverseBorder.copy(alpha = 0.35f),
                        thickness = 0.5.dp,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    ReviewSection(
                        filmId = film.id,
                        reviews = viewModel.reviews,
                        totalReviews = viewModel.totalReviews,
                        userReview = viewModel.userReview,
                        isLoggedIn = userPreferences.isLoggedIn,
                        onRequireLogin = onRequireLogin,
                        onSubmitReview = { rating, text, onDone ->
                            viewModel.submitReview(film.id, rating, text, onDone)
                        },
                        isSubmitting = viewModel.isSubmittingReview,
                        onDeleteReview = { onDone ->
                            viewModel.deleteReview(film.id, onDone)
                        },
                        isDeleting = viewModel.isDeletingReview,
                        submitError = viewModel.reviewSubmitError,
                        onClearError = { viewModel.clearReviewError() }
                    )
                }

                Spacer(modifier = Modifier.height(36.dp))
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

    // Watchlist aktif: kuning cerah (StarGold); Favorite aktif: merah khas Filmverse (FilmverseCrimsonRed)
    val activeContainerColor = if (label == "Watchlist") Color(0xFFFFC107) else FilmverseCrimsonRed
    // Kedua tombol pada state aktif maupun tidak aktif menggunakan token putih tema (FilmverseOffWhite)
    val currentContentColor = FilmverseOffWhite

    Button(
        onClick = onClick,
        modifier = modifier
            .height(52.dp)
            .scale(scale),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isActive) activeContainerColor else FilmverseDarkSlateGray,
            contentColor = currentContentColor
        ),
        shape = RoundedCornerShape(12.dp),
        interactionSource = interactionSource
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = currentContentColor,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = currentContentColor
        )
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
 * Skeleton shimmer loading yang meniru persis struktur MovieDetailScreen
 * (hero banner, judul, chip meta, chip genre, tombol aksi, dan sinopsis).
 */
@Composable
private fun MovieDetailSkeleton(
    onBackClick: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "detail_shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1200f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_offset"
    )

    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            FilmverseSurfaceVariant,
            FilmverseDarkSlateGray,
            FilmverseSurfaceVariant
        ),
        start = Offset(translateAnim - 600f, translateAnim - 600f),
        end = Offset(translateAnim, translateAnim)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
            .verticalScroll(rememberScrollState())
    ) {
        // Hero Banner Skeleton (16:9)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(shimmerBrush)
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(start = 12.dp, top = 8.dp)
                    .size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // Info Content Skeleton
        Column(modifier = Modifier.padding(24.dp)) {
            // Title placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.65f)
                    .height(28.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(shimmerBrush)
            )

            // Chips Row (Year, Duration, Rating)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .width(60.dp)
                            .height(28.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(shimmerBrush)
                    )
                }
            }

            // Genre chips row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .width(76.dp)
                            .height(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(shimmerBrush)
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
            )

            // Action buttons row (Favorite & Watchlist)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(shimmerBrush)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(shimmerBrush)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Synopsis title
            Box(
                modifier = Modifier
                    .width(90.dp)
                    .height(20.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(shimmerBrush)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Synopsis lines
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(shimmerBrush)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(shimmerBrush)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(shimmerBrush)
            )
        }
    }
}




