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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.filmversefe.data.api.StudioItem
import com.example.filmversefe.ui.theme.PlusJakartaSans

// =========================================================================
// 1. DESIGN TOKENS
// =========================================================================
private object StudioCardTokens {
    val CardBg = Color(0xFF131926)
    val CardBorder = Color.White.copy(alpha = 0.08f)

    // Tag (REGULAR, IMAX, etc.)
    val TagBg = Color(0xFF1E293B).copy(alpha = 0.80f)
    val TagBorder = Color(0xFF334155).copy(alpha = 0.60f)
    val TagText = Color(0xFF94A3B8)

    // Action buttons
    val EditIconColor = Color(0xFF94A3B8)
    val DeleteIconColor = Color(0xFFEF4444).copy(alpha = 0.90f)

    // Info row (kursi)
    val InfoIconColor = Color(0xFF64748B)
    val InfoTextMuted = Color(0xFF94A3B8)
    val InfoTextHighlight = Color(0xFFCBD5E1)

    // Button "Atur Kursi"
    val ButtonBg = Color(0xFF450A0A).copy(alpha = 0.40f)
    val ButtonBorder = Color(0xFFEF4444).copy(alpha = 0.30f)
    val ButtonText = Color(0xFFF87171)
}

private val defaultPlatformStyle = PlatformTextStyle(includeFontPadding = false)
private val defaultLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)

// =========================================================================
// 2. VECTOR ICONS (PERSIS SVG HTML)
// =========================================================================
private fun createFilledVector(
    name: String,
    pathData: String,
    viewportWidth: Float = 20f,
    viewportHeight: Float = 20f,
    defaultWidth: Dp = 20.dp,
    defaultHeight: Dp = 20.dp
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

/** Edit Pencil Icon */
private val EditPencilIcon: ImageVector by lazy {
    createStrokedVector(
        name = "EditPencilIcon",
        pathData = "M17 3a2.828 2.828 0 1 1 4 4L7.5 20.5 2 22l1.5-5.5L17 3z",
        strokeWidth = 2f
    )
}

/** Trash / Delete Icon with inner lines */
private val TrashRibsIcon: ImageVector by lazy {
    createStrokedVector(
        name = "TrashRibsIcon",
        pathData = "M3 6h18 M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6 M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2 M10 11v6 M14 11v6",
        strokeWidth = 2f
    )
}

/** Info Circle Icon */
private val InfoCircleIcon: ImageVector by lazy {
    createStrokedVector(
        name = "InfoCircleIcon",
        pathData = "M12 2a10 10 0 1 0 10 10A10 10 0 0 0 12 2z M12 16v-4 M12 8h.01",
        strokeWidth = 2f
    )
}

/** Cinema Seat / Chair Icon */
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

// =========================================================================
// 3. KOMPONEN UTAMA: StudioOwnerCard
// =========================================================================

/**
 * Kartu Studio untuk Layar Kelola Studio Pemilik Bioskop.
 * Desain presisi sesuai HTML Tailwind dan preview gambar.
 */
@Composable
fun StudioOwnerCard(
    studio: StudioItem,
    onEdit: () -> Unit,
    onManageSeats: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infoAnnotated = buildAnnotatedString {
        withStyle(SpanStyle(color = StudioCardTokens.InfoTextMuted, fontWeight = FontWeight.Normal)) {
            append("${studio.capacity ?: 0} seats (")
        }
        withStyle(SpanStyle(color = StudioCardTokens.InfoTextHighlight, fontWeight = FontWeight.SemiBold)) {
            append("${studio.seatCount} seats generated")
        }
        withStyle(SpanStyle(color = StudioCardTokens.InfoTextMuted, fontWeight = FontWeight.Normal)) {
            append(")")
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(16.dp),
                clip = false
            )
            .clip(RoundedCornerShape(16.dp))
            .background(StudioCardTokens.CardBg)
            .border(
                width = 1.dp,
                color = StudioCardTokens.CardBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {

            // Header: Nama Studio + Tag Tipe & Tombol Aksi (Edit, Hapus)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Sisi Kiri: Nama Studio & Tag Tipe
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = studio.name,
                        style = TextStyle(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            letterSpacing = (-0.3).sp,
                            color = Color.White,
                            platformStyle = defaultPlatformStyle,
                            lineHeightStyle = defaultLineHeightStyle
                        )
                    )

                    // Tag Tipe (e.g. REGULAR, IMAX)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(StudioCardTokens.TagBg)
                            .border(
                                width = 1.dp,
                                color = StudioCardTokens.TagBorder,
                                shape = RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = studio.type.uppercase(),
                            style = TextStyle(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Medium,
                                fontSize = 10.sp,
                                color = StudioCardTokens.TagText,
                                platformStyle = defaultPlatformStyle,
                                lineHeightStyle = defaultLineHeightStyle
                            )
                        )
                    }
                }

                // Sisi Kanan: Edit & Delete Buttons
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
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
                            contentDescription = "Edit Studio",
                            tint = StudioCardTokens.EditIconColor,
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
                            imageVector = TrashRibsIcon,
                            contentDescription = "Delete Studio",
                            tint = StudioCardTokens.DeleteIconColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Info Kursi Row
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = InfoCircleIcon,
                    contentDescription = null,
                    tint = StudioCardTokens.InfoIconColor,
                    modifier = Modifier.size(14.dp)
                )

                Text(
                    text = infoAnnotated,
                    style = TextStyle(
                        fontFamily = PlusJakartaSans,
                        fontSize = 12.sp,
                        platformStyle = defaultPlatformStyle,
                        lineHeightStyle = defaultLineHeightStyle
                    )
                )
            }

            // Tombol "Atur Kursi"
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(StudioCardTokens.ButtonBg)
                    .border(
                        width = 1.dp,
                        color = StudioCardTokens.ButtonBorder,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable(onClick = onManageSeats)
                    .padding(vertical = 10.dp, horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = CinemaSeatIcon,
                        contentDescription = null,
                        tint = StudioCardTokens.ButtonText,
                        modifier = Modifier.size(16.dp)
                    )

                    Text(
                        text = "Manage Seats",
                        style = TextStyle(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = StudioCardTokens.ButtonText,
                            platformStyle = defaultPlatformStyle,
                            lineHeightStyle = defaultLineHeightStyle
                        )
                    )
                }
            }
        }
    }
}

// =========================================================================
// 4. PREVIEWS
// =========================================================================

@Preview(
    name = "Studio Cards Preview",
    showBackground = true,
    backgroundColor = 0xFF0B0F17,
    widthDp = 420
)
@Composable
fun StudioOwnerCardPreview() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Card 1: Studio 1 REGULAR
        StudioOwnerCard(
            studio = StudioItem(
                id = 1,
                name = "Studio 1",
                capacity = 0,
                type = "REGULAR",
                seatCount = 60
            ),
            onEdit = {},
            onManageSeats = {},
            onDelete = {}
        )

        // Card 2: Studio 2 REGULAR
        StudioOwnerCard(
            studio = StudioItem(
                id = 2,
                name = "Studio 2",
                capacity = 0,
                type = "REGULAR",
                seatCount = 60
            ),
            onEdit = {},
            onManageSeats = {},
            onDelete = {}
        )

        // Card 3: Studio IMAX
        StudioOwnerCard(
            studio = StudioItem(
                id = 3,
                name = "Studio IMAX",
                capacity = 0,
                type = "IMAX",
                seatCount = 60
            ),
            onEdit = {},
            onManageSeats = {},
            onDelete = {}
        )
    }
}
