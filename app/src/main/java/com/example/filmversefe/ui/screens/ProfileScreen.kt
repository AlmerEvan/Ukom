package com.example.filmversefe.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import coil.compose.AsyncImage
import com.example.filmversefe.data.api.RetrofitClient
import com.example.filmversefe.data.local.UserPreferences
import com.example.filmversefe.ui.theme.*

/**
 * Modern Profile Screen untuk FILMVERSE
 * 
 * Two states:
 * - Guest: Welcome screen with login/register options
 * - Logged In: Full profile with collections and settings
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    favoriteCount: Int = 0,
    watchlistCount: Int = 0,
    reviewCount: Int? = null,
    followingCount: Int? = null,
    followerCount: Int? = null,
    onLoginClick: () -> Unit = {},
    onRegisterClick: () -> Unit = {},
    onEditProfileClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onFavoriteClick: () -> Unit = {},
    onWatchlistClick: () -> Unit = {},
    onMyTicketsClick: () -> Unit = {},
    onWatchedClick: () -> Unit = {},
    onMyListsClick: () -> Unit = {},
    onBlockedAccountsClick: () -> Unit = {},
    onReviewClick: () -> Unit = {},
    onFollowingClick: () -> Unit = {},
    onFollowerClick: () -> Unit = {},
    followRequestsCount: Int? = null,
    onFollowRequestsClick: () -> Unit = {},
    onSearchHistoryClick: () -> Unit = {},
    onAboutClick: () -> Unit = {},
    onPrivacyClick: () -> Unit = {},
    onTermsClick: () -> Unit = {},
    onFilmClick: (Int) -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val userPrefs = remember { UserPreferences(context) }
    var isLoggedIn by remember { mutableStateOf(userPrefs.isLoggedIn) }
    var username by remember { mutableStateOf(userPrefs.username) }
    var email by remember { mutableStateOf(userPrefs.email) }
    var avatarUrl by remember { mutableStateOf(userPrefs.avatarUrl) }
    var isLoggingOut by remember { mutableStateOf(false) }

    // Menu Follow Requests hanya untuk akun dengan profil private.
    // Dibaca langsung dari prefs agar ikut berubah begitu kembali dari Edit Profile.
    val isPrivateProfile = userPrefs.profileVisibility == "private"

    var currentFavoriteCount by remember { mutableStateOf(if (favoriteCount > 0) favoriteCount else userPrefs.favoriteCount) }
    var currentWatchlistCount by remember { mutableStateOf(if (watchlistCount > 0) watchlistCount else userPrefs.watchlistCount) }
    var currentReviewCount by remember { mutableStateOf(reviewCount ?: userPrefs.reviewCount) }
    var currentFollowingCount by remember { mutableStateOf(followingCount ?: userPrefs.followingCount) }
    var currentFollowerCount by remember { mutableStateOf(followerCount ?: userPrefs.followerCount) }

    LaunchedEffect(favoriteCount) {
        if (favoriteCount > 0) currentFavoriteCount = favoriteCount
    }

    LaunchedEffect(watchlistCount) {
        if (watchlistCount > 0) currentWatchlistCount = watchlistCount
    }

    var currentBlockedCount by remember { mutableStateOf(userPrefs.blockedCount) }

    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            // Sync local preferences immediately
            isLoggedIn = userPrefs.isLoggedIn
            username = userPrefs.username
            email = userPrefs.email
            avatarUrl = userPrefs.avatarUrl
            if (favoriteCount <= 0) currentFavoriteCount = userPrefs.favoriteCount
            if (watchlistCount <= 0) currentWatchlistCount = userPrefs.watchlistCount
            if (reviewCount == null) currentReviewCount = userPrefs.reviewCount
            if (followingCount == null) currentFollowingCount = userPrefs.followingCount
            if (followerCount == null) currentFollowerCount = userPrefs.followerCount
            currentBlockedCount = userPrefs.blockedCount

            // Also fetch fresh profile from backend if logged in
            if (userPrefs.isLoggedIn && !userPrefs.authToken.isNullOrBlank()) {
                try {
                    val response = RetrofitClient.getAuthApiService().getMe()
                    val user = response.user
                    if (response.success && user != null) {
                        user.name.let {
                            userPrefs.username = it
                            username = it
                        }
                        user.avatarUrl?.let {
                            userPrefs.avatarUrl = it
                            avatarUrl = it
                        }
                        (user.bio ?: "None").let {
                            userPrefs.bio = it
                        }
                        userPrefs.favoriteCount = user.favoriteCount
                        userPrefs.watchlistCount = user.watchlistCount
                        userPrefs.watchedCount = user.watchedCount
                        userPrefs.reviewCount = user.reviewCount
                        userPrefs.followingCount = user.followingCount
                        userPrefs.followerCount = user.followerCount
                        userPrefs.blockedCount = user.blockedCount
                        user.profileVisibility?.let { userPrefs.profileVisibility = it }

                        if (favoriteCount <= 0) currentFavoriteCount = user.favoriteCount
                        if (watchlistCount <= 0) currentWatchlistCount = user.watchlistCount
                        currentReviewCount = user.reviewCount
                        currentFollowingCount = user.followingCount
                        currentFollowerCount = user.followerCount
                        currentBlockedCount = user.blockedCount
                    }
                } catch (_: Exception) {
                    // Silently keep cached local state on network error
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        if (isLoggingOut) {
            // Tahan tampilan saat proses logout berlangsung ke LoginScreen
            // Latar FilmverseMidnightBlack mencegah kedipan tampilan guest sama sekali
        } else if (isLoggedIn) {
            // ========== LOGGED IN STATE ==========
            LoggedInProfileContent(
                username = username ?: "Filmverse User",
                email = email ?: "user@filmverse.com",
                avatarUrl = avatarUrl,
                favoriteCount = currentFavoriteCount,
                watchlistCount = currentWatchlistCount,
                reviewCount = currentReviewCount,
                followingCount = currentFollowingCount,
                followerCount = currentFollowerCount,
                blockedCount = currentBlockedCount,
                onEditProfileClick = onEditProfileClick,
                onSettingsClick = onSettingsClick,
                onFavoriteClick = onFavoriteClick,
                onWatchlistClick = onWatchlistClick,
                onMyTicketsClick = onMyTicketsClick,
                onWatchedClick = onWatchedClick,
                onMyListsClick = onMyListsClick,
                onBlockedAccountsClick = onBlockedAccountsClick,
                onReviewClick = onReviewClick,
                onFollowingClick = onFollowingClick,
                onFollowerClick = onFollowerClick,
                followRequestsCount = followRequestsCount,
                onFollowRequestsClick = onFollowRequestsClick,
                showFollowRequests = isPrivateProfile,
                onLogout = {
                    isLoggingOut = true
                    userPrefs.logout()
                    onLogout()
                }
            )
        } else {
            // ========== GUEST STATE ==========
            GuestProfileContent(
                onLoginClick = onLoginClick,
                onRegisterClick = onRegisterClick
            )
        }
    }
}

/**
 * Guest Profile Content - Welcome screen for non-logged in users
 */
@Composable
fun GuestProfileContent(
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit
) {
    val scrollState = rememberScrollState()
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            // Hero Section with Background Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(450.dp)
            ) {
                // Background Image
                AsyncImage(
                    model = "https://lh3.googleusercontent.com/aida-public/AB6AXuCpfWDNkD2D0V5fn9cQzdKhifs3aaPRA-4UoFhhMopbm3yzrppJfWpUwIP5pH3SFFFoNly58iWR29LcBHqM2r4fvI9c8o0SLVEm7I7vDdYI9tqN7zfJEnKgXabaIWW-4dT75mSqRdpBibbWrVALDmjc0UWwhjC9aafJoGFfb3zxfZJPaP-ohknlgkW2QGGTjZTGSaY1jUEeliMN8-Nfn9jhslccaqXB-ywJAq4OyLHDnLH6al75OdpzIJlc3krDE8ATLXEj-qx7gxA",
                    contentDescription = "Cinematic background",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                
                // Gradient Overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x33000000),
                                    Color(0xCC000000),
                                    FilmverseMidnightBlack
                                ),
                                startY = 0f,
                                endY = Float.POSITIVE_INFINITY
                            )
                        )
                )
                
                // Welcome Text
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 32.dp)
                        .padding(bottom = 24.dp)
                ) {
                    Text(
                        text = "Welcome,",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = FilmverseOffWhite,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "Movie Lover",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = FilmverseOffWhite,
                        letterSpacing = (-0.5).sp
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "Sign in to sync your library and continue your journey across all devices.",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Light,
                        color = Color(0xFFCCCCCC),
                        lineHeight = 20.sp,
                        modifier = Modifier.width(280.dp)
                    )
                }
            }
            
            // Premium Features Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
                    .padding(top = 32.dp, bottom = 24.dp)
            ) {
                Column {
                    Text(
                        text = "PREMIUM FEATURES",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = FilmverseOffWhite.copy(alpha = 0.4f),
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(32.dp)
                            .height(1.dp)
                            .background(Color(0xFF666666))
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Feature Items
                Column(
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    PremiumFeatureRow(
                        icon = Icons.Outlined.Cloud,
                        title = "Cloud Sync",
                        description = "Seamless library across devices"
                    )
                    PremiumFeatureRow(
                        icon = Icons.Outlined.AutoAwesome,
                        title = "Personal Feed",
                        description = "AI curated movie recommendations"
                    )
                    PremiumFeatureRow(
                        icon = Icons.Filled.Star,
                        title = "Exclusives",
                        description = "Early access to premier releases"
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Buttons Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
                    .padding(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Login Button
                OutlinedButton(
                    onClick = onLoginClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = FilmverseOffWhite
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        FilmverseOffWhite.copy(alpha = 0.2f)
                    )
                ) {
                    Text(
                        text = "Login",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                
                // Create Account Button
                OutlinedButton(
                    onClick = onRegisterClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = FilmverseOffWhite
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        FilmverseOffWhite.copy(alpha = 0.2f)
                    )
                ) {
                    Text(
                        text = "Create Account",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                
                // Terms text
                Text(
                    text = "By continuing, you agree to our Terms of Service",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Light,
                    color = FilmverseOffWhite.copy(alpha = 0.4f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
            }
            
            // Bottom Indicator
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(128.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(2.5.dp))
                        .background(FilmverseOffWhite.copy(alpha = 0.1f))
                )
            }
        }
    }
}

/**
 * Premium Feature Row for guest screen
 */
@Composable
fun PremiumFeatureRow(
    icon: ImageVector,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(FilmverseOffWhite.copy(alpha = 0.05f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = FilmverseOffWhite.copy(alpha = 0.6f),
                modifier = Modifier.size(20.dp)
            )
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = FilmverseOffWhite
            )
            Text(
                text = description,
                fontSize = 11.sp,
                fontWeight = FontWeight.Light,
                color = FilmverseOffWhite.copy(alpha = 0.5f)
            )
        }
    }
}

/**
 * Logged In Profile Content
 */
@Composable
fun LoggedInProfileContent(
    username: String,
    email: String,
    avatarUrl: String? = null,
    favoriteCount: Int,
    watchlistCount: Int,
    reviewCount: Int? = null,
    followingCount: Int? = null,
    followerCount: Int? = null,
    blockedCount: Int? = null,
    onEditProfileClick: () -> Unit,
    onSettingsClick: () -> Unit = {},
    onFavoriteClick: () -> Unit,
    onWatchlistClick: () -> Unit,
    onMyTicketsClick: () -> Unit,
    onWatchedClick: () -> Unit = {},
    onMyListsClick: () -> Unit = {},
    onBlockedAccountsClick: () -> Unit = {},
    onReviewClick: () -> Unit = {},
    onFollowingClick: () -> Unit = {},
    onFollowerClick: () -> Unit = {},
    followRequestsCount: Int? = null,
    onFollowRequestsClick: () -> Unit = {},
    showFollowRequests: Boolean = false,
    onLogout: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack),
        contentPadding = PaddingValues(bottom = 60.dp)
    ) {
        // Header with cinema background
        item {
            ProfileHeader(
                username = username,
                avatarUrl = avatarUrl,
                onEditProfileClick = onEditProfileClick
            )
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
                    count = favoriteCount,
                    onClick = onFavoriteClick
                )
                ProfileStatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Bookmark,
                    title = "Watchlist",
                    count = watchlistCount,
                    onClick = onWatchlistClick
                )
            }
        }

        // 3 & 4. Card Buttons: My Tickets & Watched (total card hanya 4 tombol)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // My Tickets
                MinimalCollectionItem(
                    icon = Icons.Filled.ConfirmationNumber,
                    title = "My Tickets",
                    subtitle = "History and e-tickets",
                    onClick = onMyTicketsClick
                )

                // Watched
                MinimalCollectionItem(
                    icon = Icons.Filled.RemoveRedEye,
                    title = "Watched",
                    subtitle = "Films you've seen and rated",
                    onClick = onWatchedClick
                )

                // My Lists
                MinimalCollectionItem(
                    icon = Icons.Filled.FormatListBulleted,
                    title = "My Lists",
                    subtitle = "Your custom collections",
                    onClick = onMyListsClick
                )
            }
        }

        // Garis horizontal tipis pemisah antara desain card dan desain list teks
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

        // Menu Review sampai Follower dengan desain list teks minimalis (Letterboxd style)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                // Judul section: gaya sama seperti judul section di Movie Detail
                Text(
                    text = "Social Interaction",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = FilmverseOffWhite,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                )

                // Garis pemisah antara judul Social Interaction dan menu Review
                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    color = FilmverseBorder.copy(alpha = 0.5f),
                    thickness = 0.5.dp
                )

                ProfileTextMenuItem(
                    title = "Review",
                    count = reviewCount,
                    onClick = onReviewClick
                )
                if (showFollowRequests) {
                    ProfileTextMenuItem(
                        title = "Follow Requests",
                        count = followRequestsCount,
                        onClick = onFollowRequestsClick
                    )
                }
                ProfileTextMenuItem(
                    title = "Following",
                    count = followingCount,
                    onClick = onFollowingClick
                )
                ProfileTextMenuItem(
                    title = "Follower",
                    count = followerCount,
                    onClick = onFollowerClick
                )
                ProfileTextMenuItem(
                    title = "Blocked Accounts",
                    count = blockedCount,
                    onClick = onBlockedAccountsClick
                )
            }
        }

        // Garis horizontal tipis pemisah antara bagian menu di atas tombol logout dan tombol logout
        item {
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                color = FilmverseBorder.copy(alpha = 0.5f),
                thickness = 0.5.dp
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
        
        // Logout Button
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onLogout() }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Log Out",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Light,
                    color = FilmverseCrimsonRed,
                    letterSpacing = 0.2.sp
                )
            }
            
            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}


/**
 * Profile Header with cinema background
 */
@Composable
fun ProfileHeader(
    username: String,
    avatarUrl: String? = null,
    onEditProfileClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 40.dp, bottom = 32.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Avatar with gradient border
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
                    if (!avatarUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = avatarUrl,
                            contentDescription = "Avatar",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = "Avatar",
                            tint = FilmverseOffWhite.copy(alpha = 0.6f),
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }
            }

            // Username, Settings Icon and Edit Profile
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = username,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Light,
                    color = FilmverseOffWhite,
                    letterSpacing = (-0.5).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Edit Profile - text only (tanpa ikon & border)
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onEditProfileClick)
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "Edit Profile",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Light,
                        color = FilmverseLightGray,
                        letterSpacing = 0.2.sp
                    )
                }
            }
        }

    }
}

/**
 * 2-Card Button Stat Item: Favorites & Watchlist
 * Desain mengikuti card tombol di bawahnya: background gelap, rounded 16dp,
 * ikon dalam lingkaran di atas, judul & subjudul di bawah, dan panah chevron.
 */
@Composable
fun ProfileStatCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    count: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = FilmverseOffWhite.copy(alpha = 0.03f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(FilmverseOffWhite.copy(alpha = 0.05f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = FilmverseOffWhite.copy(alpha = 0.6f),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = "Navigate",
                    tint = FilmverseOffWhite.copy(alpha = 0.3f),
                    modifier = Modifier.size(14.dp)
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = FilmverseOffWhite
                )
                Text(
                    text = "$count film",
                    fontSize = 10.sp,
                    color = FilmverseOffWhite.copy(alpha = 0.4f)
                )
            }
        }
    }
}

@Composable
fun MinimalCollectionItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = FilmverseOffWhite.copy(alpha = 0.03f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(FilmverseOffWhite.copy(alpha = 0.05f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = FilmverseOffWhite.copy(alpha = 0.6f),
                    modifier = Modifier.size(18.dp)
                )
            }
            
            // Text
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = FilmverseOffWhite
                )
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    color = FilmverseOffWhite.copy(alpha = 0.4f)
                )
            }
            
            // Arrow
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = "Navigate",
                tint = FilmverseOffWhite.copy(alpha = 0.3f),
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

/**
 * Text Menu Item minimalis (Letterboxd-style sesuai spesifikasi image):
 * - Judul menu di kiri
 * - Angka (count) dan ikon chevron > di kanan
 * - Ukuran font, warna, dan icon seragam
 */
@Composable
fun ProfileTextMenuItem(
    title: String,
    count: Int? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 15.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
            color = FilmverseOffWhite.copy(alpha = 0.85f),
            letterSpacing = 0.2.sp
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (count != null) {
                Text(
                    text = count.toString(),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Normal,
                    color = FilmverseOffWhite.copy(alpha = 0.45f)
                )
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = FilmverseOffWhite.copy(alpha = 0.35f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

