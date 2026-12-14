package com.example.filmversefe.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator // BARU
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap // BARU
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.filmversefe.ui.theme.FilmverseBorder
import com.example.filmversefe.ui.theme.FilmverseDarkSlateGray
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.theme.FilmverseSurfaceVariant

/**
 * Brush shimmer sinematik untuk animasi skeleton loading FILMVERSE.
 * Gradien lembut bergerak diagonal dari kiri-atas ke kanan-bawah,
 * merefleksikan pencahayaan studio film yang dinamis dan elegan.
 */
@Composable
fun rememberShimmerBrush(): Brush {
    val transition = rememberInfiniteTransition(label = "shimmer_transition")
    val translateAnim by transition.animateFloat(
        initialValue = -300f,
        targetValue = 1500f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_offset"
    )

    return Brush.linearGradient(
        colors = listOf(
            FilmverseDarkSlateGray,
            FilmverseDarkSlateGray.copy(alpha = 0.95f),
            FilmverseBorder.copy(alpha = 0.8f),
            FilmverseOffWhite.copy(alpha = 0.08f),
            FilmverseBorder.copy(alpha = 0.8f),
            FilmverseDarkSlateGray.copy(alpha = 0.95f),
            FilmverseDarkSlateGray
        ),
        start = Offset(translateAnim - 500f, translateAnim - 500f),
        end = Offset(translateAnim + 200f, translateAnim + 200f)
    )
}

/**
 * Kotak skeleton dasar dengan shimmer efek.
 */
@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(8.dp)
) {
    val brush = rememberShimmerBrush()
    Box(
        modifier = modifier
            .clip(shape)
            .background(brush)
    )
}

/**
 * Spinner loading indeterminate untuk tombol aplikasi. // BARU
 * CircularProgressIndicator Material3 16dp, strokeWidth 2dp, putih, strokeCap Round.
 */
@Composable
fun ButtonLoadingSpinner( // BARU
    modifier: Modifier = Modifier // BARU
) { // BARU
    CircularProgressIndicator( // BARU
        modifier = modifier.size(16.dp), // BARU
        color = Color.White, // BARU
        strokeWidth = 2.dp, // BARU
        trackColor = Color.Transparent, // BARU
        strokeCap = StrokeCap.Round // BARU
    ) // BARU
} // BARU

/**
 * Teks loading statis untuk tombol auth / submit. // DIUBAH
 */
@Composable
fun ButtonShimmerText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = FilmverseOffWhite,
    style: androidx.compose.ui.text.TextStyle = androidx.compose.ui.text.TextStyle.Default,
    fontWeight: FontWeight = FontWeight.Bold,
    letterSpacing: androidx.compose.ui.unit.TextUnit = androidx.compose.ui.unit.TextUnit.Unspecified
) {
    // DIHAPUS: rememberInfiniteTransition dan alphaAnim untuk animasi alpha/warna teks tombol dihapus
    Text(
        text = text,
        style = style,
        fontWeight = fontWeight,
        letterSpacing = letterSpacing,
        color = color, // DIUBAH: warna teks tetap dan tidak dianimasikan
        modifier = modifier
    )
}

/**
 * Skeleton kartu poster modern, minimalis, dan sinematik.
 *
 * Mengikuti identitas visual Filmverse & PosterGridCard:
 * - Card container dengan sudut membulat 6dp dan border halus FilmverseBorder
 * - Rasio poster 2:3 yang proporsional
 * - Shimmer halus dengan pencahayaan sinematik
 * - Siluet watermark film tipis di tengah sebagai identitas visual
 * - Placeholder garis judul minimalis di bagian bawah
 */
@Composable
fun PosterCardSkeleton(
    modifier: Modifier = Modifier
) {
    val brush = rememberShimmerBrush()
    Card(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(2f / 3f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, FilmverseBorder.copy(alpha = 0.65f)),
        colors = CardDefaults.cardColors(containerColor = FilmverseDarkSlateGray),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            // Background shimmer sweep
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(brush)
            )

            // Siluet watermark icon film di tengah
            Icon(
                imageVector = Icons.Default.Movie,
                contentDescription = null,
                tint = FilmverseOffWhite.copy(alpha = 0.08f),
                modifier = Modifier.size(30.dp)
            )

            // Garis placeholder footer kartu yang halus
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .fillMaxWidth(0.6f)
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(FilmverseBorder.copy(alpha = 0.7f))
            )
        }
    }
}

/**
 * Skeleton grid 3 kolom untuk FavoriteScreen dan WatchlistScreen.
 */
@Composable
fun PosterGridSkeleton(
    modifier: Modifier = Modifier,
    count: Int = 12
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxSize(),
        userScrollEnabled = false
    ) {
        items(count) {
            PosterCardSkeleton()
        }
    }
}

/**
 * Skeleton grid 4 kolom untuk WatchedScreen dan RelatedSimilarFilmsScreen.
 */
@Composable
fun PosterGridSkeleton4Col(
    modifier: Modifier = Modifier,
    count: Int = 16
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxSize(),
        userScrollEnabled = false
    ) {
        items(count) {
            PosterCardSkeleton()
        }
    }
}

/**
 * Skeleton daftar hasil pencarian SearchScreen.
 * Meniru poster di kiri (72x108dp) dan teks judul + tahun di kanan.
 */
@Composable
fun SearchListSkeleton(
    modifier: Modifier = Modifier,
    count: Int = 5
) {
    val brush = rememberShimmerBrush()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(count) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Poster skeleton (72 x 108 dp)
                Box(
                    modifier = Modifier
                        .size(width = 72.dp, height = 108.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(brush)
                )

                // Info skeleton
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .height(18.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(brush)
                    )
                    Box(
                        modifier = Modifier
                            .width(60.dp)
                            .height(14.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(brush)
                    )
                }
            }

            HorizontalDivider(
                color = FilmverseBorder.copy(alpha = 0.4f),
                thickness = 0.5.dp
            )
        }
    }
}

/**
 * Skeleton untuk Cast / Director dan User.
 * Meniru avatar bulat 56dp di kiri dan dua baris teks skeleton di kanan.
 */
@Composable
fun PeopleListSkeleton(
    modifier: Modifier = Modifier,
    count: Int = 5
) {
    val brush = rememberShimmerBrush()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        repeat(count) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(brush)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.5f)
                            .height(18.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(brush)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.3f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(brush)
                    )
                }
            }

            HorizontalDivider(
                color = FilmverseBorder.copy(alpha = 0.4f),
                thickness = 0.5.dp
            )
        }
    }
}

/**
 * Skeleton untuk NotificationScreen.
 * Meniru avatar/ikon bulat di kiri (48dp), dua baris teks + waktu di tengah, dan opsional poster di kanan.
 */
@Composable
fun NotificationListSkeleton(
    modifier: Modifier = Modifier,
    count: Int = 6
) {
    val brush = rememberShimmerBrush()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        repeat(count) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Circle Icon / Avatar
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(brush)
                )

                // Text lines
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.6f)
                            .height(16.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(brush)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .height(13.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(brush)
                    )
                    Box(
                        modifier = Modifier
                            .width(60.dp)
                            .height(11.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(brush)
                    )
                }

                // Poster thumbnail
                Box(
                    modifier = Modifier
                        .size(width = 40.dp, height = 58.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(brush)
                )
            }

            HorizontalDivider(
                color = FilmverseBorder.copy(alpha = 0.35f),
                thickness = 0.5.dp
            )
        }
    }
}

/**
 * Skeleton HomeScreen yang meniru presisi tata letak section Home Screen:
 * 1. Trending Now: Banner rasio 16:9 bersudut 12dp dengan border sinematik & watermark film
 * 2. Top 10 Rated: Baris poster kartu berperingkat
 * 3. In Cinema: 3 kartu poster berjejer
 * 4. Coming Soon: Poster mandiri di kiri + card info di kanan
 *
 * Mengadopsi visual identity yang sama persis dengan skeleton Watchlist & Favorite Screen.
 */
@Composable
fun HomeScreenSkeleton(
    modifier: Modifier = Modifier
) {
    val brush = rememberShimmerBrush()
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
            .verticalScroll(rememberScrollState(), enabled = false)
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // ========== SECTION 1: TRENDING NOW ==========
        Column(modifier = Modifier.fillMaxWidth()) {
            HomeScreenSectionHeaderSkeleton(titleWidth = 130.dp, brush = brush)
            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .aspectRatio(16f / 9f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, FilmverseBorder.copy(alpha = 0.65f)),
                colors = CardDefaults.cardColors(containerColor = FilmverseDarkSlateGray),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(brush)
                    )
                    Icon(
                        imageVector = Icons.Default.Movie,
                        contentDescription = null,
                        tint = FilmverseOffWhite.copy(alpha = 0.08f),
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
        }

        // ========== SECTION 2: TOP 10 RATED ==========
        Column(modifier = Modifier.fillMaxWidth()) {
            HomeScreenSectionHeaderSkeleton(titleWidth = 115.dp, brush = brush)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                repeat(3) { index ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${index + 1}",
                            fontSize = 64.sp,
                            fontWeight = FontWeight.Bold,
                            color = FilmverseLightGray.copy(alpha = 0.15f),
                            modifier = Modifier.offset(x = 10.dp)
                        )
                        Box(
                            modifier = Modifier
                                .width(105.dp)
                                .height(155.dp)
                        ) {
                            PosterCardSkeleton()
                        }
                    }
                }
            }
        }

        // ========== SECTION 3: IN CINEMA ==========
        Column(modifier = Modifier.fillMaxWidth()) {
            HomeScreenSectionHeaderSkeleton(titleWidth = 95.dp, brush = brush)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                repeat(3) {
                    Box(modifier = Modifier.weight(1f)) {
                        PosterCardSkeleton()
                    }
                }
            }
        }

        // ========== SECTION 4: COMING SOON ==========
        Column(modifier = Modifier.fillMaxWidth()) {
            HomeScreenSectionHeaderSkeleton(titleWidth = 120.dp, brush = brush)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(105.dp)
                        .height(158.dp)
                ) {
                    PosterCardSkeleton()
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(158.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, FilmverseBorder.copy(alpha = 0.65f)),
                    colors = CardDefaults.cardColors(containerColor = FilmverseDarkSlateGray),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.85f)
                                .height(14.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(brush)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Box(
                                modifier = Modifier
                                    .width(48.dp)
                                    .height(19.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(brush)
                            )
                            Box(
                                modifier = Modifier
                                    .width(56.dp)
                                    .height(19.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(brush)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .clip(RoundedCornerShape(1.5.dp))
                                .background(brush)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Box(
                                modifier = Modifier
                                    .width(72.dp)
                                    .height(19.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(brush)
                            )
                            Box(
                                modifier = Modifier
                                    .width(58.dp)
                                    .height(19.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(brush)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .width(90.dp)
                                .height(18.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(brush)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeScreenSectionHeaderSkeleton(
    titleWidth: androidx.compose.ui.unit.Dp,
    brush: Brush
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(brush)
        )
        Box(
            modifier = Modifier
                .width(titleWidth)
                .height(18.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(brush)
        )
    }
}

/**
 * Skeleton untuk AvailabilityScreen.
 */
@Composable
fun AvailabilitySkeleton(
    modifier: Modifier = Modifier
) {
    val brush = rememberShimmerBrush()
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        repeat(3) {
            Box(
                modifier = Modifier
                    .width(100.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(brush)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                repeat(4) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(brush)
                    )
                }
            }
        }
    }
}

/**
 * Reusable horizontal shimmer brush (bergerak dari kiri ke kanan) untuk dark theme
 */
@Composable
fun rememberHorizontalShimmerBrush(): Brush {
    val transition = rememberInfiniteTransition(label = "horizontal_shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = -400f,
        targetValue = 1400f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )

    return Brush.linearGradient(
        colors = listOf(
            FilmverseDarkSlateGray,
            FilmverseDarkSlateGray.copy(alpha = 0.95f),
            FilmverseBorder.copy(alpha = 0.8f),
            FilmverseOffWhite.copy(alpha = 0.08f),
            FilmverseBorder.copy(alpha = 0.8f),
            FilmverseDarkSlateGray.copy(alpha = 0.95f),
            FilmverseDarkSlateGray
        ),
        start = Offset(translateAnim - 400f, 0f),
        end = Offset(translateAnim + 400f, 0f)
    )
}

/**
 * Shimmer skeleton list untuk ReviewScreen
 * Menyerupai baris judul, baris bintang, kotak poster di kiri (33% lebar), dan beberapa baris teks di kanan.
 */
@Composable
fun ReviewListSkeleton(
    modifier: Modifier = Modifier,
    count: Int = 4
) {
    val brush = rememberHorizontalShimmerBrush()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        repeat(count) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // 1. Baris judul & tahun
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.65f)
                        .height(18.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(brush)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // 2. Baris bintang
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    repeat(5) {
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(brush)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 3. Baris isi: Poster (kiri ~33%) + teks review (kanan)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Kotak poster
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.33f)
                            .aspectRatio(2f / 3f)
                            .clip(RoundedCornerShape(4.dp))
                            .background(brush)
                    )

                    // Garis teks review
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(13.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(brush)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.92f)
                                .height(13.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(brush)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.78f)
                                .height(13.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(brush)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.5f)
                                .height(13.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(brush)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // 4. Garis pemisah tipis
                HorizontalDivider(
                    color = FilmverseBorder.copy(alpha = 0.5f),
                    thickness = 0.5.dp
                )
            }
        }
    }
}

/**
 * Shimmer skeleton list untuk FollowingScreen & FollowerScreen
 * Menyerupai avatar bulat + baris nama/username + tombol aksi di kanan
 */
@Composable
fun SocialUserListSkeleton(
    modifier: Modifier = Modifier,
    count: Int = 6
) {
    val brush = rememberHorizontalShimmerBrush()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        repeat(count) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar bulat
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(brush)
                )

                // Info nama + username
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .height(15.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(brush)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.35f)
                            .height(12.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(brush)
                    )
                }

                // Tombol aksi kanan (Following / Follow back)
                Box(
                    modifier = Modifier
                        .width(88.dp)
                        .height(32.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(brush)
                )
            }
        }
    }
}
