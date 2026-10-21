package com.example.filmversefe.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.filmversefe.ui.theme.*

/**
 * Privacy Policy Screen - Cinematic Design
 *
 * Isi ditulis ulang sesuai perilaku nyata aplikasi:
 * data yang disimpan (lokal + backend FilmVerse), request jaringan ke
 * TMDB/image.tmdb.org, link keluar ke pihak ketiga, izin yang diminta,
 * dan tidak adanya analytics/iklan.
 */
@Composable
fun PrivacyPolicyScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            // Back Button Only
            item {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .padding(start = 16.dp, top = 56.dp, bottom = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBackIos,
                        contentDescription = "Back",
                        tint = FilmverseOffWhite,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                PolicyNumberedSection(
                    number = "01.",
                    title = "Information We Collect",
                    content = "FilmVerse only keeps the information you give it or choose yourself. This includes the email address you use to sign in, the display name you save on your profile, and the bio, language, and profile visibility options you edit. Your watchlist and favorites are sent to the FilmVerse server when it is reachable and fall back to a local copy when it is not. The titles you viewed recently and your search history are stored only on your device. FilmVerse does not collect your contacts, your location, or advertising identifiers."
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                PolicyNumberedSection(
                    number = "02.",
                    title = "How We Use Your Information",
                    content = "Your information is used to sign you in, to show your watchlist, favorites, and profile, to prefill your recent searches, and to remember the category you last browsed. It is not used for advertising, and FilmVerse does not sell or rent your personal information to third parties."
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                PolicyNumberedSection(
                    number = "03.",
                    title = "Data Storage",
                    content = "Your session, recent titles, and search history are saved in the app's private storage on your device, which other apps cannot read. Watchlist and favorite entries are also sent to the FilmVerse backend so they can be loaded in your other sessions. FilmVerse does not back up or sync your profile to the cloud."
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                PolicyNumberedSection(
                    number = "04.",
                    title = "Third-Party Services",
                    content = "Movie information, posters, credits, and availability data come from TMDB. Poster and backdrop images are downloaded straight from TMDB's image servers, so those requests are made by your device. When you tap a provider in the Where to Watch section, the app opens that provider's website or app, which has its own privacy policy. FilmVerse does not embed analytics or advertising SDKs."
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                PolicyNumberedSection(
                    number = "05.",
                    title = "Permissions",
                    content = "FilmVerse requests internet access only, so it can load movie data and images. Choosing a profile photo opens your device's system photo picker, which needs no storage or camera permission and does not give FilmVerse access to the rest of your gallery."
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                PolicyNumberedSection(
                    number = "06.",
                    title = "Your Choices",
                    content = "You can remove a title from your watchlist or favorites at any time, clear your search history from the app, sign out to erase the stored session, or uninstall the app to delete everything stored locally. Deleting your account together with its server-side data is not available in the app yet."
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                PolicyNumberedSection(
                    number = "07.",
                    title = "Security",
                    content = "Your session is kept in the app's private storage, which Android isolates from other apps. Data sent to the FilmVerse server travels over an encrypted connection when the server is configured for it. No storage or transmission method is completely secure, so please sign out when you use a shared device."
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                PolicyNumberedSection(
                    number = "08.",
                    title = "Changes to Privacy Policy",
                    content = "We may update this policy as the app changes. Significant updates are announced in the app, and continuing to use FilmVerse after an update means the revised policy applies."
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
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
 * Status Bar Overlay
 */
@Composable
fun StatusBarOverlay() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(
                FilmverseMidnightBlack.copy(alpha = 0.8f)
            )
            .padding(horizontal = 32.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "9:41",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = FilmverseOffWhite
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.SignalCellularAlt,
                contentDescription = "Signal",
                tint = FilmverseOffWhite,
                modifier = Modifier.size(18.dp)
            )
            Icon(
                imageVector = Icons.Default.Wifi,
                contentDescription = "WiFi",
                tint = FilmverseOffWhite,
                modifier = Modifier.size(18.dp)
            )
            Icon(
                imageVector = Icons.Default.BatteryFull,
                contentDescription = "Battery",
                tint = FilmverseOffWhite,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Policy Numbered Section
 *
 * Dipakai bersama oleh Privacy Policy & Terms Conditions.
 *
 * Nomor section dibuat lebih terang dari versi lama (alpha 0.55 -> rasio
 * kontras terhadap background >= 3:1) namun tetap lebih lembut daripada
 * judul section sehingga hierarki visualnya tidak terbalik.
 */
@Composable
fun PolicyNumberedSection(
    number: String,
    title: String,
    content: String
) {
    Column(
        modifier = Modifier.padding(horizontal = 24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = number,
                fontSize = 24.sp,
                fontWeight = FontWeight.Light,
                color = FilmverseLightGray.copy(alpha = 0.55f)
            )

            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = FilmverseOffWhite
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = content,
            fontSize = 15.sp,
            lineHeight = 24.sp,
            color = FilmverseLightGray.copy(alpha = 0.7f),
            modifier = Modifier.padding(start = 48.dp)
        )
    }
}
