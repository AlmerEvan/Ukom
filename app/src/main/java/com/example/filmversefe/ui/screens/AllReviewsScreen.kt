package com.example.filmversefe.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.border
import coil.compose.AsyncImage
import android.content.Intent
import android.widget.Toast
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.LocalContext
import com.example.filmversefe.data.repository.AccountRepository
import com.example.filmversefe.data.model.FilmReview
import com.example.filmversefe.ui.components.FilmverseErrorState
import com.example.filmversefe.ui.components.StarGold
import com.example.filmversefe.ui.components.formatStars
import com.example.filmversefe.ui.theme.FilmverseBorder
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseDarkSlateGray
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.theme.FilmverseSurfaceVariant
import kotlinx.coroutines.launch
import com.example.filmversefe.ui.utils.ImageLoaderUtils
import com.example.filmversefe.ui.viewmodel.AllReviewsViewModel

/**
 * Screen "See all" review film (dibuka dari section Viewer Review).
 *
 * Layout mengikuti daftar review gaya Letterboxd:
 * - Top bar dengan tombol kembali + judul film
 * - Tab Popular / Friends / You / Liked dengan garis indikator merah di bawah tab aktif
 * - Baris review: avatar, nama, bintang di kanan, teks review di bawahnya
 */
@Composable
fun AllReviewsScreen(
    filmId: String,
    filmTitle: String,
    viewModel: AllReviewsViewModel,
    onOpenComments: (Long) -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    val reviews = viewModel.reviews
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = remember { listOf("Popular", "Friends", "You", "Liked") }

    LaunchedEffect(filmId) {
        viewModel.load(filmId)
    }

    val currentUserId = viewModel.userReview?.userId

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val accountRepository = remember { AccountRepository() }
    var reportTarget by remember { mutableStateOf<FilmReview?>(null) }
    var isReporting by remember { mutableStateOf(false) }

    val visibleReviews = remember(reviews, selectedTab, viewModel.followingIds, currentUserId) {
        when (selectedTab) {
            0 -> reviews.sortedWith(compareByDescending<FilmReview> { it.likesCount }.thenByDescending { it.id })
            1 -> reviews.filter { it.userId in viewModel.followingIds }
            2 -> reviews.filter { currentUserId != null && it.userId == currentUserId }
            else -> reviews.filter { it.isLiked }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
            .statusBarsPadding()
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = FilmverseOffWhite
                )
            }

            Text(
                text = filmTitle.ifBlank { "Reviews" },
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = FilmverseOffWhite
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 16.dp)
            )
        }

        // Tabs dengan indikator garis merah
        Row(modifier = Modifier.fillMaxWidth()) {
            tabs.forEachIndexed { index, label ->
                val isSelected = selectedTab == index

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedTab = index },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = label,
                        fontSize = 14.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (isSelected) FilmverseOffWhite else FilmverseLightGray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 12.dp, bottom = 10.dp)
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.5f)
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (isSelected) FilmverseCrimsonRed else androidx.compose.ui.graphics.Color.Transparent)
                    )
                }
            }
        }

        HorizontalDivider(
            color = FilmverseBorder.copy(alpha = 0.5f),
            thickness = 0.5.dp
        )

        Box(modifier = Modifier.fillMaxSize()) {
            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = FilmverseCrimsonRed,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                errorMessage != null -> {
                    FilmverseErrorState(
                        message = errorMessage,
                        onRetry = { viewModel.load(filmId, force = true) },
                        onBack = onBackClick
                    )
                }

                visibleReviews.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when (selectedTab) {
                                1 -> "No reviews from people you follow yet."
                                2 -> "You have not reviewed this film yet."
                                3 -> "No liked reviews yet."
                                else -> "No Review"
                            },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Light,
                            color = FilmverseLightGray
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(visibleReviews, key = { it.id }) { review ->
                            ReviewFeedRow(
                                review = review,
                                isOwn = currentUserId != null && review.userId == currentUserId,
                                onReport = { reportTarget = review },
                                onComment = { onOpenComments(review.id) },
                                onShare = {
                                    val shareText = buildString {
                                        append(review.userName)
                                        append(" reviewed \"")
                                        append(filmTitle)
                                        append("\" on FilmVerse")
                                        if (review.reviewText.isNotBlank()) {
                                            append(": \"")
                                            append(review.reviewText)
                                            append("\"")
                                        }
                                        append("\nfilmverse://film/")
                                        append(filmId)
                                    }
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share review"))
                                }
                            )
                            HorizontalDivider(
                                color = FilmverseBorder.copy(alpha = 0.35f),
                                thickness = 0.5.dp
                            )
                        }
                    }
                }
            }
        }
    }

    val target = reportTarget
    if (target != null) {
        val reasons = listOf(
            "Spam" to "spam",
            "Offensive content" to "offensive",
            "Contains spoilers" to "spoiler",
            "Other" to "other"
        )
        AlertDialog(
            onDismissRequest = { if (!isReporting) reportTarget = null },
            containerColor = FilmverseDarkSlateGray,
            title = {
                Text(
                    text = "Report review",
                    color = FilmverseOffWhite,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    reasons.forEach { (label, value) ->
                        Text(
                            text = label,
                            color = FilmverseOffWhite,
                            fontSize = 14.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !isReporting) {
                                    isReporting = true
                                    scope.launch {
                                        accountRepository.reportReview(target.id.toInt(), value)
                                            .onSuccess {
                                                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                                            }
                                            .onFailure {
                                                Toast.makeText(
                                                    context,
                                                    it.message ?: "Could not send report.",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        isReporting = false
                                        reportTarget = null
                                    }
                                }
                                .padding(vertical = 10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { reportTarget = null }, enabled = !isReporting) {
                    Text("Close", color = FilmverseLightGray)
                }
            }
        )
    }
}

/**
 * Satu baris review pada feed "See all": avatar di kiri, nama + bintang di kanan atas,
 * teks review di bawah nama.
 */
@Composable
private fun ReviewFeedRow(
    review: FilmReview,
    isOwn: Boolean = false,
    onReport: () -> Unit = {},
    onShare: () -> Unit = {},
    onComment: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(FilmverseSurfaceVariant)
                .border(0.8.dp, FilmverseBorder.copy(alpha = 0.6f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            val avatarUrl = review.avatarUrl
            if (!avatarUrl.isNullOrBlank()) {
                AsyncImage(
                    model = ImageLoaderUtils.normalizeUrl(avatarUrl),
                    contentDescription = review.userName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            } else {
                Text(
                    text = review.userName.take(1).uppercase(),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = FilmverseOffWhite
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = review.userName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = FilmverseOffWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (review.rating > 0f) {
                    Text(
                        text = formatStars(review.rating),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = StarGold,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }

            if (review.reviewText.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = review.reviewText,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = FilmverseOffWhite.copy(alpha = 0.75f)
                )
            }

            Row(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Komentar: ikon dengan jumlah, sejajar dengan aksi lain
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.clickable(onClick = onComment)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = "Comments",
                        tint = FilmverseLightGray.copy(alpha = 0.7f),
                        modifier = Modifier.size(14.dp)
                    )
                    if (review.commentsCount > 0) {
                        Text(
                            text = "${review.commentsCount}",
                            fontSize = 11.sp,
                            color = FilmverseLightGray.copy(alpha = 0.7f)
                        )
                    }
                }

                Text(
                    text = "Share",
                    fontSize = 11.sp,
                    color = FilmverseLightGray.copy(alpha = 0.7f),
                    modifier = Modifier.clickable(onClick = onShare)
                )
                if (!isOwn) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable(onClick = onReport)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Flag,
                            contentDescription = "Report review",
                            tint = FilmverseLightGray.copy(alpha = 0.7f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}
