package com.example.filmversefe.ui.screens

import android.content.Intent
import android.widget.Toast

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.filmversefe.data.model.UserReview
import com.example.filmversefe.ui.components.FilmverseErrorState
import com.example.filmversefe.ui.components.ReviewListSkeleton
import com.example.filmversefe.ui.theme.*
import com.example.filmversefe.ui.utils.ImageLoaderUtils
import com.example.filmversefe.ui.viewmodel.UserReviewsViewModel

@Composable
fun ReviewScreen(
    viewModel: UserReviewsViewModel,
    userId: String? = null,
    userName: String? = null,
    onBackClick: () -> Unit,
    onFilmClick: (String) -> Unit = {},
    onEditReview: (filmId: String, filmTitle: String) -> Unit = { _, _ -> }
) {
    val reviews = viewModel.reviews
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage
    val isDataForTargetUser = viewModel.currentLoadedUserId == (userId ?: "")

    var selectedReview by remember { mutableStateOf<UserReview?>(null) }

    LaunchedEffect(userId) {
        viewModel.loadReviews(userId)
    }

    val screenTitle = if (!userName.isNullOrBlank()) "$userName Review" else "Reviews"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        // Top Bar: sama persis seperti WatchedScreen (tidak diubah)
        Box(
            modifier = Modifier
                .fillMaxWidth()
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
                text = screenTitle,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 0.2.sp,
                    color = FilmverseLightGray,
                    textAlign = TextAlign.Center
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 48.dp)
            )
        }

        HorizontalDivider(
            color = FilmverseBorder.copy(alpha = 0.5f),
            thickness = 0.5.dp
        )

        // Konten Utama
        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            when {
                // 1. Loading State (Shimmer skeleton menyerupai bentuk item)
                isLoading || !isDataForTargetUser -> {
                    ReviewListSkeleton(modifier = Modifier.fillMaxSize())
                }

                // 2. Error State dengan tombol coba lagi
                errorMessage != null -> {
                    FilmverseErrorState(
                        message = errorMessage,
                        onRetry = { viewModel.retryLoad() },
                        onBack = onBackClick
                    )
                }

                // 3. Empty State jika belum ada review dari user
                reviews.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.RateReview,
                                contentDescription = null,
                                tint = FilmverseOffWhite.copy(alpha = 0.3f),
                                modifier = Modifier.size(56.dp)
                            )
                            Text(
                                text = "No reviews yet",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Normal,
                                color = FilmverseOffWhite.copy(alpha = 0.8f)
                            )
                            Text(
                                text = "Reviews you write about films will appear here.",
                                fontSize = 13.sp,
                                color = FilmverseOffWhite.copy(alpha = 0.45f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // 4. List Review (Letterboxd Style sesuai gambar referensi)
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(reviews, key = { it.id }) { review ->
                            ReviewItemRow(
                                review = review,
                                onClick = {
                                    if (review.filmId.isNotBlank()) {
                                        onFilmClick(review.filmId)
                                    } else {
                                        selectedReview = review
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialog Detail Review (opsional untuk opsi hapus review jika dibuka)
    val context = androidx.compose.ui.platform.LocalContext.current
    selectedReview?.let { review ->
        ReviewDetailDialog(
            review = review,
            onDismiss = { selectedReview = null },
            onViewFilm = {
                selectedReview = null
                if (review.filmId.isNotBlank()) {
                    onFilmClick(review.filmId)
                }
            },
            onEdit = if (userId == null) {
                {
                    selectedReview = null
                    onEditReview(review.filmId, review.filmTitle)
                }
            } else null,
            onShare = {
                val shareText = "\"${review.filmTitle}\" — ${review.rating}/5 on FilmVerse\n" +
                    (review.reviewText.ifBlank { "Check it out on FilmVerse" }) +
                    "\nfilmverse://film/${review.filmId}"
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share review"))
            },
            onDelete = if (userId == null) {
                {
                    viewModel.deleteReview(review.id, review.filmId)
                    selectedReview = null
                }
            } else null
        )
    }
}

/**
 * Item Review individual (kompak agar muat 4 review per layar tanpa terpotong):
 * 1. Baris judul film tebal + tahun format "(2024)"
 * 2. Baris bintang dari rating pengguna (WatchedStarRating)
 * 3. Baris isi: 2 kolom (poster kiri lebar 46dp, teks review kanan max 3 baris)
 * 4. Garis pemisah tipis di bawah setiap item
 */
@Composable
private fun ReviewItemRow(
    review: UserReview,
    onClick: () -> Unit
) {
    val posterWidth = 46.dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        // 1. Baris Judul Film & Tahun format "(2024)"
        val yearFormatted = if (!review.releaseYear.isNullOrBlank()) {
            val cleanYear = review.releaseYear.trim().removeSurrounding("(", ")")
            if (cleanYear.isNotBlank()) " ($cleanYear)" else ""
        } else ""

        val annotatedTitle = buildAnnotatedString {
            withStyle(
                SpanStyle(
                    color = FilmverseOffWhite,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold
                )
            ) {
                append(review.filmTitle.ifBlank { "Untitled Film" })
            }
            if (yearFormatted.isNotBlank()) {
                withStyle(
                    SpanStyle(
                        color = FilmverseOffWhite.copy(alpha = 0.5f),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Normal
                    )
                ) {
                    append(yearFormatted)
                }
            }
        }

        Text(
            text = annotatedTitle,
            lineHeight = 17.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )

        // 2. Baris Bintang (reuse WatchedStarRating dari WatchedScreen)
        WatchedStarRating(
            rating = review.rating,
            starSize = 9.5.dp,
            modifier = Modifier.padding(top = 1.dp, bottom = 4.dp)
        )

        // 3. Baris Isi: Dua kolom bersebelahan
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Kolom Kiri: Poster Film (portrait 2:3, sudut sedikit membulat, border tipis)
            Box(
                modifier = Modifier
                    .width(posterWidth)
                    .aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(3.dp))
                    .background(FilmverseDarkSlateGray)
                    .border(0.6.dp, FilmverseBorder.copy(alpha = 0.6f), RoundedCornerShape(3.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Movie,
                    contentDescription = null,
                    tint = FilmverseOffWhite.copy(alpha = 0.2f),
                    modifier = Modifier.size(20.dp)
                )

                if (!review.filmPoster.isNullOrBlank()) {
                    AsyncImage(
                        model = ImageLoaderUtils.normalizeUrl(review.filmPoster),
                        contentDescription = review.filmTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Kolom Kanan: Teks review (maksimal 3 baris + ellipsis)
            if (review.reviewText.isNotBlank()) {
                Text(
                    text = review.reviewText,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFFD1D5DB),
                    lineHeight = 15.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // 4. Garis pemisah tipis
        HorizontalDivider(
            color = FilmverseBorder.copy(alpha = 0.45f),
            thickness = 0.5.dp
        )
    }
}

@Composable
private fun ReviewDetailDialog(
    review: UserReview,
    onDismiss: () -> Unit,
    onViewFilm: () -> Unit,
    onEdit: (() -> Unit)? = null,
    onShare: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = FilmverseDarkSlateGray),
            border = androidx.compose.foundation.BorderStroke(1.dp, FilmverseBorder.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 54.dp, height = 80.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(FilmverseMidnightBlack),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Movie,
                            contentDescription = null,
                            tint = FilmverseOffWhite.copy(alpha = 0.2f),
                            modifier = Modifier.size(24.dp)
                        )
                        if (!review.filmPoster.isNullOrBlank()) {
                            AsyncImage(
                                model = ImageLoaderUtils.normalizeUrl(review.filmPoster),
                                contentDescription = review.filmTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = review.filmTitle,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = FilmverseOffWhite
                        )
                        WatchedStarRating(rating = review.rating)
                        Text(
                            text = review.createdAt,
                            fontSize = 11.sp,
                            color = FilmverseOffWhite.copy(alpha = 0.4f)
                        )
                    }
                }

                HorizontalDivider(color = FilmverseBorder.copy(alpha = 0.5f), thickness = 0.5.dp)

                if (review.reviewText.isNotBlank()) {
                    Text(
                        text = review.reviewText,
                        fontSize = 14.sp,
                        color = FilmverseOffWhite.copy(alpha = 0.85f),
                        lineHeight = 20.sp
                    )
                    HorizontalDivider(color = FilmverseBorder.copy(alpha = 0.5f), thickness = 0.5.dp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        if (onEdit != null) {
                            IconButton(onClick = onEdit) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "Edit review",
                                    tint = FilmverseOffWhite.copy(alpha = 0.8f)
                                )
                            }
                        }
                        if (onDelete != null) {
                            IconButton(onClick = onDelete) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Delete review",
                                    tint = FilmverseCrimsonRed
                                )
                            }
                        }
                        if (onShare != null) {
                            IconButton(onClick = onShare) {
                                Icon(
                                    imageVector = Icons.Filled.Share,
                                    contentDescription = "Share review",
                                    tint = FilmverseOffWhite.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = onDismiss) {
                            Text("Close", color = FilmverseOffWhite.copy(alpha = 0.6f))
                        }
                        Button(
                            onClick = onViewFilm,
                            colors = ButtonDefaults.buttonColors(containerColor = FilmverseCrimsonRed),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Lihat Film", color = FilmverseOffWhite, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}
