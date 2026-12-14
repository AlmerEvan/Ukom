package com.example.filmversefe.ui.screens

import android.annotation.SuppressLint // BARU
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.webkit.CookieManager // BARU
import android.webkit.JavascriptInterface // BARU
import android.webkit.WebChromeClient // BARU
import android.webkit.WebResourceRequest // BARU
import android.webkit.WebView // BARU
import android.webkit.WebViewClient // BARU
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing // DIUBAH
import androidx.compose.animation.core.LinearEasing // DIUBAH
import androidx.compose.animation.core.RepeatMode // DIUBAH
import androidx.compose.animation.core.animateFloat // DIUBAH
import androidx.compose.animation.core.animateFloatAsState // DIUBAH
import androidx.compose.animation.core.infiniteRepeatable // DIUBAH
import androidx.compose.animation.core.keyframes // DIUBAH
import androidx.compose.animation.core.rememberInfiniteTransition // DIUBAH
import androidx.compose.animation.core.tween // DIUBAH
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas // DIUBAH
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource // DIUBAH
import androidx.compose.foundation.interaction.collectIsPressedAsState // DIUBAH
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset // DIUBAH
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn // DIUBAH
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape // DIUBAH
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.rememberUpdatedState // BARU
import androidx.compose.ui.viewinterop.AndroidView // BARU
import androidx.compose.ui.window.Dialog // BARU
import androidx.compose.ui.window.DialogProperties // BARU
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue // DIUBAH
import androidx.compose.runtime.mutableStateOf // DIUBAH
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue // DIUBAH
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset // DIUBAH
import androidx.compose.ui.graphics.Brush // DIUBAH
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect // DIUBAH
import androidx.compose.ui.graphics.StrokeCap // DIUBAH
import androidx.compose.ui.graphics.StrokeJoin // DIUBAH
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke // DIUBAH
import androidx.compose.ui.graphics.drawscope.scale // DIUBAH
import androidx.compose.ui.graphics.graphicsLayer // DIUBAH
import androidx.compose.ui.graphics.vector.PathParser // DIUBAH
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle // DIUBAH
import androidx.compose.ui.text.SpanStyle // DIUBAH
import androidx.compose.ui.text.TextStyle // DIUBAH
import androidx.compose.ui.text.buildAnnotatedString // DIUBAH
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle // DIUBAH
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle // DIUBAH
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.filmversefe.data.local.UserPreferences
import com.example.filmversefe.R
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import com.example.filmversefe.ui.components.ButtonLoadingSpinner // BARU
import com.example.filmversefe.ui.theme.FilmverseBorder
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseDarkSlateGray
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.viewmodel.ticketing.BookingStatusViewModel
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import kotlinx.coroutines.delay // DIUBAH
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// ─── DEFINISI FONT & TIPOGRAFI TARGET ────────────────────────────── // DIUBAH
private val googleFontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)
private val plusJakartaFontName = GoogleFont("Plus Jakarta Sans")
private val PlusJakartaSans = FontFamily(
    Font(googleFont = plusJakartaFontName, fontProvider = googleFontProvider, weight = FontWeight.Normal),
    Font(googleFont = plusJakartaFontName, fontProvider = googleFontProvider, weight = FontWeight.Medium),
    Font(googleFont = plusJakartaFontName, fontProvider = googleFontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = plusJakartaFontName, fontProvider = googleFontProvider, weight = FontWeight.Bold)
)
private val ColorCinemaAccent = Color(0xFFE50914)
private val ColorCinemaAccentHover = Color(0xFFC10710)

private val PlusJakartaSansFamily = PlusJakartaSans // DIUBAH
// DIUBAH
private val JetBrainsMonoFamily = FontFamily.Monospace // DIUBAH
// DIUBAH
private val BaseCardTextStyle = TextStyle( // DIUBAH
    fontFamily = PlusJakartaSansFamily, // DIUBAH
    platformStyle = PlatformTextStyle(includeFontPadding = false), // DIUBAH
    lineHeightStyle = LineHeightStyle( // DIUBAH
        alignment = LineHeightStyle.Alignment.Center, // DIUBAH
        trim = LineHeightStyle.Trim.None // DIUBAH
    ) // DIUBAH
) // DIUBAH
// DIUBAH
private val BaseMonoTextStyle = TextStyle( // DIUBAH
    fontFamily = JetBrainsMonoFamily, // DIUBAH
    platformStyle = PlatformTextStyle(includeFontPadding = false), // DIUBAH
    lineHeightStyle = LineHeightStyle( // DIUBAH
        alignment = LineHeightStyle.Alignment.Center, // DIUBAH
        trim = LineHeightStyle.Trim.None // DIUBAH
    ) // DIUBAH
) // DIUBAH

/**
 * Layar status pesanan + e-ticket inline saat PAID.
 *
 * Rute: ticketing/status/{bookingId}/{redirectUrl}
 * redirectUrl harus Uri.encode saat navigate dan Uri.decode saat dibaca.
 */
@Composable
fun BookingStatusScreen(
    viewModel: BookingStatusViewModel,
    bookingId: Int,
    redirectUrl: String,
    onBackToHome: () -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current

    // BARU: state untuk mengontrol visibilitas overlay Snap
    var showSnap by remember { mutableStateOf(redirectUrl.isNotBlank()) }

    // DIHAPUS: LaunchedEffect(redirectUrl) yang membuka Custom Tabs / browser
    // try { customTabsIntent.launchUrl(context, Uri.parse(redirectUrl)) } ...

    // Mulai polling setelah kembali dari Custom Tab
    LaunchedEffect(bookingId) {
        viewModel.startPolling(bookingId)
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.stopPolling() }
    }

    val booking = viewModel.booking
    val userPreferences = remember { UserPreferences(context) }
    val viewerName = userPreferences.username?.ifBlank { null } ?: "Attendee" // DIUBAH

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // AppBar: sama seperti Studio Location (CinemaPickerScreen)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back", // DIUBAH
                        tint = FilmverseOffWhite
                    )
                }

                Text(
                    text = "Booking Status", // DIUBAH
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
                        .padding(horizontal = 48.dp)
                )
            }

            HorizontalDivider(
                color = FilmverseBorder.copy(alpha = 0.5f),
                thickness = 0.5.dp
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                when (booking?.status) {
                    null -> {
                        // DIHAPUS: loading spinner dan teks saat perpindahan screen booking summary ke booking status
                    }

                    "PENDING" -> {
                        val fmt = remember { NumberFormat.getNumberInstance(Locale("id", "ID")) }
                        val showtime = booking.showtime
                        val movieTitle = showtime?.title?.title ?: "FilmVerse"
                        val cinemaName = showtime?.cinema?.name ?: showtime?.studio?.cinema?.name ?: "-"
                        val studioName = showtime?.studio?.name ?: "-"
                        val seatLabels = booking.seatLabels

                        val (formattedDate, formattedTime) = remember(showtime?.startTime) {
                            val raw = showtime?.startTime.orEmpty()
                            try {
                                val clean = raw.replace("T", " ").trim()
                                val parts = clean.split(" ")
                                if (parts.size >= 2) {
                                    val datePart = parts[0]
                                    val timePart = parts[1].take(5)
                                    val localDate = LocalDate.parse(datePart)
                                    val dtf = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.ENGLISH) // DIUBAH
                                    Pair(localDate.format(dtf), timePart)
                                } else if (clean.contains("-")) {
                                    val localDate = LocalDate.parse(clean.take(10))
                                    val dtf = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.ENGLISH) // DIUBAH
                                    Pair(localDate.format(dtf), "")
                                } else {
                                    Pair(raw, "")
                                }
                            } catch (_: Exception) {
                                Pair(raw, "")
                            }
                        }

                        // ─── STATE HELPER CARD ──────────────────── // DIUBAH
                        val spinnerTransition = rememberInfiniteTransition(label = "spinner") // DIUBAH
                        val spinnerRotation by spinnerTransition.animateFloat( // DIUBAH
                            initialValue = 0f, // DIUBAH
                            targetValue = 360f, // DIUBAH
                            animationSpec = infiniteRepeatable( // DIUBAH
                                animation = tween(durationMillis = 4000, easing = LinearEasing), // DIUBAH
                                repeatMode = RepeatMode.Restart // DIUBAH
                            ), // DIUBAH
                            label = "spinnerRotation" // DIUBAH
                        ) // DIUBAH
// DIUBAH
                        val clipboardManager = LocalClipboardManager.current // DIUBAH
                        var isCopied by remember { mutableStateOf(false) } // DIUBAH
                        LaunchedEffect(isCopied) { // DIUBAH
                            if (isCopied) { // DIUBAH
                                delay(2000) // DIUBAH
                                isCopied = false // DIUBAH
                            } // DIUBAH
                        } // DIUBAH
                        val copyInteractionSource = remember { MutableInteractionSource() } // DIUBAH
                        val isCopyPressed by copyInteractionSource.collectIsPressedAsState() // DIUBAH
                        val copyButtonScale by animateFloatAsState( // DIUBAH
                            targetValue = if (isCopyPressed) 0.95f else 1f, // DIUBAH
                            label = "copyButtonScale" // DIUBAH
                        ) // DIUBAH
                        val copyIconPath = remember { // DIUBAH
                            PathParser().parsePathString("M8 16H6a2 2 0 01-2-2V6a2 2 0 012-2h8a2 2 0 012 2v2m-6 12h8a2 2 0 002-2v-8a2 2 0 00-2-2h-8a2 2 0 00-2 2v8a2 2 0 002 2z").toPath() // DIUBAH
                        } // DIUBAH
// DIUBAH
                        // ─── CARD 1: PAYMENT STATUS ───────────────────────── // DIUBAH
                        Card( // DIUBAH
                            modifier = Modifier // DIUBAH
                                .fillMaxWidth() // DIUBAH
                                .widthIn(max = 448.dp), // DIUBAH
                            shape = RoundedCornerShape(24.dp), // DIUBAH
                            border = BorderStroke(1.dp, Color(0xFF1E293B)), // DIUBAH
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent) // DIUBAH
                        ) { // DIUBAH
                            Box( // DIUBAH
                                modifier = Modifier // DIUBAH
                                    .fillMaxWidth() // DIUBAH
                                    .clip(RoundedCornerShape(24.dp)) // DIUBAH
                                    .background( // DIUBAH
                                        Brush.verticalGradient( // DIUBAH
                                            colors = listOf( // DIUBAH
                                                Color(0xFF151D2C), // DIUBAH
                                                Color(0xFF101622) // DIUBAH
                                            ) // DIUBAH
                                        ) // DIUBAH
                                    ) // DIUBAH
                            ) { // DIUBAH
                                Column( // DIUBAH
                                    modifier = Modifier // DIUBAH
                                        .fillMaxWidth() // DIUBAH
                                        .padding(24.dp), // DIUBAH
                                    horizontalAlignment = Alignment.CenterHorizontally // DIUBAH
                                ) { // DIUBAH
                                    // Hanya Icon jam pasir tanpa chip pembungkus & tanpa glow
                                    Icon( // DIUBAH
                                        imageVector = Icons.Outlined.HourglassEmpty, // DIUBAH
                                        contentDescription = "Waiting", // DIUBAH
                                        tint = FilmverseCrimsonRed, // DIUBAH
                                        modifier = Modifier.size(56.dp) // DIUBAH
                                    ) // DIUBAH
// DIUBAH
                                    Spacer(modifier = Modifier.height(20.dp)) // DIUBAH
// DIUBAH
                                    // Primary Status Heading // DIUBAH
                                    Text( // DIUBAH
                                        text = "Waiting for Payment", // DIUBAH
                                        style = BaseCardTextStyle.copy( // DIUBAH
                                            fontSize = 24.sp, // DIUBAH
                                            lineHeight = 32.sp, // DIUBAH
                                            fontWeight = FontWeight.Bold, // DIUBAH
                                            letterSpacing = (-0.6).sp, // DIUBAH
                                            color = Color.White, // DIUBAH
                                            textAlign = TextAlign.Center // DIUBAH
                                        ) // DIUBAH
                                    ) // DIUBAH
// DIUBAH
                                    // Countdown Urgency Badge // DIUBAH
                                    if (viewModel.secondsRemaining > 0) { // DIUBAH
                                        val minutes = viewModel.secondsRemaining / 60 // DIUBAH
                                        val seconds = viewModel.secondsRemaining % 60 // DIUBAH
                                        Spacer(modifier = Modifier.height(8.dp)) // DIUBAH
                                        Box( // DIUBAH
                                            modifier = Modifier // DIUBAH
                                                .clip(RoundedCornerShape(50)) // DIUBAH
                                                .background(Color(0xFFF59E0B).copy(alpha = 0.10f)) // DIUBAH
                                                .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.30f), RoundedCornerShape(50)) // DIUBAH
                                                .padding(horizontal = 16.dp, vertical = 8.dp) // DIUBAH
                                        ) { // DIUBAH
                                            Row( // DIUBAH
                                                verticalAlignment = Alignment.CenterVertically, // DIUBAH
                                                horizontalArrangement = Arrangement.spacedBy(8.dp) // DIUBAH
                                            ) { // DIUBAH
                                                // Circular spinner 16dp berputar 360 derajat // DIUBAH
                                                Canvas( // DIUBAH
                                                    modifier = Modifier // DIUBAH
                                                        .size(16.dp) // DIUBAH
                                                        .graphicsLayer { rotationZ = spinnerRotation } // DIUBAH
                                                ) { // DIUBAH
                                                    val scale = size.width / 24f // DIUBAH
                                                    val strokeWidthPx = 2.5f * scale // DIUBAH
                                                    val radiusPx = 10f * scale // DIUBAH
                                                    val dashLength = 32f * scale // DIUBAH
                                                    val dashOffset = 10f * scale // DIUBAH
                                                    drawCircle( // DIUBAH
                                                        color = Color(0xFFFBBF24), // DIUBAH
                                                        radius = radiusPx, // DIUBAH
                                                        center = center, // DIUBAH
                                                        style = Stroke( // DIUBAH
                                                            width = strokeWidthPx, // DIUBAH
                                                            cap = StrokeCap.Butt, // DIUBAH
                                                            pathEffect = PathEffect.dashPathEffect( // DIUBAH
                                                                intervals = floatArrayOf(dashLength, dashLength), // DIUBAH
                                                                phase = dashOffset // DIUBAH
                                                            ) // DIUBAH
                                                        ) // DIUBAH
                                                    ) // DIUBAH
                                                } // DIUBAH
// DIUBAH
                                                val timerAnnotated = buildAnnotatedString { // DIUBAH
                                                    withStyle( // DIUBAH
                                                        SpanStyle( // DIUBAH
                                                            fontFamily = PlusJakartaSansFamily, // DIUBAH
                                                            fontWeight = FontWeight.SemiBold, // DIUBAH
                                                            fontSize = 14.sp, // DIUBAH
                                                            letterSpacing = 0.sp, // DIUBAH
                                                            color = Color(0xFFFBBF24) // DIUBAH
                                                        ) // DIUBAH
                                                    ) { // DIUBAH
                                                        append("Pay within ") // DIUBAH
                                                    } // DIUBAH
                                                    withStyle( // DIUBAH
                                                        SpanStyle( // DIUBAH
                                                            fontFamily = JetBrainsMonoFamily, // DIUBAH
                                                            fontWeight = FontWeight.SemiBold, // DIUBAH
                                                            fontSize = 14.sp, // DIUBAH
                                                            letterSpacing = 0.7.sp, // DIUBAH
                                                            color = Color(0xFFFCD34D) // DIUBAH
                                                        ) // DIUBAH
                                                    ) { // DIUBAH
                                                        append("%02d:%02d".format(minutes, seconds)) // DIUBAH
                                                    } // DIUBAH
                                                } // DIUBAH
// DIUBAH
                                                Text( // DIUBAH
                                                    text = timerAnnotated, // DIUBAH
                                                    style = BaseCardTextStyle.copy( // DIUBAH
                                                        fontSize = 14.sp, // DIUBAH
                                                        lineHeight = 20.sp // DIUBAH
                                                    ) // DIUBAH
                                                ) // DIUBAH
                                            } // DIUBAH
                                        } // DIUBAH
                                        Spacer(modifier = Modifier.height(24.dp)) // DIUBAH
                                    } else { // DIUBAH
                                        Spacer(modifier = Modifier.height(24.dp)) // DIUBAH
                                    } // DIUBAH
// DIUBAH
                                    // Order Code Copy Badge // DIUBAH
                                    Box( // DIUBAH
                                        modifier = Modifier // DIUBAH
                                            .fillMaxWidth() // DIUBAH
                                            .clip(RoundedCornerShape(16.dp)) // DIUBAH
                                            .background(Color(0xFF070A0F).copy(alpha = 0.70f)) // DIUBAH
                                            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(16.dp)) // DIUBAH
                                            .padding(14.dp) // DIUBAH
                                    ) { // DIUBAH
                                        Row( // DIUBAH
                                            modifier = Modifier.fillMaxWidth(), // DIUBAH
                                            horizontalArrangement = Arrangement.SpaceBetween, // DIUBAH
                                            verticalAlignment = Alignment.CenterVertically // DIUBAH
                                        ) { // DIUBAH
                                            Column( // DIUBAH
                                                modifier = Modifier // DIUBAH
                                                    .weight(1f) // DIUBAH
                                                    .padding(start = 4.dp) // DIUBAH
                                            ) { // DIUBAH
                                                Text( // DIUBAH
                                                    text = "Order Code", // DIUBAH
                                                    style = BaseCardTextStyle.copy( // DIUBAH
                                                        fontSize = 11.sp, // DIUBAH
                                                        lineHeight = 16.5.sp, // DIUBAH
                                                        fontWeight = FontWeight.Medium, // DIUBAH
                                                        letterSpacing = 0.55.sp, // DIUBAH
                                                        color = Color(0xFF94A3B8) // DIUBAH
                                                    ) // DIUBAH
                                                ) // DIUBAH
                                                Spacer(modifier = Modifier.height(2.dp)) // DIUBAH
                                                Text( // DIUBAH
                                                    text = booking.bookingCode, // DIUBAH
                                                    style = BaseMonoTextStyle.copy( // DIUBAH
                                                        fontSize = 14.sp, // DIUBAH
                                                        lineHeight = 20.sp, // DIUBAH
                                                        fontWeight = FontWeight.SemiBold, // DIUBAH
                                                        letterSpacing = 0.35.sp, // DIUBAH
                                                        color = Color(0xFFE2E8F0) // DIUBAH
                                                    ) // DIUBAH
                                                ) // DIUBAH
                                            } // DIUBAH
// DIUBAH
                                            Spacer(modifier = Modifier.width(10.dp)) // DIUBAH
// DIUBAH
                                            Box( // DIUBAH
                                                modifier = Modifier // DIUBAH
                                                    .graphicsLayer { // DIUBAH
                                                        scaleX = copyButtonScale // DIUBAH
                                                        scaleY = copyButtonScale // DIUBAH
                                                    } // DIUBAH
                                                    .clip(RoundedCornerShape(8.dp)) // DIUBAH
                                                    .background(Color(0xFF151D2C)) // DIUBAH
                                                    .border( // DIUBAH
                                                        1.dp, // DIUBAH
                                                        if (isCopied) Color(0xFF10B981).copy(alpha = 0.5f) else Color(0xFF334155), // DIUBAH
                                                        RoundedCornerShape(8.dp) // DIUBAH
                                                    ) // DIUBAH
                                                    .clickable( // DIUBAH
                                                        interactionSource = copyInteractionSource, // DIUBAH
                                                        indication = null // DIUBAH
                                                    ) { // DIUBAH
                                                        clipboardManager.setText(AnnotatedString(booking.bookingCode)) // DIUBAH
                                                        isCopied = true // DIUBAH
                                                        Toast.makeText(context, "Order code copied", Toast.LENGTH_SHORT).show() // DIUBAH
                                                    } // DIUBAH
                                                    .padding(horizontal = 12.dp, vertical = 6.dp) // DIUBAH
                                            ) { // DIUBAH
                                                Row( // DIUBAH
                                                    verticalAlignment = Alignment.CenterVertically, // DIUBAH
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp) // DIUBAH
                                                ) { // DIUBAH
                                                    Canvas(modifier = Modifier.size(14.dp)) { // DIUBAH
                                                        val scale = size.width / 24f // DIUBAH
                                                        scale(scale, scale, pivot = Offset.Zero) { // DIUBAH
                                                            drawPath( // DIUBAH
                                                                path = copyIconPath, // DIUBAH
                                                                color = if (isCopied) Color(0xFF34D399) else Color(0xFF94A3B8), // DIUBAH
                                                                style = Stroke( // DIUBAH
                                                                    width = 2f, // DIUBAH
                                                                    cap = StrokeCap.Round, // DIUBAH
                                                                    join = StrokeJoin.Round // DIUBAH
                                                                ) // DIUBAH
                                                            ) // DIUBAH
                                                        } // DIUBAH
                                                    } // DIUBAH
                                                    Text( // DIUBAH
                                                        text = if (isCopied) "Copied!" else "Copy", // DIUBAH
                                                        style = BaseCardTextStyle.copy( // DIUBAH
                                                            fontSize = 12.sp, // DIUBAH
                                                            lineHeight = 16.sp, // DIUBAH
                                                            fontWeight = FontWeight.SemiBold, // DIUBAH
                                                            letterSpacing = 0.sp, // DIUBAH
                                                            color = if (isCopied) Color(0xFF34D399) else Color(0xFFE2E8F0) // DIUBAH
                                                        ) // DIUBAH
                                                    ) // DIUBAH
                                                } // DIUBAH
                                            } // DIUBAH
                                        } // DIUBAH
                                    } // DIUBAH
                                } // DIUBAH
                            } // DIUBAH
                        } // DIUBAH
// DIUBAH
                        Spacer(modifier = Modifier.height(24.dp)) // DIUBAH
// DIUBAH
                        // ─── CARD 2: DETAIL PESANAN TIKET ────────────────── // DIUBAH
                        Card( // DIUBAH
                            modifier = Modifier // DIUBAH
                                .fillMaxWidth() // DIUBAH
                                .widthIn(max = 448.dp), // DIUBAH
                            shape = RoundedCornerShape(16.dp), // DIUBAH
                            border = BorderStroke(1.dp, Color(0xFF1E293B)), // DIUBAH
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent) // DIUBAH
                        ) { // DIUBAH
                            Column( // DIUBAH
                                modifier = Modifier // DIUBAH
                                    .fillMaxWidth() // DIUBAH
                                    .clip(RoundedCornerShape(16.dp)) // DIUBAH
                            ) { // DIUBAH
                                // Top Half: Movie & Info Details // DIUBAH
                                Column( // DIUBAH
                                    modifier = Modifier // DIUBAH
                                        .fillMaxWidth() // DIUBAH
                                        .background(Color(0xFF151D2C).copy(alpha = 0.90f)) // DIUBAH
                                        .padding(20.dp) // DIUBAH
                                ) { // DIUBAH
                                    // Judul Film & Jumlah Tiket // DIUBAH
                                    Row( // DIUBAH
                                        modifier = Modifier.fillMaxWidth(), // DIUBAH
                                        horizontalArrangement = Arrangement.SpaceBetween, // DIUBAH
                                        verticalAlignment = Alignment.Top // DIUBAH
                                    ) { // DIUBAH
                                        Text( // DIUBAH
                                            text = movieTitle, // DIUBAH
                                            style = BaseCardTextStyle.copy( // DIUBAH
                                                fontSize = 18.sp, // DIUBAH
                                                lineHeight = 24.75.sp, // DIUBAH
                                                fontWeight = FontWeight.Bold, // DIUBAH
                                                letterSpacing = (-0.45).sp, // DIUBAH
                                                color = Color.White // DIUBAH
                                            ), // DIUBAH
                                            modifier = Modifier.weight(1f) // DIUBAH
                                        ) // DIUBAH
                                        Spacer(modifier = Modifier.width(12.dp)) // DIUBAH
                                        val ticketWord = if (booking.totalSeats == 1) "Ticket" else "Tickets"
                                        Text( // DIUBAH
                                            text = "${booking.totalSeats} $ticketWord", // DIUBAH
                                            style = BaseCardTextStyle.copy( // DIUBAH
                                                fontSize = 12.sp, // DIUBAH
                                                lineHeight = 16.sp, // DIUBAH
                                                fontWeight = FontWeight.SemiBold, // DIUBAH
                                                letterSpacing = 0.sp, // DIUBAH
                                                color = Color(0xFF94A3B8) // DIUBAH
                                            ), // DIUBAH
                                            modifier = Modifier.padding(top = 4.dp) // DIUBAH
                                        ) // DIUBAH
                                    } // DIUBAH
// DIUBAH
                                    Spacer(modifier = Modifier.height(16.dp)) // DIUBAH
                                    HorizontalDivider( // DIUBAH
                                        thickness = 1.dp, // DIUBAH
                                        color = Color(0xFF1E293B) // DIUBAH
                                    ) // DIUBAH
                                    Spacer(modifier = Modifier.height(14.dp)) // DIUBAH
// DIUBAH
                                    // Grid Info 2 Kolom // DIUBAH
                                    // Baris 1: Bioskop & Jadwal Tayang // DIUBAH
                                    Row( // DIUBAH
                                        modifier = Modifier.fillMaxWidth(), // DIUBAH
                                        horizontalArrangement = Arrangement.spacedBy(12.dp) // DIUBAH
                                    ) { // DIUBAH
                                        // Bioskop // DIUBAH
                                        Column(modifier = Modifier.weight(1f)) { // DIUBAH
                                            Text( // DIUBAH
                                                text = "Cinema", // DIUBAH
                                                style = BaseCardTextStyle.copy( // DIUBAH
                                                    fontSize = 11.sp, // DIUBAH
                                                    lineHeight = 16.5.sp, // DIUBAH
                                                    fontWeight = FontWeight.Normal, // DIUBAH
                                                    letterSpacing = 0.sp, // DIUBAH
                                                    color = Color(0xFF64748B) // DIUBAH
                                                ) // DIUBAH
                                            ) // DIUBAH
                                            Spacer(modifier = Modifier.height(2.dp)) // DIUBAH
                                            Text( // DIUBAH
                                                text = cinemaName, // DIUBAH
                                                style = BaseCardTextStyle.copy( // DIUBAH
                                                    fontSize = 12.sp, // DIUBAH
                                                    lineHeight = 16.sp, // DIUBAH
                                                    fontWeight = FontWeight.Medium, // DIUBAH
                                                    letterSpacing = 0.sp, // DIUBAH
                                                    color = Color(0xFFE2E8F0) // DIUBAH
                                                ) // DIUBAH
                                            ) // DIUBAH
                                        } // DIUBAH
// DIUBAH
                                        // Jadwal Tayang // DIUBAH
                                        Column(modifier = Modifier.weight(1f)) { // DIUBAH
                                            Text( // DIUBAH
                                                text = "Showtime", // DIUBAH
                                                style = BaseCardTextStyle.copy( // DIUBAH
                                                    fontSize = 11.sp, // DIUBAH
                                                    lineHeight = 16.5.sp, // DIUBAH
                                                    fontWeight = FontWeight.Normal, // DIUBAH
                                                    letterSpacing = 0.sp, // DIUBAH
                                                    color = Color(0xFF64748B) // DIUBAH
                                                ) // DIUBAH
                                            ) // DIUBAH
                                            Spacer(modifier = Modifier.height(2.dp)) // DIUBAH
                                            Text( // DIUBAH
                                                text = formattedDate, // DIUBAH
                                                style = BaseCardTextStyle.copy( // DIUBAH
                                                    fontSize = 12.sp, // DIUBAH
                                                    lineHeight = 16.sp, // DIUBAH
                                                    fontWeight = FontWeight.Medium, // DIUBAH
                                                    letterSpacing = 0.sp, // DIUBAH
                                                    color = Color(0xFFE2E8F0) // DIUBAH
                                                ) // DIUBAH
                                            ) // DIUBAH
                                            if (formattedTime.isNotBlank()) { // DIUBAH
                                                Spacer(modifier = Modifier.height(2.dp)) // DIUBAH
                                                Text( // DIUBAH
                                                    text = formattedTime, // DIUBAH
                                                    style = BaseMonoTextStyle.copy( // DIUBAH
                                                        fontSize = 12.sp, // DIUBAH
                                                        lineHeight = 16.sp, // DIUBAH
                                                        fontWeight = FontWeight.Medium, // DIUBAH
                                                        letterSpacing = 0.sp, // DIUBAH
                                                        color = Color(0xFFCBD5E1) // DIUBAH
                                                    ) // DIUBAH
                                                ) // DIUBAH
                                            } // DIUBAH
                                        } // DIUBAH
                                    } // DIUBAH
// DIUBAH
                                    Spacer(modifier = Modifier.height(16.dp)) // DIUBAH
// DIUBAH
                                    // Baris 2: Studio & Kursi // DIUBAH
                                    Row( // DIUBAH
                                        modifier = Modifier.fillMaxWidth(), // DIUBAH
                                        horizontalArrangement = Arrangement.spacedBy(12.dp) // DIUBAH
                                    ) { // DIUBAH
                                        // Studio // DIUBAH
                                        Column(modifier = Modifier.weight(1f)) { // DIUBAH
                                            Text( // DIUBAH
                                                text = "Studio", // DIUBAH
                                                style = BaseCardTextStyle.copy( // DIUBAH
                                                    fontSize = 11.sp, // DIUBAH
                                                    lineHeight = 16.5.sp, // DIUBAH
                                                    fontWeight = FontWeight.Normal, // DIUBAH
                                                    letterSpacing = 0.sp, // DIUBAH
                                                    color = Color(0xFF64748B) // DIUBAH
                                                ) // DIUBAH
                                            ) // DIUBAH
                                            Spacer(modifier = Modifier.height(2.dp)) // DIUBAH
                                            Text( // DIUBAH
                                                text = studioName, // DIUBAH
                                                style = BaseCardTextStyle.copy( // DIUBAH
                                                    fontSize = 12.sp, // DIUBAH
                                                    lineHeight = 16.sp, // DIUBAH
                                                    fontWeight = FontWeight.Medium, // DIUBAH
                                                    letterSpacing = 0.sp, // DIUBAH
                                                    color = Color(0xFFE2E8F0) // DIUBAH
                                                ) // DIUBAH
                                            ) // DIUBAH
                                        } // DIUBAH
// DIUBAH
                                        // Kursi // DIUBAH
                                        Column(modifier = Modifier.weight(1f)) { // DIUBAH
                                            Text( // DIUBAH
                                                text = "Seats", // DIUBAH
                                                style = BaseCardTextStyle.copy( // DIUBAH
                                                    fontSize = 11.sp, // DIUBAH
                                                    lineHeight = 16.5.sp, // DIUBAH
                                                    fontWeight = FontWeight.Normal, // DIUBAH
                                                    letterSpacing = 0.sp, // DIUBAH
                                                    color = Color(0xFF64748B) // DIUBAH
                                                ) // DIUBAH
                                            ) // DIUBAH
                                            Spacer(modifier = Modifier.height(2.dp)) // DIUBAH
                                            Text( // DIUBAH
                                                text = seatLabels?.ifBlank { "-" } ?: "-", // DIUBAH
                                                style = BaseMonoTextStyle.copy( // DIUBAH
                                                    fontSize = 12.sp, // DIUBAH
                                                    lineHeight = 16.sp, // DIUBAH
                                                    fontWeight = FontWeight.SemiBold, // DIUBAH
                                                    letterSpacing = 0.sp, // DIUBAH
                                                    color = Color(0xFFE2E8F0) // DIUBAH
                                                ) // DIUBAH
                                            ) // DIUBAH
                                        } // DIUBAH
                                    } // DIUBAH
                                } // DIUBAH
// DIUBAH
                                // Ticket Tear Divider Effect // DIUBAH
                                Box( // DIUBAH
                                    modifier = Modifier // DIUBAH
                                        .fillMaxWidth() // DIUBAH
                                        .height(17.dp) // DIUBAH
                                        .background(Color(0xFF151D2C).copy(alpha = 0.90f)) // DIUBAH
                                ) { // DIUBAH
                                    // Garis putus-putus // DIUBAH
                                    Canvas( // DIUBAH
                                        modifier = Modifier // DIUBAH
                                            .fillMaxWidth() // DIUBAH
                                            .padding(horizontal = 16.dp) // DIUBAH
                                            .height(1.dp) // DIUBAH
                                            .align(Alignment.Center) // DIUBAH
                                    ) { // DIUBAH
                                        val dashPx = 3.dp.toPx() // DIUBAH
                                        drawLine( // DIUBAH
                                            color = Color(0xFF334155).copy(alpha = 0.60f), // DIUBAH
                                            start = Offset(0f, size.height / 2f), // DIUBAH
                                            end = Offset(size.width, size.height / 2f), // DIUBAH
                                            strokeWidth = 1.dp.toPx(), // DIUBAH
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashPx, dashPx), 0f) // DIUBAH
                                        ) // DIUBAH
                                    } // DIUBAH
// DIUBAH
                                    // Left notch // DIUBAH
                                    Box( // DIUBAH
                                        modifier = Modifier // DIUBAH
                                            .size(24.dp) // DIUBAH
                                            .align(Alignment.CenterStart) // DIUBAH
                                            .offset(x = (-12).dp) // DIUBAH
                                            .clip(CircleShape) // DIUBAH
                                            .background(Color(0xFF0B0F17)) // DIUBAH
                                    ) // DIUBAH
// DIUBAH
                                    // Right notch // DIUBAH
                                    Box( // DIUBAH
                                        modifier = Modifier // DIUBAH
                                            .size(24.dp) // DIUBAH
                                            .align(Alignment.CenterEnd) // DIUBAH
                                            .offset(x = 12.dp) // DIUBAH
                                            .clip(CircleShape) // DIUBAH
                                            .background(Color(0xFF0B0F17)) // DIUBAH
                                    ) // DIUBAH
                                } // DIUBAH
// DIUBAH
                                // Bottom Half: Price Breakdown & Total Amount // DIUBAH
                                Column( // DIUBAH
                                    modifier = Modifier // DIUBAH
                                        .fillMaxWidth() // DIUBAH
                                        .background(Color(0xFF101622).copy(alpha = 0.70f)) // DIUBAH
                                        .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 20.dp), // DIUBAH
                                    verticalArrangement = Arrangement.spacedBy(10.dp) // DIUBAH
                                ) { // DIUBAH
                                    // Harga Tiket // DIUBAH
                                    Row( // DIUBAH
                                        modifier = Modifier.fillMaxWidth(), // DIUBAH
                                        horizontalArrangement = Arrangement.SpaceBetween, // DIUBAH
                                        verticalAlignment = Alignment.CenterVertically // DIUBAH
                                    ) { // DIUBAH
                                        Text( // DIUBAH
                                            text = "Cinema Tickets (${booking.totalSeats}x)", // DIUBAH
                                            style = BaseCardTextStyle.copy( // DIUBAH
                                                fontSize = 12.sp, // DIUBAH
                                                lineHeight = 16.sp, // DIUBAH
                                                fontWeight = FontWeight.Normal, // DIUBAH
                                                letterSpacing = 0.sp, // DIUBAH
                                                color = Color(0xFF94A3B8) // DIUBAH
                                            ) // DIUBAH
                                        ) // DIUBAH
                                        Text( // DIUBAH
                                            text = "Rp${fmt.format(booking.subtotal)}", // DIUBAH
                                            style = BaseMonoTextStyle.copy( // DIUBAH
                                                fontSize = 12.sp, // DIUBAH
                                                lineHeight = 16.sp, // DIUBAH
                                                fontWeight = FontWeight.Medium, // DIUBAH
                                                letterSpacing = 0.sp, // DIUBAH
                                                color = Color(0xFFCBD5E1) // DIUBAH
                                            ) // DIUBAH
                                        ) // DIUBAH
                                    } // DIUBAH
// DIUBAH
                                    if (booking.serviceFee > 0) { // DIUBAH
                                        Row( // DIUBAH
                                            modifier = Modifier.fillMaxWidth(), // DIUBAH
                                            horizontalArrangement = Arrangement.SpaceBetween, // DIUBAH
                                            verticalAlignment = Alignment.CenterVertically // DIUBAH
                                        ) { // DIUBAH
                                            Text( // DIUBAH
                                                text = "Service Fee", // DIUBAH
                                                style = BaseCardTextStyle.copy( // DIUBAH
                                                    fontSize = 12.sp, // DIUBAH
                                                    lineHeight = 16.sp, // DIUBAH
                                                    fontWeight = FontWeight.Normal, // DIUBAH
                                                    letterSpacing = 0.sp, // DIUBAH
                                                    color = Color(0xFF94A3B8) // DIUBAH
                                                ) // DIUBAH
                                            ) // DIUBAH
                                            Text( // DIUBAH
                                                text = "Rp${fmt.format(booking.serviceFee)}", // DIUBAH
                                                style = BaseMonoTextStyle.copy( // DIUBAH
                                                    fontSize = 12.sp, // DIUBAH
                                                    lineHeight = 16.sp, // DIUBAH
                                                    fontWeight = FontWeight.Medium, // DIUBAH
                                                    letterSpacing = 0.sp, // DIUBAH
                                                    color = Color(0xFFCBD5E1) // DIUBAH
                                                ) // DIUBAH
                                            ) // DIUBAH
                                        } // DIUBAH
                                    } // DIUBAH
// DIUBAH
                                    HorizontalDivider( // DIUBAH
                                        thickness = 1.dp, // DIUBAH
                                        color = Color(0xFF1E293B).copy(alpha = 0.80f) // DIUBAH
                                    ) // DIUBAH
// DIUBAH
                                    Row( // DIUBAH
                                        modifier = Modifier.fillMaxWidth(), // DIUBAH
                                        horizontalArrangement = Arrangement.SpaceBetween, // DIUBAH
                                        verticalAlignment = Alignment.CenterVertically // DIUBAH
                                    ) { // DIUBAH
                                        Text( // DIUBAH
                                            text = "Total Amount Due", // DIUBAH
                                            style = BaseCardTextStyle.copy( // DIUBAH
                                                fontSize = 14.sp, // DIUBAH
                                                lineHeight = 20.sp, // DIUBAH
                                                fontWeight = FontWeight.SemiBold, // DIUBAH
                                                letterSpacing = 0.sp, // DIUBAH
                                                color = Color.White // DIUBAH
                                            ) // DIUBAH
                                        ) // DIUBAH
                                        Text( // DIUBAH
                                            text = "Rp${fmt.format(booking.totalAmount)}", // DIUBAH
                                            style = BaseMonoTextStyle.copy( // DIUBAH
                                                fontSize = 16.sp, // DIUBAH
                                                lineHeight = 24.sp, // DIUBAH
                                                fontWeight = FontWeight.SemiBold, // DIUBAH
                                                letterSpacing = 0.sp, // DIUBAH
                                                color = Color.White // DIUBAH
                                            ) // DIUBAH
                                        ) // DIUBAH
                                    } // DIUBAH
                                } // DIUBAH
                            } // DIUBAH
                        } // DIUBAH

                        Spacer(modifier = Modifier.height(20.dp))

                        // Tombol batal (desain persis tombol Regis & Sign In)
                        val cancelInteractionSource = remember { MutableInteractionSource() }
                        val isCancelPressed by cancelInteractionSource.collectIsPressedAsState()
                        val cancelScale by animateFloatAsState(
                            targetValue = if (isCancelPressed && !viewModel.isLoading) 0.985f else 1f,
                            label = "cancelButtonScale"
                        )
                        val cancelBgColor by animateColorAsState(
                            targetValue = if (isCancelPressed && !viewModel.isLoading) ColorCinemaAccentHover else ColorCinemaAccent,
                            label = "cancelButtonBg"
                        )

                        val cancelButtonModifier = Modifier // DIUBAH
                            .fillMaxWidth()
                            .height(48.dp)
                            .graphicsLayer {
                                scaleX = cancelScale
                                scaleY = cancelScale
                            }
                            .background(
                                color = cancelBgColor,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .then(
                                if (!viewModel.isLoading) {
                                    Modifier.clickable(
                                        interactionSource = cancelInteractionSource,
                                        indication = null,
                                        onClick = { viewModel.cancelBooking(bookingId) }
                                    )
                                } else Modifier
                            )

                        Box(
                            modifier = cancelButtonModifier,
                            contentAlignment = Alignment.Center
                        ) {
                            Row( // DIUBAH
                                horizontalArrangement = Arrangement.Center, // DIUBAH
                                verticalAlignment = Alignment.CenterVertically // DIUBAH
                            ) {
                                if (viewModel.isLoading) { // BARU: spinner putih 16dp saat loading
                                    ButtonLoadingSpinner() // BARU
                                    Spacer(modifier = Modifier.width(8.dp)) // BARU
                                }
                                Text(
                                    text = "Cancel Order", // DIUBAH
                                    style = TextStyle(
                                        fontFamily = PlusJakartaSans,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.5.sp,
                                        lineHeight = 23.25.sp,
                                        letterSpacing = 0.sp,
                                        color = Color.White
                                    )
                                )
                            }
                        }
                    }

                    "PAID" -> {
                        // E-ticket inline
                        val ticket = booking.ticket

                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Paid", // DIUBAH
                            tint = FilmverseCrimsonRed,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Payment Successful!", // DIUBAH
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = FilmverseOffWhite
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Kotak e-ticket — tampilan sama persis dengan ETicketScreen
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 430.dp)
                                .shadow(
                                    elevation = 20.dp,
                                    shape = RoundedCornerShape(24.dp),
                                    ambientColor = Color.Black.copy(alpha = 0.65f),
                                    spotColor = Color.Black.copy(alpha = 0.65f)
                                )
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0xFF111726))
                                .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(24.dp))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 20.dp, end = 20.dp, top = 36.dp, bottom = 36.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                val qrPayload = ticket?.qrPayload ?: booking.bookingCode
                                val qrBitmap = remember(qrPayload) {
                                    qrPayload?.let { generateQrBitmap(it, 512) }
                                }
                                val displayCode = ticket?.ticketCode ?: booking.bookingCode

                                // QR Code Container Box
                                Box(
                                    modifier = Modifier
                                        .shadow(
                                            elevation = 16.dp,
                                            shape = RoundedCornerShape(16.dp),
                                            ambientColor = Color.Black.copy(alpha = 0.35f),
                                            spotColor = Color.Black.copy(alpha = 0.35f)
                                        )
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.White)
                                        .border(4.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(16.dp))
                                        .padding(12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (qrBitmap != null) {
                                        Image(
                                            bitmap = qrBitmap.asImageBitmap(),
                                            contentDescription = "Cinema Ticket QR Code",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(224.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(224.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(0xFFF1F5F9)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "QR Code",
                                                style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(18.dp))

                                // Formatted Booking Code Pill
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF0C101A))
                                        .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = displayCode,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.SemiBold,
                                            letterSpacing = 0.6.sp,
                                            color = Color(0xFFE2E8F0)
                                        )
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Show this code to the cinema staff",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FilmverseLightGray,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(24.dp))

                        val paidHomeInteractionSource = remember { MutableInteractionSource() }
                        val isPaidHomePressed by paidHomeInteractionSource.collectIsPressedAsState()
                        val paidHomeScale by animateFloatAsState(
                            targetValue = if (isPaidHomePressed) 0.985f else 1f,
                            label = "paidHomeButtonScale"
                        )
                        val paidHomeBgColor by animateColorAsState(
                            targetValue = if (isPaidHomePressed) ColorCinemaAccentHover else ColorCinemaAccent,
                            label = "paidHomeButtonBg"
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .graphicsLayer {
                                    scaleX = paidHomeScale
                                    scaleY = paidHomeScale
                                }
                                .background(
                                    color = paidHomeBgColor,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable(
                                    interactionSource = paidHomeInteractionSource,
                                    indication = null,
                                    onClick = onBackToHome
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Back to Home",
                                style = TextStyle(
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.5.sp,
                                    lineHeight = 23.25.sp,
                                    letterSpacing = 0.sp,
                                    color = Color.White
                                )
                            )
                        }
                    }

                    "EXPIRED", "CANCELLED", "FAILED" -> {
                        Icon(
                            imageVector = Icons.Outlined.Cancel,
                            contentDescription = "Failed", // DIUBAH
                            tint = FilmverseLightGray,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        val statusLabel = when (booking.status) {
                            "EXPIRED" -> "Payment Timed Out" // DIUBAH
                            "CANCELLED" -> "Order Cancelled" // DIUBAH
                            else -> "Payment Failed" // DIUBAH
                        }
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = FilmverseOffWhite
                        )
                        // DIHAPUS: teks "Please try booking again." dihapus sesuai permintaan
                        Spacer(modifier = Modifier.height(24.dp))

                        val failHomeInteractionSource = remember { MutableInteractionSource() }
                        val isFailHomePressed by failHomeInteractionSource.collectIsPressedAsState()
                        val failHomeScale by animateFloatAsState(
                            targetValue = if (isFailHomePressed) 0.985f else 1f,
                            label = "failHomeButtonScale"
                        )
                        val failHomeBgColor by animateColorAsState(
                            targetValue = if (isFailHomePressed) ColorCinemaAccentHover else ColorCinemaAccent,
                            label = "failHomeButtonBg"
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .graphicsLayer {
                                    scaleX = failHomeScale
                                    scaleY = failHomeScale
                                }
                                .background(
                                    color = failHomeBgColor,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable(
                                    interactionSource = failHomeInteractionSource,
                                    indication = null,
                                    onClick = onBackToHome
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Back to Home",
                                style = TextStyle(
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.5.sp,
                                    lineHeight = 23.25.sp,
                                    letterSpacing = 0.sp,
                                    color = Color.White
                                )
                            )
                        }
                    }

                    else -> {
                        // Status tidak dikenal — tampilkan kode pesanan saja
                        Text(
                            text = "Status: ${booking.status}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = FilmverseLightGray
                        )
                    }
                }
            }
        }

        // BARU: Overlay Snap Midtrans – muncul di atas konten screen
        if (showSnap && redirectUrl.isNotBlank()) {
            SnapPaymentOverlay(
                redirectUrl = redirectUrl,
                onDismiss = { showSnap = false },
                onPaymentResult = { showSnap = false }
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled") // BARU
@Composable // BARU
internal fun SnapPaymentOverlay( // BARU
    redirectUrl: String, // BARU
    onDismiss: () -> Unit, // BARU
    onPaymentResult: () -> Unit // BARU
) { // BARU
    val snapToken = remember(redirectUrl) { redirectUrl.trimEnd('/').substringAfterLast('/') } // BARU
    // ponytail: ganti string di bawah dengan client key sandbox Midtrans Anda
    val clientKey = "SB-Mid-client-xxxxxxxxxxxxxxxx" // BARU â WAJIB diganti sebelum build
    val context = LocalContext.current // BARU
    val onDismissState = rememberUpdatedState(onDismiss) // BARU
    val onPaymentResultState = rememberUpdatedState(onPaymentResult) // BARU

    val webView = remember { // BARU
        @SuppressLint("SetJavaScriptEnabled")
        WebView(context).apply { // BARU
            setBackgroundColor(0) // BARU
            settings.apply { // BARU
                javaScriptEnabled = true // BARU
                domStorageEnabled = true // BARU
                setSupportMultipleWindows(true) // BARU
                mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE // BARU
                javaScriptCanOpenWindowsAutomatically = true // BARU
            } // BARU
            CookieManager.getInstance().let { cm -> // BARU
                cm.setAcceptCookie(true) // BARU
                cm.setAcceptThirdPartyCookies(this, true) // BARU
            } // BARU
            addJavascriptInterface(object : Any() { // BARU
                @JavascriptInterface fun onSuccess(r: String) =
                    android.os.Handler(android.os.Looper.getMainLooper()).post { onPaymentResultState.value() } // BARU
                @JavascriptInterface fun onPending(r: String) =
                    android.os.Handler(android.os.Looper.getMainLooper()).post { onPaymentResultState.value() } // BARU
                @JavascriptInterface fun onError(r: String) =
                    android.os.Handler(android.os.Looper.getMainLooper()).post { onPaymentResultState.value() } // BARU
                @JavascriptInterface fun onClose() =
                    android.os.Handler(android.os.Looper.getMainLooper()).post { onDismissState.value() } // BARU
            }, "AndroidBridge") // BARU
            webViewClient = object : WebViewClient() { // BARU
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean { // BARU
                    val url = request.url.toString() // BARU
                    val scheme = request.url.scheme ?: "" // BARU
                    return when { // BARU
                        url.contains("simulator.sandbox.midtrans.com") -> { // BARU
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))); true // BARU
                        } // BARU
                        scheme != "http" && scheme != "https" -> { // BARU
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }; true // BARU
                        } // BARU
                        else -> false // BARU
                    } // BARU
                } // BARU
            } // BARU
            webChromeClient = object : WebChromeClient() { // BARU
                override fun onCreateWindow( // BARU
                    view: WebView, isDialog: Boolean, isUserGesture: Boolean, resultMsg: android.os.Message // BARU
                ): Boolean { // BARU
                    val transport = resultMsg.obj as? WebView.WebViewTransport ?: return false // BARU
                    val child = WebView(context).apply { // BARU
                        settings.javaScriptEnabled = true // BARU
                        webViewClient = object : WebViewClient() { // BARU
                            override fun onPageStarted(v: WebView, url: String, favicon: Bitmap?) { // BARU
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } // BARU
                                v.stopLoading() // BARU
                            } // BARU
                        } // BARU
                    } // BARU
                    transport.webView = child; resultMsg.sendToTarget(); return true // BARU
                } // BARU
            } // BARU
        } // BARU
    } // BARU

    val html = remember(snapToken, clientKey) { // BARU
        """<!DOCTYPE html>
<html style="background:transparent;margin:0;padding:0;">
<head><meta name="viewport" content="width=device-width,initial-scale=1"></head>
<body style="background:transparent;margin:0;padding:0;">
<script src="https://app.sandbox.midtrans.com/snap/snap.js" data-client-key="$clientKey"></script>
<script>
window.onload=function(){snap.pay("$snapToken",{
  onSuccess:function(r){AndroidBridge.onSuccess(JSON.stringify(r));},
  onPending:function(r){AndroidBridge.onPending(JSON.stringify(r));},
  onError:function(r){AndroidBridge.onError(JSON.stringify(r));},
  onClose:function(){AndroidBridge.onClose();}
});}
</script></body></html>""" // BARU
    } // BARU

    val loaded = remember { mutableStateOf(false) } // BARU

    Dialog( // BARU
        onDismissRequest = { onDismissState.value() }, // BARU
        properties = DialogProperties( // BARU
            usePlatformDefaultWidth = false, // BARU
            decorFitsSystemWindows = false, // BARU
            dismissOnBackPress = true, // BARU
            dismissOnClickOutside = false // BARU
        ) // BARU
    ) { // BARU
        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f))) { // BARU
            AndroidView( // BARU
                factory = { webView }, // BARU
                modifier = Modifier.fillMaxSize(), // BARU
                update = { // BARU
                    if (!loaded.value) { // BARU
                        loaded.value = true // BARU
                        it.loadDataWithBaseURL( // BARU
                            "https://app.sandbox.midtrans.com", // BARU
                            html, "text/html", "UTF-8", null // BARU
                        ) // BARU
                    } // tidak reload saat recompose / kembali dari browser // BARU
                } // BARU
            ) // BARU
        } // BARU
    } // BARU

    DisposableEffect(webView) { // BARU
        onDispose { // BARU
            webView.stopLoading() // BARU
            webView.loadUrl("about:blank") // BARU
            webView.removeAllViews() // BARU
            webView.destroy() // BARU
        } // BARU
    } // BARU
} // BARU

@Composable
internal fun ETicketRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = FilmverseLightGray,
            modifier = Modifier.width(80.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = FilmverseOffWhite,
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * Menghasilkan Bitmap QR Code menggunakan ZXing core.
 */
internal fun generateQrBitmap(content: String, sizePx: Int = 512): Bitmap? {
    return try {
        val hints = mapOf(
            EncodeHintType.MARGIN to 1,
            EncodeHintType.CHARACTER_SET to "UTF-8"
        )
        val matrix = MultiFormatWriter().encode(
            content,
            BarcodeFormat.QR_CODE,
            sizePx,
            sizePx,
            hints
        )
        val width = matrix.width
        val height = matrix.height
        val pixels = IntArray(width * height)
        for (y in 0 until height) {
            val offset = y * width
            for (x in 0 until width) {
                pixels[offset + x] = if (matrix.get(x, y)) AndroidColor.BLACK else AndroidColor.WHITE
            }
        }
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
        bitmap
    } catch (e: Exception) {
        null
    }
}