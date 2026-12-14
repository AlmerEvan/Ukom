package com.example.filmversefe.ui.screens

import android.content.Intent
import android.widget.Toast

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.IconButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.filmversefe.R
import com.example.filmversefe.data.api.DateSalesItem
import com.example.filmversefe.data.api.SalesReportResponse
import com.example.filmversefe.ui.components.CinemaOwnerDefaults
import com.example.filmversefe.ui.components.CinemaOwnerTopBar
import com.example.filmversefe.ui.components.ShimmerBox
import com.example.filmversefe.ui.theme.FilmverseBorder
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.theme.FilmverseSurfaceVariant
import com.example.filmversefe.ui.viewmodel.owner.SalesReportUiState
import com.example.filmversefe.ui.viewmodel.owner.SalesReportViewModel
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

// Theme colors based on HTML mockup
private val BrandRed = Color(0xFFE50914)
private val BrandRedHover = Color(0xFFDC2626)
private val CardBg = Color(0xFF141C2A)
private val CardBorder = Color(0xFF334155).copy(alpha = 0.6f)
private val Slate400 = Color(0xFF94A3B8)
private val Slate500 = Color(0xFF64748B)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesReportScreen(
    viewModel: SalesReportViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val fromDate by viewModel.fromDate.collectAsState()
    val toDate by viewModel.toDate.collectAsState()

    var showFromDatePicker by remember { mutableStateOf(false) }
    var showToDatePicker by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = CinemaOwnerDefaults.BackgroundScreen,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            CinemaOwnerTopBar(
                title = stringResource(R.string.sales_report_title),
                onBack = onBack,
                actions = {
                    IconButton(onClick = {
                        val state = uiState
                        if (state is SalesReportUiState.Success) {
                            val csv = buildSalesCsv(state.report, fromDate, toDate)
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/csv"
                                putExtra(Intent.EXTRA_SUBJECT, "Sales report")
                                putExtra(Intent.EXTRA_TEXT, csv)
                            }
                            context.startActivity(
                                Intent.createChooser(shareIntent, "Export sales report")
                            )
                        } else {
                            Toast.makeText(
                                context,
                                "Report is still loading",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Export CSV",
                            tint = com.example.filmversefe.ui.theme.FilmverseOffWhite
                        )
                    }
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Card Date Range Picker
                DateRangeCard(
                    fromDate = fromDate,
                    toDate = toDate,
                    formatter = viewModel.uiDateFormatter,
                    onFromClick = { showFromDatePicker = true },
                    onToClick = { showToDatePicker = true },
                    onLoadReport = { viewModel.loadReport() }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Body state
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    when (val state = uiState) {
                        is SalesReportUiState.Loading -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                // 3 StatCards Shimmer
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    repeat(3) {
                                        ShimmerBox(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(114.dp),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                    }
                                }
                                // Daily Trend Chart Card shimmer
                                ShimmerBox(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(190.dp),
                                    shape = RoundedCornerShape(16.dp)
                                )
                            }
                        }
                        is SalesReportUiState.Error -> {
                            ReportErrorView(
                                message = state.message,
                                onRetry = { viewModel.loadReport() },
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                        is SalesReportUiState.Empty -> {
                            ReportEmptyView(
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                        is SalesReportUiState.Success -> {
                            ReportSuccessContent(
                                report = state.report,
                                monthYearLabel = toDate.format(DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH))
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialog DatePicker "Dari"
    if (showFromDatePicker) {
        val initialEpoch = fromDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialEpoch)
        DatePickerDialog(
            onDismissRequest = { showFromDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val selected = Instant.ofEpochMilli(millis)
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate()
                            viewModel.setFromDate(selected)
                        }
                        showFromDatePicker = false
                    }
                ) {
                    Text("Select", color = BrandRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showFromDatePicker = false }) {
                    Text("Cancel", color = Slate400)
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = CardBg,
                    titleContentColor = Color.White,
                    headlineContentColor = Color.White,
                    weekdayContentColor = Slate400,
                    subheadContentColor = Slate400,
                    yearContentColor = Color.White,
                    currentYearContentColor = BrandRed,
                    selectedYearContentColor = Color.White,
                    selectedYearContainerColor = BrandRed,
                    dayContentColor = Color.White,
                    selectedDayContentColor = Color.White,
                    selectedDayContainerColor = BrandRed,
                    todayContentColor = BrandRed,
                    todayDateBorderColor = BrandRed
                )
            )
        }
    }

    // Dialog DatePicker "Sampai"
    if (showToDatePicker) {
        val initialEpoch = toDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialEpoch)
        DatePickerDialog(
            onDismissRequest = { showToDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val selected = Instant.ofEpochMilli(millis)
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate()
                            viewModel.setToDate(selected)
                        }
                        showToDatePicker = false
                    }
                ) {
                    Text("Select", color = BrandRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showToDatePicker = false }) {
                    Text("Cancel", color = Slate400)
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = CardBg,
                    titleContentColor = Color.White,
                    headlineContentColor = Color.White,
                    weekdayContentColor = Slate400,
                    subheadContentColor = Slate400,
                    yearContentColor = Color.White,
                    currentYearContentColor = BrandRed,
                    selectedYearContentColor = Color.White,
                    selectedYearContainerColor = BrandRed,
                    dayContentColor = Color.White,
                    selectedDayContentColor = Color.White,
                    selectedDayContainerColor = BrandRed,
                    todayContentColor = BrandRed,
                    todayDateBorderColor = BrandRed
                )
            )
        }
    }
}

@Composable
private fun DateRangeCard(
    fromDate: LocalDate,
    toDate: LocalDate,
    formatter: DateTimeFormatter,
    onFromClick: () -> Unit,
    onToClick: () -> Unit,
    onLoadReport: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF151D2C), Color(0xFF121824))
                )
            )
            .border(1.dp, Color(0xFF334155).copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Chip From
            DateChip(
                label = stringResource(R.string.sales_report_from),
                dateText = fromDate.format(formatter),
                onClick = onFromClick,
                modifier = Modifier.weight(1f)
            )

            // Chip To
            DateChip(
                label = stringResource(R.string.sales_report_to),
                dateText = toDate.format(formatter),
                onClick = onToClick,
                modifier = Modifier.weight(1f)
            )
        }

        // View Report button with gradient & press animation
        val interactionSource = remember { MutableInteractionSource() }
        val isPressed by interactionSource.collectIsPressedAsState()
        val scale by animateFloatAsState(targetValue = if (isPressed) 0.98f else 1f, label = "buttonScale")

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .graphicsLayer(scaleX = scale, scaleY = scale)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(BrandRedHover, BrandRed, BrandRedHover)
                    )
                )
                .border(1.dp, Color(0xFFF87171).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onLoadReport
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.sales_report_view_report),
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = Color.White
            )
        }
    }
}

@Composable
private fun DateChip(
    label: String,
    dateText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Desain sama dengan field "Date" / "Start Time" di screen Manage Showtime
    Row(
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(FilmverseSurfaceVariant)
            .border(1.dp, FilmverseBorder.copy(alpha = 0.8f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(FilmverseCrimsonRed.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CalendarMonth,
                contentDescription = label,
                tint = FilmverseCrimsonRed,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = label,
                fontSize = 10.5.sp,
                lineHeight = 13.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.2.sp,
                color = FilmverseLightGray,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = dateText,
                fontSize = 15.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = FilmverseOffWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
@Composable
private fun ReportSuccessContent(report: SalesReportResponse, monthYearLabel: String) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 3 StatCards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    icon = Icons.Default.MonetizationOn,
                    title = formatRupiah(report.summary.totalRevenue),
                    subtitle = stringResource(R.string.sales_report_revenue),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    icon = Icons.Default.ConfirmationNumber,
                    title = report.summary.totalTickets.toString(),
                    subtitle = stringResource(R.string.sales_report_tickets_sold),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    icon = Icons.Default.ReceiptLong,
                    title = report.summary.totalBookings.toString(),
                    subtitle = stringResource(R.string.sales_report_transactions),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Section Daily Trend
        if (report.byDate.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.sales_report_daily_trend),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF1E293B).copy(alpha = 0.8f))
                                .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = monthYearLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Slate400
                            )
                        }
                    }

                    DailyTrendChartCard(data = report.byDate)
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StatCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(114.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CardBg)
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFEF4444).copy(alpha = 0.1f))
                .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = BrandRed,
                modifier = Modifier.size(16.dp)
            )
        }

        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = subtitle,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Medium,
            color = Slate400,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@Composable
private fun DailyTrendChartCard(data: List<DateSalesItem>) {
    val maxRev = (data.maxOfOrNull { it.revenue } ?: 1L).coerceAtLeast(1L)
    val isScrollable = data.size > 7
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardBg)
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Dashed lines Canvas in background (height 130.dp)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                val h = size.height
                val w = size.width
                val pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                val gridColor = Slate400.copy(alpha = 0.2f)

                // 3 dashed horizontal lines
                drawLine(color = gridColor, start = Offset(0f, 4f), end = Offset(w, 4f), pathEffect = pathEffect, strokeWidth = 1.dp.toPx())
                drawLine(color = gridColor, start = Offset(0f, h * 0.35f), end = Offset(w, h * 0.35f), pathEffect = pathEffect, strokeWidth = 1.dp.toPx())
                drawLine(color = gridColor, start = Offset(0f, h * 0.70f), end = Offset(w, h * 0.70f), pathEffect = pathEffect, strokeWidth = 1.dp.toPx())
                // Baseline solid line
                drawLine(color = Color(0xFF475569).copy(alpha = 0.5f), start = Offset(0f, h), end = Offset(w, h), strokeWidth = 1.dp.toPx())
            }

            // Days Row
            val rowModifier = if (isScrollable) {
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState)
            } else {
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
            }

            Row(
                modifier = rowModifier,
                horizontalArrangement = if (isScrollable) Arrangement.spacedBy(12.dp) else Arrangement.SpaceBetween
            ) {
                data.forEach { item ->
                    DayBarItem(item = item, maxRev = maxRev)
                }
            }
        }
    }
}

@Composable

private fun DayBarItem(item: DateSalesItem, maxRev: Long) {
    val hasRevenue = item.revenue > 0
    val fraction = if (maxRev > 0) (item.revenue.toFloat() / maxRev.toFloat()).coerceIn(0.15f, 1f) else 0f
    val barHeight = maxOf(90.dp * fraction, 16.dp)
    val itemWidth = if (hasRevenue) 44.dp else 32.dp

    Column(
        modifier = Modifier.width(itemWidth),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .height(130.dp)
                .fillMaxWidth(),
            contentAlignment = Alignment.BottomCenter
        ) {
            if (hasRevenue) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Badge above bar
                    Box(
                        modifier = Modifier
                            .padding(bottom = 4.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0x66450A0A))
                            .border(1.dp, Color(0x667F1D1D), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = formatRevenueLabel(item.revenue),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BrandRed,
                            maxLines = 1
                        )
                    }

                    // Active gradient bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(barHeight)
                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFFEF4444), BrandRed, Color(0xFFB91C1C))
                                )
                            )
                    )
                }
            } else {
                // Inactive subtle bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                        .background(Color(0xFF334155).copy(alpha = 0.35f))
                )
            }
        }

        Spacer(modifier = Modifier.height(7.dp))

        Text(
            text = formatDateShort(item.date),
            fontSize = 10.sp,
            fontWeight = if (hasRevenue) FontWeight.Bold else FontWeight.SemiBold,
            color = if (hasRevenue) Color(0xFFE2E8F0) else Slate500,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ReportErrorView(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.ErrorOutline,
            contentDescription = null,
            tint = FilmverseLightGray,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = message,
            color = FilmverseLightGray,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(
            onClick = onRetry,
            border = ButtonDefaults.outlinedButtonBorder.copy(
                brush = SolidColor(BrandRed)
            )
        ) {
            Text(
                text = stringResource(R.string.retry),
                color = BrandRed,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ReportEmptyView(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.ReceiptLong,
            contentDescription = null,
            tint = FilmverseLightGray.copy(alpha = 0.5f),
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.sales_report_empty),
            color = FilmverseLightGray,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
    }
}

private fun formatRupiah(amount: Long): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    formatter.maximumFractionDigits = 0
    return formatter.format(amount).replace("Rp", "Rp ")
}

private fun formatRevenueLabel(revenue: Long): String {
    return if (revenue >= 1_000_000) {
        String.format(Locale.US, "%.1fM", revenue / 1_000_000.0)
    } else if (revenue >= 1_000) {
        "${revenue / 1_000}k"
    } else {
        revenue.toString()
    }
}

private fun formatDateShort(dateString: String): String {
    return try {
        val parsed = LocalDate.parse(dateString)
        parsed.format(DateTimeFormatter.ofPattern("dd/MM"))
    } catch (_: Exception) {
        dateString.takeLast(5)
    }
}

/** CSV sederhana yang bisa dibagikan lewat share sheet (email, Drive, WhatsApp). */
private fun buildSalesCsv(
    report: SalesReportResponse,
    from: LocalDate,
    to: LocalDate
): String {
    val sb = StringBuilder()
    sb.appendLine("FilmVerse Sales Report")
    sb.appendLine("Period,$from,$to")
    sb.appendLine("Total bookings,${report.summary.totalBookings}")
    sb.appendLine("Total tickets,${report.summary.totalTickets}")
    sb.appendLine("Total revenue,${report.summary.totalRevenue}")
    sb.appendLine()
    sb.appendLine("Film,Bookings,Tickets,Revenue")
    report.byFilm.forEach { item ->
        sb.appendLine(
            "${item.filmTitle.replace(",", " ")},${item.bookings},${item.tickets},${item.revenue}"
        )
    }
    sb.appendLine()
    sb.appendLine("Date,Bookings,Revenue")
    report.byDate.forEach { item ->
        sb.appendLine("${item.date},${item.bookings},${item.revenue}")
    }
    return sb.toString()
}
