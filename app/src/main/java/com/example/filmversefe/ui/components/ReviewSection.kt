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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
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

/** Hijau Letterboxd untuk bintang rating */
val ReviewGreen = Color(0xFF00E054)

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
    isLoggedIn: Boolean,
    onRequireLogin: () -> Unit,
    onSubmitReview: (rating: Float, text: String, onDone: () -> Unit) -> Unit,
    isSubmitting: Boolean,
    submitError: String?,
    onClearError: () -> Unit,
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
        // Section Header: "Popular Reviews" (Title Case, no uppercase transform)
        Text(
            text = "Popular Reviews",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = FilmverseLightGray.copy(alpha = 0.7f),
            letterSpacing = 0.5.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Daftar review atau empty state "None Review"
        if (reviews.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                // Persis style "No movies found" pada SearchScreen
                Text(
                    text = "None Review",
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
                    ReviewItemRow(review = review)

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

        // Tombol "Show Review" jika review > 3
        if (totalReviews > 3 || reviews.size > 3) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showAllReviewsSheet = true }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Show Review",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = FilmverseOffWhite.copy(alpha = 0.85f),
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
        }

        // Tombol "Add Review" / "Edit Review" di bawah Show Review (tanpa border, outline, badge)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    if (!isLoggedIn) {
                        onRequireLogin()
                    } else {
                        showAddReviewSheet = true
                    }
                }
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (userReview != null) "Edit Review" else "Add Review",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = FilmverseCrimsonRed,
                letterSpacing = 0.5.sp
            )
        }
    }

    // Modal Sheet: Semua Review ("Show Review")
    if (showAllReviewsSheet) {
        AllReviewsModal(
            reviews = reviews,
            onDismiss = { showAllReviewsSheet = false }
        )
    }

    // Modal Sheet: Form Tambah/Ubah Review
    if (showAddReviewSheet) {
        AddReviewModal(
            initialRating = userReview?.rating ?: 0f,
            initialText = userReview?.reviewText ?: "",
            isEdit = userReview != null,
            isSubmitting = isSubmitting,
            onDismiss = { showAddReviewSheet = false },
            onSubmit = { rating, text ->
                onSubmitReview(rating, text) {
                    showAddReviewSheet = false
                    Toast.makeText(context, "Review saved", Toast.LENGTH_SHORT).show()
                }
            }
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
    modifier: Modifier = Modifier
) {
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
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = FilmverseMidnightBlack,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 36.dp)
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
                        text = "None Review",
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
                        ReviewItemRow(review = review)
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
 * 3. Tombol "Post" baru aktif setelah bintang dipilih dan teks review tidak kosong.
 * 4. Tombol tidak memakai border, outline, atau badge.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddReviewModal(
    initialRating: Float,
    initialText: String,
    isEdit: Boolean,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (Float, String) -> Unit
) {
    var selectedRating by remember { mutableFloatStateOf(initialRating) }
    var reviewText by remember { mutableStateOf(initialText) }

    ModalBottomSheet(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        containerColor = FilmverseMidnightBlack,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 36.dp),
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

                IconButton(
                    onClick = onDismiss,
                    enabled = !isSubmitting
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = FilmverseLightGray
                    )
                }
            }

            // 1. Selector Rating Bintang (Kelipatan 0.5: 0.5 sampai 5.0)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (selectedRating > 0f) {
                        "Rating: ${formatStars(selectedRating)} ($selectedRating)"
                    } else {
                        "Select Rating to Begin"
                    },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (selectedRating > 0f) ReviewGreen else FilmverseLightGray
                )

                StarRatingInteractivePicker(
                    rating = selectedRating,
                    onRatingSelected = { selectedRating = it }
                )
            }

            // 2. Input Teks Review (Hanya aktif jika rating sudah dipilih)
            val isTextEnabled = selectedRating > 0f && !isSubmitting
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
                    focusedBorderColor = FilmverseCrimsonRed,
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

            // 3. Tombol "Post" (Polos tanpa border/badge/outline, aktif jika rating > 0 dan teks tidak kosong)
            val canPost = selectedRating > 0f && reviewText.trim().isNotEmpty() && !isSubmitting

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (canPost) FilmverseCrimsonRed.copy(alpha = 0.15f) else Color.Transparent
                    )
                    .clickable(enabled = canPost) {
                        onSubmit(selectedRating, reviewText.trim())
                    }
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isSubmitting) {
                    ButtonShimmerText(
                        text = "Posting...",
                        color = FilmverseCrimsonRed
                    )
                } else {
                    Text(
                        text = "Post",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (canPost) FilmverseCrimsonRed else FilmverseLightGray.copy(alpha = 0.35f),
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}

/**
 * Interactive star picker supporting half stars (0.5 to 5.0)
 * Menampilkan 5 bintang interaktif yang bisa diklik kiri (setengah) atau kanan (penuh),
 * serta baris chip cepat untuk memudahkan pengguna di layar sentuh.
 */
@Composable
fun StarRatingInteractivePicker(
    rating: Float,
    onRatingSelected: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
    ) {
        // 5 Star Buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 1..5) {
                val fullStarThreshold = i.toFloat()
                val halfStarThreshold = i - 0.5f

                val isFull = rating >= fullStarThreshold
                val isHalf = rating >= halfStarThreshold && !isFull

                Row(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable {
                            // Toggle: jika diklik saat ini full -> jadi half, jika half -> jadi full
                            if (rating == fullStarThreshold) {
                                onRatingSelected(halfStarThreshold)
                            } else if (rating == halfStarThreshold) {
                                onRatingSelected(fullStarThreshold)
                            } else {
                                onRatingSelected(fullStarThreshold)
                            }
                        },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (isFull) "★" else if (isHalf) "½" else "☆",
                        fontSize = if (isHalf) 20.sp else 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isFull || isHalf) ReviewGreen else FilmverseLightGray.copy(alpha = 0.35f)
                    )
                }
            }
        }

        // Quick Selector Chips (0.5, 1.0, 1.5, 2.0, 2.5, 3.0, 3.5, 4.0, 4.5, 5.0)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val ratingOptions = listOf(0.5f, 1.0f, 1.5f, 2.0f, 2.5f, 3.0f, 3.5f, 4.0f, 4.5f, 5.0f)
            ratingOptions.forEach { opt ->
                val isSelected = rating == opt
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable { onRatingSelected(opt) }
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (opt % 1f == 0f) "${opt.toInt()}★" else "${opt.toInt()}½",
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) ReviewGreen else FilmverseLightGray.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}
