package com.example.filmversefe.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import com.example.filmversefe.ui.components.ShimmerBox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.filmversefe.R
import com.example.filmversefe.data.api.FilmSubmissionItem
import com.example.filmversefe.data.api.ShowtimeOwnerItem
import com.example.filmversefe.data.api.StudioItem
import com.example.filmversefe.ui.components.ButtonLoadingSpinner // BARU
import com.example.filmversefe.ui.components.CinemaOwnerDefaults
import com.example.filmversefe.ui.components.CinemaOwnerTopBar
import com.example.filmversefe.ui.components.ShowtimeOwnerCard
import com.example.filmversefe.ui.theme.FilmverseBorder
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseDarkSlateGray
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.theme.FilmverseSurfaceVariant
import com.example.filmversefe.ui.theme.PlusJakartaSans
import com.example.filmversefe.ui.viewmodel.owner.ManageShowtimesViewModel
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageShowtimesScreen(
    viewModel: ManageShowtimesViewModel,
    onBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val selectedDate by viewModel.selectedDate.collectAsState()
    val showtimes by viewModel.showtimes.collectAsState()
    val films by viewModel.films.collectAsState()
    val studios by viewModel.studios.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var showAddSheet by remember { mutableStateOf(false) }
    var showtimeToEdit by remember { mutableStateOf<ShowtimeOwnerItem?>(null) }

    Scaffold(
        snackbarHost = {
            // Desain snackbar disamakan dengan snackbar di layar lain
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = RoundedCornerShape(12.dp),
                    containerColor = FilmverseDarkSlateGray,
                    contentColor = FilmverseOffWhite,
                    actionContentColor = FilmverseCrimsonRed,
                    dismissActionContentColor = FilmverseLightGray
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    viewModel.loadAvailableFilmsAndStudios()
                    showAddSheet = true
                },
                containerColor = FilmverseCrimsonRed,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Showtime"
                )
            }
        },
        containerColor = CinemaOwnerDefaults.BackgroundScreen,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            CinemaOwnerTopBar(
                title = "Showtimes",
                onBack = onBack
            )

            // Horizontal 14-day DatePickerRow
            DatePickerRow(
                selectedDate = selectedDate,
                onDateSelected = { date -> viewModel.selectDate(date) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                when {
                    isLoading && showtimes.isEmpty() -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            repeat(3) {
                                ShimmerBox(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(160.dp),
                                    shape = RoundedCornerShape(16.dp)
                                )
                            }
                        }
                    }
                    errorMessage != null && showtimes.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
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
                                    text = errorMessage ?: stringResource(R.string.error_occurred),
                                    color = FilmverseLightGray,
                                    fontSize = 14.sp,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                OutlinedButton(
                                    onClick = { viewModel.loadShowtimes(selectedDate.toString()) },
                                    border = ButtonDefaults.outlinedButtonBorder.copy(
                                        brush = androidx.compose.ui.graphics.SolidColor(FilmverseCrimsonRed)
                                    )
                                ) {
                                    Text(
                                        text = stringResource(R.string.retry),
                                        color = FilmverseCrimsonRed,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                    showtimes.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DateRange,
                                    contentDescription = null,
                                    tint = FilmverseLightGray.copy(alpha = 0.5f),
                                    modifier = Modifier.size(56.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = stringResource(R.string.empty_showtimes),
                                    fontSize = 14.sp,
                                    color = FilmverseLightGray,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(showtimes, key = { it.id }) { item ->
                                ShowtimeOwnerCard(
                                    showtime = item,
                                    onDelete = {
                                        // Hapus langsung tanpa dialog konfirmasi.
                                        viewModel.deleteShowtime(
                                            id = item.id,
                                            onSuccess = {
                                                coroutineScope.launch {
                                                    snackbarHostState.showSnackbar("Showtime deleted successfully")
                                                }
                                            },
                                            onError = { err ->
                                                coroutineScope.launch {
                                                    snackbarHostState.showSnackbar(err)
                                                }
                                            }
                                        )
                                    },
                                    onEdit = { showtimeToEdit = item }
                                )
                            }
                            item {
                                Spacer(modifier = Modifier.height(72.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Sheet Tambah Jadwal Tayang
    if (showAddSheet) {
        AddShowtimeBottomSheet(
            films = films,
            studios = studios,
            initialDate = selectedDate,
            isLoading = isLoading,
            onDismiss = { showAddSheet = false },
            onSave = { filmId, studioId, startTime, price ->
                viewModel.createShowtime(
                    filmId = filmId,
                    studioId = studioId,
                    startTime = startTime,
                    price = price,
                    onSuccess = {
                        showAddSheet = false
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Showtime added successfully")
                        }
                    },
                    onError = { err ->
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(err)
                        }
                    }
                )
            }
        )
    }

    // Dialog Edit Jadwal (jam tayang + harga)
    showtimeToEdit?.let { target ->
        EditShowtimeDialog(
            showtime = target,
            defaultDate = selectedDate,
            isLoading = isLoading,
            onDismiss = { showtimeToEdit = null },
            onSave = { newStartTime, newPrice ->
                viewModel.updateShowtime(
                    id = target.id,
                    startTime = newStartTime,
                    price = newPrice,
                    onSuccess = {
                        showtimeToEdit = null
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Showtime updated successfully")
                        }
                    },
                    onError = { err ->
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(err)
                        }
                    }
                )
            }
        )
    }
}

/**
 * Dialog untuk mengubah jam tayang dan harga jadwal yang sudah ada.
 * Film dan studio tidak diubah (sesuai dukungan API update showtime).
 */
@Composable
private fun EditShowtimeDialog(
    showtime: ShowtimeOwnerItem,
    defaultDate: LocalDate,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSave: (startTime: String, price: Long) -> Unit
) {
    // Ambil jam dari start_time yang ada (bisa ISO atau "yyyy-MM-dd HH:mm:ss")
    val initialTime = remember(showtime.id) {
        runCatching {
            val raw = showtime.startTime
            if (raw.contains("T")) {
                LocalTime.parse(raw.substringAfter("T").take(5))
            } else {
                LocalTime.parse(raw.substringAfter(" ").take(5))
            }
        }.getOrDefault(LocalTime.NOON)
    }

    var hour by remember(showtime.id) { mutableStateOf(initialTime.hour.toString().padStart(2, '0')) }
    var minute by remember(showtime.id) { mutableStateOf(initialTime.minute.toString().padStart(2, '0')) }
    var price by remember(showtime.id) { mutableStateOf(showtime.price.toString()) }

    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        containerColor = FilmverseDarkSlateGray,
        title = {
            Text(
                text = "Edit showtime",
                color = FilmverseOffWhite,
                fontWeight = FontWeight.Bold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "${showtime.filmTitle ?: "Film"} · ${showtime.studioName ?: "Studio"}",
                    color = FilmverseLightGray,
                    fontSize = 12.sp
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = hour,
                        onValueChange = { input ->
                            if (input.length <= 2 && input.all { it.isDigit() }) hour = input
                        },
                        label = { Text("Hour", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minute,
                        onValueChange = { input ->
                            if (input.length <= 2 && input.all { it.isDigit() }) minute = input
                        },
                        label = { Text("Minute", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = price,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() }) price = input
                    },
                    label = { Text("Price (Rp)", fontSize = 11.sp) },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isLoading && price.isNotBlank(),
                onClick = {
                    val safeHour = hour.toIntOrNull()?.coerceIn(0, 23) ?: 12
                    val safeMinute = minute.toIntOrNull()?.coerceIn(0, 59) ?: 0
                    val time = String.format(Locale.US, "%02d:%02d", safeHour, safeMinute)
                    onSave("$defaultDate" + "T" + time + ":00", price.toLongOrNull() ?: 0L)
                }
            ) {
                Text("Save", color = FilmverseCrimsonRed, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isLoading) {
                Text("Cancel", color = FilmverseLightGray)
            }
        }
    )
}

private val ColorCinema850 = Color(0xFF101522)
private val ColorCinemaBorder = Color(0xFF2A364F)
private val ColorCinemaAccent = Color(0xFFE50914)

@Composable
private fun DatePickerRow(
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit
) {
    val dates = remember {
        val today = LocalDate.now()
        (0 until 14).map { today.plusDays(it.toLong()) }
    }

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(dates) { date ->
            DateChip(
                date = date,
                isSelected = date == selectedDate,
                onClick = { onDateSelected(date) }
            )
        }
    }
}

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddShowtimeBottomSheet(
    films: List<FilmSubmissionItem>,
    studios: List<StudioItem>,
    initialDate: LocalDate,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSave: (filmId: String, studioId: Int, startTime: String, price: Long) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedFilm by remember { mutableStateOf(films.firstOrNull()) }
    var filmDropdownExpanded by remember { mutableStateOf(false) }

    var selectedStudio by remember { mutableStateOf(studios.firstOrNull()) }
    var studioDropdownExpanded by remember { mutableStateOf(false) }

    // Auto-select saat data films/studios tiba (async)
    androidx.compose.runtime.LaunchedEffect(films) {
        if (selectedFilm == null && films.isNotEmpty()) selectedFilm = films.first()
    }
    androidx.compose.runtime.LaunchedEffect(studios) {
        if (selectedStudio == null && studios.isNotEmpty()) selectedStudio = studios.first()
    }

    var chosenDate by remember { mutableStateOf(initialDate) }
    var chosenTime by remember { mutableStateOf(LocalTime.of(14, 0)) }

    var showDatePickerDialog by remember { mutableStateOf(false) }
    var showTimePickerDialog by remember { mutableStateOf(false) }

    var priceStr by remember { mutableStateOf("45000") }


    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = FilmverseDarkSlateGray
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Add Showtime",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = FilmverseOffWhite
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Dropdown Pilih Film
            ExposedDropdownMenuBox(
                expanded = filmDropdownExpanded,
                onExpandedChange = { filmDropdownExpanded = !filmDropdownExpanded }
            ) {
                OutlinedTextField(
                    value = selectedFilm?.let { it.title ?: it.titleId } ?: "Select Movie",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Select Movie") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = filmDropdownExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FilmverseCrimsonRed,
                        unfocusedBorderColor = Color(0xFF2A3142),
                        focusedLabelColor = FilmverseCrimsonRed,
                        unfocusedLabelColor = FilmverseLightGray,
                        focusedTextColor = FilmverseOffWhite,
                        unfocusedTextColor = FilmverseOffWhite
                    )
                )

                ExposedDropdownMenu(
                    expanded = filmDropdownExpanded,
                    onDismissRequest = { filmDropdownExpanded = false },
                    modifier = Modifier.background(FilmverseDarkSlateGray)
                ) {
                    films.forEach { film ->
                        DropdownMenuItem(
                            text = { Text(film.title ?: film.titleId, color = FilmverseOffWhite) },
                            onClick = {
                                selectedFilm = film
                                filmDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Dropdown Pilih Studio
            ExposedDropdownMenuBox(
                expanded = studioDropdownExpanded,
                onExpandedChange = { studioDropdownExpanded = !studioDropdownExpanded }
            ) {
                OutlinedTextField(
                    value = selectedStudio?.let { "${it.name} (${it.type})" } ?: "Select Studio",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Select Studio") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = studioDropdownExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FilmverseCrimsonRed,
                        unfocusedBorderColor = Color(0xFF2A3142),
                        focusedLabelColor = FilmverseCrimsonRed,
                        unfocusedLabelColor = FilmverseLightGray,
                        focusedTextColor = FilmverseOffWhite,
                        unfocusedTextColor = FilmverseOffWhite
                    )
                )

                ExposedDropdownMenu(
                    expanded = studioDropdownExpanded,
                    onDismissRequest = { studioDropdownExpanded = false },
                    modifier = Modifier.background(FilmverseDarkSlateGray)
                ) {
                    studios.forEach { studio ->
                        DropdownMenuItem(
                            text = { Text("${studio.name} (${studio.type})", color = FilmverseOffWhite) },
                            onClick = {
                                selectedStudio = studio
                                studioDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Spacer(modifier = Modifier.height(4.dp))

            // Trigger Tanggal & Jam Tayang
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Tanggal Tayang Trigger
                DateTimeField(
                    label = "Date",
                    value = chosenDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    icon = Icons.Default.CalendarMonth,
                    onClick = { showDatePickerDialog = true },
                    modifier = Modifier.weight(1f)
                )

                // Jam Tayang Trigger
                DateTimeField(
                    label = "Start Time",
                    value = chosenTime.format(DateTimeFormatter.ofPattern("HH:mm")),
                    icon = Icons.Default.AccessTime,
                    onClick = { showTimePickerDialog = true },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Harga Tiket
            OutlinedTextField(
                value = priceStr,
                onValueChange = { priceStr = it.filter { ch -> ch.isDigit() } },
                label = { Text("Ticket Price") },
                prefix = { Text("Rp ", color = FilmverseLightGray) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = FilmverseCrimsonRed,
                    unfocusedBorderColor = Color(0xFF2A3142),
                    focusedLabelColor = FilmverseCrimsonRed,
                    unfocusedLabelColor = FilmverseLightGray,
                    focusedTextColor = FilmverseOffWhite,
                    unfocusedTextColor = FilmverseOffWhite
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Tombol Tambah Jadwal
            Button(
                onClick = {
                    val film = selectedFilm
                    val studio = selectedStudio
                    val price = priceStr.toLongOrNull() ?: 0L

                    if (film != null && studio != null && price > 0) {
                        val startDateTime = chosenDate.atTime(chosenTime)
                        val isoString = startDateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                        onSave(film.titleId, studio.id, isoString, price)
                    }
                },
                enabled = !isLoading && selectedFilm != null && selectedStudio != null && (priceStr.toLongOrNull() ?: 0L) > 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = FilmverseCrimsonRed,
                    contentColor = Color.White,
                    disabledContainerColor = if (isLoading) FilmverseCrimsonRed else FilmverseCrimsonRed.copy(alpha = 0.5f), // DIUBAH: tetap crimson saat loading
                    disabledContentColor = Color.White // DIUBAH: tetap putih saat loading
                )
            ) {
                Row( // DIUBAH
                    horizontalArrangement = Arrangement.Center, // DIUBAH
                    verticalAlignment = Alignment.CenterVertically // DIUBAH
                ) {
                    if (isLoading) { // DIUBAH
                        ButtonLoadingSpinner() // BARU: spinner putih 16dp
                        Spacer(modifier = Modifier.width(8.dp)) // BARU: jarak 8dp
                    }
                    Text( // DIUBAH: teks statis bahasa Inggris "Add Showtime"
                        text = "Add Showtime",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                }
            }
        }
    }

    // Material 3 DatePickerDialog
    if (showDatePickerDialog) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = chosenDate.atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePickerDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    val millis = datePickerState.selectedDateMillis
                    if (millis != null) {
                        chosenDate = Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.of("UTC"))
                            .toLocalDate()
                    }
                    showDatePickerDialog = false
                }) {
                    Text("Select", color = FilmverseCrimsonRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePickerDialog = false }) {
                    Text("Cancel", color = FilmverseLightGray)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Dialog pemilihan jam tayang (custom agar tidak terlihat berdempetan)
    if (showTimePickerDialog) {
        val timePickerState = rememberTimePickerState(
            initialHour = chosenTime.hour,
            initialMinute = chosenTime.minute,
            is24Hour = true
        )

        Dialog(
            onDismissRequest = { showTimePickerDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(FilmverseDarkSlateGray)
                    .padding(horizontal = 12.dp, vertical = 20.dp)
            ) {
                // Judul
                Text(
                    text = "Start Time",
                    fontFamily = PlusJakartaSans,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = FilmverseOffWhite,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Clock dial
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TimePicker(
                        state = timePickerState,
                        colors = TimePickerDefaults.colors(
                            clockDialColor = FilmverseMidnightBlack,
                            clockDialSelectedContentColor = Color.White,
                            clockDialUnselectedContentColor = FilmverseOffWhite,
                            selectorColor = FilmverseCrimsonRed,
                            containerColor = Color.Transparent,
                            timeSelectorSelectedContainerColor = FilmverseCrimsonRed.copy(alpha = 0.22f),
                            timeSelectorUnselectedContainerColor = FilmverseSurfaceVariant,
                            timeSelectorSelectedContentColor = FilmverseOffWhite,
                            timeSelectorUnselectedContentColor = FilmverseLightGray
                        )
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Tombol aksi dengan jarak yang cukup
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { showTimePickerDialog = false }) {
                        Text("Cancel", color = FilmverseLightGray, fontSize = 14.sp)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Button(
                        onClick = {
                            chosenTime = LocalTime.of(timePickerState.hour, timePickerState.minute)
                            showTimePickerDialog = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FilmverseCrimsonRed,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 26.dp, vertical = 12.dp)
                    ) {
                        Text("Select", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

/**
 * Kotak pilihan tanggal / jam pada form Add Showtime.
 *
 * Latar dibuat lebih terang dari background sheet (FilmverseSurfaceVariant)
 * dengan border tipis, ikon di dalam chip merah, serta label dan nilai yang
 * punya hierarki jelas agar tidak terlihat seperti kotak gelap kosong.
 */
@Composable
private fun DateTimeField(
    label: String,
    value: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                imageVector = icon,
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
                text = value,
                fontSize = 15.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = FilmverseOffWhite,
                maxLines = 1
            )
        }
    }
}
