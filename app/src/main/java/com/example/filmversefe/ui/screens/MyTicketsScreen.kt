package com.example.filmversefe.ui.screens

import androidx.compose.animation.core.CubicBezierEasing // DIUBAH
import androidx.compose.animation.core.RepeatMode // DIUBAH
import androidx.compose.animation.core.animateFloat // DIUBAH
import androidx.compose.animation.core.animateFloatAsState // DIUBAH
import androidx.compose.animation.core.infiniteRepeatable // DIUBAH
import androidx.compose.animation.core.rememberInfiniteTransition // DIUBAH
import androidx.compose.animation.core.tween // DIUBAH
import androidx.compose.foundation.Canvas // DIUBAH
import androidx.compose.foundation.background
import androidx.compose.foundation.border // DIUBAH
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource // DIUBAH
import androidx.compose.foundation.interaction.collectIsPressedAsState // DIUBAH
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi // DIUBAH
import androidx.compose.foundation.layout.FlowRow // DIUBAH
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight // DIUBAH
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape // DIUBAH
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow // DIUBAH
import androidx.compose.ui.geometry.Offset // DIUBAH
import androidx.compose.ui.graphics.Brush // DIUBAH
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect // DIUBAH
import androidx.compose.ui.graphics.SolidColor // DIUBAH
import androidx.compose.ui.graphics.StrokeCap // DIUBAH
import androidx.compose.ui.graphics.StrokeJoin // DIUBAH
import androidx.compose.ui.graphics.graphicsLayer // DIUBAH
import androidx.compose.ui.graphics.vector.ImageVector // DIUBAH
import androidx.compose.ui.graphics.vector.PathParser // DIUBAH
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.PlatformTextStyle // DIUBAH
import coil.compose.AsyncImage
import com.example.filmversefe.ui.utils.ImageLoaderUtils
import androidx.compose.ui.text.TextStyle // DIUBAH
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle // DIUBAH
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.filmversefe.data.model.ticketing.UserTicket
import com.example.filmversefe.ui.components.FilmverseErrorState
import com.example.filmversefe.ui.components.ShimmerBox
import com.example.filmversefe.ui.theme.FilmverseBorder
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseMutedGray
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.viewmodel.ticketing.MyTicketsViewModel
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// ─── DEFINISI FONT & TIPOGRAFI TARGET ────────────────────────────── // DIUBAH
// ponytail: fallback FontFamily.SansSerif; upgrade ke Font(R.font.*) saat TTF di res/font/ tersedia // DIUBAH
private val PlusJakartaSansFamily = FontFamily.SansSerif // DIUBAH
// DIUBAH
private val BaseTextStyle = TextStyle( // DIUBAH
    fontFamily = PlusJakartaSansFamily, // DIUBAH
    platformStyle = PlatformTextStyle(includeFontPadding = false), // DIUBAH
    lineHeightStyle = LineHeightStyle( // DIUBAH
        alignment = LineHeightStyle.Alignment.Center, // DIUBAH
        trim = LineHeightStyle.Trim.None // DIUBAH
    ) // DIUBAH
) // DIUBAH
// DIUBAH
// ─── LUCIDE SVG ICONS ────────────────────────────────────────────── // DIUBAH
private fun createLucideVector(pathString: String): ImageVector { // DIUBAH
    return ImageVector.Builder( // DIUBAH
        name = "LucideIcon", // DIUBAH
        defaultWidth = 24.dp, // DIUBAH
        defaultHeight = 24.dp, // DIUBAH
        viewportWidth = 24f, // DIUBAH
        viewportHeight = 24f // DIUBAH
    ).addPath( // DIUBAH
        pathData = PathParser().parsePathString(pathString).toNodes(), // DIUBAH
        fill = null, // DIUBAH
        stroke = SolidColor(Color.White), // DIUBAH
        strokeLineWidth = 2f, // DIUBAH
        strokeLineCap = StrokeCap.Round, // DIUBAH
        strokeLineJoin = StrokeJoin.Round // DIUBAH
    ).build() // DIUBAH
} // DIUBAH
// DIUBAH
private val LucideMapPin by lazy { // DIUBAH
    createLucideVector("M20 10c0 4.993-5.539 10.193-7.399 11.799a1 1 0 0 1-1.202 0C9.539 20.193 4 14.993 4 10a8 8 0 0 1 16 0 M9 10a3 3 0 1 0 6 0a3 3 0 1 0 -6 0") // DIUBAH
} // DIUBAH
// DIUBAH
private val LucideCalendar by lazy { // DIUBAH
    createLucideVector("M8 2v4 M16 2v4 M5 4h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z M3 10h18") // DIUBAH
} // DIUBAH
// DIUBAH
private val LucideTicket by lazy { // DIUBAH
    createLucideVector("M2 9a3 3 0 0 1 0 6v2a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2v-2a3 3 0 0 1 0-6V7a2 2 0 0 0-2-2H4a2 2 0 0 0-2 2Z M13 5v2 M13 17v2 M13 11v2") // DIUBAH
} // DIUBAH
// DIUBAH
private val LucideChevronRight by lazy { // DIUBAH
    createLucideVector("m9 18 6-6-6-6") // DIUBAH
} // DIUBAH

/**
 * Layar Tiket Saya untuk menampilkan riwayat transaksi tiket pengguna.
 *
 * Rute: ticketing/my-tickets atau modal_mytickets
 */
@Composable
fun MyTicketsScreen(
    viewModel: MyTicketsViewModel,
    onBackClick: () -> Unit,
    onViewTicket: (bookingId: Int) -> Unit,
    onContinuePay: (redirectUrl: String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Aktif, 1: Riwayat

    LaunchedEffect(Unit) {
        viewModel.loadHistory()
    }

    val activeTickets = remember(viewModel.tickets) { viewModel.activeTickets() }
    val historyTickets = remember(viewModel.tickets) { viewModel.historyTickets() }
    val displayedTickets = if (selectedTab == 0) activeTickets else historyTickets

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // AppBar: sama persis seperti Studio Location (CinemaPickerScreen)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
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
                    text = "My Tickets", // DIUBAH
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

                // Tombol refresh manual di AppBar
                IconButton(
                    onClick = { viewModel.loadHistory() },
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh", // DIUBAH
                        tint = FilmverseOffWhite
                    )
                }
            }

            HorizontalDivider(
                color = FilmverseBorder.copy(alpha = 0.5f),
                thickness = 0.5.dp
            )

            // Tab Seleksi (Segmented Switch Tabs) // DIUBAH
            Box( // DIUBAH
                modifier = Modifier // DIUBAH
                    .fillMaxWidth() // DIUBAH
                    .padding(horizontal = 20.dp) // DIUBAH
                    .padding(top = 16.dp, bottom = 16.dp) // DIUBAH
                    .background(Color(0xFF151B26).copy(alpha = 0.80f), RoundedCornerShape(16.dp)) // DIUBAH
                    .border(1.dp, Color(0xFF222E42), RoundedCornerShape(16.dp)) // DIUBAH
                    .padding(6.dp) // DIUBAH
            ) { // DIUBAH
                Row( // DIUBAH
                    modifier = Modifier.fillMaxWidth(), // DIUBAH
                    horizontalArrangement = Arrangement.spacedBy(6.dp) // DIUBAH
                ) { // DIUBAH
                    val isAktifSelected = selectedTab == 0 // DIUBAH
                    Box( // DIUBAH
                        modifier = Modifier // DIUBAH
                            .weight(1f) // DIUBAH
                            .then( // DIUBAH
                                if (isAktifSelected) { // DIUBAH
                                    Modifier // DIUBAH
                                        .graphicsLayer { // DIUBAH
                                            scaleX = 1.01f // DIUBAH
                                            scaleY = 1.01f // DIUBAH
                                        } // DIUBAH
                                        .shadow( // DIUBAH
                                            elevation = 8.dp, // DIUBAH
                                            shape = RoundedCornerShape(12.dp), // DIUBAH
                                            ambientColor = Color(0xFFE50914).copy(alpha = 0.45f), // DIUBAH
                                            spotColor = Color(0xFFE50914).copy(alpha = 0.45f) // DIUBAH
                                        ) // DIUBAH
                                        .background( // DIUBAH
                                            Brush.horizontalGradient( // DIUBAH
                                                listOf(Color(0xFFE50914), Color(0xFFC80710)) // DIUBAH
                                            ), // DIUBAH
                                            shape = RoundedCornerShape(12.dp) // DIUBAH
                                        ) // DIUBAH
                                } else { // DIUBAH
                                    Modifier // DIUBAH
                                } // DIUBAH
                            ) // DIUBAH
                            .clip(RoundedCornerShape(12.dp)) // DIUBAH
                            .clickable { selectedTab = 0 } // DIUBAH
                            .padding(horizontal = 16.dp, vertical = 10.dp), // DIUBAH
                        contentAlignment = Alignment.Center // DIUBAH
                    ) { // DIUBAH
                        Text( // DIUBAH
                            text = "Active", // DIUBAH
                            style = BaseTextStyle.copy( // DIUBAH
                                fontSize = 14.sp, // DIUBAH
                                lineHeight = 20.sp, // DIUBAH
                                fontWeight = if (isAktifSelected) FontWeight.Bold else FontWeight.SemiBold, // DIUBAH
                                letterSpacing = 0.sp, // DIUBAH
                                color = if (isAktifSelected) Color.White else Color(0xFF94A3B8) // DIUBAH
                            ), // DIUBAH
                            textAlign = TextAlign.Center // DIUBAH
                        ) // DIUBAH
                    } // DIUBAH
// DIUBAH
                    val isRiwayatSelected = selectedTab == 1 // DIUBAH
                    Box( // DIUBAH
                        modifier = Modifier // DIUBAH
                            .weight(1f) // DIUBAH
                            .then( // DIUBAH
                                if (isRiwayatSelected) { // DIUBAH
                                    Modifier // DIUBAH
                                        .graphicsLayer { // DIUBAH
                                            scaleX = 1.01f // DIUBAH
                                            scaleY = 1.01f // DIUBAH
                                        } // DIUBAH
                                        .shadow( // DIUBAH
                                            elevation = 8.dp, // DIUBAH
                                            shape = RoundedCornerShape(12.dp), // DIUBAH
                                            ambientColor = Color(0xFFE50914).copy(alpha = 0.45f), // DIUBAH
                                            spotColor = Color(0xFFE50914).copy(alpha = 0.45f) // DIUBAH
                                        ) // DIUBAH
                                        .background( // DIUBAH
                                            Brush.horizontalGradient( // DIUBAH
                                                listOf(Color(0xFFE50914), Color(0xFFC80710)) // DIUBAH
                                            ), // DIUBAH
                                            shape = RoundedCornerShape(12.dp) // DIUBAH
                                        ) // DIUBAH
                                } else { // DIUBAH
                                    Modifier // DIUBAH
                                } // DIUBAH
                            ) // DIUBAH
                            .clip(RoundedCornerShape(12.dp)) // DIUBAH
                            .clickable { selectedTab = 1 } // DIUBAH
                            .padding(horizontal = 16.dp, vertical = 10.dp), // DIUBAH
                        contentAlignment = Alignment.Center // DIUBAH
                    ) { // DIUBAH
                        Text( // DIUBAH
                            text = "History", // DIUBAH
                            style = BaseTextStyle.copy( // DIUBAH
                                fontSize = 14.sp, // DIUBAH
                                lineHeight = 20.sp, // DIUBAH
                                fontWeight = if (isRiwayatSelected) FontWeight.Bold else FontWeight.SemiBold, // DIUBAH
                                letterSpacing = 0.sp, // DIUBAH
                                color = if (isRiwayatSelected) Color.White else Color(0xFF94A3B8) // DIUBAH
                            ), // DIUBAH
                            textAlign = TextAlign.Center // DIUBAH
                        ) // DIUBAH
                    } // DIUBAH
                } // DIUBAH
            } // DIUBAH

            when {
                viewModel.isLoading -> {
                    MyTicketsSkeleton()
                }

                viewModel.errorMessage != null -> {
                    FilmverseErrorState(
                        message = viewModel.errorMessage ?: "Failed to load tickets", // DIUBAH
                        onRetry = { viewModel.loadHistory() },
                        onBack = onBackClick
                    )
                }

                displayedTickets.isEmpty() -> {
                    TicketEmptyState(isHistory = selectedTab == 1)
                }

                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp), // DIUBAH
                        verticalArrangement = Arrangement.spacedBy(16.dp), // DIUBAH
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(displayedTickets, key = { it.id }) { ticket ->
                            TicketCard(
                                ticket = ticket,
                                isActive = selectedTab == 0,
                                onViewTicket = {
                                    ticket.bookingId?.let(onViewTicket)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Kartu riwayat tiket di layar Tiket Saya.
 */
@OptIn(ExperimentalLayoutApi::class) // DIUBAH
@Composable
private fun TicketCard(
    ticket: UserTicket,
    isActive: Boolean,
    onViewTicket: () -> Unit
) {
    val dateTimeText = remember(ticket.showDate, ticket.showTime) {
        formatShowtime(ticket.showDate, ticket.showTime)
    }
    val priceText = remember(ticket.totalPrice) { // DIUBAH
        NumberFormat // DIUBAH
            .getCurrencyInstance(Locale("id", "ID")) // DIUBAH
            .format(ticket.totalPrice) // DIUBAH
            .replace(",00", "") // DIUBAH
            .replace(" ", "") // DIUBAH
    } // DIUBAH

    // Container Kartu Tiket Utama // DIUBAH
    Box( // DIUBAH
        modifier = Modifier // DIUBAH
            .fillMaxWidth() // DIUBAH
            .shadow( // DIUBAH
                elevation = 8.dp, // DIUBAH
                shape = RoundedCornerShape(16.dp), // DIUBAH
                ambientColor = Color.Black.copy(alpha = 0.40f), // DIUBAH
                spotColor = Color.Black.copy(alpha = 0.40f) // DIUBAH
            ) // DIUBAH
            .clip(RoundedCornerShape(16.dp)) // DIUBAH
            .background( // DIUBAH
                Brush.verticalGradient( // DIUBAH
                    colors = listOf( // DIUBAH
                        Color(0xFF151B26), // DIUBAH
                        Color(0xFF121721) // DIUBAH
                    ) // DIUBAH
                ) // DIUBAH
            ) // DIUBAH
            .border(1.dp, Color(0xFF222E42), RoundedCornerShape(16.dp)) // DIUBAH
            .padding(16.dp) // DIUBAH
    ) { // DIUBAH
        Column(modifier = Modifier.fillMaxWidth()) { // DIUBAH
            // Bagian Atas: Poster & Kolom Info // DIUBAH
            Row( // DIUBAH
                modifier = Modifier // DIUBAH
                    .fillMaxWidth() // DIUBAH
                    .height(144.dp), // DIUBAH
                horizontalArrangement = Arrangement.spacedBy(16.dp) // DIUBAH
            ) { // DIUBAH
                // Movie Poster / Artwork Representation (96dp x 144dp) // DIUBAH
                val context = LocalContext.current
                val imageModel = remember(ticket.posterUrl) {
                    ImageLoaderUtils.getImageModel(context, ticket.posterUrl)
                }

                Box( // DIUBAH
                    modifier = Modifier // DIUBAH
                        .size(width = 96.dp, height = 144.dp) // DIUBAH
                        .shadow(elevation = 2.dp, shape = RoundedCornerShape(12.dp)) // DIUBAH
                        .clip(RoundedCornerShape(12.dp)) // DIUBAH
                        .background(Color(0xFF0D121C)) // DIUBAH
                        .border( // DIUBAH
                            1.dp, // DIUBAH
                            Color(0xFF334155).copy(alpha = 0.50f), // DIUBAH
                            RoundedCornerShape(12.dp) // DIUBAH
                        ) // DIUBAH
                ) { // DIUBAH
                    if (imageModel != null) {
                        AsyncImage(
                            model = imageModel,
                            contentDescription = ticket.filmTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        // Poster Graphic Backdrop Placeholder Overlay (Opacity 0.90) // DIUBAH
                        Box( // DIUBAH
                            modifier = Modifier // DIUBAH
                                .fillMaxSize() // DIUBAH
                                .graphicsLayer { alpha = 0.90f } // DIUBAH
                                .background( // DIUBAH
                                    Brush.verticalGradient( // DIUBAH
                                        colors = listOf( // DIUBAH
                                            Color(0xFF1E293B), // DIUBAH
                                            Color(0xFF0F172A).copy(alpha = 0.60f), // DIUBAH
                                            Color(0xFF000000) // DIUBAH
                                        ) // DIUBAH
                                    ) // DIUBAH
                                ) // DIUBAH
                        ) // DIUBAH
                    }
                } // DIUBAH
// DIUBAH
                // Kolom Detail Film (SpaceBetween across 144dp) // DIUBAH
                Column( // DIUBAH
                    modifier = Modifier // DIUBAH
                        .weight(1f) // DIUBAH
                        .fillMaxHeight(), // DIUBAH
                    verticalArrangement = Arrangement.SpaceBetween // DIUBAH
                ) { // DIUBAH
                    // Grup Atas: Judul, Status, Lokasi, Jadwal // DIUBAH
                    Column { // DIUBAH
                        // Baris Judul & Badge Selesai // DIUBAH
                        Row( // DIUBAH
                            modifier = Modifier.fillMaxWidth(), // DIUBAH
                            horizontalArrangement = Arrangement.SpaceBetween, // DIUBAH
                            verticalAlignment = Alignment.Top // DIUBAH
                        ) { // DIUBAH
                            Text( // DIUBAH
                                text = ticket.filmTitle ?: "Film", // DIUBAH
                                style = BaseTextStyle.copy( // DIUBAH
                                    fontSize = 16.sp, // DIUBAH
                                    lineHeight = 22.sp, // DIUBAH
                                    fontWeight = FontWeight.ExtraBold, // DIUBAH
                                    letterSpacing = (-0.4).sp, // DIUBAH
                                    color = Color.White // DIUBAH
                                ), // DIUBAH
                                maxLines = 1, // DIUBAH
                                overflow = TextOverflow.Ellipsis, // DIUBAH
                                modifier = Modifier.weight(1f) // DIUBAH
                            ) // DIUBAH
                            Spacer(modifier = Modifier.width(4.dp)) // DIUBAH
                            TicketStatusBadge(status = if (isActive) "active" else "expired") // DIUBAH
                        } // DIUBAH
// DIUBAH
                        Spacer(modifier = Modifier.height(6.dp)) // DIUBAH
// DIUBAH
                        // Baris Lokasi Bioskop & Studio // DIUBAH
                        Row( // DIUBAH
                            modifier = Modifier.fillMaxWidth(), // DIUBAH
                            verticalAlignment = Alignment.CenterVertically // DIUBAH
                        ) { // DIUBAH
                            Icon( // DIUBAH
                                imageVector = LucideMapPin, // DIUBAH
                                contentDescription = null, // DIUBAH
                                tint = Color(0xFFFF2E4D), // DIUBAH
                                modifier = Modifier.size(14.dp) // DIUBAH
                            ) // DIUBAH
                            Spacer(modifier = Modifier.width(6.dp)) // DIUBAH
                            Text( // DIUBAH
                                text = "${ticket.cinemaName ?: "CGV BG Junction"} • ${ticket.studioName ?: "Studio 1"}", // DIUBAH
                                style = BaseTextStyle.copy( // DIUBAH
                                    fontSize = 12.sp, // DIUBAH
                                    lineHeight = 16.sp, // DIUBAH
                                    fontWeight = FontWeight.SemiBold, // DIUBAH
                                    letterSpacing = 0.sp, // DIUBAH
                                    color = Color(0xFFCBD5E1) // DIUBAH
                                ), // DIUBAH
                                maxLines = 1, // DIUBAH
                                overflow = TextOverflow.Ellipsis, // DIUBAH
                                modifier = Modifier.weight(1f) // DIUBAH
                            ) // DIUBAH
                        } // DIUBAH
// DIUBAH
                        Spacer(modifier = Modifier.height(8.dp)) // DIUBAH
// DIUBAH
                        // Baris Jadwal Tayang // DIUBAH
                        Row( // DIUBAH
                            modifier = Modifier.fillMaxWidth(), // DIUBAH
                            verticalAlignment = Alignment.CenterVertically // DIUBAH
                        ) { // DIUBAH
                            Icon( // DIUBAH
                                imageVector = LucideCalendar, // DIUBAH
                                contentDescription = null, // DIUBAH
                                tint = Color(0xFF64748B), // DIUBAH
                                modifier = Modifier.size(14.dp) // DIUBAH
                            ) // DIUBAH
                            Spacer(modifier = Modifier.width(6.dp)) // DIUBAH
                            Text( // DIUBAH
                                text = dateTimeText, // DIUBAH
                                style = BaseTextStyle.copy( // DIUBAH
                                    fontSize = 12.sp, // DIUBAH
                                    lineHeight = 16.sp, // DIUBAH
                                    fontWeight = FontWeight.Normal, // DIUBAH
                                    letterSpacing = 0.sp, // DIUBAH
                                    color = Color(0xFF94A3B8) // DIUBAH
                                ) // DIUBAH
                            ) // DIUBAH
                        } // DIUBAH
                    } // DIUBAH
// DIUBAH
                    // Grup Tengah: Seat Chips // DIUBAH
                    if (ticket.seatNumbers.isNotEmpty()) { // DIUBAH
                        FlowRow( // DIUBAH
                            modifier = Modifier.fillMaxWidth(), // DIUBAH
                            horizontalArrangement = Arrangement.spacedBy(6.dp), // DIUBAH
                            verticalArrangement = Arrangement.spacedBy(6.dp) // DIUBAH
                        ) { // DIUBAH
                            Box( // DIUBAH
                                modifier = Modifier.padding(vertical = 2.dp), // DIUBAH
                                contentAlignment = Alignment.Center // DIUBAH
                            ) { // DIUBAH
                                Text( // DIUBAH
                                    text = "Seats:", // DIUBAH
                                    style = BaseTextStyle.copy( // DIUBAH
                                        fontSize = 11.sp, // DIUBAH
                                        lineHeight = 16.5.sp, // DIUBAH
                                        fontWeight = FontWeight.Medium, // DIUBAH
                                        letterSpacing = 0.sp, // DIUBAH
                                        color = Color(0xFF94A3B8) // DIUBAH
                                    ) // DIUBAH
                                ) // DIUBAH
                            } // DIUBAH
                            ticket.seatNumbers.forEach { seat -> // DIUBAH
                                Box( // DIUBAH
                                    modifier = Modifier // DIUBAH
                                        .clip(RoundedCornerShape(6.dp)) // DIUBAH
                                        .background(Color(0xFF222E42).copy(alpha = 0.80f)) // DIUBAH
                                        .border( // DIUBAH
                                            1.dp, // DIUBAH
                                            Color(0xFF475569).copy(alpha = 0.40f), // DIUBAH
                                            RoundedCornerShape(6.dp) // DIUBAH
                                        ) // DIUBAH
                                        .padding(horizontal = 8.dp, vertical = 2.dp) // DIUBAH
                                ) { // DIUBAH
                                    Text( // DIUBAH
                                        text = seat, // DIUBAH
                                        style = BaseTextStyle.copy( // DIUBAH
                                            fontSize = 12.sp, // DIUBAH
                                            lineHeight = 16.sp, // DIUBAH
                                            fontWeight = FontWeight.Bold, // DIUBAH
                                            letterSpacing = 0.3.sp, // DIUBAH
                                            color = Color.White // DIUBAH
                                        ) // DIUBAH
                                    ) // DIUBAH
                                } // DIUBAH
                            } // DIUBAH
                        } // DIUBAH
                    } // DIUBAH
// DIUBAH
                    // Grup Bawah: Baris Total Harga // DIUBAH
                    Row( // DIUBAH
                        modifier = Modifier.fillMaxWidth(), // DIUBAH
                        horizontalArrangement = Arrangement.spacedBy(4.dp) // DIUBAH
                    ) { // DIUBAH
                        Text( // DIUBAH
                            text = "Total:", // DIUBAH
                            style = BaseTextStyle.copy( // DIUBAH
                                fontSize = 12.sp, // DIUBAH
                                lineHeight = 16.sp, // DIUBAH
                                fontWeight = FontWeight.Medium, // DIUBAH
                                letterSpacing = 0.sp, // DIUBAH
                                color = Color(0xFF94A3B8) // DIUBAH
                            ), // DIUBAH
                            modifier = Modifier.alignByBaseline() // DIUBAH
                        ) // DIUBAH
                        Text( // DIUBAH
                            text = priceText, // DIUBAH
                            style = BaseTextStyle.copy( // DIUBAH
                                fontSize = 14.sp, // DIUBAH
                                lineHeight = 20.sp, // DIUBAH
                                fontWeight = FontWeight.Bold, // DIUBAH
                                letterSpacing = (-0.35).sp, // DIUBAH
                                color = Color.White // DIUBAH
                            ), // DIUBAH
                            modifier = Modifier.alignByBaseline() // DIUBAH
                        ) // DIUBAH
                    } // DIUBAH
                } // DIUBAH
            } // DIUBAH
// DIUBAH
            // Perforated Divider Line // DIUBAH
            Canvas( // DIUBAH
                modifier = Modifier // DIUBAH
                    .fillMaxWidth() // DIUBAH
                    .padding(vertical = 14.dp) // DIUBAH
                    .height(1.dp) // DIUBAH
            ) { // DIUBAH
                val dashPx = 3.dp.toPx() // DIUBAH
                drawLine( // DIUBAH
                    color = Color(0xFF222E42), // DIUBAH
                    start = Offset(0f, size.height / 2f), // DIUBAH
                    end = Offset(size.width, size.height / 2f), // DIUBAH
                    strokeWidth = 1.dp.toPx(), // DIUBAH
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashPx, dashPx), 0f) // DIUBAH
                ) // DIUBAH
            } // DIUBAH
// DIUBAH
            // Baris Bawah: Action Area // DIUBAH
            Row( // DIUBAH
                modifier = Modifier // DIUBAH
                    .fillMaxWidth() // DIUBAH
                    .padding(top = 2.dp), // DIUBAH
                horizontalArrangement = Arrangement.SpaceBetween, // DIUBAH
                verticalAlignment = Alignment.CenterVertically // DIUBAH
            ) { // DIUBAH
                // Kiri: Ticket Count // DIUBAH
                Row( // DIUBAH
                    verticalAlignment = Alignment.CenterVertically, // DIUBAH
                    horizontalArrangement = Arrangement.spacedBy(4.dp) // DIUBAH
                ) { // DIUBAH
                    Icon( // DIUBAH
                        imageVector = LucideTicket, // DIUBAH
                        contentDescription = null, // DIUBAH
                        tint = Color(0xFF64748B), // DIUBAH
                        modifier = Modifier.size(14.dp) // DIUBAH
                    ) // DIUBAH
                    val ticketCount = ticket.seatNumbers.size.let { if (it > 0) it else 1 } // DIUBAH
                    val ticketWord = if (ticketCount == 1) "E-Ticket" else "E-Tickets" // DIUBAH
                    Text( // DIUBAH
                        text = "$ticketCount $ticketWord", // DIUBAH
                        style = BaseTextStyle.copy( // DIUBAH
                            fontSize = 11.sp, // DIUBAH
                            lineHeight = 16.5.sp, // DIUBAH
                            fontWeight = FontWeight.Normal, // DIUBAH
                            letterSpacing = 0.sp, // DIUBAH
                            color = Color(0xFF94A3B8) // DIUBAH
                        ) // DIUBAH
                    ) // DIUBAH
                } // DIUBAH
// DIUBAH
                // Kanan: Tombol Outline Lihat Tiket // DIUBAH
                val interactionSource = remember { MutableInteractionSource() } // DIUBAH
                val isPressed by interactionSource.collectIsPressedAsState() // DIUBAH
                val buttonScale by animateFloatAsState( // DIUBAH
                    targetValue = if (isPressed) 0.95f else 1f, // DIUBAH
                    label = "buttonScale" // DIUBAH
                ) // DIUBAH
// DIUBAH
                Box( // DIUBAH
                    modifier = Modifier // DIUBAH
                        .graphicsLayer { // DIUBAH
                            scaleX = buttonScale // DIUBAH
                            scaleY = buttonScale // DIUBAH
                        } // DIUBAH
                        .clip(RoundedCornerShape(12.dp)) // DIUBAH
                        .border( // DIUBAH
                            1.dp, // DIUBAH
                            Color(0xFFFF2E4D).copy(alpha = 0.60f), // DIUBAH
                            RoundedCornerShape(12.dp) // DIUBAH
                        ) // DIUBAH
                        .clickable( // DIUBAH
                            interactionSource = interactionSource, // DIUBAH
                            indication = null, // DIUBAH
                            enabled = ticket.bookingId != null, // DIUBAH
                            onClick = onViewTicket // DIUBAH
                        ) // DIUBAH
                        .padding(horizontal = 20.dp, vertical = 8.dp) // DIUBAH
                ) { // DIUBAH
                    Row( // DIUBAH
                        verticalAlignment = Alignment.CenterVertically, // DIUBAH
                        horizontalArrangement = Arrangement.spacedBy(6.dp) // DIUBAH
                    ) { // DIUBAH
                        Text( // DIUBAH
                            text = "View Ticket", // DIUBAH
                            style = BaseTextStyle.copy( // DIUBAH
                                fontFamily = FontFamily.Default, // Roboto
                                fontSize = 12.sp, // DIUBAH
                                lineHeight = 16.sp, // DIUBAH
                                fontWeight = FontWeight.Bold, // DIUBAH
                                letterSpacing = 0.sp, // DIUBAH
                                color = Color(0xFFFF2E4D) // DIUBAH
                            ) // DIUBAH
                        ) // DIUBAH
                        Icon( // DIUBAH
                            imageVector = LucideChevronRight, // DIUBAH
                            contentDescription = null, // DIUBAH
                            tint = Color(0xFFFF2E4D), // DIUBAH
                            modifier = Modifier.size(14.dp) // DIUBAH
                        ) // DIUBAH
                    } // DIUBAH
                } // DIUBAH
            } // DIUBAH
        } // DIUBAH
    } // DIUBAH
}

@Composable
private fun TicketEmptyState(isHistory: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (isHistory) Icons.Default.History else Icons.Default.ConfirmationNumber,
            contentDescription = null,
            tint = FilmverseMutedGray,
            modifier = Modifier.size(48.dp)
        )
    }
}

private fun formatShowtime(showDate: String?, showTime: String?): String {
    if (showDate.isNullOrBlank() || showTime.isNullOrBlank()) return "Schedule not available" // DIUBAH

    return try {
        val date = LocalDate.parse(showDate)
        val formatter = DateTimeFormatter.ofPattern("EEEE, d MMM yyyy", Locale.ENGLISH) // DIUBAH
        "${date.format(formatter)} • $showTime" // DIUBAH
    } catch (_: Exception) {
        "$showDate • $showTime" // DIUBAH
    }
}

/**
 * Badge status pembayaran tiket.
 */
@Composable
private fun TicketStatusBadge(status: String) { // DIUBAH
    val infiniteTransition = rememberInfiniteTransition(label = "badgePulseTransition") // DIUBAH
    val dotAlpha by infiniteTransition.animateFloat( // DIUBAH
        initialValue = 1f, // DIUBAH
        targetValue = 0.5f, // DIUBAH
        animationSpec = infiniteRepeatable( // DIUBAH
            animation = tween( // DIUBAH
                durationMillis = 1000, // DIUBAH
                easing = CubicBezierEasing(0.4f, 0f, 0.6f, 1f) // DIUBAH
            ), // DIUBAH
            repeatMode = RepeatMode.Reverse // DIUBAH
        ), // DIUBAH
        label = "badgeDotAlpha" // DIUBAH
    ) // DIUBAH
// DIUBAH
    val label = if (status.equals("active", ignoreCase = true)) "Active" else "Completed" // DIUBAH
// DIUBAH
    Box( // DIUBAH
        modifier = Modifier // DIUBAH
            .clip(CircleShape) // DIUBAH
            .background(Color(0xFF022C22).copy(alpha = 0.60f)) // DIUBAH
            .border(1.dp, Color(0xFF10B981).copy(alpha = 0.30f), CircleShape) // DIUBAH
            .padding(horizontal = 8.dp, vertical = 2.dp) // DIUBAH
    ) { // DIUBAH
        Row( // DIUBAH
            verticalAlignment = Alignment.CenterVertically, // DIUBAH
            horizontalArrangement = Arrangement.spacedBy(4.dp) // DIUBAH
        ) { // DIUBAH
            Box( // DIUBAH
                modifier = Modifier // DIUBAH
                    .size(6.dp) // DIUBAH
                    .graphicsLayer { alpha = dotAlpha } // DIUBAH
                    .clip(CircleShape) // DIUBAH
                    .background(Color(0xFF34D399)) // DIUBAH
            ) // DIUBAH
            Text( // DIUBAH
                text = label, // DIUBAH
                style = BaseTextStyle.copy( // DIUBAH
                    fontSize = 10.sp, // DIUBAH
                    lineHeight = 15.sp, // DIUBAH
                    fontWeight = FontWeight.SemiBold, // DIUBAH
                    letterSpacing = 0.sp, // DIUBAH
                    color = Color(0xFF34D399) // DIUBAH
                ) // DIUBAH
            ) // DIUBAH
        } // DIUBAH
    } // DIUBAH
} // DIUBAH

@Composable
private fun MyTicketsSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(3) {
            ShimmerBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                shape = RoundedCornerShape(10.dp)
            )
        }
    }
}
