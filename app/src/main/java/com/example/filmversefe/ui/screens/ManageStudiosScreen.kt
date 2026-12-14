package com.example.filmversefe.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import com.example.filmversefe.ui.components.ShimmerBox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.filmversefe.R
import com.example.filmversefe.data.api.StudioItem
import com.example.filmversefe.ui.components.ButtonLoadingSpinner // BARU
import com.example.filmversefe.ui.components.CinemaOwnerDefaults
import com.example.filmversefe.ui.components.CinemaOwnerTopBar
import com.example.filmversefe.ui.components.StudioOwnerCard
import com.example.filmversefe.ui.theme.FilmverseBorder
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseDarkSlateGray
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.theme.FilmverseSurfaceVariant
import com.example.filmversefe.ui.viewmodel.owner.ManageStudiosViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageStudiosScreen(
    viewModel: ManageStudiosViewModel,
    onBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val studios by viewModel.studios.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var studioToEdit by remember { mutableStateOf<StudioItem?>(null) }
    var showAddEditSheet by remember { mutableStateOf(false) }

    var studioForSeats by remember { mutableStateOf<StudioItem?>(null) }
    var studioToDelete by remember { mutableStateOf<StudioItem?>(null) }

    Scaffold(
        snackbarHost = {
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
                    studioToEdit = null
                    showAddEditSheet = true
                },
                containerColor = FilmverseCrimsonRed,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Studio"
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
                title = "Manage Studios",
                onBack = onBack
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
            when {
                isLoading && studios.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        repeat(4) {
                            ShimmerBox(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp),
                                shape = RoundedCornerShape(16.dp)
                            )
                        }
                    }
                }
                errorMessage != null && studios.isEmpty() -> {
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
                                onClick = { viewModel.loadStudios() },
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
                studios.isEmpty() -> {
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
                                imageVector = Icons.Default.MeetingRoom,
                                contentDescription = null,
                                tint = FilmverseLightGray.copy(alpha = 0.5f),
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.empty_studios),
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
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(studios, key = { it.id }) { studio ->
                            StudioOwnerCard(
                                studio = studio,
                                onEdit = {
                                    studioToEdit = studio
                                    showAddEditSheet = true
                                },
                                onManageSeats = {
                                    studioForSeats = studio
                                },
                                onDelete = {
                                    studioToDelete = studio
                                }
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

    // Modal Sheet Tambah / Edit Studio
    if (showAddEditSheet) {
        AddEditStudioBottomSheet(
            studio = studioToEdit,
            isLoading = isLoading,
            onDismiss = { showAddEditSheet = false },
            onSave = { name, capacity, type ->
                if (studioToEdit == null) {
                    viewModel.createStudio(
                        name = name,
                        capacity = capacity,
                        type = type,
                        onSuccess = {
                            showAddEditSheet = false
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Studio added successfully")
                            }
                        },
                        onError = { err ->
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(err)
                            }
                        }
                    )
                } else {
                    viewModel.updateStudio(
                        id = studioToEdit!!.id,
                        name = name,
                        capacity = capacity,
                        type = type,
                        onSuccess = {
                            showAddEditSheet = false
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Studio updated successfully")
                            }
                        },
                        onError = { err ->
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(err)
                            }
                        }
                    )
                }
            }
        )
    }

    // Modal Sheet Generate Seats
    studioForSeats?.let { targetStudio ->
        GenerateSeatsBottomSheet(
            studio = targetStudio,
            isLoading = isLoading,
            onDismiss = { studioForSeats = null },
            onGenerate = { rows, seatsPerRow ->
                viewModel.generateSeats(
                    studioId = targetStudio.id,
                    rows = rows,
                    seatsPerRow = seatsPerRow,
                    onSuccess = { total ->
                        studioForSeats = null
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Successfully generated $total seats for ${targetStudio.name}")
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

    // Dialog Konfirmasi Hapus Studio
    studioToDelete?.let { targetStudio ->
        AlertDialog(
            onDismissRequest = { studioToDelete = null },
            containerColor = FilmverseDarkSlateGray,
            title = {
                Text(
                    text = "Delete Studio?",
                    color = FilmverseOffWhite,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete '${targetStudio.name}'? Studios with active showtimes cannot be deleted.",
                    color = FilmverseLightGray,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val toDelete = targetStudio
                        studioToDelete = null
                        viewModel.deleteStudio(
                            id = toDelete.id,
                            onSuccess = {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Studio '${toDelete.name}' deleted successfully")
                                }
                            },
                            onError = { err ->
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(err)
                                }
                            }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text("Delete", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { studioToDelete = null }) {
                    Text("Cancel", color = FilmverseLightGray)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditStudioBottomSheet(
    studio: StudioItem?,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, capacity: Int?, type: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(studio?.name ?: "") }
    var capacityStr by remember { mutableStateOf(studio?.capacity?.toString() ?: "") }
    var selectedType by remember { mutableStateOf(studio?.type ?: "REGULAR") }
    var expandedDropdown by remember { mutableStateOf(false) }

    val types = listOf("REGULAR", "IMAX", "4DX", "PREMIERE")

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
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = if (studio == null) "Add Studio" else "Edit Studio",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = FilmverseOffWhite
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Studio Name (e.g. Studio 1)") },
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

            Spacer(modifier = Modifier.height(12.dp))

            ExposedDropdownMenuBox(
                expanded = expandedDropdown,
                onExpandedChange = { expandedDropdown = !expandedDropdown }
            ) {
                OutlinedTextField(
                    value = selectedType,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Studio Type") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDropdown) },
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
                    expanded = expandedDropdown,
                    onDismissRequest = { expandedDropdown = false },
                    modifier = Modifier.background(FilmverseDarkSlateGray)
                ) {
                    types.forEach { type ->
                        DropdownMenuItem(
                            text = { Text(type, color = FilmverseOffWhite) },
                            onClick = {
                                selectedType = type
                                expandedDropdown = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = capacityStr,
                onValueChange = { capacityStr = it.filter { ch -> ch.isDigit() } },
                label = { Text("Seat Capacity (optional)") },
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

            Button(
                onClick = {
                    val cap = capacityStr.toIntOrNull()
                    onSave(name, cap, selectedType)
                },
                enabled = !isLoading && name.isNotBlank(),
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
                    Text( // DIUBAH: teks statis bahasa Inggris "Save"
                        text = "Save",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GenerateSeatsBottomSheet(
    studio: StudioItem,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onGenerate: (rows: List<String>, seatsPerRow: Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val allPossibleRows = listOf("A", "B", "C", "D", "E", "F", "G", "H")
    val selectedRows = remember { mutableStateListOf("A", "B", "C", "D", "E", "F") }
    var seatsPerRowStr by remember { mutableStateOf("10") }
    var showConfirmDialog by remember { mutableStateOf(false) }

    val seatsPerRow = seatsPerRowStr.toIntOrNull() ?: 10
    val totalSeats = selectedRows.size * seatsPerRow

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
                text = "Manage Seats — ${studio.name}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = FilmverseOffWhite
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Select seat rows:",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = FilmverseLightGray
            )

            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                allPossibleRows.forEach { rowLetter ->
                    val isChecked = selectedRows.contains(rowLetter)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0x1AFFFFFF))
                            .clickable {
                                if (isChecked) {
                                    if (selectedRows.size > 1) {
                                        selectedRows.remove(rowLetter)
                                    }
                                } else {
                                    selectedRows.add(rowLetter)
                                    selectedRows.sortBy { it }
                                }
                            }
                            .padding(end = 8.dp)
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { checked ->
                                if (checked) {
                                    selectedRows.add(rowLetter)
                                    selectedRows.sortBy { it }
                                } else if (selectedRows.size > 1) {
                                    selectedRows.remove(rowLetter)
                                }
                            },
                            colors = CheckboxDefaults.colors(
                                checkedColor = FilmverseCrimsonRed,
                                uncheckedColor = FilmverseLightGray
                            )
                        )
                        Text(
                            text = "Row $rowLetter",
                            fontSize = 13.sp,
                            color = FilmverseOffWhite
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = seatsPerRowStr,
                onValueChange = { seatsPerRowStr = it.filter { ch -> ch.isDigit() } },
                label = { Text("Seats per row") },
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

            Spacer(modifier = Modifier.height(16.dp))

            // Card Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(FilmverseSurfaceVariant)
                    .border(1.dp, FilmverseBorder.copy(alpha = 0.8f), RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Column {
                    Text(
                        text = "Preview Layout",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xCCFFFFFF)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Total: $totalSeats seats",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = FilmverseOffWhite
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (selectedRows.isNotEmpty() && seatsPerRow > 0) {
                            "Seat Range: ${selectedRows.first()}1 — ${selectedRows.last()}$seatsPerRow"
                        } else {
                            "Select at least 1 row"
                        },
                        fontSize = 12.sp,
                        color = FilmverseLightGray
                    )
                }
            }


            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { showConfirmDialog = true },
                enabled = !isLoading && selectedRows.isNotEmpty() && seatsPerRow > 0,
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
                    Text( // DIUBAH: teks statis bahasa Inggris "Generate Seats"
                        text = "Generate Seats",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                }
            }
        }
    }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            containerColor = FilmverseDarkSlateGray,
            title = {
                Text(
                    text = "Confirm Seat Layout",
                    fontWeight = FontWeight.Bold,
                    color = FilmverseOffWhite
                )
            },
            text = {
                Text(
                    text = "You will create $totalSeats seats for ${studio.name}. Previous seats will be replaced. Continue?",
                    color = FilmverseLightGray,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDialog = false
                        onGenerate(selectedRows.toList(), seatsPerRow)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FilmverseCrimsonRed)
                ) {
                    Text("Yes, Generate", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Cancel", color = FilmverseLightGray)
                }
            }
        )
    }
}
