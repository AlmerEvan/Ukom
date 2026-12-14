package com.example.filmversefe.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.Snackbar
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.filmversefe.data.local.UserPreferences
import com.example.filmversefe.ui.components.AuthTextField
import com.example.filmversefe.ui.components.FilmverseErrorState
import com.example.filmversefe.ui.components.ShimmerBox
import com.example.filmversefe.ui.theme.FilmverseBorder
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.viewmodel.ticketing.BookingStatusViewModel

private val PlusJakartaSansFamily = FontFamily.SansSerif

private val BaseTextStyle = TextStyle(
    fontFamily = PlusJakartaSansFamily,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None
    )
)

private val BaseMonoTextStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None
    )
)

private val CopyIconVector by lazy {
    ImageVector.Builder(
        name = "CopyIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).addPath(
        pathData = PathParser().parsePathString("M8 16H6a2 2 0 01-2-2V6a2 2 0 012-2h8a2 2 0 012 2v2m-6 12h8a2 2 0 002-2v-8a2 2 0 00-2-2h-8a2 2 0 00-2 2v8a2 2 0 002 2z").toNodes(),
        fill = null,
        stroke = SolidColor(Color(0xFF94A3B8)),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
    ).build()
}

/**
 * Layar detail E-Ticket yang dibuka dari riwayat Tiket Saya.
 *
 * Rute: ticketing/eticket/{bookingId}
 */
@Composable
fun ETicketScreen(
    viewModel: BookingStatusViewModel,
    bookingId: Int,
    onBackClick: () -> Unit,
    onShareClick: (ticketDetails: String) -> Unit
) {
    val context = LocalContext.current
    val userPreferences = remember { UserPreferences(context) }
    val viewerName = userPreferences.username?.ifBlank { null } ?: "Attendee"

    LaunchedEffect(bookingId) {
        viewModel.loadOnce(bookingId)
    }

    val booking = viewModel.booking
    val ticket = booking?.ticket
    val showtime = booking?.showtime

    val qrPayload = ticket?.qrPayload ?: booking?.bookingCode
    val qrBitmap = remember(qrPayload) { qrPayload?.let { generateQrBitmap(it, 512) } }

    var showQrFullscreen by remember { mutableStateOf(false) }
    var showCancelDialog by remember { mutableStateOf(false) }
    var showRefundDialog by remember { mutableStateOf(false) }

    // Snackbar gaya NotificationScreen (bukan Toast) untuk info refund.
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel.actionMessage) {
        viewModel.actionMessage?.let { message ->
            snackbarHostState.showSnackbar(
                message = message,
                withDismissAction = true,
                duration = SnackbarDuration.Long
            )
            viewModel.consumeActionMessage()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF06080D))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // AppBar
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
                        contentDescription = "Back",
                        tint = FilmverseOffWhite
                    )
                }

                Text(
                    text = "E-Ticket",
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

                if (ticket != null) {
                    IconButton(
                        onClick = {
                            val shareText = buildString {
                                appendLine("FilmVerse E-Ticket")
                                // Kode tiket dan kode pesanan kini memakai format yang sama
                                // (FV-GENRE-DDMMYY-HHMM-NN), jadi cukup ditulis sekali.
                                appendLine("Order Code: ${ticket.ticketCode}")
                                if (showtime != null) {
                                    appendLine("Cinema: ${showtime.cinema?.name ?: "-"}")
                                    appendLine("Studio: ${showtime.studio.name}")
                                    appendLine("Showtime: ${showtime.startTime.take(16)}")
                                }
                                if (!booking.seatLabels.isNullOrBlank()) {
                                    val seatWord = if (booking.seatLabels.contains(",")) "Seats" else "Seat"
                                    appendLine("$seatWord: ${booking.seatLabels}")
                                }
                                appendLine("Attendee: $viewerName")
                            }
                            onShareClick(shareText)
                        },
                        modifier = Modifier.align(Alignment.CenterEnd)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = FilmverseOffWhite
                        )
                    }
                }
            }

            HorizontalDivider(
                color = FilmverseBorder.copy(alpha = 0.5f),
                thickness = 0.5.dp
            )

            when {
                viewModel.isLoading -> {
                    ETicketSkeleton()
                }

                viewModel.errorMessage != null -> {
                    FilmverseErrorState(
                        message = viewModel.errorMessage ?: "Failed to load e-ticket",
                        onRetry = { viewModel.loadOnce(bookingId) },
                        onBack = onBackClick
                    )
                }

                booking != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val clipboardManager = LocalClipboardManager.current
                        val displayCode = ticket?.ticketCode ?: booking.bookingCode

                        // Card Container Standalone (hanya QR code dan kode pesanan)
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
                                        .clickable { showQrFullscreen = true }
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
                                                style = BaseTextStyle.copy(fontSize = 14.sp, color = Color.Gray)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(18.dp))

                                // Formatted Booking Code Pill (Kode Pesanan)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF0C101A))
                                        .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = displayCode,
                                            style = BaseMonoTextStyle.copy(
                                                fontSize = 12.sp,
                                                lineHeight = 16.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                letterSpacing = 0.6.sp,
                                                color = Color(0xFFE2E8F0)
                                            )
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clickable {
                                                    clipboardManager.setText(AnnotatedString(displayCode))
                                                    Toast.makeText(context, "Code copied successfully", Toast.LENGTH_SHORT).show()
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = CopyIconVector,
                                                contentDescription = "Copy Booking Code",
                                                tint = Color(0xFF94A3B8),
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }

                                // Aksi tiket: hanya untuk tiket yang masih aktif
                                // - PENDING -> Cancel booking
                                // - PAID    -> Request refund (maks. 1 jam setelah pembayaran)
                                // - lainnya -> tidak ada tombol sama sekali
                                val statusUpper = booking.status.uppercase()
                                when {
                                    statusUpper == "PENDING" -> {
                                        Spacer(modifier = Modifier.height(18.dp))
                                        TicketActionButton(
                                            text = "Cancel booking",
                                            onClick = { showCancelDialog = true }
                                        )
                                    }

                                    statusUpper == "PAID" -> {
                                        when (booking.refundStatus) {
                                            "requested" -> {
                                                Spacer(modifier = Modifier.height(18.dp))
                                                Text(
                                                    text = "Refund requested",
                                                    color = Color(0xFFFBBF24),
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }

                                            "approved" -> {
                                                Spacer(modifier = Modifier.height(18.dp))
                                                Text(
                                                    text = "Refunded",
                                                    color = Color(0xFF34D399),
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }

                                            else -> {
                                                val refundOpen = isWithinRefundWindow(booking.paidAt)
                                                val showtimeUpcoming = isShowtimeUpcoming(
                                                    booking.showtime?.startTime
                                                )
                                                if (refundOpen && showtimeUpcoming) {
                                                    Spacer(modifier = Modifier.height(18.dp))
                                                    TicketActionButton(
                                                        text = "Request refund",
                                                        onClick = { showRefundDialog = true }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // QR fullscreen overlay (layar terang untuk scan di bioskop)
        if (showQrFullscreen && qrBitmap != null) {
            DisposableEffect(Unit) {
                val window = (context as? android.app.Activity)?.window
                val previous = window?.attributes?.screenBrightness ?: -1f
                window?.let { w ->
                    val lp = w.attributes
                    lp.screenBrightness = 1f
                    w.attributes = lp
                }
                onDispose {
                    window?.let { w ->
                        val lp = w.attributes
                        lp.screenBrightness = previous
                        w.attributes = lp
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .clickable { showQrFullscreen = false },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color.White, RoundedCornerShape(16.dp))
                            .padding(20.dp)
                    ) {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = "Fullscreen ticket QR",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(280.dp)
                        )
                    }
                    Text(
                        text = ticket?.ticketCode ?: booking?.bookingCode ?: "",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.6.sp
                    )
                    Text(
                        text = "Tap anywhere to close",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Snackbar info refund: desain sama seperti saat menghapus notifikasi
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                shape = RoundedCornerShape(12.dp),
                containerColor = Color(0xFF1F2937),
                contentColor = Color(0xFFF5F5F5),
                actionContentColor = Color(0xFFE50914),
                dismissActionContentColor = Color(0xFF9CA3AF)
            )
        }

        if (showCancelDialog) {
            AlertDialog(
                onDismissRequest = { showCancelDialog = false },
                containerColor = Color(0xFF14181C),
                title = { Text("Cancel booking?", color = Color(0xFFE1E7ED), fontSize = 17.sp, fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        text = "Your seats will be released and this booking cannot be restored.",
                        color = Color(0xFF94A3B8),
                        fontSize = 13.sp
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        showCancelDialog = false
                        viewModel.cancelBooking(bookingId)
                    }) {
                        Text("Cancel booking", color = Color(0xFFF87171), fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCancelDialog = false }) {
                        Text("Keep ticket", color = Color(0xFF94A3B8))
                    }
                }
            )
        }

        if (showRefundDialog) {
            var refundReason by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { showRefundDialog = false },
                containerColor = Color(0xFF14181C),
                title = {
                    Text(
                        text = "Request refund",
                        color = Color(0xFFE1E7ED),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Tell us why you cannot attend (optional).",
                            color = Color(0xFF94A3B8),
                            fontSize = 13.sp
                        )
                        // Kolom form mengikuti desain field di Sign In / Register.
                        AuthTextField(
                            value = refundReason,
                            onValueChange = { refundReason = it },
                            label = "REASON (OPTIONAL)",
                            placeholder = "Reason",
                            icon = Icons.Default.Edit,
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Text,
                            imeAction = androidx.compose.ui.text.input.ImeAction.Done
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        showRefundDialog = false
                        viewModel.requestRefund(bookingId, refundReason.ifBlank { null })
                    }) {
                        Text("Send request", color = Color(0xFFE50914), fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showRefundDialog = false }) {
                        Text("Close", color = Color(0xFF94A3B8))
                    }
                }
            )
        }
    }
}

@Composable
private fun ETicketSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        ShimmerBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp),
            shape = RoundedCornerShape(12.dp)
        )
    }
}

/**
 * Tombol aksi tiket dengan gaya yang sama seperti tombol "View Ticket"
 * pada layar My Tickets: outline crimson, sudut 12dp, teks 12sp Bold
 * dan ikon chevron di kanan.
 */
@Composable
private fun TicketActionButton(
    text: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFFFF2E4D).copy(alpha = 0.60f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = text,
                color = Color(0xFFFF2E4D),
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.sp
            )
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = Color(0xFFFF2E4D),
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

/** Ubah string ISO-8601 menjadi epoch millis (null bila tidak bisa dibaca). */
private fun parseIsoMillis(raw: String?): Long? {
    if (raw.isNullOrBlank()) return null
    return runCatching {
        java.time.OffsetDateTime.parse(raw).toInstant().toEpochMilli()
    }.recoverCatching {
        java.time.Instant.parse(raw).toEpochMilli()
    }.getOrNull()
}

/** Refund hanya boleh diajukan maksimal 1 jam setelah pembayaran. */
private fun isWithinRefundWindow(paidAt: String?): Boolean {
    val paidMillis = parseIsoMillis(paidAt) ?: return false
    return System.currentTimeMillis() - paidMillis <= 60L * 60L * 1000L
}

/** Tiket dianggap tidak aktif lagi bila jadwal tayangnya sudah lewat. */
private fun isShowtimeUpcoming(startTime: String?): Boolean {
    val startMillis = parseIsoMillis(startTime) ?: return true
    return startMillis > System.currentTimeMillis()
}
