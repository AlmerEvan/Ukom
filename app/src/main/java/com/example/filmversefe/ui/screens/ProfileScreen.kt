package com.example.filmversefe.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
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
    onLoginClick: () -> Unit = {},
    onRegisterClick: () -> Unit = {},
    onEditProfileClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onFavoriteClick: () -> Unit = {},
    onWatchlistClick: () -> Unit = {},
    onSearchHistoryClick: () -> Unit = {},
    onAboutClick: () -> Unit = {},
    onPrivacyClick: () -> Unit = {},
    onTermsClick: () -> Unit = {},
    onFilmClick: (Int) -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val context = LocalContext.current
    val userPrefs = remember { UserPreferences(context) }
    var isLoggedIn by remember { mutableStateOf(userPrefs.isLoggedIn) }
    var username by remember { mutableStateOf(userPrefs.username) }
    var email by remember { mutableStateOf(userPrefs.email) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    
    // Logout Confirmation Dialog
    if (showLogoutDialog) {
        LogoutConfirmationDialog(
            onConfirm = {
                showLogoutDialog = false
                userPrefs.logout()
                isLoggedIn = false
                username = null
                email = null
                onLogout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        if (isLoggedIn) {
            // ========== LOGGED IN STATE ==========
            LoggedInProfileContent(
                username = username ?: "Filmverse User",
                email = email ?: "user@filmverse.com",
                favoriteCount = favoriteCount,
                watchlistCount = watchlistCount,
                onEditProfileClick = onEditProfileClick,
                onSettingsClick = onSettingsClick,
                onFavoriteClick = onFavoriteClick,
                onWatchlistClick = onWatchlistClick,
                onSearchHistoryClick = onSearchHistoryClick,
                onLogout = { showLogoutDialog = true }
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
 * Premium Feature Item for guest screen
 */
@Composable
fun PremiumFeatureItem(
    icon: ImageVector,
    label: String,
    tint: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Color(0xFF1A1A1A))
                .border(1.dp, Color(0xFF333333), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(28.dp)
            )
        }
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color(0xFFB0B0B0)
        )
    }
}

/**
 * Logged In Profile Content
 */
@Composable
fun LoggedInProfileContent(
    username: String,
    email: String,
    favoriteCount: Int,
    watchlistCount: Int,
    onEditProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onWatchlistClick: () -> Unit,
    onSearchHistoryClick: () -> Unit,
    onLogout: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        // Header with cinema background
        item {
            ProfileHeader(
                username = username,
                onEditProfileClick = onEditProfileClick,
                onSettingsClick = onSettingsClick
            )
        }
        
        // Stats Section
        item {
            ProfileStatsSection(
                favoriteCount = favoriteCount,
                watchlistCount = watchlistCount
            )
        }
        
        // My Collections Section
        item {
            CollectionsSection(
                favoriteCount = favoriteCount,
                watchlistCount = watchlistCount,
                onFavoriteClick = onFavoriteClick,
                onWatchlistClick = onWatchlistClick,
                onSearchHistoryClick = onSearchHistoryClick
            )
        }
        
        // Logout Button
        item {
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onLogout() }
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = "Log Out",
                    tint = FilmverseOffWhite.copy(alpha = 0.4f),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Log Out",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Light,
                    color = FilmverseOffWhite,
                    letterSpacing = 0.5.sp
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
    onEditProfileClick: () -> Unit,
    onSettingsClick: () -> Unit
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
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = "Avatar",
                        tint = FilmverseOffWhite.copy(alpha = 0.6f),
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
            
            // Username, Settings Icon and Edit Profile
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = username,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Light,
                        color = FilmverseOffWhite,
                        letterSpacing = (-0.5).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    // Settings icon - sejajar vertikal dengan nama, di kanan nama
                    IconButton(
                        onClick = onSettingsClick,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "Settings",
                            tint = FilmverseLightGray.copy(alpha = 0.7f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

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
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = FilmverseOffWhite.copy(alpha = 0.75f)
                    )
                }
            }
        }
        
        // Bio Section
        Spacer(modifier = Modifier.height(24.dp))
        
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = FilmverseOffWhite.copy(alpha = 0.05f),
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "BIO",
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                color = FilmverseOffWhite.copy(alpha = 0.4f),
                letterSpacing = 2.sp
            )
            Text(
                text = "Movie enthusiast | Lover of cinema | Always discovering new stories",
                fontSize = 13.sp,
                fontWeight = FontWeight.Light,
                color = FilmverseOffWhite.copy(alpha = 0.7f),
                lineHeight = 20.sp,
                letterSpacing = 0.3.sp
            )
        }

    }
}

/**
 * Profile Stats Section
 */
@Composable
fun ProfileStatsSection(
    favoriteCount: Int,
    watchlistCount: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 20.dp)
            .border(
                width = 1.dp,
                color = FilmverseOffWhite.copy(alpha = 0.05f),
                shape = RoundedCornerShape(0.dp)
            ),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        // Favorites
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = favoriteCount.toString(),
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraLight,
                color = FilmverseOffWhite
            )
            Text(
                text = "FAVORITES",
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                color = FilmverseOffWhite.copy(alpha = 0.4f),
                letterSpacing = 2.sp
            )
        }
        
        // Vertical gradient divider
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(40.dp)
                .align(Alignment.CenterVertically)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            FilmverseOffWhite.copy(alpha = 0.1f),
                            Color.Transparent
                        )
                    )
                )
        )
        
        // Watchlist
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = watchlistCount.toString(),
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraLight,
                color = FilmverseOffWhite
            )
            Text(
                text = "WATCHLIST",
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                color = FilmverseOffWhite.copy(alpha = 0.4f),
                letterSpacing = 2.sp
            )
        }
    }
}

@Composable
fun StatItem(
    value: String,
    label: String,
    title: String,
    valueColor: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF808080),
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = value,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                color = valueColor,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
    }
}

/**
 * Collections Section
 */
@Composable
fun CollectionsSection(
    favoriteCount: Int,
    watchlistCount: Int,
    onFavoriteClick: () -> Unit,
    onWatchlistClick: () -> Unit,
    onSearchHistoryClick: () -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Section Header
        Text(
            text = "Collections",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = FilmverseOffWhite.copy(alpha = 0.4f),
            letterSpacing = 0.5.sp
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Favorites - Large Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clickable { onFavoriteClick() },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = FilmverseOffWhite.copy(alpha = 0.03f)
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                Column(
                    modifier = Modifier.align(Alignment.TopStart),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = "Favorites",
                        tint = FilmverseOffWhite.copy(alpha = 0.4f),
                        modifier = Modifier.size(32.dp)
                    )
                    Column {
                        Text(
                            text = "Favorites",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Light,
                            color = FilmverseOffWhite
                        )
                        Text(
                            text = "$favoriteCount Titles saved",
                            fontSize = 11.sp,
                            color = FilmverseOffWhite.copy(alpha = 0.4f)
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // Watchlist - Compact Card
        MinimalCollectionItem(
            icon = Icons.Filled.BookmarkBorder,
            title = "Watchlist",
            subtitle = "$watchlistCount Title",
            onClick = onWatchlistClick
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // Search History - Compact Card
        MinimalCollectionItem(
            icon = Icons.Filled.History,
            title = "Search History",
            subtitle = "View recent activity",
            onClick = onSearchHistoryClick
        )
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
 * Coming Soon Dialog
 */
@Composable
fun ComingSoonDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF1C1C1E)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close",
                            tint = FilmverseOffWhite.copy(alpha = 0.6f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Icon
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF666666).copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.People,
                        contentDescription = "Friends",
                        tint = Color(0xFF999999),
                        modifier = Modifier.size(32.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Coming Soon!",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Friends feature will be available in the next update. Stay tuned!",
                    fontSize = 14.sp,
                    color = Color(0xFFB0B0B0),
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
            }
        }
    }
}
/**
 * Logout Confirmation Dialog
 */
@Composable
fun LogoutConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF1C1C1E)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Icon
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF666666).copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Logout",
                        tint = Color(0xFF999999),
                        modifier = Modifier.size(32.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Log Out",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Are you sure you want to log out? You'll need to sign in again to access your account.",
                    fontSize = 14.sp,
                    color = Color(0xFFB0B0B0),
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
                
                Spacer(modifier = Modifier.height(20.dp))
                
                // Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Cancel Button
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = FilmverseOffWhite
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            FilmverseOffWhite.copy(alpha = 0.2f)
                        )
                    ) {
                        Text(
                            text = "Cancel",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    
                    // Logout Button
                    OutlinedButton(
                        onClick = onConfirm,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = FilmverseOffWhite
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            FilmverseOffWhite.copy(alpha = 0.2f)
                        )
                    ) {
                        Text(
                            text = "Log Out",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
