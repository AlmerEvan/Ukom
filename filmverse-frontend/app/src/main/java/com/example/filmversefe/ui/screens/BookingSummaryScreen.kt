package com.example.filmversefe.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas // DIUBAH
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow // DIUBAH
import androidx.compose.ui.geometry.Offset // DIUBAH
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect // DIUBAH
import androidx.compose.ui.graphics.SolidColor // DIUBAH
import androidx.compose.ui.graphics.StrokeCap // DIUBAH
import androidx.compose.ui.graphics.StrokeJoin // DIUBAH
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser // DIUBAH
import androidx.compose.ui.platform.LocalContext // DIUBAH
import androidx.compose.ui.text.PlatformTextStyle // DIUBAH
import androidx.compose.ui.text.TextStyle // DIUBAH
import androidx.compose.ui.text.font.Font // DIUBAH
import androidx.compose.ui.text.font.FontFamily // DIUBAH
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle // DIUBAH
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit // DIUBAH
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.filmversefe.R
import androidx.compose.ui.text.googlefonts.Font as GoogleFontRes
import androidx.compose.ui.text.googlefonts.GoogleFont
import com.example.filmversefe.ui.components.ButtonLoadingSpinner // BARU
import com.example.filmversefe.ui.components.ShimmerBox
import com.example.filmversefe.ui.theme.FilmverseBorder
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseDarkSlateGray
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.viewmodel.ticketing.BookingSummaryViewModel
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Layar ringkasan pesanan sebelum pembayaran.
 *
 * Data diterima via nav args: showtimeId, seatIds (comma-sep), price, cinemaName, filmTitle, startTime, filmId.
 * Rute: ticketing/summary/{showtimeId}/{seatIds}/{cinemaName}/{filmTitle}/{startTime}/{filmId}/{price}
 */
private val googleFontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)
private val plusJakartaFontName = GoogleFont("Plus Jakarta Sans")
private val PlusJakartaSans = FontFamily(
    GoogleFontRes(googleFont = plusJakartaFontName, fontProvider = googleFontProvider, weight = FontWeight.Normal),
    GoogleFontRes(googleFont = plusJakartaFontName, fontProvider = googleFontProvider, weight = FontWeight.Medium),
    GoogleFontRes(googleFont = plusJakartaFontName, fontProvider = googleFontProvider, weight = FontWeight.SemiBold),
    GoogleFontRes(googleFont = plusJakartaFontName, fontProvider = googleFontProvider, weight = FontWeight.Bold)
)
private val ColorCinemaAccent = Color(0xFFE50914)
private val ColorCinemaAccentHover = Color(0xFFC10710)

@Composable
fun BookingSummaryScreen(
    viewModel: BookingSummaryViewModel,
    showtimeId: Int,
    seatIds: List<Int>,
    price: Long,
    cinemaName: String,
    filmTitle: String,
    startTime: String,
    filmId: String,
    onBackClick: () -> Unit,
    onBookingCreated: (bookingId: Int, redirectUrl: String) -> Unit
) {
    LaunchedEffect(showtimeId) {
        viewModel.loadDetails(showtimeId, seatIds)
    }

    val seatCount = seatIds.size
    val subtotal = price * seatCount
    val serviceFee = 5_000L * seatCount
    val total = subtotal + serviceFee

    val fmt = NumberFormat.getNumberInstance(Locale("id", "ID"))

    val (jakartaFont, monoFont) = rememberCardFontFamilies() // DIUBAH

    val pinIcon = remember { // DIUBAH
        buildCustomIcon( // DIUBAH
            name = "CinemaPin", // DIUBAH
            pathData = "M15 10.5a3 3 0 1 1 -6 0 3 3 0 0 1 6 0z M19.5 10.5c0 7.142 -7.5 11.25 -7.5 11.25S4.5 17.642 4.5 10.5a7.5 7.5 0 1 1 15 0z" // DIUBAH
        ) // DIUBAH
    } // DIUBAH
    val calendarIcon = remember { // DIUBAH
        buildCustomIcon( // DIUBAH
            name = "Calendar", // DIUBAH
            pathData = "M5 4h14a2 2 0 0 1 2 2v14a2 2 0 0 1 -2 2H5a2 2 0 0 1 -2 -2V6a2 2 0 0 1 2 -2z M16 2v4 M8 2v4 M3 10h18" // DIUBAH
        ) // DIUBAH
    } // DIUBAH
    val seatIcon = remember { // DIUBAH
        buildCustomIcon( // DIUBAH
            name = "Seat", // DIUBAH
            pathData = "M5 5v14m14 -14v14M3 9h18m-14 9h10 M9 5h6a2 2 0 0 1 2 2v5a2 2 0 0 1 -2 2H9a2 2 0 0 1 -2 -2V7a2 2 0 0 1 2 -2z" // DIUBAH
        ) // DIUBAH
    } // DIUBAH
    val receiptIcon = remember { // DIUBAH
        buildCustomIcon( // DIUBAH
            name = "Receipt", // DIUBAH
            pathData = "M9 14.25l6 -6m4.5 -3.75H4.5A2.25 2.25 0 0 0 2.25 6.75v10.5A2.25 2.25 0 0 0 4.5 19.5h15a2.25 2.25 0 0 0 2.25 -2.25V6.75A2.25 2.25 0 0 0 19.5 4.5z" // DIUBAH
        ) // DIUBAH
    } // DIUBAH

    val (formattedDate, formattedTime) = remember(startTime) {
        try {
            val clean = startTime.replace("T", " ").trim()
            val parts = clean.split(" ")
            if (parts.size >= 2) {
                val datePart = parts[0]
                val timePart = parts[1].take(5)
                val localDate = LocalDate.parse(datePart)
                val dtf = DateTimeFormatter.ofPattern("EEEE, d MMM yyyy", Locale.ENGLISH) // DIUBAH
                Pair(localDate.format(dtf), "$timePart WIB")
            } else if (clean.contains("-")) {
                val localDate = LocalDate.parse(clean.take(10))
                val dtf = DateTimeFormatter.ofPattern("EEEE, d MMM yyyy", Locale.ENGLISH) // DIUBAH
                Pair(localDate.format(dtf), "")
            } else {
                Pair(startTime, "")
            }
        } catch (_: Exception) {
            Pair(startTime, "")
        }
    }

    val cityText = viewModel.cinemaCity?.let {
        if (it.contains(",")) it else "$it, Jawa Timur"
    } ?: "Surabaya, Jawa Timur"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // AppBar: sama persis seperti Studio Location (CinemaPickerScreen)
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
                    text = "Payment Summary", // DIUBAH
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

            if (viewModel.isCreating) {
                BookingSummarySkeleton()
            } else {
                Spacer(modifier = Modifier.height(20.dp))

                // Card 1 — Info Pemesanan (TicketCard)
            Card( // DIUBAH
                modifier = Modifier // DIUBAH
                    .fillMaxWidth() // DIUBAH
                    .widthIn(max = 448.dp) // DIUBAH
                    .align(Alignment.CenterHorizontally) // DIUBAH
                    .padding(horizontal = 20.dp) // DIUBAH
                    .shadow( // DIUBAH
                        elevation = 12.dp, // DIUBAH
                        shape = RoundedCornerShape(16.dp), // DIUBAH
                        ambientColor = Color(0xB3000000), // DIUBAH
                        spotColor = Color(0xB3000000) // DIUBAH
                    ), // DIUBAH
                shape = RoundedCornerShape(16.dp), // DIUBAH
                colors = CardDefaults.cardColors(containerColor = Color(0xFF121824)), // DIUBAH
                border = BorderStroke(1.dp, Color(0xFF1F293D)) // DIUBAH
            ) { // DIUBAH
                Column { // DIUBAH
                    // Movie Title
                    Box( // DIUBAH
                        modifier = Modifier // DIUBAH
                            .fillMaxWidth() // DIUBAH
                            .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 12.dp) // DIUBAH
                    ) { // DIUBAH
                        Text( // DIUBAH
                            text = filmTitle, // DIUBAH
                            style = cardTextStyle( // DIUBAH
                                fontFamily = jakartaFont, // DIUBAH
                                fontSize = 16.sp, // DIUBAH
                                lineHeight = 24.sp, // DIUBAH
                                fontWeight = FontWeight.Bold, // DIUBAH
                                letterSpacing = (-0.4).sp, // DIUBAH
                                color = Color.White // DIUBAH
                            ) // DIUBAH
                        ) // DIUBAH
                    } // DIUBAH

                    // Perforated Divider Line with Cutout Notches
                    Box( // DIUBAH
                        modifier = Modifier // DIUBAH
                            .fillMaxWidth() // DIUBAH
                            .height(24.dp), // DIUBAH
                        contentAlignment = Alignment.Center // DIUBAH
                    ) { // DIUBAH
                        Canvas( // DIUBAH
                            modifier = Modifier // DIUBAH
                                .fillMaxWidth() // DIUBAH
                                .padding(horizontal = 16.dp) // DIUBAH
                                .align(Alignment.Center) // DIUBAH
                        ) { // DIUBAH
                            drawLine( // DIUBAH
                                color = Color(0x99334155), // DIUBAH
                                start = Offset(0f, size.height / 2), // DIUBAH
                                end = Offset(size.width, size.height / 2), // DIUBAH
                                strokeWidth = 1.dp.toPx(), // DIUBAH
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 3.dp.toPx()), 0f) // DIUBAH
                            ) // DIUBAH
                        } // DIUBAH

                        Box( // DIUBAH
                            modifier = Modifier // DIUBAH
                                .size(24.dp) // DIUBAH
                                .align(Alignment.CenterStart) // DIUBAH
                                .offset(x = (-12).dp) // DIUBAH
                                .background(Color(0xFF0A0E17), CircleShape) // DIUBAH
                        ) // DIUBAH

                        Box( // DIUBAH
                            modifier = Modifier // DIUBAH
                                .size(24.dp) // DIUBAH
                                .align(Alignment.CenterEnd) // DIUBAH
                                .offset(x = 12.dp) // DIUBAH
                                .background(Color(0xFF0A0E17), CircleShape) // DIUBAH
                        ) // DIUBAH
                    } // DIUBAH

                    // Lower Stub: Show Details
                    Column( // DIUBAH
                        modifier = Modifier // DIUBAH
                            .fillMaxWidth() // DIUBAH
                            .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 20.dp) // DIUBAH
                    ) { // DIUBAH
                        // Bioskop
                        Row( // DIUBAH
                            modifier = Modifier.fillMaxWidth(), // DIUBAH
                            horizontalArrangement = Arrangement.SpaceBetween, // DIUBAH
                            verticalAlignment = Alignment.CenterVertically // DIUBAH
                        ) { // DIUBAH
                            Row( // DIUBAH
                                verticalAlignment = Alignment.CenterVertically, // DIUBAH
                                horizontalArrangement = Arrangement.spacedBy(10.dp) // DIUBAH
                            ) { // DIUBAH
                                SummaryIconBox(icon = pinIcon) // DIUBAH
                                Text( // DIUBAH
                                    text = "Cinema", // DIUBAH
                                    style = cardTextStyle( // DIUBAH
                                        fontFamily = jakartaFont, // DIUBAH
                                        fontSize = 12.sp, // DIUBAH
                                        lineHeight = 16.sp, // DIUBAH
                                        fontWeight = FontWeight.Medium, // DIUBAH
                                        letterSpacing = 0.sp, // DIUBAH
                                        color = Color(0xFF94A3B8) // DIUBAH
                                    ) // DIUBAH
                                ) // DIUBAH
                            } // DIUBAH
                            Spacer(modifier = Modifier.width(12.dp)) // DIUBAH
                            Column(horizontalAlignment = Alignment.End) { // DIUBAH
                                Text( // DIUBAH
                                    text = cinemaName, // DIUBAH
                                    style = cardTextStyle( // DIUBAH
                                        fontFamily = jakartaFont, // DIUBAH
                                        fontSize = 13.sp, // DIUBAH
                                        lineHeight = 19.5.sp, // DIUBAH
                                        fontWeight = FontWeight.Bold, // DIUBAH
                                        letterSpacing = 0.sp, // DIUBAH
                                        color = Color.White // DIUBAH
                                    ), // DIUBAH
                                    textAlign = TextAlign.End // DIUBAH
                                ) // DIUBAH
                                if (cityText.isNotBlank()) { // DIUBAH
                                    Text( // DIUBAH
                                        text = cityText, // DIUBAH
                                        style = cardTextStyle( // DIUBAH
                                            fontFamily = jakartaFont, // DIUBAH
                                            fontSize = 11.sp, // DIUBAH
                                            lineHeight = 16.5.sp, // DIUBAH
                                            fontWeight = FontWeight.Normal, // DIUBAH
                                            letterSpacing = 0.sp, // DIUBAH
                                            color = Color(0xFF94A3B8) // DIUBAH
                                        ), // DIUBAH
                                        textAlign = TextAlign.End // DIUBAH
                                    ) // DIUBAH
                                } // DIUBAH
                            } // DIUBAH
                        } // DIUBAH

                        Spacer(modifier = Modifier.height(14.dp)) // DIUBAH

                        // Jadwal / Jam
                        Row( // DIUBAH
                            modifier = Modifier.fillMaxWidth(), // DIUBAH
                            horizontalArrangement = Arrangement.SpaceBetween, // DIUBAH
                            verticalAlignment = Alignment.CenterVertically // DIUBAH
                        ) { // DIUBAH
                            Row( // DIUBAH
                                verticalAlignment = Alignment.CenterVertically, // DIUBAH
                                horizontalArrangement = Arrangement.spacedBy(10.dp) // DIUBAH
                            ) { // DIUBAH
                                SummaryIconBox(icon = calendarIcon) // DIUBAH
                                Text( // DIUBAH
                                    text = "Showtime", // DIUBAH
                                    style = cardTextStyle( // DIUBAH
                                        fontFamily = jakartaFont, // DIUBAH
                                        fontSize = 12.sp, // DIUBAH
                                        lineHeight = 16.sp, // DIUBAH
                                        fontWeight = FontWeight.Medium, // DIUBAH
                                        letterSpacing = 0.sp, // DIUBAH
                                        color = Color(0xFF94A3B8) // DIUBAH
                                    ) // DIUBAH
                                ) // DIUBAH
                            } // DIUBAH
                            Spacer(modifier = Modifier.width(12.dp)) // DIUBAH
                            Column(horizontalAlignment = Alignment.End) { // DIUBAH
                                Text( // DIUBAH
                                    text = formattedDate, // DIUBAH
                                    style = cardTextStyle( // DIUBAH
                                        fontFamily = jakartaFont, // DIUBAH
                                        fontSize = 13.sp, // DIUBAH
                                        lineHeight = 19.5.sp, // DIUBAH
                                        fontWeight = FontWeight.Bold, // DIUBAH
                                        letterSpacing = 0.sp, // DIUBAH
                                        color = Color.White // DIUBAH
                                    ), // DIUBAH
                                    textAlign = TextAlign.End // DIUBAH
                                ) // DIUBAH
                                if (formattedTime.isNotBlank()) { // DIUBAH
                                    Text( // DIUBAH
                                        text = formattedTime, // DIUBAH
                                        style = cardTextStyle( // DIUBAH
                                            fontFamily = jakartaFont, // DIUBAH
                                            fontSize = 11.sp, // DIUBAH
                                            lineHeight = 16.5.sp, // DIUBAH
                                            fontWeight = FontWeight.SemiBold, // DIUBAH
                                            letterSpacing = 0.sp, // DIUBAH
                                            color = Color(0xFF94A3B8) // DIUBAH
                                        ), // DIUBAH
                                        textAlign = TextAlign.End // DIUBAH
                                    ) // DIUBAH
                                } // DIUBAH
                            } // DIUBAH
                        } // DIUBAH

                        Spacer(modifier = Modifier.height(14.dp)) // DIUBAH

                        // Kursi / Seats
                        Row( // DIUBAH
                            modifier = Modifier.fillMaxWidth(), // DIUBAH
                            horizontalArrangement = Arrangement.SpaceBetween, // DIUBAH
                            verticalAlignment = Alignment.CenterVertically // DIUBAH
                        ) { // DIUBAH
                            Row( // DIUBAH
                                verticalAlignment = Alignment.CenterVertically, // DIUBAH
                                horizontalArrangement = Arrangement.spacedBy(10.dp) // DIUBAH
                            ) { // DIUBAH
                                SummaryIconBox(icon = seatIcon) // DIUBAH
                                Text( // DIUBAH
                                    text = "Number of Seats", // DIUBAH
                                    style = cardTextStyle( // DIUBAH
                                        fontFamily = jakartaFont, // DIUBAH
                                        fontSize = 12.sp, // DIUBAH
                                        lineHeight = 16.sp, // DIUBAH
                                        fontWeight = FontWeight.Medium, // DIUBAH
                                        letterSpacing = 0.sp, // DIUBAH
                                        color = Color(0xFF94A3B8) // DIUBAH
                                    ) // DIUBAH
                                ) // DIUBAH
                            } // DIUBAH
                            Spacer(modifier = Modifier.width(12.dp)) // DIUBAH
                            Row( // DIUBAH
                                verticalAlignment = Alignment.CenterVertically, // DIUBAH
                                horizontalArrangement = Arrangement.spacedBy(6.dp) // DIUBAH
                            ) { // DIUBAH
                                val seatWord = if (seatCount == 1) "Seat" else "Seats"
                                Text( // DIUBAH
                                    text = "$seatCount $seatWord", // DIUBAH
                                    style = cardTextStyle( // DIUBAH
                                        fontFamily = jakartaFont, // DIUBAH
                                        fontSize = 13.sp, // DIUBAH
                                        lineHeight = 19.5.sp, // DIUBAH
                                        fontWeight = FontWeight.Bold, // DIUBAH
                                        letterSpacing = 0.sp, // DIUBAH
                                        color = Color.White // DIUBAH
                                    ) // DIUBAH
                                ) // DIUBAH
                                val displaySeatText = remember(viewModel.seatLabels, seatIds) { // DIUBAH
                                    if (viewModel.seatLabels.isNotEmpty()) { // DIUBAH
                                        viewModel.seatLabels.joinToString(", ") // DIUBAH
                                    } else { // DIUBAH
                                        "" // DIUBAH
                                    } // DIUBAH
                                } // DIUBAH
                                if (displaySeatText.isNotBlank()) { // DIUBAH
                                    Box( // DIUBAH
                                        modifier = Modifier // DIUBAH
                                            .clip(RoundedCornerShape(4.dp)) // DIUBAH
                                            .background(Color(0x33E50914)) // DIUBAH
                                            .border(1.dp, Color(0x4DE50914), RoundedCornerShape(4.dp)) // DIUBAH
                                            .padding(horizontal = 8.dp, vertical = 2.dp), // DIUBAH
                                        contentAlignment = Alignment.Center // DIUBAH
                                    ) { // DIUBAH
                                        Text( // DIUBAH
                                            text = displaySeatText, // DIUBAH
                                            style = cardTextStyle( // DIUBAH
                                                fontFamily = monoFont, // DIUBAH
                                                fontSize = 11.sp, // DIUBAH
                                                lineHeight = 16.5.sp, // DIUBAH
                                                fontWeight = FontWeight.Bold, // DIUBAH
                                                letterSpacing = 0.sp, // DIUBAH
                                                color = Color(0xFFEF4444) // DIUBAH
                                            ) // DIUBAH
                                        ) // DIUBAH
                                    } // DIUBAH
                                } // DIUBAH
                            } // DIUBAH
                        } // DIUBAH
                    } // DIUBAH
                } // DIUBAH
            } // DIUBAH

            Spacer(modifier = Modifier.height(16.dp)) // DIUBAH

            // Card 2 — Rincian Harga (PriceCard)
            Card( // DIUBAH
                modifier = Modifier // DIUBAH
                    .fillMaxWidth() // DIUBAH
                    .widthIn(max = 448.dp) // DIUBAH
                    .align(Alignment.CenterHorizontally) // DIUBAH
                    .padding(horizontal = 20.dp) // DIUBAH
                    .shadow( // DIUBAH
                        elevation = 12.dp, // DIUBAH
                        shape = RoundedCornerShape(16.dp), // DIUBAH
                        ambientColor = Color(0xB3000000), // DIUBAH
                        spotColor = Color(0xB3000000) // DIUBAH
                    ), // DIUBAH
                shape = RoundedCornerShape(16.dp), // DIUBAH
                colors = CardDefaults.cardColors(containerColor = Color(0xFF121824)), // DIUBAH
                border = BorderStroke(1.dp, Color(0xFF1F293D)) // DIUBAH
            ) { // DIUBAH
                Column(modifier = Modifier.padding(20.dp)) { // DIUBAH
                    // Header Card
                    Row( // DIUBAH
                        modifier = Modifier // DIUBAH
                            .fillMaxWidth() // DIUBAH
                            .padding(bottom = 12.dp), // DIUBAH
                        verticalAlignment = Alignment.CenterVertically // DIUBAH
                    ) { // DIUBAH
                        SummaryIconBox(icon = receiptIcon) // DIUBAH
                        Spacer(modifier = Modifier.width(10.dp)) // DIUBAH
                        Text( // DIUBAH
                            text = "Price Details", // DIUBAH
                            style = cardTextStyle( // DIUBAH
                                fontFamily = jakartaFont, // DIUBAH
                                fontSize = 14.sp, // DIUBAH
                                lineHeight = 20.sp, // DIUBAH
                                fontWeight = FontWeight.Bold, // DIUBAH
                                letterSpacing = (-0.35).sp, // DIUBAH
                                color = Color.White // DIUBAH
                            ) // DIUBAH
                        ) // DIUBAH
                    } // DIUBAH

                    HorizontalDivider( // DIUBAH
                        thickness = 1.dp, // DIUBAH
                        color = Color.White.copy(alpha = 0.05f) // DIUBAH
                    ) // DIUBAH

                    Spacer(modifier = Modifier.height(16.dp)) // DIUBAH

                    // Line Items
                    // Ticket Cost
                    Row( // DIUBAH
                        modifier = Modifier.fillMaxWidth(), // DIUBAH
                        horizontalArrangement = Arrangement.SpaceBetween, // DIUBAH
                        verticalAlignment = Alignment.CenterVertically // DIUBAH
                    ) { // DIUBAH
                        Row( // DIUBAH
                            verticalAlignment = Alignment.CenterVertically, // DIUBAH
                            horizontalArrangement = Arrangement.spacedBy(6.dp) // DIUBAH
                        ) { // DIUBAH
                            Text( // DIUBAH
                                text = "Cinema Tickets", // DIUBAH
                                style = cardTextStyle( // DIUBAH
                                    fontFamily = jakartaFont, // DIUBAH
                                    fontSize = 12.sp, // DIUBAH
                                    lineHeight = 16.sp, // DIUBAH
                                    fontWeight = FontWeight.Normal, // DIUBAH
                                    letterSpacing = 0.sp, // DIUBAH
                                    color = Color(0xFFCBD5E1) // DIUBAH
                                ) // DIUBAH
                            ) // DIUBAH
                            Text( // DIUBAH
                                text = "($seatCount × Rp${fmt.format(price)})", // DIUBAH
                                style = cardTextStyle( // DIUBAH
                                    fontFamily = jakartaFont, // DIUBAH
                                    fontSize = 11.sp, // DIUBAH
                                    lineHeight = 16.5.sp, // DIUBAH
                                    fontWeight = FontWeight.Normal, // DIUBAH
                                    letterSpacing = 0.sp, // DIUBAH
                                    color = Color(0xFF94A3B8) // DIUBAH
                                ) // DIUBAH
                            ) // DIUBAH
                        } // DIUBAH
                        Text( // DIUBAH
                            text = "Rp${fmt.format(subtotal)}", // DIUBAH
                            style = cardTextStyle( // DIUBAH
                                fontFamily = monoFont, // DIUBAH
                                fontSize = 13.sp, // DIUBAH
                                lineHeight = 19.5.sp, // DIUBAH
                                fontWeight = FontWeight.SemiBold, // DIUBAH
                                letterSpacing = 0.sp, // DIUBAH
                                color = Color(0xFFF1F5F9) // DIUBAH
                            ) // DIUBAH
                        ) // DIUBAH
                    } // DIUBAH

                    Spacer(modifier = Modifier.height(10.dp)) // DIUBAH

                    // Service Fee
                    Row( // DIUBAH
                        modifier = Modifier.fillMaxWidth(), // DIUBAH
                        horizontalArrangement = Arrangement.SpaceBetween, // DIUBAH
                        verticalAlignment = Alignment.CenterVertically // DIUBAH
                    ) { // DIUBAH
                        Text( // DIUBAH
                            text = "Service Fee", // DIUBAH
                            style = cardTextStyle( // DIUBAH
                                fontFamily = jakartaFont, // DIUBAH
                                fontSize = 12.sp, // DIUBAH
                                lineHeight = 16.sp, // DIUBAH
                                fontWeight = FontWeight.Normal, // DIUBAH
                                letterSpacing = 0.sp, // DIUBAH
                                color = Color(0xFFCBD5E1) // DIUBAH
                            ) // DIUBAH
                        ) // DIUBAH
                        Text( // DIUBAH
                            text = "Rp${fmt.format(serviceFee)}", // DIUBAH
                            style = cardTextStyle( // DIUBAH
                                fontFamily = monoFont, // DIUBAH
                                fontSize = 13.sp, // DIUBAH
                                lineHeight = 19.5.sp, // DIUBAH
                                fontWeight = FontWeight.SemiBold, // DIUBAH
                                letterSpacing = 0.sp, // DIUBAH
                                color = Color(0xFFF1F5F9) // DIUBAH
                            ) // DIUBAH
                        ) // DIUBAH
                    } // DIUBAH

                    // Dotted Divider
                    Spacer(modifier = Modifier.height(14.dp)) // DIUBAH
                    Canvas( // DIUBAH
                        modifier = Modifier // DIUBAH
                            .fillMaxWidth() // DIUBAH
                            .height(1.dp) // DIUBAH
                    ) { // DIUBAH
                        drawLine( // DIUBAH
                            color = Color(0xB3334155), // DIUBAH
                            start = Offset(0f, 0f), // DIUBAH
                            end = Offset(size.width, 0f), // DIUBAH
                            strokeWidth = 1.dp.toPx(), // DIUBAH
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 3.dp.toPx()), 0f) // DIUBAH
                        ) // DIUBAH
                    } // DIUBAH
                    Spacer(modifier = Modifier.height(14.dp)) // DIUBAH

                    // Grand Total Row
                    Row( // DIUBAH
                        modifier = Modifier // DIUBAH
                            .fillMaxWidth() // DIUBAH
                            .padding(top = 2.dp), // DIUBAH
                        horizontalArrangement = Arrangement.SpaceBetween, // DIUBAH
                        verticalAlignment = Alignment.Bottom // DIUBAH
                    ) { // DIUBAH
                        Column { // DIUBAH
                            Text( // DIUBAH
                                text = "Total Payment", // DIUBAH
                                style = cardTextStyle( // DIUBAH
                                    fontFamily = jakartaFont, // DIUBAH
                                    fontSize = 12.sp, // DIUBAH
                                    lineHeight = 16.sp, // DIUBAH
                                    fontWeight = FontWeight.Bold, // DIUBAH
                                    letterSpacing = 0.sp, // DIUBAH
                                    color = Color(0xFFCBD5E1) // DIUBAH
                                ) // DIUBAH
                            ) // DIUBAH
                            Text( // DIUBAH
                                text = "Final price includes tax", // DIUBAH
                                style = cardTextStyle( // DIUBAH
                                    fontFamily = jakartaFont, // DIUBAH
                                    fontSize = 10.sp, // DIUBAH
                                    lineHeight = 15.sp, // DIUBAH
                                    fontWeight = FontWeight.Normal, // DIUBAH
                                    letterSpacing = 0.sp, // DIUBAH
                                    color = Color(0xFF94A3B8) // DIUBAH
                                ) // DIUBAH
                            ) // DIUBAH
                        } // DIUBAH
                        Text( // DIUBAH
                            text = "Rp${fmt.format(total)}", // DIUBAH
                            style = cardTextStyle( // DIUBAH
                                fontFamily = monoFont, // DIUBAH
                                fontSize = 20.sp, // DIUBAH
                                lineHeight = 28.sp, // DIUBAH
                                fontWeight = FontWeight.ExtraBold, // DIUBAH
                                letterSpacing = (-0.5).sp, // DIUBAH
                                color = Color.White // DIUBAH
                            ) // DIUBAH
                        ) // DIUBAH
                    } // DIUBAH
                } // DIUBAH
            } // DIUBAH

            // Error message jika ada
            viewModel.errorMessage?.let { error ->
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodySmall,
                    color = FilmverseCrimsonRed,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Tombol aksi (Desain persis tombol Regis & Sign In)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 448.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 20.dp)
            ) {
                val isEnabled = !viewModel.isCreating
                val interactionSource = remember { MutableInteractionSource() }
                val isPressed by interactionSource.collectIsPressedAsState()
                val scale by animateFloatAsState(
                    targetValue = if (isPressed && isEnabled) 0.985f else 1f,
                    label = "payButtonScale"
                )
                val payBgColor by animateColorAsState(
                    targetValue = if (isPressed && isEnabled) ColorCinemaAccentHover else ColorCinemaAccent,
                    label = "payButtonBg"
                )

                val buttonModifier = Modifier // DIUBAH
                    .fillMaxWidth()
                    .height(48.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .background(
                        color = payBgColor,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .then(
                        if (isEnabled) {
                            Modifier.clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = {
                                    viewModel.createBooking(showtimeId, seatIds) { booking ->
                                        val redirectUrl = booking.payment?.redirectUrl ?: ""
                                        onBookingCreated(booking.id, redirectUrl)
                                    }
                                }
                            )
                        } else Modifier
                    )

                Box(
                    modifier = buttonModifier,
                    contentAlignment = Alignment.Center
                ) {
                    Row( // DIUBAH
                        horizontalArrangement = Arrangement.Center, // DIUBAH
                        verticalAlignment = Alignment.CenterVertically // DIUBAH
                    ) {
                        if (viewModel.isCreating) { // BARU: spinner putih 16dp saat loading
                            ButtonLoadingSpinner() // BARU
                            Spacer(modifier = Modifier.width(8.dp)) // BARU
                        }
                        Text(
                            text = "Pay Now", // DIUBAH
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

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
}

@Composable
private fun BookingSummarySkeleton() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Card 1 Info Pemesanan Skeleton
        ShimmerBox(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 448.dp)
                .height(280.dp),
            shape = RoundedCornerShape(16.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Card 2 Rincian Harga Skeleton
        ShimmerBox(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 448.dp)
                .height(200.dp),
            shape = RoundedCornerShape(16.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Button Skeleton
        ShimmerBox(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 448.dp)
                .height(56.dp),
            shape = RoundedCornerShape(14.dp)
        )
    }
}

@Composable
private fun SummaryIconBox(icon: ImageVector) { // DIUBAH
    Box( // DIUBAH
        modifier = Modifier // DIUBAH
            .clip(RoundedCornerShape(8.dp)) // DIUBAH
            .background(Color(0xCC1E293B)) // DIUBAH
            .padding(6.dp), // DIUBAH
        contentAlignment = Alignment.Center // DIUBAH
    ) { // DIUBAH
        Icon( // DIUBAH
            imageVector = icon, // DIUBAH
            contentDescription = null, // DIUBAH
            tint = Color.Unspecified, // DIUBAH
            modifier = Modifier.size(16.dp) // DIUBAH
        ) // DIUBAH
    } // DIUBAH
} // DIUBAH

@Suppress("DEPRECATION")
@Composable
private fun cardTextStyle( // DIUBAH
    fontFamily: FontFamily, // DIUBAH
    fontSize: TextUnit, // DIUBAH
    lineHeight: TextUnit, // DIUBAH
    fontWeight: FontWeight = FontWeight.Normal, // DIUBAH
    letterSpacing: TextUnit = 0.sp, // DIUBAH
    color: Color // DIUBAH
): TextStyle { // DIUBAH
    return TextStyle( // DIUBAH
        fontFamily = fontFamily, // DIUBAH
        fontSize = fontSize, // DIUBAH
        lineHeight = lineHeight, // DIUBAH
        fontWeight = fontWeight, // DIUBAH
        letterSpacing = letterSpacing, // DIUBAH
        color = color, // DIUBAH
        platformStyle = PlatformTextStyle(includeFontPadding = false), // DIUBAH
        lineHeightStyle = LineHeightStyle( // DIUBAH
            alignment = LineHeightStyle.Alignment.Center, // DIUBAH
            trim = LineHeightStyle.Trim.None // DIUBAH
        ) // DIUBAH
    ) // DIUBAH
} // DIUBAH

private fun buildCustomIcon(name: String, pathData: String): ImageVector { // DIUBAH
    return ImageVector.Builder( // DIUBAH
        name = name, // DIUBAH
        defaultWidth = 24.dp, // DIUBAH
        defaultHeight = 24.dp, // DIUBAH
        viewportWidth = 24f, // DIUBAH
        viewportHeight = 24f // DIUBAH
    ).addPath( // DIUBAH
        pathData = PathParser().parsePathString(pathData).toNodes(), // DIUBAH
        stroke = SolidColor(Color(0xFFEF4444)), // DIUBAH
        strokeLineWidth = 2f, // DIUBAH
        strokeLineCap = StrokeCap.Round, // DIUBAH
        strokeLineJoin = StrokeJoin.Round // DIUBAH
    ).build() // DIUBAH
} // DIUBAH

@Composable
private fun rememberCardFontFamilies(): Pair<FontFamily, FontFamily> { // DIUBAH
    val context = LocalContext.current // DIUBAH
    return remember { // DIUBAH
        val res = context.resources // DIUBAH
        val pkg = context.packageName // DIUBAH
        val regId = res.getIdentifier("plus_jakarta_sans_regular", "font", pkg) // DIUBAH
        val medId = res.getIdentifier("plus_jakarta_sans_medium", "font", pkg) // DIUBAH
        val semiId = res.getIdentifier("plus_jakarta_sans_semibold", "font", pkg) // DIUBAH
        val boldId = res.getIdentifier("plus_jakarta_sans_bold", "font", pkg) // DIUBAH
        val extraId = res.getIdentifier("plus_jakarta_sans_extrabold", "font", pkg) // DIUBAH

        val jakarta = if (regId != 0 && boldId != 0) { // DIUBAH
            FontFamily( // DIUBAH
                Font(regId, FontWeight.Normal), // DIUBAH
                if (medId != 0) Font(medId, FontWeight.Medium) else Font(regId, FontWeight.Medium), // DIUBAH
                if (semiId != 0) Font(semiId, FontWeight.SemiBold) else Font(boldId, FontWeight.SemiBold), // DIUBAH
                Font(boldId, FontWeight.Bold), // DIUBAH
                if (extraId != 0) Font(extraId, FontWeight.ExtraBold) else Font(boldId, FontWeight.ExtraBold) // DIUBAH
            ) // DIUBAH
        } else { // DIUBAH
            FontFamily.SansSerif // DIUBAH
        } // DIUBAH

        val monoId = res.getIdentifier("jetbrains_mono_regular", "font", pkg) // DIUBAH
        val monoSemiId = res.getIdentifier("jetbrains_mono_semibold", "font", pkg) // DIUBAH
        val monoBoldId = res.getIdentifier("jetbrains_mono_bold", "font", pkg) // DIUBAH
        val monoExtraId = res.getIdentifier("jetbrains_mono_extrabold", "font", pkg) // DIUBAH

        val mono = if (monoId != 0) { // DIUBAH
            FontFamily( // DIUBAH
                Font(monoId, FontWeight.Normal), // DIUBAH
                if (monoSemiId != 0) Font(monoSemiId, FontWeight.SemiBold) else Font(monoId, FontWeight.SemiBold), // DIUBAH
                if (monoBoldId != 0) Font(monoBoldId, FontWeight.Bold) else Font(monoId, FontWeight.Bold), // DIUBAH
                if (monoExtraId != 0) Font(monoExtraId, FontWeight.ExtraBold) else Font(monoId, FontWeight.ExtraBold) // DIUBAH
            ) // DIUBAH
        } else { // DIUBAH
            FontFamily.Monospace // DIUBAH
        } // DIUBAH

        Pair(jakarta, mono) // DIUBAH
    } // DIUBAH
} // DIUBAH

