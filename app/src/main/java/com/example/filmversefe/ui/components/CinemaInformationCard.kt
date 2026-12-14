package com.example.filmversefe.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.filmversefe.ui.theme.PlusJakartaSans

// =========================================================================
// 1. DESIGN TOKENS (WARNA & DIMENSI)
// =========================================================================
private object InfoCardTokens {
    val CardBg = Color(0xFF131A26)
    val CardBorder = Color(0xFF1F293D)
    val HeaderGradStart = Color(0xFF172030)
    val HeaderGradEnd = Color(0xFF131A26)
    val DividerColor = Color(0xFF1F293D).copy(alpha = 0.60f)

    // Brand Ticket Badge
    val BrandBadgeBg = Color(0xFF450A0A).copy(alpha = 0.40f)
    val BrandBadgeBorder = Color(0xFFEF4444).copy(alpha = 0.30f)
    val RedAccent = Color(0xFFEF4444)
    val RedIcon = Color(0xFFF87171)

    // Partner Pill
    val PartnerPillBg = Color(0xFF10B981).copy(alpha = 0.10f)
    val PartnerPillBorder = Color(0xFF10B981).copy(alpha = 0.25f)
    val EmeraldAccent = Color(0xFF34D399)

    // Detail Row Icon Box
    val IconBoxBg = Color(0xFF1F293D).copy(alpha = 0.60f)
    val IconBoxBorder = Color(0xFF334155).copy(alpha = 0.60f)

    // Text Palette
    val TextWhite = Color.White
    val TextSlate200 = Color(0xFFE2E8F0)
    val TextSlate300 = Color(0xFFCBD5E1)
    val TextSlate400 = Color(0xFF94A3B8)

    // Studio Badge
    val StudioBadgeBg = Color(0xFF1E293B)
    val StudioBadgeBorder = Color(0xFF334155)

    // Add Phone Button
    val AddBtnBg = Color(0xFF450A0A).copy(alpha = 0.30f)
    val AddBtnBorder = Color(0xFFEF4444).copy(alpha = 0.25f)
    val AddBtnText = Color(0xFFF87171)
}

private val defaultPlatformStyle = PlatformTextStyle(includeFontPadding = false)
private val defaultLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)

// =========================================================================
// 2. VECTOR ICONS (PERSIS PATH DARI SVG HTML)
// =========================================================================
private fun createFilledVector(name: String, pathData: String): ImageVector {
    val builder = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    )
    builder.addPath(
        pathData = PathParser().parsePathString(pathData).toNodes(),
        fill = SolidColor(Color.White)
    )
    return builder.build()
}

private fun createStrokedVector(name: String, pathData: String, strokeWidth: Float = 2f): ImageVector {
    val builder = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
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

/** Red Cinema Brand Badge Icon (Ticket / Projector slate) */
private val CinemaBrandBadgeIcon: ImageVector by lazy {
    createFilledVector(
        name = "CinemaBrandBadge",
        pathData = "M19 2H5c-1.1 0-1.99.9-1.99 2L3 20c0 1.1.89 2 1.99 2H19c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zm-1 16H6v-2h12v2zm0-4H6v-2h12v2zm0-4H6V8h12v2zM6 6V4h12v2H6z"
    )
}

/** Location Pin Icon (Stroked with inner circle) */
private val LocationPinStrokedIcon: ImageVector by lazy {
    createStrokedVector(
        name = "LocationPinStroked",
        pathData = "M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z M12 13a3 3 0 1 0 0-6 3 3 0 0 0 0 6z",
        strokeWidth = 2f
    )
}

/** City Skyline Building Icon */
private val CityBuildingIcon: ImageVector by lazy {
    createStrokedVector(
        name = "CityBuilding",
        pathData = "M3 21h18 M5 21V7l8-4v18 M19 21V11l-6-4 M9 9v.01 M9 12v.01 M9 15v.01 M9 18v.01",
        strokeWidth = 2f
    )
}

/** Phone Receiver Icon */
private val PhoneReceiverIcon: ImageVector by lazy {
    createStrokedVector(
        name = "PhoneReceiver",
        pathData = "M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z",
        strokeWidth = 2f
    )
}

/** Monitor / Studio Screen Icon */
private val StudioScreenIcon: ImageVector by lazy {
    createStrokedVector(
        name = "StudioScreen",
        pathData = "M4 3h16a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2z M8 21h8 M12 17v4",
        strokeWidth = 2f
    )
}

// =========================================================================
// 3. KOMPONEN UTAMA: CinemaInformationCard
// =========================================================================

/**
 * Kartu Informasi Utama Bioskop (CinemaInformationCard).
 * Tampilan persis desain HTML/Tailwind dan gambar referensi:
 * - Header gradien dengan Brand Badge merah dan pill Mitra Bioskop FilmVerse
 * - 4 baris data: Alamat, Kota, Telepon, dan Jumlah Studio
 * - Pembatas indented (ml-11 setara padding start 44dp)
 */
@Composable
fun CinemaInformationCard(
    cinemaName: String,
    address: String,
    city: String,
    phone: String?,
    studioCount: Int,
    onAddPhoneClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(16.dp),
                clip = false
            )
            .clip(RoundedCornerShape(16.dp))
            .background(InfoCardTokens.CardBg)
            .border(
                width = 1.dp,
                color = InfoCardTokens.CardBorder,
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {

            // ── HEADER: Cinema Brand & Partner Pill ──────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                InfoCardTokens.HeaderGradStart,
                                InfoCardTokens.HeaderGradEnd
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = InfoCardTokens.CardBorder.copy(alpha = 0.80f),
                        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                    )
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Red Cinema Brand Badge Icon (48dp x 48dp)
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(InfoCardTokens.BrandBadgeBg)
                            .border(
                                width = 1.dp,
                                color = InfoCardTokens.BrandBadgeBorder,
                                shape = RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = CinemaBrandBadgeIcon,
                            contentDescription = null,
                            tint = InfoCardTokens.RedAccent,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    // Cinema Title & Partner Pill
                    Column {
                        Text(
                            text = cinemaName,
                            style = TextStyle(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                letterSpacing = (-0.3).sp,
                                color = InfoCardTokens.TextWhite,
                                platformStyle = defaultPlatformStyle,
                                lineHeightStyle = defaultLineHeightStyle
                            )
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Green Partner Pill
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(InfoCardTokens.PartnerPillBg)
                                .border(
                                    width = 1.dp,
                                    color = InfoCardTokens.PartnerPillBorder,
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(InfoCardTokens.EmeraldAccent)
                                )
                                Text(
                                    text = "FilmVerse Cinema Partner",
                                    style = TextStyle(
                                        fontFamily = PlusJakartaSans,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                        color = InfoCardTokens.EmeraldAccent,
                                        platformStyle = defaultPlatformStyle,
                                        lineHeightStyle = defaultLineHeightStyle
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // ── BODY: Detail Information Rows ───────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // ROW 1: ALAMAT
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(InfoCardTokens.IconBoxBg)
                            .border(
                                width = 1.dp,
                                color = InfoCardTokens.IconBoxBorder,
                                shape = RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = LocationPinStrokedIcon,
                            contentDescription = null,
                            tint = InfoCardTokens.RedIcon,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ADDRESS",
                            style = TextStyle(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.sp,
                                letterSpacing = 0.55.sp,
                                color = InfoCardTokens.TextSlate400,
                                platformStyle = defaultPlatformStyle,
                                lineHeightStyle = defaultLineHeightStyle
                            )
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = address,
                            style = TextStyle(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                color = InfoCardTokens.TextSlate200,
                                platformStyle = defaultPlatformStyle,
                                lineHeightStyle = defaultLineHeightStyle
                            )
                        )
                    }
                }

                // Divider (Indented 46dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 46.dp)
                        .height(1.dp)
                        .background(InfoCardTokens.DividerColor)
                )

                // ROW 2: KOTA
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(InfoCardTokens.IconBoxBg)
                            .border(
                                width = 1.dp,
                                color = InfoCardTokens.IconBoxBorder,
                                shape = RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = CityBuildingIcon,
                            contentDescription = null,
                            tint = InfoCardTokens.TextSlate300,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CITY",
                            style = TextStyle(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.sp,
                                letterSpacing = 0.55.sp,
                                color = InfoCardTokens.TextSlate400,
                                platformStyle = defaultPlatformStyle,
                                lineHeightStyle = defaultLineHeightStyle
                            )
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = city,
                            style = TextStyle(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = InfoCardTokens.TextWhite,
                                platformStyle = defaultPlatformStyle,
                                lineHeightStyle = defaultLineHeightStyle
                            )
                        )
                    }
                }

                // Divider (Indented 46dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 46.dp)
                        .height(1.dp)
                        .background(InfoCardTokens.DividerColor)
                )

                // ROW 3: TELEPON
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(InfoCardTokens.IconBoxBg)
                            .border(
                                width = 1.dp,
                                color = InfoCardTokens.IconBoxBorder,
                                shape = RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = PhoneReceiverIcon,
                            contentDescription = null,
                            tint = InfoCardTokens.TextSlate300,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PHONE",
                            style = TextStyle(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.sp,
                                letterSpacing = 0.55.sp,
                                color = InfoCardTokens.TextSlate400,
                                platformStyle = defaultPlatformStyle,
                                lineHeightStyle = defaultLineHeightStyle
                            )
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        if (!phone.isNullOrBlank()) {
                            Text(
                                text = phone,
                                style = TextStyle(
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = InfoCardTokens.TextWhite,
                                    platformStyle = defaultPlatformStyle,
                                    lineHeightStyle = defaultLineHeightStyle
                                )
                            )
                        } else {
                            Text(
                                text = "Not set",
                                style = TextStyle(
                                    fontFamily = PlusJakartaSans,
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 13.sp,
                                    color = InfoCardTokens.TextSlate400,
                                    platformStyle = defaultPlatformStyle,
                                    lineHeightStyle = defaultLineHeightStyle
                                )
                            )
                        }
                    }

                    // Button Tambah / Ubah
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(InfoCardTokens.AddBtnBg)
                            .border(
                                width = 1.dp,
                                color = InfoCardTokens.AddBtnBorder,
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clickable(onClick = onAddPhoneClick)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (phone.isNullOrBlank()) "Add" else "Edit",
                            style = TextStyle(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = InfoCardTokens.AddBtnText,
                                platformStyle = defaultPlatformStyle,
                                lineHeightStyle = defaultLineHeightStyle
                            )
                        )
                    }
                }

                // Divider (Indented 46dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 46.dp)
                        .height(1.dp)
                        .background(InfoCardTokens.DividerColor)
                )

                // ROW 4: JUMLAH STUDIO
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(InfoCardTokens.IconBoxBg)
                            .border(
                                width = 1.dp,
                                color = InfoCardTokens.IconBoxBorder,
                                shape = RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = StudioScreenIcon,
                            contentDescription = null,
                            tint = InfoCardTokens.TextSlate300,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "STUDIO COUNT",
                            style = TextStyle(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.sp,
                                letterSpacing = 0.55.sp,
                                color = InfoCardTokens.TextSlate400,
                                platformStyle = defaultPlatformStyle,
                                lineHeightStyle = defaultLineHeightStyle
                            )
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "$studioCount Active Studios",
                            style = TextStyle(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = InfoCardTokens.TextWhite,
                                platformStyle = defaultPlatformStyle,
                                lineHeightStyle = defaultLineHeightStyle
                            )
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================
// 4. PREVIEW
// =========================================================================

@Preview(
    name = "Cinema Information Card Preview",
    showBackground = true,
    backgroundColor = 0xFF0A0E17,
    widthDp = 390
)
@Composable
fun CinemaInformationCardPreview() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        CinemaInformationCard(
            cinemaName = "Ciplaz Sidoarjo XXI",
            address = "City Plaza Sidoarjo, Lantai 2, Jl. Diponegoro No. 2, Sidokumpul, Sidoarjo",
            city = "Sidoarjo",
            phone = null,
            studioCount = 3
        )
    }
}
