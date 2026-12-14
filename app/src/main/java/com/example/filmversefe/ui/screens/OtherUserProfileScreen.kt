package com.example.filmversefe.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.filmversefe.data.model.OtherUserProfile
import com.example.filmversefe.data.model.SocialUser
import com.example.filmversefe.ui.components.FilmverseErrorState
import com.example.filmversefe.ui.components.rememberShimmerBrush
import com.example.filmversefe.ui.components.SocialReportDialog
import com.example.filmversefe.ui.components.SocialUserOptionsSheet
import com.example.filmversefe.ui.theme.*
import com.example.filmversefe.ui.viewmodel.OtherUserProfileViewModel

/**
 * Screen Profil Pengguna Lain
 *
 * Menggunakan layout ProfileScreen (header avatar + name, stat cards, text list),
 * Menghilangkan tombol Edit Profile, My Tickets, Setting, dan Log Out,
 * dan menambahkan tombol Follow/Following toggle di header.
 */
@Composable
fun OtherUserProfileScreen(
    userId: String,
    viewModel: OtherUserProfileViewModel = viewModel(),
    onBackClick: () -> Unit,
    onFavoriteClick: (userId: String, userName: String) -> Unit = { _, _ -> },
    onWatchlistClick: (userId: String, userName: String) -> Unit = { _, _ -> },
    onWatchedClick: (userId: String, userName: String) -> Unit = { _, _ -> },
    onReviewClick: (userId: String, userName: String) -> Unit = { _, _ -> },
    onFollowingClick: (userId: String, userName: String) -> Unit = { _, _ -> },
    onFollowerClick: (userId: String, userName: String) -> Unit = { _, _ -> },
    onListsClick: (userId: String, userName: String) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val profile = viewModel.profile
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage
    val toastMessage = viewModel.toastMessage

    var showOptionsSheet by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }

    LaunchedEffect(userId) {
        viewModel.loadProfile(userId)
    }

    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearToastMessage()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        // Top Bar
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
                text = profile?.name?.ifBlank { profile.username } ?: "Profile",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.2.sp,
                    color = FilmverseLightGray,
                    textAlign = TextAlign.Center
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 48.dp)
            )

            if (profile != null && !profile.isSelf) {
                IconButton(
                    onClick = { showOptionsSheet = true },
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = "Options",
                        tint = FilmverseLightGray
                    )
                }
            }
        }

        HorizontalDivider(
            color = FilmverseBorder.copy(alpha = 0.5f),
            thickness = 0.5.dp
        )

        // Main Content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            when {
                isLoading -> {
                    OtherUserProfileSkeleton()
                }

                errorMessage != null -> {
                    FilmverseErrorState(
                        message = errorMessage,
                        onRetry = { viewModel.loadProfile(userId) },
                        onBack = onBackClick
                    )
                }

                profile != null -> {
                    OtherUserProfileContent(
                        profile = profile,
                        onFollowToggle = { viewModel.toggleFollow() },
                        onFavoriteClick = { onFavoriteClick(profile.id, profile.name) },
                        onWatchlistClick = { onWatchlistClick(profile.id, profile.name) },
                        onWatchedClick = { onWatchedClick(profile.id, profile.name) },
                        onReviewClick = { onReviewClick(profile.id, profile.name) },
                        onFollowingClick = { onFollowingClick(profile.id, profile.name) },
                        onFollowerClick = { onFollowerClick(profile.id, profile.name) },
                        onListsClick = { onListsClick(profile.id, profile.name) }
                    )
                }
            }
        }
    }

    // Bottom Sheet Options & Dialogs
    if (showOptionsSheet && profile != null) {
        val socialUser = SocialUser(
            id = profile.id,
            name = profile.name,
            username = profile.username,
            avatarUrl = profile.avatarUrl,
            bio = profile.bio,
            isFollowing = profile.isFollowing,
            isReported = profile.isReported,
            isSelf = profile.isSelf
        )

        SocialUserOptionsSheet(
            user = socialUser,
            onDismiss = { showOptionsSheet = false },
            onFollowClick = {
                viewModel.toggleFollow()
            },
            onBlockClick = {
                showOptionsSheet = false
                viewModel.blockUser(onComplete = onBackClick)
            },
            onReportClick = {
                showOptionsSheet = false
                showReportDialog = true
            }
        )
    }

    if (showReportDialog && profile != null) {
        val socialUser = SocialUser(
            id = profile.id,
            name = profile.name,
            username = profile.username,
            avatarUrl = profile.avatarUrl
        )
        SocialReportDialog(
            user = socialUser,
            onReportSubmitted = { reason ->
                showReportDialog = false
                viewModel.reportUser(reason)
            },
            onDismiss = { showReportDialog = false }
        )
    }
}

@Composable
private fun OtherUserProfileContent(
    profile: OtherUserProfile,
    onFollowToggle: () -> Unit,
    onFavoriteClick: () -> Unit,
    onWatchlistClick: () -> Unit,
    onWatchedClick: () -> Unit,
    onReviewClick: () -> Unit,
    onFollowingClick: () -> Unit,
    onFollowerClick: () -> Unit,
    onListsClick: () -> Unit = {}
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        // Header (Photo Profile Centered)
        item {
            OtherUserProfileHeader(
                profile = profile
            )
        }

        // Profil private: isi profil disembunyikan sampai permintaan follow disetujui
        if (profile.isLocked) {
            item {
                LockedProfileCard(
                    profile = profile,
                    onFollowToggle = onFollowToggle
                )
            }
            item { Spacer(modifier = Modifier.height(32.dp)) }
            return@LazyColumn
        }

        // 1 & 2. Card Buttons: Favorites & Watchlist (sebaris, 50% masing-masing)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProfileStatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Favorite,
                    title = "Favorites",
                    count = profile.favoriteCount,
                    onClick = onFavoriteClick
                )
                ProfileStatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Bookmark,
                    title = "Watchlist",
                    count = profile.watchlistCount,
                    onClick = onWatchlistClick
                )
            }
        }

        // 3. Compact Card: Watched (My Tickets dihilangkan karena milik pribadi)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp)
            ) {
                MinimalCollectionItem(
                    icon = Icons.Filled.RemoveRedEye,
                    title = "Watched",
                    subtitle = "Films seen and rated (${profile.watchedCount})",
                    onClick = onWatchedClick
                )
            }
        }

        // Divider
        item {
            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                color = FilmverseBorder.copy(alpha = 0.5f),
                thickness = 0.5.dp
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Letterboxd-style text list: Review, Following, Follower (tanpa Setting & Logout)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                ProfileTextMenuItem(
                    title = "Review",
                    count = profile.reviewCount,
                    onClick = onReviewClick
                )
                ProfileTextMenuItem(
                    title = "Following",
                    count = profile.followingCount,
                    onClick = onFollowingClick
                )
                ProfileTextMenuItem(
                    title = "Follower",
                    count = profile.followerCount,
                    onClick = onFollowerClick
                )
                ProfileTextMenuItem(
                    title = "Lists",
                    onClick = onListsClick
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun OtherUserProfileHeader(
    profile: OtherUserProfile
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 28.dp, bottom = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        // Centered Avatar with gradient border
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            FilmverseOffWhite.copy(alpha = 0.2f),
                            Color.Transparent
                        )
                    )
                )
                .padding(1.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Color(0xFF1A1A1A)),
                contentAlignment = Alignment.Center
            ) {
                if (!profile.avatarUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = profile.avatarUrl,
                        contentDescription = profile.name,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = null,
                        tint = FilmverseOffWhite.copy(alpha = 0.6f),
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun OtherUserProfileSkeleton() {
    val brush = rememberShimmerBrush()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        // Avatar circle centered
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 28.dp, bottom = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(brush)
            )
        }

        // 1 & 2. Card Buttons: Favorites & Watchlist
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(90.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(brush)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(90.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(brush)
            )
        }

        // 3. Compact Card: Watched
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp)
                .height(64.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(brush)
        )

        // Divider
        Spacer(modifier = Modifier.height(20.dp))
        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            color = FilmverseBorder.copy(alpha = 0.5f),
            thickness = 0.5.dp
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Text list items: Review, Following, Follower
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            repeat(3) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(100.dp)
                            .height(18.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(brush)
                    )
                    Box(
                        modifier = Modifier
                            .width(32.dp)
                            .height(18.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(brush)
                    )
                }
            }
        }
    }
}

/**
 * Kartu penutup isi profil untuk akun private.
 * Menampilkan penjelasan + tombol Follow / Requested.
 */
@Composable
private fun LockedProfileCard(
    profile: OtherUserProfile,
    onFollowToggle: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(FilmverseOffWhite.copy(alpha = 0.04f))
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Filled.Lock,
            contentDescription = null,
            tint = FilmverseOffWhite.copy(alpha = 0.7f),
            modifier = Modifier.size(32.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "This account is private",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = FilmverseOffWhite,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Follow this account and wait until the request is accepted to see their favorites, watchlist and activity.",
            fontSize = 12.5.sp,
            lineHeight = 18.sp,
            color = FilmverseLightGray,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        val requested = profile.isRequested && !profile.isFollowing
        Button(
            onClick = onFollowToggle,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (requested) FilmverseOffWhite.copy(alpha = 0.12f) else FilmverseCrimsonRed,
                contentColor = if (requested) FilmverseOffWhite else Color.White
            ),
            contentPadding = PaddingValues(horizontal = 28.dp, vertical = 10.dp)
        ) {
            Text(
                text = if (requested) "Requested" else "Follow",
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (requested) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tap again to cancel the request",
                fontSize = 11.sp,
                color = FilmverseLightGray,
                textAlign = TextAlign.Center
            )
        }
    }
}
