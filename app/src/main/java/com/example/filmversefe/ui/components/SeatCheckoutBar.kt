package com.example.filmversefe.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.filmversefe.ui.theme.FilmverseLightGray
import java.text.NumberFormat
import java.util.Locale

/**
 * Sticky Bottom Checkout Bar untuk layar pemilihan kursi.
 *
 * Mengonversi referensi HTML, CSS, dan JavaScript menjadi komponen native Jetpack Compose.
 */
@Composable
fun SeatCheckoutBar(
    selectedSeats: List<String>,
    ticketType: String,
    seatPrice: Long,
    onCheckoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEnabled = selectedSeats.isNotEmpty()
    val totalPrice = selectedSeats.size * seatPrice

    Box(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                // Shadow halus ke arah atas: box-shadow: 0 -10px 30px rgba(0, 0, 0, 0.35)
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0x59000000)
                        ),
                        startY = -24.dp.toPx(),
                        endY = 0f
                    )
                )
            }
            .background(Color(0xF20E121A)) // rgba(14, 18, 26, 0.95)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
        ) {
            // Border atas: border-top: 1px solid rgba(38, 45, 61, 0.9)
            HorizontalDivider(
                thickness = 1.dp,
                color = Color(0xE6262D3D)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 448.dp)
                    .align(Alignment.CenterHorizontally)
                    .navigationBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 14.dp)
            ) {
                // ROW 1: Informasi Kursi & Tipe Tiket
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Seats:", // DIUBAH
                            color = FilmverseLightGray,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Light,
                            letterSpacing = 0.2.sp
                        )
                        SelectedSeatBadges(selectedSeats = selectedSeats)
                    }

                    if (ticketType.isNotBlank()) {
                        TicketTypeLabel(ticketType = ticketType)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // ROW 2: Ringkasan Harga & Tombol Checkout
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SeatPriceSummary(
                        selectedCount = selectedSeats.size,
                        totalPrice = totalPrice
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    CheckoutButton(
                        isEnabled = isEnabled,
                        onClick = onCheckoutClick
                    )
                }
            }
        }
    }
}

/**
 * Overload pendukung untuk parameter seatPrice bertipe Int.
 */
@Composable
fun SeatCheckoutBar(
    selectedSeats: List<String>,
    ticketType: String,
    seatPrice: Int,
    onCheckoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SeatCheckoutBar(
        selectedSeats = selectedSeats,
        ticketType = ticketType,
        seatPrice = seatPrice.toLong(),
        onCheckoutClick = onCheckoutClick,
        modifier = modifier
    )
}

/**
 * Daftar badge kursi yang dipilih.
 */
@Composable
fun SelectedSeatBadges(
    selectedSeats: List<String>,
    modifier: Modifier = Modifier
) {
    if (selectedSeats.isEmpty()) {
        Text(
            text = "No seats selected yet", // DIUBAH
            color = Color(0xFF64748B),
            fontSize = 11.sp,
            fontStyle = FontStyle.Italic,
            modifier = modifier
        )
    } else {
        Row(
            modifier = modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            selectedSeats.forEach { seat ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0x737F1D1D)) // rgba(127, 29, 29, 0.45)
                        .border(1.dp, Color(0x99B91C1C), RoundedCornerShape(6.dp)) // rgba(185, 28, 28, 0.6)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = seat,
                        color = Color(0xFFFECACA),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * Badge label tipe tiket (misal: "Reguler 2D").
 */
@Composable
fun TicketTypeLabel(
    ticketType: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(5.dp))
            .background(Color(0x8C334155)) // rgba(51, 65, 85, 0.55)
            .border(1.dp, Color(0x80475569), RoundedCornerShape(5.dp)) // rgba(71, 85, 105, 0.5)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = ticketType,
            color = Color(0xFF94A3B8),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/**
 * Ringkasan jumlah kursi dan total harga.
 */
@Composable
fun SeatPriceSummary(
    selectedCount: Int,
    totalPrice: Long,
    modifier: Modifier = Modifier
) {
    val formattedPrice = remember(totalPrice) {
        val fmt = NumberFormat.getNumberInstance(Locale("id", "ID"))
        "Rp" + fmt.format(totalPrice)
    }

    val seatWord = if (selectedCount == 1) "Seat" else "Seats"
    Column(modifier = modifier) {
        Text(
            text = "$selectedCount $seatWord Selected", // DIUBAH
            color = FilmverseLightGray,
            fontSize = 11.sp,
            fontWeight = FontWeight.Light,
            letterSpacing = 0.2.sp
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = formattedPrice,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp
        )
    }
}

/**
 * Tombol Checkout dengan gradient merah dan efek tekan.
 */
@Composable
fun CheckoutButton(
    isEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && isEnabled) 0.98f else 1f,
        label = "checkoutButtonScale"
    )

    val buttonModifier = if (isEnabled) {
        modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(12.dp),
                ambientColor = Color(0x40DC2626), // rgba(220, 38, 38, 0.25)
                spotColor = Color(0x40DC2626)
            )
            .clip(RoundedCornerShape(12.dp))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFFDC2626),
                        Color(0xFFE11D48),
                        Color(0xFFDC2626)
                    )
                )
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 18.dp, vertical = 12.dp)
    } else {
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1E293B))
            .padding(horizontal = 18.dp, vertical = 12.dp)
    }

    Box(
        modifier = buttonModifier,
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Continue to Payment", // DIUBAH
            color = if (isEnabled) Color.White else Color(0xFF64748B),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Default, // Roboto
            letterSpacing = 0.2.sp
        )
    }
}
