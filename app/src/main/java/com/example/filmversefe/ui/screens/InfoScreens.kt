package com.example.filmversefe.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material.icons.automirrored.filled.PlaylistAddCheck
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.filmversefe.ui.theme.*

/**
 * About App Screen - Minimalist Design
 */
@Composable
fun AboutScreen(
    onBackClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            // Back Button
            item {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .padding(start = 8.dp, top = 48.dp, bottom = 24.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBackIos,
                        contentDescription = "Back",
                        tint = FilmverseOffWhite,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            
            // App Title
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp)
                        .padding(bottom = 40.dp)
                ) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) {
                                append("Film")
                            }
                            withStyle(SpanStyle(fontWeight = FontWeight.Light)) {
                                append("Verse")
                            }
                        },
                        fontSize = 48.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FilmverseOffWhite,
                        letterSpacing = (-2).sp
                    )
                }
            }
            
            // Our Vision Section
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp)
                        .padding(bottom = 40.dp)
                ) {
                    Text(
                        text = "Our Vision",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = FilmverseOffWhite
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "FilmVerse is your ultimate companion for discovering and tracking movies. Browse through an extensive collection of films, create your personalized watchlist, and mark your favorites with ease.",
                        fontSize = 15.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Light,
                        color = FilmverseLightGray.copy(alpha = 0.75f)
                    )
                }
            }
            
            // Premium Features Header
            item {
                Text(
                    text = "Premium Features",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = FilmverseOffWhite.copy(alpha = 0.7f),
                    modifier = Modifier.padding(horizontal = 32.dp, vertical = 32.dp)
                )
            }
            
            // Feature Items
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(40.dp)
                ) {
                    AboutFeatureItem(
                        icon = Icons.Default.VideoLibrary,
                        title = "Smart Discovery",
                        description = "Browse through thousands of films categorized by curated genres."
                    )
                    
                    AboutFeatureItem(
                        icon = Icons.Default.Search,
                        title = "Global Search",
                        description = "Instantly find your favorite films with our high-speed search engine."
                    )
                    
                    AboutFeatureItem(
                        icon = Icons.AutoMirrored.Filled.PlaylistAddCheck,
                        title = "Personalized Watchlist",
                        description = "Manage your upcoming movie nights with a clean, intuitive interface."
                    )
                    
                    AboutFeatureItem(
                        icon = Icons.Default.Favorite,
                        title = "Favorite Collection",
                        description = "Keep track of the movies that moved you the most."
                    )
                    
                    AboutFeatureItem(
                        icon = Icons.Default.Group,
                        title = "Cast & Crew Details",
                        description = "Explore in-depth information about the people behind the screen."
                    )
                    
                    AboutFeatureItem(
                        icon = Icons.AutoMirrored.Filled.TrendingUp,
                        title = "Trending Now",
                        description = "Stay updated with top-rated and trending movies globally."
                    )
                }
            }
            
        }
        
        // Bottom Indicator
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
                .width(128.dp)
                .height(4.dp)
                .background(
                    FilmverseOffWhite.copy(alpha = 0.1f),
                    RoundedCornerShape(50)
                )
        )
    }
}

/**
 * About Feature Item Component
 */
@Composable
fun AboutFeatureItem(
    icon: ImageVector,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Icon Container
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(FilmverseOffWhite.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = FilmverseOffWhite.copy(alpha = 0.7f),
                modifier = Modifier.size(24.dp)
            )
        }
        
        // Text Content
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = FilmverseOffWhite
            )
            Text(
                text = description,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Light,
                color = FilmverseLightGray.copy(alpha = 0.6f)
            )
        }
    }
}

