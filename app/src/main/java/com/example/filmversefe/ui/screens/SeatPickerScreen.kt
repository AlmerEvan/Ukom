package com.example.filmversefe.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState // DIUBAH
import androidx.compose.foundation.Canvas // DIUBAH
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource // DIUBAH
import androidx.compose.foundation.interaction.collectIsPressedAsState // DIUBAH
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints // DIUBAH
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow // DIUBAH
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn // DIUBAH
import androidx.compose.foundation.layout.navigationBarsPadding // DIUBAH
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState // DIUBAH
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll // DIUBAH
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue // DIUBAH
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind // DIUBAH
import androidx.compose.ui.draw.shadow // DIUBAH
import androidx.compose.ui.graphics.Brush // DIUBAH
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path // DIUBAH
import androidx.compose.ui.graphics.StrokeCap // DIUBAH
import androidx.compose.ui.graphics.drawscope.Stroke // DIUBAH
import androidx.compose.ui.graphics.graphicsLayer // DIUBAH
import androidx.compose.ui.text.TextStyle // DIUBAH
import androidx.compose.ui.text.font.FontFamily // BARU
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.filmversefe.R
import androidx.compose.ui.text.googlefonts.Font as GoogleFontRes
import androidx.compose.ui.text.googlefonts.GoogleFont
import com.example.filmversefe.data.model.ticketing.Seat
import com.example.filmversefe.ui.components.FilmverseErrorState
import com.example.filmversefe.ui.components.ShimmerBox
import com.example.filmversefe.ui.theme.FilmverseBorder
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseDarkSlateGray
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseMutedGray
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.theme.FilmverseSurfaceVariant
import com.example.filmversefe.ui.viewmodel.ticketing.SeatPickerViewModel
import java.text.NumberFormat // DIUBAH
import java.util.Locale

// ─── DEFINISI FONT & TIPOGRAFI TARGET ────────────────────────────── // DIUBAH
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

// ─── GAYA TEKS LABEL (FALLBACK KARENA "no review" TIDAK DITEMUKAN DI FILE INI) ─── // DIUBAH
private val LabelTextStyle = TextStyle( // DIUBAH
    fontSize = 12.sp, // DIUBAH
    lineHeight = 16.sp, // DIUBAH
    fontWeight = FontWeight.Medium, // DIUBAH
    color = FilmverseLightGray, // DIUBAH
    letterSpacing = 0.2.sp // DIUBAH
) // DIUBAH

/**
 * Layar pemilih kursi. Menampilkan denah kursi studio.
 *
 * Rute: ticketing/seats/{showtimeId}/{cinemaName}/{filmTitle}/{startTime}
 */
@Composable
fun SeatPickerScreen(
    viewModel: SeatPickerViewModel,
    showtimeId: Int,
    cinemaName: String,
    filmTitle: String,
    startTime: String,
    onBackClick: () -> Unit,
    onContinue: (seatIds: List<Int>, price: Long) -> Unit
) {
    LaunchedEffect(showtimeId) {
        viewModel.loadSeats(showtimeId)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // AppBar (TIDAK DIUBAH)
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
                    text = "Choose Seats",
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

            when {
                viewModel.isLoading -> SeatGridSkeleton()

                viewModel.errorMessage != null -> FilmverseErrorState(
                    message = viewModel.errorMessage ?: "Failed to load seat layout", // DIUBAH
                    onRetry = { viewModel.loadSeats(showtimeId) },
                    onBack = onBackClick
                )

                viewModel.seats.isEmpty() -> FilmverseErrorState(
                    message = "No seat data available", // DIUBAH
                    onBack = onBackClick
                )

                else -> {
                    // Kelompokkan kursi per baris
                    val rows = viewModel.seats.groupBy { it.rowLabel }.toSortedMap()

                    // Konten area denah kursi dan garis layar melengkung // DIUBAH
                    BoxWithConstraints( // DIUBAH
                        modifier = Modifier // DIUBAH
                            .weight(1f) // DIUBAH
                            .fillMaxWidth() // DIUBAH
                    ) { // DIUBAH
                        val minContentHeight = maxHeight // DIUBAH
                        Column( // DIUBAH
                            modifier = Modifier // DIUBAH
                                .fillMaxWidth() // DIUBAH
                                .heightIn(min = minContentHeight) // DIUBAH
                                .verticalScroll(rememberScrollState()) // DIUBAH
                                .padding(horizontal = 16.dp), // DIUBAH
                            horizontalAlignment = Alignment.CenterHorizontally // DIUBAH
                        ) { // DIUBAH
                            Spacer(modifier = Modifier.height(16.dp))
                            // Legenda (Tersedia / Dipilih / Tidak Tersedia)
                            SeatLegend()
                            Spacer(modifier = Modifier.height(24.dp)) // DIUBAH

                            // DIHAPUS: Kotak/bar layar lama ScreenBanner() di atas denah dihapus // DIHAPUS

                            // Denah kursi: 6 baris (A–F) x 10 kolom (1–10) dengan lorong di tengah // DIUBAH
                            rows.entries.forEach { (rowLabel, seats) -> // DIUBAH
                                SeatRow(
                                    rowLabel = rowLabel,
                                    seats = seats.sortedBy { it.seatNumber },
                                    selectedSeatIds = viewModel.selectedSeatIds,
                                    onSeatClick = { viewModel.toggleSeat(it) }
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            // Jarak dekat ke kursi terdepan (baris F) // DIUBAH
                            Spacer(modifier = Modifier.height(20.dp)) // DIUBAH

                            // Garis layar bioskop melengkung (busur ke bawah) tanpa teks // DIUBAH
                            CurvedScreenLine() // DIUBAH

                            Spacer(modifier = Modifier.height(24.dp)) // DIUBAH
                        } // DIUBAH
                    } // DIUBAH

                    // Sticky bottom area: Bagian Info (Total Harga & Tempat Duduk) + Tombol Checkout // DIUBAH
                    val selectedSeatLabels = viewModel.seats // DIUBAH
                        .filter { it.id in viewModel.selectedSeatIds } // DIUBAH
                        .sortedWith(compareBy({ it.rowLabel }, { it.seatNumber })) // DIUBAH
                        .map { "${it.rowLabel}${it.seatNumber}" } // DIUBAH

                    // DIHAPUS: Informasi tipe studio ("REGULAR") beserta kotaknya dihapus // DIHAPUS

                    SeatBottomSection( // DIUBAH
                        selectedSeats = selectedSeatLabels, // DIUBAH
                        seatPrice = viewModel.price, // DIUBAH
                        onCheckoutClick = { // DIUBAH
                            onContinue(viewModel.selectedSeatIds.toList(), viewModel.price) // DIUBAH
                        } // DIUBAH
                    ) // DIUBAH
                }
            }
        }
    }
}

@Composable
private fun SeatLegend() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        LegendItem(color = FilmverseBorder, label = "Available") // DIUBAH
        Spacer(modifier = Modifier.width(16.dp))
        LegendItem(color = FilmverseCrimsonRed, label = "Selected") // DIUBAH
        Spacer(modifier = Modifier.width(16.dp))
        LegendItem(color = FilmverseMutedGray, label = "Unavailable") // DIUBAH
    }
}

@Composable
private fun LegendItem(
    color: androidx.compose.ui.graphics.Color,
    label: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .background(color, RoundedCornerShape(3.dp))
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = FilmverseLightGray
        )
    }
}

// DIHAPUS: ScreenBanner lama yang berupa bar kotak di atas denah dihapus // DIHAPUS

// ─── 2. GARIS LAYAR BIOSKOP MELENGKUNG (CANVAS BEZIER) ───────────── // DIUBAH
@Composable
private fun CurvedScreenLine( // DIUBAH
    modifier: Modifier = Modifier // DIUBAH
) { // DIUBAH
    Canvas( // DIUBAH
        modifier = modifier // DIUBAH
            .fillMaxWidth() // DIUBAH
            .padding(horizontal = 16.dp) // DIUBAH
            .height(28.dp) // DIUBAH
    ) { // DIUBAH
        val strokeWidthPx = 4.dp.toPx() // DIUBAH
        val startY = strokeWidthPx / 2f // DIUBAH
        val dropPx = 24.dp.toPx() // DIUBAH
        val path = Path().apply { // DIUBAH
            moveTo(0f, startY) // DIUBAH
            quadraticTo( // DIUBAH
                size.width / 2f, // DIUBAH
                startY + (dropPx * 2f), // DIUBAH: quadratic midpoint bernilai startY + dropPx (24dp)
                size.width, // DIUBAH
                startY // DIUBAH
            ) // DIUBAH
        } // DIUBAH
        drawPath( // DIUBAH
            path = path, // DIUBAH
            color = FilmverseBorder, // DIUBAH: warna border netral gelap-kebiruan dari kode lama
            style = Stroke( // DIUBAH
                width = strokeWidthPx, // DIUBAH
                cap = StrokeCap.Round // DIUBAH
            ) // DIUBAH
        ) // DIUBAH
    } // DIUBAH
} // DIUBAH

@Composable
private fun SeatRow(
    rowLabel: String,
    seats: List<Seat>,
    selectedSeatIds: Set<Int>,
    onSeatClick: (Int) -> Unit
) {
    val sortedSeats = seats.sortedBy { it.seatNumber }
    val firstHalf = sortedSeats.filter { it.seatNumber <= 5 }
    val secondHalf = sortedSeats.filter { it.seatNumber > 5 }

    Row(
        modifier = Modifier.fillMaxWidth(), // DIUBAH
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Kursi 1–5
        firstHalf.forEach { seat ->
            SeatBox(
                seat = seat,
                isSelected = seat.id in selectedSeatIds,
                onClick = { onSeatClick(seat.id) },
                modifier = Modifier.weight(1f)
            )
        }

        // DIHAPUS: Kolom huruf baris di tengah dihapus // DIHAPUS
        // Ruang kosong (lorong) selebar kolom huruf sebelumnya // DIUBAH
        Spacer(modifier = Modifier.width(16.dp)) // DIUBAH

        // Kursi 6–10
        secondHalf.forEach { seat ->
            SeatBox(
                seat = seat,
                isSelected = seat.id in selectedSeatIds,
                onClick = { onSeatClick(seat.id) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SeatBox(
    seat: Seat,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAvailable = seat.status == "available"
    val isSweetbox = seat.seatType == "SWEETBOX"

    val bgColor = when {
        isSelected -> FilmverseCrimsonRed
        !isAvailable -> if (seat.status == "booked") FilmverseDarkSlateGray else FilmverseMutedGray.copy(alpha = 0.5f)
        isSweetbox -> FilmverseSurfaceVariant
        else -> FilmverseMidnightBlack
    }

    val borderColor = when {
        isSelected -> FilmverseCrimsonRed
        isSweetbox && isAvailable -> FilmverseCrimsonRed.copy(alpha = 0.5f)
        else -> FilmverseBorder.copy(alpha = 0.6f)
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(7.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(7.dp))
            .clickable(enabled = isAvailable, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // Huruf baris + nomor kursi di dalam kotak (mis. "A1", "A10") // DIUBAH
        Text(
            text = "${seat.rowLabel}${seat.seatNumber}", // DIUBAH
            style = MaterialTheme.typography.labelSmall,
            color = when {
                isSelected -> FilmverseOffWhite
                !isAvailable -> FilmverseMutedGray
                else -> FilmverseLightGray
            },
            fontSize = 9.sp, // DIUBAH: ukuran 9sp pas untuk format 3 karakter "A10" tanpa wrap
            maxLines = 1, // DIUBAH
            softWrap = false, // DIUBAH
            textAlign = TextAlign.Center
        )
    }
}

// ─── 3. AREA BAWAH: BAGIAN INFO & CHECKOUT BAR ────────────────────── // DIUBAH
@Composable
private fun SeatBottomSection( // DIUBAH
    selectedSeats: List<String>, // DIUBAH
    seatPrice: Long, // DIUBAH
    onCheckoutClick: () -> Unit, // DIUBAH
    modifier: Modifier = Modifier // DIUBAH
) { // DIUBAH
    val isEnabled = selectedSeats.isNotEmpty() // DIUBAH
    val totalPrice = selectedSeats.size * seatPrice // DIUBAH
    val formattedPrice = remember(totalPrice) { // DIUBAH
        val fmt = NumberFormat.getNumberInstance(Locale("id", "ID")) // DIUBAH
        "Rp" + fmt.format(totalPrice) // DIUBAH
    } // DIUBAH
// DIUBAH
    Column( // DIUBAH
        modifier = modifier // DIUBAH
            .fillMaxWidth() // DIUBAH
            .drawBehind { // DIUBAH
                drawRect( // DIUBAH
                    brush = Brush.verticalGradient( // DIUBAH
                        colors = listOf( // DIUBAH
                            Color.Transparent, // DIUBAH
                            Color(0x59000000) // DIUBAH
                        ), // DIUBAH
                        startY = -24.dp.toPx(), // DIUBAH
                        endY = 0f // DIUBAH
                    ) // DIUBAH
                ) // DIUBAH
            } // DIUBAH
            .background(Color(0xF20E121A)) // DIUBAH: rgba(14, 18, 26, 0.95)
    ) { // DIUBAH
        // Garis atas (top border) yang sekarang dipakai checkout bar // DIUBAH
        HorizontalDivider( // DIUBAH
            thickness = 1.dp, // DIUBAH
            color = Color(0xE6262D3D) // DIUBAH
        ) // DIUBAH
// DIUBAH
        Column( // DIUBAH
            modifier = Modifier // DIUBAH
                .fillMaxWidth() // DIUBAH
                .navigationBarsPadding() // DIUBAH
        ) { // DIUBAH
            // ── A. Bagian Info: Row dengan 2 kolom (weight 1f) dan divider vertikal ── // DIUBAH
            Row( // DIUBAH
                modifier = Modifier // DIUBAH
                    .fillMaxWidth() // DIUBAH
                    .padding(horizontal = 16.dp, vertical = 16.dp), // DIUBAH
                verticalAlignment = Alignment.CenterVertically // DIUBAH
            ) { // DIUBAH
                // Kolom Kiri: Total Harga // DIUBAH
                Column( // DIUBAH
                    modifier = Modifier.weight(1f), // DIUBAH
                    horizontalAlignment = Alignment.CenterHorizontally // DIUBAH
                ) { // DIUBAH
                    Text( // DIUBAH
                        text = "Total Price", // DIUBAH
                        style = LabelTextStyle, // DIUBAH
                        textAlign = TextAlign.Center // DIUBAH
                    ) // DIUBAH
                    Spacer(modifier = Modifier.height(8.dp)) // DIUBAH
                    // DIHAPUS: teks "2 Kursi Dipilih" dihapus // DIHAPUS
                    Text( // DIUBAH
                        text = formattedPrice, // DIUBAH
                        color = Color.White, // DIUBAH
                        fontSize = 18.sp, // DIUBAH
                        fontWeight = FontWeight.ExtraBold, // DIUBAH
                        letterSpacing = (-0.5).sp, // DIUBAH
                        textAlign = TextAlign.Center // DIUBAH
                    ) // DIUBAH
                } // DIUBAH
// DIUBAH
                // Garis pemisah vertikal 1dp di tengah // DIUBAH
                Box( // DIUBAH
                    modifier = Modifier // DIUBAH
                        .width(1.dp) // DIUBAH
                        .height(48.dp) // DIUBAH
                        .background(Color(0xE6262D3D)) // DIUBAH
                ) // DIUBAH
// DIUBAH
                // Kolom Kanan: Tempat Duduk // DIUBAH
                Column( // DIUBAH
                    modifier = Modifier.weight(1f), // DIUBAH
                    horizontalAlignment = Alignment.CenterHorizontally // DIUBAH
                ) { // DIUBAH
                    Text( // DIUBAH
                        text = "Seats", // DIUBAH
                        style = LabelTextStyle, // DIUBAH
                        textAlign = TextAlign.Center // DIUBAH
                    ) // DIUBAH
                    Spacer(modifier = Modifier.height(8.dp)) // DIUBAH
                    // DIHAPUS: teks "Kursi:" dihapus // DIHAPUS
                    if (selectedSeats.isNotEmpty()) { // DIUBAH
                        FlowRow( // DIUBAH
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), // DIUBAH
                            verticalArrangement = Arrangement.spacedBy(6.dp), // DIUBAH
                            modifier = Modifier.fillMaxWidth() // DIUBAH
                        ) { // DIUBAH
                            selectedSeats.forEach { seat -> // DIUBAH
                                Box( // DIUBAH
                                    modifier = Modifier // DIUBAH
                                        .clip(RoundedCornerShape(16.dp)) // DIUBAH
                                        .background(Color(0x737F1D1D)) // DIUBAH
                                        .border(1.dp, Color(0x99B91C1C), RoundedCornerShape(16.dp)) // DIUBAH
                                        .padding(horizontal = 12.dp, vertical = 6.dp), // DIUBAH
                                    contentAlignment = Alignment.Center // DIUBAH
                                ) { // DIUBAH
                                    Text( // DIUBAH
                                        text = seat, // DIUBAH
                                        style = TextStyle(
                                            fontFamily = PlusJakartaSans,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = Color(0xFFFECACA)
                                        )
                                    ) // DIUBAH
                                } // DIUBAH
                            } // DIUBAH
                        } // DIUBAH
                    } else { // DIUBAH
                        Spacer(modifier = Modifier.height(20.dp)) // DIUBAH: kosongkan saat belum ada kursi dipilih
                    } // DIUBAH
                } // DIUBAH
            } // DIUBAH
// DIUBAH
            // ── B. Checkout Bar: Tombol lebar penuh (desain persis tombol Regis & Sign In) ── // DIUBAH
            Box( // DIUBAH
                modifier = Modifier // DIUBAH
                    .fillMaxWidth() // DIUBAH
                    .padding(start = 16.dp, end = 16.dp, top = 0.dp, bottom = 12.dp) // DIUBAH
            ) { // DIUBAH
                val interactionSource = remember { MutableInteractionSource() } // DIUBAH
                val isPressed by interactionSource.collectIsPressedAsState() // DIUBAH
                val scale by animateFloatAsState( // DIUBAH
                    targetValue = if (isPressed && isEnabled) 0.985f else 1f, // DIUBAH
                    label = "checkoutButtonScale" // DIUBAH
                ) // DIUBAH
                val buttonBgColor by animateColorAsState(
                    targetValue = if (isPressed && isEnabled) ColorCinemaAccentHover else ColorCinemaAccent,
                    label = "checkoutButtonBg"
                )

                val buttonModifier = if (isEnabled) { // DIUBAH
                    Modifier // DIUBAH
                        .fillMaxWidth() // DIUBAH
                        .height(48.dp) // DIUBAH: tinggi 48dp persis auth button
                        .graphicsLayer { // DIUBAH
                            scaleX = scale // DIUBAH
                            scaleY = scale // DIUBAH
                        } // DIUBAH
                        .background(
                            color = buttonBgColor,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable( // DIUBAH
                            interactionSource = interactionSource, // DIUBAH
                            indication = null, // DIUBAH
                            onClick = onCheckoutClick // DIUBAH
                        ) // DIUBAH
                } else { // DIUBAH
                    Modifier // DIUBAH
                        .fillMaxWidth() // DIUBAH
                        .height(48.dp) // DIUBAH
                        .background(
                            color = Color(0xFF1E293B),
                            shape = RoundedCornerShape(16.dp)
                        )
                } // DIUBAH
// DIUBAH
                Box( // DIUBAH
                    modifier = buttonModifier, // DIUBAH
                    contentAlignment = Alignment.Center // DIUBAH
                ) { // DIUBAH
                    Text( // DIUBAH
                        text = "Confirm Order", // DIUBAH
                        style = TextStyle(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp,
                            lineHeight = 23.25.sp,
                            letterSpacing = 0.sp,
                            color = if (isEnabled) Color.White else Color(0xFF64748B)
                        )
                    ) // DIUBAH
                } // DIUBAH
            } // DIUBAH
        } // DIUBAH
    } // DIUBAH
} // DIUBAH

@Composable
private fun SeatGridSkeleton() {
    Column(modifier = Modifier.padding(16.dp)) {
        // Legenda skeleton
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            repeat(3) {
                ShimmerBox(modifier = Modifier.height(14.dp).width(80.dp), shape = RoundedCornerShape(4.dp))
            }
        }
        Spacer(modifier = Modifier.height(24.dp)) // DIUBAH
        // DIHAPUS: Screen banner skeleton di atas denah dihapus // DIHAPUS
        // Seat rows skeleton: 5 kursi + lorong + 5 kursi // DIUBAH
        repeat(6) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(5) {
                    ShimmerBox(modifier = Modifier.weight(1f).aspectRatio(1f), shape = RoundedCornerShape(7.dp))
                }
                Spacer(modifier = Modifier.width(16.dp)) // DIUBAH
                repeat(5) {
                    ShimmerBox(modifier = Modifier.weight(1f).aspectRatio(1f), shape = RoundedCornerShape(7.dp))
                }
            }
        }
    }
}
