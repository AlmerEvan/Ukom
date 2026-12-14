package com.example.filmversefe.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.filmversefe.R
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.utils.ImageLoaderUtils

// ==========================================
// 1. WARNA
// ==========================================
private val DetailBg          = FilmverseMidnightBlack // DIUBAH: identik dengan background screen (0xFF0A0E17) agar menyatu tanpa patahan
private val DetailTrailerBg   = Color(0xFF475869)   // abu-biru gelap sesuai referensi
private val DetailPosterBg    = Color(0xFF171F33)
private val DetailVariant     = Color(0xFFC4C7C9)
private val DetailDotsColor   = Color(0xFFE6ECF0)   // warna putih keabu-abuan terang untuk 3 titik synopsis

// ==========================================
// 2. FONT: DM Sans (judul) + Inter (semua)
// ==========================================
private val mdFontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage   = "com.google.android.gms",
    certificates      = R.array.com_google_android_gms_fonts_certs
)

private val DmSans = FontFamily(
    Font(googleFont = GoogleFont("DM Sans"), fontProvider = mdFontProvider, weight = FontWeight.SemiBold)
)

private val InterFont = FontFamily(
    Font(googleFont = GoogleFont("Inter"), fontProvider = mdFontProvider, weight = FontWeight.Normal),
    Font(googleFont = GoogleFont("Inter"), fontProvider = mdFontProvider, weight = FontWeight.Medium),
    Font(googleFont = GoogleFont("Inter"), fontProvider = mdFontProvider, weight = FontWeight.SemiBold)
)

private val mdPlatStyle = PlatformTextStyle(includeFontPadding = false)
private val mdLineStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim      = LineHeightStyle.Trim.None
)

// ==========================================
// 3. SUB-COMPOSABLE: tombol atas (hanya ikon, tanpa chip/border)
// ==========================================
@Composable
private fun TopBarIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue   = if (isPressed) 0.90f else 1f,
        animationSpec = tween(100),
        label         = "topBarScale"
    )
    Box(
        modifier = Modifier
            .size(44.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) { content() }
}

// ==========================================
// 4. MAIN COMPOSABLE: MovieDetailHeader
// ==========================================
@Composable
fun MovieDetailHeader(
    title         : String,
    year          : String,
    director      : String,
    durationText  : String,
    tagline       : String,   // tidak dipakai; dipertahankan agar signature kompatibel
    synopsis      : String,
    backdropUrl   : String?,
    posterUrl     : String?,
    onBackClick   : () -> Unit = {},
    onMoreClick   : () -> Unit = {},
    onTrailerClick: () -> Unit = {}
) {
    val context = LocalContext.current

    val trailerSource = remember { MutableInteractionSource() }
    val isTrailerPressed by trailerSource.collectIsPressedAsState()
    val trailerScale by animateFloatAsState(
        targetValue   = if (isTrailerPressed) 0.95f else 1f,
        animationSpec = tween(100), label = "trailerScale"
    )

    // Expand/collapse sinopsis via 3 titik di bawah teks
    var synopsisExpanded by remember { mutableStateOf(false) }
    var canExpand by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth().background(DetailBg)) {

        // ── 1. Hero backdrop rasio 16:9 ─────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        ) {
            val backdropModel = remember(backdropUrl) {
                ImageLoaderUtils.getBackdropImageModel(context, backdropUrl)
            }
            if (backdropModel != null) {
                AsyncImage(
                    model              = backdropModel,
                    contentDescription = null,
                    contentScale       = ContentScale.Crop,
                    modifier           = Modifier.fillMaxSize()
                )
            } else {
                Box(modifier = Modifier.fillMaxSize().background(Color(0xFF1A2235)))
            }

            // Gradient bawah: menyatu mulus ke DetailBg menjaga kontras tanpa memotong foto backdrop
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f  to Color.Transparent,
                                0.45f to Color.Transparent,
                                0.70f to DetailBg.copy(alpha = 0.35f),
                                0.88f to DetailBg.copy(alpha = 0.70f),
                                1.0f  to DetailBg
                            )
                        )
                    )
            )

            // Top scrim ringan
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent)
                        )
                    )
            )

            // Tombol back & more
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                TopBarIconButton(onClick = onBackClick, contentDescription = "Go back") {
                    Icon(
                        imageVector        = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Go back",
                        tint               = Color.White,
                        modifier           = Modifier.size(24.dp)
                    )
                }
                TopBarIconButton(onClick = onMoreClick, contentDescription = "More options") {
                    Icon(
                        imageVector        = Icons.Filled.MoreVert,
                        contentDescription = "More options",
                        tint               = Color.White,
                        modifier           = Modifier.size(24.dp)
                    )
                }
            }
        }

        // ── 2. Judul + poster overlap (-32dp dari bawah backdrop) ────────
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-32).dp)
        ) {
            val hPad         = 20.dp
            val gap          = 12.dp
            val contentWidth = maxWidth - hPad * 2
            val posterWidth  = contentWidth * 0.32f
            val leftWidth    = contentWidth - posterWidth - gap

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = hPad),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.Top
            ) {
                // ── Kolom kiri: judul, sutradara, trailer+durasi ──────────
                Column(
                    modifier = Modifier
                        .width(leftWidth)
                        .padding(top = 4.dp)
                ) {
                    // Judul film
                    Text(
                        text  = title,
                        style = TextStyle(
                            fontFamily      = DmSans,
                            fontWeight      = FontWeight.SemiBold,
                            fontSize        = 24.sp,
                            lineHeight      = 30.sp,
                            letterSpacing   = (-0.5).sp,
                            color           = Color.White,
                            platformStyle   = mdPlatStyle,
                            lineHeightStyle = mdLineStyle
                        )
                    )

                    // Jarak judul → sutradara
                    Spacer(modifier = Modifier.height(14.dp))

                    // Nama sutradara (±1.2x lebih besar, abu terang, semibold)
                    if (director.isNotBlank()) {
                        Text(
                            text  = director,
                            style = TextStyle(
                                fontFamily      = InterFont,
                                fontWeight      = FontWeight.SemiBold,
                                fontSize        = 16.sp,
                                lineHeight      = 22.sp,
                                letterSpacing   = 0.sp,
                                color           = DetailVariant,
                                platformStyle   = mdPlatStyle,
                                lineHeightStyle = mdLineStyle
                            )
                        )
                    }

                    // Jarak sutradara → tombol Trailer (sama dengan jarak judul → sutradara)
                    Spacer(modifier = Modifier.height(14.dp))

                    // Baris tombol Trailer + teks durasi (jarak 20dp)
                    Row(
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        // Tombol Trailer: visual 105x27dp, sudut 8dp (tidak terlalu bundar), tanpa border/shadow
                        Box(
                            modifier = Modifier
                                .width(105.dp)
                                .height(27.dp)
                                .graphicsLayer {
                                    scaleX = trailerScale
                                    scaleY = trailerScale
                                }
                                .clip(CircleShape)
                                .background(DetailTrailerBg)
                                .clickable(
                                    interactionSource = trailerSource,
                                    indication        = null,
                                    onClick           = onTrailerClick
                                ),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(start = 12.dp, end = 14.dp),
                                verticalAlignment     = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Start
                            ) {
                                Icon(
                                    imageVector        = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint               = Color.White,
                                    modifier           = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text  = "TRAILER",
                                    style = TextStyle(
                                        fontFamily      = InterFont,
                                        fontWeight      = FontWeight.Medium,
                                        fontSize        = 12.sp,
                                        lineHeight      = 16.sp,
                                        letterSpacing   = 1.2.sp,
                                        color           = Color.White,
                                        platformStyle   = mdPlatStyle,
                                        lineHeightStyle = mdLineStyle
                                    )
                                )
                            }
                        }

                        // Jarak tombol trailer ke durasi ±20dp
                        Spacer(modifier = Modifier.width(20.dp))

                        // Durasi di kanan tombol, sejajar vertikal
                        if (durationText.isNotBlank()) {
                            Text(
                                text  = durationText,
                                style = TextStyle(
                                    fontFamily      = InterFont,
                                    fontWeight      = FontWeight.Normal,
                                    fontSize        = 13.sp,
                                    lineHeight      = 20.sp,
                                    letterSpacing   = 0.sp,
                                    color           = DetailVariant,
                                    platformStyle   = mdPlatStyle,
                                    lineHeightStyle = mdLineStyle
                                )
                            )
                        }
                    }
                }

                // ── Poster kanan ─────────────────────────────────────────
                Box(
                    modifier = Modifier
                        .width(posterWidth)
                        .aspectRatio(2f / 3f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(DetailPosterBg)
                ) {
                    val posterModel = remember(posterUrl) {
                        ImageLoaderUtils.getImageModel(context, posterUrl)
                    }
                    AsyncImage(
                        model              = posterModel,
                        contentDescription = "$title poster",
                        contentScale       = ContentScale.Crop,
                        modifier           = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // ── 3. Sinopsis + Tombol 3 titik di tengah ───────────────────────
        val synopsisStyle = TextStyle(
            fontFamily      = InterFont,
            fontWeight      = FontWeight.Normal,
            fontSize        = 14.sp,
            lineHeight      = 22.sp,
            letterSpacing   = 0.sp,
            color           = DetailVariant,
            platformStyle   = mdPlatStyle,
            lineHeightStyle = mdLineStyle
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-20).dp)
                .padding(horizontal = 20.dp)
                .animateContentSize(animationSpec = tween(durationMillis = 250)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Teks sinopsis (TIDAK menjadi pemicu klik)
            Text(
                text     = synopsis,
                style    = synopsisStyle,
                maxLines = if (synopsisExpanded) Int.MAX_VALUE else 3,
                overflow = TextOverflow.Ellipsis,
                onTextLayout = { result ->
                    if (!synopsisExpanded) {
                        canExpand = result.hasVisualOverflow || result.lineCount > 3
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            // Tombol 3 titik: SATU-SATUNYA pemicu buka/tutup synopsis, rata tengah, ±20dp di bawah teks
            if (canExpand) {
                Spacer(modifier = Modifier.height(20.dp))

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable {
                            synopsisExpanded = !synopsisExpanded
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        repeat(3) {
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(DetailDotsColor)
                            )
                        }
                    }
                }
            }
        }

        // Jarak bawah ke section berikutnya
        Spacer(modifier = Modifier.height(16.dp))
    }
}

// ==========================================
// 5. PREVIEW
// ==========================================
@Preview(
    name            = "MovieDetailHeader Preview",
    showBackground  = true,
    backgroundColor = 0xFF0B1326,
    widthDp         = 390,
    heightDp        = 844
)
@Composable
fun MovieDetailHeaderPreview() {
    MovieDetailHeader(
        title         = "Godzilla Minus One",
        year          = "2023-11-03",
        director      = "Takashi Yamazaki",
        durationText  = "119 mins",
        tagline       = "",
        synopsis      = "In postwar Japan, Godzilla brings new devastation to an already war-weary nation. Will the devastated country muster the strength to fight back against the overwhelming odds, or will the monster doom Japan into further ruin? A powerful story of survival, sacrifice, and the resilience of the human spirit against impossible odds.",
        backdropUrl   = null,
        posterUrl     = null
    )
}
