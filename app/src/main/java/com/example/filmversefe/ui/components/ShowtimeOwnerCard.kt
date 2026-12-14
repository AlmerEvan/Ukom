package com.example.filmversefe.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.filmversefe.data.api.ShowtimeOwnerItem
import com.example.filmversefe.ui.theme.PlusJakartaSans
import com.example.filmversefe.ui.utils.ImageLoaderUtils
import java.text.NumberFormat
import java.util.Locale

// =========================================================================
// 1. DESIGN TOKENS (WARNA & DIMENSI PERSIS HTML)
// =========================================================================
private object ShowtimeTokens {
    val CardBg = Color(0xFF161C28).copy(alpha = 0.90f)
    val CardBorder = Color(0xFF232D3F)
    val BorderMuted = Color(0xFF232D3F).copy(alpha = 0.60f)

    val BrandRed = Color(0xFFE50914)
    val Slate200 = Color(0xFFE2E8F0)
    val Slate300 = Color(0xFFCBD5E1)
    val Slate400 = Color(0xFF94A3B8)
    val Slate500 = Color(0xFF64748B)
    val Slate700 = Color(0xFF334155)
    val Slate800 = Color(0xFF1E293B)
    val Emerald400 = Color(0xFF34D399)
    val Emerald500 = Color(0xFF10B981)
    val Amber400 = Color(0xFFFBBF24)
}

private val defaultPlatformStyle = PlatformTextStyle(includeFontPadding = false)
private val defaultLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)

// =========================================================================
// 2. VECTOR ICONS (PERSIS PATH SVG DARI HTML)
// =========================================================================
private fun createFilledVector(
    name: String,
    pathData: String,
    viewportWidth: Float = 24f,
    viewportHeight: Float = 24f,
    defaultWidth: Dp = 24.dp,
    defaultHeight: Dp = 24.dp
): ImageVector {
    val builder = ImageVector.Builder(
        name = name,
        defaultWidth = defaultWidth,
        defaultHeight = defaultHeight,
        viewportWidth = viewportWidth,
        viewportHeight = viewportHeight
    )
    builder.addPath(
        pathData = PathParser().parsePathString(pathData).toNodes(),
        fill = SolidColor(Color.White)
    )
    return builder.build()
}

private fun createStrokedVector(
    name: String,
    pathData: String,
    strokeWidth: Float = 2f,
    viewportWidth: Float = 24f,
    viewportHeight: Float = 24f,
    defaultWidth: Dp = 24.dp,
    defaultHeight: Dp = 24.dp
): ImageVector {
    val builder = ImageVector.Builder(
        name = name,
        defaultWidth = defaultWidth,
        defaultHeight = defaultHeight,
        viewportWidth = viewportWidth,
        viewportHeight = viewportHeight
    )
    builder.addPath(
        pathData = PathParser().parsePathString(pathData).toNodes(),
        stroke = SolidColor(Color.White),
        strokeLineWidth = strokeWidth,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
    )
    return builder.build()
}

/** Clock Icon (Circle + Hand, Stroke 2.2f) */
private val ClockStrokedIcon: ImageVector by lazy {
    createStrokedVector(
        name = "ClockIcon",
        pathData = "M12 2a10 10 0 1 0 10 10A10 10 0 0 0 12 2z M12 6v6l4 2",
        strokeWidth = 2.2f
    )
}

/** Cinema Seat / Chair Icon (Viewbox 20x20) */
private val CinemaSeatIcon: ImageVector by lazy {
    createFilledVector(
        name = "CinemaSeatIcon",
        pathData = "M7 2a2 2 0 0 0-2 2v1H4a2 2 0 0 0-2 2v7a2 2 0 0 0 2 2h1v1a2 2 0 0 0 2 2h6a2 2 0 0 0 2-2v-1h1a2 2 0 0 0 2-2V7a2 2 0 0 0-2-2h-1V4a2 2 0 0 0-2-2H7zm0 2h6v1H7V4zm-3 5h12v4H4V9z",
        viewportWidth = 20f,
        viewportHeight = 20f,
        defaultWidth = 20.dp,
        defaultHeight = 20.dp
    )
}

/** Edit Pencil Icon */
private val EditPencilIcon: ImageVector by lazy {
    createStrokedVector(
        name = "EditPencilIcon",
        pathData = "M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7 M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z",
        strokeWidth = 2f
    )
}

/** Trash / Delete Icon */
private val TrashCanIcon: ImageVector by lazy {
    createStrokedVector(
        name = "TrashCanIcon",
        pathData = "M3 6h18 M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6 M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2",
        strokeWidth = 2f
    )
}

// =========================================================================
// 3. KOMPONEN UTAMA: ShowtimeOwnerCard
// =========================================================================

/**
 * Kartu Jadwal Tayang untuk Layar Pemilik Bioskop (Kelola Jam Tayang).
 * Desain dan layout presisi sesuai HTML Tailwind dan preview gambar.
 */
@Composable
fun ShowtimeOwnerCard(
    showtime: ShowtimeOwnerItem,
    onDelete: () -> Unit,
    onEdit: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val posterImageModel = remember(showtime.filmPoster) {
        ImageLoaderUtils.getImageModel(context, showtime.filmPoster)
            ?: ImageLoaderUtils.normalizeUrl(showtime.filmPoster)
            ?: showtime.filmPoster
    }

    val rupiahStr = remember(showtime.price) {
        val numberPart = NumberFormat.getNumberInstance(Locale("in", "ID")).format(showtime.price)
        "Rp$numberPart"
    }

    val timeRangeStr = remember(showtime.startTime, showtime.endTime) {
        val startStr = try {
            if (showtime.startTime.contains("T")) {
                showtime.startTime.substringAfter("T").take(5)
            } else if (showtime.startTime.contains(" ")) {
                showtime.startTime.substringAfter(" ").take(5)
            } else {
                showtime.startTime.take(5)
            }
        } catch (_: Exception) { showtime.startTime }

        val endStr = if (!showtime.endTime.isNullOrBlank()) {
            try {
                if (showtime.endTime.contains("T")) {
                    showtime.endTime.substringAfter("T").take(5)
                } else if (showtime.endTime.contains(" ")) {
                    showtime.endTime.substringAfter(" ").take(5)
                } else {
                    showtime.endTime.take(5)
                }
            } catch (_: Exception) { "" }
        } else ""

        if (endStr.isNotBlank()) "$startStr - $endStr" else startStr
    }

    val studioTypeDisplay = remember(showtime.studioType, showtime.studioName) {
        val raw = showtime.studioType ?: ""
        when (raw.trim().uppercase()) {
            "IMAX" -> "IMAX"
            "DOLBY", "DOLBY_ATMOS", "DOLBY ATMOS" -> "Dolby Atmos"
            "PREMIERE", "PREMIER" -> "Premiere"
            "REGULAR", "REGULER" -> "Reguler"
            else -> {
                val studio = showtime.studioName ?: ""
                when {
                    studio.contains("IMAX", ignoreCase = true) -> "IMAX"
                    studio.contains("Dolby", ignoreCase = true) -> "Dolby Atmos"
                    studio.contains("Premiere", ignoreCase = true) -> "Premiere"
                    else -> "Reguler"
                }
            }
        }
    }

    // Occupancy calculation
    val totalSeats = if (showtime.totalSeats > 0) showtime.totalSeats else 60
    val bookedSeats = showtime.bookedSeats.coerceAtLeast(0)
    val fraction = (bookedSeats.toFloat() / totalSeats.toFloat()).coerceIn(0f, 1f)
    val percent = (fraction * 100).toInt()

    val (occupancyText, occupancyColor, occupancyIconColor, barColor) = remember(bookedSeats, totalSeats, percent) {
        when {
            bookedSeats == 0 -> Quadruple(
                "0/$totalSeats booked",
                ShowtimeTokens.Slate400,
                ShowtimeTokens.Slate500,
                ShowtimeTokens.BrandRed
            )
            percent >= 75 -> Quadruple(
                "$bookedSeats/$totalSeats booked (Almost Full)",
                ShowtimeTokens.Amber400,
                ShowtimeTokens.Amber400,
                ShowtimeTokens.Amber400
            )
            else -> Quadruple(
                "$bookedSeats/$totalSeats booked ($percent%)",
                ShowtimeTokens.Emerald400,
                ShowtimeTokens.Emerald400,
                ShowtimeTokens.Emerald500
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(16.dp),
                clip = false
            )
            .clip(RoundedCornerShape(16.dp))
            .background(ShowtimeTokens.CardBg)
            .border(
                width = 1.dp,
                color = ShowtimeTokens.CardBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {

            // Top Area: Poster + Details
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Poster Film Thumbnail (78dp x 108dp)
                Box(
                    modifier = Modifier
                        .size(width = 78.dp, height = 108.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF000000),
                                    Color(0xFF18181B),
                                    Color(0xFF292524)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = ShowtimeTokens.Slate700.copy(alpha = 0.60f),
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Movie,
                        contentDescription = null,
                        tint = ShowtimeTokens.BrandRed.copy(alpha = 0.50f),
                        modifier = Modifier.size(32.dp)
                    )

                    if (!showtime.filmPoster.isNullOrBlank() && posterImageModel != null) {
                        AsyncImage(
                            model = posterImageModel,
                            contentDescription = showtime.filmTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // Film Info Details
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 56.dp) // Ruang tombol action di pojok kanan atas
                ) {
                    // Movie Title
                    Text(
                        text = showtime.filmTitle ?: "Film Title",
                        style = TextStyle(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            letterSpacing = (-0.3).sp,
                            color = Color.White,
                            platformStyle = defaultPlatformStyle,
                            lineHeightStyle = defaultLineHeightStyle
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Clock, Studio & Time Range Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = ClockStrokedIcon,
                            contentDescription = null,
                            tint = ShowtimeTokens.BrandRed,
                            modifier = Modifier.size(14.dp)
                        )

                        Text(
                            text = showtime.studioName ?: "Studio 1",
                            style = TextStyle(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = ShowtimeTokens.Slate300,
                                platformStyle = defaultPlatformStyle,
                                lineHeightStyle = defaultLineHeightStyle
                            )
                        )

                        Text(
                            text = "•",
                            style = TextStyle(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Normal,
                                fontSize = 12.sp,
                                color = ShowtimeTokens.Slate500,
                                platformStyle = defaultPlatformStyle,
                                lineHeightStyle = defaultLineHeightStyle
                            )
                        )

                        Text(
                            text = timeRangeStr,
                            style = TextStyle(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Color.White,
                                platformStyle = defaultPlatformStyle,
                                lineHeightStyle = defaultLineHeightStyle
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Studio Tag & Occupancy Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Tag Pill (e.g. Reguler, IMAX, Dolby Atmos)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(ShowtimeTokens.Slate800.copy(alpha = 0.80f))
                                .border(
                                    width = 1.dp,
                                    color = ShowtimeTokens.Slate700.copy(alpha = 0.60f),
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = studioTypeDisplay,
                                style = TextStyle(
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 10.sp,
                                    color = ShowtimeTokens.Slate400,
                                    platformStyle = defaultPlatformStyle,
                                    lineHeightStyle = defaultLineHeightStyle
                                )
                            )
                        }

                        // Occupancy Status
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = CinemaSeatIcon,
                                contentDescription = null,
                                tint = occupancyIconColor,
                                modifier = Modifier.size(12.dp)
                            )

                            Text(
                                text = occupancyText,
                                style = TextStyle(
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = if (bookedSeats > 0) FontWeight.SemiBold else FontWeight.Medium,
                                    fontSize = 11.sp,
                                    color = occupancyColor,
                                    platformStyle = defaultPlatformStyle,
                                    lineHeightStyle = defaultLineHeightStyle
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Price Bottom Row
                    Text(
                        text = rupiahStr,
                        style = TextStyle(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            letterSpacing = (-0.3).sp,
                            color = ShowtimeTokens.BrandRed,
                            platformStyle = defaultPlatformStyle,
                            lineHeightStyle = defaultLineHeightStyle
                        )
                    )
                }
            }

            // Occupancy Bar Footer
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(ShowtimeTokens.BorderMuted)
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Seat Capacity",
                    style = TextStyle(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        color = ShowtimeTokens.Slate400,
                        platformStyle = defaultPlatformStyle,
                        lineHeightStyle = defaultLineHeightStyle
                    )
                )

                // Progress Bar (128dp x 6dp)
                Box(
                    modifier = Modifier
                        .width(128.dp)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(ShowtimeTokens.Slate800)
                ) {
                    if (fraction > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(fraction)
                                .clip(CircleShape)
                                .background(barColor)
                        )
                    }
                }
            }
        }

        // Top Right Action Controls: Edit & Trash
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onEdit),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = EditPencilIcon,
                    contentDescription = "Edit Showtime",
                    tint = ShowtimeTokens.Slate400,
                    modifier = Modifier.size(16.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onDelete),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = TrashCanIcon,
                    contentDescription = "Delete Showtime",
                    tint = ShowtimeTokens.BrandRed.copy(alpha = 0.90f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)

// =========================================================================
// 4. PREVIEW
// =========================================================================

@Preview(
    name = "Showtime Owner Cards Preview",
    showBackground = true,
    backgroundColor = 0xFF05070B,
    widthDp = 420
)
@Composable
fun ShowtimeOwnerCardPreview() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Card 1: 0% Empty
        ShowtimeOwnerCard(
            showtime = ShowtimeOwnerItem(
                id = 1,
                filmTitle = "Clayface",
                studioName = "Studio 1",
                studioType = "REGULAR",
                startTime = "2026-11-25T14:00:00",
                endTime = "2026-11-25T16:00:00",
                price = 45000L,
                bookedSeats = 0,
                totalSeats = 60
            ),
            onDelete = {}
        )

        // Card 2: 63% IMAX
        ShowtimeOwnerCard(
            showtime = ShowtimeOwnerItem(
                id = 2,
                filmTitle = "The Batman Part II",
                studioName = "Studio 2",
                studioType = "IMAX",
                startTime = "2026-11-25T16:30:00",
                endTime = "2026-11-25T18:45:00",
                price = 45000L,
                bookedSeats = 38,
                totalSeats = 60
            ),
            onDelete = {}
        )

        // Card 3: 87% Dolby Atmos (Hampir Penuh)
        ShowtimeOwnerCard(
            showtime = ShowtimeOwnerItem(
                id = 3,
                filmTitle = "Clayface",
                studioName = "Studio 1",
                studioType = "DOLBY_ATMOS",
                startTime = "2026-11-25T19:15:00",
                endTime = "2026-11-25T21:15:00",
                price = 50000L,
                bookedSeats = 52,
                totalSeats = 60
            ),
            onDelete = {}
        )
    }
}
