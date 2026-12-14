package com.example.filmversefe.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
            // Top gap (menggantikan tombol back yang dihapus, tetap diberi jarak
            // kecil agar judul tidak menempel ke status bar)
            item {
                Spacer(modifier = Modifier.height(56.dp))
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
            
            // Our Mission Section (desain sama dengan Our Vision)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp)
                        .padding(bottom = 40.dp)
                ) {
                    Text(
                        text = "Our Mission",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = FilmverseOffWhite
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "FilmVerse exists to take the guesswork out of movie night. We bring discovery, real cinema showtimes, and ticket booking into one place, so you can choose a film, pick the best seat, and walk into the cinema without jumping between apps.",
                        fontSize = 15.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Light,
                        color = FilmverseLightGray.copy(alpha = 0.75f)
                    )

                }
            }

            // Premium Features section dihapus (tidak lagi ditampilkan)
            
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
