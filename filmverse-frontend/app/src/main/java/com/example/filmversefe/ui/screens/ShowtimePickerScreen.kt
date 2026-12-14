package com.example.filmversefe.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.data.model.ticketing.Showtime
import com.example.filmversefe.ui.components.FilmverseErrorState
import com.example.filmversefe.ui.components.ShimmerBox
import com.example.filmversefe.ui.theme.FilmverseBorder
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseDarkSlateGray
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseMutedGray
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.R
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.googlefonts.Font as GoogleFontRes
import androidx.compose.ui.text.googlefonts.GoogleFont
import com.example.filmversefe.ui.utils.ImageLoaderUtils
import com.example.filmversefe.ui.viewmodel.ticketing.ShowtimePickerViewModel
import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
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
private val ColorCinema850 = Color(0xFF101522)
private val ColorCinemaBorder = Color(0xFF2A364F)
private val ColorCinemaAccent = Color(0xFFE50914)
private val ColorCinemaAccentHover = Color(0xFFC10710)

/**
 * Layar pemilih jadwal tayang.
 *
 * Rute: ticketing/showtimes/{filmId}/{cinemaId}/{cinemaName}
 */
@Composable
fun ShowtimePickerScreen(
    viewModel: ShowtimePickerViewModel,
    filmId: String,
    cinemaId: Int,
    cinemaName: String,
    filmTitle: String,
    onBackClick: () -> Unit,
    onShowtimeSelected: (showtime: Showtime) -> Unit
) {
    LaunchedEffect(filmId, cinemaId) {
        viewModel.loadShowtimes(filmId, cinemaId, viewModel.selectedDate)
    }

    // Buat 7 hari ke depan mulai hari ini
    val dates = remember {
        (0..6).map { LocalDate.now().plusDays(it.toLong()) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // ===== 1. TOP BAR =====
            // Nama bioskop di tengah bergaya "No Review" + Lokasi Kota di bawahnya lebih pudar & kecil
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

                val city = viewModel.cinema?.city
                    ?: viewModel.showtimes.firstOrNull()?.cinema?.city
                    ?: ""

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 48.dp)
                ) {
                    Text(
                        text = cinemaName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Light,
                            letterSpacing = 0.2.sp,
                            color = FilmverseOffWhite,
                            textAlign = TextAlign.Center
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    if (city.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = city,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                color = FilmverseLightGray.copy(alpha = 0.6f),
                                textAlign = TextAlign.Center
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            HorizontalDivider(
                color = FilmverseBorder.copy(alpha = 0.5f),
                thickness = 0.5.dp
            )

            // ===== 2. KONTEN SCROLLABLE =====
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                // Section Info Film (Kiri: Poster, Tengah: Garis vertikal pembatas, Kanan: Info Umum Film)
                val film = viewModel.film
                if (film != null) {
                    item {
                        FilmInfoSection(film = film)
                        HorizontalDivider(
                            color = FilmverseBorder.copy(alpha = 0.35f),
                            thickness = 0.5.dp
                        )
                    }
                }

                // Section Header Tanggal: "Pilih Tanggal" (kiri) & Bulan Tahun (kanan) bergaya "No Review"
                item {
                    val monthYearText = remember(viewModel.selectedDate) {
                        try {
                            val parsed = LocalDate.parse(viewModel.selectedDate)
                            val formatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)
                            parsed.format(formatter)
                        } catch (_: Exception) {
                            ""
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Select Date", // DIUBAH
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Light,
                                letterSpacing = 0.2.sp,
                                color = FilmverseLightGray
                            )
                        )
                        if (monthYearText.isNotBlank()) {
                            Text(
                                text = monthYearText,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Light,
                                    letterSpacing = 0.2.sp,
                                    color = FilmverseLightGray.copy(alpha = 0.7f)
                                )
                            )
                        }
                    }
                }

                // Date Picker Chips
                item {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(dates) { date ->
                            val dateStr = date.toString()
                            val isSelected = viewModel.selectedDate == dateStr
                            DateChip(
                                date = date,
                                isSelected = isSelected,
                                onClick = { viewModel.selectDate(filmId, cinemaId, dateStr) }
                            )
                        }
                    }
                }

                // State Loading / Error / Empty / Showtimes
                when {
                    viewModel.isLoading -> {
                        item { ShowtimeSkeleton() }
                    }

                    viewModel.errorMessage != null -> {
                        item {
                            FilmverseErrorState(
                                message = viewModel.errorMessage ?: "Failed to load showtimes", // DIUBAH
                                onRetry = {
                                    viewModel.loadShowtimes(filmId, cinemaId, viewModel.selectedDate)
                                },
                                onBack = onBackClick
                            )
                        }
                    }

                    viewModel.showtimes.isEmpty() -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 56.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = null,
                                    tint = FilmverseLightGray.copy(alpha = 0.5f),
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                        }
                    }

                    else -> {
                        // Kelompokkan berdasarkan studio
                        val grouped = viewModel.showtimes.groupBy { it.studio.id }

                        grouped.forEach { (_, showtimes) ->
                            val studio = showtimes.first().studio
                            item {
                                StudioCard(
                                    studioName = studio.name,
                                    showtimes = showtimes,
                                    onShowtimeSelected = onShowtimeSelected
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(32.dp)) }
            }
        }
    }
}

/**
 * Section Info Film baru di atas Date Picker:
 * - Kiri: Poster film yang dipilih (rasio 2:3, sama dengan In Cinema)
 * - Kanan: DIHAPUS (area di sebelah poster dikosongkan sesuai Bagian B)
 */
@Composable
private fun FilmInfoSection(film: Film) {
    val context = LocalContext.current
    val posterModel = ImageLoaderUtils.getImageModel(context, film.posterUrl)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Bagian kiri: Poster film yang dipilih
        Card(
            modifier = Modifier
                .width(84.dp)
                .aspectRatio(2f / 3f),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, FilmverseBorder.copy(alpha = 0.85f)),
            colors = CardDefaults.cardColors(containerColor = FilmverseDarkSlateGray)
        ) {
            if (posterModel != null) {
                AsyncImage(
                    model = posterModel,
                    contentDescription = film.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Movie,
                        contentDescription = null,
                        tint = FilmverseLightGray,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }

        // DIHAPUS: Garis pembatas dan info film di sebelah poster (judul, tahun, sutradara, genre, durasi) dihapus agar area sebelah poster menjadi kosong // DIHAPUS
        // Info film dari parameter `film` tidak ditampilkan lagi di sebelah poster // tidak ditampilkan lagi
        Spacer(modifier = Modifier.weight(1f)) // DIUBAH
    }
}

/**
 * Chip pemilihan tanggal (Hari, Angka, Bulan)
 */
@Composable
private fun DateChip(
    date: LocalDate,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val dayOfWeekFormatter = DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH)
    val dayNumFormatter = DateTimeFormatter.ofPattern("d", Locale.ENGLISH)
    val monthFormatter = DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) ColorCinemaAccent else ColorCinema850,
        border = if (isSelected) null else BorderStroke(1.dp, ColorCinemaBorder.copy(alpha = 0.8f)),
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .width(64.dp)
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = date.format(dayOfWeekFormatter).lowercase().replaceFirstChar { it.uppercase() },
                style = TextStyle(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    letterSpacing = 0.5.sp,
                    color = if (isSelected) FilmverseOffWhite.copy(alpha = 0.9f) else FilmverseLightGray.copy(alpha = 0.6f)
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = date.format(dayNumFormatter),
                style = TextStyle(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = FilmverseOffWhite
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = date.format(monthFormatter).lowercase().replaceFirstChar { it.uppercase() },
                style = TextStyle(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    letterSpacing = 0.3.sp,
                    color = if (isSelected) FilmverseOffWhite.copy(alpha = 0.9f) else FilmverseLightGray.copy(alpha = 0.6f)
                )
            )
        }
    }
}

/**
 * Card pembungkus Studio yang berisi nama studio, tipe studio,
 * dan grid slot jam tayang 3 kolom.
 */
@Composable
private fun StudioCard(
    studioName: String,
    showtimes: List<Showtime>,
    onShowtimeSelected: (Showtime) -> Unit
) {
    val studioType = showtimes.firstOrNull()?.studio?.type
        ?.trim()
        ?.lowercase()
        ?.let { type ->
            if (type == "regular") "Regular" else type.replaceFirstChar { it.uppercase() } // DIUBAH
        }
        ?.takeIf { it.isNotBlank() }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, FilmverseBorder.copy(alpha = 0.5f)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF121721))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header studio: nama + type di kanan
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = studioName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = FilmverseOffWhite,
                    modifier = Modifier.weight(1f)
                )
                if (studioType != null) {
                    Text(
                        text = studioType,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Light,
                            letterSpacing = 0.2.sp,
                            color = FilmverseLightGray
                        ),
                        color = FilmverseLightGray
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(
                thickness = 0.5.dp,
                color = Color.White.copy(alpha = 0.12f)
            )
            Spacer(modifier = Modifier.height(14.dp))

            // Grid slot jam tayang (3 kolom)
            val chunks = showtimes.chunked(3)
            chunks.forEach { rowSlots ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                ) {
                    rowSlots.forEach { slot ->
                        ShowtimeSlotCard(
                            showtime = slot,
                            onClick = { onShowtimeSelected(slot) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    // Isi sisa slot agar lebar tetap proporsional
                    repeat(3 - rowSlots.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

/**
 * Slot jam tayang individual:
 * - Jam tayang (bold)
 * - Harga tiket
 * - Dot indikator ketersediaan + status ("Tersedia" atau "Sisa X")
 * - Klik langsung navigasi tanpa outline merah atau teks "Dipilih"
 */
@Composable
private fun ShowtimeSlotCard(
    showtime: Showtime,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPast = remember(showtime.startTime) {
        try {
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            val showtimeLocal = LocalDateTime.parse(showtime.startTime, formatter)
            val jakartaZone = ZoneId.of("Asia/Jakarta")
            val nowInJakarta = LocalDateTime.now(jakartaZone)
            showtimeLocal.isBefore(nowInJakarta)
        } catch (e: DateTimeParseException) {
            false
        }
    }

    val priceFormatted = NumberFormat.getNumberInstance(Locale("id", "ID"))
        .format(showtime.price)

    val timeLabel = remember(showtime.startTime) {
        try {
            showtime.startTime.substring(11, 16)
        } catch (e: Exception) {
            showtime.startTime
        }
    }

    val availableSeats = showtime.availableSeats
    val hasFewSeats = availableSeats != null && availableSeats in 1..15
    val statusText = if (hasFewSeats) "$availableSeats left" else "Available" // DIUBAH
    val dotColor = if (hasFewSeats) Color(0xFFFFB300) else Color(0xFF00E676)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isPast) FilmverseMutedGray.copy(alpha = 0.25f) else ColorCinema850,
        border = BorderStroke(1.dp, if (isPast) FilmverseBorder.copy(alpha = 0.45f) else ColorCinemaBorder.copy(alpha = 0.8f)),
        modifier = modifier
            .alpha(if (isPast) 0.4f else 1f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = !isPast, onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Jam
            Text(
                text = timeLabel,
                style = TextStyle(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                    color = if (isPast) FilmverseMutedGray else FilmverseOffWhite,
                    textAlign = TextAlign.Center
                )
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Harga
            Text(
                text = "Rp$priceFormatted",
                style = TextStyle(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.65f),
                    textAlign = TextAlign.Center
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Indikator ketersediaan (Dot + Teks)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (isPast) FilmverseMutedGray else dotColor)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isPast) "Ended" else statusText, // DIUBAH
                    style = TextStyle(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Normal,
                        fontSize = 11.sp,
                        color = if (isPast) FilmverseMutedGray else dotColor
                    )
                )
            }
        }
    }
}

@Composable
private fun ShowtimeSkeleton() {
    Column(modifier = Modifier.padding(16.dp)) {
        repeat(2) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, FilmverseBorder.copy(alpha = 0.3f)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF121721))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    ShimmerBox(
                        modifier = Modifier
                            .fillMaxWidth(0.35f)
                            .height(18.dp),
                        shape = RoundedCornerShape(4.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        repeat(3) {
                            ShimmerBox(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(68.dp),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
