package com.example.filmversefe.ui.screens

import android.net.Uri
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import com.example.filmversefe.ui.components.ShimmerBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.filmversefe.R
import com.example.filmversefe.data.api.CinemaOwnerDetail
import com.example.filmversefe.ui.components.ButtonLoadingSpinner // BARU
import com.example.filmversefe.ui.components.CinemaInformationCard
import com.example.filmversefe.ui.components.CinemaOwnerDefaults
import com.example.filmversefe.ui.components.CinemaOwnerTopBar
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseDarkSlateGray
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.viewmodel.owner.CinemaInfoUiState
import com.example.filmversefe.ui.viewmodel.owner.CinemaInfoViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CinemaInfoScreen(
    viewModel: CinemaInfoViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val uiState by viewModel.uiState.collectAsState()
    val isUpdating by viewModel.isUpdating.collectAsState()

    var showEditSheet by remember { mutableStateOf(false) }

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
                title = "Cinema Info",
                onBack = onBack,
                actions = {
                    if (uiState is CinemaInfoUiState.Success) {
                        IconButton(onClick = { showEditSheet = true }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Cinema",
                                tint = FilmverseLightGray,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                when (val state = uiState) {
                    is CinemaInfoUiState.Loading -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {
                            ShimmerBox(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            ShimmerBox(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .height(280.dp),
                                shape = RoundedCornerShape(24.dp)
                            )
                        }
                    }
                    is CinemaInfoUiState.Error -> {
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
                                    text = state.message,
                                    color = FilmverseLightGray,
                                    fontSize = 14.sp,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                OutlinedButton(
                                    onClick = { viewModel.loadCinema() },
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
                    is CinemaInfoUiState.Success -> {
                        val cinema = state.cinema
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {
                            // Poster / Foto Bioskop
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                                    .background(FilmverseDarkSlateGray),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!cinema.photoUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(context)
                                            .data(cinema.photoUrl)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = "Cinema Photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Business,
                                            contentDescription = null,
                                            tint = FilmverseLightGray.copy(alpha = 0.5f),
                                            modifier = Modifier.size(54.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "Cinema Photo Not Set",
                                            color = FilmverseLightGray.copy(alpha = 0.7f),
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }

                            // Detail Info Card
                            CinemaInformationCard(
                                cinemaName = cinema.name,
                                address = cinema.address,
                                city = cinema.city,
                                phone = cinema.phone,
                                studioCount = cinema.studioCount,
                                onAddPhoneClick = { showEditSheet = true },
                                modifier = Modifier.padding(16.dp)
                            )

                            Spacer(modifier = Modifier.height(24.dp))
                        }

                        if (showEditSheet) {
                            EditCinemaBottomSheet(
                                currentCinema = cinema,
                                isLoading = isUpdating,
                                onDismiss = { showEditSheet = false },
                                onSave = { name, address, city, phone, photoBase64 ->
                                    viewModel.updateCinema(
                                        name = name,
                                        address = address,
                                        city = city,
                                        phone = phone,
                                        photoUrl = photoBase64,
                                        onSuccess = {
                                            showEditSheet = false
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar("Cinema info updated successfully")
                                            }
                                        },
                                        onError = { err ->
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar("Failed: $err")
                                            }
                                        }
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditCinemaBottomSheet(
    currentCinema: CinemaOwnerDetail,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, address: String, city: String, phone: String?, photoBase64: String?) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    var name by remember { mutableStateOf(currentCinema.name) }
    var address by remember { mutableStateOf(currentCinema.address) }
    var city by remember { mutableStateOf(currentCinema.city) }
    var phone by remember { mutableStateOf(currentCinema.phone ?: "") }
    var photoUri by remember { mutableStateOf<Uri?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        photoUri = uri
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = FilmverseDarkSlateGray,
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Edit Cinema Info",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = FilmverseOffWhite
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Pilih Gambar Bioskop
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(FilmverseMidnightBlack)
                    .border(
                        width = 1.dp,
                        color = Color(0xFF2A3142),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { imagePickerLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                val previewModel: Any? = photoUri ?: currentCinema.photoUrl

                if (previewModel != null) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(previewModel)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Cinema Photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Business,
                            contentDescription = null,
                            tint = FilmverseLightGray.copy(alpha = 0.5f),
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tap to choose cinema photo",
                            color = FilmverseLightGray.copy(alpha = 0.7f),
                            fontSize = 12.sp
                        )
                    }
                }

                // Tombol kamera overlay
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(FilmverseCrimsonRed)
                        .clickable { imagePickerLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = "Change Cinema Photo",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Cinema Name") },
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

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Address") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3,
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

            OutlinedTextField(
                value = city,
                onValueChange = { city = it },
                label = { Text("City") },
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

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone Number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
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
                    val photoBase64 = photoUri?.let { uriToBase64DataUri(context, it) }
                    onSave(name, address, city, phone, photoBase64)
                },
                enabled = !isLoading && name.isNotBlank() && address.isNotBlank() && city.isNotBlank(),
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
                    Text( // DIUBAH: teks statis bahasa Inggris "Save Changes"
                        text = "Save Changes",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}

/**
 * Mengubah gambar terpilih (Uri) menjadi data URI base64 yang sudah dikompres,
 * agar bisa dikirim lewat JSON dan disimpan backend sebagai file gambar bioskop.
 */
private fun uriToBase64DataUri(context: android.content.Context, uri: Uri): String? {
    return try {
        val original = context.contentResolver.openInputStream(uri)?.use { stream ->
            android.graphics.BitmapFactory.decodeStream(stream)
        } ?: return null

        // Skala turun maksimal sisi 1600px agar payload tidak terlalu besar
        val maxSide = 1600
        val largest = maxOf(original.width, original.height)
        val scaled = if (largest > maxSide) {
            val ratio = maxSide.toFloat() / largest.toFloat()
            android.graphics.Bitmap.createScaledBitmap(
                original,
                (original.width * ratio).toInt(),
                (original.height * ratio).toInt(),
                true
            )
        } else {
            original
        }

        val output = java.io.ByteArrayOutputStream()
        scaled.compress(android.graphics.Bitmap.CompressFormat.JPEG, 85, output)
        val bytes = output.toByteArray()
        "data:image/jpeg;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
    } catch (e: Exception) {
        null
    }
}
