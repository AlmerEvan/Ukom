package com.example.filmversefe.ui.components

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.filmversefe.data.local.UserPreferences
import com.example.filmversefe.data.model.FilmReview
import com.example.filmversefe.ui.theme.*

/** Emas/Kuning untuk bintang rating */
val StarGold = Color(0xFFFFC107)

/** Hijau Letterboxd untuk kompatibilitas */
val ReviewGreen = StarGold

/**
 * Format rating bintang menjadi string unicode:
 * Misal 4.0 -> "★★★★", 3.5 -> "★★★½"
 */
fun formatStars(rating: Float): String {
    val clamped = rating.coerceIn(0.5f, 5.0f)
    val fullStars = clamped.toInt()
    val hasHalf = (clamped - fullStars) >= 0.4f
    val starsBuilder = StringBuilder()
    repeat(fullStars) { starsBuilder.append("★") }
    if (hasHalf) {
        starsBuilder.append("½")
    }
    return starsBuilder.toString()
}

/**
 * Section Review pada Movie Details
 */
@Composable
fun ReviewSection(
    filmId: String,
    reviews: List<FilmReview>,
    totalReviews: Int,
    userReview: FilmReview?,
    userRating: Float = userReview?.rating ?: 0f,
    onRatingChanged: ((Float) -> Unit)? = null,
    isLoggedIn: Boolean,
    onRequireLogin: () -> Unit,
    onSubmitReview: (rating: Float, text: String, onDone: () -> Unit) -> Unit,
    isSubmitting: Boolean,
    submitError: String?,
    onClearError: () -> Unit,
    onDeleteReview: ((onDone: () -> Unit) -> Unit)? = null,
    isDeleting: Boolean = false,
    onLikeReview: ((Long) -> Unit)? = null,
    onCommentClick: ((Long) -> Unit)? = null,
    currentUserId: String? = null,
    onSeeAllReviews: (() -> Unit)? = null,
    onWriteReview: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showAddReviewSheet by remember { mutableStateOf(false) }
    var showAllReviewsSheet by remember { mutableStateOf(false) }

    LaunchedEffect(submitError) {
        if (!submitError.isNullOrBlank()) {
            Toast.makeText(context, submitError, Toast.LENGTH_LONG).show()
            onClearError()
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        // Section Header: "Viewer Review" with the Add / Edit Review action aligned to the heading
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Viewer Review",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = FilmverseOffWhite
            )

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        when {
                            !isLoggedIn -> onRequireLogin()
                            onWriteReview != null -> onWriteReview()
                            else -> showAddReviewSheet = true
                        }
                    }
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = if (userReview != null) Icons.Default.Edit else Icons.Default.Add,
                    contentDescription = null,
                    tint = FilmverseCrimsonRed,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (userReview != null) "Edit Review" else "Add Review",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = FilmverseCrimsonRed
                )
            }
        }

        // Daftar review atau empty state "No Review"
        if (reviews.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No Review",
                    style = MaterialTheme.typography.headlineMedium,
                    color = FilmverseLightGray,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 0.2.sp
                )
            }
        } else {
            // Maksimal 3 review di section utama
            val displayReviews = reviews.take(3)
            Column(modifier = Modifier.fillMaxWidth()) {
                displayReviews.forEachIndexed { index, review ->
                    ReviewItemRow(
                        review = review,
                        onLikeClick = {
                            if (!isLoggedIn) {
                                onRequireLogin()
                            } else {
                                onLikeReview?.invoke(review.id)
                            }
                        },
                        onCommentClick = {
                            if (!isLoggedIn) {
                                onRequireLogin()
                            } else {
                                onCommentClick?.invoke(review.id)
                            }
                        },
                        showReport = isLoggedIn &&
                            (currentUserId.isNullOrBlank() || review.userId != currentUserId)
                    )

                    if (index < displayReviews.lastIndex) {
                        HorizontalDivider(
                            color = FilmverseBorder.copy(alpha = 0.35f),
                            thickness = 0.5.dp,
                            modifier = Modifier.padding(vertical = 14.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Tombol "Show Review" jika review > 3 (font, ukuran, weight sama dengan "No Review")
        if (totalReviews > 3 || reviews.size > 3) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (onSeeAllReviews != null) {
                            onSeeAllReviews()
                        } else {
                            showAllReviewsSheet = true
                        }
                    }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Show Review",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 0.2.sp,
                    color = FilmverseOffWhite.copy(alpha = 0.85f)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }

    // Modal Sheet: Semua Review ("Show Review")
    if (showAllReviewsSheet) {
        AllReviewsModal(
            reviews = reviews,
            onLikeClick = { reviewId ->
                if (!isLoggedIn) {
                    onRequireLogin()
                } else {
                    onLikeReview?.invoke(reviewId)
                }
            },
            onCommentClick = { reviewId ->
                if (!isLoggedIn) {
                    onRequireLogin()
                } else {
                    onCommentClick?.invoke(reviewId)
                }
            },
            currentUserId = currentUserId,
            isLoggedIn = isLoggedIn,
            onDismiss = { showAllReviewsSheet = false }
        )
    }

    // Modal Sheet: Form Tambah/Ubah Review
    if (showAddReviewSheet) {
        val effectiveInitialRating = if (userRating > 0f) userRating else (userReview?.rating ?: 0f)
        AddReviewModal(
            initialRating = effectiveInitialRating,
            initialText = userReview?.reviewText ?: "",
            isEdit = userReview != null,
            isSubmitting = isSubmitting,
            isDeleting = isDeleting,
            onDismiss = { showAddReviewSheet = false },
            onRatingChanged = onRatingChanged,
            onSubmit = { rating, text ->
                onSubmitReview(rating, text) {
                    showAddReviewSheet = false
                    Toast.makeText(context, "Review saved", Toast.LENGTH_SHORT).show()
                }
            },
            onDelete = if (onDeleteReview != null) {
                {
                    onDeleteReview {
                        showAddReviewSheet = false
                        Toast.makeText(context, "Review deleted", Toast.LENGTH_SHORT).show()
                    }
                }
            } else null
        )
    }
}

/**
 * Satu baris item review sesuai gambar referensi:
 * - Avatar bulat di kiri
 * - Nama bold di baris atas
 * - Bintang rating hijau di kanan atas
 * - Teks review di bawah nama
 */
@Composable
fun ReviewItemRow(
    review: FilmReview,
    onLikeClick: (() -> Unit)? = null,
    onCommentClick: (() -> Unit)? = null,
    showReport: Boolean = false,
    modifier: Modifier = Modifier
) {
    var showReportDialog by remember { mutableStateOf(false) }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Avatar bulat
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color(0xFF222834)),
            contentAlignment = Alignment.Center
        ) {
            if (!review.avatarUrl.isNullOrBlank()) {
                AsyncImage(
                    model = review.avatarUrl,
                    contentDescription = review.userName,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = "Avatar",
                    tint = FilmverseLightGray.copy(alpha = 0.6f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Konten review
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Baris Atas: Nama (bold) + Bintang Hijau (kanan)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = review.userName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = FilmverseOffWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Bintang rating hijau (Letterboxd green)
                Text(
                    text = formatStars(review.rating),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = ReviewGreen,
                    letterSpacing = 1.sp
                )
            }

            // Teks review
            Text(
                text = review.reviewText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = FilmverseOffWhite.copy(alpha = 0.85f),
                lineHeight = 20.sp
            )

            // Baris aksi review: like, komentar, report (semua ikon 16dp, sejajar)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(top = 6.dp)
            ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable(enabled = onLikeClick != null) { onLikeClick?.invoke() }
                    .padding(vertical = 4.dp)
            ) {
                Icon(
                    imageVector = if (review.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Like",
                    tint = if (review.isLiked) FilmverseCrimsonRed else Color(0xFF8E8E93),
                    modifier = Modifier.size(16.dp)
                )

                if (review.likesCount > 0) {
                    Text(
                        text = "${review.likesCount}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (review.isLiked) FilmverseCrimsonRed else Color(0xFF8E8E93)
                    )
                }
            }

            // Komentar review (ikon di baris yang sama dengan like)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable(enabled = onCommentClick != null) { onCommentClick?.invoke() }
                    .padding(vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.ChatBubbleOutline,
                    contentDescription = "Comments",
                    tint = Color(0xFF8E8E93),
                    modifier = Modifier.size(16.dp)
                )
                if (review.commentsCount > 0) {
                    Text(
                        text = "${review.commentsCount}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF8E8E93)
                    )
                }
            }

            // Laporkan review
            if (showReport) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable { showReportDialog = true }
                        .padding(vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Flag,
                        contentDescription = "Report review",
                        tint = Color(0xFF8E8E93),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            }

            if (showReportDialog) {
                ReviewReportDialog(
                    reviewId = review.id.toInt(),
                    onDismiss = { showReportDialog = false }
                )
            }
        }
    }
}

/**
 * Modal Bottom Sheet untuk menampilkan semua review ("Show Review")
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllReviewsModal(
    reviews: List<FilmReview>,
    onLikeClick: ((Long) -> Unit)? = null,
    onCommentClick: ((Long) -> Unit)? = null,
    currentUserId: String? = null,
    isLoggedIn: Boolean = true,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = FilmverseDarkSlateGray,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "All Reviews",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = FilmverseOffWhite
                )

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = FilmverseLightGray
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (reviews.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No Review",
                        style = MaterialTheme.typography.headlineMedium,
                        color = FilmverseLightGray,
                        fontWeight = FontWeight.Light,
                        letterSpacing = 0.2.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(reviews, key = { it.id }) { review ->
                        ReviewItemRow(
                            review = review,
                            onLikeClick = { onLikeClick?.invoke(review.id) },
                            onCommentClick = { onCommentClick?.invoke(review.id) },
                            showReport = isLoggedIn &&
                                (currentUserId.isNullOrBlank() || review.userId != currentUserId)
                        )
                        HorizontalDivider(
                            color = FilmverseBorder.copy(alpha = 0.35f),
                            thickness = 0.5.dp,
                            modifier = Modifier.padding(top = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Modal Bottom Sheet untuk Form Add Review / Edit Review
 * Aturan flow:
 * 1. User wajib memilih bintang dulu (0.5 - 5.0).
 * 2. Kolom teks review baru aktif setelah bintang dipilih.
 * 3. Tombol "Post" polos tanpa border/badge/outline, font & weight sama dengan No Review.
 * 4. Mode Edit menampilkan icon sampah (Delete) di header.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddReviewModal(
    initialRating: Float,
    initialText: String,
    isEdit: Boolean,
    isSubmitting: Boolean,
    isDeleting: Boolean = false,
    onDismiss: () -> Unit,
    onRatingChanged: ((Float) -> Unit)? = null,
    onSubmit: (Float, String) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedRating by remember { mutableFloatStateOf(initialRating) }
    var reviewText by remember { mutableStateOf(initialText) }

    ModalBottomSheet(
        onDismissRequest = { if (!isSubmitting && !isDeleting) onDismiss() },
        sheetState = sheetState,
        containerColor = FilmverseDarkSlateGray,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Header Baris
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEdit) "Edit Review" else "Add Review",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = FilmverseOffWhite
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isEdit && onDelete != null) {
                        IconButton(
                            onClick = { onDelete.invoke() },
                            enabled = !isSubmitting && !isDeleting
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = FilmverseCrimsonRed
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        enabled = !isSubmitting && !isDeleting
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = FilmverseLightGray
                        )
                    }
                }
            }

            // 1. Selector Rating Bintang (center tengah, komponen shared FilmverseStarRatingPicker)
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                FilmverseStarRatingPicker(
                    rating = selectedRating,
                    onRatingChanged = {
                        selectedRating = it
                        onRatingChanged?.invoke(it)
                    }
                )
            }

            // 2. Input Teks Review (Hanya aktif jika rating sudah dipilih)
            val isTextEnabled = selectedRating > 0f && !isSubmitting && !isDeleting
            OutlinedTextField(
                value = reviewText,
                onValueChange = { reviewText = it },
                enabled = isTextEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                placeholder = {
                    Text(
                        text = if (selectedRating > 0f) {
                            "Write your review..."
                        } else {
                            "Please select rating stars first..."
                        },
                        color = FilmverseLightGray.copy(alpha = 0.5f)
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = FilmverseLightGray.copy(alpha = 0.5f), // Abu netral, TIDAK merah saat fokus/mengetik
                    unfocusedBorderColor = FilmverseBorder,
                    disabledBorderColor = FilmverseBorder.copy(alpha = 0.2f),
                    focusedTextColor = FilmverseOffWhite,
                    unfocusedTextColor = FilmverseOffWhite,
                    disabledTextColor = FilmverseOffWhite.copy(alpha = 0.3f),
                    focusedContainerColor = Color(0xFF161B22),
                    unfocusedContainerColor = Color(0xFF161B22),
                    disabledContainerColor = Color(0xFF10141A)
                ),
                shape = RoundedCornerShape(12.dp)
            )

            // 3. Tombol "Post" (Polos tanpa border/badge/outline, font & weight sama dengan No Review)
            val canPost = selectedRating > 0f && reviewText.trim().isNotEmpty() && !isSubmitting && !isDeleting

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = canPost) {
                        onSubmit(selectedRating, reviewText.trim())
                    }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row( // DIUBAH
                    horizontalArrangement = Arrangement.Center, // DIUBAH
                    verticalAlignment = Alignment.CenterVertically // DIUBAH
                ) {
                    if (isSubmitting) { // DIUBAH
                        ButtonLoadingSpinner() // BARU: spinner putih 16dp berputar di kiri teks
                        Spacer(modifier = Modifier.width(8.dp)) // BARU: jarak 8dp
                    }
                    Text( // DIUBAH: teks statis "Post" tanpa animasi titik dan tanpa perubahan alpha
                        text = "Post",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Light,
                        letterSpacing = 0.2.sp,
                        color = if (canPost || isSubmitting) FilmverseCrimsonRed else FilmverseLightGray.copy(alpha = 0.35f)
                    )
                }
            }
        }
    }
}

/**
 * Interactive star picker supporting half stars (0.5 to 5.0).
 * Menggunakan shared component FilmverseStarRatingPicker.
 */
@Composable
fun StarRatingInteractivePicker(
    rating: Float,
    onRatingSelected: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    FilmverseStarRatingPicker(
        rating = rating,
        onRatingChanged = onRatingSelected,
        modifier = modifier
    )
}
