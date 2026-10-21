package com.example.filmversefe.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.filmversefe.ui.theme.*

/**
 * Terms and Conditions Screen
 *
 * Isi ditulis ulang sesuai perilaku nyata aplikasi:
 * ada akun login, data film berasal dari TMDB, FilmVerse tidak meng-host
 * maupun men-streaming konten, dan informasi "Where to Watch" bersifat
 * informatif dengan tautan ke pihak ketiga di luar kendali FilmVerse.
 */
@Composable
fun TermsConditionsScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        // Top Bar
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
                    title = "Acceptance of Terms",
                    content = "By accessing and using FilmVerse, you agree to these terms. If you do not agree with them, please stop using the app."
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                PolicyNumberedSection(
                    number = "02.",
                    title = "Use License",
                    content = "You may use FilmVerse for personal, non-commercial use on devices you own or control. The app is licensed to you, not sold: its name, code, and design remain the property of their respective owners."
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                PolicyNumberedSection(
                    number = "03.",
                    title = "User Responsibilities",
                    content = "If you create an account, you are responsible for keeping your sign-in details confidential and for the activity that happens under your account. You must not use the app to break the law, to infringe other people's rights, or to interfere with the service or with other users."
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                PolicyNumberedSection(
                    number = "04.",
                    title = "Content Disclaimer",
                    content = "All movie information, images, credits, availability data, and trailers come from TMDB and its partners. FilmVerse does not own, host, upload, or stream any film. Titles, artwork, and links are provided for information only."
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                PolicyNumberedSection(
                    number = "05.",
                    title = "Availability Information",
                    content = "The Where to Watch section lists the cinemas and streaming services reported for a title in your region. This information comes from third-party sources, may be incomplete or out of date, and is not a guarantee that a title is playing or available. Tapping a provider opens that provider's site or app, which is outside FilmVerse's control and follows its own terms."
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                PolicyNumberedSection(
                    number = "06.",
                    title = "Limitation of Liability",
                    content = "FilmVerse is provided as is, without warranty of availability or accuracy. To the extent permitted by law, FilmVerse is not liable for losses arising from your use of the app, including service interruptions, inaccurate availability data, or actions you take on third-party sites you open from the app."
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                PolicyNumberedSection(
                    number = "07.",
                    title = "Changes to Terms",
                    content = "We may revise these terms at any time. Significant changes are announced in the app, and continuing to use FilmVerse after a change means you accept the updated terms."
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }

            // TODO: Tambahkan kanal kontak resmi FilmVerse (email atau halaman
            //  kontak) ketika tersedia. Saat ini sengaja tidak dicantumkan agar
            //  tidak menampilkan alamat yang tidak benar.
        }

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
