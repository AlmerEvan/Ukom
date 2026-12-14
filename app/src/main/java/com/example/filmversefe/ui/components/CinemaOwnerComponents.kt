package com.example.filmversefe.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.filmversefe.ui.theme.FilmverseBorder
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.theme.PlusJakartaSans

// =========================================================================
// 1. DESIGN TOKENS (WARNA & DIMENSI) - CinemaOwnerDefaults
// =========================================================================
object CinemaOwnerDefaults {
    // Screen Background
    val BackgroundScreen = Color(0xFF0B0F17)

    // PartnershipStatusCard Gradient & Borders
    val CardGradientStart = Color(0xFF192338)
    val CardGradientEnd = Color(0xFF121927)
    val CardBorder = Color(0xFF334155).copy(alpha = 0.70f) // border-slate-700/70
    val CardAmbientGlow = Color(0xFFDC2626).copy(alpha = 0.10f) // bg-red-600/10
    val DividerColor = Color(0xFF334155).copy(alpha = 0.60f) // bg-slate-700/60

    // Status Badge - AKTIF (Emerald)
    val StatusActiveBg = Color(0xFF10B981).copy(alpha = 0.15f) // bg-emerald-500/15
    val StatusActiveBorder = Color(0xFF10B981).copy(alpha = 0.30f) // border-emerald-500/30
    val StatusActiveText = Color(0xFF34D399) // text-emerald-400
    val StatusActiveGlow = Color(0xFF10B981).copy(alpha = 0.35f) // glow-emerald

    // Status Badge - NONAKTIF (Alternative Red)
    val StatusInactiveBg = Color(0xFFEF4444).copy(alpha = 0.15f)
    val StatusInactiveBorder = Color(0xFFEF4444).copy(alpha = 0.30f)
    val StatusInactiveText = Color(0xFFF87171)
    val StatusInactiveGlow = Color(0xFFEF4444).copy(alpha = 0.35f)

    // Text Slate Palette (Tailwind)
    val TextWhite = Color.White
    val TextSlate100 = Color(0xFFF1F5F9)
    val TextSlate200 = Color(0xFFE2E8F0)
    val TextSlate300 = Color(0xFFCBD5E1)
    val TextSlate400 = Color(0xFF94A3B8)
    val TextSlate500 = Color(0xFF64748B)

    // Red Accent (Icons & Pin)
    val RedAccent = Color(0xFFEF4444) // text-red-500
    val RedAccentBg = Color(0xFFEF4444).copy(alpha = 0.10f) // bg-red-500/10
    val RedAccentBorder = Color(0xFFEF4444).copy(alpha = 0.30f) // border-red-500/30

    // Menu Action Cards
    val MenuCardBg = Color(0xFF141C2B) // bg-[#141C2B]
    val MenuCardBorder = Color(0xFF1E293B) // border-slate-800
    val MenuBadgeBg = Color(0xFF1E293B).copy(alpha = 0.80f) // bg-slate-800/80
    val MenuBadgeBorder = Color(0xFF334155).copy(alpha = 0.60f) // border-slate-700/60
    val FooterIconBoxBg = Color(0xFF1E293B).copy(alpha = 0.80f) // bg-slate-800/80
    val FooterIconBoxBorder = Color(0xFF334155) // border-slate-700

    // Dimensions
    val CardCornerRadius = 16.dp
    val MenuIconBoxCornerRadius = 12.dp
    val FooterIconBoxCornerRadius = 8.dp
    val ScreenPadding = 20.dp
    val CardPadding = 20.dp
    val MenuCardPadding = 16.dp
    val ContentSpacing = 20.dp
    val MenuSpacing = 12.dp
    val MaxContentWidth = 430.dp
}

// Typography Platform & LineHeight Styles
private val defaultPlatformStyle = PlatformTextStyle(includeFontPadding = false)
private val defaultLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)

// =========================================================================
// 2. SVG IMAGE VECTOR HELPERS & DEFINITIONS (PERSIS DARI PATH HTML)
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

/** Ikon Pin Lokasi Alamat */
val CinemaLocationPinIcon: ImageVector by lazy {
    createFilledVector(
        name = "CinemaLocationPin",
        pathData = "M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7zm0 9.5c-1.38 0-2.5-1.12-2.5-2.5s1.12-2.5 2.5-2.5 2.5 1.12 2.5 2.5-1.12 2.5-2.5 2.5z"
    )
}

/** Ikon Total Studio (Monitor / Layar) */
val CinemaMonitorIcon: ImageVector by lazy {
    createStrokedVector(
        name = "CinemaMonitor",
        pathData = "M4 3h16a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2z M8 21h8 M12 17v4",
        strokeWidth = 2f
    )
}

/** Ikon Owner (User Profile) */
val CinemaUserIcon: ImageVector by lazy {
    createStrokedVector(
        name = "CinemaUser",
        pathData = "M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2 M12 3a4 4 0 1 0 0 8a4 4 0 0 0 0-8z",
        strokeWidth = 2f
    )
}

/** Card 1: Info Bioskop Icon */
val MenuInfoIcon: ImageVector by lazy {
    createFilledVector(
        name = "MenuInfo",
        pathData = "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-6h2v6zm0-8h-2V7h2v2z"
    )
}

/** Card 2: Jadwal Tayang Icon */
val MenuShowtimesIcon: ImageVector by lazy {
    createFilledVector(
        name = "MenuShowtimes",
        pathData = "M19 4h-1V2h-2v2H8V2H6v2H5c-1.11 0-1.99.9-1.99 2L3 20c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm0 16H5V9h14v11zM9 11H7v2h2v-2zm4 0h-2v2h2v-2zm4 0h-2v2h2v-2zm-8 4H7v2h2v-2zm4 0h-2v2h2v-2zm4 0h-2v2h2v-2z"
    )
}

/** Card 3: Kelola Studio Icon */
val MenuStudiosIcon: ImageVector by lazy {
    createFilledVector(
        name = "MenuStudios",
        pathData = "M4 6.47L5.76 10H20v8H4V6.47M22 4h-4l2 4h-3l-2-4h-2l2 4h-3l-2-4H8l2 4H7L5 4H4c-1.1 0-1.99.9-1.99 2L2 18c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V4z"
    )
}

/** Card 4: Laporan Penjualan Icon */
val MenuSalesReportIcon: ImageVector by lazy {
    createFilledVector(
        name = "MenuSalesReport",
        pathData = "M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z"
    )
}

/** Card 5: Film Tayang Icon */
val MenuSubmissionsIcon: ImageVector by lazy {
    createFilledVector(
        name = "MenuSubmissions",
        pathData = "M18 4l2 4h-3l-2-4h-2l2 4h-3l-2-4H8l2 4H7L5 4H4c-1.1 0-1.99.9-1.99 2L2 18c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V4h-4zM8 17H6v-2h2v2zm0-4H6v-2h2v2zm6 4h-4v-2h4v2zm0-4h-4v-2h4v2zm4 4h-2v-2h2v2zm0-4h-2v-2h2v2z"
    )
}

/** Chevron Right Icon */
val MenuChevronRightIcon: ImageVector by lazy {
    createStrokedVector(
        name = "MenuChevronRight",
        pathData = "M9 5l7 7-7 7",
        strokeWidth = 2f
    )
}

// =========================================================================
// 3. DATA CLASSES
// =========================================================================
data class PartnershipStatusData(
    val cinemaName: String = "Ciplaz Sidoarjo XXI",
    val address: String = "City Plaza Sidoarjo, Lantai 2, Jl. Diponegoro No. 2, Sidokumpul, Sidoarjo, Sidoarjo",
    val studioCount: Int = 3,
    val ownerName: String = "Owner Ciplaz XXI",
    val isActive: Boolean = true
)

data class CinemaMenuItemData(
    val id: String,
    val title: String,
    val description: String,
    val badgeText: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

// =========================================================================
// 4. ATOMIC COMPONENTS (BADGE & ICON BOXES)
// =========================================================================

/**
 * Badge Status Kemitraan (Pill hijau AKTIF dengan titik denyut animasi,
 * atau merah NONAKTIF jika status false).
 */
@Composable
fun PartnershipStatusBadge(
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulseTransition")
    val dotAlpha by if (isActive) {
        infiniteTransition.animateFloat(
            initialValue = 0.4f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulseAlpha"
        )
    } else {
        remember { mutableStateOf(1f) }
    }

    val bgColor = if (isActive) CinemaOwnerDefaults.StatusActiveBg else CinemaOwnerDefaults.StatusInactiveBg
    val borderColor = if (isActive) CinemaOwnerDefaults.StatusActiveBorder else CinemaOwnerDefaults.StatusInactiveBorder
    val textColor = if (isActive) CinemaOwnerDefaults.StatusActiveText else CinemaOwnerDefaults.StatusInactiveText
    val glowColor = if (isActive) CinemaOwnerDefaults.StatusActiveGlow else CinemaOwnerDefaults.StatusInactiveGlow

    Box(
        modifier = modifier
            .drawBehind {
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(glowColor, Color.Transparent),
                        center = center,
                        radius = size.maxDimension / 2f + 6.dp.toPx()
                    ),
                    topLeft = Offset(-4.dp.toPx(), -4.dp.toPx()),
                    size = Size(size.width + 8.dp.toPx(), size.height + 8.dp.toPx()),
                    cornerRadius = CornerRadius(size.height / 2f + 4.dp.toPx())
                )
            }
            .clip(CircleShape)
            .background(bgColor)
            .border(width = 1.dp, color = borderColor, shape = CircleShape)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Titik 6dp denyut
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .graphicsLayer { alpha = dotAlpha }
                    .clip(CircleShape)
                    .background(textColor)
            )

            // Teks Status
            Text(
                text = if (isActive) "ACTIVE" else "INACTIVE",
                style = TextStyle(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 0.55.sp, // 0.05em
                    color = textColor,
                    platformStyle = defaultPlatformStyle,
                    lineHeightStyle = defaultLineHeightStyle
                )
            )
        }
    }
}

/**
 * Item Info Footer (Total Studio / Owner)
 */
@Composable
private fun CinemaFooterInfoBox(
    icon: ImageVector,
    label: String,
    value: String,
    isValueTruncated: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Kotak Ikon 24dp
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(CinemaOwnerDefaults.FooterIconBoxCornerRadius))
                .background(CinemaOwnerDefaults.FooterIconBoxBg)
                .border(
                    width = 1.dp,
                    color = CinemaOwnerDefaults.FooterIconBoxBorder,
                    shape = RoundedCornerShape(CinemaOwnerDefaults.FooterIconBoxCornerRadius)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = CinemaOwnerDefaults.TextSlate400,
                modifier = Modifier.size(14.dp)
            )
        }

        // Teks Label & Nilai
        Column(modifier = if (isValueTruncated) Modifier.weight(1f, fill = false) else Modifier) {
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.sp,
                    color = CinemaOwnerDefaults.TextSlate400,
                    platformStyle = defaultPlatformStyle,
                    lineHeightStyle = defaultLineHeightStyle
                )
            )
            Text(
                text = value,
                style = TextStyle(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = CinemaOwnerDefaults.TextSlate200,
                    platformStyle = defaultPlatformStyle,
                    lineHeightStyle = defaultLineHeightStyle
                ),
                maxLines = if (isValueTruncated) 1 else Int.MAX_VALUE,
                overflow = if (isValueTruncated) TextOverflow.Ellipsis else TextOverflow.Clip
            )
        }
    }
}

// =========================================================================
// 5. KOMPONEN UTAMA A: PartnershipStatusCard
// =========================================================================

/**
 * Kartu Status Kemitraan Bioskop.
 * Bentuk: rounded 16dp, border slate-700/70, padding 20dp, shadow-xl.
 * Latar: gradient #192338 -> #121927 dengan ambient glow merah di kanan atas.
 */
@Composable
fun PartnershipStatusCard(
    data: PartnershipStatusData,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(CinemaOwnerDefaults.CardCornerRadius),
                clip = false
            )
            .clip(RoundedCornerShape(CinemaOwnerDefaults.CardCornerRadius))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        CinemaOwnerDefaults.CardGradientStart,
                        CinemaOwnerDefaults.CardGradientEnd
                    )
                )
            )
            .border(
                width = 1.dp,
                color = CinemaOwnerDefaults.CardBorder,
                shape = RoundedCornerShape(CinemaOwnerDefaults.CardCornerRadius)
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(CinemaOwnerDefaults.CardPadding)
        ) {
            // Cinema Title Headline
            Text(
                text = data.cinemaName,
                style = TextStyle(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.ExtraBold, // 800
                    fontSize = 20.sp,
                    letterSpacing = (-0.5).sp, // -0.025em
                    color = CinemaOwnerDefaults.TextWhite,
                    platformStyle = defaultPlatformStyle,
                    lineHeightStyle = defaultLineHeightStyle
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Address with Geolocation Pin
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = CinemaLocationPinIcon,
                    contentDescription = "Location Pin",
                    tint = CinemaOwnerDefaults.RedAccent,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(16.dp)
                )

                Text(
                    text = data.address,
                    style = TextStyle(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp,
                        lineHeight = 19.5.sp, // leading-relaxed
                        color = CinemaOwnerDefaults.TextSlate300,
                        platformStyle = defaultPlatformStyle,
                        lineHeightStyle = defaultLineHeightStyle
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Horizontal Divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(CinemaOwnerDefaults.DividerColor)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Metadata Footer: 2 Kolom (Total Studio & Owner)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Kolom 1: Total Studio
                CinemaFooterInfoBox(
                    icon = CinemaMonitorIcon,
                    label = "Total Studios",
                    value = "${data.studioCount} Studios",
                    isValueTruncated = false,
                    modifier = Modifier.weight(1f)
                )

                // Kolom 2: Owner
                CinemaFooterInfoBox(
                    icon = CinemaUserIcon,
                    label = "Owner",
                    value = data.ownerName,
                    isValueTruncated = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// =========================================================================
// 6. KOMPONEN UTAMA C: MenuActionCard (Reusable)
// =========================================================================

/**
 * Kartu Aksi Menu Operasional Bioskop.
 * Bentuk: rounded 16dp, background #141C2B, border #1E293B, padding 16dp, shadow-md.
 * Ripple klik aktif di seluruh kartu.
 */
@Composable
fun MenuActionCard(
    item: CinemaMenuItemData,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(CinemaOwnerDefaults.CardCornerRadius),
                clip = false
            )
            .clip(RoundedCornerShape(CinemaOwnerDefaults.CardCornerRadius))
            .background(CinemaOwnerDefaults.MenuCardBg)
            .border(
                width = 1.dp,
                color = CinemaOwnerDefaults.MenuCardBorder,
                shape = RoundedCornerShape(CinemaOwnerDefaults.CardCornerRadius)
            )
            .clickable(onClick = item.onClick)
            .padding(CinemaOwnerDefaults.MenuCardPadding)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Sisi Kiri: Ikon + Kolom Teks Judul & Deskripsi
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Kotak Ikon 44dp
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(CinemaOwnerDefaults.MenuIconBoxCornerRadius))
                        .background(CinemaOwnerDefaults.RedAccentBg)
                        .border(
                            width = 1.dp,
                            color = CinemaOwnerDefaults.RedAccentBorder,
                            shape = RoundedCornerShape(CinemaOwnerDefaults.MenuIconBoxCornerRadius)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = CinemaOwnerDefaults.RedAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Kolom Teks
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    Text(
                        text = item.title,
                        style = TextStyle(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = CinemaOwnerDefaults.TextWhite,
                            platformStyle = defaultPlatformStyle,
                            lineHeightStyle = defaultLineHeightStyle
                        )
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = item.description,
                        style = TextStyle(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                            lineHeight = 16.5.sp, // leading-snug
                            color = CinemaOwnerDefaults.TextSlate400,
                            platformStyle = defaultPlatformStyle,
                            lineHeightStyle = defaultLineHeightStyle
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Sisi Kanan: Badge Pill + Chevron Right
            Column(
                modifier = Modifier.padding(start = 8.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Badge Pill
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(CinemaOwnerDefaults.MenuBadgeBg)
                        .border(
                            width = 1.dp,
                            color = CinemaOwnerDefaults.MenuBadgeBorder,
                            shape = CircleShape
                        )
                        .padding(horizontal = 10.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.badgeText,
                        style = TextStyle(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            color = CinemaOwnerDefaults.TextSlate400,
                            platformStyle = defaultPlatformStyle,
                            lineHeightStyle = defaultLineHeightStyle
                        )
                    )
                }

                // Chevron Right Icon 16dp
                Icon(
                    imageVector = MenuChevronRightIcon,
                    contentDescription = "Navigate",
                    tint = CinemaOwnerDefaults.TextSlate500,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// =========================================================================
// 7. KOMPONEN UTAMA B: OperationalMenuSection
// =========================================================================

/**
 * Seksi Menu Operasional Bioskop.
 * Berisi judul seksi rata tengah dan daftar 5 MenuActionCard.
 */
@Composable
fun OperationalMenuSection(
    items: List<CinemaMenuItemData>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
    ) {
        // Judul Seksi Rata Tengah
        Text(
            text = "Cinema Operational Menu",
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            style = TextStyle(
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 0.5.sp,
                color = CinemaOwnerDefaults.TextSlate400,
                textAlign = TextAlign.Center,
                platformStyle = defaultPlatformStyle,
                lineHeightStyle = defaultLineHeightStyle
            )
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Daftar Kartu Menu ditumpuk vertikal dengan jarak 12dp
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(CinemaOwnerDefaults.MenuSpacing)
        ) {
            items.forEach { menuItem ->
                MenuActionCard(item = menuItem)
            }
        }
    }
}

// =========================================================================
// 8. SCREEN CONTENT CONTAINER LENGKAP (SESUAI HTML)
// =========================================================================

/**
 * Konten Utama Layar Cinema Owner Cards sesuai spesifikasi HTML.
 * Menggabungkan PartnershipStatusCard dan OperationalMenuSection dengan
 * lebar maksimal 430dp, padding 20dp, jarak vertikal 20dp, dan scrollable.
 */
@Composable
fun CinemaOwnerCardsContent(
    statusData: PartnershipStatusData = PartnershipStatusData(),
    onInfoClick: () -> Unit = {},
    onShowtimesClick: () -> Unit = {},
    onStudiosClick: () -> Unit = {},
    onSalesReportClick: () -> Unit = {},
    onSubmissionsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val menuItems = remember(
        onInfoClick,
        onShowtimesClick,
        onStudiosClick,
        onSalesReportClick,
        onSubmissionsClick
    ) {
        listOf(
            CinemaMenuItemData(
                id = "info",
                title = "Cinema Info",
                description = "Manage address, contact, and general cinema facilities",
                badgeText = "Profile",
                icon = MenuInfoIcon,
                onClick = onInfoClick
            ),
            CinemaMenuItemData(
                id = "showtimes",
                title = "Showtimes",
                description = "Manage movie showtimes, studios, and ticket pricing",
                badgeText = "Showtimes",
                icon = MenuShowtimesIcon,
                onClick = onShowtimesClick
            ),
            CinemaMenuItemData(
                id = "studios",
                title = "Manage Studios",
                description = "Add cinema studios, seating capacity, and studio layout",
                badgeText = "Studios",
                icon = MenuStudiosIcon,
                onClick = onStudiosClick
            ),
            CinemaMenuItemData(
                id = "sales",
                title = "Sales Report",
                description = "Monitor seat occupancy statistics and ticket sales revenue",
                badgeText = "Sales Report",
                icon = MenuSalesReportIcon,
                onClick = onSalesReportClick
            ),
            CinemaMenuItemData(
                id = "films",
                title = "Films in Cinema",
                description = "Submit movies to appear on FilmVerse's In Cinema page",
                badgeText = "Submissions",
                icon = MenuSubmissionsIcon,
                onClick = onSubmissionsClick
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CinemaOwnerDefaults.BackgroundScreen),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = CinemaOwnerDefaults.MaxContentWidth)
                .verticalScroll(rememberScrollState())
                .padding(CinemaOwnerDefaults.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(CinemaOwnerDefaults.ContentSpacing)
        ) {
            // A. PartnershipStatusCard
            PartnershipStatusCard(data = statusData)

            // B. OperationalMenuSection
            OperationalMenuSection(items = menuItems)
        }
    }
}

// =========================================================================
// 9. CINEMA OWNER TOP BAR COMPONENT
// =========================================================================

/**
 * Top bar seragam untuk layar menu operasional cinema owner.
 * Desain dan tipografi identik dengan top bar Studio Location:
 * - Layout: Box dengan teks judul di tengah (centered) dan padding horizontal 48dp
 * - Font: MaterialTheme.typography.titleMedium 18sp Light color FilmverseLightGray (#94A3B8)
 * - Icon: IconButton tanpa border di pojok kiri dan kanan
 * - Garis pembatas: HorizontalDivider 0.5dp
 */
@Composable
fun CinemaOwnerTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
    actions: @Composable (RowScope.() -> Unit)? = null
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = FilmverseOffWhite
                    )
                }
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 0.2.sp,
                    color = FilmverseLightGray,
                    textAlign = TextAlign.Center
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 48.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (actions != null) {
                Row(
                    modifier = Modifier.align(Alignment.CenterEnd),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    actions()
                }
            }
        }

        if (showDivider) {
            HorizontalDivider(
                color = FilmverseBorder.copy(alpha = 0.5f),
                thickness = 0.5.dp
            )
        }
    }
}

// =========================================================================
// 10. PREVIEWS (360dp & 412dp)
// =========================================================================

@Preview(
    name = "Cinema Owner Cards - Width 360dp",
    showBackground = true,
    backgroundColor = 0xFF0B0F17,
    widthDp = 360
)
@Composable
fun CinemaOwnerCardsPreview360() {
    CinemaOwnerCardsContent()
}

@Preview(
    name = "Cinema Owner Cards - Width 412dp",
    showBackground = true,
    backgroundColor = 0xFF0B0F17,
    widthDp = 412
)
@Composable
fun CinemaOwnerCardsPreview412() {
    CinemaOwnerCardsContent()
}

@Preview(
    name = "Cinema Owner Cards - Inactive State",
    showBackground = true,
    backgroundColor = 0xFF0B0F17,
    widthDp = 412
)
@Composable
fun CinemaOwnerCardsPreviewInactive() {
    CinemaOwnerCardsContent(
        statusData = PartnershipStatusData(
            cinemaName = "Ciplaz Sidoarjo XXI",
            address = "City Plaza Sidoarjo, Lantai 2, Jl. Diponegoro No. 2, Sidokumpul, Sidoarjo, Sidoarjo",
            studioCount = 3,
            ownerName = "Owner Ciplaz XXI",
            isActive = false
        )
    )
}
