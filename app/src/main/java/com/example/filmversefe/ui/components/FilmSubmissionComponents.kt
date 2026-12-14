package com.example.filmversefe.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import com.example.filmversefe.data.api.FilmSubmissionItem
import com.example.filmversefe.ui.theme.PlusJakartaSans
import com.example.filmversefe.ui.utils.ImageLoaderUtils
import com.example.filmversefe.ui.viewmodel.owner.FilmSubmissionTab

// =========================================================================
// 1. DESIGN TOKENS
// =========================================================================
private object FilmCardTokens {
    val CardBg = Color(0xFF131926)
    val CardBorder = Color.White.copy(alpha = 0.08f)
    val PosterBg = Color(0xFF1E293B).copy(alpha = 0.90f)
    val PosterBorder = Color.White.copy(alpha = 0.10f)

    val RedActive = Color(0xFFEF4444)
    val RedBtnBg = Color(0xFFEF4444).copy(alpha = 0.10f)
    val RedBtnBorder = Color(0xFFEF4444).copy(alpha = 0.50f)
    val RedBtnText = Color(0xFFF87171)

    // Status: Disetujui
    val ApprovedBg = Color(0xFF10B981).copy(alpha = 0.15f)
    val ApprovedBorder = Color(0xFF10B981).copy(alpha = 0.30f)
    val ApprovedText = Color(0xFF34D399)

    // Status: Menunggu
    val PendingBg = Color(0xFFF59E0B).copy(alpha = 0.15f)
    val PendingBorder = Color(0xFFF59E0B).copy(alpha = 0.30f)
    val PendingText = Color(0xFFFBBF24)

    // Status: Ditolak
    val RejectedBg = Color(0xFFEF4444).copy(alpha = 0.15f)
    val RejectedBorder = Color(0xFFEF4444).copy(alpha = 0.30f)
    val RejectedText = Color(0xFFF87171)

    // Text palette
    val Slate400 = Color(0xFF94A3B8)
    val Slate500 = Color(0xFF64748B)
    val Slate800 = Color(0xFF1E293B)
}

private val defaultPlatformStyle = PlatformTextStyle(includeFontPadding = false)
private val defaultLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)

// =========================================================================
// 2. VECTOR ICONS (PERSIS SVG HTML)
// =========================================================================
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

/** Filmstrip placeholder icon */
private val FilmstripStrokedIcon: ImageVector by lazy {
    createStrokedVector(
        name = "FilmstripStroked",
        pathData = "M3 5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5z M7 3v18 M17 3v18 M3 8h4 M3 16h4 M17 8h4 M17 16h4 M3 12h18",
        strokeWidth = 1.8f
    )
}

/** Checkmark icon */
private val CheckmarkStrokedIcon: ImageVector by lazy {
    createStrokedVector(
        name = "CheckmarkStroked",
        pathData = "M4.5 12.75l6 6 9-13.5",
        strokeWidth = 2.5f
    )
}

/** Clock / pending icon */
private val ClockStrokedIcon: ImageVector by lazy {
    createStrokedVector(
        name = "ClockStroked",
        pathData = "M12 2a10 10 0 1 0 10 10A10 10 0 0 0 12 2z M12 6v6l4 2",
        strokeWidth = 2.2f
    )
}

/** Cross / rejected icon */
private val CrossStrokedIcon: ImageVector by lazy {
    createStrokedVector(
        name = "CrossStroked",
        pathData = "M6 18L18 6M6 6l12 12",
        strokeWidth = 2.2f
    )
}

// =========================================================================
// 3. NAVIGATION TABS (3 TAB: DISETUJUI, MENUNGGU, DITOLAK)
// =========================================================================

/**
 * Filter Tabs Navigasi Film Tayang (Hanya 3 Tab).
 * Desain presisi sesuai HTML Tailwind dan preview gambar.
 */
@Composable
fun FilmStatusFilterTabs(
    selectedTab: FilmSubmissionTab,
    onTabSelected: (FilmSubmissionTab) -> Unit,
    counts: Map<FilmSubmissionTab, Int> = emptyMap(),
    modifier: Modifier = Modifier
) {
    val tabs = listOf(
        FilmSubmissionTab.APPROVED to "Approved",
        FilmSubmissionTab.PENDING to "Pending",
        FilmSubmissionTab.REJECTED to "Rejected"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { (tab, label) ->
            val isSelected = selectedTab == tab
            val count = counts[tab] ?: 0

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onTabSelected(tab) }
                    )
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = label,
                            style = TextStyle(
                                fontFamily = PlusJakartaSans,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = if (isSelected) FilmCardTokens.RedActive else FilmCardTokens.Slate400,
                                platformStyle = defaultPlatformStyle,
                                lineHeightStyle = defaultLineHeightStyle
                            )
                        )

                        // Count Pill Badge
                        val (badgeBg, badgeBorder, badgeText) = when (tab) {
                            FilmSubmissionTab.APPROVED -> Triple(
                                FilmCardTokens.ApprovedBg,
                                FilmCardTokens.ApprovedBorder,
                                FilmCardTokens.ApprovedText
                            )
                            FilmSubmissionTab.PENDING -> Triple(
                                FilmCardTokens.PendingBg,
                                FilmCardTokens.PendingBorder,
                                FilmCardTokens.PendingText
                            )
                            else -> Triple(
                                FilmCardTokens.Slate800,
                                Color.White.copy(alpha = 0.05f),
                                FilmCardTokens.Slate400
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(badgeBg)
                                .border(1.dp, badgeBorder, CircleShape)
                                .padding(horizontal = 6.dp, vertical = 1.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = count.toString(),
                                style = TextStyle(
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = badgeText,
                                    platformStyle = defaultPlatformStyle,
                                    lineHeightStyle = defaultLineHeightStyle
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Red underline indicator (hanya pada tab aktif)
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.80f)
                                .height(2.5.dp)
                                .clip(RoundedCornerShape(100.dp))
                                .background(FilmCardTokens.RedActive)
                                .shadow(
                                    elevation = 4.dp,
                                    shape = RoundedCornerShape(100.dp),
                                    ambientColor = FilmCardTokens.RedActive,
                                    spotColor = FilmCardTokens.RedActive
                                )
                        )
                    } else {
                        Spacer(modifier = Modifier.height(2.5.dp))
                    }
                }
            }
        }
    }
}

// =========================================================================
// 4. MOVIE CARD: FilmSubmissionCard
// =========================================================================

/**
 * Kartu Film Tayang untuk Pemilik Bioskop.
 * Desain presisi sesuai HTML Tailwind dan preview gambar.
 */
@Composable
fun FilmSubmissionCard(
    item: FilmSubmissionItem,
    onRequestRemoval: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(16.dp),
                clip = false
            )
            .clip(RoundedCornerShape(16.dp))
            .background(FilmCardTokens.CardBg)
            .border(
                width = 1.dp,
                color = FilmCardTokens.CardBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Sisi Kiri: Poster + Judul + Status Badge
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Poster Placeholder (56dp x 80dp)
                Box(
                    modifier = Modifier
                        .size(width = 56.dp, height = 80.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(FilmCardTokens.PosterBg)
                        .border(
                            width = 1.dp,
                            color = FilmCardTokens.PosterBorder,
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    val context = LocalContext.current
                    val posterModel = remember(item.posterUrl) {
                        ImageLoaderUtils.getImageModel(context, item.posterUrl)
                            ?: ImageLoaderUtils.normalizeUrl(item.posterUrl)
                            ?: item.posterUrl
                    }

                    Icon(
                        imageVector = FilmstripStrokedIcon,
                        contentDescription = null,
                        tint = FilmCardTokens.Slate500,
                        modifier = Modifier.size(24.dp)
                    )

                    if (!item.posterUrl.isNullOrBlank() && posterModel != null) {
                        AsyncImage(
                            model = posterModel,
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // Info Judul & Status
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title ?: item.titleId,
                        style = TextStyle(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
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

                    // Status Badge + chip pencabutan dalam satu baris (posisi chip sama)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusBadge(status = item.status)

                        if (item.removalStatus != "none" && item.removalStatus != "approved") {
                            RemovalBadge(removalStatus = item.removalStatus)
                        }
                    }

                    // Alasan Penolakan (jika ditolak & ada alasan)
                    if (item.status == "rejected" && !item.rejectionReason.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Reason: ${item.rejectionReason}",
                            style = TextStyle(
                                fontFamily = PlusJakartaSans,
                                fontSize = 11.sp,
                                color = FilmCardTokens.Slate400,
                                platformStyle = defaultPlatformStyle
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Status Permintaan Pencabutan dipindah ke baris chip di atas
                }
            }

            // Sisi Kanan: Tombol "Request Removal" (hanya jika disetujui & belum diajukan cabut)
            if (item.status == "approved" && item.removalStatus == "none") {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(FilmCardTokens.RedBtnBg)
                        .border(
                            width = 1.dp,
                            color = FilmCardTokens.RedBtnBorder,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable(onClick = onRequestRemoval)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Request Removal",
                        style = TextStyle(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = FilmCardTokens.RedBtnText,
                            platformStyle = defaultPlatformStyle,
                            lineHeightStyle = defaultLineHeightStyle
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(status: String) {
    val (label, bg, border, textColor, icon) = when (status) {
        "approved" -> Quintuple(
            "Approved",
            FilmCardTokens.ApprovedBg,
            FilmCardTokens.ApprovedBorder,
            FilmCardTokens.ApprovedText,
            CheckmarkStrokedIcon
        )
        "pending" -> Quintuple(
            "Pending",
            FilmCardTokens.PendingBg,
            FilmCardTokens.PendingBorder,
            FilmCardTokens.PendingText,
            ClockStrokedIcon
        )
        else -> Quintuple(
            "Rejected",
            FilmCardTokens.RejectedBg,
            FilmCardTokens.RejectedBorder,
            FilmCardTokens.RejectedText,
            CrossStrokedIcon
        )
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 3.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = textColor,
                    platformStyle = defaultPlatformStyle,
                    lineHeightStyle = defaultLineHeightStyle
                )
            )
        }
    }
}

@Composable
private fun RemovalBadge(removalStatus: String) {
    val (label, bg, textColor) = when (removalStatus) {
        "pending" -> Triple("Removal Requested", Color(0xFF7C2D12), Color(0xFFFB923C))
        "approved" -> Triple("Removed", Color(0xFF1E293B), FilmCardTokens.Slate400)
        else -> return
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Medium,
                fontSize = 10.sp,
                color = textColor,
                platformStyle = defaultPlatformStyle,
                lineHeightStyle = defaultLineHeightStyle
            )
        )
    }
}

private data class Quintuple<A, B, C, D, E>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E
)

// =========================================================================
// 5. PREVIEWS
// =========================================================================

@Preview(
    name = "Filter Tabs & Movie Card Preview",
    showBackground = true,
    backgroundColor = 0xFF0B0F17,
    widthDp = 420
)
@Composable
fun FilmSubmissionComponentsPreview() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Filter Tabs
        FilmStatusFilterTabs(
            selectedTab = FilmSubmissionTab.APPROVED,
            onTabSelected = {},
            counts = mapOf(
                FilmSubmissionTab.APPROVED to 6,
                FilmSubmissionTab.PENDING to 1,
                FilmSubmissionTab.REJECTED to 0
            )
        )

        // Card: Clayface (Disetujui)
        FilmSubmissionCard(
            item = FilmSubmissionItem(
                id = 1,
                title = "Clayface",
                status = "approved"
            ),
            onRequestRemoval = {}
        )

        // Card: Waiting (Menunggu)
        FilmSubmissionCard(
            item = FilmSubmissionItem(
                id = 2,
                title = "The Batman Part II",
                status = "pending"
            ),
            onRequestRemoval = {}
        )

        // Card: Rejected (Ditolak)
        FilmSubmissionCard(
            item = FilmSubmissionItem(
                id = 3,
                title = "Unknown Film",
                status = "rejected",
                rejectionReason = "Studio schedule is full"
            ),
            onRequestRemoval = {}
        )
    }
}
