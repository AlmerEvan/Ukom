package com.example.filmversefe.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.filmversefe.ui.theme.*

/**
 * Settings Screen
 * Pure Minimalist Design
 */
@Composable
fun SettingScreen(
    onBack: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onAboutClick: () -> Unit = {},
    onPrivacyClick: () -> Unit = {},
    onTermsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        // Large Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 96.dp, bottom = 48.dp, start = 32.dp, end = 32.dp)
        ) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                color = FilmverseOffWhite,
                letterSpacing = (-1).sp
            )
        }
        
        // Settings Content
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 32.dp),
            verticalArrangement = Arrangement.Top
        ) {
            // Profile
            item {
                MinimalSettingItemWithSubtitle(
                    icon = Icons.Default.Person,
                    title = "Profile",
                    subtitle = "View and edit your profile",
                    onClick = onProfileClick
                )
            }
            
            item {
                HorizontalDivider(
                    color = FilmverseOffWhite.copy(alpha = 0.08f),
                    thickness = 0.5.dp
                )
            }
            
            item {
                HorizontalDivider(
                    color = FilmverseOffWhite.copy(alpha = 0.08f),
                    thickness = 0.5.dp
                )
            }
            
            // About
            item {
                MinimalSettingItem(
                    icon = Icons.Default.Info,
                    title = "About",
                    trailing = "FilmVerse v1.0.0",
                    onClick = onAboutClick
                )
            }
            
            item {
                HorizontalDivider(
                    color = FilmverseOffWhite.copy(alpha = 0.08f),
                    thickness = 0.5.dp
                )
            }
            
            // Privacy Policy
            item {
                MinimalSettingItemWithSubtitle(
                    icon = Icons.Default.Lock,
                    title = "Privacy Policy",
                    subtitle = "How we handle your data",
                    onClick = onPrivacyClick
                )
            }
            
            item {
                HorizontalDivider(
                    color = FilmverseOffWhite.copy(alpha = 0.08f),
                    thickness = 0.5.dp
                )
            }
            
            // Terms & Conditions
            item {
                MinimalSettingItemWithSubtitle(
                    icon = Icons.Default.Description,
                    title = "Terms & Conditions",
                    subtitle = "Our terms of service",
                    onClick = onTermsClick
                )
            }
        }
        

    }
}


/**
 * Minimal Setting Item with Toggle
 */
@Composable
fun MinimalSettingToggleItem(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon & Title
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = FilmverseOffWhite.copy(alpha = 0.7f),
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                fontSize = 18.sp,
                color = FilmverseOffWhite
            )
        }
        
        // Custom Switch
        Box(
            modifier = Modifier
                .width(50.dp)
                .height(28.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    if (checked) FilmverseOffWhite.copy(alpha = 0.3f)
                    else FilmverseOffWhite.copy(alpha = 0.05f)
                )
                .clickable { onCheckedChange(!checked) }
                .padding(4.dp),
            contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(FilmverseOffWhite)
            )
        }
    }
}

/**
 * Minimal Setting Item (no subtitle, with trailing text)
 */
@Composable
fun MinimalSettingItem(
    icon: ImageVector,
    title: String,
    trailing: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon & Title
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = FilmverseOffWhite.copy(alpha = 0.7f),
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                fontSize = 18.sp,
                color = FilmverseOffWhite
            )
        }
        
        // Trailing (version + arrow)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (trailing != null) {
                Text(
                    text = trailing,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 14.sp,
                    color = FilmverseOffWhite.copy(alpha = 0.4f)
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Navigate",
                tint = FilmverseOffWhite.copy(alpha = 0.2f),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

/**
 * Minimal Setting Item with Subtitle
 */
@Composable
fun MinimalSettingItemWithSubtitle(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon & Text
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = FilmverseOffWhite.copy(alpha = 0.7f),
                modifier = Modifier.size(24.dp)
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    fontSize = 18.sp,
                    color = FilmverseOffWhite
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 14.sp,
                    color = FilmverseOffWhite.copy(alpha = 0.4f)
                )
            }
        }
        
        // Arrow
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = "Navigate",
            tint = FilmverseOffWhite.copy(alpha = 0.2f),
            modifier = Modifier.size(24.dp)
        )
    }
}

