package com.example.filmversefe.ui.screens

import android.content.Intent
import android.widget.Toast

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.example.filmversefe.data.model.AvailabilityType
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.ui.components.CastCrewDetailsSection
import com.example.filmversefe.ui.components.FilmverseErrorState
import com.example.filmversefe.ui.components.InfoChip
import com.example.filmversefe.ui.components.ReviewSection
import com.example.filmversefe.ui.components.BuyTicketsBottomSheet
import com.example.filmversefe.ui.components.MovieOptionsSheet
import com.example.filmversefe.ui.components.BuyTicketsRow
import com.example.filmversefe.ui.components.WhereToWatchRow
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.filmversefe.data.repository.TicketingRepositoryProvider
import com.example.filmversefe.ui.navigation.TicketingViewModelFactory
import com.example.filmversefe.ui.viewmodel.ticketing.CinemaPickerViewModel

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
    onBuyTicketsClick: (filmId: String, providerId: Int) -> Unit = { _, _ -> },
    onRequireLogin: () -> Unit = {},
    onFilmClick: (filmId: String) -> Unit = {},
    onRelatedClick: (filmId: String) -> Unit = {},
    onSimilarClick: (filmId: String) -> Unit = {},
    onGenreClick: (genre: String) -> Unit = {},
    onPersonClick: (personId: String, name: String, role: String) -> Unit = { _, _, _ -> },
    onSeeAllReviews: (() -> Unit)? = null,
    onWriteReview: (() -> Unit)? = null,
    onCastHeaderClick: (() -> Unit)? = null,
    onOpenComments: ((Long) -> Unit)? = null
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

    // State untuk BottomSheet pemilih jaringan bioskop (Buy Tickets)
    var showBuyTicketsSheet by remember { mutableStateOf(false) }

    // State untuk BottomSheet options (⋮)
    var showOptionsSheet by remember { mutableStateOf(false) }

    // State dialog tambah ke custom list
    var showAddToList by remember { mutableStateOf(false) }

    // Load film when screen opens
    LaunchedEffect(filmId) {
        viewModel.loadFilm(filmId)
    }

    // Refresh review list setiap kali layar ini aktif lagi (mis. balik dari Add Review)
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(lifecycleOwner, filmId) {
        val observer = object : androidx.lifecycle.DefaultLifecycleObserver {
            override fun onResume(owner: androidx.lifecycle.LifecycleOwner) {
                viewModel.loadReviews(filmId)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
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
            FilmverseErrorState(
                message = "Unable to load movie details. Please try again.",
                onRetry = { viewModel.loadFilm(filmId) },
                onBack = onBackClick
            )
        }
        // Success State
        else if (film != null) {
            val isComingSoonFilm = film.cinemaStatus.equals("COMING_SOON", ignoreCase = true)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // ========== MOVIE DETAIL HEADER (desain baru) ========== // BARU
                MovieDetailHeader( // BARU
                    title        = film.title, // BARU
                    year         = film.releaseDate, // DIUBAH: kirim tanggal penuh agar header bisa format "2026 • Nov 22"
                    director     = film.director?.name.orEmpty(), // BARU
                    durationText = if (film.duration > 0) "${film.duration} mins" else "", // BARU
                    tagline      = "", // tidak digunakan; field tagline belum ada di model Film
                    synopsis     = film.synopsis, // BARU
                    backdropUrl  = film.backdropUrl, // BARU
                    posterUrl    = film.posterUrl, // BARU
                    onBackClick  = onBackClick, // BARU
                    onMoreClick  = { showOptionsSheet = true }, // BARU: buka options sheet
                    onTrailerClick = onTrailerClick // BARU
                ) // BARU

                // ========== WHERE TO WATCH / BUY TICKETS (Hidden for COMING_SOON) ==========
                if (!isComingSoonFilm) {
                    val isNowPlayingFilm = film.cinemaStatus.equals("NOW_PLAYING", ignoreCase = true)
                    if (isNowPlayingFilm) {
                        val cinemaProviders = availability?.sections
                            ?.find { it.type == AvailabilityType.CINEMAS }
                            ?.providers
                            ?: emptyList()

                        BuyTicketsRow(
                            providers = cinemaProviders,
                            isLoading = isLoading,
                            onClick = { showBuyTicketsSheet = true }
                        )
                    } else {
                        WhereToWatchRow(
                            availability = availability,
                            isLoading = isLoading,
                            onClick = { onAvailabilityClick(film.id) }
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }

                // ========== CAST / CREW / DETAILS / GENRE ==========
                CastCrewDetailsSection(
                    film = film,
                    onGenreClick = onGenreClick,
                    onPersonClick = onPersonClick,
                    onCastHeaderClick = onCastHeaderClick
                )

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
                        userRating = viewModel.userRating,
                        onRatingChanged = { viewModel.updateUserRating(it) },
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
                        onClearError = { viewModel.clearReviewError() },
                        onLikeReview = { viewModel.toggleReviewLike(it) },
                        onCommentClick = { reviewId -> onOpenComments?.invoke(reviewId) },
                        currentUserId = userPreferences.userId,
                        onSeeAllReviews = onSeeAllReviews,
                        onWriteReview = onWriteReview
                    )
                }

                // ========== RELATED FILMS SECTION ==========
                if (film.relatedFilms.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))

                    HorizontalDivider(
                        color = FilmverseBorder.copy(alpha = 0.5f),
                        thickness = 0.5.dp
                    )

                    MovieHorizontalPosterSection(
                        title = "Related Films",
                        films = film.relatedFilms,
                        onHeaderClick = { onRelatedClick(film.id) },
                        onFilmClick = onFilmClick
                    )
                }

                // ========== SIMILAR FILMS SECTION ==========
                if (film.similarFilms.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))

                    HorizontalDivider(
                        color = FilmverseBorder.copy(alpha = 0.5f),
                        thickness = 0.5.dp
                    )

                    MovieHorizontalPosterSection(
                        title = "Similar Films",
                        films = film.similarFilms,
                        onHeaderClick = { onSimilarClick(film.id) },
                        onFilmClick = onFilmClick
                    )
                }

                Spacer(modifier = Modifier.height(36.dp))
            }

            // BottomSheet pemilih jaringan bioskop (hanya muncul untuk film NOW_PLAYING)
            if (film != null && showBuyTicketsSheet) {
                BuyTicketsBottomSheetWithViewModel(
                    filmId = film.id,
                    onDismiss = { showBuyTicketsSheet = false },
                    onProviderSelected = { providerId ->
                        showBuyTicketsSheet = false
                        onBuyTicketsClick(film.id, providerId)
                    }
                )
            }

            // BottomSheet options ⋮ (Watched / Like / Watchlist / Rating / Share)
            if (film != null && showOptionsSheet) {
                MovieOptionsSheet(
                    filmTitle         = film.title,
                    filmYear          = film.releaseDate.take(4),
                    isFavorite        = film.isFavorite,
                    isWatchlist       = film.isWatchlist,
                    isWatched         = film.isWatched,
                    userRating        = viewModel.userRating,
                    onRatingChanged   = { viewModel.updateWatchedRating(it) },
                    onToggleWatched   = { viewModel.toggleWatched() },
                    onToggleLike      = { viewModel.toggleFavorite() },
                    onToggleWatchlist = { viewModel.toggleWatchlist() },
                    onShare = {
                        val shareText = "Check out ${film.title} (${film.releaseDate.take(4)}) on FilmVerse\n" +
                            "filmverse://film/${film.id}"
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share film"))
                    },
                    onAddToList = { showAddToList = true },
                    onDismiss         = { showOptionsSheet = false }
                )
            }

            if (film != null && showAddToList) {
                AddToListDialog(
                    titleId = film.id,
                    filmTitle = film.title,
                    onDismiss = { showAddToList = false },
                    onAdded = { listName ->
                        Toast.makeText(context, "Added to $listName", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}

@Composable
private fun BuyTicketsBottomSheetWithViewModel(
    filmId: String,
    onDismiss: () -> Unit,
    onProviderSelected: (providerId: Int) -> Unit
) {
    val repo = remember { TicketingRepositoryProvider.get() }
    val factory = remember(repo) { TicketingViewModelFactory(repo) }
    val cinemaPickerViewModel: CinemaPickerViewModel = viewModel(factory = factory)

    BuyTicketsBottomSheet(
        filmId = filmId,
        viewModel = cinemaPickerViewModel,
        onDismiss = onDismiss,
        onProviderSelected = onProviderSelected
    )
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

/**
 * Section horizontal scrollable baris poster untuk Related Films / Similar Films
 */
@Composable
private fun MovieHorizontalPosterSection(
    title: String,
    films: List<Film>,
    onHeaderClick: () -> Unit,
    onFilmClick: (String) -> Unit
) {
    if (films.isEmpty()) return

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Section Header: Sama persis dengan Where to Watch, Buy Tickets, dan Viewer Review
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onHeaderClick)
                .heightIn(min = 56.dp)
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = FilmverseOffWhite,
                modifier = Modifier.weight(1f)
            )

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "View all $title",
                tint = FilmverseLightGray,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Baris poster yang bisa di-scroll horizontal
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(horizontal = 24.dp)
        ) {
            items(
                items = films,
                key = { it.id }
            ) { itemFilm ->
                DetailPosterItem(
                    film = itemFilm,
                    onClick = { onFilmClick(itemFilm.id) }
                )
            }
        }
    }
}

/**
 * Poster card rasio 2:3 untuk baris horizontal detail
 */
@Composable
private fun DetailPosterItem(
    film: Film,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val imageModel = remember(film.posterUrl) {
        ImageLoaderUtils.getImageModel(context, film.posterUrl)
    }

    Card(
        modifier = Modifier
            .width(90.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(0.5.dp, FilmverseBorder.copy(alpha = 0.7f)),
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
                tint = FilmverseOffWhite.copy(alpha = 0.2f),
                modifier = Modifier.size(22.dp)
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





