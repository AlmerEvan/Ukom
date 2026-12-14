package com.example.filmversefe.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.RemoveRedEye
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.filmversefe.ui.theme.FilmverseBorder
import com.example.filmversefe.ui.theme.FilmverseDarkSlateGray
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseOffWhite

// Warna state aktif
private val WatchedActiveColor   = Color(0xFF6EE88A)   // hijau terang
private val LikeActiveColor      = Color(0xFFE50914)   // merah aksen
private val WatchlistActiveColor = Color(0xFF40B4F4)   // biru muda
private val DividerColor         = FilmverseBorder.copy(alpha = 0.5f)
private val SecondaryText        = FilmverseLightGray

// Ukuran kotak tetap bersama untuk ketiga ikon aksi agar sejajar dan seimbang secara optik
private val ACTION_ICON_BOX_SIZE = 40.dp

/**
 * Bottom sheet "More Options" yang muncul saat tombol ⋮ ditekan.
 *
 * Latar belakang & drag handle identik dengan Buy Tickets sheet (FilmverseDarkSlateGray).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieOptionsSheet(
    filmTitle        : String,
    filmYear         : String,
    isFavorite       : Boolean,
    isWatchlist      : Boolean,
    isWatched        : Boolean = false,
    userRating       : Float = 0f,
    onRatingChanged  : (Float) -> Unit = {},
    onToggleWatched  : () -> Unit = {},
    onToggleLike     : () -> Unit,
    onToggleWatchlist: () -> Unit,
    onShare          : () -> Unit = {},
    onAddToList      : () -> Unit = {},
    onDismiss        : () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // State lokal aksi
    var watched by remember(isWatched, userRating) { mutableStateOf(isWatched || userRating > 0f) }
    var liked   by remember(isFavorite) { mutableStateOf(isFavorite) }
    var saved   by remember(isWatchlist) { mutableStateOf(isWatchlist) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState       = sheetState,
        containerColor   = FilmverseDarkSlateGray,
        tonalElevation   = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 24.dp)
        ) {
            // ── 1. Header (Judul ±15sp, Tahun ±14sp) ─────────────────────
            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Text(
                    text       = filmTitle,
                    fontSize   = 15.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Normal,
                    color      = FilmverseOffWhite,
                    textAlign  = TextAlign.Left
                )

                Spacer(modifier = Modifier.height(4.dp))

                if (filmYear.isNotBlank()) {
                    Text(
                        text       = filmYear,
                        fontSize   = 14.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Normal,
                        color      = SecondaryText
                    )
                }
            }

            Spacer(modifier = Modifier.height(19.dp))
            HorizontalDivider(color = DividerColor, thickness = 0.5.dp)

            // ── 2. Tiga tombol aksi (Watched, Like, Watchlist) ───────────
            Spacer(modifier = Modifier.height(27.dp))

            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                // Watched: kotak 40x40dp, mata 40x26dp
                val watchedIconColor by animateColorAsState(
                    targetValue   = if (watched) WatchedActiveColor else SecondaryText,
                    animationSpec = tween(200), label = "watchedColor"
                )
                ActionButtonColumn(
                    label      = "Watched",
                    labelColor = watchedIconColor,
                    onClick    = {
                        watched = !watched
                        onToggleWatched()
                    },
                    modifier   = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector        = if (watched) Icons.Filled.RemoveRedEye else Icons.Outlined.RemoveRedEye,
                        contentDescription = "Watched",
                        tint               = watchedIconColor,
                        modifier           = Modifier.size(width = 40.dp, height = 26.dp)
                    )
                }

                // Favorite: kotak 40x40dp, hati 34dp
                val likeIconColor by animateColorAsState(
                    targetValue   = if (liked) LikeActiveColor else SecondaryText,
                    animationSpec = tween(200), label = "likeColor"
                )
                ActionButtonColumn(
                    label      = "Favorite",
                    labelColor = likeIconColor,
                    onClick    = {
                        liked = !liked
                        onToggleLike()
                    },
                    modifier   = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector        = if (liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint               = likeIconColor,
                        modifier           = Modifier.size(34.dp)
                    )
                }

                // Watchlist: kotak 40x40dp, jam 34dp + badge 12dp
                val watchlistIconColor by animateColorAsState(
                    targetValue   = if (saved) WatchlistActiveColor else SecondaryText,
                    animationSpec = tween(200), label = "watchlistColor"
                )
                ActionButtonColumn(
                    label      = "Watchlist",
                    labelColor = watchlistIconColor,
                    onClick    = {
                        saved = !saved
                        onToggleWatchlist()
                    },
                    modifier   = Modifier.weight(1f)
                ) {
                    WatchlistIcon(
                        isActive      = saved,
                        activeColor   = WatchlistActiveColor,
                        inactiveColor = SecondaryText
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
            HorizontalDivider(color = DividerColor, thickness = 0.5.dp)

            // ── 3. Bintang rating (shared FilmverseStarRatingPicker) ──────
            Spacer(modifier = Modifier.height(17.dp))

            Column(
                modifier            = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                FilmverseStarRatingPicker(
                    rating          = userRating,
                    onRatingChanged = { newRating ->
                        onRatingChanged(newRating)
                        if (newRating > 0f && !watched) {
                            watched = true
                        }
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text       = if (userRating > 0f) "Rated" else "Rate",
                    fontSize   = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color      = SecondaryText,
                    textAlign  = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(
                color = FilmverseBorder.copy(alpha = 0.4f),
                thickness = 0.5.dp,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = {
                        onDismiss()
                        onShare()
                    })
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Share film",
                    tint = FilmverseOffWhite.copy(alpha = 0.8f),
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Share film",
                    fontSize = 15.sp,
                    color = FilmverseOffWhite
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = {
                        onDismiss()
                        onAddToList()
                    })
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PlaylistAdd,
                    contentDescription = "Add to list",
                    tint = FilmverseOffWhite.copy(alpha = 0.8f),
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Add to list",
                    fontSize = 15.sp,
                    color = FilmverseOffWhite
                )
            }
        }
    }
}

// ──────────────────────────────────────────────────────────────────────────────
// SUB-COMPOSABLE: Tombol aksi dengan kotak ikon ukuran tetap 40x40dp
// ──────────────────────────────────────────────────────────────────────────────
@Composable
private fun ActionButtonColumn(
    label     : String,
    labelColor: Color,
    onClick   : () -> Unit,
    modifier  : Modifier = Modifier,
    iconSlot  : @Composable () -> Unit
) {
    Column(
        modifier            = modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication        = null,
                onClick           = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Kotak tetap 40x40dp agar titik tengah ikon sejajar di ketiga kolom
        Box(
            modifier         = Modifier.size(ACTION_ICON_BOX_SIZE),
            contentAlignment = Alignment.Center
        ) {
            iconSlot()
        }

        // Jarak ikon → teks label sama di ketiga kolom (±8dp), baseline sejajar
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text       = label,
            fontSize   = 15.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Normal,
            color      = labelColor,
            textAlign  = TextAlign.Center
        )
    }
}

// ──────────────────────────────────────────────────────────────────────────────
// SUB-COMPOSABLE: Ikon Watchlist (lingkaran 34dp + badge 12dp dalam kotak 40x40dp)
// ──────────────────────────────────────────────────────────────────────────────
@Composable
private fun WatchlistIcon(
    isActive     : Boolean,
    activeColor  : Color,
    inactiveColor: Color,
    modifier     : Modifier = Modifier
) {
    Box(
        modifier         = modifier.size(ACTION_ICON_BOX_SIZE),
        contentAlignment = Alignment.Center
    ) {
        if (isActive) {
            // Jam bulat solid biru muda ±34dp
            Box(
                modifier         = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(activeColor),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(18.dp)) {
                    val stroke = 2.dp.toPx()
                    val center = Offset(size.width / 2f, size.height / 2f)
                    // Jarum jam ke arah 12
                    drawLine(
                        color       = Color.White,
                        start       = center,
                        end         = Offset(center.x, center.y - 6.dp.toPx()),
                        strokeWidth = stroke,
                        cap         = StrokeCap.Round
                    )
                    // Jarum jam ke arah 3
                    drawLine(
                        color       = Color.White,
                        start       = center,
                        end         = Offset(center.x + 5.dp.toPx(), center.y),
                        strokeWidth = stroke,
                        cap         = StrokeCap.Round
                    )
                }
            }

            // Badge minus abu ±12dp di sudut kanan bawah
            Box(
                modifier         = Modifier
                    .size(12.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(Color(0xFF8E9193)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .height(1.5.dp)
                        .background(Color.White, RoundedCornerShape(1.dp))
                )
            }
        } else {
            // Jam outline ±34dp saat belum aktif
            Icon(
                imageVector        = Icons.Outlined.Schedule,
                contentDescription = null,
                tint               = inactiveColor,
                modifier           = Modifier.size(34.dp)
            )
        }
    }
}
